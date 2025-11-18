package io.inorwa.jep505;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;
import lombok.extern.slf4j.Slf4j;

/**
 * Demonstrates structured concurrency using StructuredTaskScope. Replacing Executors with
 * <p>
 * This example is based on JEP 505 and shows how to fix the problems with traditional unstructured concurrency:
 * <p>
 * Problems demonstrated: <br>
 * 1. Thread leaks - if handle() returns early, subtasks continue running <br>
 * 2. No cancellation propagation - subtasks aren't cancelled when parent fails <br>
 * 3. Automatic resource management - StructuredTaskScope shutdown
 * <p>
 */
@Slf4j
public class StructuredConcurrency {

  static void main(String[] args) {
    log.info("=== Unstructured Concurrency Examples ===\n");

    try {
      // Example 1: The basic problem - thread leaks
      log.info("Example 1: Thread Leak Problem");
      fixThreadLeak();
      Thread.sleep(1000);
      log.info("");

      // Example 2: No cancellation propagation
      log.info("Example 2: No Cancellation Propagation");
      fixNoCancellation();
      Thread.sleep(1000);
      log.info("");

      // Example 3: Exception handling issues
      log.info("Example 3: Exception Handling Issues");
      fixExceptionHandling();
      log.info("");

    } catch (Exception e) {
      log.error("Error in demo", e);
    }
    log.info("\n=== Demo Complete ===");
  }


  private static void fixThreadLeak() {
    log.info("Starting tasks that will leak...");

    Response result = handle("user123");

    if (result != null) {
      log.info("Result: {}", result);
    } else {
      log.warn("Result was null - nothing is running!");
    }

    log.info("Tasks not running in background (thread leak)");
  }

  static Response handle(String userId) {
    // Simulate early return condition
    if (userId == null || userId.isEmpty()) {
      log.warn("Invalid userId - returning null (tasks may leak)");
      return null;
    }

    try (var scope = StructuredTaskScope.open()) {
      Subtask<String> user = scope.fork(() -> findUserException(userId));
      Subtask<Integer> order = scope.fork(() -> fetchOrder(userId));

      scope.join();

      return new Response(user.get(), order.get());
    } catch (RuntimeException e) {
      log.error("RuntimeException in handle", e.getLocalizedMessage());
      return null;
    } catch (InterruptedException e) {
      log.error("InterruptedException in handle", e);
      return null;
    }
  }

  /**
   * Example 2: No Cancellation Propagation
   * <p>
   * Shows that when one task fails, other tasks continue running unnecessarily.
   */
  private static void fixNoCancellation() {
    log.info("Starting tasks where one will fail...");

    try (var scope = StructuredTaskScope.open()) {
      Subtask<String> task1 = scope.fork(() -> {
        log.info("  [Task 1] Starting long operation...");
        Thread.sleep(5000);
        log.info("  [Task 1] Completed (shouldn't see this if cancelled properly)");
        return "Task 1 result";
      });

      Subtask<String> task2 = scope.fork(() -> {
        log.info("  [Task 2] Starting...");
        Thread.sleep(500);
        log.error("  [Task 2] Failed!");
        throw new RuntimeException("Task 2 failed");
      });

      Subtask<String> task3 = scope.fork(() -> {
        log.info("  [Task 3] Starting long operation...");
        Thread.sleep(5000);
        log.info("  [Task 3] Completed (shouldn't see this if cancelled properly)");
        return "Task 3 result";
      });
      scope.join();
    } catch (InterruptedException e) {
      log.error("Interrupted", e);
    } catch (RuntimeException e) {
      log.info("Caught exception as expected: {}", e.getMessage());
      log.info("Other tasks should be cancelled automatically.");
    }
  }

  /**
   * Example 3: Exception Handling Issues
   * <p>
   * Shows how exceptions can be lost or not properly handled in unstructured concurrency.
   */
  private static void fixExceptionHandling() {
    log.info("Demonstrating exception handling problems...");

    try (var scope = StructuredTaskScope.open()) {

      Subtask<String> task = scope.fork(() -> {
        log.info("  [Task] Starting...");
        Thread.sleep(200);
        throw new RuntimeException("Task failed!");
      });

      // If we don't call get(), the exception is never seen!
      log.info("Task submitted, but if we don't call get(), exception is lost");
      Thread.sleep(500);

      // Exception only surfaces when we call get()
      log.info("Now calling get()...");
      String result = task.get();
      log.info("Result: {}", result);

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Interrupted", e);
    } catch (RuntimeException e) {
      log.info("Caught exception as expected: {}", e.getMessage());
    }
  }

  // Helper methods simulating work

  private static String findUserException(String userId) {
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
