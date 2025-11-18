package io.inorwa.jep511;

import java.util.Map;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
import module java.base; // base instead of wildcard import
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FruitMap {
  static void main(String[] args) {
    String[] fruits = new String[] { "apple", "berry", "citrus" };
    Map<String, String> m = Stream
        .of(fruits)
        .collect(Collectors.toMap(
            s -> s.toUpperCase().substring(0,1),
            Function.identity()));
    m.forEach((k, v) ->
        log.info("{} {}", k, v));
  }
}