import java.util.List;

/**
 * Algoritmaları ders kitabındaki (Silberschatz, Operating System Concepts)
 * bilinen örneklerle doğrular. JUnit gerektirmez.
 *
 * Çalıştırma:  javac -d out src/*.java test/*.java && java -cp out SchedulerTest
 */
public class SchedulerTest {

    private static int failures = 0;

    public static void main(String[] args) {
        // FCFS: P1=24, P2=3, P3=3 (hepsi t=0) -> bekleme 0, 24, 27 -> ortalama 17
        List<Process> fcfs = List.of(new Process("P1", 0, 24, 1), new Process("P2", 0, 3, 1),
                                     new Process("P3", 0, 3, 1));
        check("FCFS ort. bekleme", Scheduler.fcfs(fcfs).getAverageWaitingTime(), 17.0);

        // SJF: 6, 8, 7, 3 (hepsi t=0) -> sıra P4,P1,P3,P2 -> ortalama bekleme 7
        List<Process> sjf = List.of(new Process("P1", 0, 6, 1), new Process("P2", 0, 8, 1),
                                    new Process("P3", 0, 7, 1), new Process("P4", 0, 3, 1));
        check("SJF ort. bekleme", Scheduler.sjf(sjf).getAverageWaitingTime(), 7.0);

        // SRTF: (0,8) (1,4) (2,9) (3,5) -> ortalama bekleme 26/4 = 6.5
        List<Process> srtf = List.of(new Process("P1", 0, 8, 1), new Process("P2", 1, 4, 1),
                                     new Process("P3", 2, 9, 1), new Process("P4", 3, 5, 1));
        SimulationResult srtfResult = Scheduler.srtf(srtf);
        check("SRTF ort. bekleme", srtfResult.getAverageWaitingTime(), 6.5);
        check("SRTF Gantt", srtfResult.getGantt().toString(), "[P1[0-1], P2[1-5], P4[5-10], P1[10-17], P3[17-26]]");

        // Öncelik: burst 10,1,2,1,5 öncelik 3,1,4,5,2 (hepsi t=0) -> ortalama bekleme 8.2
        List<Process> pri = List.of(new Process("P1", 0, 10, 3), new Process("P2", 0, 1, 1),
                                    new Process("P3", 0, 2, 4), new Process("P4", 0, 1, 5),
                                    new Process("P5", 0, 5, 2));
        check("Öncelik ort. bekleme", Scheduler.priority(pri).getAverageWaitingTime(), 8.2);

        // Round Robin q=4: 24, 3, 3 -> bekleme 6, 4, 7 -> ortalama 17/3
        SimulationResult rr = Scheduler.roundRobin(fcfs, 4);
        check("RR ort. bekleme", rr.getAverageWaitingTime(), 17.0 / 3);
        check("RR Gantt", rr.getGantt().toString(), "[P1[0-4], P2[4-7], P3[7-10], P1[10-30]]");

        // Boşta kalma: P1 (0,2), P2 (5,3) -> 2-5 arası CPU boş
        SimulationResult idle = Scheduler.fcfs(List.of(new Process("P1", 0, 2, 1), new Process("P2", 5, 3, 1)));
        check("Boşta kalma Gantt", idle.getGantt().toString(), "[P1[0-2], BOŞ[2-5], P2[5-8]]");
        check("CPU kullanımı", idle.getCpuUtilization(), 62.5);

        System.out.println(failures == 0 ? "\nTüm testler başarılı." : "\n" + failures + " test başarısız!");
        if (failures > 0) System.exit(1);
    }

    private static void check(String name, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) < 1e-9;
        report(name, ok, String.valueOf(actual), String.valueOf(expected));
    }

    private static void check(String name, String actual, String expected) {
        report(name, actual.equals(expected), actual, expected);
    }

    private static void report(String name, boolean ok, String actual, String expected) {
        if (ok) {
            System.out.println("[OK]   " + name + " = " + actual);
        } else {
            failures++;
            System.out.println("[HATA] " + name + ": beklenen " + expected + ", bulunan " + actual);
        }
    }
}
