package zone.moddev.mc.ironagefurniture.fixture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Future;

import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;

import zone.moddev.mc.skysfurniturecore.api.block.TableBlock;
import zone.moddev.mc.skysfurniturecore.api.block.WallShelfBlock;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSetting;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceSettingHost;
import zone.moddev.mc.skysfurniturecore.api.surface.VanillaShelfDisplay;
import zone.moddev.mc.skysfurniturecore.api.surface.MaterialShelfDisplay;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceDisplayRenderHelper;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceRenderContext;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceRenderRegistry;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.UniversalBucket;

/** Exercises the common surface dispatch and a disposable bucket gallery, separately from shelf arrangements. */
@Mod.EventBusSubscriber(Side.CLIENT)
public final class KnownSurfaceItemsClientProbe {

	private static final Item[] BUCKETS = {Items.BUCKET, Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.MILK_BUCKET};
	private static boolean started;
	private static int ticks;
	private static int stage;
	private static int cases;
	private static int storageRecipeCases;
	private static BlockPos origin;
	private static Future<?> pending;

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent event) throws Exception {
		if (!Boolean.getBoolean("iaf.probe.knownSurfaceItems") || event.phase != TickEvent.Phase.END) return;
		Minecraft client = Minecraft.getMinecraft();
		client.gameSettings.pauseOnLostFocus = false;
		if (!started && client.currentScreen instanceof GuiMainMenu) {
			started = true;
			client.gameSettings.difficulty = EnumDifficulty.PEACEFUL;
			client.launchIntegratedServer("known-surface-world", "Known surface items",
				new WorldSettings(44, GameType.CREATIVE, false, false, WorldType.FLAT));
			return;
		}
		if (client.world == null || client.player == null || ++ticks < 40) return;

		try {
			if (stage == 0) {
				origin = client.player.getPosition().add(3, 0, 3);
				cases = verify(client);
				pending = client.getIntegratedServer().addScheduledTask(() -> {
					World world = client.getIntegratedServer().worldServerForDimension(0);
					if (Boolean.getBoolean("iaf.probe.furnitureRecipes")) {
						for (String wood : new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"}) {
							Phase5StorageProbe.recipes((net.minecraft.world.WorldServer)world, wood);
						}
						LogManager.getLogger().info("IAF FURNITURE RECIPES PASSED: six vanilla woods, matching half-depth drawer conversion and removed plank recipe");
					}
					if (Boolean.getBoolean("iaf.probe.drawerSneakPlacement")) {
						DrawerUnitProbe.verifySneakPlacement((net.minecraft.world.WorldServer)world,
							net.minecraftforge.common.util.FakePlayerFactory.getMinecraft((net.minecraft.world.WorldServer)world), origin.east(20));
					}
					if (Boolean.getBoolean("iaf.probe.storageRecipes")) storageRecipeCases = StorageRecipeProbe.verify(world);
					for (int row = 0; row < Phase5BottleProbe.HOSTS.length; row++) {
						for (int column = 0; column < BUCKETS.length; column++) {
							place(world, origin.add(column * 2, 0, row * 2), Phase5BottleProbe.HOSTS[row], new ItemStack(BUCKETS[column]), EnumFacing.NORTH);
						}
					}
					world.setWorldTime(6000);
					if (Boolean.getBoolean("iaf.probe.storageRecipes")) {
						StorageRecipeProbe.openWorkbench(client.getIntegratedServer().getPlayerList()
							.getPlayerByUUID(client.player.getUniqueID()), origin.add(0, 0, -2));
					}
				});
				stage = 1;
				ticks = 0;
			} else if (stage == 1 && pending.isDone()) {
				pending.get();
				if (Boolean.getBoolean("iaf.probe.storageRecipes")) {
					stage = 4;
					ticks = 0;
					return;
				}
				client.player.capabilities.isFlying = true;
				client.player.sendPlayerAbilities();
				client.player.setPositionAndRotation(origin.getX() + 3.5, origin.getY() + 4.5,
					origin.getZ() - 6, 0, 27);
				client.player.rotationYawHead = 0;
				client.gameSettings.hideGUI = true;
				stage = 2;
				ticks = 0;
			} else if (stage == 2 && ticks > 60) {
				VanillaFoodClientProbe.screenshot(client, "known-surface-buckets.png");
				Files.write(Paths.get("surface-bounds-pass.properties"),
					("status=PASS\nknownSurfaceItems=" + cases + "\n").getBytes(StandardCharsets.UTF_8));
				LogManager.getLogger().info("IAF KNOWN SURFACE ITEMS PASSED: {} dispatch, volume, facing and saved-item checks", cases);
				stage = 3;
				client.shutdown();
			} else if (stage == 4 && ticks > 60) {
				require(client.currentScreen instanceof GuiCrafting, "Crafting-table screen did not open");
				ItemStack result = ((GuiCrafting)client.currentScreen).inventorySlots.getSlot(0).getStack();
				require(result != null && result.getItem() == Item.getByNameOrId("ironagefurniture:cabinet_wood_ironage_oak"),
					"Cabinet output did not reach the crafting-table screen");
				VanillaFoodClientProbe.screenshot(client, "cabinet-crafting.png");
				Files.write(Paths.get("surface-bounds-pass.properties"),
					("status=PASS\nstorageRecipes=" + storageRecipeCases + "\ncraftingScreen=PASS\n").getBytes(StandardCharsets.UTF_8));
				LogManager.getLogger().info("IAF CABINET CRAFTING SCREEN PASSED");
				stage = 3;
				client.shutdown();
			}
		} catch (Throwable failure) {
			client.shutdown();
			throw failure;
		}
	}

	private static int verify(Minecraft client) {
		Map<VanillaShelfDisplay, ItemStack> samples = new EnumMap<>(VanillaShelfDisplay.class);
		Map<MaterialShelfDisplay, ItemStack> materials = new EnumMap<>(MaterialShelfDisplay.class);
		for (Item item : Item.REGISTRY) {
			for (int metadata = 0; metadata < 16; metadata++) {
				ItemStack stack = new ItemStack(item, 1, metadata);
				VanillaShelfDisplay display = VanillaShelfDisplay.find(stack);
				if (display != null) samples.putIfAbsent(display, stack);
				MaterialShelfDisplay material = MaterialShelfDisplay.find(stack);
				if (material != null) materials.putIfAbsent(material, stack);
				SurfaceRenderRegistry.Renderer addon = SurfaceRenderRegistry.get(stack);
				if (addon != null) require(SurfaceRenderer.getRenderer(stack) == addon, "Shared fallback replaced an explicit renderer");
			}
		}
		require(samples.size() == VanillaShelfDisplay.values().length, "A known vanilla presentation has no audit sample");
		int cases = 0;
		for (ItemStack stack : samples.values()) {
			verifyRender(client, stack);
			cases++;
		}
		for (ItemStack stack : materials.values()) {
			verifyRender(client, stack);
			cases++;
		}
		for (Fluid fluid : FluidRegistry.getBucketFluids()) {
			if (MaterialShelfDisplay.isMaterialFluid(fluid)) {
				verifyRender(client, UniversalBucket.getFilledBucket(ForgeModContainer.getInstance().universalBucket, fluid));
				cases++;
			}
		}
		LogManager.getLogger().info("KNOWN SURFACE ROUTES: {} vanilla presets, {} loaded material presentations", samples.size(), materials.size());
		for (String hostId : Phase5BottleProbe.HOSTS) {
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				for (Item item : BUCKETS) {
					ItemStack exact = new ItemStack(item).setStackDisplayName("Bucket provenance");
					exact.getTagCompound().setInteger("Proof", 73);
					SurfaceSettingHost host = place(client.world, origin, hostId, exact, facing);
					AxisAlignedBB bounds = SurfaceDisplayRenderHelper.getItemBounds(host.getSurfaceSetting(), SurfaceSetting.Slot.CENTER);
					require(Math.abs(bounds.maxY - bounds.minY - .4) < .000001, "Bucket has flat or oversized bounds: " + hostId);
					AxisAlignedBB expected = SurfaceContentRegistry.describe(exact).getBounds(facing).offset(.5, 0, .5);
					require(bounds.equals(expected), "Client and server selection shapes differ");
					TileEntity tile = client.world.getTileEntity(origin);
					TileEntity restored = TileEntity.create(client.world, tile.writeToNBT(new NBTTagCompound()));
					require(restored instanceof SurfaceSettingHost && ItemStack.areItemStacksEqual(exact,
						((SurfaceSettingHost)restored).getSurfaceSetting().getItem(SurfaceSetting.Slot.CENTER)), "Host lost bucket NBT");
					cases++;
				}
			}
		}
		return cases;
	}

	private static void verifyRender(Minecraft client, ItemStack stack) {
		require(SurfaceRenderer.getRenderer(stack) != null, "Known item falls back to its sprite: " + stack);
		while (GL11.glGetError() != GL11.GL_NO_ERROR) { }
		SurfaceDisplayRenderHelper.renderSurfaceItem(stack,
			new SurfaceRenderContext(0, 0, 0, .5, .04, .5, 0, 0, client.player.getPosition(), 0));
		require(GL11.glGetError() == GL11.GL_NO_ERROR, "Known model produced an OpenGL error: " + stack);
	}

	private static SurfaceSettingHost place(World world, BlockPos pos, String id, ItemStack stack, EnumFacing facing) {
		world.setBlockToAir(pos.up());
		world.setBlockToAir(pos);
		world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 2);
		Block block = Block.getBlockFromName("ironagefurniture:" + id);
		IBlockState state = block.getDefaultState();
		if (state.getProperties().containsKey(BlockHorizontal.FACING)) state = state.withProperty(BlockHorizontal.FACING, facing);
		if (block instanceof TableBlock) state = state.withProperty(TableBlock.DATA, true);
		if (block instanceof WallShelfBlock) {
			world.setBlockState(pos.offset(facing.getOpposite()), Blocks.STONE.getDefaultState(), 2);
			state = state.withProperty(WallShelfBlock.DATA, true);
		}
		world.setBlockState(pos, state, 2);
		// Table placement clears unused DATA states before the fixture can supply its item.
		if (block instanceof TableBlock) {
			state = world.getBlockState(pos).withProperty(TableBlock.DATA, true);
			world.setBlockState(pos, state, 2);
		}
		SurfaceSettingHost host = (SurfaceSettingHost)world.getTileEntity(pos);
		require(host != null, "Missing display storage for " + id);
		host.getSurfaceSetting().setSingleItem(stack, facing);
		world.getTileEntity(pos).markDirty();
		world.notifyBlockUpdate(pos, state, state, 3);
		return host;
	}

	private static void require(boolean pass, String message) {
		if (!pass) throw new IllegalStateException(message);
	}
}
