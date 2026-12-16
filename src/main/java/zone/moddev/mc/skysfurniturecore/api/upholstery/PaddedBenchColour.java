package zone.moddev.mc.skysfurniturecore.api.upholstery;

/**
 * Stable colour contract for legacy padded-bench items and tile entities.
 *
 * <p>Metadata zero intentionally remains red so items created by older
 * IronAgeFurniture builds keep their appearance.</p>
 */
public enum PaddedBenchColour {
	/**
	 * Red upholstery: furniture item metadata 0, vanilla carpet metadata 14.
	 */
	RED(0, 14, "red", "red"),

	/**
	 * Orange upholstery: furniture item metadata 1, vanilla carpet metadata 1.
	 */
	ORANGE(1, 1, "orange", "orange"),

	/**
	 * Magenta upholstery: furniture item metadata 2, vanilla carpet metadata 2.
	 */
	MAGENTA(2, 2, "magenta", "magenta"),

	/**
	 * Light blue upholstery: furniture item metadata 3, vanilla carpet metadata 3.
	 */
	LIGHT_BLUE(3, 3, "light_blue", "light_blue"),

	/**
	 * Yellow upholstery: furniture item metadata 4, vanilla carpet metadata 4.
	 */
	YELLOW(4, 4, "yellow", "yellow"),

	/**
	 * Lime upholstery: furniture item metadata 5, vanilla carpet metadata 5.
	 */
	LIME(5, 5, "lime", "lime"),

	/**
	 * Pink upholstery: furniture item metadata 6, vanilla carpet metadata 6.
	 */
	PINK(6, 6, "pink", "pink"),

	/**
	 * Gray upholstery: furniture item metadata 7, vanilla carpet metadata 7.
	 */
	GRAY(7, 7, "gray", "gray"),

	/**
	 * Light gray upholstery: furniture item metadata 8, vanilla carpet metadata 8.
	 */
	LIGHT_GRAY(8, 8, "light_gray", "silver"),

	/**
	 * Cyan upholstery: furniture item metadata 9, vanilla carpet metadata 9.
	 */
	CYAN(9, 9, "cyan", "cyan"),

	/**
	 * Purple upholstery: furniture item metadata 10, vanilla carpet metadata 10.
	 */
	PURPLE(10, 10, "purple", "purple"),

	/**
	 * Blue upholstery: furniture item metadata 11, vanilla carpet metadata 11.
	 */
	BLUE(11, 11, "blue", "blue"),

	/**
	 * Brown upholstery: furniture item metadata 12, vanilla carpet metadata 12.
	 */
	BROWN(12, 12, "brown", "brown"),

	/**
	 * Green upholstery: furniture item metadata 13, vanilla carpet metadata 13.
	 */
	GREEN(13, 13, "green", "green"),

	/**
	 * White upholstery: furniture item metadata 14, vanilla carpet metadata 0.
	 */
	WHITE(14, 0, "white", "white"),

	/**
	 * Black upholstery: furniture item metadata 15, vanilla carpet metadata 15.
	 */
	BLACK(15, 15, "black", "black");

	private static final PaddedBenchColour[] BY_ITEM_METADATA = new PaddedBenchColour[16];
	private static final PaddedBenchColour[] BY_CARPET_METADATA = new PaddedBenchColour[16];
	private static final PaddedBenchColour[] CREATIVE_ORDER = {
			WHITE, ORANGE, MAGENTA, LIGHT_BLUE, YELLOW, LIME, PINK, GRAY,
			LIGHT_GRAY, CYAN, PURPLE, BLUE, BROWN, GREEN, RED, BLACK
	};

	static {
		for (PaddedBenchColour colour : values()) {
			BY_ITEM_METADATA[colour.itemMetadata] = colour;
			BY_CARPET_METADATA[colour.carpetMetadata] = colour;
		}
	}

	private final int itemMetadata;
	private final int carpetMetadata;
	private final String serializedName;
	private final String legacyTextureName;

	PaddedBenchColour(int itemMetadata, int carpetMetadata, String serializedName,
			String legacyTextureName) {
		this.itemMetadata = itemMetadata;
		this.carpetMetadata = carpetMetadata;
		this.serializedName = serializedName;
		this.legacyTextureName = legacyTextureName;
	}

	/**
	 * @return stable furniture-item damage value; zero denotes legacy red rather than vanilla white
	 */
	public int getItemMetadata() {
		return this.itemMetadata;
	}

	/**
	 * @return corresponding vanilla carpet metadata used by crafting and recolouring
	 */
	public int getCarpetMetadata() {
		return this.carpetMetadata;
	}

	/**
	 * @return stable lower-case colour name stored in model and tile data
	 */
	public String getSerializedName() {
		return this.serializedName;
	}

	/**
	 * @return vanilla wool texture suffix, including {@code silver} for light grey
	 */
	public String getLegacyTextureName() {
		return this.legacyTextureName;
	}

	/**
	 * Decodes the furniture-specific item palette.
	 * @param metadata item damage value
	 * @return matching colour, or RED for an out-of-range value
	 */
	public static PaddedBenchColour byItemMetadata(int metadata) {
		return metadata >= 0 && metadata < BY_ITEM_METADATA.length
				? BY_ITEM_METADATA[metadata] : RED;
	}

	/**
	 * Converts a vanilla carpet colour into the furniture palette.
	 * @param metadata carpet metadata value
	 * @return matching colour, or RED for an out-of-range value
	 */
	public static PaddedBenchColour byCarpetMetadata(int metadata) {
		return metadata >= 0 && metadata < BY_CARPET_METADATA.length
				? BY_CARPET_METADATA[metadata] : RED;
	}

	/**
	 * Resolves a serialised colour name without case sensitivity.
	 * @param name colour name, which may be null
	 * @return matching colour, or RED when unknown
	 */
	public static PaddedBenchColour byName(String name) {
		if (name != null) {
			for (PaddedBenchColour colour : values()) {
				if (colour.serializedName.equalsIgnoreCase(name)) {
					return colour;
				}
			}
		}
		return RED;
	}

	/**
	 * @return a defensive copy of the colours in vanilla creative-inventory order
	 */
	public static PaddedBenchColour[] creativeOrder() {
		return CREATIVE_ORDER.clone();
	}
}
