package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;

/** Named display levels, ordered from the floor upwards. Heights are the tops of the boards. */
public final class ShelvingDefinition {

	private final List<Level> levels;
	private final double depth;
	private final double boardThickness;
	private final FurnitureAppearance appearance;
	private final ShelfDisplayDefinition display;

	private ShelvingDefinition(Builder builder) {
		if (builder.levels.isEmpty() || builder.levels.size() > 32) {
			throw new IllegalArgumentException("Shelving needs between one and 32 levels");
		}

		double previous = 0;
		Set<String> keys = new HashSet<>();
		Set<String> tags = new HashSet<>();
		for (Level level : builder.levels) {
			if (!keys.add(level.key) || !tags.add(level.savedTag) || level.surfaceHeight <= previous
					|| level.surfaceHeight > 1 || level.surfaceHeight < builder.boardThickness) {
				throw new IllegalArgumentException("Shelf levels need unique keys and ascending heights within the block");
			}
			previous = level.surfaceHeight;
		}

		this.levels = Collections.unmodifiableList(new ArrayList<>(builder.levels));
		this.depth = builder.depth;
		this.boardThickness = builder.boardThickness;
		this.appearance = builder.appearance;
		this.display = builder.display;
	}

	/**
	 * Starts shelving with full-block depth, one-pixel boards and no levels.
	 * @return a new shelving builder; add levels before building
	 */
	public static Builder builder() { return new Builder(); }
	/**
	 * @return an unmodifiable list of levels ordered from bottom to top
	 */
	public List<Level> getLevels() { return this.levels; }
	/**
	 * @return shelf depth in block units
	 */
	public double getDepth() { return this.depth; }
	/**
	 * @return board thickness in block units
	 */
	public double getBoardThickness() { return this.boardThickness; }
	/**
	 * @return optional content-owned materials, or null when none were supplied
	 */
	public FurnitureAppearance getAppearance() { return this.appearance; }
	/**
	 * @return the capacities, spacing and scale rules shared by the levels
	 */
	public ShelfDisplayDefinition getDisplay() { return this.display; }

	/**
	 * Selects a level from the height of a hit on the shelving.
	 * @param height hit height in local block units
	 * @return the highest level whose board bottom is at or below the hit; falls back to the lowest level
	 */
	public int levelAt(double height) {
		int selected = 0;
		for (int index = 1; index < this.levels.size(); index++) {
			if (height >= this.levels.get(index).surfaceHeight - this.boardThickness) selected = index;
		}
		return selected;
	}

	/**
	 * A named display level with a stable save tag and a board-top height.
	 */
	public static final class Level {
		private final String key;
		private final String savedTag;
		private final double surfaceHeight;

		private Level(String key, String savedTag, double height) {
			if (key == null || key.isEmpty() || savedTag == null || savedTag.isEmpty() || !Double.isFinite(height)) {
				throw new IllegalArgumentException("A shelf needs a stable key, save tag and finite height");
			}
			this.key = key;
			this.savedTag = savedTag;
			this.surfaceHeight = height / 16;
		}

		/**
		 * @return the level identity used by block and interaction code
		 */
		public String getKey() { return this.key; }
		/**
		 * @return the NBT compound name containing this level's saved contents
		 */
		public String getSavedTag() { return this.savedTag; }
		/**
		 * @return board-top height above the block bottom in block units
		 */
		public double getSurfaceHeight() { return this.surfaceHeight; }
	}

	/**
	 * Collects ascending shelf levels and their shared depth, board thickness and presentation.
	 */
	public static final class Builder {
		private final List<Level> levels = new ArrayList<>();
		private double depth = 1;
		private double boardThickness = 1.0D / 16;
		private FurnitureAppearance appearance;
		private ShelfDisplayDefinition display = ShelfDisplayDefinition.builder().build();
		/**
		 * Sets media capacities, item spacing and display limits for every level.
		 * @param display non-null shared display definition
		 * @return this builder
		 */
		public Builder display(ShelfDisplayDefinition display) { this.display = Objects.requireNonNull(display); return this; }

		/**
		 * Sets shelf depth; defaults to 16 pixels.
		 * @param depth finite depth greater than zero and no greater than 16 pixels
		 * @return this builder
		 */
		public Builder depthPixels(double depth) { this.depth = dimension(depth); return this; }
		/**
		 * Sets the thickness below every level's surface; defaults to one pixel.
		 * @param thickness finite thickness greater than zero and no greater than 16 pixels
		 * @return this builder
		 */
		public Builder boardThicknessPixels(double thickness) { this.boardThickness = dimension(thickness); return this; }
		/**
		 * Supplies materials for the shelving frame and boards.
		 * @param appearance non-null material definition
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) { this.appearance = Objects.requireNonNull(appearance); return this; }

		/**
		 * Begins a named level; call add() on it before starting another.
		 * @param key stable non-empty level identity, unique within this unit
		 * @return the level builder
		 */
		public LevelBuilder level(String key) { return new LevelBuilder(this, key); }

		/**
		 * Validates unique keys/save tags and ascending board heights inside the block.
		 * @return the completed shelving definition
		 * @throws IllegalArgumentException if there are not 1–32 levels or their keys, tags or heights conflict
		 */
		public ShelvingDefinition build() { return new ShelvingDefinition(this); }

		private static double dimension(double pixels) {
			if (!Double.isFinite(pixels) || pixels <= 0 || pixels > 16) throw new IllegalArgumentException("Dimension must be in (0, 16]");
			return pixels / 16;
		}
	}

	/**
	 * Defines one board-top height and save tag before adding the level to its owner.
	 */
	public static final class LevelBuilder {
		private final Builder owner;
		private final String key;
		private String savedTag;
		private double height = Double.NaN;
		private LevelBuilder(Builder owner, String key) { this.owner = owner; this.key = key; this.savedTag = key; }
		/**
		 * Overrides the level's NBT compound name; defaults to its key.
		 * @param tag stable non-empty save tag, unique among the unit's levels
		 * @return this level builder
		 */
		public LevelBuilder savedTag(String tag) { this.savedTag = tag; return this; }
		/**
		 * Sets the required height of the board's top face.
		 * @param height finite height in model pixels; levels must be ascending and fit within 16 pixels
		 * @return this level builder
		 */
		public LevelBuilder surfaceHeightPixels(double height) { this.height = height; return this; }
		/**
		 * Adds this level in bottom-to-top order.
		 * @return the parent shelving builder
		 * @throws IllegalArgumentException if key, save tag or height is missing
		 */
		public Builder add() { this.owner.levels.add(new Level(this.key, this.savedTag, this.height)); return this.owner; }
	}
}
