public class ExamSubmissionSimulator {
    public static void main(String[] args) throws InterruptedException {
        int count = 5000;
        int poolSize = Runtime.getRuntime().availableProcessors() * 2;

        System.out.println("===============================================");
        System.out.println("=== Exam Submission System Performance Test ===");
        System.out.println("===============================================");
        System.out.println("Thread Pool Size: " + poolSize);
        System.out.println("Available Processors: " + Runtime.getRuntime().availableProcessors());

        System.out.println("\n>>>> Testing with " + count + " students <<<<");
        NewSubmissionSystem system = new NewSubmissionSystem(poolSize, count);
        system.processSubmissions();
        system.shutdown();
    }
}