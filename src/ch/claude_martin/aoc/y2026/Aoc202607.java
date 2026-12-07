package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Aoc202607 {

	sealed interface Info permits Absolute, Relative, Between {

	}

	value record Location(String name, Info info) implements Comparable<Location> {
		public Location(String name, Info info) {
			this.name = Objects.requireNonNull(name);
			this.info = info;
		}

		@Override
		public int compareTo(Location o) {
			return this.name.compareTo(o.name);
		}

		@Override
		public final boolean equals(Object o) {
			return o instanceof Location l && Objects.equals(name, l.name);
		}

		@Override
		public final int hashCode() {
			return name.hashCode();
		}

		@Override
		public final String toString() {
			return this.name + " is " + this.info;
		}

		Absolute locate(Function<String, Location> lookup) {
			return switch (this.info) {
			case null -> throw new RuntimeException(this.toString());
			case Absolute abs -> abs;
			case Relative(int x, int y, var from) -> {
				var abs = lookup.apply(from).locate(lookup);
				yield new Absolute(x + abs.x, y + abs.y);
			}
			case Between(var a, var b) -> {
				var absA = lookup.apply(a).locate(lookup);
				var absB = lookup.apply(b).locate(lookup);
				yield new Absolute((absA.x + absB.x) / 2, (absA.y + absB.y) / 2);
			}
			};
		}
	}

	value record Absolute(int x, int y) implements Comparable<Absolute>, Info {

		@Override
		public int compareTo(Absolute o) {
			final int c = Integer.compare(this.x, o.x);
			return c == 0 ? Integer.compare(this.y, o.y) : c;
		}

		@Override
		public final String toString() {
			return "at " + x + "," + y;
		}
	}

	value record Relative(int x, int y, String from) implements Comparable<Relative>, Info {

		@Override
		public int compareTo(Relative o) {
			final int c = Integer.compare(this.x, o.x);
			return c == 0 ? Integer.compare(this.y, o.y) : c;
		}

		@Override
		public final String toString() {
			return ((x >= 0) ? "+" : "") + x + "," + ((y >= 0) ? "+" : "") + y + " from " + from;
		}
	}

	value record Between(String a, String b) implements Comparable<Between>, Info {

		@Override
		public int compareTo(Between o) {
			final int c = this.a.compareTo(o.a);
			return c == 0 ? this.b.compareTo(o.b) : c;
		}

		@Override
		public final String toString() {
			return "between " + a + " and " + b;
		}
	}

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day07.txt");
		final StringBuilder bldr = new StringBuilder();

		final TreeSet<Location> parsed;
		try (var stream = Files.lines(path, US_ASCII)) {
			parsed = stream.map(line -> {
				bldr.setLength(0);
				int i = 0;
				while (line.charAt(i) != ' ')
					bldr.append(line.charAt(i++));
				final String name = bldr.toString();
				bldr.setLength(0);
				assert line.charAt(i) == ' ';
				i += 4;
				assert line.charAt(i) != ' ';
				final Info info;
				switch (line.charAt(i)) {
				case 'b' -> {// A is between B and C
					while (line.charAt(i) != ' ')
						i++;
					assert line.charAt(i) == ' ';
					i++;
					while (line.charAt(i) != ' ')
						bldr.append(line.charAt(i++));
					String a = bldr.toString();
					bldr.setLength(0);
					assert line.charAt(i) == ' ';
					i += 5;
					while (i < line.length())
						bldr.append(line.charAt(i++));
					String b = bldr.toString();
					info = new Between(a, b);
				}
				case 'a' -> {// A is at 123,456
					i += 2;
					int x = 0;
					while (line.charAt(++i) != ',') {
						x = x * 10 + Character.getNumericValue(line.charAt(i));
					}
					i++;
					int y = 0;
					while (i < line.length()) {
						y = y * 10 + Character.getNumericValue(line.charAt(i++));
					}
					info = new Absolute(x, y);
				}
				case '+', '-' -> {// ->Relative
					int x = 0;
					boolean neg = line.charAt(i) == '-';
					while (line.charAt(++i) != ',') {
						x = x * 10 + Character.getNumericValue(line.charAt(i));
					}
					if (neg)
						x = -x;
					i++; // ,
					int y = 0;
					neg = line.charAt(i) == '-';
					while (line.charAt(++i) != ' ') {
						y = y * 10 + Character.getNumericValue(line.charAt(i));
					}
					if (neg)
						y = -y;
					i += 6;
					while (i < line.length())
						bldr.append(line.charAt(i++));
					info = new Relative(x, y, bldr.toString());
				}
				default -> throw new IllegalArgumentException("Unexpected value: " + line);
				}
				return new Location(name, info);
			}).collect(Collectors.toCollection(TreeSet::new));
		}

		// IO.println(resolved);

		final Location shovel = parsed.ceiling(new Location("SHOVEL", null));

		IO.println(shovel);
		IO.println(parsed.ceiling(new Location("SWKSD", null)));
		// part 1:
		IO.println(shovel.locate(str -> parsed.ceiling(new Location(str, null))));

	}
}
