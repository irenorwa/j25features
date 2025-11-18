package io.inorwa.jep505;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;

/**
 * Demonstrates unstructured concurrency using ExecutorService.
 * <p>
 * This example is based on JEP 505 and shows the problems with traditional unstructured concurrency:
 * <p>
 * Problems demonstrated: 1. Thread leaks - if handle() returns early, subtasks continue running 2. No cancellation propagation - subtasks aren't cancelled when
 * parent fails 3. Manual resource management - executor shutdown must be explicit 4. Poor error handling - exceptions can be lost or not properly propagated
 * <p>
 * From JEP 505: "The essence of structured concurrency is to ensure that the lifetimes of concurrent operations are confined to a syntactic block."
 */
@Slf4j
public class UnstructuredConcurrency {

  private static final ExecutorService executor = Executors.newCachedThreadPool();

  static void main(String[] args) {
    log.info("=== Unstructured Concurrency Examples ===\n");

    try {
      // Example 1: The basic problem - thread leaks
      log.info("Example 1: Thread Leak Problem");
      demonstrateThreadLeak();
      Thread.sleep(1000);
      log.info("");

      // Example 2: No cancellation propagation
      log.info("Example 2: No Cancellation Propagation");
      demonstrateNoCancellation();
      Thread.sleep(1000);
      log.info("");

      // Example 3: Exception handling issues
      log.info("Example 3: Exception Handling Issues");
      demonstrateExceptionHandling();
      log.info("");

    } catch (Exception e) {
      log.error("Error in demo", e);
    } finally {
      // Must manually shut down executor
      log.info("Shutting down executor...");
      executor.shutdown();
      try {
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
          executor.shutdownNow();
        }
      } catch (InterruptedException e) {
        executor.shutdownNow();
        Thread.currentThread().interrupt();
      }
    }
    log.info("\n=== Demo Complete ===");
  }

  /**
   * Example 1: Thread Leak Problem
   * <p>
   * From JEP 505: "If handle() throws an exception before Future.get() is called, then the thread executing the subtask will continue to run even after
   * handle() fails, wasting resources."
   */
  private static void demonstrateThreadLeak() {
    log.info("Starting tasks that will leak...");

    Response result = handle("user123");

    if (result != null) {
      log.info("Result: {}", result);
    } else {
      log.warn("Result was null - but tasks may still be running!");
    }

    // Problem: If handle() returned early (e.g., due to validation error),
    // the spawned tasks continue running in the background
    log.info("Tasks may still be running in background (thread leak)");
  }

  /**
   * Traditional unstructured approach - from JEP 505
   * <p>
   * Problems: - If this method returns early, subtasks keep running - No automatic cancellation of subtasks - Resource leak if exceptions occur
   */
  static Response handle(String userId) {
    // Simulate early return condition
    if (userId == null || userId.isEmpty()) {
      log.warn("Invalid userId - returning null (tasks may leak)");
      return null;
    }

    try {
      Future<String> user = executor.submit(() -> findUser(userId));
      Future<Integer> order = executor.submit(() -> fetchOrder(userId));

      // If we return here or throw exception, tasks continue running!
      String theUser = user.get();   // Join findUser
      int theOrder = order.get();    // Join fetchOrder

      return new Response(theUser, theOrder);
    } catch (ExecutionException | InterruptedException e) {
      log.error("Error in handle", e);
      // Problem: Exception thrown, but tasks might still be running!
      return null;
    }
  }

  /**
   * Example 2: No Cancellation Propagation
   * <p>
   * Shows that when one task fails, other tasks continue running unnecessarily.
   */
  private static void demonstrateNoCancellation() {
    log.info("Starting tasks where one will fail...");

    try {
      Future<String> task1 = executor.submit(() -> {
        log.info("  [Task 1] Starting long operation...");
        Thread.sleep(5000);
        log.info("  [Task 1] Completed (shouldn't see this if cancelled properly)");
        return "Task 1 result";
      });

      Future<String> task2 = executor.submit(() -> {
        log.info("  [Task 2] Starting...");
        Thread.sleep(500);
        log.error("  [Task 2] Failed!");
        throw new RuntimeException("Task 2 failed");
      });

      Future<String> task3 = executor.submit(() -> {
        log.info("  [Task 3] Starting long operation...");
        Thread.sleep(5000);
        log.info("  [Task 3] Completed (shouldn't see this if cancelled properly)");
        return "Task 3 result";
      });

      // When task2 fails, task1 and task3 keep running
      try {
        String result2 = task2.get();
      } catch (ExecutionException e) {
        log.error("Task 2 failed, but task 1 and 3 continue running!");
        // We must manually cancel other tasks
        task1.cancel(true);
        task3.cancel(true);
        log.info("Manually cancelled task 1 and 3");
      }

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Interrupted", e);
    }
  }

  /**
   * Example 3: Exception Handling Issues
   * <p>
   * Shows how exceptions can be lost or not properly handled in unstructured concurrency.
   */
  private static void demonstrateExceptionHandling() {
    log.info("Demonstrating exception handling problems...");

    Future<String> task = executor.submit(() -> {
      log.info("  [Task] Starting...");
      Thread.sleep(200);
      throw new RuntimeException("Task failed!");
    });

    try {
      // If we don't call get(), the exception is never seen!
      log.info("Task submitted, but if we don't call get(), exception is lost");
      Thread.sleep(500);

      // Exception only surfaces when we call get()
      log.info("Now calling get()...");
      String result = task.get();
      log.info("Result: {}", result);

    } catch (ExecutionException e) {
      log.error("Exception caught: {}", e.getCause().getMessage());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Interrupted", e);
    }
  }

  // Helper methods simulating work

  private static String findUser(String userId) {
    log.info("  [findUser] Fetching user {}...", userId);
    throw new RuntimeException("Simulated failure in findUser");
  }

  private static int fetchOrder(String userId) {
    try {
      log.info("  [fetchOrder] Fetching order for user {}...", userId);
      Thread.sleep(1000);
      log.info("  [fetchOrder] Order fetched");
      return 12345;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException(e);
    }
  }

  // Response record
  record Response(String user, int order) {

  }
}
