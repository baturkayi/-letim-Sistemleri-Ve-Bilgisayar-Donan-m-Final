/**
 * Bir prosesin simülasyon sonundaki ölçümleri.
 *
 *  Dönüş süresi  (Turnaround) = Bitiş zamanı - Varış zamanı
 *  Bekleme süresi (Waiting)   = Dönüş süresi - Çalışma süresi
 *  Yanıt süresi  (Response)   = İlk CPU'ya çıkış - Varış zamanı
 */
public class ProcessResult {

    private final Process process;
    private final int firstStartTime;
    private final int completionTime;

    public ProcessResult(Process process, int firstStartTime, int completionTime) {
        this.process = process;
        this.firstStartTime = firstStartTime;
        this.completionTime = completionTime;
    }

    public Process getProcess()       { return process; }
    public int getFirstStartTime()    { return firstStartTime; }
    public int getCompletionTime()    { return completionTime; }

    public int getTurnaroundTime()    { return completionTime - process.getArrivalTime(); }
    public int getWaitingTime()       { return getTurnaroundTime() - process.getBurstTime(); }
    public int getResponseTime()      { return firstStartTime - process.getArrivalTime(); }
}
