package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Aoc202603 {

	public static void main(String... args) throws IOException {

		List<boolean[]> grid = new ArrayList<>();

		final int width;
		try (var reader = Files.newBufferedReader(Path.of("./input/day03.txt"))) {
			String first = reader.readLine();
			width = first.length();

			grid.add(parse(first));
			String line;
			while ((line = reader.readLine()) != null) {
				grid.add(parse(line));
			}
		}

		int result1 = 0;
		int result2 = 0;

		final int height = grid.size();
		for (int i = 0; i < height; i++) {
			final boolean[] line = grid.get(i);
			for (int j = 0; j < line.length; j++) {
				final boolean tree = line[j];
				if (!tree)
					continue;
				for (int k = 1; j + k < line.length && i + k < height; k++) {
					final boolean tree2 = line[j + k];
					if (!tree2)
						continue;
					final boolean[] line2 = grid.get(i + k);
					final boolean tree3 = line2[j];
					final boolean tree4 = line2[j + k];
					if (tree3 && tree4)
						result1++;
				}
				///////////////////////////////////////////////////
				for (int m = 0; m < i; m++) {
					for (int n = j + 1; n < line.length; n++) {
						boolean tree2 = grid.get(m)[n];
						if (!tree2)
							continue;
						final int o = i + n - j;
						final int p = j + i - m;
						final int q = m + n - j;
						final int r = n + i - m;
						if (o < height && q < height && p < width && r < width) {
							boolean tree3 = grid.get(o)[p];
							boolean tree4 = grid.get(q)[r];
							if (tree3 && tree4)
								result2++;
						}
					}
				}

			}
		}

		IO.println(result1);
		IO.println(result1 + result2);
	}

	static boolean[] parse(String line) {
		boolean[] result = new boolean[line.length()];
		for (int i = 0; i < line.length(); i++) {
			char c = line.charAt(i);
			result[i] = c == '#';
		}
		return result;
	}
}
