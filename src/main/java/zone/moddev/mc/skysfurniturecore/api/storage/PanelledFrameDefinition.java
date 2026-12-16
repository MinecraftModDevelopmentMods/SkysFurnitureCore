package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.LinkedHashMap;
import java.util.Map;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** Optional centred panel construction for storage blocks. All dimensions use model pixels. */
public final class PanelledFrameDefinition {

	private final double width;
	private final double depth;
	private final double height;
	private final double panel;
	private final double topThickness;
	private final double overhang;
	private final double feet;
	private final double divider;
	private final double clearance;
	private final double centreX;

	private PanelledFrameDefinition(Builder builder) {
		this.width = builder.width;
		this.depth = Double.isNaN(builder.depth) ? this.width : builder.depth;
		this.height = builder.height;
		this.panel = builder.panel;
		this.topThickness = Double.isNaN(builder.topThickness) ? this.panel : builder.topThickness;
		this.overhang = builder.overhang;
		this.feet = builder.feet;
		this.divider = Double.isNaN(builder.divider) ? this.panel / 2 : builder.divider;
		this.clearance = Double.isNaN(builder.clearance) ? this.panel / 8 : builder.clearance;
		this.centreX = builder.centreX;

		if (this.width <= 2 * this.panel + 2 * this.clearance || this.depth <= this.panel
				|| this.height <= this.feet + this.panel + this.topThickness
				|| 2 * this.feet > Math.min(this.width, this.depth)) {
			throw new IllegalArgumentException("Frame panels and feet must leave a usable interior");
		}
	}

	/**
	 * Starts a centred full-block frame with one-pixel panels, no overhang and no feet.
	 * @return a builder whose inferred depth, top thickness, divider and clearances follow the other frame dimensions
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return side, back and base panel thickness in pixels
	 */
	public double getPanelThicknessPixels() {
		return this.panel;
	}

	/**
	 * @return thickness between drawers in pixels, defaulting to half the main panel thickness
	 */
	public double getDividerThicknessPixels() {
		return this.divider;
	}

	/**
	 * @return gap at each drawer edge in pixels, defaulting to one eighth of the main panel thickness
	 */
	public double getDrawerClearancePixels() {
		return this.clearance;
	}

	/**
	 * @return closed front Z coordinate in model pixels, with the frame centred at Z eight
	 */
	public double getFrontPixels() {
		return 8 + this.depth / 2;
	}

	/**
	 * @return case width excluding top overhang, in pixels
	 */
	public double getBodyWidthPixels() { return this.width; }
	/**
	 * @return case depth excluding top overhang, in pixels
	 */
	public double getBodyDepthPixels() { return this.depth; }
	/**
	 * @return total height including feet and top, in pixels
	 */
	public double getHeightPixels() { return this.height; }
	/**
	 * @return frame centre along X in model pixels
	 */
	public double getCentreXPixels() { return this.centreX; }

	/**
	 * Derives a placement plane from the top panel, including overhang.
	 * @param key stable surface identity owned by the content mod
	 * @return the top surface without repeating the frame dimensions
	 */
	public SurfaceDefinition topSurface(String key) {
		return SurfaceDefinition.builder(key)
			.topWidthPixels(this.width + 2 * this.overhang)
			.topDepthPixels(this.depth + 2 * this.overhang)
			.heightPixels(this.height)
			.offsetXPixels(this.centreX - 8)
			.build();
	}

	AxisAlignedBB drawerInterior(double topClearance, double drawerDepth, double frontProjection) {
		double usableDepth = this.depth - this.panel;
		double depth = Double.isNaN(drawerDepth) ? usableDepth : drawerDepth;
		double topGap = Double.isNaN(topClearance) ? this.clearance : topClearance;
		double left = this.centreX - this.width / 2 + this.panel + this.clearance;
		double bottom = this.feet + this.panel + this.clearance;
		double top = this.height - this.topThickness - topGap;

		if (depth > usableDepth || top <= bottom) {
			throw new IllegalArgumentException("Drawer depth and top clearance must fit the frame");
		}

		return box(left, bottom, this.getFrontPixels() - depth,
			2 * this.centreX - left, top, this.getFrontPixels() + frontProjection);
	}

