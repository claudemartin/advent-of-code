package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Aoc202601 {

	public static void main(String... args) throws IOException {
		var groups = Files.lines(Path.of("./input/day01.txt")).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
		var result = groups.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue().reversed())
				.limit(3)
				.map(e -> Long.parseLong(e.getKey())).reduce((a, b) -> a * b).orElseThrow();
		IO.println(result);
		
		var result2 = groups.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue())
				.limit(3)
				.map(e -> Long.parseLong(e.getKey())).reduce((a, b) -> a * b).orElseThrow();
		IO.println(result2);
	}

}


