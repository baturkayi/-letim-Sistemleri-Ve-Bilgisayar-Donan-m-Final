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

/**
 * Gantt şemasını çizer. Animasyon için 'visibleTime' kadarını gösterir;
 * kırmızı çizgi simülasyondaki o anki zamanı belirtir.
 */
public class GanttPanel extends JPanel {

    private SimulationResult result;
    private List<String> processOrder = new ArrayList<>();
    private double visibleTime = 0;

    public GanttPanel() {
        setPreferredSize(new Dimension(900, 120));
        setBackground(java.awt.Color.WHITE);
    }

    public void setResult(SimulationResult result, List<String> processOrder) {
        this.result = result;
        this.processOrder = processOrder;
        this.visibleTime = result == null ? 0 : result.getTotalTime();
        repaint();
    }

    public void setVisibleTime(double t) {
        this.visibleTime = t;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null) {
            g2.setColor(Palette.TEXT_MUTED);
            g2.setFont(getFont().deriveFont(Font.ITALIC, 13f));
            g2.drawString("Simülasyonu başlatmak için \"Simüle Et\" düğmesine basın.", 16, getHeight() / 2);
            g2.dispose();
            return;
        }

        int left = 16, right = 16, top = 30, barHeight = 46;
        int width = getWidth() - left - right;
        int total = Math.max(1, result.getTotalTime());
        double scale = (double) width / total;

        // Başlık: algoritma ve o anki zaman
        g2.setColor(Palette.TEXT);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g2.drawString(result.getAlgorithmName(), left, 19);
        String clock = "t = " + (int) Math.floor(Math.min(visibleTime, total)) + " / " + total;
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.setColor(Palette.TEXT_MUTED);
        g2.drawString(clock, getWidth() - right - fmTitle.stringWidth(clock), 19);

        // Zemin
        g2.setColor(new java.awt.Color(0xF6F7F9));
        g2.fillRect(left, top, width, barHeight);

        g2.setFont(getFont().deriveFont(Font.BOLD, 12f));
        FontMetrics fm = g2.getFontMetrics();
        List<Integer> ticks = new ArrayList<>();

        for (GanttBlock b : result.getGantt()) {
            if (b.getStart() >= visibleTime) break;
            double shownEnd = Math.min(b.getEnd(), visibleTime);
            int x = left + (int) Math.round(b.getStart() * scale);
            int w = left + (int) Math.round(shownEnd * scale) - x;

            g2.setColor(b.isIdle() ? Palette.IDLE : Palette.forProcess(b.getProcessId(), processOrder));
            g2.fillRect(x, top, w, barHeight);
            g2.setColor(java.awt.Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(x, top, x, top + barHeight);

            String label = b.isIdle() ? "BOŞ" : b.getProcessId();
            if (fm.stringWidth(label) + 6 < w) {
                g2.setColor(b.isIdle() ? Palette.TEXT_MUTED : java.awt.Color.WHITE);
                g2.drawString(label, x + (w - fm.stringWidth(label)) / 2,
                        top + (barHeight + fm.getAscent() - fm.getDescent()) / 2);
            }
            ticks.add(b.getStart());
            if (shownEnd == b.getEnd()) ticks.add(b.getEnd());
        }

        // Zaman ekseni etiketleri (çakışanları atla)
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fmTick = g2.getFontMetrics();
        int lastLabelRight = Integer.MIN_VALUE;
        for (int t : ticks.stream().distinct().sorted().toList()) {
            int x = left + (int) Math.round(t * scale);
            String s = String.valueOf(t);
            int sx = Math.max(left - 2, Math.min(x - fmTick.stringWidth(s) / 2, getWidth() - right - fmTick.stringWidth(s)));
            g2.setColor(Palette.GRID);
            g2.drawLine(x, top + barHeight, x, top + barHeight + 4);
            if (sx > lastLabelRight + 3) {
                g2.setColor(Palette.TEXT_MUTED);
                g2.drawString(s, sx, top + barHeight + 17);
                lastLabelRight = sx + fmTick.stringWidth(s);
            }
        }

        // Animasyon sırasında o anki zaman çizgisi
        if (visibleTime < total) {
            int x = left + (int) Math.round(visibleTime * scale);
            g2.setColor(Palette.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x, top - 4, x, top + barHeight + 4);
        }
        g2.dispose();
    }
}
