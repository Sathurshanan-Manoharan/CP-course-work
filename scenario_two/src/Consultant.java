import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Consultant implements Runnable{
    private final String consultantID;
    private final Speciality speciality;
    private final Shift shift;
    private final BlockingQueue<Patient> queue;
    private final ShiftMetrics metrics;
    private final ShiftMetrics overallMetrics;

    private volatile boolean onDuty;
    private int treatedCount;

    /**
     * Creates an instance of a Consultant
     * @param speciality is speciality of the consultant
     * @param shift is the shift of the consultant
     * @param queue is the queue specific to the consultant that they will treat
     * @param metrics is a shared resource among consultants to track shift metrics
     * @param overallMetrics is a shared resource among consultants to track overall system metrics
     */
    public Consultant(Speciality speciality, Shift shift, BlockingQueue<Patient> queue,
                      ShiftMetrics metrics, ShiftMetrics overallMetrics) {
        this.consultantID = ConsultantIDGenerator.generateID(speciality);
        this.speciality  = speciality;
        this.shift = shift;
        this.queue = queue;
        this.onDuty = false;
        this.metrics = metrics;
        this.overallMetrics = overallMetrics;
        this.treatedCount = 0;
    }

    @Override
    public void run(){
        System.out.println(">>> " + consultantID + "(" + speciality + ", " + shift + " shift) started working.");
        try {
            while(onDuty && !Thread.currentThread().isInterrupted()){
                Patient patient = queue.poll(500, TimeUnit.MILLISECONDS);
                if (patient != null) {
                    patient.setTreatmentStartingTime();
                    treatPatient(patient);
                }
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
        System.out.println(">>> " + consultantID + " (" + speciality + ", " + shift + " shift) finished shift. Treated - "
                + treatedCount + " patients.");
    }

    /**
     * Method to treat a patient.
     * Increases the treated count and simulates treatment.
     * @param patient object to be treated
     * @throws InterruptedException if interrupted when treating a patient
     */
    public void treatPatient(Patient patient) throws InterruptedException {
        treatedCount++;
        metrics.incrementPatientsTreated();
        metrics.addToWaitingTime(patient.getWaitingTime());
        overallMetrics.incrementPatientsTreated();
        overallMetrics.addToWaitingTime(patient.getWaitingTime());
        System.out.println("    " + consultantID + " treating " + patient.getPatientID());
        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 300));
    }

    public void startShift() {
        this.onDuty = true;
        this.treatedCount = 0;
    }

    // Method to stop the consultant gracefully
    public void endShift() {
        this.onDuty = false;
    }

    public ShiftMetrics getMetrics() {
        return metrics;
    }

    public void setShiftStartTime(){
        metrics.setStartTime();
    }

    public void setShiftEndTime(){
        metrics.setEndTime();
    }

}
