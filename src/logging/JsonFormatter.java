package logging;

public class JsonFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        return "{\"timestamp\": \"" + escape(event.getIsoTimestamp())
                + "\", \"level\": \"" + escape(event.getLevel().name())
                + "\", \"source\": \"" + escape(event.getSource())
                + "\", \"message\": \"" + escape(event.getMessage()) + "\"}";
    }

    private String escape(String value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }
}
