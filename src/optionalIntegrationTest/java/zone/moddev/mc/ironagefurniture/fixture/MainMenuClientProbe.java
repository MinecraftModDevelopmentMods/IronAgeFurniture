package zone.moddev.mc.ironagefurniture.fixture;

import org.apache.logging.log4j.LogManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Wait for the game loop to take over from Forge's splash screen before closing the test client. */
@Mod.EventBusSubscriber(Side.CLIENT)
public final class MainMenuClientProbe {
	private static int menuTicks;

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent event) {
		if (!Boolean.getBoolean("iaf.probe.mainMenuClient") || event.phase != TickEvent.Phase.END) return;

		Minecraft client = Minecraft.getMinecraft();
		if (client.currentScreen instanceof GuiMainMenu && ++menuTicks == 10) {
			LogManager.getLogger().info("IAF MAIN MENU READY");
			client.shutdown();
		}
	}
}
