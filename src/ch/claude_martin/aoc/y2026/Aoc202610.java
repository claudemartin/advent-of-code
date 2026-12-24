package ch.claude_martin.aoc.y2026;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Aoc202610 {
	public static void main(String... args) throws IOException {
		solve("""
				###################
				#@#...#@....#@....#
				#.#.#.#.###.#.#####
				#...#.#.#.#.#.#...#
				#.#####.#.#.#.#.#.#
				#....S#...#S#...#S#
				###################

				#########################
				#@..#.#@....#@..#.#@....#
				#.###.#.#####.#.#.#####.#
				#.....#.#...#.#.#.#.#...#
				#####.#.#.###.###.#.#.###
				#....S#....S#....S#....S#
				#########################

				#########################
				#@..#...#@....#.#@......#
				#.#.#.#.#.#####.#.#.#####
				#.#...#.#.#.....#.#.....#
				#.#######.#.###.#.#####.#
				#...#...#.#...#.#.#...#.#
				#.#.#.###.###.#.#.###.#.#
				#.#....S#.....#S#...#..S#
				#########################
				""");
		solve(Path.of("./input/day10.txt"));
	}

	static void solve(String input) throws IOException {
		final Map map;
		try (final BufferedReader reader = new BufferedReader(new StringReader(input))) {
			map = parse(reader);
		}
		solve(map);
	}

	static void solve(Path path) throws IOException {
		final Map map;
		try (final BufferedReader reader = Files.newBufferedReader(path)) {
			map = parse(reader);
		}
		solve(map);
	}

	static void solve(Map map) {
		IO.print(map.toString());
		IO.print("Minimum instructions required: ");
		IO.println(map.getMIR());
		IO.println();
	}

	/// Creates the lake bed. Caller must close the reader.
	static Map parse(BufferedReader reader) throws IOException {
		final List<List<String>> lakebeds = new ArrayList<>(5);

		{
			List<String> lakebed = new ArrayList<>();
			lakebeds.add(lakebed);
			for (String line; (line = reader.readLine()) != null;) {
				if (line.isBlank()) {
					lakebed = new ArrayList<>();
					lakebeds.add(lakebed);
				} else {
					lakebed.add(line);
				}
			}
		}

		Map map = new Map(lakebeds.stream().map(list -> {
			final int rows = list.size();
			final int columns = list.getFirst().codePointCount();
			assert list.stream().allMatch(line -> line.codePointCount() == columns);
			final var lakebed = new Lakebed(rows, columns);
			for (int x = 0; x < rows; x++) {
				final var line = list.get(x);
				for (int y = 0; y < columns; y++) {
					lakebed.set(x, y, Tile.fromInput(line.codePointAt(y)));
				}
			}
			return lakebed;
		}).toArray(Lakebed[]::new));

		return map;
	}

	/// Tiles on the region.
	enum Tile {
		CRYSTAL('#', "💎"), ROBOT('@', "🤖"), PATH('.', "👣"), SHELTER('S', "🏠"),;

		Tile(char input, String pretty) {
			this.input = input;
			this.pretty = pretty;
		}

		final char input;
		final String pretty;

		static Tile fromOrdinal(int i) {
			var region = switch (i) {
			case 0 -> CRYSTAL;
			case 1 -> ROBOT;
			case 2 -> PATH;
			case 3 -> SHELTER;
			default -> throw new NoSuchElementException("ordinal:" + i);
			};
			assert region.ordinal() == i;
			return region;
		}

		static Tile fromInput(int codePoint) {
			var region = switch (codePoint) {
			case '#', 0x1F48E -> CRYSTAL;
			case '@', 0x1F916 -> ROBOT;
			case '.', 0x1F463 -> PATH;
			case 'S', 0x1F3E0 -> SHELTER;
			default -> throw new NoSuchElementException("code point:" + codePoint);
			};
			return region;
		}

		@Override
		public String toString() {
			return pretty;
		}
	}

	/// Up, Down, Left, Right.
	enum Direction {
		U, D, L, R;
	}

	/// A coordinate within a {@link Lakebed}.
	value record Position(int x, int y) {

		Position translate(Direction d) {
			return switch (d) {
			case U -> new Position(x - 1, y);
			case D -> new Position(x + 1, y);
			case L -> new Position(x, y - 1);
			case R -> new Position(x, y + 1);
			};
		}

		boolean inBounds(int rows, int columns) {
			return x >= 0 && x < rows && y >= 0 && y < columns;
		}

		boolean inBounds(Lakebed lakebed) {
			return inBounds(lakebed.rows, lakebed.columns);
		}
	}

	/// A grid or {@link Tile tiles}, part of a {@link Map map}.
	final static value class Lakebed {
		final Tile[] tiles;
		final int rows;
		final int columns;

		public Lakebed(int rows, int columns) {
			this.tiles = new Tile[rows * columns];
			this.rows = rows;
			this.columns = columns;
		}

		public void toString(StringBuilder b) {
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < this.columns; y++) {
					final Tile r = tiles[x * columns + y];
					b.append(r.pretty);
				}
				b.append('\n');
			}
		}

		@Override
		public String toString() {
			final StringBuilder b = new StringBuilder((rows + 1) * columns);
			this.toString(b);
			return b.toString();
		}

		// Mutable long to keep track of the shortest distance.
		private static final class Best {
			private long distance = Long.MAX_VALUE;

			long get() {
				return distance;
			}

			void set(long distance) {
				this.distance = distance;
			}
		}

		public long getMIR() {
			final var robots = positionsOf(Tile.ROBOT);
			final var shelters = positionsOf(Tile.SHELTER);
			final int n = robots.size();
			assert n == shelters.size();

			final int[][] distanceMatrix = new int[n][n];
			for (int i = 0; i < n; i++) {
				for (int j = 0; j < n; j++) {
					distanceMatrix[i][j] = shortestPath(robots.get(i), shelters.get(j));
				}
			}

			final Best best = new Best();
			assign(distanceMatrix, 0, new boolean[n], 0, best);
			return best.get();
		}

		private void assign(int[][] distanceMatrix, int row, boolean[] used, long distance, Best best) {
			if (distance >= best.get()) {
				return;
			}
			if (row == distanceMatrix.length) {
				best.set(distance);
				return;
			}
			for (int col = 0; col < distanceMatrix.length; col++) {
				if (!used[col] && distanceMatrix[row][col] >= 0) {
					used[col] = true;
					assign(distanceMatrix, row + 1, used, distance + distanceMatrix[row][col], best);
					used[col] = false;
				}
			}
		}

		/// BFS shortest-path distance. Returns -1 if unreachable.
		int shortestPath(Position from, Position to) {
			if (from.equals(to))
				return 0;

			final var visited = new boolean[rows * columns];
			final var queue = new ArrayDeque<Position>();
			queue.add(from);
			visited[from.x * columns + from.y] = true;
			int dist = 0;

			while (!queue.isEmpty()) {
				dist++;
				final int size = queue.size();
				for (int i = 0; i < size; i++) {
					final var currentPosition = queue.poll();
					for (var direction : Direction.values()) {
						final var nextPosition = currentPosition.translate(direction);
						if (!nextPosition.inBounds(rows, columns)) {
							continue;
						}
						final int idx = nextPosition.x * columns + nextPosition.y;
						if (visited[idx] || tiles[idx] == Tile.CRYSTAL) {
							continue;
						}
						if (nextPosition.equals(to)) {
							return dist;
						}
						visited[idx] = true;
						queue.add(nextPosition);
					}
				}
			}
			return -1;
		}

		public void set(int x, int y, Tile tile) {
			this.tiles[x * columns + y] = tile;
		}

		/// Collect all positions of a given tile type.
		List<Position> positionsOf(Tile t) {
			final var out = new ArrayList<Position>();
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < columns; y++) {
					if (tiles[x * columns + y] == t)
						out.add(new Position(x, y));
				}
			}
			return out;
		}

	}

	/// A map consists of multiple {@link Lakebed lakebeds}.
	value record Map(Lakebed[] lakebeds) {
		/// Minimum instructions required for the entire map
		long getMIR() {
			long mir = 1;
			for (Lakebed lb : lakebeds) {
				mir *= lb.getMIR();
			}
			return mir;
		}

		@Override
		public String toString() {
			// Not accurate. Tiles need two chars for a single symbol and then there are
			// line breaks:
			final int sizeEstimate = Arrays.stream(lakebeds).mapToInt(lb -> (lb.columns + 1) * 2 * lb.rows + 1).sum();
			final StringBuilder b = new StringBuilder(sizeEstimate);
			for (var lb : lakebeds) {
				lb.toString(b);
				b.append('\n');
			}
			b.setLength(b.length() - 1);
			return b.toString();
		}
	}
}
