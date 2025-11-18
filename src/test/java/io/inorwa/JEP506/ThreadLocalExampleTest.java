package io.inorwa.JEP506;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.concurrent.StructuredTaskScope;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * ThreadLocal Example - Traditional Approach
 * <p>
 * ThreadLocal provides thread-confined storage for mutable data. Compared to ScopedValue: 
 * - Mutable (can be changed after being set) 
 * - Requires manual cleanup (memory leaks if not removed) 
 * - Does not automatically inherit to child threads 
 * - More overhead for virtual threads
 * <p>
 * This test demonstrates the same scenarios as ScopedValueExampleTest to highlight the differences.
 */
@Slf4j
class ThreadLocalExampleTest {

  private static final ThreadLocal<String> USER_ID = new ThreadLocal<>();
  private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();
  private static final ThreadLocal<String> TENANT_ID = new ThreadLocal<>();

  /**
   * IMPORTANT: ThreadLocal requires manual cleanup to prevent memory leaks
   */
  @AfterEach
  void cleanup() {
    USER_ID.remove();
    REQUEST_ID.remove();
    TENANT_ID.remove();
    log.debug("ThreadLocal cleanup performed");
  }

  /**
   * Example 1: Basic ThreadLocal usage
   */
  @Test
  void basicExample() {
    log.info("1. Basic ThreadLocal Example:");
    log.info("   Before setting - USER_ID value: {}", USER_ID.get());

    assertNull(USER_ID.get(), "USER_ID should be null initially");

    // Set the value
    USER_ID.set("alice");
    try {
      log.info("   After setting - USER_ID value: {}", USER_ID.get());
      assertEquals("alice", USER_ID.get(), "USER_ID should have correct value");

      processRequest();

      // ThreadLocal is mutable - can be changed
      log.info("   Changing USER_ID to 'alice-modified'");
      USER_ID.set("alice-modified");
      log.info("   After modification - USER_ID value: {}", USER_ID.get());
      assertEquals("alice-modified", USER_ID.get(), "USER_ID should be modified");

    } finally {
      // MUST manually clean up to prevent memory leaks
      USER_ID.remove();
      log.info("   After cleanup - USER_ID value: {}", USER_ID.get());
      assertNull(USER_ID.get(), "USER_ID should be null after cleanup");
    }
  }

  /**
   * Example 2: ThreadLocal does NOT inherit to new threads by default
   */
  @Test
  void basicMultiThreadedExample() throws InterruptedException {
    log.info("2. Multi-threaded ThreadLocal Example (demonstrates non-inheritance):");
    log.info("   Before setting - USER_ID value: {}", USER_ID.get());

    assertNull(USER_ID.get(), "USER_ID should be null initially");

    // Set the value in parent thread
    USER_ID.set("alice");
    log.info("   Parent thread - USER_ID value: {}", USER_ID.get());
    assertEquals("alice", USER_ID.get());

    // Create a new thread - ThreadLocal values do NOT inherit
    Thread.ofVirtual().start(() -> {
      log.info("   Child thread - USER_ID value: {}", USER_ID.get());
      assertNull(USER_ID.get(), "USER_ID should be null in child thread (no inheritance)");

      // Child thread must set its own value
      USER_ID.set("bob");
      log.info("   Child thread - after setting USER_ID value: {}", USER_ID.get());
      assertEquals("bob", USER_ID.get());

      try {
        processRequest();
      } finally {
        USER_ID.remove(); // Must clean up in child thread too
      }
    }).join();

    log.info("   Parent thread after child - USER_ID value: {}", USER_ID.get());
    assertEquals("alice", USER_ID.get(), "Parent thread value unchanged");
  }

  /**
   * Example 3: Nested scopes - requires careful manual management
   */
  @Test
  void nestedScopesExample() {
    log.info("3. Nested Scopes Example (manual state management):");

    USER_ID.set("user-outer");
    try {
      log.info("   Outer scope - USER_ID: {}", USER_ID.get());
      assertEquals("user-outer", USER_ID.get());

      // Save old value for restoration
      String outerValue = USER_ID.get();

      // Inner scope with different value
      USER_ID.set("user-inner");
      try {
        log.info("   Inner scope - USER_ID: {}", USER_ID.get());
        assertEquals("user-inner", USER_ID.get());
      } finally {
        // Must manually restore previous value
        USER_ID.set(outerValue);
      }

      // Back to outer scope
      log.info("   Back to outer scope - USER_ID: {}", USER_ID.get());
      assertEquals("user-outer", USER_ID.get());

    } finally {
      USER_ID.remove();
    }
    log.info("");
  }

