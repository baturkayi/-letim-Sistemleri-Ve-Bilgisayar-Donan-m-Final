import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tüm algoritmaların ortalama bekleme ve dönüş sürelerini
 * yatay çubuk grafikte karşılaştırır. En düşük ortalama bekleme süresi işaretlenir.
 */
public class ComparisonChartPanel extends JPanel {

    private List<SimulationResult> results = new ArrayList<>();
    private String selectedName;

    public ComparisonChartPanel() {
        setPreferredSize(new Dimension(420, 260));
        setBackground(java.awt.Color.WHITE);
    }

    public void setResults(List<SimulationResult> results, String selectedName) {
        this.results = results;
        this.selectedName = selectedName;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (results.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Font labelFont = getFont().deriveFont(Font.PLAIN, 11.5f);
        Font boldFont = labelFont.deriveFont(Font.BOLD);
        g2.setFont(labelFont);
        FontMetrics fm = g2.getFontMetrics();

        int labelWidth = 0;
        for (SimulationResult r : results) labelWidth = Math.max(labelWidth, fm.stringWidth(shortName(r)));

        int legendHeight = 22;
        int left = 10 + labelWidth + 8, right = 46, top = legendHeight + 8, bottom = 6;
        int chartWidth = getWidth() - left - right;
        int rowHeight = (getHeight() - top - bottom) / results.size();
        int barHeight = Math.max(5, Math.min(12, (rowHeight - 6) / 2));

        double max = 0, bestWaiting = Double.MAX_VALUE;
        for (SimulationResult r : results) {
            max = Math.max(max, r.getAverageTurnaroundTime());
            bestWaiting = Math.min(bestWaiting, r.getAverageWaitingTime());
        }
        if (max == 0) max = 1;

        // Açıklama (legend)
        drawLegend(g2, 10, 6, Palette.WAITING, "Ort. bekleme");
        drawLegend(g2, 120, 6, Palette.TURNAROUND, "Ort. dönüş");
        g2.setColor(Palette.TEXT_MUTED);
        g2.setFont(labelFont);
        String note = "★ en düşük bekleme";
        g2.drawString(note, getWidth() - right - fm.stringWidth(note) + 36, 17);

        for (int i = 0; i < results.size(); i++) {
            SimulationResult r = results.get(i);
            int y = top + i * rowHeight + (rowHeight - 2 * barHeight - 2) / 2;
            boolean selected = r.getAlgorithmName().equals(selectedName);
            boolean best = Math.abs(r.getAverageWaitingTime() - bestWaiting) < 1e-9;

            if (selected) {
                g2.setColor(new java.awt.Color(0xEEF3F9));
                g2.fillRect(2, top + i * rowHeight, getWidth() - 4, rowHeight);
            }
            g2.setFont(selected ? boldFont : labelFont);
            g2.setColor(Palette.TEXT);
            String name = shortName(r) + (best ? " ★" : "");
            g2.drawString(name, 10, y + barHeight + fm.getAscent() / 2);

            drawBar(g2, left, y, chartWidth, barHeight, r.getAverageWaitingTime() / max,
                    Palette.WAITING, r.getAverageWaitingTime(), labelFont);
            drawBar(g2, left, y + barHeight + 2, chartWidth, barHeight, r.getAverageTurnaroundTime() / max,
                    Palette.TURNAROUND, r.getAverageTurnaroundTime(), labelFont);
        }

        g2.setColor(Palette.GRID);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(left, top, left, getHeight() - bottom);
        g2.dispose();
    }

    private void drawBar(Graphics2D g2, int x, int y, int fullWidth, int h, double ratio,
                         java.awt.Color color, double value, Font font) {
        int w = Math.max(1, (int) Math.round(fullWidth * ratio));
        g2.setColor(color);
        g2.fillRect(x, y, w, h);
        g2.setFont(font.deriveFont(10.5f));
        g2.setColor(Palette.TEXT_MUTED);
        g2.drawString(String.format(Locale.ROOT, "%.2f", value), x + w + 4, y + h - 1);
    }

    private void drawLegend(Graphics2D g2, int x, int y, java.awt.Color color, String text) {
        g2.setColor(color);
        g2.fillRect(x, y + 2, 12, 12);
        g2.setColor(Palette.TEXT);
        g2.drawString(text, x + 17, y + 12);
    }

    /** Grafikte yer kazanmak için algoritma adının kısa hali. */
    private static String shortName(SimulationResult r) {
        String n = r.getAlgorithmName();
        int p = n.indexOf(" (");
        if (n.startsWith("Öncelik")) return n.contains("Kesmeli") ? "Öncelik-K" : "Öncelik";
        if (n.startsWith("Round Robin")) return "RR " + n.substring(n.indexOf("("));
        return p > 0 ? n.substring(0, p) : n;
    }
}
