package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** Immutable storage layout shared by the content block and its saved tile. Dimensions use model pixels. */
public final class StorageDefinition {

	private final DrawerDefinition[] drawers;
	private final SurfaceDefinition surface;
	private final AxisAlignedBB interior;
	private final double drawerTravel;
	private final PanelledFrameDefinition frame;
	private final FurnitureAppearance appearance;
	private final Map<String, AxisAlignedBB> frameParts;
	private final double[] drawerBottoms;
	private final double[] drawerHeights;

	private StorageDefinition(Builder builder) {
		this.drawers = builder.drawers.toArray(new DrawerDefinition[0]);
		this.frame = builder.frame;
		this.appearance = builder.appearance;
		this.surface = builder.topSurfaceKey == null ? builder.surface : this.frame.topSurface(builder.topSurfaceKey);

		if (this.frame == null) {
			double front = Double.isNaN(builder.front) ? 8 + builder.depth / 2 : builder.front;
			this.interior = new AxisAlignedBB((builder.centreX - builder.width / 2) / 16, builder.bottom / 16,
				(front - builder.depth) / 16, (builder.centreX + builder.width / 2) / 16,
				(builder.bottom + builder.height) / 16, front / 16);
		} else {
			this.interior = this.frame.drawerInterior(builder.topClearance, builder.drawerDepth, builder.frontProjection);
		}

		double depth = (this.interior.maxZ - this.interior.minZ) * 16;
		this.drawerTravel = (Double.isNaN(builder.travel) ? depth / 4 : builder.travel) / 16;
		this.drawerBottoms = new double[this.drawers.length];
		this.drawerHeights = new double[this.drawers.length];
		this.resolveDrawerLayout();

		Set<String> keys = new HashSet<>();
		for (DrawerDefinition drawer : this.drawers) {
			if (!keys.add(drawer.getKey())) {
				throw new IllegalArgumentException("Duplicate drawer: " + drawer.getKey());
			}

			drawer.getBody(this);
		}

		this.frameParts = this.frame == null ? Collections.emptyMap() : Collections.unmodifiableMap(this.frame.frameParts(this));
	}

	private void resolveDrawerLayout() {
		double available = (this.interior.maxY - this.interior.minY) * 16;
		double gap = this.frame == null ? 0 : this.frame.getDividerThicknessPixels() + 2 * this.frame.getDrawerClearancePixels();
		available -= Math.max(0, this.drawers.length - 1) * gap;
		int automaticHeights = 0;

		for (DrawerDefinition drawer : this.drawers) {
			if (Double.isNaN(drawer.getFrontHeightPixels())) {
				automaticHeights++;
			} else {
				available -= drawer.getFrontHeightPixels();
			}
		}

		if ((this.frame == null && automaticHeights > 0) || (this.frame != null && available < 0)
				|| (automaticHeights > 0 && available <= 0)) {
			throw new IllegalArgumentException("Drawer heights must fit a frame, or be supplied explicitly for custom geometry");
		}

		double bottom = this.interior.minY * 16;
		for (int i = this.drawers.length - 1; i >= 0; i--) {
			DrawerDefinition drawer = this.drawers[i];
			double height = drawer.getFrontHeightPixels();
			this.drawerHeights[i] = Double.isNaN(height) ? available / automaticHeights : height;
			double explicitBottom = drawer.getFrontBottomPixels();
			this.drawerBottoms[i] = Double.isNaN(explicitBottom) ? bottom : explicitBottom;

			if (this.frame != null) {
				bottom = this.drawerBottoms[i] + this.drawerHeights[i] + gap;
			}
		}
	}

	double getDrawerBottomPixels(DrawerDefinition drawer) {
		return this.drawerBottoms[this.drawerIndex(drawer)];
	}

	double getDrawerHeightPixels(DrawerDefinition drawer) {
		return this.drawerHeights[this.drawerIndex(drawer)];
	}