  /**
   * Example 4: Multiple ThreadLocal values
   */
  @Test
  void multipleThreadLocalValuesExample() {
    log.info("4. Multiple ThreadLocal Values Example:");

    try {
      USER_ID.set("bob-456");
      REQUEST_ID.set("req-789");
      TENANT_ID.set("tenant-xyz");

      log.info("   USER_ID: {}", USER_ID.get());
      log.info("   REQUEST_ID: {}", REQUEST_ID.get());
      log.info("   TENANT_ID: {}", TENANT_ID.get());

      assertEquals("bob-456", USER_ID.get());
      assertEquals("req-789", REQUEST_ID.get());
      assertEquals("tenant-xyz", TENANT_ID.get());

      logActivity("Processing order");

    } finally {
      // Must clean up ALL ThreadLocals
      USER_ID.remove();
      REQUEST_ID.remove();
      TENANT_ID.remove();
    }
    log.info("");
  }

  /**
   * Example 5: ThreadLocal with Structured Concurrency (requires InheritableThreadLocal for inheritance)
   */
  @Test
  void structuredConcurrencyExample() {
    log.info("5. Structured Concurrency Example (child threads don't inherit):");

    try {
      USER_ID.set("charlie-789");
      REQUEST_ID.set("req-concurrent-001");

      try (var scope = StructuredTaskScope.open()) {
        // Fork multiple tasks - they DO NOT inherit ThreadLocal values
        var task1 = scope.fork(() -> {
          // Must set values in each child thread
          USER_ID.set("charlie-789");
          REQUEST_ID.set("req-concurrent-001");
          try {
            log.info("   Task 1 - USER_ID: {}", USER_ID.get());
            log.info("   Task 1 - REQUEST_ID: {}", REQUEST_ID.get());
            assertEquals("charlie-789", USER_ID.get());
            assertEquals("req-concurrent-001", REQUEST_ID.get());
            return "Task 1 result";
          } finally {
            USER_ID.remove();
            REQUEST_ID.remove();
          }
        });

        var task2 = scope.fork(() -> {
          // Must set values in each child thread
          USER_ID.set("charlie-789");
          REQUEST_ID.set("req-concurrent-001");
          try {
            log.info("   Task 2 - USER_ID: {}", USER_ID.get());
            log.info("   Task 2 - REQUEST_ID: {}", REQUEST_ID.get());
            assertEquals("charlie-789", USER_ID.get());
            assertEquals("req-concurrent-001", REQUEST_ID.get());
            return "Task 2 result";
          } finally {
            USER_ID.remove();
            REQUEST_ID.remove();
          }
        });

        var task3 = scope.fork(() -> {
          // Must set values in each child thread
          USER_ID.set("charlie-789");
          REQUEST_ID.set("req-concurrent-001");
          try {
            log.info("   Task 3 - USER_ID: {}", USER_ID.get());
            log.info("   Task 3 - REQUEST_ID: {}", REQUEST_ID.get());
            assertEquals("charlie-789", USER_ID.get());
            assertEquals("req-concurrent-001", REQUEST_ID.get());
            return "Task 3 result";
          } finally {
            USER_ID.remove();
            REQUEST_ID.remove();
          }
        });

        // Wait for all tasks to complete
        scope.join();

        // Get results
        log.info("   {}", task1.get());
        log.info("   {}", task2.get());
        log.info("   {}", task3.get());

        assertEquals("Task 1 result", task1.get());
        assertEquals("Task 2 result", task2.get());
        assertEquals("Task 3 result", task3.get());

      } catch (Exception e) {
        log.error("   Error in concurrent tasks: {}", e.getMessage());
        fail("Should not throw exception: " + e.getMessage());
      }

    } finally {
      USER_ID.remove();
      REQUEST_ID.remove();
    }
    log.info("");
  }

