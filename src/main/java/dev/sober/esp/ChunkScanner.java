/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.class_1923
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2678
 *  net.minecraft.class_2680
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.sober.esp;

import dev.sober.event.impl.BlockUpdateEvent;
import dev.sober.event.impl.PacketReceiveNettyEvent;
import dev.sober.modules.FpsBooster;
import dev.sober.util.PerformanceBudget;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongPredicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_2678;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChunkScanner {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober");
    private static final Object OWNER = new Object();
    private static final Consumer[] NONE = new Consumer[0];
    private static final List<Consumer> consumers = new ArrayList<Consumer>();
    private static Consumer[] snapshot = NONE;
    private static final long MIN_SLICE_NANOS = 1500000L;
    private static final int STEP_BLOCKS = 1024;
    private static final ArrayDeque<Long> queue = new ArrayDeque();
    private static final Set<Long> queued = new HashSet<Long>();
    private static volatile boolean resetPending;
    private static ScanCursor scanning;
    private static class_638 scanLevel;
    private static ScanBatch deliveryBatch;

    static ScanBatch deliveryBatch() {
        return deliveryBatch;
    }

    private ChunkScanner() {
    }

    public static void init() {
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> ChunkScanner.enqueue(chunk.method_12004().method_8324()));
        ClientTickEvents.END_CLIENT_TICK.register(ChunkScanner::tick);
        BlockUpdateEvent.TYPE.listen(OWNER, ChunkScanner::onBlockUpdate);
        PacketReceiveNettyEvent.TYPE.listen(OWNER, event -> {
            if (event.packet instanceof class_2678) {
                resetPending = true;
            }
        });
    }

    public static void register(Consumer consumer) {
        if (!consumers.contains(consumer)) {
            consumers.add(consumer);
            snapshot = consumers.toArray(NONE);
            ChunkScanner.restartScan();
            ChunkScanner.queueLoadedChunks();
        }
    }

    public static void unregister(Consumer consumer) {
        consumers.remove(consumer);
        snapshot = consumers.toArray(NONE);
        ChunkScanner.restartScan();
        if (consumers.isEmpty()) {
            queue.clear();
            queued.clear();
        }
    }

    public static int pending() {
        return queue.size() + (scanning == null ? 0 : 1);
    }

    public static void rescan() {
        ChunkScanner.restartScan();
        ChunkScanner.queueLoadedChunks();
    }

    private static void restartScan() {
        if (scanning != null) {
            long key = ChunkScanner.scanning.chunk.method_12004().method_8324();
            ChunkScanner.scanning.batch.finished = true;
            scanning = null;
            ChunkScanner.enqueue(key);
        }
    }

    private static void queueLoadedChunks() {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 != null && mc.field_1724 != null) {
            int cx = mc.field_1724.method_31477() >> 4;
            int cz = mc.field_1724.method_31479() >> 4;
            int radius = (Integer)mc.field_1690.method_42503().method_41753() + 1;
            ArrayList<long[]> loaded = new ArrayList<long[]>();
            for (int x = cx - radius; x <= cx + radius; ++x) {
                for (int z = cz - radius; z <= cz + radius; ++z) {
                    if (!mc.field_1687.method_2935().method_12123(x, z)) continue;
                    int dx = x - cx;
                    int dz = z - cz;
                    loaded.add(new long[]{class_1923.method_8331((int)x, (int)z), dx * dx + dz * dz});
                }
            }
            loaded.sort(Comparator.comparingLong(a -> a[1]));
            for (long[] entry : loaded) {
                ChunkScanner.enqueue(entry[0]);
            }
        }
    }

    private static void enqueue(long chunkKey) {
        if (!consumers.isEmpty() && queued.add(chunkKey)) {
            queue.add(chunkKey);
        }
    }

    private static void tick(class_310 mc) {
        if (scanLevel != mc.field_1687) {
            if (scanning != null) {
                ChunkScanner.scanning.batch.finished = true;
            }
            scanning = null;
            scanLevel = mc.field_1687;
        }
        if (resetPending) {
            resetPending = false;
            queue.clear();
            queued.clear();
            if (scanning != null) {
                ChunkScanner.scanning.batch.finished = true;
            }
            scanning = null;
            for (Consumer consumer : snapshot) {
                ChunkScanner.call(consumer, Consumer::reset);
            }
            ChunkScanner.queueLoadedChunks();
        }
        if (mc.field_1687 != null && !consumers.isEmpty()) {
            if (FpsBooster.optimizationsEnabled()) {
                ChunkScanner.tickIncremental(mc);
            } else {
                Long key;
                ChunkScanner.restartScan();
                long deadline = System.nanoTime() + Math.max(1500000L, FpsBooster.scanBudgetNanos());
                while ((key = ChunkScanner.nearest(mc)) != null) {
                    queued.remove(key);
                    class_2818 chunk = mc.field_1687.method_2935().method_21730(class_1923.method_8325((long)key), class_1923.method_8332((long)key));
                    if (chunk != null) {
                        ChunkScanner.scan(mc, chunk);
                    }
                    if (System.nanoTime() < deadline) continue;
                    break;
                }
            }
        }
    }

    private static Long nearest(class_310 mc) {
        if (queue.isEmpty()) {
            return null;
        }
        if (mc.field_1724 == null) {
            return queue.poll();
        }
        int cx = mc.field_1724.method_31477() >> 4;
        int cz = mc.field_1724.method_31479() >> 4;
        Long best = null;
        long bestDistance = Long.MAX_VALUE;
        for (Long key : queue) {
            long dz;
            long dx = class_1923.method_8325((long)key) - cx;
            long distance = dx * dx + (dz = (long)(class_1923.method_8332((long)key) - cz)) * dz;
            if (distance >= bestDistance) continue;
            bestDistance = distance;
            best = key;
            if (distance != 0L) continue;
            break;
        }
        queue.remove(best);
        return best;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void tickIncremental(class_310 mc) {
        long deadline;
        long started = System.nanoTime();
        if (started < (deadline = Math.max(PerformanceBudget.acquire(FpsBooster.scanBudgetNanos()), started + 1500000L))) {
            try {
                while (System.nanoTime() < deadline) {
                    if (scanning == null) {
                        Long key = ChunkScanner.nearest(mc);
                        if (key == null) {
                            break;
                        }
                        queued.remove(key);
                        class_2818 chunk = mc.field_1687.method_2935().method_21730(class_1923.method_8325((long)key), class_1923.method_8332((long)key));
                        if (chunk == null) continue;
                        scanning = new ScanCursor(chunk, mc.field_1687.method_8597().comp_651() >> 4, snapshot);
                    }
                    ScanCursor cursor = scanning;
                    if (mc.field_1687.method_2935().method_21730(cursor.chunk.method_12004().field_9181, cursor.chunk.method_12004().field_9180) != cursor.chunk) {
                        cursor.batch.finished = true;
                        scanning = null;
                        continue;
                    }
                    boolean complete = cursor.step();
                    if (scanning != cursor || !complete) continue;
                    scanning = null;
                    ChunkScanner.finishScan(cursor.chunk);
                }
            }
            finally {
                PerformanceBudget.record(started);
            }
        }
    }

    private static void scan(class_310 mc, class_2818 chunk) {
        int minX = chunk.method_12004().method_8326();
        int minZ = chunk.method_12004().method_8328();
        int minSection = mc.field_1687.method_8597().comp_651() >> 4;
        class_2826[] sections = chunk.method_12006();
        ArrayList<Consumer> interested = new ArrayList<Consumer>(consumers.size());
        for (int si = 0; si < sections.length; ++si) {
            class_2826 section = sections[si];
            if (section == null || section.method_38292()) continue;
            interested.clear();
            for (Consumer consumer : consumers) {
                if (!section.method_19523(consumer::wants)) continue;
                interested.add(consumer);
            }
            if (interested.isEmpty()) continue;
            int baseY = minSection + si << 4;
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    for (int y = 0; y < 16; ++y) {
                        class_2680 state = section.method_12254(x, y, z);
                        if (state.method_26215()) continue;
                        long pos = class_2338.method_10064((int)(minX + x), (int)(baseY + y), (int)(minZ + z));
                        for (Consumer consumerx : interested) {
                            if (!consumerx.wants(state)) continue;
                            ChunkScanner.found(consumerx, pos, state);
                        }
                    }
                }
            }
        }
        ChunkScanner.finishScan(chunk);
    }

    private static void finishScan(class_2818 chunk) {
        long chunkKey = chunk.method_12004().method_8324();
        class_2338.class_2339 probe = new class_2338.class_2339();
        for (Consumer consumer : snapshot) {
            ChunkScanner.call(consumer, c -> c.chunkScanned(chunkKey, pos -> {
                class_2680 state = chunk.method_8320((class_2338)probe.method_16363(pos));
                return !state.method_26215() && c.wants(state);
            }));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void onBlockUpdate(BlockUpdateEvent event) {
        Consumer[] current = snapshot;
        if (current.length != 0) {
            long pos = event.pos.method_10063();
            class_2680 state = event.newState;
            ScanBatch previous = deliveryBatch;
            deliveryBatch = null;
            try {
                for (Consumer consumer : current) {
                    if (!state.method_26215() && consumer.wants(state)) {
                        ChunkScanner.found(consumer, pos, state);
                        continue;
                    }
                    ChunkScanner.removed(consumer, pos);
                }
            }
            finally {
                deliveryBatch = previous;
            }
        }
    }

    private static void found(Consumer consumer, long pos, class_2680 state) {
        try {
            consumer.found(pos, state);
        }
        catch (RuntimeException var5) {
            ChunkScanner.drop(consumer, var5);
        }
    }

    private static void removed(Consumer consumer, long pos) {
        try {
            consumer.removed(pos);
        }
        catch (RuntimeException var4) {
            ChunkScanner.drop(consumer, var4);
        }
    }

    private static void call(Consumer consumer, java.util.function.Consumer<Consumer> action) {
        try {
            action.accept(consumer);
        }
        catch (RuntimeException var3) {
            ChunkScanner.drop(consumer, var3);
        }
    }

    private static void drop(Consumer consumer, RuntimeException e) {
        LOGGER.error("[Sober] Chunk scan consumer {} failed; disabling it", consumer.getClass().getSimpleName(), e);
        consumers.remove(consumer);
        snapshot = consumers.toArray(NONE);
        ChunkScanner.restartScan();
    }

    static final class ScanBatch {
        boolean finished;

        ScanBatch() {
        }
    }

    public static interface Consumer {
        public boolean wants(class_2680 var1);

        public void found(long var1, class_2680 var3);

        public void removed(long var1);

        public void reset();

        default public void chunkScanned(long chunkKey, LongPredicate stillThere) {
        }
    }

    private static final class ScanCursor {
        final class_2818 chunk;
        final int minSection;
        final Consumer[] listeners;
        final ScanBatch batch = new ScanBatch();
        final List<Consumer> interested = new ArrayList<Consumer>();
        int sectionIndex;
        int blockIndex;
        class_2680 lastState;
        int lastMask;

        ScanCursor(class_2818 chunk, int minSection, Consumer[] listeners) {
            this.chunk = chunk;
            this.minSection = minSection;
            this.listeners = listeners;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        boolean step() {
            boolean var3;
            if (this.batch.finished) {
                return true;
            }
            ScanBatch previous = deliveryBatch;
            deliveryBatch = this.batch;
            try {
                boolean complete = this.stepBlocks();
                if (complete) {
                    this.batch.finished = true;
                }
                var3 = complete;
            }
            finally {
                deliveryBatch = previous;
            }
            return var3;
        }

        private boolean stepBlocks() {
            class_2826[] sections = this.chunk.method_12006();
            if (this.sectionIndex >= sections.length) {
                return true;
            }
            class_2826 section = sections[this.sectionIndex];
            if (this.blockIndex == 0) {
                this.lastState = null;
                this.lastMask = 0;
                this.interested.clear();
                if (section != null && !section.method_38292()) {
                    for (Consumer consumer : this.listeners) {
                        if (!consumers.contains(consumer)) continue;
                        if (!section.method_19523(consumer::wants)) continue;
                        this.interested.add(consumer);
                    }
                }
                if (this.interested.isEmpty()) {
                    ++this.sectionIndex;
                    return this.sectionIndex >= sections.length;
                }
            }
            int end = Math.min(4096, this.blockIndex + 1024);
            int minX = this.chunk.method_12004().method_8326();
            int minZ = this.chunk.method_12004().method_8328();
            int baseY = this.minSection + this.sectionIndex << 4;
            int count = this.interested.size();
            while (this.blockIndex < end && !this.batch.finished) {
                int index = this.blockIndex++;
                int x = index >> 8;
                int y = index & 0xF;
                int z = index >> 4 & 0xF;
                class_2680 state = section.method_12254(x, y, z);
                if (state != this.lastState) {
                    this.lastState = state;
                    this.lastMask = 0;
                    if (!state.method_26215()) {
                        for (int i = 0; i < count && i < 31; ++i) {
                            if (!this.interested.get(i).wants(state)) continue;
                            this.lastMask |= 1 << i;
                        }
                    }
                }
                if (this.lastMask == 0) continue;
                long pos = class_2338.method_10064((int)(minX + x), (int)(baseY + y), (int)(minZ + z));
                for (int i = 0; i < count && i < 31; ++i) {
                    if ((this.lastMask & 1 << i) == 0) continue;
                    ChunkScanner.found(this.interested.get(i), pos, state);
                }
            }
            if (this.blockIndex == 4096) {
                this.blockIndex = 0;
                ++this.sectionIndex;
            }
            return this.sectionIndex >= sections.length;
        }
    }
}

