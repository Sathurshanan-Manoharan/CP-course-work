import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {
    public static void main(String[] args) throws InterruptedException{
        //Creating queues
        BlockingQueue<Patient> paediatricQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Patient> surgeonQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Patient> cardiologistQueue = new LinkedBlockingQueue<>();

        //Starting patient generation
        PatientGenerator patientGenerator = new PatientGenerator(paediatricQueue, surgeonQueue, cardiologistQueue);
        ExecutorService patientGeneratorService = Executors.newSingleThreadExecutor();
        patientGeneratorService.submit(patientGenerator);

        //Metrics for shifts and overall system
        ShiftMetrics dayShiftMetrics = new ShiftMetrics();
        ShiftMetrics nightShiftMetrics = new ShiftMetrics();
        ShiftMetrics overallMetrics = new ShiftMetrics();

        //Day Shift
        Consultant consultant1 = new Consultant(Speciality.SURGEON, Shift.DAY, surgeonQueue, dayShiftMetrics, overallMetrics);
        Consultant consultant2 = new Consultant(Speciality.CARDIOLOGIST, Shift.DAY, cardiologistQueue, dayShiftMetrics, overallMetrics);
        Consultant consultant3 = new Consultant(Speciality.PAEDIATRICIAN, Shift.DAY, paediatricQueue, dayShiftMetrics, overallMetrics);

        //Night Shift
        Consultant consultant4 = new Consultant(Speciality.SURGEON, Shift.NIGHT, surgeonQueue, nightShiftMetrics, overallMetrics);
        Consultant consultant5 = new Consultant(Speciality.CARDIOLOGIST, Shift.NIGHT, cardiologistQueue, nightShiftMetrics, overallMetrics);
        Consultant consultant6 = new Consultant(Speciality.PAEDIATRICIAN, Shift.NIGHT, paediatricQueue, nightShiftMetrics, overallMetrics);

        //Shift Manager
        ShiftManager shiftManager = new ShiftManager(List.of(consultant1, consultant2, consultant3),
                List.of(consultant4, consultant5, consultant6));

        shiftManager.start();

        System.out.println("\n========================================");
        System.out.println("HOSPITAL SIMULATION STARTED");
        System.out.println("========================================\n");

        Thread.sleep(40000);

        System.out.println("\n========================================");
        System.out.println("INITIATING SHUTDOWN SEQUENCE");
        System.out.println("========================================\n");

        patientGenerator.stop();
        patientGeneratorService.shutdownNow();

        System.out.println(">>> Waiting for remaining patients to be treated...");
        while (!paediatricQueue.isEmpty() || !surgeonQueue.isEmpty() || !cardiologistQueue.isEmpty()) {
            Thread.sleep(500);
        }
        shiftManager.stop();

        Thread.sleep(2000);

        System.out.println("\n========================================");
        System.out.println(" FINAL PERFORMANCE REPORT");
        System.out.println("========================================");
        System.out.println("Patients treated              : " + overallMetrics.getTotalPatientsTreated());
        System.out.println("All patient waiting time (ms) : " + overallMetrics.getTotalWaitingTime());
        System.out.println("Average waiting time (ms)     : " + overallMetrics.getAverageWaitingTime());
        //Since 1 hour is simulated as 1000ms/1s average waiting time is divided by 100 to get the waiting time in hours
        System.out.println("Average waiting time (h)      : " + overallMetrics.getAverageWaitingTime()/1000.0);
        System.out.println("========================================\n");

        System.out.println("\n========================================");
        System.out.println("APPLICATION TERMINATED SUCCESSFULLY");
        System.out.println("========================================\n");
    }
}