  /**
   * Example 6: InheritableThreadLocal - allows child threads to inherit values
   */
  @Test
  void inheritableThreadLocalExample() throws InterruptedException {
    log.info("6. InheritableThreadLocal Example (child threads inherit values):");

    // Create an InheritableThreadLocal
    InheritableThreadLocal<String> inheritableUserId = new InheritableThreadLocal<>();

    try {
      inheritableUserId.set("david-inherited");
      log.info("   Parent thread - USER_ID: {}", inheritableUserId.get());
      assertEquals("david-inherited", inheritableUserId.get());

      // Child thread inherits the value
      Thread.ofVirtual().start(() -> {
        log.info("   Child thread - USER_ID (inherited): {}", inheritableUserId.get());
        assertEquals("david-inherited", inheritableUserId.get(),
            "Child thread should inherit parent's value");

        // Child can modify its own copy
        inheritableUserId.set("david-modified-in-child");
        log.info("   Child thread - USER_ID (modified): {}", inheritableUserId.get());
        assertEquals("david-modified-in-child", inheritableUserId.get());

        inheritableUserId.remove();
      }).join();

      // Parent's value is unchanged
      log.info("   Parent thread - USER_ID (after child): {}", inheritableUserId.get());
      assertEquals("david-inherited", inheritableUserId.get(),
          "Parent value should be unchanged");

    } finally {
      inheritableUserId.remove();
    }
    log.info("");
  }

  /**
   * Example 7: Memory leak demonstration (commented out to prevent actual leak)
   */
  @Test
  void memoryLeakDemonstration() {
    log.info("7. Memory Leak Risk Example:");
    log.info("   ThreadLocal requires manual cleanup with remove()");
    log.info("   Forgetting to call remove() can cause memory leaks,");
    log.info("   especially in thread pool environments where threads are reused.");

    USER_ID.set("user-with-potential-leak");
    log.info("   Set USER_ID: {}", USER_ID.get());

    // Simulating forgetting to call remove()
    // In real applications, this would persist in thread pools
    log.info("   If we forget to call remove(), the value persists...");

    // This is why @AfterEach cleanup is crucial in tests
    log.info("   (Our @AfterEach method will clean this up)");
    log.info("");
  }

  /**
   * Example 8: Default value handling
   */
  @Test
  void defaultValueExample() {
    log.info("8. Default Value Example:");

    // ThreadLocal with initial value
    ThreadLocal<String> userIdWithDefault = ThreadLocal.withInitial(() -> "default-user");

    try {
      log.info("   USER_ID (with default): {}", userIdWithDefault.get());
      assertEquals("default-user", userIdWithDefault.get());

      userIdWithDefault.set("custom-user");
      log.info("   USER_ID (after setting): {}", userIdWithDefault.get());
      assertEquals("custom-user", userIdWithDefault.get());

      userIdWithDefault.remove();
      log.info("   USER_ID (after remove, back to default): {}", userIdWithDefault.get());
      assertEquals("default-user", userIdWithDefault.get(),
          "Should return to default after remove");

    } finally {
      userIdWithDefault.remove();
    }
    log.info("");
  }

  // Helper methods that use ThreadLocal values

  private static void processRequest() {
    String userId = USER_ID.get();
    if (userId != null) {
      log.info("   Processing request for user: {}", userId);
      validateUser();
    } else {
      log.info("   Processing request for unknown user (ThreadLocal not set)");
    }
  }

  private static void validateUser() {
    String userId = USER_ID.get();
    if (userId != null) {
      log.info("   Validating user: {}", userId);
    } else {
      log.info("   Cannot validate user (ThreadLocal not set)");
    }
  }

  private static void logActivity(String activity) {
    // Check if values are set before accessing
    String tenantId = TENANT_ID.get();
    String userId = USER_ID.get();
    String requestId = REQUEST_ID.get();

    if (tenantId != null && userId != null && requestId != null) {
      log.info("   [{}] [{}] [{}] {}",
          tenantId, userId, requestId, activity);
    } else {
      log.info("   [INCOMPLETE CONTEXT] {}", activity);
    }
  }
}

