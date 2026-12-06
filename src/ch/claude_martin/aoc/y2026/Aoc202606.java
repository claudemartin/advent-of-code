package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Aoc202606 {
	static Pattern P = Pattern.compile("(\\d+)");

	static class Light implements Comparable<Light> {
		final int id;
		final Set<Light> connected = new TreeSet<>();
		int distanceToBorder = -1;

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
			if (this.distanceToBorder > -1 || this.distanceToBorder == Integer.MAX_VALUE)
				return distanceToBorder;
			if (isOnBorder()) {
				return this.distanceToBorder = 0;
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
						return this.distanceToBorder = distance;
					for (Light next : current.connected)
						if (visited.add(next))
							queue.add(next);
				}
				distance++;
			}
			throw new RuntimeException("Can't find border from  " + this);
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
		lights.stream().max(Comparator.comparing(Light::getDistanceToBorder))
				.ifPresent(r -> IO.println(r.id + ": " + r.getDistanceToBorder()));

	}

}
