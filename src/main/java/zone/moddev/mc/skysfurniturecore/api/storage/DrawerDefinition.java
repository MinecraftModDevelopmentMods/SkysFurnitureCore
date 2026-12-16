package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.Objects;

import net.minecraft.block.properties.PropertyBool;
import net.minecraft.util.math.AxisAlignedBB;

/** A named inventory and its local handle region. The host defines facing and geometry. */
public final class DrawerDefinition {
	final String key;
	final String title;
	final int slots;
	final AxisAlignedBB handle;
	final String inventoryTag;
	final String openTag;
	private final PropertyBool openProperty;
	private final double faceBottom;
	private final double faceHeight;
	private final double faceWidth;
	private final double faceCentreX;
	private final double depth;
	private final double travel;

	/**
	 * Defines a drawer with explicit access bounds and default save tags derived from its key.
	 * @param key stable lower-case drawer identity
	 * @param title drawer title translation key
	 * @param slots capacity in rows of nine, from 9 to 216
	 * @param handle unrotated access box in local block units
	 */
	public DrawerDefinition(String key, String title, int slots, AxisAlignedBB handle) {
		this(key, title, slots, handle, "Drawer:" + key, "Open:" + key);
	}

	/** Supply the historic tag names when adapting an existing drawer. */
	public DrawerDefinition(String key, String title, int slots, AxisAlignedBB handle, String inventoryTag, String openTag) {
		this(builder(key).titleKey(title).inventoryRows(slots / 9).interactionBounds(Objects.requireNonNull(handle))
			.savedItemsTag(inventoryTag).openStateTag(openTag).frontHeightPixels((handle.maxY - handle.minY) * 16)
			.frontBottomPixels(handle.minY * 16));
		if (slots < 9 || slots > 216 || slots % 9 != 0) {
			throw new IllegalArgumentException("Storage cells use 9 to 216 slots in rows of nine");
		}
	}

	private DrawerDefinition(Builder builder) {
		this.key = builder.key;
		this.title = builder.title == null ? builder.key : builder.title;
		this.slots = builder.rows * 9;
		this.handle = builder.handle;
		this.inventoryTag = builder.inventoryTag == null ? "Drawer:" + this.key : builder.inventoryTag;
		this.openTag = builder.openTag == null ? "Open:" + this.key : builder.openTag;
		this.openProperty = PropertyBool.create(this.key + "_open");
		this.faceBottom = builder.bottom;
		this.faceHeight = builder.height;
		this.faceWidth = builder.width;
		this.faceCentreX = builder.centreX;
		this.depth = builder.depth;
		this.travel = builder.travel;
	}

	/**
	 * Starts a drawer with one nine-slot row. Frame-based hosts infer its front dimensions and position unless overridden.
	 * @param key stable lower-case identity; also forms the open-property name and default save tags
	 * @return a new drawer builder
	 * @throws IllegalArgumentException if key contains characters other than lower-case letters, digits or underscores
	 */
	public static Builder builder(String key) {
		return new Builder(key);
	}

	/**
	 * @return the stable drawer identity used for lookup and its open-state property
	 */
	public String getKey() {
		return this.key;
	}

	/**
	 * @return the NBT list name used for this drawer's inventory
	 */
	public String getSavedItemsTag() {
		return this.inventoryTag;
	}

	/**
	 * @return the NBT boolean name used for this drawer's open state
	 */
	public String getOpenStateTag() {
		return this.openTag;
	}

	/**
	 * @return the drawer's title translation key, or its key when no title was supplied
	 */
	public String getTitle() {
		return this.title;
	}

	/**
	 * @return the drawer capacity in item slots
	 */
	public int getSlots() {
		return this.slots;
	}

	/**
	 * @return an explicit unrotated interaction box, or null when access bounds are derived from the drawer body
	 */
	public AxisAlignedBB getHandle() {
		return this.handle;
	}

	/**
	 * @return the boolean model property named {@code <key>_open}; Core manages its value
	 */
	public PropertyBool getOpenProperty() {
		return this.openProperty;
	}

	/** Unspecified values are resolved by a frame's vertical drawer layout. */
	double getFrontHeightPixels() {
		return this.faceHeight;
	}

	double getFrontBottomPixels() {
		return this.faceBottom;
	}

	/** Body width/depth and default front placement come from the host interior, not another box. */
	public AxisAlignedBB getBody(StorageDefinition storage) {
		AxisAlignedBB interior = storage.getInteriorBounds();
		double width = Double.isNaN(this.faceWidth) ? interior.maxX - interior.minX : this.faceWidth / 16;
		double centreX = Double.isNaN(this.faceCentreX) ? (interior.minX + interior.maxX) / 2 : this.faceCentreX / 16;
		double bottom = storage.getDrawerBottomPixels(this) / 16;
		double height = storage.getDrawerHeightPixels(this) / 16;
		double depth = Double.isNaN(this.depth) ? interior.maxZ - interior.minZ : this.depth / 16;

		if (!Double.isFinite(height) || height <= 0 || bottom < interior.minY - 0.000001D
				|| bottom + height > interior.maxY + 0.000001D || width <= 0 || depth <= 0
				|| centreX - width / 2 < interior.minX - 0.000001D || centreX + width / 2 > interior.maxX + 0.000001D
				|| depth > interior.maxZ - interior.minZ + 0.000001D) {
			throw new IllegalArgumentException("Drawer face must fit the declared storage interior: " + this.key);
		}

		return new AxisAlignedBB(centreX - width / 2, bottom, interior.maxZ - depth,
			centreX + width / 2, bottom + height, interior.maxZ);
	}

