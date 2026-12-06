package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aoc202606 {
	static Pattern P = Pattern.compile("(\\d+)");

	value record Pos(int x, int y) implements Comparable<Pos> {

		@Override
		public int compareTo(Pos o) {
			final int c = Integer.compare(this.x, o.x);
			return c == 0 ? Integer.compare(this.y, o.y) : c;
		}

		@Override
		public final String toString() {
			return x + "/" + y;
		}
	}

	static final Set<Pos> UNKNOWN = Set.of();

	static class Light implements Comparable<Light> {
		final int id;
		final Set<Light> connected = new TreeSet<>();

		Set<Pos> positions = UNKNOWN;// no constraints yet

		public Light(int id) {
			this.id = id;
		}

		@Override
		public int compareTo(Light o) {
			return Integer.compare(this.id, o.id);
		}

		public boolean equals(Object other) {
			return other instanceof Light o && o.id == this.id;
		}

		public int hashCode() {
			return this.id;
		}

		@Override
		public final String toString() {
			return this.id + "-"
					+ this.connected.stream().map(l -> Integer.toString(l.id)).collect(Collectors.joining(","));
		}

		boolean isOnBorder() {
			return this.connected.size() < 4;
		}

		int getDistanceToBorder() {
			if (this.isOnBorder()) {
				return 0;
			}
			final Queue<Light> queue = new ArrayDeque<>(64);
			final Set<Light> visited = new TreeSet<>();
			queue.add(this);
			visited.add(this);
			int distance = 0;
			while (!queue.isEmpty()) {
				int size = queue.size();
				for (int i = 0; i < size; i++) {
					final Light current = queue.remove();
					if (current.isOnBorder())
						return distance;
					for (Light next : current.connected)
						if (visited.add(next))
							queue.add(next);
				}
				distance++;
			}
			throw new RuntimeException("Can't find border from  " + this);
		}

		public void setPosition(int x, int y) {
			this.positions = Set.of(new Pos(x, y));// immutable because nobody should change this
		}
	}

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day06.txt");
		TreeSet<Light> lights = new TreeSet<>();
		try (var stream = Files.lines(path, US_ASCII)) {
			stream.forEach(line -> {
				final int[] numbers = P.matcher(line).results().mapToInt(mr -> Integer.parseInt(mr.group(1))).toArray();
				if (Arrays.stream(numbers).anyMatch(i -> i == 1522)) {
					IO.print("");
				}
				var light = new Light(numbers[0]);
				{
					final var existing = lights.ceiling(light);
					if (existing != null && existing.compareTo(light) == 0) {
						light = existing;
					}
				}

				for (int i = 1; i < numbers.length; i++) {
					final var neighbour = new Light(numbers[i]);
					final var existing = lights.ceiling(neighbour);
					if (existing != null && existing.compareTo(neighbour) == 0) {
						light.connected.add(existing);
						existing.connected.add(light);
					} else {
						lights.add(neighbour);
						light.connected.add(neighbour);
						neighbour.connected.add(light);
					}
				}
				lights.add(light);
			});
		}
		// IO.println(lights);

		// part 1:
		Light centre = lights.stream().max(Comparator.comparing(Light::getDistanceToBorder)).get();
		IO.println(centre.id + ": " + centre.getDistanceToBorder());

		// part 2:
		// - The light with ID 1 goes at coordinates 47,30.
		// - The light with ID 2 goes at coordinates 29,59.
		// - The light with ID 3 goes at coordinates 56,35.

		final var light1 = lights.ceiling(new Light(1));
		light1.setPosition(47, 30);

		final var light2 = lights.ceiling(new Light(2));
		light2.setPosition(29, 59);

		final var light3 = lights.ceiling(new Light(3));
		light3.setPosition(56, 35);

		final var light2026 = lights.ceiling(new Light(2026));

		final Queue<Light> queue = new ArrayDeque<>(lights.size());

		queue.add(light1);
		queue.add(light2);
		queue.add(light3);

		for (int i = 1; i < 10; i++)
			while (!queue.isEmpty()) {
				Light light = queue.remove();
				final var nbrs = light.connected;
				for (Light nbr : nbrs) {
					final var possiblePositions = light.positions.stream()
							.flatMap(pos -> Stream.of(new Pos(pos.x + 1, pos.y), new Pos(pos.x, pos.y + 1),
									new Pos(pos.x - 1, pos.y), new Pos(pos.x, pos.y - 1)))
							.collect(Collectors.toCollection(TreeSet::new));// mutable if not UNKNOWN

					if (nbr.positions == UNKNOWN) {
						nbr.positions = possiblePositions;
						queue.add(nbr);
					} else if (nbr.positions.size() > 1) {
						if (nbr.positions.retainAll(possiblePositions))
							queue.add(nbr);
					}
					// do it again diagonally, so we can actually locate light2026:
					for (Light nbr2 : nbr.connected) {
						if (nbr2 == light)
							continue;
						if (nbr2.connected.stream().filter(nbrs::contains).count() < 2)
							continue;
						final var possiblePositions2 = light.positions.stream()
								.flatMap(pos -> Stream.of(new Pos(pos.x + 1, pos.y + 1), new Pos(pos.x - 1, pos.y + 1),
										new Pos(pos.x - 1, pos.y - 1), new Pos(pos.x + 1, pos.y - 1)))
								.collect(Collectors.toCollection(TreeSet::new));// mutable if not UNKNOWN
						if (nbr2.positions == UNKNOWN) {
							nbr2.positions = possiblePositions2;
							queue.add(nbr);
						} else if (nbr2.positions.size() > 1) {
							if (nbr2.positions.retainAll(possiblePositions2))
								queue.add(nbr2);
						}
					}
				}

			}

		IO.println(light2026.positions);
	}
}
