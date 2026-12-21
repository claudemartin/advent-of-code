package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Aoc202608 {

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day08.txt");

		final String seed;
		final int start;
		final int length;

		try (var reader = Files.newBufferedReader(path, US_ASCII)) {
			seed = reader.readLine().split(":")[1].trim();
			start = Integer.parseInt(reader.readLine().split(":")[1].trim());
			length = Integer.parseInt(reader.readLine().split(":")[1].trim());
		}

		solve(seed, start, length);
	}

	private static void solve(final String seed, final int start, final int length) {
		IO.println("Seed: " + seed);
		IO.println("Password start: " + start);
		IO.println("Password length: " + length);

		final var builder = new StringBuilder(start * 2);
		builder.append(seed);
		for (int n = 1; builder.length() < start + length; n++) {
			for (int r = 2 * n; r > n; r--) {
				builder.append(builder.charAt(r - 2));
			}
			IO.print(n);
			IO.print(": ");
			IO.println(builder);
		}

		IO.println(builder.substring(start - 1, start + length - 1));
	}
}
