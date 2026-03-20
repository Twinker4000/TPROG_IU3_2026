package zovauto.auto.utils;

import java.util.concurrent.ThreadLocalRandom;

public final class EnumUtils {
    private EnumUtils() {}

    public static <T extends Enum<T>> T getRandom(Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants();
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

    // BALANCED → Balanced
    public static String toString(Enum<?> value) {
        if (value == null) return "null";
        String name = value.name();
        return name.substring(0, 1).toUpperCase()
                + name.substring(1).toLowerCase();
    }

    // LOW_DRAG → Low Drag  (с поддержкой underscore)
    public static String toReadableString(Enum<?> value) {
        if (value == null) return "null";
        String[] words = value.name().split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(word.substring(0, 1).toUpperCase())
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }
}