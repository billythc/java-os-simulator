import java.util.*;

class RealTimeProcess {
    int id, arrivalTime, relativeDeadline, period, serviceTime;
    int nextDeadline, remainingService;
    List<Integer> finishTimes = new ArrayList<>();

    public RealTimeProcess(int id, int arrivalTime, int relativeDeadline, int period, int serviceTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.relativeDeadline = relativeDeadline;
        this.period = period;
        this.serviceTime = serviceTime;
        this.nextDeadline = arrivalTime + relativeDeadline;
        this.remainingService = serviceTime;
    }

    public void resetForNewPeriod(int currentTime) {
        this.remainingService = this.serviceTime;
        this.nextDeadline = currentTime + this.relativeDeadline;
    }
}

public class RealTimeSimulator {

    public static void main(String[] args) {
        // Data from prompt: Process#, Arrival, Deadline, Period
        // Service times (ms) are estimated based on  "Service Time"
        List<RealTimeProcess> processes = new ArrayList<>();
        processes.add(new RealTimeProcess(1, 0, 8, 12, 3));
        processes.add(new RealTimeProcess(2, 0, 10, 20, 4));
        processes.add(new RealTimeProcess(3, 0, 10, 25, 4));
        processes.add(new RealTimeProcess(4, 0, 15, 28, 5));
        processes.add(new RealTimeProcess(5, 0, 20, 32, 6));

        System.out.println("=== Starting Real-Time Scheduling Simulation ===");

        // Here we can change "EDF" to "RM" or "DM" to test different policies
        runSimulation("EDF", new ArrayList<>(processes), 500);
    }

    public static void runSimulation(String policy, List<RealTimeProcess> procList, int maxTime) {
        int currentTime = 0;
        int totalCpuBusy = 0;
        boolean failed = false;

        while (currentTime < maxTime) {
            // 1. Refresh processes that hit a new period
            for (RealTimeProcess p : procList) {
                if (currentTime > 0 && currentTime % p.period == 0) {
                    p.resetForNewPeriod(currentTime);
                }
            }

            // 2. Select  best process to run based on our policy
            RealTimeProcess currentJob = null;
            for (RealTimeProcess p : procList) {
                if (p.remainingService > 0) {
                    if (currentJob == null || isHigherPriority(p, currentJob, policy)) {
                        currentJob = p;
                    }
                }
            }

            // 3. Execute
            if (currentJob != null) {
                currentJob.remainingService--;
                totalCpuBusy++;

                // Check if we just finished the job
                if (currentJob.remainingService == 0) {
                    currentJob.finishTimes.add(currentTime + 1);
                }

                // Check for deadline miss
                if (currentTime + 1 > currentJob.nextDeadline) {
                    System.out.println("\n[!] FAILURE: Process " + currentJob.id +
                            " missed deadline at time " + (currentTime + 1));
                    failed = true;
                    break;
                }
            }

            currentTime++;
        }

        if (!failed) {
            displayResults(procList, totalCpuBusy, maxTime, policy);
        }
    }

    private static boolean isHigherPriority(RealTimeProcess p, RealTimeProcess current, String policy) {
        switch (policy) {
            case "RM": return p.period < current.period;
            case "DM": return p.relativeDeadline < current.relativeDeadline;
            case "EDF": return p.nextDeadline < current.nextDeadline;
            default: return false;
        }
    }

    private static void displayResults(List<RealTimeProcess> processes, int busy, int total, String policy) {
        System.out.println("\n--- " + policy + " Results ---");
        System.out.println("Schedule feasible from 0 to " + total + " units.");
        System.out.printf("CPU Load/Use: %.2f%%\n", ((double) busy / total) * 100);

        for (RealTimeProcess p : processes) {
            System.out.print("Process " + p.id + ": Arrival: " + p.arrivalTime +
                    ", Period: " + p.period + ", Finish Times: ");
            System.out.println(p.finishTimes);
        }
    }
}