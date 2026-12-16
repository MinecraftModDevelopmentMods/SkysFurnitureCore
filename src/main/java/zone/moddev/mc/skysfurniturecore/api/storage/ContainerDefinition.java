package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** One inventory compartment, its case and optional top. No furniture design or capacity is imposed. */
public final class ContainerDefinition {

	private final int rows;
	private final int columns;
	private final String title;
	private final String pairedTitle;
	private final AxisAlignedBB access;
	private final AxisAlignedBB body;
	private final SurfaceDefinition surface;
	private final FurnitureAppearance appearance;
	private final boolean horizontalPairs;
	private final boolean verticalPairs;
	private final LabelDefinition label;

	private ContainerDefinition(Builder builder) {
		this.rows = builder.rows;
		this.columns = builder.columns;
		this.title = builder.title;
		this.pairedTitle = builder.pairedTitle == null ? builder.title : builder.pairedTitle;
		double centreZ = Double.isNaN(builder.centreZ) ? builder.depth / 2 : builder.centreZ;
		this.body = FurnitureBounds.builder().widthPixels(builder.width).depthPixels(builder.depth)
			.heightPixels(builder.height).centreZPixels(centreZ).build();
		this.access = FurnitureBounds.builder().widthPixels(builder.width).depthPixels(builder.depth)
			.heightPixels(Double.isNaN(builder.accessHeight) ? builder.height : builder.accessHeight)
			.bottomPixels(builder.accessBottom).centreZPixels(centreZ).build();
		this.surface = !builder.top ? null : SurfaceDefinition.builder("top")
			.topWidthPixels(builder.width).topDepthPixels(builder.depth).heightPixels(builder.height)
			.offsetZPixels(centreZ - 8).build();
		this.appearance = builder.appearance;
		this.horizontalPairs = builder.horizontalPairs;
		this.verticalPairs = builder.verticalPairs;
		this.label = builder.label;
	}

	/**
	 * Starts a nine-slot compartment with a full-block body and no display surface or pairing.
	 * @param titleKey content mod's container title translation key
	 * @return a new container builder
	 */
	public static Builder builder(String titleKey) { return new Builder(titleKey); }
	/**
	 * @return number of inventory rows in this block
	 */
	public int getRows() { return this.rows; }
	/**
	 * @return slots per inventory row
	 */
	public int getColumns() { return this.columns; }
	/**
	 * @return this block's inventory capacity, before pairing
	 */
	public int getSlots() { return this.rows * this.columns; }
	/**
	 * @return the container title translation key for a single compartment
	 */
	public String getTitle() { return this.title; }
	/**
	 * @return the paired container title key, falling back to the single-compartment title
	 */
	public String getPairedTitle() { return this.pairedTitle; }
	/**
	 * @return the unrotated region used to access storage, in block units
	 */
	public AxisAlignedBB getAccessBounds() { return this.access; }
	/**
	 * @return the unrotated body box in block units
	 */
	public AxisAlignedBB getBody() { return this.body; }
	/**
	 * @return the optional top placement surface, or null when surfaceAtTop was not requested
	 */
	public SurfaceDefinition getSurface() { return this.surface; }
	/**
	 * @return optional content-owned materials, or null if the model supplies them independently
	 */
	public FurnitureAppearance getAppearance() { return this.appearance; }
	/**
	 * @return whether matching adjacent blocks may form a horizontal inventory pair
	 */
	public boolean pairsHorizontally() { return this.horizontalPairs; }
	/**
	 * @return whether matching blocks above or below may form a vertical inventory pair
	 */
	public boolean pairsVertically() { return this.verticalPairs; }
	/**
	 * @return the position and scale of the furniture's front label
	 */
	public LabelDefinition getLabel() { return this.label; }

