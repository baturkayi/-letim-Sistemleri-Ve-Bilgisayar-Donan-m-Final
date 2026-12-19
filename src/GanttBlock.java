/**
 * Gantt şemasındaki tek bir blok: [start, end) aralığında CPU'yu kullanan proses.
 * processId null ise CPU bu aralıkta boştadır (idle).
 */
public class GanttBlock {

    private final String processId;
    private final int start;
    private int end;

    public GanttBlock(String processId, int start, int end) {
        this.processId = processId;
        this.start = start;
        this.end = end;
    }

    public String getProcessId() { return processId; }
    public int getStart()        { return start; }
    public int getEnd()          { return end; }
    public int getLength()       { return end - start; }
    public boolean isIdle()      { return processId == null; }

    /** Aynı prosesin ardışık çalışmasını tek blokta birleştirmek için. */
    void extendTo(int newEnd)    { this.end = newEnd; }

    @Override
    public String toString() {
        return (isIdle() ? "BOŞ" : processId) + "[" + start + "-" + end + "]";
    }
}