	Map<String, AxisAlignedBB> frameParts(StorageDefinition storage) {
		Map<String, AxisAlignedBB> parts = new LinkedHashMap<>();
		double left = this.centreX - this.width / 2;
		double right = left + this.width;
		double back = 8 - this.depth / 2;
		double front = this.getFrontPixels();
		double bottom = this.feet + this.panel;
		double top = this.height - this.topThickness;

		parts.put("top", box(left - this.overhang, top, back - this.overhang,
			right + this.overhang, this.height, front + this.overhang));
		parts.put("base", box(left, this.feet, back, right, bottom, front));
		parts.put("left_side", box(left, bottom, back, left + this.panel, top, front));
		parts.put("right_side", box(right - this.panel, bottom, back, right, top, front));
		parts.put("back", box(left + this.panel, bottom, back, right - this.panel, top, back + this.panel));

		// Registration order is top to bottom; dividers follow the resolved drawer openings.
		DrawerDefinition[] drawers = storage.getDrawers();
		for (int i = drawers.length - 1; i > 0; i--) {
			double dividerBottom = drawers[i].getBody(storage).maxY * 16 + this.clearance;
			parts.put("divider_" + i, box(left + this.panel, dividerBottom, back + this.panel,
				right - this.panel, dividerBottom + this.divider, front));
		}

		if (this.feet > 0) {
			for (double x : new double[] { left, right - this.feet }) {
				for (double z : new double[] { back, front - this.feet }) {
					parts.put("foot_" + parts.size(), box(x, 0, z, x + this.feet, this.feet, z + this.feet));
				}
			}
		}

		return parts;
	}

	private static AxisAlignedBB box(double x, double y, double z, double maxX, double maxY, double maxZ) {
		return new AxisAlignedBB(x / 16, y / 16, z / 16, maxX / 16, maxY / 16, maxZ / 16);
	}

	/**
	 * Declares structural panel dimensions; omitted secondary dimensions are inferred from the main panels.
	 */
	public static final class Builder {
		private double width = 16;
		private double depth = Double.NaN;
		private double height = 16;
		private double panel = 1;
		private double topThickness = Double.NaN;
		private double overhang;
		private double feet;
		private double divider = Double.NaN;
		private double clearance = Double.NaN;
		private double centreX = 8;

		private Builder() { }

		/** Defaults to the middle of one block; multipart hosts can anchor the frame at its left edge. */
		public Builder centreXPixels(double centre) {
			if (!Double.isFinite(centre)) throw new IllegalArgumentException("Frame centre must be finite");
			this.centreX = centre;
			return this;
		}

		/**
		 * Sets case width, excluding overhang; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder bodyWidthPixels(double width) {
			this.width = positive(width);
			return this;
		}

		/** Defaults to body width, giving a square footprint. */
		public Builder bodyDepthPixels(double depth) {
			this.depth = positive(depth);
			return this;
		}

		/** Overall height, including feet and the top panel. */
		public Builder heightPixels(double height) {
			this.height = positive(height);
			return this;
		}

		/** Thickness of the side, back and base panels; defaults to one pixel. */
		public Builder panelThicknessPixels(double thickness) {
			this.panel = positive(thickness);
			return this;
		}

		/** Defaults to the other panels' thickness. */
		public Builder topThicknessPixels(double thickness) {
			this.topThickness = positive(thickness);
			return this;
		}

		/**
		 * Extends the top equally beyond all case edges; defaults to zero.
		 * @param overhang finite non-negative extension in pixels
		 * @return this builder
		 */
		public Builder topOverhangPixels(double overhang) {
			this.overhang = nonNegative(overhang);
			return this;
		}

		/** Adds four cubic corner feet. Omit for a frame that rests on its base. */
		public Builder cornerFeetPixels(double size) {
			this.feet = nonNegative(size);
			return this;
		}

		/** Defaults to half the main panel thickness. */
		public Builder dividerThicknessPixels(double thickness) {
			this.divider = positive(thickness);
			return this;
		}

		/** Clearance at each drawer edge; defaults to one eighth of the main panel thickness. */
		public Builder drawerClearancePixels(double clearance) {
			this.clearance = nonNegative(clearance);
			return this;
		}

		/**
		 * Resolves dependent dimensions and validates that panels and feet leave a usable interior.
		 * @return the frame definition
		 * @throws IllegalArgumentException if the resulting interior cannot fit drawers
		 */
		public PanelledFrameDefinition build() {
			return new PanelledFrameDefinition(this);
		}

		private static double positive(double value) {
			if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Frame dimensions must be positive finite pixels");
			return value;
		}

		private static double nonNegative(double value) {
			if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Frame dimensions cannot be negative or non-finite");
			return value;
		}
	}
}
