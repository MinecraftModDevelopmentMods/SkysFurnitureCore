package zone.moddev.mc.skysfurniturecore.api.item;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class FireResistantItemEntityTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void ordinaryFireDoesNotDamageTheDropOrMakeItGenerallyInvulnerable() {
		FireResistantItemEntity item = createItem();
		item.attackEntityFrom(DamageSource.inFire, 20);
		item.attackEntityFrom(DamageSource.onFire, 20);

		assertFalse(item.isDead);
		assertFalse(item.isEntityInvulnerable(DamageSource.generic));
	}

	@Test
	public void lavaAndOtherDamageStillDestroyTheItem() {
		FireResistantItemEntity item = createItem();
		item.attackEntityFrom(DamageSource.lava, 20);
		assertTrue(item.isDead);

		FireResistantItemEntity cactus = createItem();
		cactus.attackEntityFrom(DamageSource.cactus, 20);
		assertTrue(cactus.isDead);
	}

	private static FireResistantItemEntity createItem() {
		FireResistantItemEntity item = new FireResistantItemEntity(null);
		item.setEntityItemStack(new ItemStack(Items.STICK));
		return item;
	}
}
