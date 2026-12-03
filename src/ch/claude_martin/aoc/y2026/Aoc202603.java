package ch.claude_martin.aoc.y2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Aoc202603 {
	
	public static void main(String... args) throws IOException {

		// I don't assume that columns == rows, but they are both 141
		int columns = 0;
		int rows = 0;

		final var path = Path.of("./input/day03.txt");
		// This includes line breaks, but it's at least large enough:
		final boolean[] input = new boolean[(int) Files.size(path)];
		
		try (var reader = Files.newBufferedReader(path)) {
			int c;
			
			for (int i = 0; (c = reader.read()) != -1; ) {
				switch (c) {
				case '#':
					input[i] = true;
					// fallthrough
				case '.':
					i++;
					break;
				case '\n':
					if (columns == 0)
						columns = i;
					rows++;
				}
			}
		}
//		for (int i = 0; i < grid.length; i++) {
//		    IO.print(grid[i] ? '#' : '.');
//		    if ((i + 1) % columns == 0)
//		    	IO.println();
//		}

		int result1 = 0;
		int result2 = 0;

		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < columns; j++) {
				final boolean tree = input[i * columns + j];
				if (!tree)
					continue;
				for (int k = 1; j + k < columns && i + k < rows; k++) {
					final boolean tree2 = input[i * columns + j + k];
					if (!tree2)
						continue;
					final boolean tree3 = input[(i+k) * columns  + j];
					final boolean tree4 = input[(i+k) * columns + j + k];
					if (tree3 && tree4)
						result1++;
				}
				///////////////////////////////////////////////////
				for (int m = 0; m < i; m++) {
					for (int n = j + 1; n < columns; n++) {
						boolean tree2 = input[m * columns + n];
						if (!tree2)
							continue;
						final int o = i + n - j;
						final int p = j + i - m;
						final int q = m + n - j;
						final int r = n + i - m;
						if (o < rows && q < rows && p < columns && r < columns) {
							boolean tree3 = input[o * columns + p];
							boolean tree4 = input[q * columns + r];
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

}
