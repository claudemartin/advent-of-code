package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntUnaryOperator;
import java.util.regex.Pattern;

public class Aoc202605 {
	static Pattern P = Pattern.compile("\\[([^\\[\\]]+?)\\]");

	enum Command {
		APP, MUL, DIV, REP, OCT, BCK;
	}

	value record Operation(String string, Command command, int param1, int param2) implements IntUnaryOperator {

		@Override
		public final String toString() {
			return string;
		}

		public int applyAsInt(int value) {
			return switch (this.command) {
			case Command.APP -> value * 10 + this.param1;
			case Command.MUL -> value * this.param1;
			case Command.DIV -> value / this.param1;
			case Command.REP -> replaceDigit(value);
			case Command.OCT -> toOct(value);
			case Command.BCK -> value / 10;
			default -> throw new IllegalArgumentException("Unexpected value: " + this.command);
			};
		}

		private int replaceDigit(int value) {
			int result = 0;
			int multiplier = 1;
			if (value == 0 && param1 == 0)
				return param2;
			while (value > 0) {
				int digit = value % 10;
				result += (digit == param1 ? param2 : digit) * multiplier;
				multiplier *= 10;
				value /= 10;
			}
			return result;
		}

		private int toOct(int value) {
			int result = 0;
			int multiplier = 1;
			while (value != 0) {
				result += (value % 8) * multiplier;
				value /= 8;
				multiplier *= 10;
			}
			return result;
		}
	}

	static Operation toOperation(String command) {
		return switch (command.length()) {
		case 1 -> new Operation(command, Command.APP, Integer.parseInt(command), -1);
		case 2 -> switch (command.charAt(0)) {
		case '*' -> new Operation(command, Command.MUL, Integer.parseInt(command.substring(1)), -1);
		case '/' -> new Operation(command, Command.DIV, Integer.parseInt(command.substring(1)), -1);
		default -> throw new RuntimeException(command);
		};
		case 3 -> new Operation(command, Command.OCT, -1, -1);
		case 4 ->
			command.charAt(1) == '-' ? new Operation(command, Command.REP, Integer.parseInt(command.substring(0, 1)),
					Integer.parseInt(command.substring(3, 4))) : new Operation(command, Command.BCK, -1, -1);
		default -> throw new RuntimeException(command);
		};
	}

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day05.txt");
		final List<Operation> operations;
		try (var stream = Files.lines(path, US_ASCII)) {
			operations = stream.parallel()
					.flatMap(line -> P.matcher(line).results().map(r -> r.group(1)).map(c -> toOperation(c))).toList();
		}
		IO.println(operations);
		{
			final Set<Integer> values = new HashSet<>();
			solve_part1(values, operations, 0, 0, 3);
			IO.println(values.stream().mapToInt(i -> i).sum());// 24342
		}
		{
			final Set<Integer> values = new HashSet<>();
			solve_part2(values, operations);
			IO.println(values.stream().mapToInt(i -> i).sum());// 38080805
		}
	}

	// This works for part 1, but uses recursion and throws StackOverflowError for part 2:
	static void solve_part1(Set<Integer> values, List<Operation> operations, int value, int pushed, int max) {
		values.add(value);
		if (++pushed > max)
			return;
		for (Operation operation : operations) {
			final int newValue = operation.applyAsInt(value);
			// IO.println(pushed + "\t".repeat(pushed) + value + " " + operation + " = " + newValue);
			solve_part1(values, operations, newValue, pushed, max);
		}
	}

	// Simple graph traversal for part 2:
	static void solve_part2(final Set<Integer> values, final List<Operation> operations) {
		final Queue<Integer> queue = new ArrayDeque<>();
		values.add(0);
		queue.add(0);
		while (!queue.isEmpty()) {
			final int oldValue = queue.remove();
			for (Operation operation : operations) {
				final int newValue = operation.applyAsInt(oldValue);
				if (newValue < 10000 && values.add(newValue)) {
					queue.add(newValue);
				}
			}
		}
	}

}
