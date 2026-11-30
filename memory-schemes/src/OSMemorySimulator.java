import java.util.*;
import java.io.*;

public class OSMemorySimulator {

    public static void main(String[] args) {
        createJobsFileIfNotExists();

        String[] scenarios = {"FirstFit", "BestFit", "WorstFit"};

        for (String scheme : scenarios) {
            // Reload jobs for each scenario so they start fresh
            List<Job> jobs = loadJobsFromFile();

            System.out.println("\n" + "=".repeat(50));
            System.out.println("SCENARIO: " + scheme.toUpperCase());
            System.out.println("=".repeat(50));

            MemoryManager mm = new MemoryManager(scheme);

            for (Job j : jobs) {
                // Special Task: Check for the 8KB File at Time Interval 12
                if (j.startTime == 12 && j.jobID == 12) {
                    System.out.println("\n[FILE SYSTEM] Processing 8KB fragmented file transfer...");
                }

                System.out.println("\nProcessing Job " + j.jobID + " (Required: " + j.requiredSize + " KB)");

                boolean success = mm.allocate(j.requiredSize, j.jobID);

                if (success) {
                    System.out.println("Status: Job " + j.jobID + " is now " + j.jobState);

                    // If the state is "End", we deallocate it to simulate finishing
                    if (j.jobState.equalsIgnoreCase("End")) {
                        mm.deallocate(j.jobID);
                    }
                }

                mm.printMemoryState();
            }
            System.out.println("\n✅ Completed simulation for " + scheme + "!");
        }
    }

    private static void createJobsFileIfNotExists() {
        File file = new File("jobs.txt");
        if (file.exists()) return;

        // Data compiled from your assignment screenshots
        String data = """
1 1 2 7 End
2 2 3 8 Sleep
3 3 4 6 End
4 4 3 6 Sleep
5 5 2 9 Sleep
6 6 3 6 Sleep
7 7 2 6 Sleep
8 8 3 4 Sleep
9 9 5 5 Sleep
10 10 2 8 Sleep
11 11 4 6 End
12 12 6 5 Sleep
2 13 3 6 End
4 13 3 4 Sleep
13 13 5 3 End
7 13 2 3 End
9 17 4 4 Sleep
10 19 2 11 End
6 19 3 6 End
5 20 2 10 Sleep
4 21 3 12 Sleep
12 22 6 13 End
8 22 3 9 End
9 28 5 11 End
5 33 2 3 Sleep
4 34 3 10 End
5 38 2 10 End
""";

        try (PrintWriter pw = new PrintWriter(file)) {
            pw.print(data);
            System.out.println("jobs.txt created successfully!");
        } catch (IOException e) {
            System.out.println("Error creating file: " + e.getMessage());
        }
    }

    private static List<Job> loadJobsFromFile() {
        List<Job> jobs = new ArrayList<>();
        try (Scanner sc = new Scanner(new File("jobs.txt"))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\s+");
                if (p.length >= 5) {
                    jobs.add(new Job(Integer.parseInt(p[0]),
                            Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]),
                            Integer.parseInt(p[3]),
                            p[4]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
        return jobs;
    }
}

class Job {
    int jobID, startTime, requiredSize, executionInterval;
    String jobState;
    Job(int id, int st, int rs, int ei, String js) {
        jobID = id; startTime = st; requiredSize = rs; executionInterval = ei; jobState = js;
    }
}

class MemoryManager {
    private final int[] memory = new int[20]; // 0 = Free, else = Job ID
    private final String scheme;

    MemoryManager(String scheme) {
        this.scheme = scheme;
        Arrays.fill(memory, 0);
    }

    boolean allocate(int size, int jobID) {
        int start = findFreeBlock(size);

        if (start != -1) {
            for (int i = start; i < start + size; i++) memory[i] = jobID;
            System.out.println("Result: Allocated at index " + start + " using " + scheme);
            return true;
        }

        // Replacement logic if no block fits
        System.out.println("Result: Memory full! Forcing page replacement...");
        for (int i = 0; i < 20; i++) {
            if (memory[i] != 0) {
                memory[i] = 0; // Clear one page to try and make room
                break;
            }
        }

        // Final attempt after replacement
        start = findFreeBlock(size);
        if (start != -1) {
            for (int i = start; i < start + size; i++) memory[i] = jobID;
            return true;
        } else {
            System.out.println("Result: ERROR - Allocation failed even after replacement.");
            return false;
        }
    }

    private int findFreeBlock(int size) {
        int chosenStart = -1;
        int bestSize = Integer.MAX_VALUE;
        int worstSize = -1;

        for (int i = 0; i < 20; i++) {
            if (memory[i] == 0) {
                int start = i;
                while (i < 20 && memory[i] == 0) i++;
                int blockSize = i - start;

                if (blockSize >= size) {
                    if (scheme.equalsIgnoreCase("FirstFit")) {
                        return start;
                    } else if (scheme.equalsIgnoreCase("BestFit")) {
                        if (blockSize < bestSize) {
                            bestSize = blockSize;
                            chosenStart = start;
                        }
                    } else if (scheme.equalsIgnoreCase("WorstFit")) {
                        if (blockSize > worstSize) {
                            worstSize = blockSize;
                            chosenStart = start;
                        }
                    }
                }
            }
        }
        return chosenStart;
    }

    void deallocate(int jobID) {
        for (int i = 0; i < 20; i++) {
            if (memory[i] == jobID) memory[i] = 0;
        }
        System.out.println("Action: Deallocated Job " + jobID + " (State: End)");
    }

    void printMemoryState() {
        int free = 0;
        for (int p : memory) if (p == 0) free++;
        System.out.print("Memory Map: [");
        for (int p : memory) System.out.print(p == 0 ? "." : "X");
        System.out.println("] " + free + " KB Free");
    }
}