package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock.ShelfContentKind;

/** Space and quantities for the optional standard book/disc models and a bottle grid. */
public final class ShelfDisplayDefinition {
	/**
	 * Fallback translation key for the bottle picker; content mods should supply their own title key.
	 */
	public static final String DEFAULT_BOTTLE_PICKER_TITLE = "gui.skysfurniturecore.shelving.bottles";

	private final int books, records, columns, rows;
	private final double mediaScale, width, depth, height, itemScale, bottleScale, bottleWidth, bottleHeight, acrossSpacing, rowSpacing;
	private final double arrangementScale;
	private final String bottlePickerTitle;

	private ShelfDisplayDefinition(Builder builder) {
		if (builder.books < 0 || builder.books > 5 || builder.records < 0 || builder.records > 10
				|| builder.columns < 0 || builder.rows < 0 || builder.columns * builder.rows > 64) {
			throw new IllegalArgumentException("Standard media presets support five books, ten discs and up to 64 bottles");
		}
		this.books = builder.books;
		this.records = builder.records;
		this.columns = builder.columns;
		this.rows = builder.rows;
		this.mediaScale = builder.mediaScale;
		this.width = builder.width / 16;
		this.depth = builder.depth / 16;
		this.height = builder.height / 16;
		this.itemScale = builder.itemScale;
		this.bottleScale = builder.bottleScale;
		this.bottleWidth = builder.bottleWidth / 16;
		this.bottleHeight = builder.bottleHeight / 16;
		this.acrossSpacing = builder.acrossSpacing / 16;
		this.rowSpacing = builder.rowSpacing / 16;
		this.arrangementScale = builder.arrangementScale;
		this.bottlePickerTitle = builder.bottlePickerTitle;
	}

	/**
	 * Starts display rules with zero book, disc and bottle capacity and unit scales.
	 * @return a display builder; dimensions are supplied in pixels
	 */
	public static Builder builder() { return new Builder(); }
	/**
	 * Looks up capacity for one supported built-in arrangement.
	 * @param kind books, records or bottles
	 * @return the configured capacity, or zero for another content kind
	 */
	public int getCapacity(ShelfContentKind kind) { return kind == ShelfContentKind.BOOKS ? this.books : kind == ShelfContentKind.RECORDS ? this.records : kind == ShelfContentKind.BOTTLES ? this.getBottleCapacity() : 0; }
	/**
	 * @return bottle columns multiplied by rows
	 */
	public int getBottleCapacity() { return this.columns * this.rows; }
	/**
	 * @return uniform model scale for book and disc arrangements
	 */
	public double getMediaScale() { return this.mediaScale; }
	/**
	 * @return additional scale for specialised shelf arrangements
	 */
	public double getArrangementScale() { return this.arrangementScale; }
	/**
	 * @return the bottle picker's title translation key
	 */
	public String getBottlePickerTitle() { return this.bottlePickerTitle; }
	/**
	 * @return available horizontal display width in block units
	 */
	public double getWidth() { return this.width; }
	/**
	 * @return available front-to-back display depth in block units
	 */
	public double getDepth() { return this.depth; }
	/**
	 * @return vertical clearance above the board in block units
	 */
	public double getHeight() { return this.height; }
	/**
	 * @return scale applied to ordinary displayed items
	 */
	public double getItemScale() { return this.itemScale; }
	/**
	 * @return uniform scale applied to bottle models
	 */
	public double getBottleScale() { return this.bottleScale; }
	/**
	 * @return bottle targeting width in block units
	 */
	public double getBottleWidth() { return this.bottleWidth; }
	/**
	 * @return bottle targeting height in block units
	 */
	public double getBottleHeight() { return this.bottleHeight; }
	/**
	 * Finds a bottle slot's horizontal offset from the board centre.
	 * @param index valid zero-based bottle index; columns must be nonzero
	 * @return X offset in block units, filling columns in declared order
	 */
	public double bottleAcross(int index) { return ((this.columns - 1) / 2D - index % this.columns) * this.acrossSpacing; }
	/**
	 * Finds a bottle slot's front-to-back offset from the board centre.
	 * @param index valid zero-based bottle index; columns must be nonzero
	 * @return Z offset in block units
	 */
	public double bottleDepth(int index) { return ((this.rows - 1) / 2D - index / this.columns) * this.rowSpacing; }
	/**
	 * Reports the largest count represented by the standard media artwork.
	 * @param kind arrangement kind
	 * @return five for books, ten for records, otherwise zero
	 */
	public static int standardModelCount(ShelfContentKind kind) { return kind == ShelfContentKind.BOOKS ? 5 : kind == ShelfContentKind.RECORDS ? 10 : 0; }

