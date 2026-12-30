import java.util.Random;

public class Student {
    private final int studentID;
    private String name;
    private Random random;

    /**
     * Creates a Student with the given ID and name.
     * @param studentID unique identifier for the student
     * @param name the name of the student
     */
    public Student(int studentID, String name) {
        this.studentID = studentID;
        this.name = name;
        this.random = new Random();
    }

    /**
     * Method to handle exam submissions
     * @return true if successful and false if failed.
     * @throws InterruptedException if it is interrupted during the simulated process delay time.
     */
    public boolean submitExam() throws InterruptedException{
        int processTime = random.nextInt(100);
        System.out.println(">>> Processing student submission for - (Name) : " + this.name + " (ID) : " + this.studentID);
        Thread.sleep(processTime);
        int randomFailurePoint = random.nextInt(100);

        if (randomFailurePoint < 5){
            System.out.println("--- Submission failed for - " + this.name);
            return false;
        }else {
            System.out.println("+++ Submission successful for - " + this.name);
            return true;
        }
    }
}
