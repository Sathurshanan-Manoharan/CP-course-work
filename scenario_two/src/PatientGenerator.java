import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class PatientGenerator implements Runnable{
    private final BlockingQueue<Patient> paediatricQueue;
    private final BlockingQueue<Patient> surgeonQueue;
    private final BlockingQueue<Patient> cardiologistQueue;
    private final Random random = new Random();

    private volatile boolean running = true;
    private static final int MAX_INTERVAL = 200; //In ms
    private static final int MIN_INTERVAL = 50; //In ms

    /**
     * Creates an instance of PatientGenerator
     * @param paediatricQueue is the queue that stores patients that need paediatric consultancy
     * @param surgeonQueue is the queue that stores patients that need surgeon consultancy
     * @param cardiologistQueue is the queue that stores patients that need cardiologist consultancy
     */
    public PatientGenerator(BlockingQueue<Patient> paediatricQueue,
                            BlockingQueue<Patient> surgeonQueue,
                            BlockingQueue<Patient> cardiologistQueue) {
        this.paediatricQueue = paediatricQueue;
        this.surgeonQueue = surgeonQueue;
        this.cardiologistQueue = cardiologistQueue;
    }

    @Override
    public void run() {
        System.out.println(">>> Patient generator started.");
        while (running){
            try {
                int delayTime = random.nextInt(MIN_INTERVAL, MAX_INTERVAL);
                Thread.sleep(delayTime);

                Patient patient = new Patient(Speciality.randomSpeciality());

                patient.setArrivalTime();
                if (patient.getSpecialityRequired() == Speciality.SURGEON){
                    surgeonQueue.put(patient);
                } else if (patient.getSpecialityRequired() == Speciality.CARDIOLOGIST) {
                    cardiologistQueue.put(patient);
                } else if (patient.getSpecialityRequired() == Speciality.PAEDIATRICIAN){
                    paediatricQueue.put(patient);
                }

                System.out.println("     " + patient.getPatientID() + " created to consult a " + patient.getSpecialityRequired());

            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println(">>> Patient generator stopped.");
    }

    public void stop(){
        running = false;
    }
}
