package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;

import net.minecraft.util.math.AxisAlignedBB;

/** Named dimensions for a joining tabletop, optional lower shelf and its chosen supports. */
public final class TableDefinition {

	private final AxisAlignedBB top;
	private final AxisAlignedBB shelf;
	private final FurnitureAppearance appearance;
	private final List<List<AxisAlignedBB>> supports = new ArrayList<>();

	private TableDefinition(Builder builder) {
		this.top = panel(builder.width, Double.isNaN(builder.depth) ? builder.width : builder.depth, builder.height, builder.thickness);
		this.shelf = Double.isNaN(builder.shelfHeight) ? null
			: panel(16 - 2 * builder.shelfInset, 16 - 2 * builder.shelfInset, builder.shelfHeight, builder.shelfThickness);
		this.appearance = builder.appearance;

		for (int mask = 0; mask < 16; mask++) {
			List<AxisAlignedBB> shapes = new ArrayList<>();
			if (builder.pedestal > 0) {
				shapes.add(panel(builder.pedestal, builder.pedestal, builder.height - builder.thickness, builder.height - builder.thickness));
			} else if (builder.legWidth > 0) {
				int[] edges = {1 | 8, 1 | 2, 4 | 8, 4 | 2};
				for (int corner = 0; corner < edges.length; corner++) {
					if ((mask & edges[corner]) != 0) continue;
					double left = (corner % 2 == 0 ? builder.legInset : 16 - builder.legInset - builder.legWidth) / 16;
					double back = (corner < 2 ? builder.legInset : 16 - builder.legInset - builder.legWidth) / 16;
					shapes.add(new AxisAlignedBB(left, 0, back, left + builder.legWidth / 16,
						(builder.height - builder.thickness) / 16, back + builder.legWidth / 16));
				}
			}
			this.supports.add(Collections.unmodifiableList(shapes));
		}
	}

	private static AxisAlignedBB panel(double width, double depth, double height, double thickness) {
		double insetX = (16 - width) / 32;
		double insetZ = (16 - depth) / 32;
		return new AxisAlignedBB(insetX, (height - thickness) / 16, insetZ, 1 - insetX, height / 16, 1 - insetZ);
	}

	/**
	 * Starts a full-block tabletop one pixel thick, with no legs, pedestal or lower shelf.
	 * @return a table builder using model-pixel dimensions
	 */
	public static Builder builder() { return new Builder(); }
	/**
	 * @return the unjoined tabletop box in local block units
	 */
	public AxisAlignedBB getTop() { return this.top; }
	/**
	 * @return the unjoined lower-shelf box in block units, or null when no lower shelf was configured
	 */
	public AxisAlignedBB getLowerShelf() { return this.shelf; }
	/**
	 * @return optional materials for generated or dynamic models
	 */
	public FurnitureAppearance getAppearance() { return this.appearance; }
	/**
	 * Selects physical supports after hiding legs along joined edges.
	 * @param connections neighbour mask: north 1, east 2, south 4, west 8; higher bits are ignored
	 * @return an unmodifiable list of support boxes in local block units
	 */
	public List<AxisAlignedBB> getSupports(int connections) { return this.supports.get(connections & 15); }

	/**
	 * Extends a panel to the block edge wherever a neighbouring table joins it.
	 * @param panel unjoined local panel box in block units
	 * @param connections neighbour mask: north 1, east 2, south 4, west 8
	 * @return the extended panel box without modifying the input
	 */
	public static AxisAlignedBB joinedPanel(AxisAlignedBB panel, int connections) {
		return new AxisAlignedBB((connections & 8) == 0 ? panel.minX : 0, panel.minY,
			(connections & 1) == 0 ? panel.minZ : 0, (connections & 2) == 0 ? panel.maxX : 1,
			panel.maxY, (connections & 4) == 0 ? panel.maxZ : 1);
	}

