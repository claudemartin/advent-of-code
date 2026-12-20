package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// This one is a bit chaotic. Using BigInteger was certainly a mistake and just
/// not necessary at all. I had to replace that with double. I didn't know what
/// rules are needed to actually solve this. So I just added rules, sometimes
/// even removed it because it couldn't find the necessary pattern anyway. I
/// don't feel like improving this. THe biggest issue is that I have to use so
/// many nested loops. I'm sure there would be a much better way to propagate the
/// rules. I just process all elements in the queue until I found the SHOVEL and
/// the X. One simple trick I use is that I order the names by natural order, so
/// that replacing synonyms isn't arbitrary.
public class Aoc202607 {

	sealed interface Info permits Absolute, Relative, Between {
		boolean holdsReferenceTo(String name);

		Stream<String> references();

		default boolean isEquivalent(Info other) {
			return this.equals(other);
		}
	}

	value record Location(String name, List<Info> infos) implements Comparable<Location> {
		public Location(String name) {
			this(Objects.requireNonNull(name), new ArrayList<>());
		}

		public Location(String name, Info... infos) {
			this(Objects.requireNonNull(name), new ArrayList<>(Arrays.asList(infos)));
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
			if (this.infos.isEmpty())
				return this.name + " is only mentioned";
			return this.infos.stream().map(i -> this.name + " is " + i.toString()).collect(Collectors.joining("\n"));
		}

		Optional<Absolute> getAbsolutePosition() {
			for (var info : this.infos) {
				if (info instanceof Absolute abs) {
					return Optional.of(abs);
				}
			}
			return Optional.empty();
		}

		public boolean holdsReferenceTo(String name) {
			return infos.stream().anyMatch(i -> i.holdsReferenceTo(name));
		}

		public Stream<String> references() {
			return this.infos.stream().flatMap(i -> i.references());
		}

		public Optional<Relative> getRelative(Location other) {
			var result = this.infos.stream()
					.filter(i -> i instanceof Relative(_, _, String from) && from.equals(other.name))
					.map(Relative.class::cast).findAny();
			if (result.isPresent())
				return result;
			result = other.infos.stream()
					.filter(i -> i instanceof Relative(_, _, String from) && from.equals(this.name))
					.map(Relative.class::cast).findAny();
			if (result.isPresent()) {
				var reversed = result.get();
				var rel = new Relative(-reversed.x, -reversed.y, other.name);
				this.infos.add(rel);
				return Optional.of(rel);
			}
			return Optional.empty();
		}

		public void addAbsolute(final Absolute absolute, Map<String, Location> parsed) {
			if (getAbsolutePosition().orElse(null) instanceof Absolute(var x, var y)) {
				assert x == absolute.x && y == absolute.y;
				return;
			}
			this.infos.add(absolute);
			this.propagate(absolute, parsed);
		}

		/// This tries to calculate the absolute position of other locations based on
		/// the fact that we know the absolute position of this location.
		public void propagate(final Absolute absolute, Map<String, Location> parsed) {
			for (Info other : this.infos) {
				switch (other) {
				case Absolute _ -> {
				}
				case Relative(var x, var y, String from) -> {
					var fromLoc = parsed.get(from);
					if (fromLoc.getAbsolutePosition().isEmpty()) {
						fromLoc.addAbsolute(new Absolute(absolute.x - x, absolute.y - y), parsed);
					}
				}
				case Between(String a, String b) -> {
					final var locA = parsed.get(a);
					final var posA = locA.getAbsolutePosition();
					final var locB = parsed.get(b);
					final var posB = locB.getAbsolutePosition();
					if (posA.isEmpty() != posB.isEmpty()) {
						final var known = posA.or(() -> posB).get();
						final var x = absolute.x * 2d - known.x;
						final var y = absolute.y * 2d - known.y;
						(posA.isEmpty() ? locA : locB).addAbsolute(new Absolute(x, y), parsed);
					}
				}
				}
			}
			for (var info : this.infos) {
				if (info instanceof Between(var a_, var b_)) {
					final var a = parsed.get(a_);
					final var b = parsed.get(b_);
					// Location of "current" is known.
					// Current is between A and B.
					// Find C so that C is between D and E.
					// D is relative to A, E is relative to B. (Or vice versa.)
					for (var c : parsed.values()) {
						if (c == this || c == a || c == b || c.getAbsolutePosition().isPresent())
							continue;
						c: for (var cinfo : List.copyOf(c.infos)) {
							if (cinfo instanceof Between(var d_, var e_)) {
								final Location d = parsed.get(d_);
								final Location e = parsed.get(e_);
								for (var first : List.of(a, b)) {
									var second = first == a ? b : a;
									for (var third : List.of(d, e)) {
										final var fourth = third == d ? e : d;
										final var r1 = third.getRelative(first);
										final var r2 = fourth.getRelative(second);
										if (r1.isPresent() && r2.isPresent()) {
											// C = current + (r1 + r2) / 2
											final var dx = (r1.get().x + r2.get().x) / 2d;
											final var dy = (r1.get().y + r2.get().y) / 2d;
											c.addAbsolute(new Absolute(absolute.x + dx, absolute.y + dy), parsed);
											continue c;
										}
									}
								}
							}
						}
					}
				}
			}
		}
	}

