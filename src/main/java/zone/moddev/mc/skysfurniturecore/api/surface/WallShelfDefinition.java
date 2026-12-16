package zone.moddev.mc.skysfurniturecore.api.surface;

import net.minecraft.util.math.AxisAlignedBB;

/** Straight and corner boards derived from the same depth, height and thickness. */
public final class WallShelfDefinition {
	private final AxisAlignedBB straight, inner, outer;
	private final double offset;
	private final int slots;

	private WallShelfDefinition(Builder builder) {
		if (builder.thickness > builder.height) throw new IllegalArgumentException("Shelf board extends below the block");
		double bottom = (builder.height - builder.thickness) / 16;
		double top = builder.height / 16;
		double depth = builder.depth / 16;
		this.straight = new AxisAlignedBB(0, bottom, 1 - depth, 1, top, 1);
		this.inner = new AxisAlignedBB(0, bottom, 0, 1, top, 1);
		this.outer = new AxisAlignedBB(0, bottom, 1 - depth, depth, top, 1);
		this.offset = builder.offset / 16;
		this.slots = builder.slots;
	}

	/**
	 * Starts a full-depth shelf at block-top height with a one-pixel board and one embedded slot.
	 * @return a new wall-shelf builder
	 */
	public static Builder builder() { return new Builder(); }
	/**
	 * @return the straight board box in local block units
	 */
	public AxisAlignedBB getStraightBoard() { return this.straight; }
	/**
	 * @return the full-width inner-corner board box in local block units
	 */
	public AxisAlignedBB getInnerBoard() { return this.inner; }
	/**
	 * @return the outer-corner board box in local block units
	 */
	public AxisAlignedBB getOuterBoard() { return this.outer; }
	/**
	 * @return board-top height in block units
	 */
	public double getSurfaceHeight() { return this.straight.maxY; }
	/**
	 * @return offset used to position the display relative to the shelf, in block units
	 */
	public double getDisplayOffset() { return this.offset; }
	/**
	 * @return number of saved slots reserved for built-in arrangements
	 */
	public int getEmbeddedSlots() { return this.slots; }

	/**
	 * Derives straight and corner board shapes from shared pixel dimensions.
	 */
	public static final class Builder {
		private double depth = 16, height = 16, thickness = 1, offset;
		private int slots = 1;
		/**
		 * Sets board depth; defaults to 16 pixels.
		 * @param depth finite depth in (0, 16]
		 * @return this builder
		 */
		public Builder depthPixels(double depth) { this.depth = dimension(depth); return this; }
		/**
		 * Sets the board's upper face; defaults to 16 pixels.
		 * @param height finite height in (0, 16]
		 * @return this builder
		 */
		public Builder surfaceHeightPixels(double height) { this.height = dimension(height); return this; }
		/**
		 * Sets thickness beneath the surface; defaults to one pixel.
		 * @param thickness finite thickness in (0, 16], no greater than the surface height
		 * @return this builder
		 */
		public Builder boardThicknessPixels(double thickness) { this.thickness = dimension(thickness); return this; }
		/**
		 * Sets the display offset independently of board depth; defaults to zero.
		 * @param offset finite offset in pixels
		 * @return this builder
		 */
		public Builder displayOffsetPixels(double offset) { if (!Double.isFinite(offset)) throw new IllegalArgumentException("Invalid offset"); this.offset = offset; return this; }
		/**
		 * Sets saved capacity for built-in arrangements; defaults to one slot.
		 * @param slots capacity from 1 to 216
		 * @return this builder
		 */
		public Builder embeddedSlots(int slots) { if (slots < 1 || slots > 216) throw new IllegalArgumentException("Invalid slot count"); this.slots = slots; return this; }
		/**
		 * Creates all board shapes from the shared dimensions.
		 * @return the new wall-shelf definition
		 * @throws IllegalArgumentException if the board would extend below the block
		 */
		public WallShelfDefinition build() { return new WallShelfDefinition(this); }
		private static double dimension(double value) { if (!Double.isFinite(value) || value <= 0 || value > 16) throw new IllegalArgumentException("Dimension must be in (0, 16]"); return value; }
	}
}
