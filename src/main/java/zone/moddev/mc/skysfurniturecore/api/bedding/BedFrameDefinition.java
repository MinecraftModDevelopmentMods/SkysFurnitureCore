package zone.moddev.mc.skysfurniturecore.api.bedding;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.util.math.AxisAlignedBB;

/** Optional rectangular bed geometry shared by content models and multipart selection/collision. */
public final class BedFrameDefinition {

	/**
	 * Which longitudinal end of a bed cell is being modelled.
	 */
	public enum End {
		/**
		 * Pillow and headboard end.
		 */
		HEAD,

		/**
		 * Foot end without a pillow.
		 */
		FOOT
	}
	/**
	 * How a bed cell connects across its width.
	 */
	public enum WidthPart {
		/**
		 * Full single-width bed with both outside edges.
		 */
		SINGLE,

		/**
		 * Left column of a double bed, open at its right join.
		 */
		LEFT,

		/**
		 * Right column of a double bed, open at its left join.
		 */
		RIGHT
	}
	/**
	 * Vertical position within a canopy bed.
	 */
	public enum Level {
		/**
		 * Mattress and lower posts.
		 */
		LOWER,

		/**
		 * Canopy panel and upper posts; only available when canopy thickness is configured.
		 */
		UPPER
	}

	private final Builder dimensions;
	private final Map<End, Map<WidthPart, Map<Level, Map<String, AxisAlignedBB>>>> parts = new EnumMap<>(End.class);

	private BedFrameDefinition(Builder builder) {
		this.dimensions = new Builder(builder);
		double depth = this.getDepthPixels();
		double post = this.getPostWidthPixels();
		double pillowDepth = this.getPillowDepthPixels();
		double top = this.getMattressTopPixels() + builder.pillowThickness;
		if (builder.width > 16 || depth > 16 || post < builder.railThickness
				|| builder.mattressThickness <= builder.railThickness
				|| builder.width <= 2 * post + 2 * builder.railThickness
				|| depth <= pillowDepth + post + 2 * builder.railThickness
				|| builder.bottom < builder.railThickness || top >= 16
				|| this.getPostTopPixels() > 16 || this.getPostTopPixels() < top
				|| builder.canopyThickness >= builder.canopyTop - builder.railThickness || builder.canopyTop > 16) {
			throw new IllegalArgumentException("Bed dimensions must leave room for its frame, mattress and pillow within each cell");
		}
		if (this.hasCanopy() && !Double.isNaN(builder.postTop) && builder.postTop != 16) {
			throw new IllegalArgumentException("Canopy posts must meet the upper cell at 16 pixels");
		}

		for (End end : End.values()) {
			Map<WidthPart, Map<Level, Map<String, AxisAlignedBB>>> widths = new EnumMap<>(WidthPart.class);
			for (WidthPart width : WidthPart.values()) {
				Map<Level, Map<String, AxisAlignedBB>> levels = new EnumMap<>(Level.class);
				levels.put(Level.LOWER, this.createParts(end, width, false));
				if (this.hasCanopy()) {
					levels.put(Level.UPPER, this.createParts(end, width, true));
				}
				widths.put(width, Collections.unmodifiableMap(levels));
			}
			this.parts.put(end, Collections.unmodifiableMap(widths));
		}
	}

	/**
	 * Starts a sixteen-pixel-wide bed frame with mattress bottom five, mattress thickness three and pillow thickness two pixels.
	 * @return a builder with inferred post, pillow-depth and footprint dimensions
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Copies all authored dimensions into an independent mutable builder.
	 * @return a builder initially describing this same frame
	 */
	public Builder toBuilder() {
		return new Builder(this.dimensions);
	}

	/**
	 * @return whether a positive canopy thickness enables upper cells
	 */
	public boolean hasCanopy() {
		return this.dimensions.canopyThickness > 0;
	}

	/**
	 * @return structural rail thickness in pixels
	 */
	public double getRailThicknessPixels() {
		return this.dimensions.railThickness;
	}

	/**
	 * @return post width in pixels, defaulting to twice the rail thickness
	 */
	public double getPostWidthPixels() {
		return Double.isNaN(this.dimensions.postWidth) ? 2 * this.dimensions.railThickness : this.dimensions.postWidth;
	}

