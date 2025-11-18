package io.inorwa.JEP506;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.concurrent.StructuredTaskScope;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * ScopedValue Example - Java Feature Preview
 * <p>
 * ScopedValue provides a way to share immutable data within a bounded context. It's an alternative to ThreadLocal that is: - Immutable (cannot be changed once
 * set) - Scoped (automatically cleared when leaving the scope) - Better for virtual threads and structured concurrency
 */
@Slf4j
class ScopedValueExampleTest {

  private static final ScopedValue<String> USER_ID = ScopedValue.newInstance();
  private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();
  private static final ScopedValue<String> TENANT_ID = ScopedValue.newInstance();

  /**
   * Example 1: Basic ScopedValue usage
   */
  @Test
  void basicExample() throws InterruptedException {
    log.info("1. Basic ScopedValue Example:");
    log.info("   Before scope - USER_ID is bound: {}", USER_ID.isBound());

    assertFalse(USER_ID.isBound(), "USER_ID should not be bound initially");

    // Run code within a scope where USER_ID has a value
    ScopedValue.where(USER_ID, "alice")
        .run(() -> {

          log.info("   Inside scope - USER_ID is bound: {}", USER_ID.isBound());
          log.info("   Inside scope - USER_ID value: {}", USER_ID.get());

          assertTrue(USER_ID.isBound(), "USER_ID should be bound inside scope");
          assertEquals("alice", USER_ID.get(), "USER_ID should have correct value");

          processRequest();
        });

    log.info("   After scope - USER_ID is bound: {}", USER_ID.isBound());
    assertFalse(USER_ID.isBound(), "USER_ID should not be bound after scope");
  }

  @Test
  void basicMultiThreadedExample() throws InterruptedException {
    log.info("1. Basic ScopedValue Example:");
    log.info("   Before scope - USER_ID is bound: {}", USER_ID.isBound());

    assertFalse(USER_ID.isBound(), "USER_ID should not be bound initially");

    // Run code within a scope where USER_ID has a value
    Thread.ofVirtual().start(() -> {
      ScopedValue.where(USER_ID, "alice")
          .run(() -> {

            log.info("   Inside scope - USER_ID is bound: {}", USER_ID.isBound());
            log.info("   Inside scope - USER_ID value: {}", USER_ID.get());

            assertTrue(USER_ID.isBound(), "USER_ID should be bound inside scope");
            assertEquals("alice", USER_ID.get(), "USER_ID should have correct value");

            processRequest();
          });
    }).join();

    log.info("   After scope - USER_ID is bound: {}", USER_ID.isBound());
    assertFalse(USER_ID.isBound(), "USER_ID should not be bound after scope");
  }

  /**
   * Example 2: Nested scopes with different values
   */
  @Test
  void nestedScopesExample() {
    log.info("2. Nested Scopes Example:");

    ScopedValue.where(USER_ID, "user-outer")
        .run(() -> {
          log.info("   Outer scope - USER_ID: {}", USER_ID.get());
          assertEquals("user-outer", USER_ID.get());

          // Inner scope with different value
          ScopedValue.where(USER_ID, "user-inner")
              .run(() -> {
                log.info("   Inner scope - USER_ID: {}", USER_ID.get());
                assertEquals("user-inner", USER_ID.get());
              });

          // Back to outer scope
          log.info("   Back to outer scope - USER_ID: {}", USER_ID.get());
          assertEquals("user-outer", USER_ID.get());
        });
    log.info("");
  }

  /**
   * Example 3: Multiple scoped values at once
   */
  @Test
  void multipleScopedValuesExample() {
    log.info("3. Multiple Scoped Values Example:");

    ScopedValue.where(USER_ID, "bob-456")
        .where(REQUEST_ID, "req-789")
        .where(TENANT_ID, "tenant-xyz")
        .run(() -> {
          log.info("   USER_ID: {}", USER_ID.get());
          log.info("   REQUEST_ID: {}", REQUEST_ID.get());
          log.info("   TENANT_ID: {}", TENANT_ID.get());

          assertEquals("bob-456", USER_ID.get());
          assertEquals("req-789", REQUEST_ID.get());
          assertEquals("tenant-xyz", TENANT_ID.get());

          logActivity("Processing order");
        });
    log.info("");
  }

  /**
   * Example 4: ScopedValue with Structured Concurrency
   */
  @Test
  void structuredConcurrencyExample() {
    log.info("4. Structured Concurrency Example:");

    ScopedValue.where(USER_ID, "charlie-789")
        .where(REQUEST_ID, "req-concurrent-001")
        .run(() -> {
          try (var scope = StructuredTaskScope.open()) {
            // Fork multiple tasks - they inherit the scoped values
            var task1 = scope.fork(() -> {
              log.info("   Task 1 - USER_ID: {}", USER_ID.get());
              log.info("   Task 1 - REQUEST_ID: {}", REQUEST_ID.get());
              assertEquals("charlie-789", USER_ID.get());
              assertEquals("req-concurrent-001", REQUEST_ID.get());
              return "Task 1 result";
            });

            var task2 = scope.fork(() -> {
              log.info("   Task 2 - USER_ID: {}", USER_ID.get());
              log.info("   Task 2 - REQUEST_ID: {}", REQUEST_ID.get());
              assertEquals("charlie-789", USER_ID.get());
              assertEquals("req-concurrent-001", REQUEST_ID.get());
              return "Task 2 result";
            });

            var task3 = scope.fork(() -> {
              log.info("   Task 3 - USER_ID: {}", USER_ID.get());
              log.info("   Task 3 - REQUEST_ID: {}", REQUEST_ID.get());
              assertEquals("charlie-789", USER_ID.get());
              assertEquals("req-concurrent-001", REQUEST_ID.get());
              return "Task 3 result";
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
        });
    log.info("");
  }

  /**
   * Example 5: Error handling and orElse
   */
  @Test
  void errorHandlingExample() {
    log.info("5. Error Handling Example:");

    // Using orElse for unbound values
    String userId = USER_ID.orElse("anonymous");
    log.info("   USER_ID (with orElse): {}", userId);
    assertEquals("anonymous", userId);

    // Using orElseThrow
    try {
      String value = USER_ID.orElseThrow(() ->
          new IllegalStateException("USER_ID not set"));
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      log.info("   Caught expected exception: {}", e.getMessage());
      assertEquals("USER_ID not set", e.getMessage());
    }

    // Checking if bound before accessing
    if (USER_ID.isBound()) {
      log.info("   USER_ID: {}", USER_ID.get());
    } else {
      log.info("   USER_ID is not bound");
    }
    assertFalse(USER_ID.isBound());
    log.info("");
  }


  // Helper methods that use scoped values

  private static void processRequest() {
    log.info("   Processing request for user: {}", USER_ID.get());
    validateUser();
  }

  private static void validateUser() {
    // The USER_ID is automatically available without passing it as a parameter
    log.info("   Validating user: {}", USER_ID.get());
  }

  private static void logActivity(String activity) {
    // Multiple scoped values available without parameter passing
    log.info("   [{}] [{}] [{}] {}",
        TENANT_ID.get(),
        USER_ID.get(),
        REQUEST_ID.get(),
        activity);
  }
}

