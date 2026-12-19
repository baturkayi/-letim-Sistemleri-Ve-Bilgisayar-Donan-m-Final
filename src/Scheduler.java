import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * CPU çizelgeleme algoritmaları.
 *
 * Kesmeli olmayan (non-preemptive) algoritmalarda seçilen proses bitene kadar çalışır.
 * Kesmeli (preemptive) algoritmalarda her zaman biriminde hazır kuyruğu yeniden
 * değerlendirilir; daha uygun bir proses gelirse CPU ondan alınır.
 *
 * Eşitlik durumunda önce varış zamanı, sonra girdi sırası esas alınır.
 */
public final class Scheduler {

    public enum Algorithm {
        FCFS("FCFS (İlk Gelen İlk Çalışır)"),
        SJF("SJF (En Kısa İş Önce)"),
        SRTF("SRTF (Kalan Süresi En Kısa)"),
        PRIORITY("Öncelik (Kesmesiz)"),
        PRIORITY_PREEMPTIVE("Öncelik (Kesmeli)"),
        ROUND_ROBIN("Round Robin");

        private final String displayName;
        Algorithm(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
        @Override public String toString() { return displayName; }
    }

    private Scheduler() { }

    /** Seçilen algoritmayı çalıştırır. quantum yalnızca Round Robin için kullanılır. */
    public static SimulationResult run(Algorithm algorithm, List<Process> processes, int quantum) {
        switch (algorithm) {
            case FCFS:                return fcfs(processes);
            case SJF:                 return sjf(processes);
            case SRTF:                return srtf(processes);
            case PRIORITY:            return priority(processes);
            case PRIORITY_PREEMPTIVE: return priorityPreemptive(processes);
            case ROUND_ROBIN:         return roundRobin(processes, quantum);
            default: throw new IllegalArgumentException("Bilinmeyen algoritma: " + algorithm);
        }
    }

    // ------------------------------------------------------------------
    //  Algoritmalar
    // ------------------------------------------------------------------

    /** FCFS: Hazır kuyruğuna ilk gelen proses CPU'yu alır, bitene kadar çalışır. */
    public static SimulationResult fcfs(List<Process> processes) {
        return simulate(Algorithm.FCFS.getDisplayName(), processes, false,
                Comparator.comparingInt((State s) -> s.process.getArrivalTime())
                          .thenComparingInt(s -> s.index));
    }

    /** SJF (kesmesiz): Hazır prosesler arasından çalışma süresi en kısa olan seçilir. */
    public static SimulationResult sjf(List<Process> processes) {
        return simulate(Algorithm.SJF.getDisplayName(), processes, false,
                Comparator.comparingInt((State s) -> s.process.getBurstTime())
                          .thenComparingInt(s -> s.process.getArrivalTime())
                          .thenComparingInt(s -> s.index));
    }

    /** SRTF (kesmeli SJF): Kalan süresi en kısa olan proses çalışır; yeni gelen daha kısaysa CPU'yu alır. */
    public static SimulationResult srtf(List<Process> processes) {
        return simulate(Algorithm.SRTF.getDisplayName(), processes, true,
                Comparator.comparingInt((State s) -> s.remaining)
                          .thenComparingInt(s -> s.process.getArrivalTime())
                          .thenComparingInt(s -> s.index));
    }

    /** Öncelik (kesmesiz): En yüksek öncelikli (en küçük sayı) proses seçilir, bitene kadar çalışır. */
    public static SimulationResult priority(List<Process> processes) {
        return simulate(Algorithm.PRIORITY.getDisplayName(), processes, false,
                Comparator.comparingInt((State s) -> s.process.getPriority())
                          .thenComparingInt(s -> s.process.getArrivalTime())
                          .thenComparingInt(s -> s.index));
    }

    /** Öncelik (kesmeli): Daha yüksek öncelikli proses gelirse çalışan proses kesilir. */
    public static SimulationResult priorityPreemptive(List<Process> processes) {
        return simulate(Algorithm.PRIORITY_PREEMPTIVE.getDisplayName(), processes, true,
                Comparator.comparingInt((State s) -> s.process.getPriority())
                          .thenComparingInt(s -> s.process.getArrivalTime())
                          .thenComparingInt(s -> s.index));
    }