	/**
	 * @return each cell's front-to-back depth in pixels, defaulting to width
	 */
	public double getDepthPixels() {
		return Double.isNaN(this.dimensions.depth) ? this.dimensions.width : this.dimensions.depth;
	}

	private double getMattressTopPixels() {
		return this.dimensions.bottom + this.dimensions.mattressThickness;
	}

	private double getPillowDepthPixels() {
		return Double.isNaN(this.dimensions.pillowDepth) ? 2 * this.getPostWidthPixels() : this.dimensions.pillowDepth;
	}

	private double getPostTopPixels() {
		if (this.hasCanopy()) {
			return 16;
		}
		return Double.isNaN(this.dimensions.postTop)
			? this.getMattressTopPixels() + this.dimensions.pillowThickness + 2 * this.dimensions.railThickness
			: this.dimensions.postTop;
	}

	/**
	 * Selects the lower-cell selection envelope.
	 * @param end head or foot cell
	 * @param width single, left or right column
	 * @return local selection bounds in block units
	 */
	public AxisAlignedBB getBounds(End end, WidthPart width) {
		return this.getBounds(end, width, Level.LOWER);
	}

	/**
	 * Selects the envelope for one part of a bed frame.
	 * @param end head or foot cell
	 * @param width single, left or right column
	 * @param level lower mattress cell or upper canopy cell
	 * @return local selection bounds in block units
	 * @throws IllegalArgumentException if upper geometry is requested without a canopy
	 */
	public AxisAlignedBB getBounds(End end, WidthPart width, Level level) {
		return this.getModelParts(end, width, level).get("selection");
	}

	/** Named construction pieces; the envelope and selection entries describe extents, not visible cuboids. */
	public Map<String, AxisAlignedBB> getModelParts(End end, WidthPart width, Level level) {
		Map<String, AxisAlignedBB> result = this.parts.get(end).get(width).get(level);
		if (result == null) {
			throw new IllegalArgumentException("This bed has no canopy");
		}
		return result;
	}

