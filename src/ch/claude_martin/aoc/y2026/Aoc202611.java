package ch.claude_martin.aoc.y2026;

import static java.util.Objects.nonNull;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

import ch.claude_martin.aoc.y2026.Aoc202611.Program.Interval;

public class Aoc202611 {
	public static void main(String... args) throws IOException {
		solve("""
				acc = acc + 48 if acc < 460
				acc = 1538 - acc
				acc = 2109 - acc if acc > 1055
				acc = acc + 513
				acc = acc + -8 if acc > 1554
				acc = 3937 - acc
				acc = 4773 - acc if acc > 2385
				acc = acc + 1 if acc > 2380
				acc = 4765 - acc if acc < 2382
				acc = acc + -1 if acc < 2384
				acc = 4769 - acc if acc < 2385
				acc = acc + -359
				""");
		solve(Path.of("./input/day11.txt"));
	}

	static void solve(String input) throws IOException {
		final Program program;
		try (final BufferedReader reader = new BufferedReader(new StringReader(input))) {
			program = parse(reader);
		}
		solve(program);
	}

	static void solve(Path path) throws IOException {
		final Program program;
		try (final BufferedReader reader = Files.newBufferedReader(path)) {
			program = parse(reader);
		}
		solve(program);
	}

	static void solve(Program program) {
		program.print();
		IO.println();
		IO.print("Result (Part One): ");
		IO.println(program.calculatePart1());
		IO.print("Result (Part Two): ");
		IO.println(program.calculatePart2());
		IO.println();
		IO.println();
	}

	/// Creates the lake bed. Caller must close the reader.
	static Program parse(BufferedReader reader) throws IOException {

		final var instructions = new ArrayList<Instruction>();
		for (String line; nonNull(line = reader.readLine());) {
			try {
				if (!line.isBlank()) {
					final String[] split = line.split(" ");
					final Operation op;
					final long value;
					switch (split[3]) {
					case "+" -> {
						op = Operation.PLUS;
						value = Long.parseLong(split[4]);
					}
					case "-" -> {
						op = Operation.MINUS;
						value = Long.parseLong(split[2]);
					}
					default -> throw new RuntimeException(line);
					}

					final Condition condition;
					final long comparator;
					if (split.length > 5) {
						if (split[7].equals(">"))
							condition = Condition.GREATER_THAN;
						else
							condition = Condition.LESS_THAN;
						comparator = Long.parseLong(split[8]);
					} else {
						condition = Condition.NONE;
						comparator = 0;
					}
					instructions.add(new Instruction(op, value, condition, comparator));
				}
			} catch (Exception e) {
				throw new RuntimeException(line, e);
			}
		}
		return new Program(instructions);
	}

	// The list of instructions.
	value record Program(SequencedCollection<Instruction> instructions) implements Iterable<Instruction> {
		@Override
		public Iterator<Instruction> iterator() {
			return instructions.iterator();
		}

		public void print() {
			for (var i : instructions) {
				i.print();
			}
		}

		/// Mathematical instructions (additions/subtractions) are applied to a register
		/// (acc), some of which are conditional. Starts with 2026 and computes the final
		/// result of these instructions.
		long calculatePart1() {
			long acc = 2026L;
			for (var i : instructions) {
				acc = i.calculate(acc);
			}
			return acc;
		}

		/// THis uses backward interval propagation to find the total number of distinct
		/// initial values that would result in the same final value (2026), avoiding a
		/// brute-force search by tracking ranges of possible numbers.
		long calculatePart2() {
			List<Interval> currentIntervals = List.of(new Interval(2026, 2026));

			for (final var instruction : instructions.reversed()) {
				final List<Interval> nextIntervals = new ArrayList<>();

				for (Interval interval : currentIntervals) {
					// Case 1: The instruction was applied
					final var reversed = instruction.reverseInterval(interval);
					final var appliedMatch = reversed.intersect(instruction.getConditionRange());
					appliedMatch.ifPresent(nextIntervals::add);

					// Case 2: The instruction was skipped
					final var oppositeRange = instruction.getOppositeConditionRange();
					oppositeRange.flatMap(interval::intersect).ifPresent(nextIntervals::add);
				}
				currentIntervals = mergeIntervals(nextIntervals);
			}

			return currentIntervals.stream().mapToLong(Interval::count).sum();
		}

		List<Interval> mergeIntervals(List<Interval> intervals) {
			if (intervals.isEmpty()) {
				return Collections.emptyList();
			}

			intervals.sort(Comparator.comparing(inv -> inv.low));

			List<Interval> merged = new ArrayList<>();
			Interval current = intervals.get(0);
			for (int i = 1; i < intervals.size(); i++) {
				Interval next = intervals.get(i);
				if (next.low <= current.high + 1) {
					current = new Interval(current.low, Math.max(current.high, next.high));
				} else {
					merged.add(current);
					current = next;
				}
			}
			merged.add(current);
			return merged;
		}

		value record Interval(long low, long high) {
			Optional<Interval> intersect(Interval other) {
				final long newLow = Math.max(low, other.low);
				final long newHigh = Math.min(high, other.high);
				return (newLow > newHigh) ? Optional.empty() : Optional.of(new Interval(newLow, newHigh));
			}

			long count() {
				return this.high - this.low + 1L;
			}
		}

	}

