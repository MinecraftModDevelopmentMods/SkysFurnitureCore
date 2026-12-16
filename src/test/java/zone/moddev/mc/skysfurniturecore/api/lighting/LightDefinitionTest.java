package zone.moddev.mc.skysfurniturecore.api.lighting;

import static org.junit.Assert.*;
import org.junit.BeforeClass;
import org.junit.Test;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;

public class LightDefinitionTest {
	@BeforeClass public static void bootstrap() { Bootstrap.register(); }

	@Test public void sourceGuardDoesNotInventAnInsertionForAFilledLight() {
		LightDefinition filled = LightDefinition.builder()
			.sourceItems(stack -> LightDefinition.matches(stack, Blocks.TORCH)).build();
		assertTrue(filled.isSource(new ItemStack(Blocks.TORCH)));
		assertNull(filled.inserted(new ItemStack(Blocks.TORCH)));
		assertFalse(filled.isSource(new ItemStack(Blocks.STONE)));
		assertFalse(filled.isSource(new ItemStack(Blocks.TORCH, 0)));
		assertFalse(filled.isSource(null));
	}

	@Test public void lampOnlyAndDifferentClusterCapacityNeedNoGlobalCatalogue() {
		LightDefinition lamp = LightDefinition.builder().link(LightDefinition.Link.ITEM, () -> Blocks.GLASS).brightness(11).build();
		assertSame(Blocks.GLASS, lamp.get(LightDefinition.Link.ITEM));
		assertNull(lamp.get(LightDefinition.Link.WALL));
		assertEquals(11, lamp.getBrightness());

		LightDefinition cluster = LightDefinition.builder().capacity(6).contentCount(6)
			.insert(stack -> LightDefinition.matches(stack, Blocks.TORCH), () -> Blocks.LIT_REDSTONE_LAMP)
			.countVariants((count, lit) -> count == 6 && lit ? Blocks.LIT_REDSTONE_LAMP : Blocks.REDSTONE_LAMP).build();
		assertEquals(6, cluster.getCapacity());
		assertSame(Blocks.LIT_REDSTONE_LAMP, cluster.inserted(new ItemStack(Blocks.TORCH)));
		assertNull(cluster.inserted(new ItemStack(Blocks.STONE)));
		assertSame(Blocks.LIT_REDSTONE_LAMP, cluster.forCount(6, true));
	}

	@Test public void ignoringAnItemIsAnExplicitContentChoice() {
		LightDefinition sealed = LightDefinition.builder()
			.ignoreItems(stack -> LightDefinition.matches(stack, Blocks.ICE)).build();
		assertTrue(sealed.ignores(new ItemStack(Blocks.ICE)));
		assertFalse(sealed.ignores(new ItemStack(Blocks.ICE, 0)));
		assertFalse(sealed.ignores(null));
		assertFalse(LightDefinition.builder().build().ignores(new ItemStack(Blocks.ICE)));
	}
}
