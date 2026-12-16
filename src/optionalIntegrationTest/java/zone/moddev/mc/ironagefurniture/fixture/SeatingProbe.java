package zone.moddev.mc.ironagefurniture.fixture;

import java.util.List;

import org.apache.logging.log4j.LogManager;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.ConnectedBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColourHelper;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraft.world.GameType;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Runtime regression for the shared seating definitions, using registered IAF content. */
final class SeatingProbe {

	private SeatingProbe() { }

	static boolean run(MinecraftServer server) {
		if (!Boolean.getBoolean("iaf.probe.benchJoining")) return false;
		if ("reload".equals(System.getProperty("iaf.probe.benchMode"))) {
			BenchReloadProbe.start(server);
			return true;
		}

		WorldServer world = server.worldServerForDimension(0);
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		NetHandlerPlayServer connection = player.connection;
		player.connection = new NetHandlerPlayServer(server,
			new NetworkManager(EnumPacketDirection.SERVERBOUND), player) {
			@Override public void sendPacket(Packet<?> packet) { }
		};

		try {
			verify(world, player);
		} finally {
			player.connection = connection;
			server.initiateShutdown();
		}
		return true;
	}

	static void verify(WorldServer world, FakePlayer player) {
		String[] styles = {"bench_single", "bench_back_single", "bench_padded_single", "bench_back_padded_single",
			"classic", "dining", "stool_short", "stool_tall", "shield"};

		player.setSneaking(false);
		for (int index = 0; index < styles.length; index++) {
			ChairBlock chair = (ChairBlock)Ironagefurniture.BlockRegistry.get("chair_wood_ironage_" + styles[index] + "_oak");
			require(chair != null, "Missing seating style: " + styles[index]);

			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				BlockPos pos = new BlockPos(400 + index * 12, 110, facing.getHorizontalIndex() * 12);
				place(world, player, chair, pos, facing);
				verifySeat(world, player, chair, pos);

				if (chair instanceof ConnectedBenchBlock) {
					verifyJoining(world, player, chair, pos, facing);
				}
				world.setBlockToAir(pos);
			}
		}

