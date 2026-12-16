package zone.moddev.mc.ironagefurniture.fixture;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.GsonBuilder;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightEffectPosition;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelfLayout;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Captures actual baked models and placement contracts on both sides of the refactor. No existing save is opened. */
@Mod.EventBusSubscriber(Side.CLIENT)
public final class SurfaceAttachmentClientProbe {

	private static boolean complete;

	private SurfaceAttachmentClientProbe() { }

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent event) throws Exception {
		String output = System.getProperty("iaf.probe.surfaceAttachmentClient");
		Minecraft client = Minecraft.getMinecraft();
		if (output == null || complete || event.phase != TickEvent.Phase.END || !(client.currentScreen instanceof GuiMainMenu)) return;
		complete = true;

		try {
			Map<String, Object> report = new TreeMap<>();
			int models = 0;
			for (Map.Entry<String, Block> entry : Ironagefurniture.BlockRegistry.entrySet()) {
				if (!entry.getKey().startsWith("table_low_") && !entry.getKey().startsWith("shelf_wall_")) continue;
				Block block = entry.getValue();
				MessageDigest digest = MessageDigest.getInstance("SHA-256");
				List<IBlockState> states = new ArrayList<>(block.getBlockState().getValidStates());
				states.sort(Comparator.comparing(Object::toString));
				for (IBlockState state : states) {
					digest.update(state.toString().getBytes(StandardCharsets.UTF_8));
					IBakedModel model = client.getBlockRendererDispatcher().getModelForState(state);
					require(model != client.getRenderItem().getItemModelMesher().getModelManager().getMissingModel(), "Missing model: " + state);
					for (int side = -1; side < 6; side++) {
						for (BakedQuad quad : model.getQuads(state, side < 0 ? null : EnumFacing.getFront(side), 0)) {
							require(!quad.getSprite().getIconName().contains("missingno"), "Missing texture: " + state);
							digest.update(quad.getSprite().getIconName().getBytes(StandardCharsets.UTF_8));
							digest.update((byte)quad.getTintIndex());
							ByteBuffer vertices = ByteBuffer.allocate(quad.getVertexData().length * 4);
							for (int value : quad.getVertexData()) vertices.putInt(value);
							digest.update(vertices.array());
						}
					}
					models++;
				}
				report.put("models:" + entry.getKey(), hex(digest.digest()));
			}
			report.put("modelCount", models);

			for (String name : new String[] {"light_metal_ironage_block_floor_glow_clear", "light_metal_ironage_block_floor_lava_clear",
				"light_metal_ironage_block_floor_red_clear", "light_metal_ironage_candle_floor"}) {
				ItemStack item = new ItemStack(Ironagefurniture.BlockRegistry.get(name));
				SurfaceContentRegistry.Descriptor descriptor = SurfaceContentRegistry.describe(item);
				List<double[]> placements = new ArrayList<>();
				for (int index = 0; index < descriptor.getShelfLayout().getCapacity(); index++) {
					ShelfLayout.Placement p = descriptor.getShelfLayout().place(index, descriptor);
					placements.add(new double[] {p.x, p.y, p.z, p.yaw, p.scale, p.scaleY,
						p.bounds.minX, p.bounds.minY, p.bounds.minZ, p.bounds.maxX, p.bounds.maxY, p.bounds.maxZ});
				}
				report.put("placements:" + name, placements);
				report.put("effects:" + name, hasEffect(item));
				AxisAlignedBB bounds = descriptor.getBounds(EnumFacing.NORTH);
				report.put("bounds:" + name, new double[] {bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ});
			}

			try {
				Class<?> effects = Class.forName("zone.moddev.mc.ironagefurniture.client.render.FurnitureSurfaceEffects");
				for (String field : new String[] {"CANDLE_WICK", "LAVA_SURFACE", "TABLE_WICK", "SHELF_WICK"}) {
					Vec3d point = ((LightEffectPosition)field(effects, field)).getOffset(EnumFacing.NORTH);
					report.put("point:" + field, new double[] {point.xCoord, point.yCoord, point.zCoord});
				}
			} catch (ClassNotFoundException baseline) {
				Class<?> effects = Class.forName("zone.moddev.mc.skysfurniturecore.client.particle.SurfaceDisplayEffects");
				double wick = (Double)field(effects, "CANDLE_WICK");
				report.put("point:CANDLE_WICK", new double[] {wick, (Double)field(effects, "CANDLE_FLAME_HEIGHT"), wick});
				report.put("point:LAVA_SURFACE", new double[] {0, (Double)field(effects, "LAMP_LAVA_HEIGHT"), 0});
				report.put("point:TABLE_WICK", new double[] {0, 15.7D / 16, .5D / 16});
				report.put("point:SHELF_WICK", new double[] {0, 19.7D / 16, .5D / 16});
			}
			Files.write(Paths.get(output), new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes(StandardCharsets.UTF_8));
			org.apache.logging.log4j.LogManager.getLogger().info("IAF SURFACE ATTACHMENT CLIENT PASSED: {} baked states", models);
		} finally {
			client.shutdown();
		}
	}

	private static boolean hasEffect(ItemStack item) throws Exception {
		try {
			return (Boolean)Class.forName("zone.moddev.mc.skysfurniturecore.client.particle.SurfaceEffectRegistry")
				.getMethod("hasEffect", ItemStack.class).invoke(null, item);
		} catch (ClassNotFoundException baseline) {
			Class<?> attachments = Class.forName("zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachments");
			Object kind = attachments.getMethod("find", ItemStack.class).invoke(null, item);
			java.lang.reflect.Method method = Class.forName("zone.moddev.mc.skysfurniturecore.client.particle.SurfaceDisplayEffects")
				.getDeclaredMethod("hasLightEffects", kind.getClass());
			method.setAccessible(true);
			return (Boolean)method.invoke(null, kind);
		}
	}

	private static Object field(Class<?> owner, String name) throws Exception {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static String hex(byte[] bytes) {
		StringBuilder text = new StringBuilder();
		for (byte value : bytes) text.append(String.format("%02x", value & 255));
		return text.toString();
	}

	private static void require(boolean condition, String message) {
		if (!condition) throw new IllegalStateException(message);
	}
}
