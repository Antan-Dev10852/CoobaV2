package antan.cooba.util;

public final class MessageTemplates {
    private MessageTemplates() {
    }

    public static String fill(String template, String... keyValues) {
        if (template == null) {
            return "";
        }
        String result = template;
        for (int index = 0; index + 1 < keyValues.length; index += 2) {
            result = result.replace("{" + keyValues[index] + "}", keyValues[index + 1]);
        }
        return result;
    }
}
