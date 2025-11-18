package io.inorwa.jep507;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class SwitchTest {

  /**
   The first restriction is that pattern matching for switch (JEP 441)
   does not support primitive type patterns, i.e., type patterns that specify a primitive type.
   Only type patterns that specify a reference type are supported, such as case Integer i or case String s.
   (Since Java 21, record patterns (JEP 440) are also supported for switch.)
   */
  @ParameterizedTest(name = "primitiveTypeSwitch with status={0}")
  @CsvSource({
      "0, okay",
      "1, warning",
      "2, error",
      "3, unknown status: 3",
      "-1, unknown status: -1"
  })
  void primitiveTypeSwitchTest(int status, String expected) {
    assertThat(primitiveTypeSwitch(status)).isEqualTo(expected);
  }

  @ParameterizedTest(name = "primitiveTypeSwitch with status={0}")
  @CsvSource({
      "0, okay",
      "1, warning",
      "2, error",
      "3, unknown status: 3",
      "-1, unknown status: -1"
  })
  void primitiveTypeSwitchWithDefaultTest(int status, String expected) {
    assertThat(primitiveTypeSwitchWithDefault(status)).isEqualTo(expected);
  }

  @ParameterizedTest(name = "primitiveTypeSwitch with status={0}")
  @CsvSource({
      "0, okay",
      "1, warning",
      "2, error",
      "3, status is under 15: 3",
      "-1, status is negative: -1",
      "11, status is too high: 11",
      "16, status is way too high: 16",
  })
  void switchWithWhenTest(int status, String expected) {
    assertThat(switchWithWhen(status)).isEqualTo(expected);
  }

  String primitiveTypeSwitch(int status) {
    return switch (status) {
      case 0 -> "okay";
      case 1 -> "warning";
      case 2 -> "error";
      default -> "unknown status: " + status;
    };
  }

  /**
   * Turning the default clause into a case clause with a primitive type pattern that exposes the matched value.
   */
  String primitiveTypeSwitchWithDefault(int status) {
    return switch (status) {
      case 0 -> "okay";
      case 1 -> "warning";
      case 2 -> "error";
      case int i -> "unknown status: " + i;
    };
  }

  String switchWithWhen(int status) {
    return switch (status) {
      case 0 -> "okay";
      case 1 -> "warning";
      case 2 -> "error";
      case int i when i < 0 -> "status is negative: " + i;
      case int i when i > 15 -> "status is way too high: " + i;
      case int i when i > 10 -> "status is too high: " + i;
      case int i when i < 15 -> "status is under 15: " + i;
      case int i -> "unknown status: " + i;
    };
  }

}
