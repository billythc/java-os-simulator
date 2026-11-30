import java.util.*;

class Job {
    int id, startTime, size, interval;
    boolean completed = false;

    public Job(int id, int startTime, int size, int interval) {
        this.id = id;
        this.startTime = startTime;
        this.size = size;
        this.interval = interval;
    }
}

public class MemorySimulator {
    private static final int TOTAL_MEMORY = 20;

    public static void main(String[] args) {
        // Adding a subset of jobs from the table to demonstrate
        List<Job> jobs = new ArrayList<>();
        // Complete job list from table
        jobs.add(new Job(1, 1, 2, 7));
        jobs.add(new Job(2, 2, 3, 8));
        jobs.add(new Job(3, 3, 4, 6));
        jobs.add(new Job(4, 4, 3, 6));
        jobs.add(new Job(5, 5, 2, 9));
        jobs.add(new Job(6, 6, 3, 6));
        jobs.add(new Job(7, 7, 2, 6));
        jobs.add(new Job(8, 8, 3, 4));
        jobs.add(new Job(9, 9, 5, 5));
        jobs.add(new Job(10, 10, 2, 8));
        jobs.add(new Job(11, 11, 4, 6));
        jobs.add(new Job(12, 12, 6, 5));
// The 're-run' jobs from the second table
        jobs.add(new Job(2, 13, 3, 6));
        jobs.add(new Job(4, 13, 3, 4));
        jobs.add(new Job(13, 13, 5, 3));
        jobs.add(new Job(7, 13, 2, 3));
        jobs.add(new Job(9, 17, 4, 4));
        jobs.add(new Job(10, 19, 2, 11));
        jobs.add(new Job(6, 19, 3, 6));
        jobs.add(new Job(5, 20, 2, 10));
        jobs.add(new Job(4, 21, 3, 12));
        jobs.add(new Job(12, 22, 6, 13));
        jobs.add(new Job(8, 22, 3, 9));
        jobs.add(new Job(9, 28, 5, 11));
        jobs.add(new Job(5, 33, 2, 3));
        jobs.add(new Job(4, 34, 3, 10));
        jobs.add(new Job(5, 38, 2, 10));
        System.out.println("--- Running Best-Fit Simulation ---");
        runSimulation("Best-Fit", jobs);
    }

    public static void runSimulation(String strategy, List<Job> jobs) {
        int[] memory = new int[TOTAL_MEMORY]; // 0 means empty
        Map<Integer, Integer> expiryTimes = new HashMap<>();
        int currentTime = 0;
        int completedCount = 0;

        while (completedCount < jobs.size() || !expiryTimes.isEmpty()) {
            // 1. Deallocate expired jobs
            Iterator<Map.Entry<Integer, Integer>> it = expiryTimes.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Integer, Integer> entry = it.next();
                if (entry.getValue() <= currentTime) {
                    clearMemory(memory, entry.getKey());
                    it.remove();
                }
            }

            // 2. Try to allocate jobs arriving now
            for (Job j : jobs) {
                if (j.startTime == currentTime && !j.completed) {
                    int startIdx = findSpace(memory, j.size, strategy);
                    if (startIdx != -1) {
                        allocateMemory(memory, startIdx, j.size, j.id);
                        expiryTimes.put(j.id, currentTime + j.interval);
                        j.completed = true;
                        completedCount++;
                        System.out.println("Time " + currentTime + ": Allocated Job " + j.id);
                    } else {
                        System.out.println("Time " + currentTime + ": Job " + j.id + " WAITING (No Space)");
                    }
                }
            }
            currentTime++;
            if (currentTime > 50) break; // Safety break
        }

        System.out.println("\nFinal Memory State: " + Arrays.toString(memory));
    }

    private static int findSpace(int[] memory, int size, String strategy) {
        List<int[]> holes = new ArrayList<>();
        int start = -1;

        // Find all available holes
        for (int i = 0; i < TOTAL_MEMORY; i++) {
            if (memory[i] == 0) {
                if (start == -1) start = i;
            } else {
                if (start != -1) {
                    holes.add(new int[]{start, i - start});
                    start = -1;
                }
            }
        }
        if (start != -1) holes.add(new int[]{start, TOTAL_MEMORY - start});

        // Filter holes that are big enough
        holes.removeIf(h -> h[1] < size);
        if (holes.isEmpty()) return -1;

        // Apply Strategy
        if (strategy.equals("First-Fit")) return holes.get(0)[0];

        if (strategy.equals("Best-Fit")) {
            holes.sort(Comparator.comparingInt(h -> h[1]));
            return holes.get(0)[0];
        }

        if (strategy.equals("Worst-Fit")) {
            holes.sort((a, b) -> b[1] - a[1]);
            return holes.get(0)[0];
        }

        return -1;
    }

    private static void allocateMemory(int[] mem, int start, int size, int id) {
        for (int i = start; i < start + size; i++) mem[i] = id;
    }

    private static void clearMemory(int[] mem, int id) {
        for (int i = 0; i < mem.length; i++) {
            if (mem[i] == id) mem[i] = 0;
        }
    }
}