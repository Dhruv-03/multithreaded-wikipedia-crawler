# Multithreaded Wikipedia Crawler

A high-performance multithreaded Wikipedia crawler built using Java, Jsoup, PostgreSQL, and ExecutorService.

The crawler downloads Wikipedia pages concurrently, extracts article metadata, stores the results into PostgreSQL, and benchmarks crawler performance using different thread pool sizes.

Features include:

- Concurrent crawling using ExecutorService
- HTML parsing with Jsoup
- PostgreSQL storage using JDBC
- Retry mechanism for failed requests
- Thread-safe performance metrics using AtomicInteger and AtomicLong
- Benchmarking across multiple thread pool sizes

## Architecture Diagram

![System Architecture](screenshots/architecture.svg)


## Performance Benchmark


The crawler was benchmarked using a dataset of **1000 Wikipedia page titles** while varying the thread pool size. Each benchmark measured:

- Total crawl time
- Throughput (pages/sec)
- Average response time
- Success rate
- Minimum and maximum response time

The objective was to study how thread pool size affects crawling performance.

### Comparison Table

| Thread Pool | Crawl Time (ms) | Avg Response (ms) | Throughput (pages/sec) | Success Rate |
| ----------- | --------------: | ----------------: | ---------------------: | -----------: |
| 1           |         167,366 |                93 |                   5.97 |       99.90% |
| 10          |          42,216 |               140 |                  23.69 |       99.90% |
| 15          |          38,084 |               185 |                  26.26 |       99.90% |
| 20          |          34,914 |               167 |                  28.64 |       99.90% |
| 50          |      **29,568** |               269 |              **33.82** |       99.90% |
| 100         |          31,542 |               429 |                  31.70 |       99.90% |


### Key Findings

- Increasing the thread pool from **1 to 50 threads** reduced total crawl time from **167.4 seconds** to **29.6 seconds**, resulting in a **5.66× speedup over the single-threaded implementation.**

- Maximum throughput was achieved with **50 worker threads**, reaching **33.82 pages/second**.

- Increasing beyond **50 threads** did not improve performance. At **100 threads**, throughput decreased while average response time increased, indicating diminishing returns due to network and server limitations.

- Throughout all experiments the crawler maintained approximately **99.9% crawl success**, demonstrating stable concurrent execution and retry handling.

## Benchmark Analysis

The benchmark demonstrates the trade-off between concurrency and latency.

With a single worker thread, each request completed quickly, but pages were downloaded sequentially, resulting in low overall throughput.

As additional worker threads were introduced, multiple pages were crawled simultaneously, significantly reducing total crawl time and increasing throughput.

However, after approximately 50 worker threads, the benefits of additional concurrency diminished. Although more requests were issued in parallel, increased contention for network bandwidth and Wikipedia server resources caused average response time to rise.

These results indicate that, for this workload, a thread pool of around 50 workers provides the best balance between throughput and resource utilization.

### Performance Improvement

The multithreaded implementation achieved approximately **5.7× faster execution** compared to the single-threaded implementation while maintaining the same crawl accuracy.

### Why didn't 100 threads perform better?

Increasing the number of threads beyond a certain point introduces additional scheduling overhead, network contention, and server-side rate limits. As a result, although more worker threads are available, individual requests experience higher latency, reducing overall throughput.

This benchmark shows that increasing concurrency does not always improve performance and highlights the importance of selecting an appropriate thread pool size.

### Why ExecutorService instead of creating one thread per request?


Creating a new thread for every request is expensive because thread creation consumes memory and CPU resources. As the number of requests grows, thousands of threads can overwhelm the operating system and degrade performance.

This project instead uses Java's ExecutorService with a fixed thread pool, allowing a controlled number of reusable worker threads to process crawling tasks concurrently. This approach provides:

Lower thread creation overhead
Better CPU utilization
Reduced memory consumption
Improved scalability
Easier task scheduling and lifecycle management
### Screenshot for 50 threads
![Benchmark](screenshots/50_threads_benchmark.png)

## Database Screenshot
### Schema
![Schema](screenshots/database_schema.png)

### Example data
![Database Data](screenshots/data.png)

## Database Setup

Create a PostgreSQL database named `wikicrawler` and update the database credentials in `DatabaseManager.java`:

```java
private static final String USER = "YOUR_USERNAME";
private static final String PASSWORD = "YOUR_PASSWORD";
```
## Tech Stack

- Java 17
- Maven
- Jsoup
- PostgreSQL
- JDBC
- ExecutorService
- AtomicInteger
- AtomicLong
- BufferedReader
