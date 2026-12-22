package ch.claude_martin.aoc.y2026;

import static ch.claude_martin.aoc.y2026.Aoc202609.Tile.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class Aoc202609 {

	enum Tile {
		/// down and right
		DOWN_RIGHT('F', '┌', 5),
		/// down and left
		DOWN_LEFT('7', '┐', 7),
		/// up and right
		UP_RIGHT('L', '└', 11),
		/// up and left
		UP_LEFT('J', '┘', 13),
		/// left and right
		HORIZONTAL('-', '─', 3),
		/// up and down
		VERTICAL('|', '│', 2),
		/// Obstruction (blocked). No traces can pass through this tile.
		OBSTRUCTION('#', '■', 0),
		/// Damaged tile. A trace clearly was supposed to be here, but you can't tell
		/// what shape it needs to be.
		DAMAGED('.', '·', 0);

		Tile(char input, char pretty, int cost) {
			this.input = input;
			this.pretty = pretty;
			this.cost = cost;
		}

		boolean up() {
			return this == UP_RIGHT || this == UP_LEFT || this == VERTICAL;
		}

		boolean down() {
			return this == DOWN_RIGHT || this == DOWN_LEFT || this == VERTICAL;
		}

		boolean left() {
			return this == UP_LEFT || this == DOWN_LEFT || this == HORIZONTAL;
		}

		boolean right() {
			return this == UP_RIGHT || this == DOWN_RIGHT || this == HORIZONTAL;
		}

		final char input;
		final char pretty;
		final int cost;
	}

	public static void main(String... args) throws IOException {
		{
			final BufferedReader reader = new BufferedReader(new StringReader("""
					F-7
					|#|
					L-J
					"""));
			solve(reader, 3, 3);
		}
		{
			final BufferedReader reader = new BufferedReader(new StringReader("""
					...#..
					......
					F...F.
					L..7..
					......
					...#..
					"""));
			solve(reader, 6, 6);
		}
		{
			final BufferedReader reader = Files.newBufferedReader(Path.of("./input/day09.txt"));
			solve(reader, 140, 140);
		}
	}

	static void solve(BufferedReader reader, int rows, int columns) throws IOException {
		Tile[][] tiles = parse(reader, rows, columns);

		for (Tile[] row : tiles) {
			for (Tile tile : row) {
				IO.print(tile.pretty);
			}
			IO.println();
		}
		IO.println();

		boolean incomplete = true;
		boolean changed = true;
		int n = 0;
		while (incomplete && changed && n++ < 100000) {
			incomplete = false;
			changed = false;
			for (int y = 0, h = tiles.length; y < h; y++) {
				Tile[] row = tiles[y];
				Tile[] prev = y > 0 ? tiles[y - 1] : null;
				Tile[] next = y + 1 < h ? tiles[y + 1] : null;

				for (int x = 0, w = row.length; x < w; x++) {
					Tile tile = row[x];
					if (tile != DAMAGED)
						continue;
					Tile top = prev != null ? prev[x] : OBSTRUCTION;
					Tile right = x + 1 < w ? row[x + 1] : OBSTRUCTION;
					Tile bottom = next != null ? next[x] : OBSTRUCTION;
					Tile left = x > 0 ? row[x - 1] : OBSTRUCTION;

					final boolean top_down = top.down();
					final boolean right_left = right.left();
					final boolean bottom_up = bottom.up();
					final boolean left_right = left.right();
					final boolean top_dmg = top == DAMAGED;
					final boolean right_dmg = right == DAMAGED;
					final boolean bottom_dmg = bottom == DAMAGED;
					final boolean left_dmg = left == DAMAGED;
					if ((top_down && left_right) || ((top_down || top_dmg) && (left_right || left_dmg) && !bottom_up
							&& !bottom_dmg && !right_left && !right_dmg)) {
						row[x] = UP_LEFT;
						changed = true;
					} else if ((bottom_up && left_right) || ((bottom_up || bottom_dmg) && (left_right || left_dmg)
							&& !top_down && !top_dmg && !right_left && !right_dmg)) {
						row[x] = DOWN_LEFT;
						changed = true;
					} else if ((top_down && right_left) || ((top_down || top_dmg) && (right_left || right_dmg)
							&& !bottom_up && !bottom_dmg && !left_right && !left_dmg)) {
						row[x] = UP_RIGHT;
						changed = true;
					} else if ((bottom_up && right_left) || ((bottom_up || bottom_dmg) && (right_left || right_dmg)
							&& !top_down && !top_dmg && !left_right && !left_dmg)) {
						row[x] = DOWN_RIGHT;
						changed = true;
					} else if ((left_right && right_left) || ((left_right || left_dmg) && (right_left || right_dmg)
							&& !top_down && !top_dmg && !bottom_up && !bottom_dmg)) {
						row[x] = HORIZONTAL;
						changed = true;
					} else if ((top_down && bottom_up) || ((top_down || top_dmg) && (bottom_up || bottom_dmg)
							&& !right_left && !right_dmg && !left_right && !left_dmg)) {
						row[x] = VERTICAL;
						changed = true;
					} else {
						incomplete = true;
					}
				}
			}
		}
		final long cost = printAndCalculate(tiles);
		IO.println("iterations: " + n);
		IO.println("production costs: " + cost);
		IO.println();
	}

	private static long printAndCalculate(Tile[][] tiles) {
		long cost = 0;
		for (int x = 0; x < tiles.length; x++) {
			Tile[] row = tiles[x];
			for (int y = 0; y < row.length; y++) {
				Tile tile = row[y];
				IO.print(tile.pretty);
				cost += tile.cost * (1 + x + 1000 * y);
			}
			IO.println();
		}
		return cost;
	}

	/// this will close the reader
	static Tile[][] parse(BufferedReader reader, int rows, int columns) throws IOException {
		final Tile[][] tiles = new Tile[rows][columns];
		try (reader) {
			int chr;
			int x = 0, y = 0;
			Tile[] row = tiles[x];
			while ((chr = reader.read()) > -1) {
				Tile tile = switch (chr) {
				case 'F' -> DOWN_RIGHT;
				case '7' -> DOWN_LEFT;
				case 'L' -> UP_RIGHT;
				case 'J' -> UP_LEFT;
				case '-' -> HORIZONTAL;
				case '|' -> VERTICAL;
				case '#' -> OBSTRUCTION;
				case '.' -> DAMAGED;
				case '\n', '\r' -> null;
				default -> throw new RuntimeException("unexpected char: " + (char) chr);
				};

				if (tile == null) {
					if (++x >= tiles.length)
						break;
					y = 0;
					row = tiles[x];
				} else {
					row[y++] = tile;
				}
			}
		}
		return tiles;
	}
}
