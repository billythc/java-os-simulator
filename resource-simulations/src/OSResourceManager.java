import java.util.*;

public class OSResourceManager {
    private static final int MEM_SIZE = 20;
    private static int[] memory = new int[MEM_SIZE];
    private static Map<Integer, Integer> jobExpirations = new HashMap<>();

    public static void main(String[] args) {
        // Initial Jobs from the prompt table (T1 - T12)
        List<Job> initialJobs = new ArrayList<>();
        initialJobs.add(new Job(1, 1, 2, 7));
        initialJobs.add(new Job(2, 2, 3, 8));
        initialJobs.add(new Job(3, 3, 4, 6));
        initialJobs.add(new Job(4, 4, 3, 6));
        initialJobs.add(new Job(5, 5, 2, 9));
        initialJobs.add(new Job(6, 6, 3, 6));
        initialJobs.add(new Job(7, 7, 2, 6));

        System.out.println("--- Starting OS Resource Simulation ---");

        // Run simulation until Time 12 (when the file needs to be loaded)
        int currentTime = 0;
        while (currentTime <= 16) {
            handleExpirations(currentTime);

            // Allocate initial jobs as they arrive
            for (Job j : initialJobs) {
                if (j.startTime == currentTime) {
                    allocate(j, "Best-Fit", currentTime);
                }
            }

            // FILE MANAGEMENT TASK
            if (currentTime == 12) {
                processFileTransfer();
            }

            currentTime++;
        }
    }

    private static void processFileTransfer() {
        // File Info: 8KB total, stored in specific disk blocks
        int[] diskBlocks = {28, 5, 12, 13, 1, 4};
        int fileSize = 8; // KB

        System.out.println("\n[File Manager] Transferring 8KB file to memory at T=12...");

        // Attempt to allocate 8KB for the file (Job ID 99 for the file)
        Job fileJob = new Job(99, 12, fileSize, 4); // Stays until T=16
        if (!allocate(fileJob, "Best-Fit", 12)) {
            System.out.println("[Alert] Not enough contiguous memory for file! Freeing space...");
            // In a real OS, this would trigger page replacement or compaction
        }
    }

    private static boolean allocate(Job j, String strategy, int time) {
        int startIdx = -1;
        // Simple Best-Fit logic
        int bestSize = Integer.MAX_VALUE;

        for (int i = 0; i <= MEM_SIZE - j.size; i++) {
            if (isBlockFree(i, j.size)) {
                if (j.size < bestSize) {
                    bestSize = j.size;
                    startIdx = i;
                }
            }
        }

        if (startIdx != -1) {
            for (int i = startIdx; i < startIdx + j.size; i++) memory[i] = j.id;
            jobExpirations.put(j.id, time + j.interval);
            System.out.println("T=" + time + ": Allocated ID " + j.id + " (" + j.size + "KB)");
            return true;
        }
        return false;
    }

    private static boolean isBlockFree(int start, int size) {
        for (int i = start; i < start + size; i++) {
            if (memory[i] != 0) return false;
        }
        return true;
    }

    private static void handleExpirations(int time) {
        jobExpirations.entrySet().removeIf(entry -> {
            if (entry.getValue() <= time) {
                for (int i = 0; i < MEM_SIZE; i++) {
                    if (memory[i] == entry.getKey()) memory[i] = 0;
                }
                return true;
            }
            return false;
        });
    }

    static class Job {
        int id, startTime, size, interval;
        Job(int id, int st, int sz, int inv) {
            this.id = id; this.startTime = st; this.size = sz; this.interval = inv;
        }
    }
}