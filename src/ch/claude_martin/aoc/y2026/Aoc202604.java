package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Aoc202604 {
	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day04.txt");
		final int result1 = Files.lines(path).parallel().mapToInt(line -> solve(line)).sum();
		IO.println(result1);

		final String barcode = Files.lines(path).collect(Collectors.joining());
		int result2 = solve(barcode);
		IO.println(result2);
	}

	static int solve(final String barcode) {
		final char[] source = barcode.toCharArray();
		final int sourceLength = source.length;
		outer: for (int n = 1; n <= sourceLength; n++) {
			if (n == source.length)
				return n;
			final char[] chars = new char[n];
			Arrays.fill(chars, 0, n, '?');
			for (int chunkStart = 0; chunkStart < sourceLength; chunkStart += n) {
				for (int i = 0; i < n; i++) {
					if (chunkStart + i >= sourceLength)
						break;
					final char s = source[chunkStart + i];
					if (s == '?')
						continue;
					final char c = chars[i];
					if (c == '?') {
						chars[i] = s;
						continue;
					}
					if (c != s) {
						continue outer;
					}
				}
			}
			return n;
		}
		throw new AssertionError("This shouldn't happen");
	}
}
