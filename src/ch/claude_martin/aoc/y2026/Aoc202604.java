package ch.claude_martin.aoc.y2026;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Aoc202604 {
	final static byte QUESTIONMARK = '?';

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day04.txt");
		final int result1;
		try (var stream = Files.lines(path, US_ASCII)) {
			result1 = stream.parallel().mapToInt(line -> solve(line)).sum();
		}
		IO.println(result1);

		final String barcode;
		try (var stream = Files.lines(path, US_ASCII)) {
			barcode = stream.collect(Collectors.joining());
		}
		int result2 = solve(barcode);
		IO.println(result2);
	}

	static int solve(final String barcode) {
		final byte[] source = barcode.getBytes(US_ASCII);
		final int sourceLength = source.length;
		final byte[] chunk = new byte[sourceLength];
		outer: for (int n = 1; n <= sourceLength; n++) {
			if (n == source.length)
				return n;
			Arrays.fill(chunk, 0, n, QUESTIONMARK);
			for (int chunkStart = 0; chunkStart < sourceLength; chunkStart += n) {
				for (int i = 0; i < n; i++) {
					if (chunkStart + i >= sourceLength)
						break;
					final byte s = source[chunkStart + i];
					if (s == QUESTIONMARK)
						continue;
					final byte c = chunk[i];
					if (c == QUESTIONMARK) {
						chunk[i] = s;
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
