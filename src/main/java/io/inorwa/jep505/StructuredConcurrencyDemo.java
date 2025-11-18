package io.inorwa.jep505;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;

/**
 * JEP 505: Structured Concurrency (Fifth Preview) - Java 25
 * <p>
 * This demo showcases structured concurrency concepts using Java 25 preview features. Demonstrates: 1. Basic parallel task execution with virtual threads 2.
 * Error handling and fail-fast behavior 3. Timeout handling 4. First-success race conditions 5. Nested scopes
 * <p>
 * Note: Java 25's StructuredTaskScope API has changed significantly. This demo uses ExecutorService with virtual threads to demonstrate structured concurrency
 * concepts.
 */
@Slf4j
public class StructuredConcurrencyDemo {

  private StructuredConcurrencyDemo() {
    // Private constructor
  }

  public static class TooSlowException extends Exception {

    public TooSlowException(String s) {
      super(s);
    }
  }


  static void main(String[] args) {
    log.info("=== JEP 505: Structured Concurrency Demo ===\n");
    try {
      basicExample();
      joinersExampleAllSuccessfulOrThrow();
      joinersExampleaAySuccessfulResultOrThrow();
      errorHandlingExample();
      raceExample();
      timeoutExample();
      nestedScopeExample();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Demo interrupted", e);
    } catch (Exception e) {
      log.error("Demo failed", e);
    }
    log.info("\n=== Demo Complete ===");
  }

  /**
   * Example 1: Run multiple tasks in parallel and wait for all to complete Demonstrates basic task coordination using virtual threads
   */
  private static void basicExample() throws InterruptedException, ExecutionException {
    log.info("1. Basic Example - Parallel Task Execution");

    try (var scope = StructuredTaskScope.open()) {
      Subtask<String> userTask = scope.fork(() -> {
        log.info("  [Task 1] Fetching user data...");
        Thread.sleep(500);
        log.info("  [Task 1] User data fetched");
        return "User: John Doe";
      });

      Subtask<String> ordersTask = scope.fork(() -> {
        log.info("  [Task 2] Fetching orders...");
        Thread.sleep(800);
        log.info("  [Task 2] Orders fetched");
        return "Orders: 5 items";
      });

      Subtask<String> inventoryTask = scope.fork(() -> {
        log.info("  [Task 3] Checking inventory...");
        Thread.sleep(300);
        log.info("  [Task 3] Inventory checked");
        return "Inventory: In Stock";
      });

      // Wait for all tasks to complete
      scope.join();
      log.info("All tasks completed successfully!");
      log.info("  - {}", userTask.get());
      log.info("  - {}", ordersTask.get());
      log.info("  - {}", inventoryTask.get());
    }
    log.info("");
  }

