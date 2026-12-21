package ch.claude_martin.aoc.y2026;

import static java.math.BigInteger.*;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;

public class Aoc202608 {

	static final BigInteger EIGHT = valueOf(8);

	public static void main(String... args) throws IOException {
		try (final var reader = Files.newBufferedReader(Path.of("./input/day08.txt"))) {
			final var seed = reader.readLine().split(":")[1].trim();
			final var start = Long.parseLong(reader.readLine().split(":")[1].trim());
			final var length = Long.parseLong(reader.readLine().split(":")[1].trim());

			solve(seed, start, length);
			solve(seed, 100000000000000L + start, length);
		}
	}

	static void solve(String seed, long start, long length) {
		IO.println("Seed: " + seed);
		IO.println("Password start: " + start);
		IO.println("Password length: " + length);

		final var end = start + length;
		for (var i = start; i < end; i++) {
			IO.print(get(i, seed));
		}
		IO.println();
		IO.println();
	}

	static char get(long index, String seed) {
		final var length = seed.length();
		while (index >= length) {
			final var excess = index - length;
			final var trirow = ((long) Math.sqrt(8L * excess + 1L) - 1L) / 2L;
			final var base = trirow * (1L + trirow) / 2L;
			index = (trirow * 2L) - (excess - base);
		}
		return seed.charAt((int) index);
	}
}
