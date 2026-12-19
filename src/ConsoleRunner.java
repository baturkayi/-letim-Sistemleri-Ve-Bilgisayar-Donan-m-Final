import java.util.List;
import java.util.Locale;

/**
 * Grafik arayüz olmadan, örnek veriyle tüm algoritmaları çalıştırıp
 * sonuçları terminale yazar.  Çalıştırma: java -cp out ConsoleRunner [quantum]
 */
public class ConsoleRunner {

    public static void main(String[] args) {
        int quantum = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        List<Process> processes = List.of(
                new Process("P1", 0, 7, 3),
                new Process("P2", 2, 4, 1),
                new Process("P3", 4, 1, 4),
                new Process("P4", 5, 4, 2),
                new Process("P5", 6, 3, 5));

        System.out.println("=== CPU Çizelgeleme Simülasyonu ===");
        System.out.println("Proses  Varış  Burst  Öncelik");
        for (Process p : processes) {
            System.out.printf("%-6s  %5d  %5d  %7d%n", p.getId(), p.getArrivalTime(), p.getBurstTime(), p.getPriority());
        }

        System.out.println();
        System.out.printf("%-30s %10s %10s %10s %8s%n", "Algoritma", "Ort.Bekl.", "Ort.Dönüş", "Ort.Yanıt", "Bağlam");
        for (Scheduler.Algorithm a : Scheduler.Algorithm.values()) {
            SimulationResult r = Scheduler.run(a, processes, quantum);
            System.out.printf(Locale.ROOT, "%-30s %10.2f %10.2f %10.2f %8d%n", r.getAlgorithmName(),
                    r.getAverageWaitingTime(), r.getAverageTurnaroundTime(), r.getAverageResponseTime(),
                    r.getContextSwitches());
            System.out.println("    Gantt: " + r.getGantt());
        }
    }
}
