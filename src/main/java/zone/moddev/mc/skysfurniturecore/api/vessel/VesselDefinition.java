package zone.moddev.mc.skysfurniturecore.api.vessel;

import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.display.BulkDisplayDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.LabelDefinition;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fluids.Fluid;

/** Fluid capacity, shape and optional operations chosen by a content mod, not by recipe registration. */
public final class VesselDefinition {

	private final int capacity;
	private final int emptyStackLimit;
	private final AxisAlignedBB body;
	private final String title;
	private final String bulkStorageTitle;
	private final boolean bulk;
	private final boolean processing;
	private final FurnitureAppearance appearance;
	private final LabelDefinition label;
	private final BulkDisplayDefinition bulkDisplay;

	private VesselDefinition(Builder builder) {
		this.capacity = builder.capacity;
		this.emptyStackLimit = builder.stackLimit;
		this.body = builder.body;
		this.title = builder.title;
		this.bulkStorageTitle = builder.bulkStorageTitle;
		this.bulk = builder.bulk;
		this.processing = builder.processing;
		this.appearance = builder.appearance;
		this.label = builder.label;
		this.bulkDisplay = builder.bulkDisplay;
	}

	/**
	 * Starts a fluid vessel with a full-block body, no bulk storage or item processing, and a stack limit of one. Capacity must be supplied.
	 * @return a new vessel builder
	 */
	public static Builder builder() { return new Builder(); }
	/**
	 * @return fluid capacity in millibuckets; one bucket is 1,000 mB
	 */
	public int getCapacity() { return this.capacity; }
	/**
	 * @return maximum item stack size for empty vessels
	 */
	public int getEmptyStackLimit() { return this.emptyStackLimit; }
	/**
	 * @return the unrotated vessel body in local block units
	 */
	public AxisAlignedBB getBody() { return this.body; }
	/**
	 * @return the fluid-screen title translation key
	 */
	public String getTitle() { return this.title; }
	/**
	 * @return the dry-goods screen title translation key
	 */
	public String getBulkStorageTitle() { return this.bulkStorageTitle; }
	/**
	 * @return whether eligible dry goods may replace the contents of an empty upright vessel
	 */
	public boolean allowsBulkStorage() { return this.bulk; }
	/**
	 * @return whether the vessel explicitly opts into solid ingredient/result slots for batch recipes
	 */
	public boolean allowsItemProcessing() { return this.processing; }
	/**
	 * @return optional content-owned materials, or null when rendering supplies its own
	 */
	public FurnitureAppearance getAppearance() { return this.appearance; }
	/**
	 * @return the vessel's front-label position and scale
	 */
	public LabelDefinition getLabel() { return this.label; }
	/**
	 * @return optional pile geometry for dry goods, or null when no custom bulk display was supplied
	 */
	public BulkDisplayDefinition getBulkDisplay() { return this.bulkDisplay; }

	/**
	 * Chooses vessel capacity and optional operations; registering a recipe does not enable bulk storage or solid processing.
	 */
	public static final class Builder {
		private int capacity;
		private int stackLimit = 1;
		private AxisAlignedBB body = new AxisAlignedBB(0, 0, 0, 1, 1, 1);
		private String title = "container.skysfurniturecore.barrel";
		private String bulkStorageTitle = "gui.skysfurniturecore.bulk_barrel.title";
		private boolean bulk;
		private boolean processing;
		private FurnitureAppearance appearance;
		private LabelDefinition label = LabelDefinition.builder().build();
		private BulkDisplayDefinition bulkDisplay;
		/**
		 * Supplies the display geometry for dry-goods contents.
		 * @param display non-null pile definition; this alone does not enable bulk storage
		 * @return this builder
		 */
		public Builder bulkDisplay(BulkDisplayDefinition display) { this.bulkDisplay = Objects.requireNonNull(display); return this; }
		/**
		 * Sets the front-label position and scale.
		 * @param label non-null label definition
		 * @return this builder
		 */
		public Builder label(LabelDefinition label) { this.label = Objects.requireNonNull(label); return this; }

		private Builder() { }
		/**
		 * Sets the required fluid capacity directly in millibuckets.
		 * @param capacity positive capacity in mB, checked by build()
		 * @return this builder
		 */
		public Builder fluidCapacityMb(int capacity) { this.capacity = capacity; return this; }
		/**
		 * Sets fluid capacity in whole buckets.
		 * @param buckets positive bucket count; multiplied by Forge's bucket volume
		 * @return this builder
		 * @throws ArithmeticException if the resulting millibucket capacity overflows an integer
		 */
		public Builder fluidCapacityBuckets(int buckets) { this.capacity = Math.multiplyExact(buckets, Fluid.BUCKET_VOLUME); return this; }
		/**
		 * Sets how many empty vessel items may share an inventory stack.
		 * @param limit item count from 1 to 64, checked by build(); defaults to one
		 * @return this builder
		 */
		public Builder emptyStackLimit(int limit) { this.stackLimit = limit; return this; }
		/**
		 * Overrides the vessel's full-block body shape.
		 * @param body non-null unrotated bounds in block units
		 * @return this builder
		 */
		public Builder body(AxisAlignedBB body) { this.body = Objects.requireNonNull(body); return this; }
		/**
		 * Sets the fluid-screen title.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder titleKey(String title) { this.title = Objects.requireNonNull(title); return this; }

		/**
		 * Sets the dry-goods screen title.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder bulkStorageTitleKey(String title) {
			this.bulkStorageTitle = Objects.requireNonNull(title);
			return this;
		}
		/**
		 * Allows registered dry goods in empty upright vessels; disabled by default.
		 * @return this builder
		 */
		public Builder allowBulkStorage() { this.bulk = true; return this; }
		/**
		 * Enables solid ingredient/result slots when a matching batch recipe exists; disabled by default.
		 * @return this builder
		 */
		public Builder allowItemProcessing() { this.processing = true; return this; }
		/**
		 * Supplies content-owned materials for models and rendering.
		 * @param appearance non-null material definition
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) { this.appearance = Objects.requireNonNull(appearance); return this; }

		/**
		 * Validates capacity and empty-item stacking before creating the vessel definition.
		 * @return the new vessel definition
		 * @throws IllegalArgumentException if capacity is not positive or the empty stack limit is outside 1–64
		 */
		public VesselDefinition build() {
			if (this.capacity <= 0 || this.stackLimit < 1 || this.stackLimit > 64) {
				throw new IllegalArgumentException("A vessel needs a positive fluid capacity and an item stack limit of 1-64");
			}
			return new VesselDefinition(this);
		}
	}
}
