package com.haui.test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Performance Test for Dashboard API
 * Tests response time, throughput, and cache effectiveness
 * 
 * HOW TO RUN:
 * 1. Make sure application is running on Tomcat
 * 2. Update BASE_URL if needed
 * 3. Run this class as Java Application
 * 
 * METRICS TESTED:
 * - Average response time
 * - Min/Max response time
 * - Requests per second (throughput)
 * - Cache hit rate
 * - Success rate
 */
public class PerformanceTest {

    private static final String BASE_URL = "http://localhost:8080/VegetableStoreManager";
    private static final String DASHBOARD_API = BASE_URL + "/api/admin/dashboard-stats";
    private static final int NUM_REQUESTS = 100;
    private static final int NUM_THREADS = 10;

    private static List<Long> responseTimes = new ArrayList<>();
    private static int successCount = 0;
    private static int failureCount = 0;

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("DASHBOARD API PERFORMANCE TEST");
        System.out.println("=".repeat(70));
        System.out.println("Target URL: " + DASHBOARD_API);
        System.out.println("Total Requests: " + NUM_REQUESTS);
        System.out.println("Concurrent Threads: " + NUM_THREADS);
        System.out.println("=".repeat(70));
        System.out.println();

        // Warm-up request
        System.out.println("Warming up...");
        makeRequest();
        System.out.println("Warm-up complete.\n");

        // Run performance test
        long startTime = System.currentTimeMillis();
        runPerformanceTest();
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        // Calculate metrics
        printResults(totalTime);
    }

    private static void runPerformanceTest() {
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        List<Future<?>> futures = new ArrayList<>();

        System.out.println("Starting performance test...\n");

        for (int i = 0; i < NUM_REQUESTS; i++) {
            final int requestNum = i + 1;
            Future<?> future = executor.submit(() -> {
                long responseTime = makeRequest();
                synchronized (responseTimes) {
                    responseTimes.add(responseTime);
                }
                if (requestNum % 10 == 0) {
                    System.out.println("Completed " + requestNum + "/" + NUM_REQUESTS + " requests");
                }
            });
            futures.add(future);
        }

        // Wait for all requests to complete
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static long makeRequest() {
        long startTime = System.currentTimeMillis();
        try {
            URL url = new URL(DASHBOARD_API);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();

            // Read response
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;

            if (responseCode == 200) {
                synchronized (PerformanceTest.class) {
                    successCount++;
                }
            } else {
                synchronized (PerformanceTest.class) {
                    failureCount++;
                }
            }

            return responseTime;
        } catch (Exception e) {
            synchronized (PerformanceTest.class) {
                failureCount++;
            }
            return System.currentTimeMillis() - startTime;
        }
    }

    private static void printResults(long totalTime) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("PERFORMANCE TEST RESULTS");
        System.out.println("=".repeat(70));

        // Calculate statistics
        long sum = 0;
        long min = Long.MAX_VALUE;
        long max = Long.MIN_VALUE;

        for (long time : responseTimes) {
            sum += time;
            if (time < min)
                min = time;
            if (time > max)
                max = time;
        }

        double average = (double) sum / responseTimes.size();
        double throughput = (double) NUM_REQUESTS / (totalTime / 1000.0);

        // Print metrics
        System.out.println("\n📊 RESPONSE TIME METRICS:");
        System.out.println("  ├─ Average: " + String.format("%.2f", average) + " ms");
        System.out.println("  ├─ Minimum: " + min + " ms");
        System.out.println("  ├─ Maximum: " + max + " ms");
        System.out.println("  └─ Total Test Duration: " + totalTime + " ms");

        System.out.println("\n🚀 THROUGHPUT:");
        System.out.println("  └─ Requests/Second: " + String.format("%.2f", throughput));

        System.out.println("\n✅ SUCCESS RATE:");
        System.out.println("  ├─ Successful: " + successCount);
        System.out.println("  ├─ Failed: " + failureCount);
        System.out.println("  └─ Success Rate: " + String.format("%.2f", (successCount * 100.0 / NUM_REQUESTS)) + "%");

        System.out.println("\n💾 CACHE EFFECTIVENESS:");
        System.out.println("  └─ Expected cache hits after first request: ~" + (NUM_REQUESTS - 1));
        System.out.println("      (Check server logs for actual CACHE HIT/MISS counts)");

        System.out.println("\n📈 PERFORMANCE EVALUATION:");
        if (average < 500) {
            System.out.println("  ✓ EXCELLENT - Average response time < 500ms");
        } else if (average < 1000) {
            System.out.println("  ⚠ GOOD - Average response time < 1000ms");
        } else {
            System.out.println("  ✗ NEEDS IMPROVEMENT - Average response time > 1000ms");
        }

        if (throughput > 50) {
            System.out.println("  ✓ EXCELLENT - Throughput > 50 req/s");
        } else if (throughput > 20) {
            System.out.println("  ⚠ GOOD - Throughput > 20 req/s");
        } else {
            System.out.println("  ✗ NEEDS IMPROVEMENT - Throughput < 20 req/s");
        }

        double successRate = (successCount * 100.0 / NUM_REQUESTS);
        if (successRate == 100) {
            System.out.println("  ✓ PERFECT - 100% success rate");
        } else if (successRate > 95) {
            System.out.println("  ⚠ GOOD - Success rate > 95%");
        } else {
            System.out.println("  ✗ NEEDS IMPROVEMENT - Success rate < 95%");
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.println("Test completed successfully!");
        System.out.println("=".repeat(70));
    }
}