	private int drawerIndex(DrawerDefinition drawer) {
		for (int i = 0; i < this.drawers.length; i++) {
			if (this.drawers[i] == drawer) {
				return i;
			}
		}

		throw new IllegalArgumentException("Drawer is not registered with this storage: " + drawer.getKey());
	}

	/**
	 * @return the optional panelled frame, or null for manually specified interior geometry
	 */
	public PanelledFrameDefinition getFrame() {
		return this.frame;
	}

	/** Optional materials for generated or custom models; inventory and geometry do not depend on them. */
	public FurnitureAppearance getAppearance() {
		return this.appearance;
	}

	/** Shared structural geometry for collision and model generation, in block units. */
	public Map<String, AxisAlignedBB> getFrameParts() {
		return this.frameParts;
	}

	/**
	 * Starts a custom full-block storage interior with no drawers, frame or surface.
	 * @return a new storage builder
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return a defensive copy of the drawer array, in registration order from top to bottom
	 */
	public DrawerDefinition[] getDrawers() {
		return this.drawers.clone();
	}

	/**
	 * Looks up a registered drawer by its stable identity.
	 * @param key drawer identity supplied to DrawerDefinition.builder
	 * @return the matching drawer definition
	 * @throws IllegalArgumentException if no drawer has that key
	 */
	public DrawerDefinition getDrawer(String key) {
		for (DrawerDefinition drawer : this.drawers) {
			if (drawer.getKey().equals(key)) {
				return drawer;
			}
		}

		throw new IllegalArgumentException("Unknown drawer: " + key);
	}

	/**
	 * @return the optional placement surface, or null when no surface was declared
	 */
	public SurfaceDefinition getSurface() {
		return this.surface;
	}

	/**
	 * @return the resolved unrotated drawer interior in block units
	 */
	public AxisAlignedBB getInteriorBounds() {
		return this.interior;
	}

	/** Opening distance in block units; the default is a quarter of the usable depth. */
	public double getDrawerTravel() {
		return this.drawerTravel;
	}

	/**
	 * Registers drawers and optional surfaces against either a panelled frame or an explicit interior.
	 */
	public static final class Builder {
		private final List<DrawerDefinition> drawers = new ArrayList<>();
		private SurfaceDefinition surface;
		private PanelledFrameDefinition frame;
		private FurnitureAppearance appearance;
		private String topSurfaceKey;
		private double topClearance = Double.NaN;
		private double drawerDepth = Double.NaN;
		private double frontProjection;
		private double width = 16;
		private double depth = 16;
		private double height = 16;
		private double bottom;
		private double centreX = 8;
		private double front = Double.NaN;
		private double travel = Double.NaN;

		private Builder() { }

		/**
		 * Supplies content-owned materials for generated models and rendering.
		 * @param appearance non-null material definition
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) {
			this.appearance = Objects.requireNonNull(appearance);
			return this;
		}

		/** Optional panel construction; drawer registration order runs from top to bottom. */
		public Builder frame(PanelledFrameDefinition frame) {
			this.frame = Objects.requireNonNull(frame);
			return this;
		}

		/** Use the frame's top panel as a placement surface, without repeating its dimensions. */
		public Builder topSurface(String key) {
			this.topSurfaceKey = Objects.requireNonNull(key);
			return this;
		}

		/** Space above the upper drawer; defaults to the frame's usual edge clearance. */
		public Builder drawerTopClearancePixels(double clearance) {
			this.topClearance = finiteNonNegative(clearance);
			return this;
		}

		/** Depth from the front of the frame, excluding handles. Defaults to the space behind the front. */
		public Builder drawerDepthPixels(double depth) {
			if (finiteNonNegative(depth) == 0) {
				throw new IllegalArgumentException("Drawer depth must be positive");
			}

			this.drawerDepth = depth;
			return this;
		}

		/** Includes the handle in the drawer's closed collision and targeting bounds. */
		public Builder drawerHandleDepthPixels(double depth) {
			this.frontProjection = finiteNonNegative(depth);
			return this;
		}

