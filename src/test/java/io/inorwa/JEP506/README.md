# JEP 506: Scoped Values vs ThreadLocal Comparison

This directory contains examples comparing the new **ScopedValue** feature (JEP 506) with the traditional **ThreadLocal** approach.

## Files

- `ScopedValueExampleTest.java` - Demonstrates the modern ScopedValue approach
- `ThreadLocalExampleTest.java` - Demonstrates the traditional ThreadLocal approach

## Key Differences

### ScopedValue (JEP 506) - Modern Approach

**Advantages:**
- ✅ **Immutable** - Cannot be changed once set
- ✅ **Automatically scoped** - Values are automatically cleared when leaving the scope
- ✅ **Inherits to child threads** - Child threads automatically inherit parent's scoped values
- ✅ **No manual cleanup** - No risk of memory leaks
- ✅ **Better for virtual threads** - Lower overhead and better performance
- ✅ **Structured Concurrency friendly** - Works seamlessly with StructuredTaskScope

**Example:**
```java
ScopedValue.where(USER_ID, "alice")
    .run(() -> {
        // USER_ID is available here
        processRequest();
    });
// USER_ID is automatically cleaned up
```

### ThreadLocal - Traditional Approach

**Challenges:**
- ❌ **Mutable** - Can be changed after being set, leading to unexpected behavior
- ❌ **Manual cleanup required** - Must call `remove()` to prevent memory leaks
- ❌ **No inheritance by default** - Child threads don't inherit parent's values
- ❌ **Higher overhead** - Especially problematic with virtual threads
- ❌ **Prone to errors** - Easy to forget cleanup in complex code paths

**Example:**
```java
USER_ID.set("alice");
try {
    // USER_ID is available here
    processRequest();
} finally {
    USER_ID.remove(); // MUST remember to cleanup
}
```

## Test Examples Comparison

Both test files demonstrate the same scenarios to highlight the differences:

1. **Basic Usage** - Setting and accessing values
2. **Multi-threaded Usage** - How values behave across threads
3. **Nested Scopes** - Managing multiple levels of context
4. **Multiple Values** - Working with several context values
5. **Structured Concurrency** - Integration with modern concurrency patterns
6. **Error Handling** - Dealing with unset or missing values

Additionally, `ThreadLocalExampleTest.java` includes:
- **InheritableThreadLocal** - How to achieve inheritance with ThreadLocal
- **Memory Leak Demonstration** - Why manual cleanup is critical
- **Default Values** - Using ThreadLocal.withInitial()

## Running the Tests

Run both test suites:
```bash
./gradlew test --tests "io.inorwa.JEP506.*ExampleTest"
```

Run only ScopedValue tests:
```bash
./gradlew test --tests "io.inorwa.JEP506.ScopedValueExampleTest"
```

Run only ThreadLocal tests:
```bash
./gradlew test --tests "io.inorwa.JEP506.ThreadLocalExampleTest"
```

## When to Use Each

### Use ScopedValue when:
- Using virtual threads
- Working with structured concurrency
- You need immutable context that shouldn't change
- You want automatic cleanup and thread inheritance
- Building new applications with Java 21+

### Use ThreadLocal when:
- Working with legacy code
- Need mutable thread-local state
- Using Java versions before 21
- Have specific requirements for non-inheritable state

## Migration Path

For existing code using ThreadLocal, consider:

1. Identify ThreadLocal usages that are read-only after being set
2. Replace with ScopedValue for better safety and performance
3. Keep ThreadLocal only for truly mutable thread-local state
4. Add proper cleanup (try-finally blocks) if keeping ThreadLocal
5. Consider InheritableThreadLocal if you need inheritance but must use ThreadLocal

## Additional Resources

- [JEP 506: Scoped Values (Final)](https://openjdk.org/jeps/506)
- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [JEP 453: Structured Concurrency (Preview)](https://openjdk.org/jeps/453)

