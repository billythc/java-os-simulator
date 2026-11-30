# Java OS Simulators

Academic Java project developed during Computer Science studies by Williams William Ikpe. Prepared for portfolio publication.

## Requirements

- JDK 21 (compilation verified with this version)
- Terminal with Bash or Zsh

## MemoryManagementSim

Best-fit memory allocation; additional entry points OSResourceManager and RealTimeSimulator.

From the repository root:

```bash
cd resource-simulations
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out MemorySimulator
```

Run `java -cp out OSResourceManager` or `java -cp out RealTimeSimulator` for the other simulations.

## OSMemorySimulator

Memory allocation schemes and simulated file transfer; generates jobs.txt when absent.

From the repository root:

```bash
cd memory-schemes
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out OSMemorySimulator
```

## Verification

Source compilation was checked using JDK 21. No automated test suite is included.
