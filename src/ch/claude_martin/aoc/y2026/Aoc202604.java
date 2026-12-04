package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aoc202604 {

	final static List<Character> CODES = List.of('r', 'o', 'y', 'g', 'b', 'v');

	final static Pattern P = Pattern.compile("\\?+([^?]*)\\?+");

	public static void main(String... args) throws IOException {
		final var path = Path.of("./input/day04.txt");
		int result1 = Files.lines(path).parallel().mapToInt(line -> solve(line)).sum();
		IO.println(result1);
		
		
		String barcode = Files.lines(path).collect(Collectors.joining());
		int result2 = solve(barcode);
		IO.println(result2);
	}

	static int solve(String barcode) {
		for (int len = 1; len <= barcode.length(); len++) {
			final String instructions = barcode.substring(0, len);
			var found = combinations(instructions).filter(i -> test(barcode, i)).findAny();
			if (found.isPresent()) {
				//IO.println(barcode + ": " + found.get() + " -> " + found.get().length());
				return found.get().length();
			}

		}
		return barcode.length();
	}

	static Stream<String> combinations(String pattern) {
		String[] segs = pattern.split("\\?", -1);
		int k = segs.length - 1;
		if (k == 0)
			return Stream.of(pattern);

		return rec(segs, 0, k);
	}

	private static Stream<String> rec(String[] segs, int i, int k) {
		if (i == k)
			return Stream.of(segs[k]);
		return CODES.stream().parallel().flatMap(code -> rec(segs, i + 1, k).map(tail -> segs[i] + code + tail));
	}

	static boolean test(String barcode, String instructions) {
		final int len1 = barcode.length();
		final int len2 = instructions.length();
		if (len2 > len1)
			return false;
		for (int i = 0; i < len1; i++) {
			char c1 = barcode.charAt(i);
			if (c1 == '?')
				continue;
			char c2 = instructions.charAt(i % len2);
			assert c2 != '?';
			if (c1 != c2)
				return false;
		}
		return true;
	}

}
