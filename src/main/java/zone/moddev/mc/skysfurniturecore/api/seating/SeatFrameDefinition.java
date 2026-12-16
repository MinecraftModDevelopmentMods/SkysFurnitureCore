package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** Named seat dimensions shared by model generation, selection, collision and mounting. */
public final class SeatFrameDefinition {

	/**
	 * How much of a backrest's thickness overlaps the seat footprint.
	 */
	public enum BackAlignment {
		/**
		 * Backrest sits entirely outside the seat edge.
		 */
		OUTSIDE(0),

		/**
		 * Half the backrest thickness overlaps the seat edge.
		 */
		CENTRED(0.5),

		/**
		 * Backrest sits entirely inside the seat edge.
		 */
		INSIDE(1);

		private final double overlap;

		BackAlignment(double overlap) {
			this.overlap = overlap;
		}
	}

	private final Map<String, AxisAlignedBB> modelParts;
	private final double sittingHeight;
	private final boolean facesSouth;
	private final Map<BenchType, Map<String, AxisAlignedBB>> joinedParts = new EnumMap<>(BenchType.class);
	private final Map<BenchType, Map<EnumFacing, AxisAlignedBB>> outlines = new EnumMap<>(BenchType.class);
	private final Map<BenchType, Map<EnumFacing, List<AxisAlignedBB>>> joinedCollisions = new EnumMap<>(BenchType.class);

	private SeatFrameDefinition(Builder builder) {
		double depth = Double.isNaN(builder.depth) ? builder.width : builder.depth;
		if (builder.top <= builder.thickness || builder.width <= 0 || depth <= 0
				|| builder.cushion * 2 >= Math.min(builder.width, depth)) {
			throw new IllegalArgumentException("Seat dimensions must leave room for its panel and cushion");
		}

		double left = 8 - builder.width / 2;
		double right = 8 + builder.width / 2;
		double rear = builder.centreZ - depth / 2;
		double front = builder.centreZ + depth / 2;
		double bottom = builder.top - builder.thickness;
		if (!Double.isNaN(builder.crossRailBottom) && builder.crossRailBottom + 2 * builder.thickness > bottom) {
			throw new IllegalArgumentException("The cross rail must fit below the seat panel");
		}
		this.facesSouth = builder.facesSouth;
		this.sittingHeight = (builder.top + builder.cushion - builder.riderInset) / 16;
		if (this.sittingHeight < 0) throw new IllegalArgumentException("The rider inset exceeds the seat height");

		Map<String, AxisAlignedBB> parts = new LinkedHashMap<>();
		parts.put("seat", pixels(left, bottom, rear, right, builder.top, front));
		if (builder.slats > 1) {
			double slatDepth = (depth - (builder.slats - 1) * builder.slatGap) / builder.slats;
			if (slatDepth <= 0) throw new IllegalArgumentException("Seat slats do not fit their gaps");
			for (int index = 0; index < builder.slats; index++) {
				double start = rear + index * (slatDepth + builder.slatGap);
				parts.put("slat_" + index, pixels(left, bottom, start, right, builder.top, start + slatDepth));
			}
		}

		boolean arms = builder.armHeight > 0;
		double outerLeft = arms && builder.armsOutside ? left - builder.armWidth : left;
		double outerRight = arms && builder.armsOutside ? right + builder.armWidth : right;
		if (!Double.isNaN(builder.crossRailBottom)) {
			parts.put("cross_rail", pixels(outerLeft, builder.crossRailBottom, builder.centreZ - builder.thickness,
				outerRight, builder.crossRailBottom + 2 * builder.thickness, builder.centreZ + builder.thickness));
		}

		if (builder.backHeight > 0) {
			double overlap = builder.backAlignment.overlap * builder.backThickness;
			double backRear = builder.facesSouth ? front - overlap : rear - builder.backThickness + overlap;
			double backWidth = Double.isNaN(builder.backWidth) ? outerRight - outerLeft : builder.backWidth;
			AxisAlignedBB back = pixels(8 - backWidth / 2, 0, backRear, 8 + backWidth / 2,
				builder.top + builder.backHeight, backRear + builder.backThickness);
			parts.put("back", back);
		}

		if (arms) {
			double armRear = builder.facesSouth ? rear + builder.armFrontInset : rear;
			double armFront = builder.facesSouth ? front - 1 : front - builder.armFrontInset;
			if (armRear >= armFront || builder.armWidth * 2 > outerRight - outerLeft) {
				throw new IllegalArgumentException("Armrests must fit around the seat");
			}
			AxisAlignedBB leftArm = pixels(outerLeft, bottom, armRear, outerLeft + builder.armWidth,
				builder.top + builder.armHeight, armFront);
			AxisAlignedBB rightArm = pixels(outerRight - builder.armWidth, bottom, armRear, outerRight,
				builder.top + builder.armHeight, armFront);
			parts.put("left_arm", leftArm);
			parts.put("right_arm", rightArm);
			if (builder.cushion > 0) {
				double armTop = builder.top + builder.armHeight;
				parts.put("left_arm_cushion", pixels(outerLeft, armTop, armRear,
					outerLeft + 2 * builder.armWidth, armTop + builder.cushion, armFront));
				parts.put("right_arm_cushion", pixels(outerRight - 2 * builder.armWidth, armTop, armRear,
					outerRight, armTop + builder.cushion, armFront));
			}
		}

		if (builder.cushion > 0) {
			double sideInset = arms && builder.armsOutside ? 0 : builder.cushion;
			parts.put("cushion", pixels(left + sideInset, builder.top, rear + builder.cushion,
				right - sideInset, builder.top + builder.cushion, front - builder.cushion));
			if (builder.backHeight > 2 * builder.cushion) {
				double backCushionRear = builder.facesSouth ? front - builder.cushion : rear;
				parts.put("back_cushion", pixels(left, builder.top, backCushionRear, right,
					builder.top + builder.backHeight - builder.cushion, backCushionRear + builder.cushion));
			}
		}

		this.modelParts = Collections.unmodifiableMap(parts);
		for (BenchType type : BenchType.values()) this.cacheJoinedShape(type, builder.cushion);
	}

