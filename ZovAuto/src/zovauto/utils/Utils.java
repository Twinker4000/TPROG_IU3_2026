package zovauto.utils;

public class Utils {
    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        char[] chars = str.toLowerCase().toCharArray();
        chars[0] = Character.toUpperCase(chars[0]);
        return new String(chars);
    }

}
