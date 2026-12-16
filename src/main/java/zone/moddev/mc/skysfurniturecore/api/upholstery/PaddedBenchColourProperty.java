package zone.moddev.mc.skysfurniturecore.api.upholstery;

import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Unlisted render property for tile-backed color; it does not consume saved block metadata.
 */
public final class PaddedBenchColourProperty implements IUnlistedProperty<PaddedBenchColour> {

	/**
	 * Tile color supplied to the extended baked-model state.
	 */
	public static final PaddedBenchColourProperty COLOUR = new PaddedBenchColourProperty();

	private PaddedBenchColourProperty() {
	}

	@Override
	public String getName() {
		return "upholstery_colour";
	}

	@Override
	public boolean isValid(PaddedBenchColour value) {
		return value != null;
	}

	@Override
	public Class<PaddedBenchColour> getType() {
		return PaddedBenchColour.class;
	}

	@Override
	public String valueToString(PaddedBenchColour value) {
		return value == null ? PaddedBenchColour.RED.getSerializedName()
				: value.getSerializedName();
	}
}
