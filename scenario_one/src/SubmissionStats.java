import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class SubmissionStats {
    private final AtomicInteger successfulSubmissions;
    private final AtomicInteger failedSubmissions;
    private long startTime;
    private long endTime;

    /**
     * Creates a SubmissionStats instance and initializes all
     */
    public SubmissionStats() {
        this.successfulSubmissions = new AtomicInteger(0);
        this.failedSubmissions = new AtomicInteger(0);
        this.startTime = 0;
        this.endTime = 0;
    }

    public int getFailedSubmissions() {
        return failedSubmissions.get();
    }

    public int getSuccessfulSubmissions() {
        return successfulSubmissions.get();
    }

    public void increaseSuccessfulSubmissions(){
        successfulSubmissions.incrementAndGet();
    }

    public void increaseFailedSubmissions(){
        failedSubmissions.incrementAndGet();
    }

    public void setStartTime(){
        this.startTime = System.nanoTime(); //NanoTime is used to get more accurate elapsed time.
    }

    public void setEndTime() {
        this.endTime = System.nanoTime();
    }

    /**
     * Calculates the total submissions by adding failed and successful submissions.
     * @return the total no of submissions.
     */
    private int getTotalSubmissions(){
        return failedSubmissions.get() + successfulSubmissions.get();
    }

    /**
     * Calculates and returns the total processing time of the system.
     * @return the total time taken to process the submissions.
     */
    private long getTotalTime(){
        long duration = endTime - startTime;
        return TimeUnit.NANOSECONDS.toMillis(duration);
    }

    /***
     * Calculates and returns the success rate of the system.
     * @return the success rate of the system
     */
    private double getSuccessRate(){
        int total = getTotalSubmissions();
        if (total == 0) {
            return 0.0;
        }
        return ((double) getSuccessfulSubmissions() / total) * 100;
    }

    /**
     * Calculates and returns the throughput of the system.
     * @return the throughput of the system.
     */
    private double getThroughput() {
        long totalTimeMs = getTotalTime();
        if (totalTimeMs == 0) {
            return 0.0;
        }

        double timeInSeconds = totalTimeMs / 1000.0;
        return getTotalSubmissions() / timeInSeconds;
    }

    public void reset(){
        successfulSubmissions.set(0);
        failedSubmissions.set(0);
        startTime = 0;
        endTime = 0;
    }

    public void printResults(){
        System.out.println("\n\n========================================");
        System.out.println("SUBMISSION SYSTEM PERFORMANCE REPORT");
        System.out.println("========================================");
        System.out.println("Total time taken (ms)\t\t\t\t: " + getTotalTime());
        System.out.println("Total students processed\t\t\t: " + getTotalSubmissions());
        System.out.println("Number of successful submissions\t: " + getSuccessfulSubmissions());
        System.out.println("Number of failed submissions\t\t: " + getFailedSubmissions());
        System.out.println("Success Rate percentage\t\t\t\t: " + getSuccessRate());
        System.out.println("Throughput (submissions/sec)\t\t: " + getThroughput());
        System.out.println("\n========================================");

    }
}
