import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ShiftManager {
    private final ScheduledExecutorService scheduler;
    private final List<Consultant> dayShiftConsultants;
    private final List<Consultant> nightShiftConsultants;

    private volatile boolean systemRunning = true;
    private ExecutorService currentDayPool;
    private ExecutorService currentNightPool;

    /**
     * Creates an instance of ShiftManager
     * @param dayShiftConsultants is the list of consultants for day shifts
     * @param nightShiftConsultants is the list of consultants for night shifts
     */
    public ShiftManager(List<Consultant> dayShiftConsultants, List<Consultant> nightShiftConsultants) {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.dayShiftConsultants = dayShiftConsultants;
        this.nightShiftConsultants = nightShiftConsultants;
    }

    /**
     * Starts the shift scheduling .
     * Uses scheduled thread pool to schedule day and night shifts
     */
    public void start(){
        System.out.println(">>> Shift manager started.");
        scheduler.scheduleAtFixedRate(
                () -> startShift(dayShiftConsultants, Shift.DAY),
                0,
                24,
                TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(
                () -> startShift(nightShiftConsultants, Shift.NIGHT),
                12,
                24,
                TimeUnit.SECONDS);
    }

    /**
     * Starts a particular shift
     * @param consultants is the list of consultants for that particular shift
     * @param shift is the enum to determine the current shift
     */
    public void startShift(List<Consultant> consultants, Shift shift){
        if (!systemRunning) return;

        System.out.println("\n>>> " + shift + " SHIFT STARTING.");
        ExecutorService consultantsPool = Executors.newFixedThreadPool(consultants.size());

        if (shift == Shift.DAY) {
            currentDayPool = consultantsPool;
        } else {
            currentNightPool = consultantsPool;
        }

        consultants.get(0).setShiftStartTime();
        for (Consultant consultant  : consultants){
            consultant.startShift();
            consultantsPool.submit(consultant);
        }

        scheduler.schedule(
                () -> endShift(consultants, consultantsPool, shift, consultants.get(0).getMetrics()),
                12,
                TimeUnit.SECONDS
        );
    }

    /**
     * Ends a particular shift
     * @param consultants is the list of consultants for that particular shift
     * @param pool executor pool used to submit the consultants
     * @param shift is the enum to determine the current shift
     * @param metrics is a shared resource to track shift metrics
     */
    private void endShift(List<Consultant> consultants, ExecutorService pool, Shift shift, ShiftMetrics metrics) {
        System.out.println("\n>>> " + shift + " SHIFT ENDING");

        for (Consultant consultant : consultants) {
            consultant.endShift();
        }
        pool.shutdownNow();
        consultants.get(0).setShiftEndTime();
        printShiftReport(shift, metrics);
    }

    /**
     * Stops the shifts and scheduler when the system is about to terminate
     */
    public void stop() {
        System.out.println("\n>>> Shift manager stopping...");
        systemRunning = false;

        stopConsultants(dayShiftConsultants);
        stopConsultants(nightShiftConsultants);

        scheduler.shutdownNow();

        if (currentDayPool != null) {
            currentDayPool.shutdownNow();
        }
        if (currentNightPool != null) {
            currentNightPool.shutdownNow();
        }

        System.out.println(">>> Shift manager stopped");
    }

    private void stopConsultants(List<Consultant> consultants) {
        for (Consultant consultant : consultants) {
            consultant.endShift();
        }
    }

    private void printShiftReport(Shift shift, ShiftMetrics metrics) {
        System.out.println("\n========================================");
        System.out.println(shift + " SHIFT REPORT");
        System.out.println("========================================");
        System.out.println("Patients treated              : " + metrics.getTotalPatientsTreated());
        System.out.println("Shift duration (ms)           : " + metrics.getTotalTime());
        System.out.println("All patient waiting time (ms) : " + metrics.getTotalWaitingTime());
        System.out.println("Average waiting time (ms)     : " + metrics.getAverageWaitingTime());
        //Since 1 hour is simulated as 1000ms/1s average waiting time is divided by 100 to get the waiting time in hours
        System.out.println("Average waiting time (h)      : " + metrics.getAverageWaitingTime()/1000.0);
        System.out.println("========================================\n");
        metrics.reset();
    }

}
