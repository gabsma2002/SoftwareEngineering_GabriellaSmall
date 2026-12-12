# Gabriella's Compute Engine
**The compute engine will work towards prime factorization of a certain input n.** N will be continuously divided by prime candidates of 2 up to the square root of N to decompose N into its prime numbers.

***An example of how this compute engine will function:***
N = 84
Output = 2, 2, 3, 7 (2 * 2 * 3 * 7)

## Systems Design Diagram
![System Design Diagram](designimage.png)

## Architecture & API Overview
* **Network API (`project.api.networkapi`):** Coordinates job submission and multi-threaded execution via `MultiThreadedJobProcessingImplementation` and exposes a gRPC server (`ComputeEngineServer`, port `50051`).
* **Conceptual API (`project.api.conceptualapi`):** Computes prime factorizations via `ComputeWorkerImplementation`.
* **Process API (`project.api.processapi`):** Handles file and inline integer input/output via `DataStorageImplementation`, running as a separate gRPC server process (`DataStorageServer`, port `50052`) accessed by the compute server through `GrpcDataStorageClient`.

## Multi-Threading Configuration
* **Network API Implementation:** `MultiThreadedJobProcessingImplementation`
* **Thread Pool Upper Bound (`MAX_THREADS`):** `4` concurrent worker threads (`Executors.newFixedThreadPool(MAX_THREADS)`)
* **Rationale:** Sharing a single fixed thread pool capped at 4 threads across concurrent user requests maximizes CPU utilization for prime factorization tasks on standard multi-core systems while preventing unbounded thread creation and context-switching overhead. Results are collected via `Future<String>` in original input order before writing to storage.

## Running the Distributed gRPC System (3 Processes)
First, build the project and generate the gRPC/Protobuf classes:
```bash
./gradlew build
```

Open **three separate terminals** in the repository root and start each process in order:

1. **Terminal 1 — Data Store Server (`ProcessAPI`, Port `50052`):**
   ```bash
   ./gradlew runDataStorage
   ```
2. **Terminal 2 — Compute Engine Server (`NetworkAPI` + `ConceptualAPI`, Port `50051`):**
   ```bash
   ./gradlew runComputeServer
   ```
3. **Terminal 3 — User Frontend Client:**
   ```bash
   ./gradlew runClient --console=plain
   ```
   Follow the interactive prompts in Terminal 3 to:
   * Choose **Mode `1`** (provide an input file path, e.g., `test/testInputFile.test`) or **Mode `2`** (type a comma- or space-separated list of integers, e.g., `1,15,10,5,2,3,8`).
   * Enter an output file path (e.g., `clientOutput.txt`).
   * Enter an optional output delimiter (or press `Enter` to use the default `,`).

*(Alternative: You can also launch `project.grpc.DataStorageServer`, `project.grpc.ComputeEngineServer`, and `project.grpc.ComputeEngineClient` directly via their `main` methods in your IDE.)*

## Running Tests & Checkstyle
* **Run JUnit 5 test suites (including `GrpcEndToEndIntegrationTest`):**
  ```bash
  ./gradlew check
  ```
* **Run Checkstyle:**
  ```bash
  java -jar /tmp/checkstyle-10.12.6-all.jar -c checkstyle_checks.xml src/ test/
  ```