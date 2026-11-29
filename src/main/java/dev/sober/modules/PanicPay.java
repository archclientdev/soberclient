/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1935
 *  net.minecraft.class_2596
 *  net.minecraft.class_310
 *  net.minecraft.class_465
 *  net.minecraft.class_7439
 *  net.minecraft.class_746
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.sober.modules;

import dev.sober.chat.ModuleChat;
import dev.sober.event.EventHandler;
import dev.sober.event.impl.PacketReceiveNettyEvent;
import dev.sober.module.BusModule;
import dev.sober.module.ModuleCategory;
import dev.sober.modules.AuctionHouse;
import dev.sober.modules.Dialogs;
import dev.sober.modules.Gui;
import dev.sober.modules.MacroWorker;
import dev.sober.modules.ServerText;
import dev.sober.setting.lite.BooleanSetting;
import dev.sober.setting.lite.StringSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2596;
import net.minecraft.class_310;
import net.minecraft.class_465;
import net.minecraft.class_7439;
import net.minecraft.class_746;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PanicPay
extends BusModule {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober");
    private static final Pattern VALID_NAME = Pattern.compile("\\.?[A-Za-z0-9_]{1,16}");
    private static final Pattern RATE_LIMIT = Pattern.compile("you need to wait another ([\\d.]+) seconds?");
    private static final int INVENTORY_SLOTS = 36;
    private static final int CONFIRM_SLOT = 53;
    private static final int MAX_STRIKES = 2;
    private static final int MAX_SELL_ROUNDS = 6;
    private static final int[] ARMOR_MENU_SLOTS = new int[]{5, 6, 7, 8};
    private static final int OFFHAND_MENU_SLOT = 45;
    private static final long COMMAND_GAP_MS = 1000L;
    private static final long OPEN_TIMEOUT_MS = 8000L;
    private static final long REPLY_TIMEOUT_MS = 6000L;
    private final StringSetting payTo = this.addSetting("pay-to", new StringSetting("Pay To", "").hint("Player name"));
    private final BooleanSetting sellArmor = this.addSetting("sell-armor", new BooleanSetting("Sell Armor", true));
    private final BooleanSetting sellOffhand = this.addSetting("sell-offhand", new BooleanSetting("Sell Offhand", true));
    private final MacroWorker worker = new MacroWorker("Sober Panic Pay");
    private volatile boolean running;
    private volatile long paidAt;
    private volatile long poorAt;
    private volatile long errorAt;
    private volatile String errorText = "";
    private volatile long holdUntil;
    private volatile long balanceAt;
    private volatile double balance;
    private volatile String balanceText = "";
    private long lastCommandAt;

    public PanicPay() {
        super("panic-pay", "Panic Order/Pay", "Sells your whole inventory and armor with /sell, then pays all your money to one player.", ModuleCategory.DONUT_MACROS);
        this.usesNotifications();
        this.payTo.sessionOnly();
    }

    @Override
    public boolean persistEnabled() {
        return false;
    }

    @Override
    public boolean inConfigs() {
        return false;
    }

    @Override
    public void onEnable() {
        class_310 mc = class_310.method_1551();
        String target = this.payTo.get().trim();
        if (mc.field_1724 == null || mc.method_1562() == null) {
            this.say(ModuleChat.body().warn("Join a server first."));
            this.requestDisable();
        } else if (!VALID_NAME.matcher(target).matches()) {
            this.say(ModuleChat.body().warn("Set Pay To to a player name first."));
            this.requestDisable();
        } else if (target.equalsIgnoreCase(mc.method_1548().method_1676())) {
            this.say(ModuleChat.body().warn("Pay To is your own name."));
            this.requestDisable();
        } else {
            boolean armor = this.sellArmor.get();
            boolean offhand = this.sellOffhand.get();
            this.running = true;
            this.lastCommandAt = 0L;
            this.say(ModuleChat.body().danger("Panic Pay started").text(": selling everything, then paying ").name(target).text(". Press the key again to cancel."));
            this.worker.start(() -> {
                try {
                    this.run(new Gui(this.worker), target, armor, offhand);
                }
                catch (AuctionHouse.Problem var9) {
                    this.say(ModuleChat.body().warn(var9.getMessage()).text(", stopped."));
                }
                finally {
                    this.finish(mc);
                }
            }, failure -> {
                LOGGER.error("[Sober] Panic Pay stopped", failure);
                this.say(ModuleChat.body().danger("Stopped").text(": " + String.valueOf(failure)));
                this.finish(mc);
            });
        }
    }

    private void finish(class_310 mc) {
        mc.execute(() -> {
            if (this.running && this.isEnabled()) {
                this.setEnabled(false);
            }
        });
    }

    @Override
    public void onDisable() {
        boolean wasRunning = this.running;
        this.running = false;
        this.worker.stop();
        class_746 player = class_310.method_1551().field_1724;
        if (wasRunning && player != null && player.field_7512 != player.field_7498) {
            player.method_7346();
        }
    }

    @EventHandler
    public void onPacket(PacketReceiveNettyEvent event) {
        class_7439 chat;
        class_2596<?> class_25962;
        if (this.running && (class_25962 = event.packet) instanceof class_7439 && (chat = (class_7439)class_25962).comp_763() != null) {
            String raw = chat.comp_763().getString();
            String line = ServerText.normalize(raw);
            long now = System.currentTimeMillis();
            Matcher wait = RATE_LIMIT.matcher(line);
            if (wait.find()) {
                try {
                    this.holdUntil = now + (long)Math.ceil(Double.parseDouble(wait.group(1)) * 1000.0) + 100L;
                }
                catch (NumberFormatException numberFormatException) {}
            } else if (line.startsWith("you paid ")) {
                this.paidAt = now;
            } else if (line.contains("enough money")) {
                this.poorAt = now;
            } else if (!(line.startsWith("you have $") || line.startsWith("balance") && line.contains("$"))) {
                if (line.contains("not online") || line.contains("not found") || line.contains("cannot pay") || line.contains("can't pay") || line.contains("not a valid") || line.contains("invalid") || line.contains("doesn't exist") || line.contains("does not exist")) {
                    this.errorText = raw;
                    this.errorAt = now;
                }
            } else {
                String shown = line.substring(line.indexOf(36));
                List<Double> values = ServerText.moneyAll(shown);
                String token = ServerText.moneyToken(shown);
                if (!values.isEmpty() && token != null) {
                    this.balance = values.get(0);
                    this.balanceText = token;
                    this.balanceAt = now;
                }
            }
        }
    }

    private void run(Gui gui, String target, boolean armor, boolean offhand) {
        gui.closeAll();
        HashMap<class_1792, Integer> strikes = new HashMap<class_1792, Integer>();
        int sold = this.sellRounds(gui, strikes);
        if ((armor || offhand) && this.takeOff(gui, armor, offhand)) {
            sold += this.sellRounds(gui, strikes);
        }
        this.say(ModuleChat.body().text("Sold ").value(sold).text(sold == 1 ? " item" : " items").text(", paying ").name(target).text("."));
        this.payBalance(gui, target);
    }

    private int sellRounds(Gui gui, Map<class_1792, Integer> strikes) {
        Map<class_1792, Integer> before;
        int total = 0;
        for (int round = 0; round < 6 && !(before = this.worker.call(() -> PanicPay.inventoryCounts(strikes))).isEmpty(); ++round) {
            this.openSell(gui);
            int moved = this.worker.call(() -> {
                class_746 player = Gui.player();
                ArrayList<Integer> slots = new ArrayList<Integer>();
                for (class_1735 slot : player.field_7512.field_7761) {
                    if (!(slot.field_7871 instanceof class_1661) || !slot.method_7681() || slot.method_34266() >= 36 || strikes.getOrDefault(slot.method_7677().method_7909(), 0) >= 2) continue;
                    slots.add(slot.field_7874);
                }
                Iterator iterator = slots.iterator();
                while (iterator.hasNext()) {
                    int index = (Integer)iterator.next();
                    Gui.mc().field_1761.method_2906(player.field_7512.field_7763, index, 0, class_1713.field_7794, (class_1657)player);
                }
                return slots.size();
            });
            this.worker.ticks(2);
            if (moved > 0 && this.worker.call(Gui::containerOpenNow).booleanValue()) {
                gui.click(53, 0, class_1713.field_7790);
            }
            this.worker.sleep(700L);
            gui.closeAll();
            this.worker.sleep(400L);
            Map<class_1792, Integer> after = this.worker.call(() -> PanicPay.inventoryCounts(strikes));
            for (Map.Entry entry : before.entrySet()) {
                int left = after.getOrDefault(entry.getKey(), 0);
                if (left < (Integer)entry.getValue()) {
                    total += (Integer)entry.getValue() - left;
                    continue;
                }
                int strike = strikes.merge((class_1792)entry.getKey(), 1, Integer::sum);
                if (strike != 2) continue;
                this.say(ModuleChat.body().warn("Could not sell ").name(new class_1799((class_1935)entry.getKey()).method_7964().getString()).text(", skipping it."));
            }
        }
        return total;
    }

    private static Map<class_1792, Integer> inventoryCounts(Map<class_1792, Integer> strikes) {
        HashMap<class_1792, Integer> counts = new HashMap<class_1792, Integer>();
        class_1661 inventory = Gui.player().method_31548();
        for (int index = 0; index < 36; ++index) {
            class_1799 stack = inventory.method_5438(index);
            if (stack.method_7960() || strikes.getOrDefault(stack.method_7909(), 0) >= 2) continue;
            counts.merge(stack.method_7909(), stack.method_7947(), Integer::sum);
        }
        return counts;
    }

    private void openSell(Gui gui) {
        for (int attempt = 0; attempt < 3; ++attempt) {
            this.command(gui, "sell");
            if (this.worker.waitFor(PanicPay::sellMenuOpen, 8000L)) {
                this.worker.sleep(150L);
                return;
            }
            gui.closeAll();
        }
        throw new AuctionHouse.Problem("The sell menu did not open");
    }

    private static boolean sellMenuOpen() {
        class_746 player = Gui.mc().field_1724;
        if (player != null && player.field_7512 != player.field_7498 && Gui.mc().field_1755 instanceof class_465) {
            int container = 0;
            for (class_1735 slot : player.field_7512.field_7761) {
                if (slot.field_7871 instanceof class_1661) continue;
                ++container;
            }
            return container > 53;
        }
        return false;
    }

    private boolean takeOff(Gui gui, boolean armor, boolean offhand) {
        List slots = this.worker.call(() -> {
            class_746 player = Gui.player();
            ArrayList<Integer> out = new ArrayList<Integer>();
            if (armor) {
                for (int slotx : ARMOR_MENU_SLOTS) {
                    if (!player.field_7498.method_7611(slotx).method_7681()) continue;
                    out.add(slotx);
                }
            }
            if (offhand && player.field_7498.method_7611(45).method_7681()) {
                out.add(45);
            }
            return out;
        });
        if (slots.isEmpty()) {
            return false;
        }
        gui.closeAll();
        Iterator iterator = slots.iterator();
        while (iterator.hasNext()) {
            int slot = (Integer)iterator.next();
            gui.clickInventory(slot, 0, class_1713.field_7794);
            this.worker.ticks(1);
        }
        gui.closeInventory();
        this.worker.ticks(4);
        return true;
    }

    private void payBalance(Gui gui, String target) {
        String amount = this.readBalance(gui);
        if (!(this.balance < 1.0)) {
            for (int attempt = 0; attempt < 3; ++attempt) {
                Payment result = this.pay(gui, target, amount);
                if (result == Payment.PAID) {
                    this.say(ModuleChat.body().good("Paid $" + amount).text(" to ").name(target).text("."));
                    return;
                }
                if (result == Payment.POOR) {
                    throw new AuctionHouse.Problem("/pay " + target + " " + amount + " was refused: not enough money");
                }
                if (result != Payment.FAILED) continue;
                throw new AuctionHouse.Problem("/pay failed: " + this.errorText);
            }
            throw new AuctionHouse.Problem("No answer to /pay " + target + " " + amount);
        }
        this.say(ModuleChat.body().warn("You have no money to pay."));
    }

    private String readBalance(Gui gui) {
        for (int attempt = 0; attempt < 3; ++attempt) {
            long mark = System.currentTimeMillis();
            this.command(gui, "bal");
            if (!this.worker.waitFor(() -> this.balanceAt >= mark, 6000L)) continue;
            return this.balanceText;
        }
        throw new AuctionHouse.Problem("Could not read your balance from /bal");
    }

    private Payment pay(Gui gui, String target, String amount) {
        long mark = System.currentTimeMillis();
        this.command(gui, "pay " + target + " " + amount);
        Object[] pressed = new Object[]{null};
        long end = mark + 6000L;
        while (System.currentTimeMillis() < end) {
            if (this.paidAt >= mark) {
                return Payment.PAID;
            }
            if (this.poorAt >= mark) {
                return Payment.POOR;
            }
            if (this.errorAt >= mark) {
                return Payment.FAILED;
            }
            if (this.holdUntil > mark) {
                return Payment.RETRY;
            }
            this.worker.run(() -> {
                Dialogs.Button confirm;
                Dialogs.View view = Dialogs.current(Gui.mc());
                if (view != null && view.dialog() != pressed[0] && (confirm = view.labelled("confirm", "yes", "pay")) != null && Dialogs.press(Gui.mc(), view, confirm, Map.of())) {
                    pressed[0] = view.dialog();
                }
            });
            this.worker.sleep(50L);
        }
        return Payment.RETRY;
    }

    private void command(Gui gui, String command) {
        long wait = Math.max(this.holdUntil, this.lastCommandAt + 1000L) - System.currentTimeMillis();
        if (wait > 0L) {
            this.worker.sleep(wait);
        }
        gui.command(command);
        this.lastCommandAt = System.currentTimeMillis();
    }

    private void say(ModuleChat.Body body) {
        ModuleChat.send((BusModule)this, body);
    }

    private static enum Payment {
        PAID,
        POOR,
        RETRY,
        FAILED;

    }
}

