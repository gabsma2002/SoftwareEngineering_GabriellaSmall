# Gabriella's Compute Engine
**The compute engine will work towards prime factorization of a certain input n.** N will be continuously divided by prime candidates of 2 up to the square root of N to decompose N into its prime numbers.

***An example of how this compute engine will function:***
N = 84
Output = 2, 2, 3, 7 (2 * 2 * 3 * 7)

## Systems Design Diagram
![System Design Diagram](designimage.png)

## Multi-Threading Configuration
* **Network API Implementation:** `MultiThreadedJobProcessingImplementation`
* **Thread Pool Upper Bound (`MAX_THREADS`):** `4` concurrent worker threads (`Executors.newFixedThreadPool(MAX_THREADS)`)
* **Rationale:** Capping the fixed thread pool at 4 threads balances CPU utilization for prime factorization tasks on standard multi-core systems while preventing thread-contention overhead when multiple users submit concurrent jobs. Output ordering is preserved by collecting `Future<String>` results in input order before writing to storage.

