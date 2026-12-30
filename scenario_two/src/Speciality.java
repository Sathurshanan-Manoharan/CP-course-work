import java.util.Random;

public enum Speciality {
    PAEDIATRICIAN,
    SURGEON,
    CARDIOLOGIST;

    private static final Random random = new Random();

    public static Speciality randomSpeciality(){
        return values()[random.nextInt(values().length)];
    }
}