		private static double finiteNonNegative(double value) {
			if (!Double.isFinite(value) || value < 0) {
				throw new IllegalArgumentException("Drawer dimensions cannot be negative or non-finite");
			}

			return value;
		}

		/**
		 * Sets usable interior width for storage without a frame; ignored when a frame derives the interior.
		 * @param width positive finite width in pixels; defaults to 16
		 * @return this builder
		 */
		public Builder interiorWidthPixels(double width) {
			this.width = width;
			return this;
		}

		/**
		 * Sets usable interior depth for storage without a frame.
		 * @param depth positive finite depth in pixels; defaults to 16
		 * @return this builder
		 */
		public Builder interiorDepthPixels(double depth) {
			this.depth = depth;
			return this;
		}

		/**
		 * Sets usable interior height for storage without a frame.
		 * @param height positive finite height in pixels; defaults to 16
		 * @return this builder
		 */
		public Builder interiorHeightPixels(double height) {
			this.height = height;
			return this;
		}

		/**
		 * Positions the explicit interior above the block bottom.
		 * @param bottom finite height in pixels; defaults to zero
		 * @return this builder
		 */
		public Builder interiorBottomPixels(double bottom) {
			this.bottom = bottom;
			return this;
		}

		/**
		 * Positions the explicit interior horizontally.
		 * @param centre finite X centre in model pixels; defaults to 8
		 * @return this builder
		 */
		public Builder interiorCentreXPixels(double centre) {
			this.centreX = centre;
			return this;
		}

		/** Position of the closed front measured from the back of the block, facing south. */
		public Builder interiorFrontPixels(double front) {
			this.front = front;
			return this;
		}

		/**
		 * Sets default drawer opening distance; otherwise a quarter of usable interior depth is used.
		 * @param travel finite non-negative distance in pixels
		 * @return this builder
		 */
		public Builder drawerTravelPixels(double travel) {
			this.travel = travel;
			return this;
		}

		/**
		 * Supplies a custom placement surface independently of a frame.
		 * @param surface placement definition, or null for none; cannot be combined with topSurface
		 * @return this builder
		 */
		public Builder surface(SurfaceDefinition surface) {
			this.surface = surface;
			return this;
		}

		/**
		 * Adds a drawer in top-to-bottom order. Frame-based storage infers omitted front dimensions.
		 * @param drawer non-null definition with a key unique within this storage
		 * @return this builder
		 */
		public Builder drawer(DrawerDefinition drawer) {
			this.drawers.add(Objects.requireNonNull(drawer));
			return this;
		}

		/**
		 * Resolves the interior and drawer layout and verifies that each drawer fits.
		 * @return an immutable storage definition
		 * @throws IllegalArgumentException if geometry is invalid, drawer keys repeat, drawers do not fit, or frame-dependent options are used without a frame
		 */
		public StorageDefinition build() {
			if (this.frame == null && (this.topSurfaceKey != null || !Double.isNaN(this.topClearance)
					|| !Double.isNaN(this.drawerDepth) || this.frontProjection != 0)) {
				throw new IllegalArgumentException("Frame-derived surfaces and drawer dimensions need a frame");
			}
			if (this.topSurfaceKey != null && this.surface != null) {
				throw new IllegalArgumentException("Choose a frame top surface or a custom surface, not both");
			}

			if (!Double.isFinite(this.width) || this.width <= 0 || !Double.isFinite(this.depth) || this.depth <= 0
					|| !Double.isFinite(this.height) || this.height <= 0 || !Double.isFinite(this.bottom)
					|| !Double.isFinite(this.centreX) || !(Double.isNaN(this.front) || Double.isFinite(this.front))
					|| !(Double.isNaN(this.travel) || Double.isFinite(this.travel) && this.travel >= 0)) {
				throw new IllegalArgumentException("Storage interior dimensions must be positive finite pixel values; drawer travel cannot be negative");
			}

			return new StorageDefinition(this);
		}
	}
}
