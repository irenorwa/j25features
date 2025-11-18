# ScopedValue vs ThreadLocal - Side-by-Side Code Comparison

## Scenario 1: Basic Usage

### ScopedValue (Modern)
```java
// No initialization needed
assertFalse(USER_ID.isBound());

// Set value in scope - automatically cleaned up
ScopedValue.where(USER_ID, "alice")
    .run(() -> {
        assertTrue(USER_ID.isBound());
        assertEquals("alice", USER_ID.get());
        processRequest();
    });

// Automatically cleaned up
assertFalse(USER_ID.isBound());
```

### ThreadLocal (Traditional)
```java
// No initialization needed, but returns null
assertNull(USER_ID.get());

// Set value - MUST manually clean up
USER_ID.set("alice");
try {
    assertEquals("alice", USER_ID.get());
    processRequest();
    
    // ThreadLocal is mutable - can be changed
    USER_ID.set("alice-modified");
    assertEquals("alice-modified", USER_ID.get());
} finally {
    // MUST manually clean up to prevent memory leaks
    USER_ID.remove();
}

assertNull(USER_ID.get());
```

## Scenario 2: Multi-threaded Usage

### ScopedValue (Modern)
```java
// Set in parent thread
ScopedValue.where(USER_ID, "alice")
    .run(() -> {
        // Spawn child thread
        Thread.ofVirtual().start(() -> {
            // Child thread AUTOMATICALLY inherits the value
            assertEquals("alice", USER_ID.get());
            processRequest();
            // No cleanup needed
        }).join();
    });
```

### ThreadLocal (Traditional)
```java
// Set in parent thread
USER_ID.set("alice");
assertEquals("alice", USER_ID.get());

// Spawn child thread
Thread.ofVirtual().start(() -> {
    // Child thread does NOT inherit the value
    assertNull(USER_ID.get());
    
    // Must set value again in child thread
    USER_ID.set("bob");
    assertEquals("bob", USER_ID.get());
    processRequest();
    
    // Must clean up in child thread too
    USER_ID.remove();
}).join();

// Parent thread value unchanged
assertEquals("alice", USER_ID.get());
USER_ID.remove(); // Must clean up in parent too
```

## Scenario 3: Multiple Values

### ScopedValue (Modern)
```java
// Set multiple values in one fluent chain
ScopedValue.where(USER_ID, "bob-456")
    .where(REQUEST_ID, "req-789")
    .where(TENANT_ID, "tenant-xyz")
    .run(() -> {
        assertEquals("bob-456", USER_ID.get());
        assertEquals("req-789", REQUEST_ID.get());
        assertEquals("tenant-xyz", TENANT_ID.get());
        logActivity("Processing order");
    });
// All automatically cleaned up
```

### ThreadLocal (Traditional)
```java
try {
    // Set multiple values one by one
    USER_ID.set("bob-456");
    REQUEST_ID.set("req-789");
    TENANT_ID.set("tenant-xyz");
    
    assertEquals("bob-456", USER_ID.get());
    assertEquals("req-789", REQUEST_ID.get());
    assertEquals("tenant-xyz", TENANT_ID.get());
    logActivity("Processing order");
} finally {
    // Must clean up ALL ThreadLocals manually
    USER_ID.remove();
    REQUEST_ID.remove();
    TENANT_ID.remove();
}
```

## Scenario 4: Structured Concurrency

### ScopedValue (Modern)
```java
ScopedValue.where(USER_ID, "charlie")
    .where(REQUEST_ID, "req-001")
    .run(() -> {
        try (var scope = StructuredTaskScope.open()) {
            // Fork tasks - they AUTOMATICALLY inherit scoped values
            var task1 = scope.fork(() -> {
                assertEquals("charlie", USER_ID.get());
                assertEquals("req-001", REQUEST_ID.get());
                return "Task 1 result";
                // No cleanup needed
            });
            
            var task2 = scope.fork(() -> {
                assertEquals("charlie", USER_ID.get());
                assertEquals("req-001", REQUEST_ID.get());
                return "Task 2 result";
                // No cleanup needed
            });
            
            scope.join();
            assertEquals("Task 1 result", task1.get());
            assertEquals("Task 2 result", task2.get());
        }
    });
```

