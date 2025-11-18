package io.inorwa.jep514;

/**
 * GreetingApp - Demonstrates using command-line arguments
 * 
 * Even with simplified syntax, you can still access command-line arguments
 * when needed by declaring the String[] parameter.
 */
class GreetingApp {
  void main(String[] args) {
    System.out.println("=== Greeting Application ===\n");
    
    if (args.length == 0) {
      System.out.println("Hello, World!");
      System.out.println("\nUsage: java GreetingApp.java <name1> <name2> ...");
    } else {
      System.out.println("Hello to the following people:");
      for (int i = 0; i < args.length; i++) {
        System.out.println("  " + (i + 1) + ". " + args[i]);
      }
    }
  }
}