	private Map<String, AxisAlignedBB> createParts(End end, WidthPart width, boolean upper) {
		double rail = this.dimensions.railThickness;
		double post = this.getPostWidthPixels();
		double left = width == WidthPart.RIGHT ? 0 : (16 - this.dimensions.width) / 2;
		double right = width == WidthPart.LEFT ? 16 : (16 + this.dimensions.width) / 2;
		double rear = (16 - this.getDepthPixels()) / 2;
		double front = 16 - rear;
		double postRear = end == End.HEAD ? rear : front - post;
		double postTop = upper ? this.dimensions.canopyTop : this.getPostTopPixels();
		Map<String, AxisAlignedBB> result = new LinkedHashMap<>();
		result.put("envelope", pixels(left, 0, rear, right, postTop, front));

		if (width != WidthPart.RIGHT) {
			result.put("left_post", pixels(left, 0, postRear, left + post, postTop, postRear + post));
		}
		if (width != WidthPart.LEFT) {
			result.put("right_post", pixels(right - post, 0, postRear, right, postTop, postRear + post));
		}

		if (upper) {
			result.put("selection", pixels(left, this.dimensions.canopyTop - this.dimensions.canopyThickness,
				rear, right, this.dimensions.canopyTop, front));
		} else {
			double start = end == End.HEAD ? rear + rail : rear;
			double finish = end == End.HEAD ? front : front - rail;
			double innerLeft = width == WidthPart.RIGHT ? left : left + rail;
			double innerRight = width == WidthPart.LEFT ? right : right - rail;
			double top = this.getMattressTopPixels();
			result.put("mattress", pixels(innerLeft, this.dimensions.bottom, start, innerRight, top, finish));
			result.put("selection", pixels(left, this.dimensions.bottom, start,
				right, top + this.dimensions.pillowThickness, finish));

			double coverStart = start;
			if (end == End.HEAD) {
				result.put("pillow", pixels(innerLeft + post, top, start, innerRight - post,
					top + this.dimensions.pillowThickness, start + this.getPillowDepthPixels()));
				coverStart += this.getPillowDepthPixels() + rail;
			}
			result.put("cover", pixels(innerLeft, top, coverStart, innerRight, top + rail, finish));
		}

		return Collections.unmodifiableMap(result);
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Named bed dimensions in model pixels; repeated parts share the same inferred post, rail and pillow dimensions.
	 */
	public static final class Builder {
		private double width = 16;
		private double depth = Double.NaN;
		private double bottom = 5;
		private double mattressThickness = 3;
		private double pillowThickness = 2;
		private double railThickness = 1;
		private double postWidth = Double.NaN;
		private double postTop = Double.NaN;
		private double pillowDepth = Double.NaN;
		private double canopyThickness;
		private double canopyTop = 16;

		private Builder() { }

		private Builder(Builder source) {
			this.width = source.width;
			this.depth = source.depth;
			this.bottom = source.bottom;
			this.mattressThickness = source.mattressThickness;
			this.pillowThickness = source.pillowThickness;
			this.railThickness = source.railThickness;
			this.postWidth = source.postWidth;
			this.postTop = source.postTop;
			this.pillowDepth = source.pillowDepth;
			this.canopyThickness = source.canopyThickness;
			this.canopyTop = source.canopyTop;
		}

		/**
		 * Sets each cell's outer width; defaults to 16 pixels.
		 * @param value positive finite width no greater than 16 pixels
		 * @return this builder
		 */
		public Builder widthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Overrides each cell's depth; otherwise it equals width.
		 * @param value positive finite depth no greater than 16 pixels
		 * @return this builder
		 */
		public Builder depthPixels(double value) {
			this.depth = positive(value);
			return this;
		}

		/**
		 * Sets mattress underside height above the cell bottom; defaults to five pixels.
		 * @param value positive finite height in pixels, leaving room for a rail below it
		 * @return this builder
		 */
		public Builder mattressBottomPixels(double value) {
			this.bottom = positive(value);
			return this;
		}

		/**
		 * Sets mattress thickness; defaults to three pixels.
		 * @param value positive finite thickness greater than rail thickness
		 * @return this builder
		 */
		public Builder mattressThicknessPixels(double value) {
			this.mattressThickness = positive(value);
			return this;
		}

		/**
		 * Sets pillow height above the mattress; defaults to two pixels.
		 * @param value positive finite thickness in pixels
		 * @return this builder
		 */
		public Builder pillowThicknessPixels(double value) {
			this.pillowThickness = positive(value);
			return this;
		}

		/**
		 * Overrides pillow depth; otherwise it is twice the post width.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder pillowDepthPixels(double value) {
			this.pillowDepth = positive(value);
			return this;
		}

		/**
		 * Sets structural rail thickness; defaults to one pixel.
		 * @param value positive finite thickness in pixels
		 * @return this builder
		 */
		public Builder railThicknessPixels(double value) {
			this.railThickness = positive(value);
			return this;
		}

		/**
		 * Overrides square post width; otherwise it is twice the rail thickness.
		 * @param value positive finite width in pixels, no smaller than rail thickness
		 * @return this builder
		 */
		public Builder postWidthPixels(double value) {
			this.postWidth = positive(value);
			return this;
		}

		/**
		 * Overrides lower-post height; otherwise it is inferred from mattress, pillow and rails. Canopy posts must reach 16 pixels.
		 * @param value positive finite top height in pixels
		 * @return this builder
		 */
		public Builder postTopHeightPixels(double value) {
			this.postTop = positive(value);
			return this;
		}

		/** Enables the optional upper canopy cell; its posts extend from the lower cell to this cell's top. */
		public Builder canopyThicknessPixels(double value) {
			this.canopyThickness = positive(value);
			return this;
		}

		/**
		 * Sets canopy upper face within its upper cell; defaults to 16 pixels.
		 * @param value positive finite top height no greater than 16 pixels
		 * @return this builder
		 */
		public Builder canopyTopHeightPixels(double value) {
			this.canopyTop = positive(value);
			return this;
		}

		/**
		 * Validates room for the mattress, pillow, frame and optional canopy, then caches part geometry.
		 * @return the bed-frame definition
		 * @throws IllegalArgumentException if a construction piece does not fit its cell
		 */
		public BedFrameDefinition build() {
			return new BedFrameDefinition(this);
		}

		private static double positive(double value) {
			if (!Double.isFinite(value) || value <= 0) {
				throw new IllegalArgumentException("Bed dimensions must be finite and positive");
			}
			return value;
		}
	}
}