	/**
	 * Starts a north-facing sixteen-pixel seat with an eight-pixel top, one-pixel panel and no back, arms or cushion.
	 * @return a builder with model-pixel dimensions
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return an unmodifiable map of authored construction boxes in block units for an unjoined seat
	 */
	public Map<String, AxisAlignedBB> getModelParts() {
		return this.modelParts;
	}

	/**
	 * @return the north-facing selection outline of a single unjoined seat, in block units
	 */
	public AxisAlignedBB getOutline() {
		return this.getOutline(BenchType.SINGLE, EnumFacing.NORTH);
	}

	/**
	 * @return unmodifiable north-facing collision boxes for a single unjoined seat, in block units
	 */
	public List<AxisAlignedBB> getCollisions() {
		return this.getCollisions(BenchType.SINGLE, EnumFacing.NORTH);
	}

	/**
	 * Finds an outline in the model's authored orientation rather than its rotated block orientation.
	 * @param type join position within a bench
	 * @return the local model outline in block units
	 */
	public AxisAlignedBB getModelOutline(BenchType type) {
		return this.northFacing(this.getOutline(type, EnumFacing.NORTH));
	}

	/**
	 * @return rider mount height above the block bottom in block units, including cushion and rider inset
	 */
	public double getSittingHeight() {
		return this.sittingHeight;
	}

	/**
	 * Selects construction pieces for a joined bench section.
	 * @param type single, left, middle or right section
	 * @return unmodifiable authored model boxes with interior arms removed and joined seats extended
	 */
	public Map<String, AxisAlignedBB> getModelParts(BenchType type) {
		return this.joinedParts.get(type);
	}

	/**
	 * Selects the cached outline for a joined section and facing.
	 * @param type section position within the bench
	 * @param facing horizontal block facing
	 * @return local selection bounds in block units
	 */
	public AxisAlignedBB getOutline(BenchType type, EnumFacing facing) {
		return this.outlines.get(type).get(facing);
	}

	/**
	 * Selects cached physical collision for a joined section and facing.
	 * @param type section position within the bench
	 * @param facing horizontal block facing
	 * @return an unmodifiable list of local collision boxes in block units
	 */
	public List<AxisAlignedBB> getCollisions(BenchType type, EnumFacing facing) {
		return this.joinedCollisions.get(type).get(facing);
	}

