package fixture.furniture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "corefirststyle", version = "1", dependencies = "required-after:skysfurniturecore")
public final class FirstStyleExample {

	static FurnitureFamilyExample furniture;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		furniture = new FurnitureFamilyExample("corefirststyle", 1.0D, 9);
	}
}
