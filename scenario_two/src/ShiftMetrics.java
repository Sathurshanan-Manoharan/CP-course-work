import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ShiftMetrics {
    private final AtomicInteger totalPatientsTreated = new AtomicInteger(0);
    private final AtomicLong totalWaitingTime = new AtomicLong(0);
    private long startTime = 0;
    private long endTime = 0;

    public void incrementPatientsTreated() {
        totalPatientsTreated.incrementAndGet();
    }

    public int getTotalPatientsTreated() {
        return totalPatientsTreated.get();
    }

    public void addToWaitingTime(long waitingTime){
        totalWaitingTime.addAndGet(waitingTime);
    }

    public long getTotalWaitingTime() {
        return totalWaitingTime.get();
    }

    public long getAverageWaitingTime(){
        return totalWaitingTime.get() / totalPatientsTreated.get();
    }

    public void setStartTime(){
        this.startTime = System.nanoTime(); //NanoTime is used to get more accurate elapsed time.
    }

    public void setEndTime() {
        this.endTime = System.nanoTime();
    }

    public long getTotalTime(){
        long duration = endTime - startTime;
        return TimeUnit.NANOSECONDS.toMillis(duration);
    }

    public void reset() {
        totalPatientsTreated.set(0);
        totalWaitingTime.set(0);
        startTime = 0;
        endTime = 0;
    }
}
