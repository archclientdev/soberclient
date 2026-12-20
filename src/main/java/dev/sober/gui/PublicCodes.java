/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.gui;

import dev.sober.gui.Profiles;
import java.io.Serializable;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.CRC32;

final class PublicCodes {
    static final String DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_";

    PublicCodes() {
    }

    static String clean(String string) {
        String string2 = string.strip().toLowerCase(Locale.ROOT);
        if (!string2.matches("[a-z0-9][a-z0-9_-]{2,25}") || string2.startsWith("sober-1-")) {
            throw new IllegalArgumentException();
        }
        return string2;
    }

    static String envelope(String string, Profiles.Slot slot) {
        return PublicCodes.clean(string) + ":" + slot.code();
    }

    static BigInteger choose(int n, int n2) {
        if (n2 < 0 || n2 > n) {
            return BigInteger.ZERO;
        }
        BigInteger bigInteger = BigInteger.ONE;
        for (int i = 1; i <= Math.min(n2, n - n2); ++i) {
            bigInteger = bigInteger.multiply(BigInteger.valueOf(n - i + 1)).divide(BigInteger.valueOf(i));
        }
        return bigInteger;
    }

    static int check(List<String> list, BigInteger bigInteger) {
        CRC32 cRC32 = new CRC32();
        cRC32.update(("S2\n" + String.join((CharSequence)"\n", list) + "\n" + bigInteger.toString(16)).getBytes(StandardCharsets.UTF_8));
        return (int)cRC32.getValue() & 0xFFFF;
    }

    static String compact(List<String> list, Set<String> set) {
        int n;
        BigInteger bigInteger = BigInteger.ZERO;
        int n2 = 0;
        for (n = 0; n < list.size(); ++n) {
            if (!set.contains(list.get(n))) continue;
            bigInteger = bigInteger.add(PublicCodes.choose(n, ++n2));
        }
        if (n2 != set.size()) {
            throw new IllegalArgumentException();
        }
        for (n = 0; n < n2; ++n) {
            bigInteger = bigInteger.add(PublicCodes.choose(list.size(), n));
        }
        BigInteger bigInteger2 = bigInteger.shiftLeft(16).add(BigInteger.valueOf(PublicCodes.check(list, bigInteger)));
        StringBuilder stringBuilder = new StringBuilder();
        while (bigInteger2.signum() != 0 || stringBuilder.length() < 3) {
            stringBuilder.append(DIGITS.charAt(bigInteger2.intValue() & 0x3F));
            bigInteger2 = bigInteger2.shiftRight(6);
        }
        return "~" + String.valueOf(stringBuilder.reverse());
    }

    static Set<String> decode(List<String> list, String string) {
        Serializable serializable;
        int n;
        int n2;
        if (!string.startsWith("~") || string.length() < 4 || string.length() > 1 + (list.size() + 21) / 6) {
            throw new IllegalArgumentException();
        }
        BigInteger bigInteger = BigInteger.ZERO;
        for (int i = 1; i < string.length(); ++i) {
            n2 = DIGITS.indexOf(string.charAt(i));
            if (n2 < 0) {
                throw new IllegalArgumentException();
            }
            bigInteger = bigInteger.shiftLeft(6).add(BigInteger.valueOf(n2));
        }
        BigInteger bigInteger2 = bigInteger.shiftRight(16);
        n2 = list.size();
        if (bigInteger2.bitLength() > n2 || PublicCodes.check(list, bigInteger2) != (bigInteger.intValue() & 0xFFFF)) {
            throw new IllegalArgumentException();
        }
        for (n = 0; n < n2 && bigInteger2.compareTo((BigInteger)(serializable = PublicCodes.choose(n2, n))) >= 0; ++n) {
            bigInteger2 = bigInteger2.subtract((BigInteger)serializable);
        }
        serializable = new TreeSet();
        for (int i = n2 - 1; i >= 0 && n > 0; --i) {
            BigInteger bigInteger3 = PublicCodes.choose(i, n);
            if (bigInteger2.compareTo(bigInteger3) < 0) continue;
            serializable.add(list.get(i));
            bigInteger2 = bigInteger2.subtract(bigInteger3);
            --n;
        }
        if (!PublicCodes.compact(list, (Set<String>)((Object)serializable)).equals(string)) {
            throw new IllegalArgumentException();
        }
        return serializable;
    }
}