	/**
	 * Resolves the drawer's closed access box.
	 * @param storage host storage definition supplying inferred dimensions
	 * @return explicit access bounds if supplied, otherwise the drawer body, in block units
	 */
	public AxisAlignedBB getInteractionBounds(StorageDefinition storage) {
		return this.handle == null ? this.getBody(storage) : this.handle;
	}

	/**
	 * Resolves opening distance for this drawer.
	 * @param storage host supplying the default travel
	 * @return the drawer-specific or inherited opening distance in block units
	 */
	public double getTravel(StorageDefinition storage) {
		return Double.isNaN(this.travel) ? storage.getDrawerTravel() : this.travel / 16;
	}

	/**
	 * Defines a drawer's inventory and optional geometry overrides; omitted dimensions are inferred from the host frame.
	 */
	public static final class Builder {
		private final String key;
		private String title;
		private int rows = 1;
		private AxisAlignedBB handle;
		private String inventoryTag;
		private String openTag;
		private double bottom = Double.NaN;
		private double height = Double.NaN;
		private double width = Double.NaN;
		private double centreX = Double.NaN;
		private double depth = Double.NaN;
		private double travel = Double.NaN;

		private Builder(String key) {
			if (key == null || !key.matches("[a-z0-9_]+")) {
				throw new IllegalArgumentException("A drawer needs a stable lower-case key");
			}
			this.key = key;
		}

		/**
		 * Sets the title shown when this drawer is opened.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder titleKey(String title) {
			this.title = Objects.requireNonNull(title);
			return this;
		}

		/**
		 * Sets capacity in rows of nine slots; defaults to one.
		 * @param rows row count from 1 to 24
		 * @return this builder
		 * @throws IllegalArgumentException if rows is outside 1–24
		 */
		public Builder inventoryRows(int rows) {
			if (rows < 1 || rows > 24) throw new IllegalArgumentException("Storage inventory rows must be 1 to 24");
			this.rows = rows;
			return this;
		}

		/**
		 * Overrides the lower edge of the drawer front; otherwise the frame stacks drawers in registration order.
		 * @param bottom finite height above the block bottom in pixels
		 * @return this builder
		 */
		public Builder frontBottomPixels(double bottom) {
			this.bottom = finite(bottom);
			return this;
		}

		/**
		 * Overrides the front height; otherwise frame-based storage divides available height among unspecified drawers.
		 * @param height positive finite front height in pixels
		 * @return this builder
		 */
		public Builder frontHeightPixels(double height) {
			this.height = positive(height);
			return this;
		}

		/**
		 * Overrides the drawer width; otherwise it spans the host's usable interior.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder frontWidthPixels(double width) {
			this.width = positive(width);
			return this;
		}

		/**
		 * Offsets this drawer horizontally; otherwise it is centred in the host interior.
		 * @param centre finite X coordinate in model pixels
		 * @return this builder
		 */
		public Builder frontCentreXPixels(double centre) {
			this.centreX = finite(centre);
			return this;
		}

		/**
		 * Overrides drawer depth; otherwise it fills the host interior behind its front.
		 * @param depth positive finite depth in pixels
		 * @return this builder
		 */
		public Builder depthPixels(double depth) {
			this.depth = positive(depth);
			return this;
		}

		/**
		 * Overrides how far this drawer moves when open.
		 * @param travel finite non-negative distance in pixels
		 * @return this builder
		 */
		public Builder openingTravelPixels(double travel) {
			if (finite(travel) < 0) throw new IllegalArgumentException("Drawer travel cannot be negative");
			this.travel = travel;
			return this;
		}

		/** Advanced override for a legacy click region that differs from the visible drawer. */
		public Builder interactionBounds(AxisAlignedBB handle) {
			this.handle = Objects.requireNonNull(handle);
			return this;
		}

		/**
		 * Overrides the inventory NBT tag, for example when adapting a previously saved drawer.
		 * @param tag non-null inventory list name; defaults to {@code Drawer:<key>}
		 * @return this builder
		 */
		public Builder savedItemsTag(String tag) {
			this.inventoryTag = Objects.requireNonNull(tag);
			return this;
		}

		/**
		 * Overrides the open-state NBT tag.
		 * @param tag non-null boolean tag name; defaults to {@code Open:<key>}
		 * @return this builder
		 */
		public Builder openStateTag(String tag) {
			this.openTag = Objects.requireNonNull(tag);
			return this;
		}

		/**
		 * Creates a drawer definition; placement within the host is validated when the storage definition is built.
		 * @return the new drawer definition
		 */
		public DrawerDefinition build() {
			return new DrawerDefinition(this);
		}

		private static double finite(double value) {
			if (!Double.isFinite(value)) throw new IllegalArgumentException("Drawer dimensions must be finite pixel values");
			return value;
		}

		private static double positive(double value) {
			if (finite(value) <= 0) throw new IllegalArgumentException("Drawer dimensions must be positive");
			return value;
		}
	}
}