	/**
	 * Sets capacities and the available space for standard media, bottles and specialised item arrangements.
	 */
	public static final class Builder {
		private int books, records, columns, rows;
		private double mediaScale = 1, width = 16, depth = 16, height = 16, itemScale = 1, bottleScale = 1, bottleWidth = 16, bottleHeight = 16, acrossSpacing = 1, rowSpacing = 1;
		private double arrangementScale = 1;
		private String bottlePickerTitle = DEFAULT_BOTTLE_PICKER_TITLE;

		/**
		 * Sets the bottle picker title without borrowing a content-specific name from Core.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder bottlePickerTitleKey(String title) {
			this.bottlePickerTitle = Objects.requireNonNull(title);
			return this;
		}

		/**
		 * Sets an additional scale for specialised arrangements; defaults to one.
		 * @param scale positive finite scale factor
		 * @return this builder
		 */
		public Builder arrangementScale(double scale) { this.arrangementScale = positive(scale); return this; }
		/**
		 * Enables a built-in book arrangement with the requested capacity.
		 * @param capacity book count from zero to five; zero disables it
		 * @return this builder
		 */
		public Builder books(int capacity) { this.books = capacity; return this; }
		/**
		 * Enables a built-in disc arrangement with the requested capacity.
		 * @param capacity disc count from zero to ten; zero disables it
		 * @return this builder
		 */
		public Builder records(int capacity) { this.records = capacity; return this; }
		/**
		 * Sets the number of bottle columns; defaults to zero.
		 * @param count non-negative column count; total bottle capacity must not exceed 64
		 * @return this builder
		 */
		public Builder bottlesAcross(int count) { this.columns = count; return this; }
		/**
		 * Sets the number of bottle rows; defaults to zero.
		 * @param count non-negative row count; total bottle capacity must not exceed 64
		 * @return this builder
		 */
		public Builder bottleRows(int count) { this.rows = count; return this; }
		/**
		 * Scales the standard book and disc models; defaults to one.
		 * @param scale positive finite scale factor
		 * @return this builder
		 */
		public Builder mediaScale(double scale) { this.mediaScale = positive(scale); return this; }
		/**
		 * Sets the available X span for fitting displayed items; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder availableWidthPixels(double width) { this.width = positive(width); return this; }
		/**
		 * Sets the available Z span for fitting displayed items; defaults to 16 pixels.
		 * @param depth positive finite depth in pixels
		 * @return this builder
		 */
		public Builder availableDepthPixels(double depth) { this.depth = positive(depth); return this; }
		/**
		 * Sets vertical room above a shelf board; defaults to 16 pixels.
		 * @param height positive finite clearance in pixels
		 * @return this builder
		 */
		public Builder clearanceHeightPixels(double height) { this.height = positive(height); return this; }
		/**
		 * Scales ordinary displayed item models; defaults to one.
		 * @param scale positive finite factor
		 * @return this builder
		 */
		public Builder itemScale(double scale) { this.itemScale = positive(scale); return this; }
		/**
		 * Scales bottle models; defaults to one.
		 * @param scale positive finite factor
		 * @return this builder
		 */
		public Builder bottleScale(double scale) { this.bottleScale = positive(scale); return this; }
		/**
		 * Sets the bottle click-target width before host transformations; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder bottleWidthPixels(double width) { this.bottleWidth = positive(width); return this; }
		/**
		 * Sets the bottle click-target height; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder bottleHeightPixels(double height) { this.bottleHeight = positive(height); return this; }
		/**
		 * Sets the distance between bottle-column centres; defaults to one pixel.
		 * @param spacing positive finite centre spacing in pixels
		 * @return this builder
		 */
		public Builder bottleSpacingAcrossPixels(double spacing) { this.acrossSpacing = positive(spacing); return this; }
		/**
		 * Sets the distance between bottle-row centres; defaults to one pixel.
		 * @param spacing positive finite centre spacing in pixels
		 * @return this builder
		 */
		public Builder bottleRowSpacingPixels(double spacing) { this.rowSpacing = positive(spacing); return this; }
		/**
		 * Validates the standard model count limits and bottle-grid capacity.
		 * @return the shared shelf presentation rules
		 * @throws IllegalArgumentException if book/disc capacities exceed their models or bottle capacity exceeds 64
		 */
		public ShelfDisplayDefinition build() { return new ShelfDisplayDefinition(this); }
		private static double positive(double value) { if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Value must be positive and finite"); return value; }
	}
}