	/**
	 * Configures one inventory, its body, access region, optional surface and permitted joins.
	 */
	public static final class Builder {
		private final String title;
		private String pairedTitle;
		private int rows = 1;
		private int columns = 9;
		private double width = 16;
		private double depth = 16;
		private double height = 16;
		private double centreZ = Double.NaN;
		private double accessBottom;
		private double accessHeight = Double.NaN;
		private boolean top;
		private boolean horizontalPairs;
		private boolean verticalPairs;
		private FurnitureAppearance appearance;
		private LabelDefinition label = LabelDefinition.builder().build();
		/**
		 * Sets the front-label position and scale.
		 * @param label non-null label definition
		 * @return this builder
		 */
		public Builder label(LabelDefinition label) { this.label = Objects.requireNonNull(label); return this; }

		private Builder(String title) { this.title = Objects.requireNonNull(title); }
		/**
		 * Sets inventory rows; defaults to one. Capacity and pairing limits are checked by build().
		 * @param rows number of rows
		 * @return this builder
		 */
		public Builder inventoryRows(int rows) { this.rows = rows; return this; }
		/**
		 * Sets slots per row; defaults to nine.
		 * @param columns column count from 1 to 9, validated by build()
		 * @return this builder
		 */
		public Builder inventoryColumns(int columns) { this.columns = columns; return this; }
		/**
		 * Sets body and access width; defaults to 16 pixels.
		 * @param width positive finite model-pixel width
		 * @return this builder
		 */
		public Builder widthPixels(double width) { this.width = width; return this; }
		/**
		 * Sets body and access depth; defaults to 16 pixels.
		 * @param depth positive finite model-pixel depth
		 * @return this builder
		 */
		public Builder depthPixels(double depth) { this.depth = depth; return this; }
		/**
		 * Sets body height and the optional top surface; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double height) { this.height = height; return this; }
		/**
		 * Positions the body and access region along Z. Without an override, the back edge is at Z zero.
		 * @param centre finite centre coordinate in pixels
		 * @return this builder
		 */
		public Builder centreZPixels(double centre) { this.centreZ = centre; return this; }
		/**
		 * Sets the storage access region's lower edge; defaults to the block bottom.
		 * @param bottom lower edge in model pixels
		 * @return this builder
		 */
		public Builder accessBottomPixels(double bottom) { this.accessBottom = bottom; return this; }
		/**
		 * Sets the access region's height independently of the body; otherwise the body height is used.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder accessHeightPixels(double height) { this.accessHeight = height; return this; }
		/**
		 * Overrides the title for a joined pair.
		 * @param title non-null translation key owned by the content mod
		 * @return this builder
		 */
		public Builder pairedTitleKey(String title) { this.pairedTitle = Objects.requireNonNull(title); return this; }
		/**
		 * Enables a placement surface derived from the body's width, depth, position and top height.
		 * @return this builder
		 */
		public Builder surfaceAtTop() { this.top = true; return this; }
		/**
		 * Allows matching horizontal neighbours to share a container view without merging their saved inventories.
		 * @return this builder
		 */
		public Builder pairHorizontally() { this.horizontalPairs = true; return this; }
		/**
		 * Allows matching vertical neighbours to share a container view without merging their saved inventories.
		 * @return this builder
		 */
		public Builder pairVertically() { this.verticalPairs = true; return this; }
		/**
		 * Supplies materials used by generated models or dynamic rendering.
		 * @param appearance non-null material definition
		 * @return this builder
		 */
		public Builder appearance(FurnitureAppearance appearance) { this.appearance = Objects.requireNonNull(appearance); return this; }

		/**
		 * Validates capacity and constructs the compartment geometry. Paired blocks are limited to 27 slots each for vanilla chest windows.
		 * @return the new compartment definition
		 * @throws IllegalArgumentException if capacity is outside 1–216 slots, columns exceed nine, or a paired block exceeds 27 slots
		 */
		public ContainerDefinition build() {
			if (this.rows < 1 || this.columns < 1 || this.columns > 9 || this.rows > 216 / this.columns
					|| (this.horizontalPairs || this.verticalPairs) && this.rows * this.columns > 27) {
				throw new IllegalArgumentException("Inventories need 1-216 slots; paired vanilla chest windows allow at most 27 per block");
			}
			return new ContainerDefinition(this);
		}
	}
}
