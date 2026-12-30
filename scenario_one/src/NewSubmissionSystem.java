import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class NewSubmissionSystem {
    private final int numberOfStudents;
    private final int poolSize;
    private SubmissionStats stats;
    private ExecutorService executor;

    /**
     * Creates a NewSubmissionSystem instance with a specific pool size and students to process
     * @param poolSize the number of threads in the executor pool
     * @param numberOfStudents the total number of student submissions to process
     */
    public NewSubmissionSystem( int poolSize, int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
        this.poolSize = poolSize;
        this.stats = new SubmissionStats();
    }

    /**
     * Processes all student exam submissions concurrently.
     * FixedThreadPool is used to execute tasks.
     */
    public void processSubmissions(){
        executor = Executors.newFixedThreadPool(poolSize);
        CountDownLatch latch = new CountDownLatch(numberOfStudents);

        stats.setStartTime();
        for (int i = 0; i < numberOfStudents; i++) {
            final int id = i;
            executor.execute(() -> {
                Student student = new Student((id+1001), "Student_" + String.format("%05d", id+1001));
                try {
                    if (student.submitExam()){
                        stats.increaseSuccessfulSubmissions();
                    }else {
                        stats.increaseFailedSubmissions();
                    }
                }catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                }finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
            stats.setEndTime();
            System.out.println("=========== All submissions completed ===========");
            stats.printResults();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Shuts down the submission system.
     * @throws InterruptedException if interrupted while awaiting executor termination
     */
    public void shutdown() throws InterruptedException {
        System.out.println("Shutting down..");
        executor.shutdown();
        if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Forcing shutdown...");
            executor.shutdownNow();
        }
        stats.reset();
        System.out.println("Submission System shut down successfully");
    }
}