	private void cacheJoinedShape(BenchType type, double cushion) {
		boolean joinsLeft = type == BenchType.RIGHT || type == BenchType.MIDDLE;
		boolean joinsRight = type == BenchType.LEFT || type == BenchType.MIDDLE;
		Map<String, AxisAlignedBB> parts = new LinkedHashMap<>(this.modelParts);
		if (joinsLeft) {
			parts.remove("left_arm");
			parts.remove("left_arm_cushion");
		}

		if (joinsRight) {
			parts.remove("right_arm");
			parts.remove("right_arm_cushion");
		}

		for (String name : new ArrayList<>(parts.keySet())) {
			if (name.equals("seat") || name.startsWith("slat_") || name.equals("cushion") || name.equals("back_cushion")) {
				AxisAlignedBB shape = parts.get(name);
				parts.put(name, new AxisAlignedBB(joinsLeft ? 0 : shape.minX, shape.minY, shape.minZ,
					joinsRight ? 1 : shape.maxX, shape.maxY, shape.maxZ));
			}
		}

		this.joinedParts.put(type, Collections.unmodifiableMap(parts));
		AxisAlignedBB seat = parts.get("seat");
		List<AxisAlignedBB> collisions = new ArrayList<>();
		double bottom = type == BenchType.MIDDLE && parts.containsKey("cross_rail") ? parts.get("cross_rail").minY : 0;
		collisions.add(new AxisAlignedBB(seat.minX, bottom, seat.minZ, seat.maxX, seat.maxY + cushion / 16, seat.maxZ));
		for (String name : new String[]{"back", "left_arm", "right_arm", "left_arm_cushion", "right_arm_cushion"}) {
			if (parts.containsKey(name)) collisions.add(parts.get(name));
		}
		Map<EnumFacing, AxisAlignedBB> outlines = new EnumMap<>(EnumFacing.class);
		Map<EnumFacing, List<AxisAlignedBB>> facingCollisions = new EnumMap<>(EnumFacing.class);
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			List<AxisAlignedBB> shapes = new ArrayList<>();
			AxisAlignedBB outline = null;
			for (AxisAlignedBB shape : collisions) {
				AxisAlignedBB rotated = HorizontalFurnitureBlock.rotateNorthBounds(this.northFacing(shape), facing);
				shapes.add(rotated);
				outline = outline == null ? rotated : outline.union(rotated);
			}
			outlines.put(facing, outline);
			facingCollisions.put(facing, Collections.unmodifiableList(shapes));
		}
		this.outlines.put(type, Collections.unmodifiableMap(outlines));
		this.joinedCollisions.put(type, Collections.unmodifiableMap(facingCollisions));
	}

	private AxisAlignedBB northFacing(AxisAlignedBB shape) {
		return this.facesSouth ? HorizontalFurnitureBlock.rotateNorthBounds(shape, EnumFacing.SOUTH) : shape;
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Declares the seat, optional backrest/arms, padding and rider position used by artwork and runtime bounds.
	 */
	public static final class Builder {
		private double width = 16;
		private double depth = Double.NaN;
		private double top = 8;
		private double thickness = 1;
		private double centreZ = 8;
		private double backHeight;
		private double backThickness = 1;
		private double backWidth = Double.NaN;
		private double armHeight;
		private double armWidth = 1;
		private double armFrontInset = 1;
		private double cushion;
		private double riderInset = 3;
		private double slatGap;
		private double crossRailBottom = Double.NaN;
		private int slats = 1;
		private boolean facesSouth;
		private boolean armsOutside;
		private BackAlignment backAlignment = BackAlignment.OUTSIDE;

		private Builder() { }

		/**
		 * Sets the seat's X span; defaults to 16 pixels.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder seatWidthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Overrides seat depth; otherwise it equals seat width.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder seatDepthPixels(double value) {
			this.depth = positive(value);
			return this;
		}

		/**
		 * Sets the bare seat panel's upper face; defaults to 8 pixels.
		 * @param value positive finite height above the block bottom in pixels
		 * @return this builder
		 */
		public Builder seatTopHeightPixels(double value) {
			this.top = positive(value);
			return this;
		}

		/**
		 * Sets seat panel thickness; defaults to one pixel.
		 * @param value positive finite thickness smaller than the seat-top height
		 * @return this builder
		 */
		public Builder seatThicknessPixels(double value) {
			this.thickness = positive(value);
			return this;
		}

		/**
		 * Enables a cross rail beneath the seat, with twice the seat-panel thickness.
		 * @param value finite non-negative rail-bottom height in pixels
		 * @return this builder
		 */
		public Builder crossRailBottomPixels(double value) {
			this.crossRailBottom = nonNegative(value);
			return this;
		}

		/**
		 * Offsets the entire seat front-to-back; defaults to Z eight pixels.
		 * @param value finite Z centre in model pixels
		 * @return this builder
		 */
		public Builder centreZPixels(double value) {
			if (!Double.isFinite(value)) throw new IllegalArgumentException("Invalid seat centre");
			this.centreZ = value;
			return this;
		}

		/**
		 * Enables a backrest extending this far above the bare seat.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder backHeightAboveSeatPixels(double value) {
			this.backHeight = positive(value);
			return this;
		}

		/**
		 * Sets backrest thickness; defaults to one pixel.
		 * @param value positive finite thickness in pixels
		 * @return this builder
		 */
		public Builder backThicknessPixels(double value) {
			this.backThickness = positive(value);
			return this;
		}

		/**
		 * Overrides backrest width; otherwise it follows the seat and any outer arms.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder backWidthPixels(double value) {
			this.backWidth = positive(value);
			return this;
		}

		/**
		 * Positions backrest thickness relative to the seat edge.
		 * @param alignment non-null alignment; defaults to OUTSIDE
		 * @return this builder
		 */
		public Builder backAlignment(BackAlignment alignment) {
			this.backAlignment = Objects.requireNonNull(alignment);
			return this;
		}

		/**
		 * Enables armrests rising this far above the seat.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder armHeightAboveSeatPixels(double value) {
			this.armHeight = positive(value);
			return this;
		}

		/**
		 * Sets armrest width; defaults to one pixel.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder armWidthPixels(double value) {
			this.armWidth = positive(value);
			return this;
		}

		/**
		 * Extends armrests beyond the front edge rather than using their normal inset.
		 * @param value finite non-negative projection in pixels
		 * @return this builder
		 */
		public Builder armFrontOverhangPixels(double value) {
			this.armFrontInset = -nonNegative(value);
			return this;
		}

		/**
		 * Positions armrests outside the seat's X span so they do not reduce the usable sitting width.
		 * @return this builder
		 */
		public Builder armsOutsideSeat() {
			this.armsOutside = true;
			return this;
		}

		/**
		 * Adds seat and applicable back/arm padding; defaults to zero.
		 * @param value finite non-negative padding thickness in pixels
		 * @return this builder
		 */
		public Builder cushionThicknessPixels(double value) {
			this.cushion = nonNegative(value);
			return this;
		}

		/** Mount point below the seat top; override when an existing entity uses a different offset. */
		public Builder riderInsetPixels(double value) {
			this.riderInset = nonNegative(value);
			return this;
		}

		/**
		 * Declares south-facing authored geometry; runtime bounds are rotated from that orientation.
		 * @return this builder
		 */
		public Builder modelFacesSouth() {
			this.facesSouth = true;
			return this;
		}

		/**
		 * Subdivides the seat panel into equally sized slats; defaults to one.
		 * @param count slat count from 1 to 16
		 * @return this builder
		 */
		public Builder seatSlats(int count) {
			if (count < 1 || count > 16) throw new IllegalArgumentException("Seat slat count must be 1-16");
			this.slats = count;
			return this;
		}

		/**
		 * Sets gaps between seat slats; defaults to zero.
		 * @param value finite non-negative gap in pixels
		 * @return this builder
		 */
		public Builder slatGapPixels(double value) {
			this.slatGap = nonNegative(value);
			return this;
		}

		/**
		 * Validates clearances, slats and rider height, then caches joined and rotated shapes.
		 * @return the seat-frame definition
		 * @throws IllegalArgumentException if panels, arms, slats or the rider position cannot fit
		 */
		public SeatFrameDefinition build() {
			return new SeatFrameDefinition(this);
		}

		private static double positive(double value) {
			if (nonNegative(value) == 0) throw new IllegalArgumentException("Seat dimensions must be positive");
			return value;
		}

		private static double nonNegative(double value) {
			if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Seat dimensions must be finite and non-negative");
			return value;
		}
	}
}