  /**
   * <p> If all subtasks complete successfully, the joiner's {@link Joiner#result()}
   * method returns a stream of all subtasks in the order that they were forked. If any subtask failed then the {@code result} method throws the exception from
   * the first subtask to fail.
   */
  private static void joinersExampleAllSuccessfulOrThrow() throws InterruptedException {
    log.info("2a. Joiner allSuccessfulOrThrow Example");
    List<Callable<Integer>> subtasks = IntStream.range(0, 5)
        .mapToObj(i -> (Callable<Integer>) () -> randomTask(1000, 500))
        .toList();

    try (var scope = StructuredTaskScope.open(Joiner.<Integer>allSuccessfulOrThrow())) {
      subtasks.forEach(scope::fork);
      scope.join().forEach(e -> log.info("Result: " + e.get()));
    } catch (InterruptedException e) {
      log.error("InterruptedException");
    } catch (StructuredTaskScope.FailedException e) {
      Throwable cause = e.getCause();
      log.error("FailedException: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
    }
  }

  /**
   * <p> The joiner's {@link Joiner#result()} method returns the result of a subtask
   * that completed successfully. If all subtasks fail then the {@code result} method throws the exception from one of the failed subtasks. The {@code result}
   * method throws {@code NoSuchElementException} if no subtasks were forked.
   */
  private static void joinersExampleaAySuccessfulResultOrThrow() throws InterruptedException {
    log.info("2b. Joiner allSuccessfulOrThrow Example");
    List<Callable<Integer>> subtasks = IntStream.range(0, 5)
        .mapToObj(i -> (Callable<Integer>) () -> randomTask(1000, 500))
        .toList();

    try (var scope = StructuredTaskScope.open(Joiner.<Integer>anySuccessfulResultOrThrow())) {
      subtasks.forEach(scope::fork);
      log.info("Result: {}", scope.join());
    } catch (InterruptedException e) {
      log.error("InterruptedException");
    } catch (StructuredTaskScope.FailedException e) {
      Throwable cause = e.getCause();
      log.error("FailedException: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
    }
  }

  private static Integer randomTask(int maxDuration, int threshold) throws InterruptedException, TooSlowException {
    log.info("  [Random Task] Starting... (max " + maxDuration + "ms, threshold " + threshold + "ms)");
    int t = new Random().nextInt(maxDuration);
    log.info("  [Random Task] Generated duration: " + t);
    if (t > threshold) {
      log.error("  [Random Task] Too slow: " + t + " > " + threshold);
      throw new TooSlowException("Duration " + t + " greater than threshold " + threshold);
    }
    Thread.sleep(t);
    log.info("[Random Task] Duration: " + t);
    return Integer.valueOf(t);
  }

  /**
   * Example 2: Error handling - demonstrate fail-fast behavior Shows how one failure can trigger cancellation of other tasks
   */
  private static void errorHandlingExample() {
    log.info("2. Error Handling Example - Fail Fast Behavior");

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      List<Future<?>> futures = new ArrayList<>();

      futures.add(executor.submit(() -> {
        log.info("  [Task 1] Starting...");
        Thread.sleep(500);
        log.info("  [Task 1] Completed successfully");
        return "Success";
      }));

      futures.add(executor.submit(() -> {
        log.info("  [Task 2] Starting...");
        Thread.sleep(200);
        log.error("  [Task 2] Encountered an error!");
        throw new RuntimeException("Simulated failure in Task 2");
      }));

      futures.add(executor.submit(() -> {
        try {
          log.info("  [Task 3] Starting...");
          Thread.sleep(1000);
          log.info("  [Task 3] Completed");
          return "Success";
        } catch (InterruptedException e) {
          log.info("  [Task 3] Cancelled");
          throw e;
        }
      }));

      // Check for failures
      for (Future<?> future : futures) {
        try {
          future.get();
        } catch (ExecutionException e) {
          log.error("Task failed as expected: {}", e.getCause().getMessage());
          // Cancel remaining tasks on first failure (fail-fast)
          futures.forEach(f -> f.cancel(true));
          break;
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          log.error("Interrupted", e);
          break;
        }
      }
    }
    log.info("");
  }

  /**
   * Example 3: Race condition - first successful result wins Simulates querying multiple servers and using the fastest response
   */
  private static void raceExample() throws InterruptedException, ExecutionException {
    log.info("3. Race Example - First Success Wins");

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      CompletionService<String> completionService = new ExecutorCompletionService<>(executor);

      completionService.submit(() -> {
        log.info("  [Server 1] Processing request...");
        Thread.sleep(1000);
        log.info("  [Server 1] Completed");
        return "Response from Server 1";
      });

      completionService.submit(() -> {
        log.info("  [Server 2] Processing request...");
        Thread.sleep(300);
        log.info("  [Server 2] Completed (fastest)");
        return "Response from Server 2";
      });

      completionService.submit(() -> {
        log.info("  [Server 3] Processing request...");
        Thread.sleep(1500);
        log.info("  [Server 3] Completed");
        return "Response from Server 3";
      });

      // Get the first result
      Future<String> firstResult = completionService.take();
      String result = firstResult.get();
      log.info("Winner: {}", result);
    }
    log.info("");
  }

  /**
   * Example 4: Timeout handling Demonstrates deadline-based task cancellation
   */
  private static void timeoutExample() {
    log.info("4. Timeout Example");

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      Future<String> longTask = executor.submit(() -> {
        log.info("  [Long Task] Starting...");
        Thread.sleep(5000);
        log.info("  [Long Task] Completed (shouldn't see this)");
        return "Completed";
      });

      Future<String> quickTask = executor.submit(() -> {
        log.info("  [Quick Task] Starting...");
        Thread.sleep(200);
        log.info("  [Quick Task] Completed");
        return "Done";
      });

      // Wait with timeout
      log.info("Waiting with 1 second timeout...");
      try {
        longTask.get(1, TimeUnit.SECONDS);
      } catch (TimeoutException e) {
        log.info("Timeout reached - cancelling remaining tasks");
        longTask.cancel(true);
      }

      // Quick task should be done
      if (quickTask.isDone()) {
        log.info("Quick task completed: {}", quickTask.get());
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Interrupted", e);
    } catch (ExecutionException e) {
      log.error("Error", e);
    }
    log.info("");
  }

  /**
   * Example 5: Nested Structured Concurrency Demonstrates hierarchical task scopes
   */
  private static void nestedScopeExample() throws InterruptedException, ExecutionException {
    log.info("5. Nested Scope Example - Hierarchical Task Management");

    try (var outerExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
      Future<String> outerTask = outerExecutor.submit(() -> {
        log.info("  [Outer Task] Starting...");

        // Inner scope within the outer task
        try (var innerExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
          Future<String> innerTask1 = innerExecutor.submit(() -> {
            log.info("    [Inner Task 1] Working...");
            Thread.sleep(300);
            log.info("    [Inner Task 1] Done");
            return "Inner Result 1";
          });

          Future<String> innerTask2 = innerExecutor.submit(() -> {
            log.info("    [Inner Task 2] Working...");
            Thread.sleep(200);
            log.info("    [Inner Task 2] Done");
            return "Inner Result 2";
          });

          // Wait for inner tasks
          String combined = innerTask1.get() + " + " + innerTask2.get();
          log.info("  [Outer Task] Combined inner results: {}", combined);
          return combined;
        }
      });

      // Wait for outer task (which includes inner scope)
      String result = outerTask.get();
      log.info("Nested result: {}", result);
    }
    log.info("");
  }
}

