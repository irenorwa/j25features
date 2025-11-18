# JEP 514: Ahead-of-Time Command-Line Ergonomics

## Overview

JEP 514 improves the command-line ergonomics for Java by making it easier to run Java programs without explicit compilation steps. This is particularly beneficial for:

- **Learning Java**: Less boilerplate means beginners can focus on logic
- **Scripting**: Use Java for command-line scripts like shell scripts
- **Prototyping**: Quick experimentation without build tools
- **Teaching**: Simpler examples for educational purposes

## Key Features

### 1. Simplified Main Method

**Before (Traditional Java):**
```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

**After (JEP 514):**
```java
class Hello {
    void main() {
        System.out.println("Hello, World!");
    }
}
```

**What Changed:**
- ❌ No `public` modifier required
- ❌ No `static` modifier required (instance method preferred)
- ❌ No `String[] args` parameter if not used
- ✅ Just `void main()` - that's it!

### 2. Direct Source File Execution

**Before:**
```bash
$ javac Hello.java
$ java Hello
```

**After:**
```bash
$ java Hello.java
```

No separate compilation step needed! Java automatically compiles and runs the source file.

### 3. Multiple Main Method Variants

All of these are valid:

```java
// Instance method (recommended)
void main() { }

// Static method
static void main() { }

// With arguments (when needed)
void main(String[] args) { }

// Traditional (still supported)
public static void main(String[] args) { }
```

## Examples in This Demo

### 1. App.java - Comprehensive Demo
Demonstrates the benefits and features of JEP 514.

```bash
# Using Gradle
./gradlew runJep514App

# Direct execution (no Gradle)
java --enable-preview --source 25 src/main/java/io/inorwa/jep514/App.java
```

### 2. SimpleExample.java - Minimal Syntax
The absolute simplest Java program possible.

```bash
# Using Gradle
./gradlew runSimpleExample

# Direct execution
java --enable-preview --source 25 src/main/java/io/inorwa/jep514/SimpleExample.java
```

### 3. GreetingApp.java - With Arguments
Shows how to use command-line arguments with simplified syntax.

```bash
# Using Gradle (with default arguments)
./gradlew runGreetingApp

# Using Gradle (with custom arguments)
./gradlew runGreetingApp --args="John Jane Jack"

# Direct execution
java --enable-preview --source 25 src/main/java/io/inorwa/jep514/GreetingApp.java Alice Bob
```

## Running All Demos

### Using Gradle

```bash
# Run all demos
./gradlew runAllJep514Demos

# Run individual demos
./gradlew runJep514App
./gradlew runSimpleExample
./gradlew runGreetingApp
```

### Using Shell Script

```bash
# Make the script executable
chmod +x src/main/java/io/inorwa/jep514/run.sh

# Run the script
./src/main/java/io/inorwa/jep514/run.sh
```

### Direct Java Execution

```bash
# Navigate to the jep514 directory
cd src/main/java/io/inorwa/jep514

# Run any example directly
java --enable-preview --source 25 App.java
java --enable-preview --source 25 SimpleExample.java
java --enable-preview --source 25 GreetingApp.java Alice Bob
```

## Use Cases

### 1. Quick Scripting

```java
// script.java
void main() {
    var files = new File(".").listFiles();
    for (var file : files) {
        System.out.println(file.getName());
    }
}
```

```bash
$ java script.java
```

### 2. Learning and Teaching

Students can focus on logic without boilerplate:

```java
void main() {
    int sum = 0;
    for (int i = 1; i <= 10; i++) {
        sum += i;
    }
    System.out.println("Sum: " + sum);
}
```

### 3. Prototyping

Quickly test ideas without setting up a project:

```java
void main() {
    var numbers = List.of(1, 2, 3, 4, 5);
    var doubled = numbers.stream()
        .map(n -> n * 2)
        .toList();
    System.out.println(doubled);
}
```

### 4. Command-Line Tools

Create simple CLI tools in Java:

```java
void main(String[] args) {
    if (args.length == 0) {
        System.err.println("Usage: tool.java <file>");
        System.exit(1);
    }
    // Process file...
}
```

## Important Notes

### Preview Feature

JEP 514 is a **preview feature** in Java 25, so you need to enable it:

```bash
# Compile
javac --enable-preview --release 25 App.java

# Run
java --enable-preview App

# Direct execution
java --enable-preview --source 25 App.java
```

### Method Resolution

When multiple main methods exist, Java uses this priority:

1. `static void main(String[] args)` - traditional
2. `static void main()` - static without args
3. `void main(String[] args)` - instance with args
4. `void main()` - instance without args

### Package Declarations

You can still use packages with simplified main methods:

```java
package com.example;

class App {
    void main() {
        System.out.println("Hello from package!");
    }
}
```

### Source File Launcher Limitations

When using `java File.java`:
- Only single-file programs work
- No external dependencies (unless on classpath)
- Compiled in memory (no .class files generated)
- Good for scripts and learning, not for production

## Benefits Summary

| Aspect | Traditional | JEP 514 |
|--------|------------|---------|
| Main method | `public static void main(String[] args)` | `void main()` |
| Compilation | Explicit `javac` step | Automatic |
| Boilerplate | High | Minimal |
| Learning curve | Steeper | Gentler |
| Scripting | Awkward | Natural |
| Production use | Standard | Preview |

## Comparison with Other Languages

JEP 514 makes Java more similar to scripting languages:

**Python:**
```python
print("Hello, World!")
```

**Java (with JEP 514):**
```java
void main() {
    System.out.println("Hello, World!");
}
```

**JavaScript:**
```javascript
console.log("Hello, World!");
```

## Migration Path

Existing code continues to work! You can:

1. Keep traditional `public static void main(String[] args)` - always supported
2. Gradually adopt simplified syntax in new code
3. Use traditional syntax for libraries/frameworks
4. Use simplified syntax for scripts/learning

## References

- [JEP 514: Ahead-of-Time Command-Line Ergonomics](https://openjdk.org/jeps/514)
- [JEP 445: Unnamed Classes and Instance Main Methods (Preview)](https://openjdk.org/jeps/445) - Java 21
- [Java Source File Launching](https://docs.oracle.com/en/java/javase/21/docs/specs/man/java.html#using-source-file-mode-to-launch-single-file-source-code-programs)

## Gradle Tasks Reference

```bash
# List all JEP 514 related tasks
./gradlew tasks --group application | grep -i jep514

# Run specific demos
./gradlew runJep514App
./gradlew runSimpleExample
./gradlew runGreetingApp --args="Custom Arguments"

# Run all demos
./gradlew runAllJep514Demos
```

## Troubleshooting

### Preview Feature Not Enabled

**Error:** Preview features are not enabled
**Solution:** Add `--enable-preview` flag:
```bash
java --enable-preview --source 25 App.java
```

### Wrong Java Version

**Error:** Class file version mismatch
**Solution:** Ensure you're using Java 25:
```bash
java --version
# Should show: openjdk 25 or later
```

### Package Declaration Issues

**Error:** Class not found
**Solution:** Run from the correct directory or use full package path:
```bash
# From project root
java --enable-preview --source 25 src/main/java/io/inorwa/jep514/App.java
```