    /**
     * Round Robin: Her proses en fazla 'quantum' kadar çalışır, bitmezse kuyruğun sonuna döner.
     * Quantum sırasında gelen yeni prosesler, kesilen prosesten önce kuyruğa eklenir.
     */
    public static SimulationResult roundRobin(List<Process> processes, int quantum) {
        if (quantum <= 0) throw new IllegalArgumentException("Zaman dilimi (quantum) en az 1 olmalı");

        List<State> states = createStates(processes);
        List<State> byArrival = new ArrayList<>(states);
        byArrival.sort(Comparator.comparingInt((State s) -> s.process.getArrivalTime())
                                 .thenComparingInt(s -> s.index));

        List<GanttBlock> gantt = new ArrayList<>();
        Deque<State> readyQueue = new ArrayDeque<>();
        int time = 0, next = 0, completed = 0, n = states.size();

        while (completed < n) {
            // Şu ana kadar gelen prosesleri kuyruğa ekle
            while (next < n && byArrival.get(next).process.getArrivalTime() <= time) {
                readyQueue.addLast(byArrival.get(next++));
            }
            if (readyQueue.isEmpty()) {                     // CPU boşta: bir sonraki varışa atla
                int nextArrival = byArrival.get(next).process.getArrivalTime();
                addBlock(gantt, null, time, nextArrival);
                time = nextArrival;
                continue;
            }

            State current = readyQueue.pollFirst();
            if (current.firstStart < 0) current.firstStart = time;
            int runTime = Math.min(quantum, current.remaining);
            addBlock(gantt, current.process.getId(), time, time + runTime);
            time += runTime;
            current.remaining -= runTime;

            // Çalışma sırasında gelenler, kesilen prosesten önce kuyruğa girer
            while (next < n && byArrival.get(next).process.getArrivalTime() <= time) {
                readyQueue.addLast(byArrival.get(next++));
            }
            if (current.remaining > 0) {
                readyQueue.addLast(current);
            } else {
                current.completion = time;
                completed++;
            }
        }
        return buildResult(Algorithm.ROUND_ROBIN.getDisplayName() + " (q=" + quantum + ")", gantt, states);
    }

    // ------------------------------------------------------------------
    //  Ortak simülasyon motoru
    // ------------------------------------------------------------------

    /**
     * Hazır kuyruğundan 'selector' karşılaştırıcısına göre en uygun prosesi seçerek ilerler.
     * preemptive = true ise her zaman biriminde seçim yeniden yapılır.
     */
    private static SimulationResult simulate(String name, List<Process> processes,
                                             boolean preemptive, Comparator<State> selector) {
        List<State> states = createStates(processes);
        List<GanttBlock> gantt = new ArrayList<>();
        int time = 0, completed = 0, n = states.size();

        while (completed < n) {
            // Hazır kuyruğu: gelmiş ve bitmemiş prosesler
            State chosen = null;
            for (State s : states) {
                if (s.remaining > 0 && s.process.getArrivalTime() <= time
                        && (chosen == null || selector.compare(s, chosen) < 0)) {
                    chosen = s;
                }
            }

            if (chosen == null) {                           // CPU boşta: bir sonraki varışa atla
                int nextArrival = Integer.MAX_VALUE;
                for (State s : states) {
                    if (s.remaining > 0) nextArrival = Math.min(nextArrival, s.process.getArrivalTime());
                }
                addBlock(gantt, null, time, nextArrival);
                time = nextArrival;
                continue;
            }

            if (chosen.firstStart < 0) chosen.firstStart = time;
            int runTime = preemptive ? 1 : chosen.remaining; // kesmeliyse 1 birim, değilse sonuna kadar
            addBlock(gantt, chosen.process.getId(), time, time + runTime);
            time += runTime;
            chosen.remaining -= runTime;

            if (chosen.remaining == 0) {
                chosen.completion = time;
                completed++;
            }
        }
        return buildResult(name, gantt, states);
    }

    // ------------------------------------------------------------------
    //  Yardımcılar
    // ------------------------------------------------------------------

    /** Simülasyon sırasında değişen durum (kalan süre, ilk başlama, bitiş). */
    private static final class State {
        final Process process;
        final int index;      // girdi sırası (eşitlik bozucu)
        int remaining;
        int firstStart = -1;
        int completion = -1;

        State(Process process, int index) {
            this.process = process;
            this.index = index;
            this.remaining = process.getBurstTime();
        }
    }

    private static List<State> createStates(List<Process> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("En az bir proses girilmelidir");
        }
        List<State> states = new ArrayList<>();
        for (int i = 0; i < processes.size(); i++) states.add(new State(processes.get(i), i));
        return states;
    }

    /** Gantt'a blok ekler; aynı proses kesintisiz devam ediyorsa son bloğu uzatır. */
    private static void addBlock(List<GanttBlock> gantt, String processId, int start, int end) {
        if (end <= start) return;
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            boolean sameOwner = (processId == null) ? last.isIdle() : processId.equals(last.getProcessId());
            if (sameOwner && last.getEnd() == start) {
                last.extendTo(end);
                return;
            }
        }
        gantt.add(new GanttBlock(processId, start, end));
    }

    private static SimulationResult buildResult(String name, List<GanttBlock> gantt, List<State> states) {
        List<ProcessResult> results = new ArrayList<>();
        for (State s : states) results.add(new ProcessResult(s.process, s.firstStart, s.completion));
        return new SimulationResult(name, gantt, results);
    }
}