	/**
	 * Declares tabletop dimensions and either corner legs or a pedestal, with an optional lower shelf.
	 */
	public static final class Builder {
		private double width = 16;
		private double depth = Double.NaN;
		private double height = 16;
		private double thickness = 1;
		private double legWidth;
		private double legInset;
		private double pedestal;
		private double shelfHeight = Double.NaN;
		private double shelfThickness = 1;
		private double shelfInset;
		private FurnitureAppearance appearance;

		private Builder() { }
		/**
		 * Sets tabletop width; defaults to 16 pixels.
		 * @param width positive finite width, at most 16 pixels
		 * @return this builder
		 */
		public Builder topWidthPixels(double width) { this.width = positive(width); return this; }
		/**
		 * Overrides tabletop depth; otherwise it equals the width.
		 * @param depth positive finite depth, at most 16 pixels
		 * @return this builder
		 */
		public Builder topDepthPixels(double depth) { this.depth = positive(depth); return this; }
		/**
		 * Sets the top face's height above the block bottom; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder topHeightPixels(double height) { this.height = positive(height); return this; }
		/**
		 * Sets board thickness beneath the top face; defaults to one pixel.
		 * @param thickness positive finite thickness smaller than the tabletop height
		 * @return this builder
		 */
		public Builder topThicknessPixels(double thickness) { this.thickness = positive(thickness); return this; }
		/**
		 * Enables four corner legs whose joined-edge legs are hidden.
		 * @param width positive finite square leg width in pixels; cannot be combined with a pedestal
		 * @return this builder
		 */
		public Builder cornerLegWidthPixels(double width) { this.legWidth = positive(width); return this; }
		/**
		 * Sets the distance between each block edge and its corner legs.
		 * @param inset finite non-negative inset in pixels; defaults to zero
		 * @return this builder
		 */
		public Builder legInsetPixels(double inset) { this.legInset = nonNegative(inset); return this; }
		/**
		 * Enables a centred square pedestal instead of corner legs.
		 * @param width positive finite pedestal width in pixels, at most 16
		 * @return this builder
		 */
		public Builder pedestalWidthPixels(double width) { this.pedestal = positive(width); return this; }
		/**
		 * Adds a lower shelf at the supplied top height.
		 * @param height positive finite height in pixels below the tabletop underside
		 * @return this builder
		 */
		public Builder lowerShelfHeightPixels(double height) { this.shelfHeight = positive(height); return this; }
		/**
		 * Sets lower-shelf thickness; defaults to one pixel.
		 * @param thickness positive finite thickness no greater than the lower-shelf height
		 * @return this builder
		 */
		public Builder lowerShelfThicknessPixels(double thickness) { this.shelfThickness = positive(thickness); return this; }
		/**
		 * Insets all four sides of the lower shelf from the block edges.
		 * @param inset finite non-negative inset in pixels, less than 8
		 * @return this builder
		 */
		public Builder lowerShelfInsetPixels(double inset) { this.shelfInset = nonNegative(inset); return this; }
		/**
		 * Supplies materials for the table artwork.
		 * @param appearance non-null content-owned material definition
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) { this.appearance = Objects.requireNonNull(appearance); return this; }

		/**
		 * Validates that the panels and selected supports fit without intersecting.
		 * @return the table geometry with supports cached for all sixteen join masks
		 * @throws IllegalArgumentException if dimensions exceed the allowed space or both support styles are enabled
		 */
		public TableDefinition build() {
			if (this.width > 16 || !Double.isNaN(this.depth) && this.depth > 16
					|| this.thickness >= this.height || this.legWidth + 2 * this.legInset > 16
					|| this.pedestal > 16 || this.pedestal > 0 && this.legWidth > 0 || this.shelfInset >= 8
					|| !Double.isNaN(this.shelfHeight) && (this.shelfThickness > this.shelfHeight
						|| this.shelfHeight >= this.height - this.thickness)) {
				throw new IllegalArgumentException("Table panels and supports must fit without intersecting");
			}
			return new TableDefinition(this);
		}

		private static double positive(double value) {
			if (nonNegative(value) == 0) throw new IllegalArgumentException("Table dimensions must be positive");
			return value;
		}
		private static double nonNegative(double value) {
			if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Table dimensions must be finite and non-negative");
			return value;
		}
	}
}
