package zone.moddev.mc.skysfurniturecore.api.appearance;

import static org.junit.Assert.*;

import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageCellDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageLayoutDefinition;

import net.minecraft.util.ResourceLocation;

public class FurnitureAppearanceTest {

	@Test
	public void namedMaterialsShareDefaultsWithoutKeepingMutableBuilderState() {
		FurnitureAppearance.Builder builder = FurnitureAppearance.builder()
			.woodTexture("minecraft:blocks/planks_oak")
			.frameTexture("minecraft:blocks/log_oak")
			.handleTexture("minecraft:blocks/iron_block");
		FurnitureAppearance appearance = builder.build();
		builder.frameTexture("minecraft:blocks/planks_birch").feetTexture("minecraft:blocks/stone").build();

		assertEquals("minecraft:blocks/planks_oak", appearance.getTexture(Part.WOOD));
		assertEquals("minecraft:blocks/log_oak", appearance.getTexture(Part.FRAME));
		assertEquals(appearance.getTexture(Part.FRAME), appearance.getTexture(Part.FEET));
		assertEquals(new ResourceLocation("minecraft:blocks/iron_block"), appearance.getSprite(Part.HANDLE));
		assertSame(appearance.getSprite(Part.HANDLE), appearance.getSprite(Part.HANDLE));
	}

	@Test
	public void modelSlotsStayUnresolvedForWoodVariantBinding() {
		FurnitureAppearance appearance = FurnitureAppearance.builder()
			.woodTexture("#planks").feetTexture("#log").handleTexture("#log").build();

		assertEquals("#planks", appearance.getTexture(Part.FRAME));
		assertEquals("#log", appearance.getTexture(Part.FEET));
		assertEquals("#log", appearance.getTexture(Part.HANDLE));
	}

	@Test(expected = IllegalStateException.class)
	public void dynamicLayoutsRejectUnboundModelSlotsBeforeRendering() {
		StorageLayoutDefinition.builder()
			.appearance(FurnitureAppearance.builder().woodTexture("#planks").build())
			.row("drawer").heightBlocks(1)
			.cell(StorageCellDefinition.drawer("drawer").row("drawer").build()).build();
	}

	@Test(expected = IllegalArgumentException.class)
	public void malformedTextureNamesAreRejected() {
		FurnitureAppearance.builder().woodTexture("minecraft:blocks/oak planks");
	}
}
