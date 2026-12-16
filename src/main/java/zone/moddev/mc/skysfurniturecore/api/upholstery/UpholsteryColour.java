package zone.moddev.mc.skysfurniturecore.api.upholstery;

/** Metadata zero and missing legacy data are always red. */
public enum UpholsteryColour {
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

	private static final UpholsteryColour[] BY_ITEM = new UpholsteryColour[16];
	private static final UpholsteryColour[] BY_CARPET = new UpholsteryColour[16];
	private final int itemMetadata;
	private final int carpetMetadata;
	private final String name;
	private final String textureName;

	static {
		for (UpholsteryColour colour : values()) {
			BY_ITEM[colour.itemMetadata] = colour;
			BY_CARPET[colour.carpetMetadata] = colour;
		}
	}

	UpholsteryColour(int itemMetadata, int carpetMetadata, String name, String textureName) {
		this.itemMetadata = itemMetadata;
		this.carpetMetadata = carpetMetadata;
		this.name = name;
		this.textureName = textureName;
	}

	/**
	 * @return furniture-item damage value, using zero for legacy red
	 */
	public int getItemMetadata() { return itemMetadata; }
	/**
	 * @return corresponding vanilla carpet metadata value
	 */
	public int getCarpetMetadata() { return carpetMetadata; }
	/**
	 * @return stable lower-case name for tile and model data
	 */
	public String getSerializedName() { return name; }
	/**
	 * @return vanilla wool texture suffix, including {@code silver} for light grey
	 */
	public String getTextureName() { return textureName; }

	/**
	 * Decodes the furniture-specific item palette.
	 * @param metadata furniture item damage value
	 * @return matching colour, or RED for an out-of-range value
	 */
	public static UpholsteryColour byItemMetadata(int metadata) {
		return metadata >= 0 && metadata < BY_ITEM.length ? BY_ITEM[metadata] : RED;
	}

	/**
	 * Converts a vanilla carpet value to furniture upholstery.
	 * @param metadata carpet metadata value
	 * @return matching colour, or RED for an out-of-range value
	 */
	public static UpholsteryColour byCarpetMetadata(int metadata) {
		return metadata >= 0 && metadata < BY_CARPET.length ? BY_CARPET[metadata] : RED;
	}

	/**
	 * Looks up a serialised colour name without case sensitivity.
	 * @param name colour name, which may be null
	 * @return matching colour, or RED when unknown
	 */
	public static UpholsteryColour byName(String name) {
		for (UpholsteryColour colour : values()) {
			if (colour.name.equalsIgnoreCase(name)) return colour;
		}
		return RED;
	}
}
