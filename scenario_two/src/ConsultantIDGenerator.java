import java.util.concurrent.atomic.AtomicInteger;

public class ConsultantIDGenerator {
    private static final AtomicInteger consultantCounter = new AtomicInteger(0);

    public static String generateID(Speciality specialty){
        String prefix = getPrefix(specialty);
        return prefix + String.format("%03d", consultantCounter.incrementAndGet());
    }

    private static String getPrefix(Speciality specialty){
        return switch (specialty) {
            case PAEDIATRICIAN -> "PED";
            case SURGEON -> "SUR";
            case CARDIOLOGIST -> "CAR";
        };
    }
}
