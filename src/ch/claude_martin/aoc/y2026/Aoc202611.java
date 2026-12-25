package ch.claude_martin.aoc.y2026;

import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Aoc202611 {
	public static void main(String... args) throws IOException {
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

		IO.println(program);
		program.print();
		IO.println();
		IO.print("Result (Part One): ");
		IO.println(program.calculate());
		IO.println();
	}

	/// Creates the lake bed. Caller must close the reader.
	static Program parse(BufferedReader reader) throws IOException {

		List<Instruction> instructions = new ArrayList<>();
		for (String line; (line = reader.readLine()) != null;) {
			try {
				if (!line.isBlank()) {
					String[] split = line.split(" ");
					final Operation op;
					final BigInteger value;
					if (split[3].equals("+")) {
						op = Operation.PLUS;
						assert split[2].equals("+");
						value = new BigInteger(split[4]);
					} else {
						assert split[4].equals("acc");
						assert split[2].equals("-");
						op = Operation.MINUS;
						value = new BigInteger(split[2]);
					}

					Condition ccondition = Condition.NONE;
					BigInteger comparator = null;
					if (split.length > 5) {
						assert split[5].equals("if");
						if (split[7].equals(">"))
							ccondition = Condition.GREATER_THAN;
						else
							ccondition = Condition.LESS_THAN;
						comparator = new BigInteger(split[8]);
					}
					instructions.add(new Instruction(op, value, ccondition, comparator));
				}
			} catch (Exception e) {
				throw new RuntimeException(line, e);
			}
		}
		final Program program = new Program(instructions);

		return program;
	}

	final static class Program implements Iterable<Instruction> {
		final private List<Instruction> instructions;

		public Program(List<Instruction> instructions) {
			this.instructions = List.copyOf(instructions);
		}

		public BigInteger compute() {
			return BigInteger.ZERO;
		}

		@Override
		public Iterator<Instruction> iterator() {
			return instructions.iterator();
		}

		@Override
		public String toString() {
			return instructions.toString();
		}

		public void print() {
			for (var i : instructions)
				i.print();
		}

		BigInteger calculate() {
			BigInteger acc = BigInteger.valueOf(2026);
			for (var i : instructions)
				acc = i.calculate(acc);
			return acc;
		}
	}

	enum Operation {
		PLUS, MINUS;
	}

	enum Condition {
		NONE, GREATER_THAN, LESS_THAN;
	}

	value record Instruction(Operation operation, BigInteger value, Condition condition, BigInteger comparator) {

		public void print() {
			IO.print("acc = ");
			if (operation == Operation.PLUS) {
				IO.print("acc + ");
				IO.print(value);
			} else {
				IO.print(value);
				IO.print(" - acc");
			}
			switch (condition) {
			case GREATER_THAN -> {
				IO.print(" if acc > ");
				IO.print(comparator);
			}
			case LESS_THAN -> {
				IO.print(" if acc < ");
				IO.print(comparator);
			}
			default -> {
			}
			}
			IO.println();
		}

		@Override
		public final String toString() {
			StringBuilder b = new StringBuilder();
			b.append("acc = ");
			if (operation == Operation.PLUS) {
				b.append("acc + ");
				b.append(value);
			} else {
				b.append(value);
				b.append(" - acc");
			}
			switch (condition) {
			case GREATER_THAN -> {
				b.append(" if acc > ");
				b.append(comparator);
			}
			case LESS_THAN -> {
				b.append(" if acc < ");
				b.append(comparator);
			}
			default -> {
			}
			}
			return b.toString();
		}

		BigInteger calculate(BigInteger acc) {
			switch (condition) {
			case GREATER_THAN -> {
				if (acc.compareTo(comparator) <= 0)
					return acc;
			}
			case LESS_THAN -> {
				if (acc.compareTo(comparator) >= 0)
					return acc;
			}
			case NONE -> {
				// continue
			}
			}

			switch (operation) {
			case PLUS: {
				return acc.add(value);
			}
			case MINUS: {
				return value.subtract(acc);
			}
			}
			throw new IllegalStateException(this.toString());
		}
	}
}
