package ch.claude_martin.aoc.y2026;

import static ch.claude_martin.aoc.y2026.Aoc202609.Tile.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Aoc202609 {

	/// One of the possible states of a single tile.
	enum Tile {
		/*
		 * Would be nice if the costs/ordinal was some kind of usable binary code. I'm
		 * instead just using an enum type with ordinal instead:
		 */
		/// down and right
		DOWN_RIGHT('F', '┌', 5), // 0101
		/// down and left
		DOWN_LEFT('7', '┐', 7), // 0111
		/// up and right
		UP_RIGHT('L', '└', 11), // 1011
		/// up and left
		UP_LEFT('J', '┘', 13), // 1101
		/// left and right
		HORIZONTAL('-', '─', 3), // 0011
		/// up and down
		VERTICAL('|', '│', 2), // 0010
		/// Obstruction (blocked). No traces can pass through this tile.
		OBSTRUCTION('#', '■', 0),
		/// Damaged tile. A trace clearly was supposed to be here, but you can't tell
		/// what shape it needs to be. Note that a {@link Set} will not contain this, but
		/// instead the other options.
		DAMAGED('.', '·', 0);

		Tile(char input, char pretty, int cost) {
			this.input = input;
			this.pretty = pretty;
			this.cost = cost;
		}

		public boolean up() {
			return this == UP_RIGHT || this == UP_LEFT || this == VERTICAL;
		}

		public boolean down() {
			return this == DOWN_RIGHT || this == DOWN_LEFT || this == VERTICAL;
		}

		public boolean left() {
			return this == UP_LEFT || this == DOWN_LEFT || this == HORIZONTAL;
		}

		public boolean right() {
			return this == UP_RIGHT || this == DOWN_RIGHT || this == HORIZONTAL;
		}

		final char input;
		final char pretty;
		final int cost;

		static Tile fromOrdinal(int i) {
			var tile = switch (i) {
			case 0 -> DOWN_RIGHT;
			case 1 -> DOWN_LEFT;
			case 2 -> UP_RIGHT;
			case 3 -> UP_LEFT;
			case 4 -> HORIZONTAL;
			case 5 -> VERTICAL;
			case 6 -> OBSTRUCTION;
			case 7 -> DAMAGED;
			default -> throw new NoSuchElementException("ordinal:" + i);
			};
			assert tile.ordinal() == i;
			return tile;
		}

	}

	/// Uses a single byte as a bit set. Can be inlined because it's a value.
	value record Set(byte value) implements Iterable<Tile>, Comparable<Set> {

		public static Set singleton(Tile tile) {
			return new Set((byte) (1 << tile.ordinal()));
		}

		public static Set of(Tile... tiles) {
			byte set = 0;
			for (final var t : tiles) {
				set |= (1 << t.ordinal());
			}
			return new Set(set);
		}

		public static Set of(Iterable<Tile> tiles) {
			byte set = 0;
			for (final var t : tiles) {
				set |= (1 << t.ordinal());
			}
			return new Set(set);
		}

		public int size() {
			return Integer.bitCount(this.value);
		}

		public boolean isEmpty() {
			return this.value == 0;
		}

		public boolean contains(final Tile tile) {
			return (this.value & (1 << tile.ordinal())) != 0;
		}

		/*
		 * The following are optimised for faster iteration using bit operations.
		 * Integer.numberOfTrailingZeros() gives the ordinal of the first element in the
		 * set (see min()). With precomputed lookup tables it might be a bit faster,
		 * probably overkill.
		 */

		/// True, iff all connect to the top tile.
		boolean allUp() {
			if (this.contains(OBSTRUCTION) || this == Set.CONNECTIONS)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (!Tile.fromOrdinal(next).up())
					return false;
				set &= ~(1 << next);
			}
			return true;
		}

		/// True, iff any connect to the top tile.
		boolean anyUp() {
			if (this.contains(OBSTRUCTION) || this.value == 0)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (Tile.fromOrdinal(next).up())
					return true;
				set &= ~(1 << next);
			}
			return false;
		}

		/// True, iff all connect the bottom tile.
		boolean allDown() {
			if (this.contains(OBSTRUCTION) || this == Set.CONNECTIONS)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (!Tile.fromOrdinal(next).down())
					return false;
				set &= ~(1 << next);
			}
			return true;
		}

		/// True, iff any connect the bottom tile.
		boolean anyDown() {
			if (this.contains(OBSTRUCTION) || this.value == 0)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (Tile.fromOrdinal(next).down())
					return true;
				set &= ~(1 << next);
			}
			return false;
		}

		/// True, iff all connect to the left tile.
		boolean allLeft() {
			if (this.contains(OBSTRUCTION) || this == Set.CONNECTIONS)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (!Tile.fromOrdinal(next).left())
					return false;
				set &= ~(1 << next);
			}
			return true;
		}

		/// True, iff any connect to the left tile.
		boolean anyLeft() {
			if (this.contains(OBSTRUCTION) || this.value == 0)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (Tile.fromOrdinal(next).left())
					return true;
				set &= ~(1 << next);
			}
			return false;
		}

		/// True, iff all connect to the right tile.
		boolean allRight() {
			if (this.contains(OBSTRUCTION) || this == Set.CONNECTIONS)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (!Tile.fromOrdinal(next).right())
					return false;
				set &= ~(1 << next);
			}
			return true;
		}

		/// True, iff any connect to the right tile.
		boolean anyRight() {
			if (this.contains(OBSTRUCTION) || this.value == 0)
				return false;
			byte set = this.value;
			while (set != 0) {
				final int next = Integer.numberOfTrailingZeros(set);
				if (Tile.fromOrdinal(next).right())
					return true;
				set &= ~(1 << next);
			}
			return false;
		}

		public Set add(final Tile tile) {
			return new Set((byte) (this.value | (1 << tile.ordinal())));
		}

		public Set remove(final Tile tile) {
			return new Set((byte) (this.value & ~(1 << tile.ordinal())));
		}

		@Override
		public int compareTo(final Set other) {
			return Byte.compareUnsigned(this.value, other.value);
		}

		public Iterator<Tile> iterator() {
			return new Iterator<Tile>() {
				private int _set = Set.this.value;

				@Override
				public boolean hasNext() {
					return this._set != 0;
				}

				@Override
				public Tile next() throws NoSuchElementException {
					if (this._set == 0) {
						throw new NoSuchElementException();
					}
					final int next = Integer.numberOfTrailingZeros(this._set);
					this._set &= ~(1 << next);
					return Tile.fromOrdinal(next);
				}
			};
		}

		// Contains all six tiles (not blocked or damaged).
		static final Set CONNECTIONS = Set.of(DOWN_RIGHT, DOWN_LEFT, UP_RIGHT, UP_LEFT, HORIZONTAL, VERTICAL);

		/// Returns the first element.
		public Tile min() throws NoSuchElementException {
			final int ord = Integer.numberOfTrailingZeros(this.value);
			if (ord == Integer.SIZE) {
				throw new NoSuchElementException("empty set");
			}
			return Tile.fromOrdinal(ord);
		}

		@Override
		public final String toString() {
			return String.valueOf(switch (this.size()) {
			case 0 -> 'X';
			case 1 -> this.min().pretty;
			default -> DAMAGED.pretty;
			});
		}
	}

	final static class Board implements Cloneable {

		// The tiles on this board. It's a set because the damaged could be one of many.
		private final Set[] tiles;
		// Number of tiles from top to bottom.
		private final int rows;
		// Number of tiles from left to right.
		private final int columns;
		/// Positions that were changed.
		private final int[] undoIndices;
		// The old values before the change.
		private final Set[] undoValues;
		// Number of changes.
		private int undoSize = 0;

		private Board(Set[] tiles, int rows, int columns) {
			this.tiles = tiles;
			this.rows = rows;
			this.columns = columns;
			this.undoIndices = new int[rows * columns * Set.CONNECTIONS.size()];
			this.undoValues = new Set[rows * columns * Set.CONNECTIONS.size()];
		}

		public Board(int rows2, int columns2) {
			this(new Set[rows2 * columns2], rows2, columns2);
		}

		public Set get(int index) {
			return tiles[index];
		}

		public Set get(int x, int y) {
			return tiles[x * columns + y];
		}

		void set(int index, Set value) {
			Set old = tiles[index];
			if (old != null) {
				if (old.equals(value))
					return;
				undoIndices[undoSize] = index;
				undoValues[undoSize] = old;
				undoSize++;
			}
			tiles[index] = value;
		}

		public void set(int x, int y, Set value) {
			set(x * columns + y, value);
		}

		void undo(int mark) {
			while (undoSize > mark) {
				--undoSize;
				tiles[undoIndices[undoSize]] = undoValues[undoSize];
			}
		}

		@Override
		public String toString() {
			StringBuilder b = new StringBuilder((rows + 1) * columns);
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < this.columns; y++) {
					final Set set = tiles[x * columns + y];
					switch (set.size()) {
					case 0 -> b.append('?');
					case 1 -> b.append(set.min().pretty);
					default -> b.append(DAMAGED.pretty); // was damaged initially
					}
				}
				b.append('\n');
			}
			return b.toString();
		}

		@Override
		public Board clone() {
			return new Board(this.tiles.clone(), rows, columns);
		}

		/// This only fills in the very obvious tiles where nothing else could
		/// possibly be.
		int part1() {
			boolean incomplete = true;
			boolean changed = true;
			int n = 0;
			while (incomplete && changed && n++ < 100000) {
				incomplete = false;
				changed = false;
				for (int x = 0; x < rows; x++) {
					for (int y = 0; y < columns; y++) {
						Set tile = this.get(x, y);
						if (tile.size() == 1)
							continue; // already solved
						final Set top = x > 0 ? this.get((x - 1), y) : Set.singleton(OBSTRUCTION);
						final Set right = y + 1 < columns ? this.get(x, (y + 1)) : Set.singleton(OBSTRUCTION);
						final Set bottom = x + 1 < rows ? this.get((x + 1), y) : Set.singleton(OBSTRUCTION);
						final Set left = y > 0 ? this.get(x, (y - 1)) : Set.singleton(OBSTRUCTION);

						final boolean top_down = top.allDown();
						final boolean right_left = right.allLeft();
						final boolean bottom_up = bottom.allUp();
						final boolean left_right = left.allRight();
						final boolean top_unsolved = top.size() > 1;
						final boolean right_unsolved = right.size() > 1;
						final boolean bottom_unsolved = bottom.size() > 1;
						final boolean left_unsolved = left.size() > 1;
						if ((top_down && left_right) || ((top_down || top_unsolved) && (left_right || left_unsolved)
								&& !bottom_up && !bottom_unsolved && !right_left && !right_unsolved)) {
							this.set(x, y, Set.singleton(UP_LEFT));
							changed = true;
						} else if ((bottom_up && left_right)
								|| ((bottom_up || bottom_unsolved) && (left_right || left_unsolved) && !top_down
										&& !top_unsolved && !right_left && !right_unsolved)) {
							this.set(x, y, Set.singleton(DOWN_LEFT));
							changed = true;
						} else if ((top_down && right_left)
								|| ((top_down || top_unsolved) && (right_left || right_unsolved) && !bottom_up
										&& !bottom_unsolved && !left_right && !left_unsolved)) {
							this.set(x, y, Set.singleton(UP_RIGHT));
							changed = true;
						} else if ((bottom_up && right_left)
								|| ((bottom_up || bottom_unsolved) && (right_left || right_unsolved) && !top_down
										&& !top_unsolved && !left_right && !left_unsolved)) {
							this.set(x, y, Set.singleton(DOWN_RIGHT));
							changed = true;
						} else if ((left_right && right_left)
								|| ((left_right || left_unsolved) && (right_left || right_unsolved) && !top_down
										&& !top_unsolved && !bottom_up && !bottom_unsolved)) {
							this.set(x, y, Set.singleton(HORIZONTAL));
							changed = true;
						} else if ((top_down && bottom_up)
								|| ((top_down || top_unsolved) && (bottom_up || bottom_unsolved) && !right_left
										&& !right_unsolved && !left_right && !left_unsolved)) {
							this.set(x, y, Set.singleton(VERTICAL));
							changed = true;
						} else {
							incomplete = true;
						}
					}
				}
			}
			return n;
		}

		/// Reduce tiles until nothing changes. Returns false if any tile's domain
		/// becomes empty (contradiction).
		boolean propagate() {
			final var queue = new ArrayDeque<Integer>(rows * columns);
			// seed: all tiles with size > 1
			for (int i = 0; i < rows * columns; i++)
				if (get(i).size() > 1)
					queue.add(i);

			while (!queue.isEmpty()) {
				int idx = queue.poll();
				Set set = get(idx);
				if (set.size() <= 1)
					continue;

				int x = idx / columns, y = idx % columns;

				final Set t = x > 0 ? this.get((x - 1), y) : Set.singleton(OBSTRUCTION);
				final Set b = x + 1 < this.rows ? this.get((x + 1), y) : Set.singleton(OBSTRUCTION);
				final Set l = y > 0 ? this.get(x, (y - 1)) : Set.singleton(OBSTRUCTION);
				final Set r = y + 1 < this.columns ? this.get(x, (y + 1)) : Set.singleton(OBSTRUCTION);

				Set reduced = set;
				for (Tile tile : set) {
					if (//@formatter:off
				    // I open toward you, but you can't reciprocate
						   (tile.up() && !t.anyDown()) 
						|| (tile.down() && !b.anyUp()) //
						|| (tile.left() && !l.anyRight())//
						|| (tile.right() && !r.anyLeft())
					// You open toward me, but I don't
						|| (t.allDown() && !tile.up())//
						|| (b.allUp() && !tile.down())//
						|| (l.allRight() && !tile.left())//
						|| (r.allLeft() && !tile.right())) {
					reduced = reduced.remove(tile);
						}//@formatter:on
				}

				if (reduced != set) {
					set(idx, reduced);
					if (reduced.isEmpty())
						return false;
					// enqueue the 4 neighbours (if unsolved)
					if (x > 0 && get(idx - columns).size() > 1 && !queue.contains(idx - columns)) {
						queue.add(idx - columns);
					}
					if (x + 1 < rows && get(idx + columns).size() > 1 && !queue.contains(idx + columns)) {
						queue.add(idx + columns);
					}
					if (y > 0 && get(idx - 1).size() > 1 && !queue.contains(idx - 1)) {
						queue.add(idx - 1);
					}
					if (y + 1 < columns && get(idx + 1).size() > 1 && !queue.contains(idx + 1)) {
						queue.add(idx + 1);
					}
				}
			}
			return true;
		}

		private boolean hasPrematureCycle(final int mark) {
			final int[] visited = new int[rows * columns];
			int generation = 0;
			int undoPosition = undoSize;
			while (mark <= --undoPosition) {
				int x = this.undoIndices[undoPosition] / columns;
				int y = this.undoIndices[undoPosition] % columns;
				Set tile = this.get(x, y);
				if (tile.size() == 1 && !tile.contains(OBSTRUCTION)) {
					int current = x * columns + y;
					int previous = -1;
					int visit = ++generation;
					visited[current] = visit;
					while (true) {
						int next = -1;
						// Try all directions
						if (tile.allUp() && x > 0) {
							final int index = (x - 1) * columns + y;
							if (index != previous) {
								final Set neighbor = this.get(index);
								if (neighbor.allDown()) {
									next = index;
								}
							}
						}

						if (next == -1 && tile.allDown() && x + 1 < this.rows) {
							final int index = (x + 1) * columns + y;
							if (index != previous) {
								final Set neighbor = this.get(index);
								if (neighbor.allUp()) {
									next = index;
								}
							}
						}

						if (next == -1 && tile.allLeft() && y > 0) {
							final int index = x * columns + (y - 1);
							if (index != previous) {
								final Set neighbor = this.get(index);
								if (neighbor.allRight()) {
									next = index;
								}
							}
						}

						if (next == -1 && tile.allRight() && y + 1 < columns) {
							final int index = x * columns + (y + 1);
							if (index != previous) {
								final Set neighbor = this.get(index);
								if (neighbor.allLeft()) {
									next = index;
								}
							}
						}

						if (next == -1)
							break; // No valid move

						if (visited[next] == visit)
							return true; // Cycle found

						visited[next] = visit;
						previous = current;
						tile = this.get(current = next);
						x = next / this.columns;
						y = next % this.columns;
					}
				}
			}
			return false;
		}

		/// Checks if this this is one circular connection (i.e. the solved puzzle).
		/// This could be removed entirely by having hasPrematureCycle do the same. But I
		/// don't really care enough about this right now.
		boolean isSolved() {
			int total = 0;
			for (int i = 0; i < this.rows * this.columns; i++) {
				final Set set = this.get(i);
				if (!set.contains(OBSTRUCTION)) {
					total++;
				}
				if (set.size() > 1) {
					// Still unsolved
					return false;
				}
			}
			if (total < 4) {
				// Not that this actually happens, but it woulnd't be a circle.
				return false;
			}

			int sx = -1, sy = -1;
			for (int i = 0; i < this.rows * this.columns; i++) {
				if (!this.get(i).contains(OBSTRUCTION)) {
					sx = i / this.columns;
					sy = i % this.columns;
					break;
				}
			}

			int cx = sx, cy = sy;
			int px = -1, py = -1;
			int visited = 0;

			while (true) {
				Set t = this.get(cx, cy);
				int nx = -1, ny = -1;

				if (t.allUp() && !(cx - 1 == px && cy == py) && cx > 0 && !this.get((cx - 1), cy).contains(OBSTRUCTION)
						&& this.get((cx - 1), cy).allDown()) {
					nx = cx - 1;
					ny = cy;
				} else if (t.allDown() && !(cx + 1 == px && cy == py) && cx + 1 < this.rows
						&& !this.get((cx + 1), cy).contains(OBSTRUCTION) && this.get((cx + 1), cy).allUp()) {
					nx = cx + 1;
					ny = cy;
				} else if (t.allLeft() && !(cx == px && cy - 1 == py) && cy > 0
						&& !this.get(cx, (cy - 1)).contains(OBSTRUCTION) && this.get(cx, (cy - 1)).allRight()) {
					nx = cx;
					ny = cy - 1;
				} else if (t.allRight() && !(cx == px && cy + 1 == py) && cy + 1 < this.columns
						&& !this.get(cx, (cy + 1)).contains(OBSTRUCTION) && this.get(cx, (cy + 1)).allLeft()) {
					nx = cx;
					ny = cy + 1;
				}

				if (nx < 0)
					return false;

				px = cx;
				py = cy;
				cx = nx;
				cy = ny;
				if (++visited > total) {
					return false;
				}

				if (cx == sx && cy == sy) {
					return visited == total;
				}
			}
		}

		/// fill with backtracking until it's a single circular connection.
		boolean fill() {
			// I'm not sure the stack makes it faster, but recursion is usually not optimal.
			value record Frame(int index, Set candidates, int mark) {
				// Just two ints and a byte, but I need a custom queue to actually
				// profit from values. ArrayDeque<Frame> would use references.
			}
			final var stack = new Frame[rows * columns];
			int ptr = 0;
			while (true) {
				// Find most constrained tile.
				int bx = -1, by = -1, best = 99;
				for (int x = 0; x < this.rows; x++) {
					for (int y = 0; y < this.columns; y++) {
						int s = this.get(x, y).size();
						if (s > 1 && s < best) {
							best = s;
							bx = x;
							by = y;
						}
					}
				}

				if (bx == -1) {
					if (this.isSolved())
						return true;
				} else {
					stack[ptr++] = new Frame(bx * this.columns + by, this.get(bx, by), this.undoSize);
				}

				// Try next candidate, backtracking when necessary.
				while (ptr != 0) {
					final Frame frame = stack[--ptr];
					this.undo(frame.mark());

					if (frame.candidates().isEmpty())
						continue;

					final var tile = frame.candidates.min();
					stack[ptr++] = new Frame(frame.index, frame.candidates.remove(tile), frame.mark);

					this.set(frame.index(), Set.singleton(tile));

					if (this.propagate() && !this.hasPrematureCycle(frame.mark()))
						break;

					if (this.isSolved())
						return true;
				}

				if (ptr == 0)
					return false;
			}
		}

		long printAndCalculate() {
			long cost = 0;
			for (int x = 0; x < rows; x++) {
				for (int y = 0; y < columns; y++) {
					final Set set = get(x, y);
					switch (set.size()) {
					case 0 -> {
						throw new IllegalStateException("empty tile at " + x + "/" + y);
					}
					case 1 -> {
						final var tile = set.min();
						IO.print(tile.pretty);
						cost += tile.cost * (1 + x + 1000 * y);
					}
					default -> IO.print(DAMAGED.pretty); // was damaged initially
					}

				}
				IO.println();
			}
			return cost;
		}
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
					···■··
					······
					┌···┌·
					└··┐··
					······
					···■··
					"""));
			solve(reader, 6, 6);
		}
		{
			final BufferedReader reader = new BufferedReader(new StringReader("""
					┌─────┐
					│┌┐┌──┘
					│····─┐
					└····─┘
					■■┌··─┐
					■■└───┘
					"""));
			solve(reader, 6, 7);
		}
		{
			final BufferedReader reader = new BufferedReader(new StringReader("""
					■┌──┐■┌┐┌··┐┌┐┌┐┌┐┌─┐┌┐┌┐
					┌┘┌┐└┐││└··│││││││└┐│││││
					└─┘└┐└┘│┌─·│││··││┌┘└┘│││
					■┌┐■└┐┌┘└··┘││··││└┐┌─┘││
					┌┘│┌─┘└─┐··┌┘│││││┌┘└┐■││
					└┐│└───┐│··└┐└┘└┘││┌┐└┐··
					■··┌───┘│··┐└───┐│└┘└┐└··
					┌··└┐┌─┐└┘┌┘┌┐┌┐│└┐■■└┐■·
					└┐│■└┘■└─┐│┌┘│││└┐└───┘■·
					┌┘└─┐┌┐┌─┘│└┐│││■└┐┌──···
					│┌┐┌┘││└─┐│┌┘││└┐┌┘└┐┌···
					│││└···┌┐││└┐│└┐││┌─┘└┐■│
					└┘········└─┘│┌┘└┘└┐┌┐│┌┘
					┌··┘┌─┐┌┐···┐└┘┌┐┌┐││└┘└┐
					│··─┘┌┘│││└·└─┐│└┘└┘│┌─┐│
					└┘■■■└─┘└┘■■■■││■■■■└┘┌┘│
					■■■■■■■■■■■■■■└┘■■■■■■└─┘
					"""));
			solve(reader, 17, 25);
		}
		{
			final BufferedReader reader = Files.newBufferedReader(Path.of("./input/day09.txt"));
			solve(reader, 140, 140);
		}
	}

	static void solve(BufferedReader reader, int rows, int columns) throws IOException {
		Board board = parse(reader, rows, columns);

		board.printAndCalculate();
		IO.println();

		int n = board.part1();
		long cost = board.printAndCalculate();
		IO.println("iterations: " + n);
		IO.println("production costs: " + cost);
		IO.println();

		if (!board.propagate())
			throw new IllegalStateException("contradiction");

		var result = board.fill();
		if (!result)
			throw new IllegalStateException("Nothing fits");

		cost = board.printAndCalculate();
		IO.println("production costs: " + cost);
		IO.println();
	}

	/// this will close the reader
	static Board parse(BufferedReader reader, int rows, int columns) throws IOException {
		final Board board = new Board(rows, columns);
		try (reader) {
			int chr;
			int x = 0;
			while ((chr = reader.read()) > -1) {
				Tile tile = switch (chr) {
				case 'F', '┌' -> DOWN_RIGHT;
				case '7', '┐' -> DOWN_LEFT;
				case 'L', '└' -> UP_RIGHT;
				case 'J', '┘' -> UP_LEFT;
				case '-', '─' -> HORIZONTAL;
				case '|', '│' -> VERTICAL;
				case '#', '■' -> OBSTRUCTION;
				case '.', '·' -> DAMAGED;
				case '\n', '\r' -> null;
				default -> throw new RuntimeException("unexpected char: " + (char) chr);
				};

				if (tile != null) {
					board.set(x++, switch (tile) {
					case DAMAGED -> Set.CONNECTIONS; // damaged tile could be anything except OBSTRUCTION
					default -> Set.singleton(tile); // fixed to the given tile
					});
				}
			}
		}
		return board;
	}
}
