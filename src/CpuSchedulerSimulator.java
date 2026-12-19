import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * CPU Çizelgeleme Simülatörü – ana pencere.
 *
 * Kullanıcı proses listesini (varış, çalışma süresi, öncelik) girer, algoritmayı seçer
 * ve "Simüle Et" düğmesine basar. Program Gantt şemasını adım adım çizer,
 * her prosesin bekleme/dönüş/yanıt sürelerini hesaplar ve tüm algoritmaları karşılaştırır.
 *
 * Çalıştırma:  java -cp out CpuSchedulerSimulator          (grafik arayüz)
 *              java -cp out CpuSchedulerSimulator --konsol  (yalnızca terminal çıktısı)
 */
public class CpuSchedulerSimulator extends JFrame {

    private final DefaultTableModel processModel;
    private final JTable processTable;
    private final JComboBox<Scheduler.Algorithm> algorithmBox = new JComboBox<>(Scheduler.Algorithm.values());
    private final JSpinner quantumSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 50, 1));
    private final JCheckBox animateBox = new JCheckBox("Adım adım animasyon", true);
    private final JButton runButton = new JButton("▶  Simüle Et");

    private final GanttPanel ganttPanel = new GanttPanel();
    private final ComparisonChartPanel chartPanel = new ComparisonChartPanel();
    private final DefaultTableModel resultModel;

    private final JLabel avgWaitingLabel = metricValue();
    private final JLabel avgTurnaroundLabel = metricValue();
    private final JLabel avgResponseLabel = metricValue();
    private final JLabel utilizationLabel = metricValue();
    private final JLabel switchesLabel = metricValue();

    private Timer animationTimer;
    private final Random random = new Random();

    public CpuSchedulerSimulator() {
        super("CPU Çizelgeleme Simülatörü – UYB207 İşletim Sistemleri");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // --- Proses girdi tablosu ---
        processModel = new DefaultTableModel(new Object[]{"Proses", "Varış", "Çalışma (Burst)", "Öncelik"}, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? String.class : Integer.class; }
        };
        processTable = new JTable(processModel);
        processTable.setRowHeight(22);
        centerColumns(processTable);
        loadSampleData();

        // --- Sonuç tablosu ---
        resultModel = new DefaultTableModel(new Object[]{
                "Proses", "Varış", "Burst", "Öncelik", "Başlama", "Bitiş", "Dönüş", "Bekleme", "Yanıt"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable resultTable = new JTable(resultModel);
        resultTable.setRowHeight(21);
        centerColumns(resultTable);

        // --- Yerleşim ---
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.add(buildInputPanel(), BorderLayout.CENTER);
        top.add(buildControlPanel(), BorderLayout.EAST);

        JPanel ganttWrapper = new JPanel(new BorderLayout());
        ganttWrapper.setBorder(titled("Gantt Şeması"));
        ganttWrapper.add(ganttPanel);

        JPanel resultsWrapper = new JPanel(new BorderLayout());
        resultsWrapper.setBorder(titled("Proses Sonuçları"));
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setPreferredSize(new Dimension(600, 220));
        resultsWrapper.add(resultScroll);

        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setBorder(titled("Algoritma Karşılaştırması (aynı girdiyle)"));
        chartWrapper.add(chartPanel);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 0));
        bottom.add(resultsWrapper);
        bottom.add(chartWrapper);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(ganttWrapper, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(top, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);

        // --- Olaylar ---
        runButton.addActionListener(e -> runSimulation());
        algorithmBox.addActionListener(e ->
                quantumSpinner.setEnabled(algorithmBox.getSelectedItem() == Scheduler.Algorithm.ROUND_ROBIN));
        algorithmBox.setSelectedItem(Scheduler.Algorithm.ROUND_ROBIN);

        setSize(1180, 650);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    //  Paneller
    // ------------------------------------------------------------------

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(titled("Prosesler (hücreye çift tıklayarak düzenleyin)"));
        JScrollPane scroll = new JScrollPane(processTable);
        scroll.setPreferredSize(new Dimension(560, 150));
        panel.add(scroll, BorderLayout.CENTER);

        JButton add = new JButton("Proses Ekle");
        JButton remove = new JButton("Seçileni Sil");
        JButton randomize = new JButton("Rastgele Üret");
        JButton sample = new JButton("Örnek Veri");
        add.addActionListener(e -> addProcess(0, 1 + random.nextInt(8), 1 + random.nextInt(5)));
        remove.addActionListener(e -> removeSelected());
        randomize.addActionListener(e -> randomData());
        sample.addActionListener(e -> loadSampleData());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(add);
        buttons.add(remove);
        buttons.add(randomize);
        buttons.add(sample);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildControlPanel() {
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(titled("Ayarlar ve Ortalamalar"));
        controls.setPreferredSize(new Dimension(500, 200));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        row1.add(new JLabel("Algoritma:"));
        algorithmBox.setPreferredSize(new Dimension(230, 26));
        row1.add(algorithmBox);
        row1.add(new JLabel("Quantum:"));
        quantumSpinner.setPreferredSize(new Dimension(55, 26));
        row1.add(quantumSpinner);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        runButton.setFont(runButton.getFont().deriveFont(Font.BOLD, 13f));
        runButton.setPreferredSize(new Dimension(150, 30));
        row2.add(runButton);
        row2.add(animateBox);

        JPanel metrics = new JPanel(new GridLayout(2, 5, 6, 0));
        metrics.setBorder(BorderFactory.createEmptyBorder(6, 8, 2, 8));
        for (String s : new String[]{"Ort. Bekleme", "Ort. Dönüş", "Ort. Yanıt", "CPU Kullanımı", "Bağlam Değ."}) {
            JLabel l = new JLabel(s, SwingConstants.CENTER);
            l.setForeground(Palette.TEXT_MUTED);
            l.setFont(l.getFont().deriveFont(11.5f));
            metrics.add(l);
        }
        metrics.add(avgWaitingLabel);
        metrics.add(avgTurnaroundLabel);
        metrics.add(avgResponseLabel);
        metrics.add(utilizationLabel);
        metrics.add(switchesLabel);

        for (JPanel p : new JPanel[]{row1, row2, metrics}) {
            p.setAlignmentX(Component.LEFT_ALIGNMENT);
            controls.add(p);
        }
        controls.add(Box.createVerticalGlue());
        return controls;
    }

    // ------------------------------------------------------------------
    //  Simülasyon
    // ------------------------------------------------------------------

    private void runSimulation() {
        if (processTable.isEditing()) processTable.getCellEditor().stopCellEditing();
        List<Process> processes;
        try {
            processes = readProcesses();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hatalı girdi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Scheduler.Algorithm algorithm = (Scheduler.Algorithm) algorithmBox.getSelectedItem();
        int quantum = (Integer) quantumSpinner.getValue();
        SimulationResult result = Scheduler.run(algorithm, processes, quantum);

        // Aynı girdiyle tüm algoritmaları çalıştırıp karşılaştır
        List<SimulationResult> all = new ArrayList<>();
        for (Scheduler.Algorithm a : Scheduler.Algorithm.values()) all.add(Scheduler.run(a, processes, quantum));
        chartPanel.setResults(all, result.getAlgorithmName());

        List<String> order = new ArrayList<>();
        for (Process p : processes) order.add(p.getId());
        ganttPanel.setResult(result, order);
        showMetrics(result);

        if (animationTimer != null) animationTimer.stop();
        if (!animateBox.isSelected()) {
            fillResultTable(result, Double.MAX_VALUE);
            return;
        }

        // Animasyon: Gantt şeması zaman ilerledikçe çizilir, biten prosesler tabloya düşer
        int total = result.getTotalTime();
        double step = Math.max(0.05, total / 120.0);
        double[] t = {0};
        runButton.setEnabled(false);
        ganttPanel.setVisibleTime(0);
        fillResultTable(result, 0);
        animationTimer = new Timer(25, e -> {
            t[0] = Math.min(total, t[0] + step);
            ganttPanel.setVisibleTime(t[0]);
            fillResultTable(result, t[0]);
            if (t[0] >= total) {
                ((Timer) e.getSource()).stop();
                runButton.setEnabled(true);
            }
        });
        animationTimer.start();
    }

    /** Tablodaki prosesleri okur ve doğrular. */
    private List<Process> readProcesses() {
        List<Process> list = new ArrayList<>();
        for (int r = 0; r < processModel.getRowCount(); r++) {
            Object id = processModel.getValueAt(r, 0);
            String name = (id == null || id.toString().isBlank()) ? "P" + (r + 1) : id.toString().trim();
            list.add(new Process(name, intAt(r, 1, name, "varış"), intAt(r, 2, name, "çalışma süresi"),
                    intAt(r, 3, name, "öncelik")));
        }
        if (list.isEmpty()) throw new IllegalArgumentException("En az bir proses ekleyin.");
        return list;
    }

    private int intAt(int row, int col, String name, String field) {
        Object v = processModel.getValueAt(row, col);
        if (v == null) throw new IllegalArgumentException(name + ": " + field + " boş bırakılamaz.");
        try {
            return Integer.parseInt(v.toString().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + ": " + field + " tam sayı olmalı.");
        }
    }

    private void showMetrics(SimulationResult r) {
        avgWaitingLabel.setText(fmt(r.getAverageWaitingTime()));
        avgTurnaroundLabel.setText(fmt(r.getAverageTurnaroundTime()));
        avgResponseLabel.setText(fmt(r.getAverageResponseTime()));
        utilizationLabel.setText(String.format(Locale.ROOT, "%%%.1f", r.getCpuUtilization()));
        switchesLabel.setText(String.valueOf(r.getContextSwitches()));
    }

    /** Zaman 'now' anına kadar bitmiş proseslerin sonuçlarını gösterir; diğerleri "…" kalır. */
    private void fillResultTable(SimulationResult r, double now) {
        resultModel.setRowCount(0);
        for (ProcessResult pr : r.getResults()) {
            Process p = pr.getProcess();
            boolean started = pr.getFirstStartTime() <= now;
            boolean done = pr.getCompletionTime() <= now;
            resultModel.addRow(new Object[]{
                    p.getId(), p.getArrivalTime(), p.getBurstTime(), p.getPriority(),
                    started ? pr.getFirstStartTime() : "…",
                    done ? pr.getCompletionTime() : "…",
                    done ? pr.getTurnaroundTime() : "…",
                    done ? pr.getWaitingTime() : "…",
                    started ? pr.getResponseTime() : "…"});
        }
        if (r.getTotalTime() <= now) {
            resultModel.addRow(new Object[]{"Ort.", "", "", "", "", "",
                    fmt(r.getAverageTurnaroundTime()), fmt(r.getAverageWaitingTime()), fmt(r.getAverageResponseTime())});
        }
    }

    // ------------------------------------------------------------------
    //  Veri işlemleri
    // ------------------------------------------------------------------

    private void loadSampleData() {
        processModel.setRowCount(0);
        int[][] sample = {{0, 7, 3}, {2, 4, 1}, {4, 1, 4}, {5, 4, 2}, {6, 3, 5}};
        for (int[] s : sample) addProcess(s[0], s[1], s[2]);
    }

    private void randomData() {
        processModel.setRowCount(0);
        int n = 4 + random.nextInt(3);
        for (int i = 0; i < n; i++) addProcess(random.nextInt(10), 1 + random.nextInt(9), 1 + random.nextInt(5));
    }

    private void addProcess(int arrival, int burst, int priority) {
        int next = processModel.getRowCount() + 1;
        processModel.addRow(new Object[]{"P" + next, arrival, burst, priority});
    }

    private void removeSelected() {
        int[] rows = processTable.getSelectedRows();
        for (int i = rows.length - 1; i >= 0; i--) processModel.removeRow(rows[i]);
    }

    // ------------------------------------------------------------------
    //  Görsel yardımcılar
    // ------------------------------------------------------------------

    private static JLabel metricValue() {
        JLabel l = new JLabel("–", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 17f));
        l.setForeground(Palette.TEXT);
        return l;
    }

    private static TitledBorder titled(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xCDD3DA)), title);
        b.setTitleFont(b.getTitleFont() == null ? new Font(Font.SANS_SERIF, Font.BOLD, 12)
                                                : b.getTitleFont().deriveFont(Font.BOLD));
        return b;
    }

    private static void centerColumns(JTable table) {
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    // ------------------------------------------------------------------
    //  Giriş noktası
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--konsol")) {
            ConsoleRunner.main(new String[0]);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) UIManager.setLookAndFeel(info.getClassName());
                }
            } catch (Exception ignored) {
                // Varsayılan görünüm kullanılır
            }
            CpuSchedulerSimulator frame = new CpuSchedulerSimulator();
            frame.setVisible(true);
            if (args.length > 0 && args[0].equals("--otomatik")) frame.runButton.doClick();
        });
    }
}