	// @formatter:off
	enum Operation {
		PLUS {
			@Override long apply(long acc, long val) { return acc + val; }
			@Override Interval reverse(Interval in, long value) { return new Interval(in.low() - value, in.high() - value); }
			@Override void print(Consumer<String> out, long value) { out.accept("acc + "); out.accept(Long.toString(value)); }
		},
		MINUS {
			@Override long apply(long acc, long val) { return val - acc; }
			@Override Interval reverse(Interval in, long value) { return new Interval(value - in.high(), value - in.low());  }
			@Override void print(Consumer<String> out, long value) {out.accept(Long.toString(value)); out.accept(" - acc"); }
		};

		abstract long apply(long acc, long val);
	    abstract Interval reverse(Interval in, long value);
		abstract void print(Consumer<String> out, long value);
	}

	enum Condition {
		NONE {
			@Override boolean test(long a, long b) { return true; }
			@Override Interval getRange(long threshold) { return new Interval(Long.MIN_VALUE, Long.MAX_VALUE); }
			@Override Optional<Interval> getOppositeRange(long threshold) { return Optional.empty(); }
			@Override void print(Consumer<String> out, long threshold) {}
		},
		GREATER_THAN {
			@Override boolean test(long a, long b) { return a > b; }
			@Override Interval getRange(long threshold) { return new Interval(threshold + 1, Long.MAX_VALUE); }
			@Override Optional<Interval> getOppositeRange(long threshold) { return Optional.of(new Interval(Long.MIN_VALUE, threshold)); }
			@Override void print(Consumer<String> out, long threshold) { out.accept(" if acc > "); out.accept(Long.toString(threshold)); }
		},
		LESS_THAN {
			@Override boolean test(long a, long b) { return a < b; }
			@Override Interval getRange(long threshold) { return new Interval(Long.MIN_VALUE, threshold - 1); }
			@Override Optional<Interval> getOppositeRange(long threshold) { return Optional.of(new Interval(threshold, Long.MAX_VALUE)); }
			@Override void print(Consumer<String> out, long threshold) { out.accept(" if acc < "); out.accept(Long.toString(threshold)); }
		};

		abstract boolean test(long a, long b);
	    abstract Interval getRange(long threshold);
	    abstract Optional<Interval> getOppositeRange(long threshold);
		abstract void print(Consumer<String> out, long threshold);
	}
	// @formatter:on

	value record Instruction(Operation operation, long value, Condition condition, long threshold) {

		Interval reverseInterval(Interval in) {
			return this.operation.reverse(in, this.value);
		}

		Interval getConditionRange() {
			return this.condition.getRange(this.threshold);
		}

		Optional<Interval> getOppositeConditionRange() {
			return this.condition.getOppositeRange(this.threshold);
		}

		public void print() {
			print(IO::print);
			IO.println();
		}

		public void print(Consumer<String> out) {
			out.accept("acc = ");
			this.operation.print(out, this.value);
			this.condition.print(out, this.threshold);
		}

		@Override
		public String toString() {
			StringBuilder b = new StringBuilder();
			print(b::append);
			return b.toString();
		}

		long calculate(long acc) {
			if (!this.condition.test(acc, this.threshold)) {
				return acc;
			}
			return this.operation.apply(acc, this.value);
		}
	}
}
