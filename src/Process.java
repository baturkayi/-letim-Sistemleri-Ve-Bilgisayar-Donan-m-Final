/**
 * Bir prosesi (işlemi) temsil eder.
 * Simülasyona girdi olarak verilen değerleri tutar; değiştirilemez.
 */
public class Process {

    private final String id;          // Proses adı (P1, P2, ...)
    private final int arrivalTime;    // Varış zamanı: hazır kuyruğuna girdiği an
    private final int burstTime;      // CPU çalışma süresi (burst time)
    private final int priority;       // Öncelik: küçük sayı = yüksek öncelik

    public Process(String id, int arrivalTime, int burstTime, int priority) {
        if (arrivalTime < 0) throw new IllegalArgumentException(id + ": varış zamanı negatif olamaz");
        if (burstTime <= 0) throw new IllegalArgumentException(id + ": çalışma süresi en az 1 olmalı");
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    public String getId()         { return id; }
    public int getArrivalTime()   { return arrivalTime; }
    public int getBurstTime()     { return burstTime; }
    public int getPriority()      { return priority; }
}
