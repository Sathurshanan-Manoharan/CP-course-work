import java.util.concurrent.atomic.AtomicInteger;

public class PatientIDGenerator {
    private static final AtomicInteger patientCounter = new AtomicInteger(0);

    public static String generateID(){
        return "p" + String.format("%04d", patientCounter.incrementAndGet());
    }
}