	static final DecimalFormat FORMAT = new DecimalFormat("0.####");

	value record Absolute(double x, double y) implements Comparable<Absolute>, Info {

		@Override
		public int compareTo(Absolute o) {
			final int c = Objects.compare(this.x, o.x, Comparator.naturalOrder());
			return c == 0 ? Objects.compare(this.y, o.y, Comparator.naturalOrder()) : c;
		}

		@Override
		public final String toString() {
			return "at " + FORMAT.format(x) + "," + FORMAT.format(y);
		}

		@Override
		public boolean holdsReferenceTo(String name) {
			return false;
		}

		@Override
		public Stream<String> references() {
			return Stream.empty();
		}
	}

	value record Relative(double x, double y, String from) implements Comparable<Relative>, Info {

		Relative(int x, int y, String from) {
			this((double) x, (double) y, from);
		}

		@Override
		public int compareTo(Relative o) {
			final int c = Objects.compare(this.x, o.x, Comparator.naturalOrder());
			return c == 0 ? Objects.compare(this.y, o.y, Comparator.naturalOrder()) : c;
		}

		@Override
		public final String toString() {
			// same as new DecimalFormat("+0.####;-0.####")
			return ((x >= 0d) ? "+" : "") + FORMAT.format(x) + "," + ((y >= 0d) ? "+" : "") + FORMAT.format(y)
					+ " from " + from;
		}

		@Override
		public boolean holdsReferenceTo(String name) {
			return Objects.equals(name, this.from);
		}

		@Override
		public Stream<String> references() {
			return Stream.of(this.from);
		}
	}

	value record Between(String a, String b) implements Comparable<Between>, Info {
		Between {
			if (b.compareTo(a) < 0) {
				var tmp = a;
				a = b;
				b = tmp;
			}
		}

		@Override
		public int compareTo(Between o) {
			final int c = this.a.compareTo(o.a);
			return c == 0 ? this.b.compareTo(o.b) : c;
		}

		@Override
		public final String toString() {
			return "between " + a + " and " + b;
		}

		@Override
		public boolean holdsReferenceTo(String name) {
			return Objects.equals(name, this.a) || Objects.equals(name, this.b);
		}

		@Override
		public Stream<String> references() {
			return Stream.of(this.a, this.b);
		}

		@Override
		public boolean isEquivalent(Info other) {
			return this.equals(other) || (other instanceof Between b && this.a.equals(b.b) && this.b.equals(b.a));
		}
	}

	static Map<String, Location> parse(Path path) throws IOException {
		final StringBuilder bldr = new StringBuilder();

		final Map<String, Location> parsed;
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
				case '+', '-' -> {// -> Relative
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
				return new Location(name, new ArrayList<>(List.of(info)));
			}).collect(Collectors.toMap(Location::name, Function.identity(), //
					(a, b) -> {
						a.infos.addAll(b.infos);
						return new Location(a.name, a.infos);
					}, HashMap::new));

