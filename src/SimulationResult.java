import java.util.Collections;
import java.util.List;

/**
 * Bir algoritmanın tüm çıktısı: Gantt şeması, proses bazında sonuçlar
 * ve ortalama performans ölçütleri.
 */
public class SimulationResult {

    private final String algorithmName;
    private final List<GanttBlock> gantt;
    private final List<ProcessResult> results;   // girdi sırasıyla

    public SimulationResult(String algorithmName, List<GanttBlock> gantt, List<ProcessResult> results) {
        this.algorithmName = algorithmName;
        this.gantt = Collections.unmodifiableList(gantt);
        this.results = Collections.unmodifiableList(results);
    }

    public String getAlgorithmName()        { return algorithmName; }
    public List<GanttBlock> getGantt()      { return gantt; }
    public List<ProcessResult> getResults() { return results; }

    public double getAverageWaitingTime() {
        return results.stream().mapToInt(ProcessResult::getWaitingTime).average().orElse(0);
    }

    public double getAverageTurnaroundTime() {
        return results.stream().mapToInt(ProcessResult::getTurnaroundTime).average().orElse(0);
    }

    public double getAverageResponseTime() {
        return results.stream().mapToInt(ProcessResult::getResponseTime).average().orElse(0);
    }

    /** Simülasyonun bittiği an (son bloğun bitişi). */
    public int getTotalTime() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).getEnd();
    }

    /** CPU kullanım oranı (%) = CPU'nun dolu olduğu süre / toplam süre. */
    public double getCpuUtilization() {
        int total = getTotalTime();
        if (total == 0) return 0;
        int busy = gantt.stream().filter(b -> !b.isIdle()).mapToInt(GanttBlock::getLength).sum();
        return 100.0 * busy / total;
    }

    /** Bağlam değişimi (context switch) sayısı: CPU'da bir prosesten diğerine geçiş. */
    public int getContextSwitches() {
        int count = 0;
        String previous = null;
        for (GanttBlock b : gantt) {
            if (b.isIdle()) continue;
            if (previous != null && !previous.equals(b.getProcessId())) count++;
            previous = b.getProcessId();
        }
        return count;
    }
}
