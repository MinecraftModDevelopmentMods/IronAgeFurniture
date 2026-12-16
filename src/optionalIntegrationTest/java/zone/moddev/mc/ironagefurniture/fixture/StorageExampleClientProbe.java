package zone.moddev.mc.ironagefurniture.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import zone.moddev.mc.ironagefurniture.init.StorageExampleInitialiser;
import zone.moddev.mc.skysfurniturecore.api.block.GridStorageBlock;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerStorageCell;
import zone.moddev.mc.skysfurniturecore.api.storage.GridStorageTile;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageCellDefinition;
import zone.moddev.mc.skysfurniturecore.client.gui.GuiStorageCell;

import org.apache.logging.log4j.LogManager;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(Side.CLIENT)
public final class StorageExampleClientProbe {

	private static BlockPos origin;
	private static Future<?> prepared;
	private static int step;
	private static int ticks;
	private static boolean complete;
	private static final List<ContainerStorageCell> viewers = new ArrayList<>();

	private StorageExampleClientProbe() { }

	static boolean isComplete() { return complete; }

	static void start(Minecraft client, BlockPos pos) {
		origin = pos;
		client.playerController.setGameType(GameType.SURVIVAL);
		prepared = client.getIntegratedServer().addScheduledTask(() -> {
			EntityPlayerMP player = serverPlayer(client);
			WorldServer world = player.getServerWorld();
			for (BlockPos floor : BlockPos.getAllInBox(pos.add(-1, -1, -1), pos.add(6, -1, 6))) {
				world.setBlockState(floor, Blocks.GRASS.getDefaultState());
			}
			require(StorageExampleInitialiser.WARDROBE.placeStructure(world, pos, EnumFacing.SOUTH, player,
				new ItemStack(StorageExampleInitialiser.WARDROBE)), "Client fixture placement failed");
			GridStorageTile owner = (GridStorageTile)world.getTileEntity(pos);
			owner.getDrawer("wide_cupboard").setInventorySlotContents(0, StorageExampleProbe.sample("wide", 0));
			owner.getDrawer("wide_cupboard").setInventorySlotContents(107, StorageExampleProbe.sample("wide", 107));
			owner.getDrawer("tall_cupboard").setInventorySlotContents(53, StorageExampleProbe.sample("tall", 53));
			owner.getDrawer("upper_right").setInventorySlotContents(8, StorageExampleProbe.sample("drawer", 8));
			player.inventory.clear();
			player.interactionManager.setGameType(GameType.SURVIVAL);
			player.sendContainerToPlayer(player.inventoryContainer);
			player.setPositionAndUpdate(pos.getX() + 1.5, pos.getY(), pos.getZ() + 3);
		});
	}

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent event) throws Exception {
		if (origin == null || event.phase != TickEvent.Phase.END) return;
		Minecraft client = Minecraft.getMinecraft();
		client.guiAchievement.clearAchievements();
		try {
			require(++ticks < 400, "Storage example client stalled at step " + step);
			if (!prepared.isDone()) return;
			prepared.get();
			if (!(client.world.getTileEntity(origin) instanceof GridStorageTile) || client.player.getHeldItemMainhand() != null) return;
			GridStorageTile owner = (GridStorageTile)client.world.getTileEntity(origin);
			ContainerStorageCell menu = client.currentScreen instanceof GuiStorageCell
				? (ContainerStorageCell)client.player.openContainer : null;
			switch (step) {
			case 0:
				camera(client);
				if (ticks < 16) return;
				VanillaFoodClientProbe.screenshot(client, "storage-example-closed.png");
				click(client, 1.5, 2, true);
				break;
			case 1:
				if (menu == null || menu.getSlot(0).getStack() == null || !owner.isDrawerOpen("wide_cupboard")) return;
				require(menu.getStorageSize() == 108 && menu.getPageCount() == 2 && menu.inventorySlots.size() == 90
					&& ItemStack.areItemStacksEqual(StorageExampleProbe.sample("wide", 0), menu.getSlot(0).getStack()), "Wrong wide compartment UI");
				VanillaFoodClientProbe.screenshot(client, "storage-example-wide-page1.png");
				client.playerController.sendEnchantPacket(menu.windowId, 1);
				break;
			case 2:
				if (menu == null || menu.getPage() != 1 || menu.getSlot(53).getStack() == null) return;
				require(ItemStack.areItemStacksEqual(StorageExampleProbe.sample("wide", 107), menu.getSlot(53).getStack()), "Page two lost exact item data");
				VanillaFoodClientProbe.screenshot(client, "storage-example-wide-page2.png");
				client.playerController.windowClick(menu.windowId, 53, 0, ClickType.QUICK_MOVE, client.player);
				break;
			case 3:
				if (menu == null || menu.getSlot(53).getStack() != null) return;
				require(client.player.inventory.hasItemStack(StorageExampleProbe.sample("wide", 107)), "Page-two shift-click lost the item");
				client.player.closeScreen();
				break;
			case 4:
				if (client.currentScreen != null || owner.isDrawerOpen("wide_cupboard")) return;
				click(client, 2.5, 2, true);
				break;
			case 5:
				if (menu == null || menu.getSlot(53).getStack() == null || !owner.isDrawerOpen("tall_cupboard")) return;
				require(menu.getStorageSize() == 54 && menu.getPageCount() == 1
					&& ItemStack.areItemStacksEqual(StorageExampleProbe.sample("tall", 53), menu.getSlot(53).getStack()), "Wrong tall compartment UI");
				client.player.closeScreen();
				break;
			case 6:
				if (client.currentScreen != null || owner.isDrawerOpen("tall_cupboard")) return;
				click(client, 2.5, 0.75, false);
				break;
			case 7:
				if (menu == null || menu.getSlot(8).getStack() == null || !owner.isDrawerOpen("upper_right")) return;
				require(menu.getStorageSize() == 9 && menu.inventorySlots.size() == 45
					&& ItemStack.areItemStacksEqual(StorageExampleProbe.sample("drawer", 8), menu.getSlot(8).getStack()), "Wrong drawer UI");
				client.playerController.windowClick(menu.windowId, 8, 0, ClickType.QUICK_MOVE, client.player);
				break;
			case 8:
				if (menu == null || menu.getSlot(8).getStack() != null) return;
				require(client.player.inventory.hasItemStack(StorageExampleProbe.sample("drawer", 8)), "Drawer shift-click lost the item");
				client.player.closeScreen();
				break;
			case 9:
				if (client.currentScreen != null || owner.isDrawerOpen("upper_right")) return;
				prepared = client.getIntegratedServer().addScheduledTask(() -> {
					GridStorageTile serverOwner = (GridStorageTile)serverPlayer(client).getServerWorld().getTileEntity(origin);
					FakePlayer observer = FakePlayerFactory.getMinecraft(serverPlayer(client).getServerWorld());
					for (StorageCellDefinition cell : serverOwner.getLayout().getCells()) viewers.add(new ContainerStorageCell(serverOwner, cell.getKey(), observer));
				});
				break;
			case 10:
				for (StorageCellDefinition cell : owner.getLayout().getCells()) if (!owner.isDrawerOpen(cell.getKey())) return;
				camera(client);
				if (ticks % 16 != 0) return;
				VanillaFoodClientProbe.screenshot(client, "storage-example-open.png");
				prepared = client.getIntegratedServer().addScheduledTask(() -> {
					FakePlayer observer = FakePlayerFactory.getMinecraft(serverPlayer(client).getServerWorld());
					viewers.forEach(view -> view.onContainerClosed(observer));
					viewers.clear();
				});
				break;
			case 11:
				for (StorageCellDefinition cell : owner.getLayout().getCells()) if (owner.isDrawerOpen(cell.getKey())) return;
				LogManager.getLogger().info("IAF STORAGE LAYOUT NETWORK PASSED: 108-slot native paging, exact shift-click, independent doors/drawers and synced panel captures");
				complete = true;
				origin = null;
				client.playerController.setGameType(GameType.CREATIVE);
				client.getIntegratedServer().addScheduledTask(() -> serverPlayer(client).interactionManager.setGameType(GameType.CREATIVE));
				VanillaFoodClientProbe.prepareGallery(client);
				return;
			default:
				throw new IllegalStateException("Unexpected storage example step " + step);
			}
			step++;
		} catch (Exception failure) {
			client.shutdown();
			throw failure;
		}
	}

	private static void click(Minecraft client, double x, double y, boolean door) {
		BlockPos part = GridStorageBlock.partPosition(origin, EnumFacing.SOUTH, (int)Math.floor(x), (int)Math.floor(y));
		Vec3d hit = new Vec3d(origin).addVector(x, y, (door ? 15.0625 : 15) / 16);
		require(client.playerController.processRightClickBlock(client.player, client.world, null, part, EnumFacing.SOUTH, hit,
			EnumHand.MAIN_HAND) == EnumActionResult.SUCCESS, "Native click did not target the storage cell");
	}

	private static void camera(Minecraft client) {
		client.player.setPositionAndRotation(origin.getX() + 3.8, origin.getY() + 0.4, origin.getZ() + 4.2, 148, 7);
		client.player.prevRotationYaw = 148;
		client.player.prevRotationPitch = 7;
		client.player.motionX = client.player.motionY = client.player.motionZ = 0;
	}

	private static EntityPlayerMP serverPlayer(Minecraft client) {
		return client.getIntegratedServer().getPlayerList().getPlayerByUUID(client.player.getUniqueID());
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new IllegalStateException(message);
		}
	}
}