			// Add those, that are only mentioned somewhere:
			for (Location location : List.copyOf(parsed.values())) {
				for (var info : location.infos) {
					switch (info) {
					case Absolute _ -> {
					}
					case Relative(var _, var _, var from) -> {
						parsed.computeIfAbsent(from, name -> new Location(name, new ArrayList<>()));
					}
					case Between(var a, var b) -> {
						parsed.computeIfAbsent(a, name -> new Location(name, new ArrayList<>()));
						parsed.computeIfAbsent(b, name -> new Location(name, new ArrayList<>()));
					}
					}
				}

			}
		}
		return parsed;
	}

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day07.txt");
		final Map<String, Location> parsed = parse(path);

		final Location shovel = parsed.get("SHOVEL");
		final Location targetX = parsed.get("X");

		// The queue will just always hold all the locations.
		final LinkedList<Location> queue = new LinkedList<>(parsed.values());
		long count = 0;
		while (!queue.isEmpty()) {
			if (count % 100 == 0) {
				handleSynonyms(parsed, queue);
			}
			final var current = queue.removeFirst();

			for (int i = 0; i < current.infos.size(); i++) {
				for (int j = i + 1; j < current.infos.size(); j++) {
					final var i1 = current.infos.get(i);
					final var i2 = current.infos.get(j);
					if (i1 instanceof Between(var a, var b) && i2 instanceof Between(var c, var d)) {
						final var locA = parsed.get(a);
						final var locB = parsed.get(b);
						final var locC = parsed.get(c);
						final var locD = parsed.get(d);
						if (a.equals(c) && !b.equals(d)) {
							locB.getAbsolutePosition().ifPresent(posB -> locD.addAbsolute(posB, parsed));
							locD.getAbsolutePosition().ifPresent(posD -> locB.addAbsolute(posD, parsed));
						} else if (a.equals(d) && !b.equals(c)) {
							locB.getAbsolutePosition().ifPresent(posB -> locC.addAbsolute(posB, parsed));
							locC.getAbsolutePosition().ifPresent(posC -> locB.addAbsolute(posC, parsed));
						} else if (b.equals(c) && !a.equals(d)) {
							locA.getAbsolutePosition().ifPresent(posA -> locD.addAbsolute(posA, parsed));
							locD.getAbsolutePosition().ifPresent(posD -> locA.addAbsolute(posD, parsed));
						} else if (b.equals(d) && !a.equals(c)) {
							locA.getAbsolutePosition().ifPresent(posA -> locC.addAbsolute(posA, parsed));
							locC.getAbsolutePosition().ifPresent(posC -> locA.addAbsolute(posC, parsed));
						}
					}
				}
			}
			Absolute absolute = current.getAbsolutePosition().orElse(null);
			if (absolute == null) {
				for (var info : List.copyOf(current.infos)) {
					switch (info) {
					case null -> throw new NullPointerException(current.toString());
					case Absolute abs -> {
						absolute = abs; // should not happen
					}
					case Relative(var x, var y, var from) -> {
						final Location locFrom = parsed.get(from);
						var abs = locFrom.getAbsolutePosition();
						if (abs.isEmpty())
							continue;
						absolute = new Absolute(x + abs.get().x, y + abs.get().y);
						current.addAbsolute(absolute, parsed);
					}
					case Between(var a_, var b_) -> {
						final var a = parsed.get(a_);
						final var absA = a.getAbsolutePosition();
						if (absA.isEmpty())
							continue;
						final var b = parsed.get(b_);
						final var absB = b.getAbsolutePosition();
						if (absB.isEmpty())
							continue;

						absolute = new Absolute((absA.get().x + absB.get().x) / 2d, (absA.get().y + absB.get().y) / 2d);
						current.addAbsolute(absolute, parsed);
					}
					}

				}
			}

			if (absolute != null) {
				if (current == targetX && shovel.getAbsolutePosition().isPresent())
					break;
				// this was probably just called, so this just does it again, but sometimes
				// "current" wasn't changed, but something that references it.
				current.propagate(absolute, parsed);
			}
			// re-queue, so connecting-between can be re-attempted later
			queue.addLast(current);

			if (count++ > 100_000) {
				IO.println("================================================================");
				parsed.values().stream().filter(l -> !l.infos.isEmpty()).forEach(IO::println);
				IO.println("================================================================");
				IO.println("It seems, we didn't find a solution :-(");
				break;
			}
		}

		// part 1:
		IO.print("SHOVEL is ");
		IO.println(shovel.getAbsolutePosition().map(s -> s.toString()).orElse("missing")); // 14260,19169
		// part 2:
		IO.print("X is ");
		IO.println(targetX.getAbsolutePosition().map(s -> s.toString()).orElse("missing")); // 14150,13947
	}

	static void handleSynonyms(Map<String, Location> parsed, Collection<Location> queue) {
		value record Synonyms(Location oldLoc, Location newLoc) implements Comparable<Synonyms> {
			Synonyms {
				if (oldLoc.compareTo(newLoc) > 0) {
					var tmp = oldLoc;
					oldLoc = newLoc;
					newLoc = tmp;
				}
			}

			@Override
			public int compareTo(Synonyms other) {
				int c = oldLoc.name.compareTo(other.oldLoc.name);
				return c != 0 ? c : newLoc.name.compareTo(other.newLoc.name);
			}
		}

		// find synonyms and replace one with the other:
		final TreeSet<Synonyms> synonyms = new TreeSet<>();
		for (Location loc1 : parsed.values()) {
			for (Location loc2 : parsed.values()) {
				if (loc1.compareTo(loc2) >= 0)
					continue;
				for (Info info1 : loc1.infos) {
					for (Info info2 : loc2.infos) {
						if (info1.isEquivalent(info2)) {
							// loc1.name and loc2.name mean the same.
							assert !"SHOVEL".equals(loc1.name);
							assert !"X".equals(loc2.name);
							synonyms.add(new Synonyms(loc1, loc2));
						}

					}
				}
			}
			for (int i = 0; i < loc1.infos.size(); i++) {
				final var i1 = loc1.infos.get(i);
				// loc1 is x,y from B
				// C is -x,-y from loc1
				// A = C
				if (i1 instanceof Relative(var x1, var y1, String b) && parsed.get(b).infos.stream()
						.filter(i2 -> i2 instanceof Relative(var x2, var y2, var _) && x1 == -x2 && y1 == -y2).findAny()
						.orElse(null) instanceof Relative(var _, var _, var c)) {
					if (!loc1.name.equals(c))
						synonyms.add(new Synonyms(parsed.get(loc1.name), parsed.get(c)));
				}
				for (int j = i + 1; j < loc1.infos.size(); j++) {
					final var i2 = loc1.infos.get(j);
					if (i1 instanceof Relative(var x1, var y1, String b)
							&& i2 instanceof Relative(var x2, var y2, String c) && ((x1 == x2 && y1 == y2))) {
						// A is x,y from B
						// A is x,y from C
						if (!b.equals(c))
							synonyms.add(new Synonyms(parsed.get(b), parsed.get(c)));
					}
					if (i1 instanceof Between(var a, var b) && i2 instanceof Between(var c, var d)) {
						List<String> strings = new ArrayList<>(List.of(a, b, c, d));
						if (Set.copyOf(strings).size() != 3)
							continue;
						strings.removeIf(s -> Collections.frequency(strings, s) > 1);
						assert strings.size() == 2;
						synonyms.add(new Synonyms(parsed.get(strings.getFirst()), parsed.get(strings.getLast())));
					}
				}
			}
		}
		if (!synonyms.isEmpty())
			// IO.println("synonyms:" + synonyms.stream().map(e -> Map.entry(e.oldLoc.name,
			// e.newLoc.name)).toList());
			synonyms.forEach(pair -> {
				final var oldLoc = pair.oldLoc;
				final var newLoc = pair.newLoc;
				newLoc.infos.addAll(oldLoc.infos);
				parsed.values().forEach(loc -> {
					loc.infos.replaceAll(info -> {
						if (info.holdsReferenceTo(oldLoc.name)) {
							if (info instanceof Relative(var x, var y, var from)) {
								assert from.equals(oldLoc.name);
								return new Relative(x, y, newLoc.name);
							} else if (info instanceof Between(var a, var b)) {
								assert !a.equals(b);
								boolean aIsOld = a.equals(oldLoc.name);
								return new Between(aIsOld ? newLoc.name : a, aIsOld ? b : newLoc.name);
							} else {
								throw new IllegalStateException();
							}
						} else {
							return info;
						}
					});
					final Set<Info> seen = new HashSet<>();
					loc.infos.removeIf(e -> !seen.add(e));
				});
				parsed.remove(oldLoc.name);
				queue.remove(oldLoc);
			});

		assert synonyms.stream().map(pair -> pair.oldLoc.name).noneMatch(oldName -> parsed.values().stream()
				.flatMap(l -> l.infos.stream()).anyMatch(i -> i.holdsReferenceTo(oldName)));
	}
}
