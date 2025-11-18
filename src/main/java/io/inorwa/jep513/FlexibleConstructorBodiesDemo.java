package io.inorwa.jep513;

import lombok.extern.slf4j.Slf4j;

/**
 * JEP 513: Flexible Constructor Bodies (Second Preview) - Java 25
 * <p>
 * This JEP allows statements to appear before explicit constructor invocations
 * (super() or this()), enabling validation and preprocessing of constructor arguments.
 * <p>
 * Before JEP 513, you could NOT place any statements before super() or this().
 * Now you can validate arguments, perform calculations, or prepare data before
 * calling the parent constructor or another constructor.
 * <p>
 * Key Features:
 * 1. Statements before super() or this()
 * 2. Validation of constructor arguments
 * 3. Preprocessing and transformation of arguments
 * 4. Better encapsulation and error handling
 * <p>
 * Restrictions:
 * - Cannot use 'this' or 'super' (except in super()/this() call)
 * - Cannot access instance fields or methods
 * - Can only use parameters, local variables, and static members
 */
@Slf4j
public class FlexibleConstructorBodiesDemo {

  public static void main(String[] args) {
    log.info("=== JEP 513: Flexible Constructor Bodies Demo ===\n");

    BasicValidation();
    ArgumentPreprocessing();
    ComplexValidation();
    PositionalRecords();
    SubclassWithValidation();

    log.info("\n=== Demo Complete ===");
  }

  /**
   * Example 1: Basic Argument Validation
   * Validate arguments before calling super()
   */
  private static void BasicValidation() {
    log.info("1. Basic Argument Validation");

    try {
      ValidatedUser user1 = new ValidatedUser("Alice", 25);
      log.info("  Created user: {} (age: {})", user1.getName(), user1.getAge());

      // This will throw an exception
      ValidatedUser user2 = new ValidatedUser("Bob", -5);
    } catch (IllegalArgumentException e) {
      log.info("  Validation failed: {}", e.getMessage());
    }
    log.info("");
  }

  /**
   * Example 2: Argument Preprocessing
   * Transform arguments before passing to super()
   */
  private static void ArgumentPreprocessing() {
    log.info("2. Argument Preprocessing");

    NormalizedUser user1 = new NormalizedUser("  alice  ", "  SMITH  ");
    log.info("  Created user: {} {}", user1.getFirstName(), user1.getLastName());

    NormalizedUser user2 = new NormalizedUser("bob", "jones");
    log.info("  Created user: {} {}", user2.getFirstName(), user2.getLastName());
    log.info("");
  }

  /**
   * Example 3: Complex Validation with Multiple Conditions
   */
  private static void ComplexValidation() {
    log.info("3. Complex Validation");

    try {
      BankAccount account1 = new BankAccount("ACC001", 1000.0);
      log.info("  Created account: {} with balance: ${}", 
          account1.getAccountNumber(), account1.getBalance());

      // This will fail - negative balance
      BankAccount account2 = new BankAccount("ACC002", -100.0);
    } catch (IllegalArgumentException e) {
      log.info("  Validation failed: {}", e.getMessage());
    }

    try {
      // This will fail - invalid account number
      BankAccount account3 = new BankAccount("", 100.0);
    } catch (IllegalArgumentException e) {
      log.info("  Validation failed: {}", e.getMessage());
    }
    log.info("");
  }

  /**
   * Example 4: Positional Records with Validation
   */
  private static void PositionalRecords() {
    log.info("4. Positional Records with Validation");

    try {
      Point point1 = new Point(3.0, 4.0);
      log.info("  Created point: ({}, {}) - distance from origin: {}", 
          point1.x(), point1.y(), point1.distanceFromOrigin());

      // This will fail - coordinates out of range
      Point point2 = new Point(150.0, 200.0);
    } catch (IllegalArgumentException e) {
      log.info("  Validation failed: {}", e.getMessage());
    }
    log.info("");
  }

  /**
   * Example 5: Subclass with Validation
   */
  private static void SubclassWithValidation() {
    log.info("5. Subclass with Validation");

    try {
      Employee emp1 = new Employee("Alice", 25, "EMP001", 50000.0);
      log.info("  Created employee: {} (ID: {}, Salary: ${})", 
          emp1.getName(), emp1.getEmployeeId(), emp1.getSalary());

      // This will fail - salary too low
      Employee emp2 = new Employee("Bob", 30, "EMP002", 5000.0);
    } catch (IllegalArgumentException e) {
      log.info("  Validation failed: {}", e.getMessage());
    }
    log.info("");
  }
}

