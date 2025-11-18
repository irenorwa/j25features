package io.inorwa.jep514;

/**
 * JEP 514: Ahead-of-Time Command-Line Ergonomics (Java 25)
 *
 * This JEP simplifies the Java command-line experience by allowing you to run
 * Java source files directly without explicit compilation.
 *
 * Key Features:
 * 1. Implicit main method - no need for public static void main(String[] args)
 * 2. Automatic source launching - java can run .java files directly
 * 3. Simplified syntax for learning and scripting
 * 4. Preview feature in Java 25
 *
 * This demonstrates the simplified main method syntax:
 * - void main() - instance main method (recommended)
 * - static void main() - static main method
 * - No String[] args needed if not used
 * - No public modifier required
 */
public class App {

  /**
   * Simplified main method - no modifiers, no parameters
   * This is the new style introduced in JEP 445 (Java 21) and refined in JEP 514
   */
  void main() {
    System.out.println("=== JEP 514: Ahead-of-Time Command-Line Ergonomics ===\n");

    demonstrateSimplifiedSyntax();
    demonstrateAutoCompilation();
    demonstrateScriptingUse();

    System.out.println("\n=== Demo Complete ===");
  }

  private void demonstrateSimplifiedSyntax() {
    System.out.println("1. Simplified Main Method Syntax");
    System.out.println("   - No 'public' modifier required");
    System.out.println("   - No 'static' modifier required (instance method)");
    System.out.println("   - No 'String[] args' parameter if not used");
    System.out.println("   - Makes Java more beginner-friendly\n");
  }

  private void demonstrateAutoCompilation() {
    System.out.println("2. Automatic Source File Launching");
    System.out.println("   Before JEP 514:");
    System.out.println("     $ javac App.java");
    System.out.println("     $ java io.inorwa.jep514.App");
    System.out.println();
    System.out.println("   With JEP 514:");
    System.out.println("     $ java App.java");
    System.out.println("   Or even:");
    System.out.println("     $ java --source 25 --enable-preview App.java\n");
  }

  private void demonstrateScriptingUse() {
    System.out.println("3. Scripting and Learning Benefits");
    System.out.println("   - Quick prototyping without build tools");
    System.out.println("   - Educational use - less boilerplate");
    System.out.println("   - Scripting with Java");
    System.out.println("   - Command-line tools in Java\n");
  }
}
