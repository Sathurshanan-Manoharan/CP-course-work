import java.util.concurrent.TimeUnit;

public class Patient {
    private final String patientID;
    private final Speciality specialityRequired;
    private long arrivalTime;
    private long treatmentStartingTime;

    /**
     * Creates Patient instance
     * @param specialityRequired is the consultancy required by the patient
     */
    public Patient(Speciality specialityRequired) {
        this.patientID = PatientIDGenerator.generateID();
        this.specialityRequired = specialityRequired;
        this.arrivalTime = 0;
    }

    public String getPatientID() {
        return patientID;
    }

    public Speciality getSpecialityRequired() {
        return specialityRequired;
    }

    public void setArrivalTime(){
        this.arrivalTime = System.nanoTime();
    }

    public void setTreatmentStartingTime() {
        this.treatmentStartingTime = System.nanoTime();
    }

    public long getWaitingTime(){
        long duration = treatmentStartingTime - arrivalTime;
        return TimeUnit.NANOSECONDS.toMillis(duration);
    }
}