		LogManager.getLogger().info("IAF SEATING PROBE PASSED: nine styles, four facings, survival/creative end removal, survival split, exact upholstery NBT/drops, original seat entity and rider heights");
	}

	private static void verifyJoining(WorldServer world, FakePlayer player, ChairBlock chair, BlockPos first, EnumFacing facing) {
		EnumFacing along = facing.rotateY();
		BlockPos middle = first.offset(along);
		BlockPos last = middle.offset(along);
		place(world, player, chair, middle, facing);
		place(world, player, chair, last, facing);

		require(world.getBlockState(middle).getValue(ConnectedBenchBlock.TYPE) == BenchType.MIDDLE,
			"Three benches did not form a middle segment: " + chair.getRegistryName() + " / " + facing);
		for (BlockPos part : new BlockPos[]{first, middle, last}) {
			IBlockState state = world.getBlockState(part);
			require(state.getValue(ChairBlock.FACING) == facing, "Joining rotated the bench");
			require(chair.getStateFromMeta(chair.getMetaFromState(state)).equals(state), "Bench metadata did not round-trip");
			verifySeat(world, player, chair, part);

			if (world.getTileEntity(part) != null) {
				PaddedBenchColourHelper.setColour(world, part, PaddedBenchColour.MAGENTA);
				TileEntity original = world.getTileEntity(part);
				NBTTagCompound saved = original.writeToNBT(new NBTTagCompound());
				TileEntity restored = TileEntity.create(world, saved);
				require(restored != null && restored.getClass() == original.getClass(), "Upholstery tile identity changed");
				world.setTileEntity(part, restored);
				require(PaddedBenchColourHelper.getColour(world, part) == PaddedBenchColour.MAGENTA, "Upholstery did not survive NBT reload");
				List<ItemStack> drops = chair.getDrops(world, part, state, 0);
				require(drops.size() == 1 && drops.get(0).stackSize == 1
					&& PaddedBenchColourHelper.getColour(drops.get(0)) == PaddedBenchColour.MAGENTA,
					"Joined padded bench lost or duplicated its coloured drop");
			}
		}

		for (GameType mode : new GameType[]{GameType.SURVIVAL, GameType.CREATIVE}) {
			PaddedBenchColour middleColour = PaddedBenchColourHelper.getColour(world, middle);
			PaddedBenchColour lastColour = PaddedBenchColourHelper.getColour(world, last);
			harvest(world, player, first, mode);
			require(world.getBlockState(middle).getValue(ConnectedBenchBlock.TYPE) == BenchType.LEFT
				&& world.getBlockState(last).getValue(ConnectedBenchBlock.TYPE) == BenchType.RIGHT,
				"Removing an end left the surviving end with the wrong join: " + chair.getRegistryName() + " / " + facing + " / " + mode);
			require(world.getBlockState(middle).getValue(ChairBlock.FACING) == facing
				&& world.getBlockState(last).getValue(ChairBlock.FACING) == facing
				&& PaddedBenchColourHelper.getColour(world, middle) == middleColour
				&& PaddedBenchColourHelper.getColour(world, last) == lastColour, "End removal changed facing or upholstery");
			harvest(world, player, middle, mode);
			require(world.getBlockState(last).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE,
				"Last remaining bench was not single: " + chair.getRegistryName() + " / " + facing + " / " + mode);
			world.setBlockToAir(last);
			place(world, player, chair, first, facing);
			place(world, player, chair, middle, facing);
			place(world, player, chair, last, facing);
		}

		harvest(world, player, middle, GameType.SURVIVAL);
		require(world.getBlockState(first).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE
			&& world.getBlockState(last).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE,
			"Removing the middle did not separate the ends");
		world.setBlockToAir(last);

		player.setSneaking(true);
		place(world, player, chair, middle, facing);
		player.setSneaking(false);
		require(world.getBlockState(first).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE
			&& world.getBlockState(middle).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE,
			"Sneak-placed benches joined unexpectedly");
		harvest(world, player, middle, GameType.SURVIVAL);
		require(world.getBlockState(first).getValue(ConnectedBenchBlock.TYPE) == BenchType.SINGLE,
			"Breaking a separate bench changed its neighbor");
	}

	private static void harvest(WorldServer world, FakePlayer player, BlockPos pos, GameType mode) {
		IBlockState state = world.getBlockState(pos);
		List<ItemStack> expected = state.getBlock().getDrops(world, pos, state, 0);
		require(expected.size() == 1, "Bench should have one drop");
		int before = countDrops(world, pos, expected.get(0));
		GameType previous = player.interactionManager.getGameType();
		NetHandlerPlayServer connection = player.connection;
		player.connection = new NetHandlerPlayServer(world.getMinecraftServer(),
			new NetworkManager(EnumPacketDirection.SERVERBOUND), player) {
			@Override public void sendPacket(Packet<?> packet) { }
		};

		try {
			player.interactionManager.setGameType(mode);
			player.setHeldItem(EnumHand.MAIN_HAND, null);
			require(player.interactionManager.tryHarvestBlock(pos) && world.isAirBlock(pos), "Bench harvesting failed");
			require(countDrops(world, pos, expected.get(0)) - before == (mode == GameType.SURVIVAL ? 1 : 0),
				"Harvest lost or duplicated the exact bench item: " + state + " / " + mode);
		} finally {
			player.interactionManager.setGameType(previous);
			player.connection = connection;
		}
	}

	private static int countDrops(WorldServer world, BlockPos pos, ItemStack expected) {
		int count = 0;
		for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).expand(2, 2, 2))) {
			if (!entity.isDead && ItemStack.areItemStacksEqual(entity.getEntityItem(), expected)) count += entity.getEntityItem().stackSize;
		}
		return count;
	}

	private static void verifySeat(WorldServer world, FakePlayer player, ChairBlock chair, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		player.setHeldItem(EnumHand.MAIN_HAND, null);
		player.setPosition(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
		require(chair.onBlockActivated(world, pos, state, player, EnumHand.MAIN_HAND, null, EnumFacing.UP, 0.5F, 0.5F, 0.5F)
			&& player.getRidingEntity() instanceof Seat, "Seating did not retain the registered IAF entity");
		Seat seat = (Seat)player.getRidingEntity();
		require(seat.isAt(pos) && Math.abs(seat.posY - pos.getY() - chair.getSeatDefinition().getHeight(false)) < 0.000001,
			"Seat anchor or rider height changed");
		require(chair.getComparatorInputOverride(state, world, pos) == 1, "Occupied seat did not signal its comparator");
		NBTTagCompound tag = new NBTTagCompound();
		seat.writeEntityToNBT(tag);
		Seat restored = new Seat(world);
		restored.readEntityFromNBT(tag);
		require(restored.isAt(pos), "Seat anchor did not survive its saved NBT");

		player.dismountRidingEntity();
		seat.onEntityUpdate();
		require(seat.isDead && chair.getComparatorInputOverride(state, world, pos) == 0, "Dismount left an occupied seat behind");
	}

	private static void place(WorldServer world, FakePlayer player, Block chair, BlockPos pos, EnumFacing facing) {
		world.setBlockState(pos.down(), Blocks.STONE.getDefaultState());
		player.rotationYaw = facing.getHorizontalIndex() * 90;
		ItemStack stack = new ItemStack(chair);
		IBlockState state = chair.getStateForPlacement(world, pos, EnumFacing.UP, 0.5F, 0.5F, 0.5F, 0, player, stack);
		world.setBlockState(pos, state, 3);
		chair.onBlockPlacedBy(world, pos, state, player, stack);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new IllegalStateException(message);
		}
	}
}
