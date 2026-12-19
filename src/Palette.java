import java.awt.Color;
import java.util.List;

/** Arayüzde kullanılan renkler. Her prosese girdi sırasına göre sabit bir renk verilir. */
public final class Palette {

    private Palette() { }

    private static final Color[] PROCESS_COLORS = {
        new Color(0x3B82C4), new Color(0xE07B39), new Color(0x3FA34D), new Color(0xC8475A),
        new Color(0x8A63C9), new Color(0x2AA6A0), new Color(0xD4A72C), new Color(0x7D8B99),
        new Color(0xD06AA8), new Color(0x5C7A2E)
    };

    public static final Color IDLE        = new Color(0xE3E6EA);
    public static final Color GRID        = new Color(0xCDD3DA);
    public static final Color TEXT        = new Color(0x1F2933);
    public static final Color TEXT_MUTED  = new Color(0x5F6B7A);
    public static final Color ACCENT      = new Color(0xC62828);
    public static final Color WAITING     = new Color(0x3B82C4);
    public static final Color TURNAROUND  = new Color(0xE07B39);

    public static Color forProcess(String id, List<String> order) {
        int i = order.indexOf(id);
        if (i < 0) i = Math.abs(id.hashCode());
        return PROCESS_COLORS[i % PROCESS_COLORS.length];
    }
}
