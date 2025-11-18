# JEP 513: Flexible Constructor Bodies (Second Preview)

## Overview

JEP 513 introduces the ability to place statements **before** explicit constructor invocations (`super()` or `this()`), enabling better validation and preprocessing of constructor arguments.

## The Problem Before JEP 513

Before this feature, you could NOT write code before `super()` or `this()`:

```java
// ❌ This was NOT allowed before JEP 513
class ValidatedUser extends Person {
  public ValidatedUser(String name, int age) {
    if (age < 0) {  // ERROR: Cannot have statements before super()
      throw new IllegalArgumentException("Age cannot be negative");
    }
    super(name, age);  // Must be first statement
  }
}
```

Workarounds were awkward:
- Use static helper methods
- Duplicate validation logic
- Validate after construction (too late!)

## The Solution with JEP 513

Now you can validate and preprocess arguments **before** calling `super()` or `this()`:

```java
// ✅ This is NOW allowed with JEP 513
class ValidatedUser extends Person {
  public ValidatedUser(String name, int age) {
    // Validate BEFORE calling super()
    if (age < 0) {
      throw new IllegalArgumentException("Age cannot be negative");
    }
    
    super(name, age);  // Call super() with validated arguments
  }
}
```

## Key Features

### 1. **Argument Validation**
Validate constructor parameters before passing them to parent constructors:

```java
class BankAccount {
  public BankAccount(String accountNumber, double balance) {
    if (balance < 0) {
      throw new IllegalArgumentException("Balance cannot be negative");
    }
    this(accountNumber, balance, "Standard");
  }
}
```

### 2. **Argument Preprocessing**
Transform or normalize arguments before construction:

```java
class NormalizedUser {
  public NormalizedUser(String firstName, String lastName) {
    // Normalize names before calling this()
    String normalizedFirst = firstName.trim().toUpperCase();
    String normalizedLast = lastName.trim().toUpperCase();
    
    this(normalizedFirst, normalizedLast, true);
  }
}
```

### 3. **Records with Validation**
Validate record components in compact constructors:

```java
record Point(double x, double y) {
  public Point {
    if (x < -100 || x > 100) {
      throw new IllegalArgumentException("X out of range");
    }
    if (y < -100 || y > 100) {
      throw new IllegalArgumentException("Y out of range");
    }
  }
}
```

### 4. **Complex Logic Before super()**
Perform calculations or complex validation:

```java
class Employee extends Person {
  public Employee(String name, int age, double salary) {
    // Complex validation
    if (salary < 15000) {
      throw new IllegalArgumentException("Salary too low");
    }
    
    // Adjust values if needed
    int validatedAge = age >= 65 ? 64 : age;
    
    super(name, validatedAge);
    this.salary = salary;
  }
}
```

## Important Restrictions

While you can now place statements before `super()`/`this()`, there are important restrictions:

### ❌ Cannot Use `this` or Instance Members

```java
class Example {
  private String field = "value";
  
  public Example(String param) {
    // ❌ ERROR: Cannot access 'this' or instance fields
    System.out.println(this.field);
    
    super();
  }
}
```

### ✅ Can Use Parameters and Static Members

```java
class Example {
  private static final String PREFIX = "USER_";
  
  public Example(String name) {
    // ✅ OK: Can use parameters
    String validated = name.trim();
    
    // ✅ OK: Can use static members
    String fullName = PREFIX + validated;
    
    this(fullName, true);
  }
}
```

## Use Cases

### 1. **Input Validation**
Fail fast with clear error messages:
```java
if (email == null || !email.contains("@")) {
  throw new IllegalArgumentException("Invalid email");
}
super(email);
```

### 2. **Data Normalization**
Ensure consistent data format:
```java
String normalized = name.trim().toUpperCase();
super(normalized);
```

### 3. **Type Conversion**
Convert or parse arguments:
```java
int parsedValue = Integer.parseInt(stringValue);
super(parsedValue);
```

### 4. **Conditional Logic**
Choose different construction paths:
```java
String accountType = balance >= 10000 ? "Premium" : "Standard";
this(accountNumber, balance, accountType);
```

## Benefits

1. **Better Encapsulation**: Validation logic in the constructor where it belongs
2. **Clearer Code**: No need for awkward static helper methods
3. **Fail Fast**: Detect invalid arguments before object construction
4. **More Flexible**: Preprocess arguments before passing to parent
5. **Type Safety**: Validate at compile time with preview features

## Running the Demo

```bash
# Compile with preview features enabled
./gradlew compileJava

# Run the demo
java --enable-preview -cp build/classes/java/main io.inorwa.jep513.FlexibleConstructorBodiesDemo
```

## Examples in This Demo

1. **Basic Validation**: Simple argument validation before `super()`
2. **Argument Preprocessing**: Normalize and transform arguments
3. **Complex Validation**: Multiple validation rules with detailed error messages
4. **Positional Records**: Record validation in compact constructors
5. **Subclass Validation**: Employee class with employee-specific validation

## References

- [JEP 513: Flexible Constructor Bodies (Second Preview)](https://openjdk.org/jeps/513)
- [Java Language Specification - Constructor Declarations](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html#jls-8.8)

## Version History

- **Java 22**: First Preview
- **Java 25**: Second Preview (current)