/**
 * Base Person class
 */
@Slf4j
class Person {
  private final String name;
  private final int age;

  public Person(String name, int age) {
    this.name = name;
    this.age = age;
    log.debug("Person constructor: {} (age: {})", name, age);
  }

  public String getName() {
    return name;
  }

  public int getAge() {
    return age;
  }
}

/**
 * Example 1: ValidatedUser with argument validation before super()
 */
class ValidatedUser extends Person {
  public ValidatedUser(String name, int age) {
    // BEFORE JEP 513: This was NOT allowed - validation had to happen after super()
    // NOW: We can validate arguments BEFORE calling super()
    
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Name cannot be null or blank");
    }
    
    if (age < 0 || age > 150) {
      throw new IllegalArgumentException("Age must be between 0 and 150, got: " + age);
    }
    
    // Now call super() with validated arguments
    super(name, age);
  }
}

/**
 * Example 2: NormalizedUser with argument preprocessing before super()
 */
class NormalizedUser {
  private final String firstName;
  private final String lastName;

  public NormalizedUser(String firstName, String lastName) {
    // Preprocess arguments before calling this()
    // Trim whitespace and capitalize first letter
    
    String normalizedFirst = normalize(firstName);
    String normalizedLast = normalize(lastName);
    
    // Now call another constructor with normalized values
    this(normalizedFirst, normalizedLast, true);
  }

  private NormalizedUser(String firstName, String lastName, boolean normalized) {
    this.firstName = firstName;
    this.lastName = lastName;
  }

  private static String normalize(String str) {
    if (str == null || str.isBlank()) {
      return "";
    }
    String trimmed = str.trim();
    return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }
}

/**
 * Example 3: BankAccount with complex validation
 */
class BankAccount {
  private final String accountNumber;
  private final double balance;

  public BankAccount(String accountNumber, double balance) {
    // Multiple validation checks before calling this()
    
    if (accountNumber == null || accountNumber.isBlank()) {
      throw new IllegalArgumentException("Account number cannot be blank");
    }
    
    if (balance < 0) {
      throw new IllegalArgumentException("Balance cannot be negative");
    }
    
    if (balance > 1_000_000) {
      throw new IllegalArgumentException("Initial balance cannot exceed $1,000,000");
    }
    
    // Calculate and log initial state
    String accountType = balance >= 10000 ? "Premium" : "Standard";
    
    this(accountNumber, balance, accountType);
  }

  private BankAccount(String accountNumber, double balance, String accountType) {
    this.accountNumber = accountNumber;
    this.balance = balance;
  }

  public String getAccountNumber() {
    return accountNumber;
  }

  public double getBalance() {
    return balance;
  }
}

/**
 * Example 4: Record with validation in compact constructor
 */
record Point(double x, double y) {
  // Compact constructor with validation BEFORE canonical constructor
  public Point {
    // Validate coordinates before assigning to fields
    if (x < -100 || x > 100) {
      throw new IllegalArgumentException("X coordinate must be between -100 and 100");
    }
    
    if (y < -100 || y > 100) {
      throw new IllegalArgumentException("Y coordinate must be between -100 and 100");
    }
    
    // The canonical constructor is implicitly called after this block
  }

  public double distanceFromOrigin() {
    return Math.sqrt(x * x + y * y);
  }
}

/**
 * Example 5: Employee subclass with additional validation
 */
class Employee extends Person {
  private final String employeeId;
  private final double salary;

  public Employee(String name, int age, String employeeId, double salary) {
    // Validate employee-specific fields before calling super()
    
    if (employeeId == null || employeeId.isBlank()) {
      throw new IllegalArgumentException("Employee ID cannot be blank");
    }
    
    if (salary < 0) {
      throw new IllegalArgumentException("Salary cannot be negative");
    }
    
    if (salary < 15000) {
      throw new IllegalArgumentException("Salary must be at least $15,000");
    }
    
    // Calculate adjusted age if needed (e.g., retirement age check)
    int validatedAge = age;
    if (age >= 65) {
      validatedAge = 64; // Cap at retirement age
    }
    
    // Now call super() with validated/adjusted values
    super(name, validatedAge);
    
    // Initialize employee-specific fields
    this.employeeId = employeeId;
    this.salary = salary;
  }

  public String getEmployeeId() {
    return employeeId;
  }

  public double getSalary() {
    return salary;
  }
}

