package io.inorwa.jep507;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PatternMatchingTest {

  @ParameterizedTest
  @MethodSource("input")
  void primitivePatternMatchingTest(Object input, String expected) {
    assertThat(primitiveInstanceOf(input)).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("input")
  void primitivePatternMatchingSwichTest(Object input, String expected) {
    assertThat(primitiveInstanceOfSwitch(input)).isEqualTo(expected);
  }

  @Test
  void recordPatternMatchingTest() {
    Shape shape = new Rectangle(5.0, 3.0);
    String result = switch (shape) {
      case Rectangle r -> "Rectangle with length " + r.length() + " and width " + r.width();
      case Circle c -> "Circle with radius " + c.radius();
      default -> "Unknown shape";
    };
    assertThat(result).isEqualTo("Rectangle with length 5.0 and width 3.0");
  }

  String primitiveInstanceOf(Object status) {
    if (status instanceof int i) {
      return "is an integer: " + i;
    }
    if(status instanceof double d) {
      return "is a double: " + d;
    }

    if(status instanceof boolean b) {
      return "is an boolean: " + b;
    }

    return "";
  }

  String primitiveInstanceOfSwitch(Object status) {
    return switch (status) {
      case null -> "is null"; // not show value
      case int i -> "is an integer: " + i;
      case double d -> "is a double: " + d;
      case boolean b -> "is an boolean: " + b;
      default -> "";
    };
  }

  static Stream<Arguments> input() {
    return Stream.of(
        Arguments.of(null, "is null"),
        Arguments.of(1, "is an integer: 1"),
        Arguments.of(true, "is an boolean: true"),
        Arguments.of(3.14, "is a double: 3.14")
    );
  }
}

interface Shape { }

record Rectangle(double length, double width) implements Shape { }

record Circle(double radius) implements Shape { }

