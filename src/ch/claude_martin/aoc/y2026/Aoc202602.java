package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.*;


public class Aoc202602 {

	static final byte[] SEQUENCE = "roygbv".getBytes(StandardCharsets.US_ASCII);

	static final byte[][] mapping = new byte[256][256];

	public static void main(String... args) throws IOException {

		for (byte a : SEQUENCE) {
			for (byte b : SEQUENCE) {
				if (a == b)
					mapping[a][b] = (byte) SEQUENCE.length;
				else {
					int apos = indexOf(SEQUENCE, a);
					int bpos = indexOf(SEQUENCE, b);
					if (apos < bpos)
						mapping[a][b] = (byte) (bpos - apos);
					else
						mapping[a][b] = (byte) (SEQUENCE.length + bpos - apos);
				}
				// IO.println(((char)a)+" / "+((char)b) + " = " + mapping[a][b]);
			}
		}

		var input = Files.readAllBytes(Path.of("./input/day02.txt"));
		// var input = "obbvb".getBytes(StandardCharsets.US_ASCII);

		int distance = solve(input);
		IO.println(distance);

		Map<Byte, Integer> frequencyMap = new HashMap<>();
		for (byte b : input)
			frequencyMap.merge(b, 1, Integer::sum);

		var optimised = "rvbgyo".chars().mapToObj(c -> (byte) c).flatMap(b -> {
			var f = frequencyMap.get(b);
			if (f == null)
				return Stream.empty();
			return Stream.generate(() -> (char) b.byteValue()).limit(f);
		}).map(c -> String.valueOf(c)).collect(Collectors.joining());
		//IO.println(optimised);

		int distance2 = solve(optimised.getBytes());
		IO.println(distance2);
	}
	
	static int solve(byte[] code) {
		int distance = 0;
		byte robot = SEQUENCE[0];
		for (int i = 0; i < code.length; i++) {
			byte next = code[i];
			distance += mapping[robot][next];
			robot = next;
		}
		return distance;
	}

	static int indexOf(byte[] array, byte value) {
		for (int i = 0; i < array.length; i++)
			if (array[i] == value)
				return i;
		throw new NoSuchElementException();
	}

}
