package io.inorwa.jep507;

public class SwitchDemo {
  static void main(String[] args) {
    primitiveTypeSwitchExample();
  }

  /**
   The first restriction is that pattern matching for switch (JEP 441)
   does not support primitive type patterns, i.e., type patterns that specify a primitive type.
   Only type patterns that specify a reference type are supported, such as case Integer i or case String s.
   (Since Java 21, record patterns (JEP 440) are also supported for switch.)
   */
  private static void primitiveTypeSwitchExample() {
    int status = 1;
    var rslt = switch (status) {
      case 0 -> "okay";
      case 1 -> "warning";
      case 2 -> "error";
      default -> "unknown status: " + status;
    };
  }
}
