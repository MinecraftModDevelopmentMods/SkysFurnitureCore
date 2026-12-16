package fixture.furniture;

import org.apache.logging.log4j.LogManager;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

@Mod(modid = "coresecondstyle", version = "1", dependencies = "required-after:skysfurniturecore;required-after:corefirststyle")
public final class SecondStyleExample {

	private FurnitureFamilyExample furniture;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		this.furniture = new FurnitureFamilyExample("coresecondstyle", 0.875D, 18);
	}

	@Mod.EventHandler
	public void start(FMLServerStartingEvent event) {
		FurnitureFamilyExample.verify(event.getServer(), FirstStyleExample.furniture, this.furniture);
		LogManager.getLogger().info("SKYS FURNITURE CORE TWO CONTENT MODS PROBE PASSED");
	}
}