### ThreadLocal (Traditional)
```java
try {
    USER_ID.set("charlie");
    REQUEST_ID.set("req-001");
    
    try (var scope = StructuredTaskScope.open()) {
        // Fork tasks - they DO NOT inherit ThreadLocal values
        var task1 = scope.fork(() -> {
            // Must set values in each child thread
            USER_ID.set("charlie");
            REQUEST_ID.set("req-001");
            try {
                assertEquals("charlie", USER_ID.get());
                assertEquals("req-001", REQUEST_ID.get());
                return "Task 1 result";
            } finally {
                // Must clean up in each child thread
                USER_ID.remove();
                REQUEST_ID.remove();
            }
        });
        
        var task2 = scope.fork(() -> {
            // Repeat for every task...
            USER_ID.set("charlie");
            REQUEST_ID.set("req-001");
            try {
                assertEquals("charlie", USER_ID.get());
                assertEquals("req-001", REQUEST_ID.get());
                return "Task 2 result";
            } finally {
                USER_ID.remove();
                REQUEST_ID.remove();
            }
        });
        
        scope.join();
        assertEquals("Task 1 result", task1.get());
        assertEquals("Task 2 result", task2.get());
    }
} finally {
    // Must also clean up in parent thread
    USER_ID.remove();
    REQUEST_ID.remove();
}
```

## Scenario 5: Error Handling

### ScopedValue (Modern)
```java
// Check if bound
if (USER_ID.isBound()) {
    String value = USER_ID.get();
}

// Provide default value
String userId = USER_ID.orElse("anonymous");

// Throw exception if not bound
String value = USER_ID.orElseThrow(() -> 
    new IllegalStateException("USER_ID not set"));
```

### ThreadLocal (Traditional)
```java
// Check if null
if (USER_ID.get() != null) {
    String value = USER_ID.get();
}

// Provide default value (manual check)
String userId = USER_ID.get();
if (userId == null) {
    userId = "anonymous";
}

// Or use ThreadLocal with initial value
ThreadLocal<String> userIdWithDefault = 
    ThreadLocal.withInitial(() -> "anonymous");
String value = userIdWithDefault.get(); // Never null

// Throw exception if null (manual check)
String value = USER_ID.get();
if (value == null) {
    throw new IllegalStateException("USER_ID not set");
}
```

## Key Takeaways

| Feature | ScopedValue | ThreadLocal |
|---------|-------------|-------------|
| **Immutability** | ✅ Immutable | ❌ Mutable |
| **Automatic Cleanup** | ✅ Yes | ❌ Manual `remove()` required |
| **Thread Inheritance** | ✅ Automatic | ❌ No (use InheritableThreadLocal) |
| **Memory Leak Risk** | ✅ None | ❌ High if cleanup forgotten |
| **Virtual Threads** | ✅ Optimized | ❌ Higher overhead |
| **Code Verbosity** | ✅ Concise | ❌ Verbose (try-finally) |
| **Structured Concurrency** | ✅ Seamless | ❌ Complex |
| **When to Use** | Modern code, Java 21+ | Legacy code, pre-Java 21 |

## Conclusion

**ScopedValue** is the modern replacement for ThreadLocal when you need immutable, scoped context. It provides:
- Better safety through immutability
- Automatic cleanup preventing memory leaks
- Seamless thread inheritance
- Better performance with virtual threads
- Cleaner, more maintainable code

**ThreadLocal** should only be used when:
- Working with Java versions before 21
- You specifically need mutable thread-local state
- Maintaining legacy code that requires it

