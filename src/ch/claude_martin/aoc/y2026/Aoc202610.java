package ch.claude_martin.aoc.y2026;

import static ch.claude_martin.aoc.y2026.Aoc202610.Direction.*;
import static ch.claude_martin.aoc.y2026.Aoc202610.Tile.CRYSTAL;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.IntStream;

public class Aoc202610 {
	public static void main(String... args) throws IOException {
		solve("""
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
				💎🤖👣👣👣👣💎👣💎🤖👣👣👣👣👣👣💎🤖👣👣👣👣👣👣💎🤖👣👣👣👣💎👣💎
				💎👣💎💎💎👣💎👣💎💎💎💎💎💎💎👣💎👣💎👣💎💎💎💎💎👣💎💎💎💎💎👣💎
				💎👣💎👣👣👣👣👣💎👣👣👣💎👣👣👣💎👣💎👣💎👣👣👣💎👣👣👣💎👣👣👣💎
				💎👣💎💎💎💎💎👣💎👣💎💎💎👣💎💎💎👣💎👣💎💎💎👣💎💎💎👣💎👣💎👣💎
				💎👣👣👣👣👣💎👣💎👣💎👣👣👣💎👣💎👣💎👣💎👣👣👣💎👣👣👣💎👣💎👣💎
				💎👣💎💎💎👣💎👣💎👣💎👣💎💎💎👣💎👣💎👣💎👣💎💎💎👣💎💎💎💎💎👣💎
				💎👣💎👣👣👣💎🏠💎👣👣👣👣👣👣🏠💎👣💎👣👣👣👣🏠💎👣👣👣👣👣👣🏠💎
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
				""");
		solve("""
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
				💎🤖💎👣👣👣💎🤖👣👣👣👣💎🤖👣👣👣👣💎
				💎👣💎👣💎👣💎👣💎💎💎👣💎👣💎💎💎💎💎
				💎👣👣👣💎👣💎👣💎👣💎👣💎👣💎👣👣👣💎
				💎👣💎💎💎💎💎👣💎👣💎👣💎👣💎👣💎👣💎
				💎👣👣👣👣🏠💎👣👣👣💎🏠💎👣👣👣💎🏠💎
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎

				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
				💎🤖👣👣💎👣💎🤖👣👣👣👣💎🤖👣👣💎👣💎🤖👣👣👣👣💎
				💎👣💎💎💎👣💎👣💎💎💎💎💎👣💎👣💎👣💎💎💎💎💎👣💎
				💎👣👣👣👣👣💎👣💎👣👣👣💎👣💎👣💎👣💎👣💎👣👣👣💎
				💎💎💎💎💎👣💎👣💎👣💎💎💎👣💎💎💎👣💎👣💎👣💎💎💎
				💎👣👣👣👣🏠💎👣👣👣👣🏠💎👣👣👣👣🏠💎👣👣👣👣🏠💎
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎

				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
				💎🤖👣👣💎👣👣👣💎🤖👣👣👣👣💎👣💎🤖👣👣👣👣👣👣💎
				💎👣💎👣💎👣💎👣💎👣💎💎💎💎💎👣💎👣💎👣💎💎💎💎💎
				💎👣💎👣👣👣💎👣💎👣💎👣👣👣👣👣💎👣💎👣👣👣👣👣💎
				💎👣💎💎💎💎💎💎💎👣💎👣💎💎💎👣💎👣💎💎💎💎💎👣💎
				💎👣👣👣💎👣👣👣💎👣💎👣👣👣💎👣💎👣💎👣👣👣💎👣💎
				💎👣💎👣💎👣💎💎💎👣💎💎💎👣💎👣💎👣💎💎💎👣💎👣💎
				💎👣💎👣👣👣👣🏠💎👣👣👣👣👣💎🏠💎👣👣👣💎👣👣🏠💎
				💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎💎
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
		map.print();
		IO.print("Minimum instructions required (Part One): ");
		IntStream.range(1, 10).forEach(_ -> map.getMIR());
		final long start = System.nanoTime();
		IO.println(map.getMIR());
		final long end = System.nanoTime();
		IO.print("Minimum instructions required (Part Two): ");
		IO.println(map.getBroadcastMIR());

		IO.print("Elapsed time: " + java.time.Duration.ofNanos(end - start));
		IO.println(map.getBroadcastMIR());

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
				int y = 0;
				for (int cp : line.codePoints().toArray()) {
					lakebed.set(x, y++, Tile.fromInput(cp));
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
			default -> throw new IllegalArgumentException("invalid code point:" + codePoint);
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

		public static Direction[] ALL = values();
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

		int getIndex(int columns) {
			return x * columns + y;
		}
	}

	/// A grid of {@link Tile tiles}, part of a {@link Map map}.
	final static value class Lakebed {
		final Tile[] tiles;
		final int rows;
		final int columns;

		public Lakebed(int rows, int columns) {
			this.tiles = new Tile[rows * columns];
			this.rows = rows;
			this.columns = columns;
		}

		private Tile get(int x, int y) {
			return tiles[x * columns + y];
		}

		public void set(int x, int y, Tile tile) {
			this.tiles[x * columns + y] = tile;
		}

		boolean inBounds(int x, int y) {
			return x >= 0 && x < rows && y >= 0 && y < columns;
		}

		boolean inBounds(Position position) {
			return inBounds(position.x, position.y);
		}

		public void toString(StringBuilder b) {
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < this.columns; y++) {
					final Tile r = get(x, y);
					b.append(r.pretty);
				}
				b.append('\n');
			}
		}

		@Override
		public String toString() {
			// UTF-16 needs two chars per emoji:
			final StringBuilder b = new StringBuilder((rows + 1) * columns * 2);
			this.toString(b);
			return b.toString();
		}

		public void print() {
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < this.columns; y++) {
					final Tile r = get(x, y);
					IO.print(r.pretty);
				}
				IO.println();
			}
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
						if (!inBounds(nextPosition)) {
							continue;
						}
						final int idx = nextPosition.x * columns + nextPosition.y;
						if (visited[idx] || tiles[idx] == CRYSTAL) {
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

		/// Collect all positions of a given tile type.
		List<Position> positionsOf(Tile t) {
			final var out = new ArrayList<Position>();
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < columns; y++) {
					if (get(x, y) == t)
						out.add(new Position(x, y));
				}
			}
			return out;
		}

		Position fromIndex(int idx) {
			return new Position(idx / columns, idx % columns);
		}

		// A* for breadcast signals
		public long getBroadcastMIR() {
			final var robots = positionsOf(Tile.ROBOT);
			final var shelters = positionsOf(Tile.SHELTER);
			final int n = robots.size();
			assert n >= 1 && n == shelters.size();

			final var shelterCells = new BitSet(rows * columns);
			for (var s : shelters) {
				shelterCells.set(s.getIndex(columns));
			}

			// Multi-source BFS: distance from every cell to nearest shelter
			final int total = rows * columns;
			final int[] heur = new int[total];
			Arrays.fill(heur, -1);
			{
				final var q = new ArrayDeque<Integer>();
				for (int i = 0; i < total; i++) {
					if (shelterCells.get(i)) {
						heur[i] = 0;
						q.add(i);
					}
				}
				while (!q.isEmpty()) {
					final int cell = q.remove();
					final int x = cell / columns, y = cell % columns;
					for (var d : ALL) {
						final int nx = x + (d == D ? 1 : d == U ? -1 : 0);
						final int ny = y + (d == R ? 1 : d == L ? -1 : 0);
						if (nx < 0 || nx >= rows || ny < 0 || ny >= columns)
							continue;
						final int ni = nx * columns + ny;
						if (tiles[ni] == CRYSTAL || heur[ni] != -1)
							continue;
						heur[ni] = heur[cell] + 1;
						q.add(ni);
					}
				}
			}

			/// Wrapper for int array so it can be used in a {@link HashMap}.
			final record State(int[] cells) {

				@Override
				public int hashCode() {
					// Arrays are short, so caching the hash isn't worth the effort
					return Arrays.hashCode(this.cells);
				}

				@Override
				public boolean equals(Object obj) {
					return obj instanceof State s && this.hashCode() == s.hashCode() && Arrays.equals(cells, s.cells);
				}

				public boolean allInShelters(BitSet shelterCells) {
					for (int c : this.cells)
						if (!shelterCells.get(c))
							return false;
					return true;
				}
			}

			/// For the priotity queue
			value record Node(int priority, int steps, State state) implements Comparable<Node> {
				public int compareTo(Node o) {
					final int c = Integer.compare(priority, o.priority);
					return c != 0 ? c : Integer.compare(steps, o.steps);
				}
			}

			final int[] startCells = new int[n];
			for (int i = 0; i < n; i++) {
				startCells[i] = robots.get(i).getIndex(columns);
			}

			final var initial = new State(startCells);
			if (initial.allInShelters(shelterCells)) {
				return 0;
			}

			final var priorityQueue = new PriorityQueue<Node>();
			final var best = new HashMap<State, Integer>();

			final int initH = Arrays.stream(initial.cells).map(c -> heur[c]).max().orElseThrow();
			priorityQueue.add(new Node(initH, 0, initial));
			best.put(initial, 0);

			while (!priorityQueue.isEmpty()) {
				final var node = priorityQueue.remove();
				if (node.steps > best.get(node.state)) {
					continue; // stale
				}

				final int steps = node.steps();
				final int[] cells = node.state.cells;

				for (final var direction : ALL) {
					final int[] nextCells = new int[n];
					for (int i = 0; i < n; i++) {
						final Position current = fromIndex(cells[i]);
						final Position next = current.translate(direction);
						nextCells[i] = (inBounds(next) && tiles[next.getIndex(columns)] != CRYSTAL)
								? next.getIndex(columns)
								: cells[i];
					}

					final var nextState = new State(nextCells);
					final int nextSteps = steps + 1;

					if (nextState.allInShelters(shelterCells))
						return nextSteps;

					if (nextSteps < best.getOrDefault(nextState, Integer.MAX_VALUE)) {
						best.put(nextState, nextSteps);
						priorityQueue.add(new Node(
								nextSteps + Arrays.stream(nextState.cells).map(c -> heur[c]).max().orElseThrow(),
								nextSteps, nextState));
					}
				}
			}
			return -1;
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

		/// Minimum broadcast instructions required for the entire map
		long getBroadcastMIR() {
			long mir = 1;
			for (Lakebed lb : lakebeds) {
				mir *= lb.getBroadcastMIR();
			}
			return mir;
		}

		@Override
		public String toString() {
			// Not accurate. Tiles need two chars for a single symbol in UTF-16 and then
			// there are line breaks:
			final int sizeEstimate = Arrays.stream(lakebeds).mapToInt(lb -> (lb.columns + 1) * 2 * lb.rows + 1).sum();
			final StringBuilder b = new StringBuilder(sizeEstimate);
			for (var lb : lakebeds) {
				lb.toString(b);
				b.append('\n');
			}
			b.setLength(b.length() - 1);
			return b.toString();
		}

		void print() {
			for (var lb : lakebeds) {
				lb.print();
				IO.println();
			}
		}
	}
}
