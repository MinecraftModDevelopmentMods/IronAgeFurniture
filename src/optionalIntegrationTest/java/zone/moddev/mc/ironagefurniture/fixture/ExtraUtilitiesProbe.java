package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.amount;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.IItemHandler;

/** A transfer node pulls into its own tank, then searches the pipes for a receiver over several ticks. */
public final class ExtraUtilitiesProbe {
	private static final String XU = "com.rwtema.extrautils2.";
	private static final int TIMEOUT = 900;
	private final MinecraftServer server;
	private final WorldServer world;
	private final EntityPlayer player;
	private final Runnable passed;
	private final TileEntity meadSource, meadStill, rumStill, rumFoudre, waterFoudre, spiritStill, barrel;
	private final BlockPos pool = new BlockPos(21, 99, 10);
	private final FluidStack mead, rum;
	private final Object meadNode;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new ExtraUtilitiesProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Extra Utilities 2", failure);
		}
	}

	private ExtraUtilitiesProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		this.player = FakePlayerFactory.getMinecraft(world);
		this.passed = passed;

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 1751, age);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1250, spirit);

		BlockPos outlet = placePair(world, 8, false);
		meadSource = world.getTileEntity(outlet.west().north());
		meadStill = world.getTileEntity(outlet.south(5).down());
		setFluid(meadSource, "Tank", mead);
		meadNode = connect(outlet.south(), EnumFacing.NORTH);
		checkPipeFace(outlet.south(3));

		outlet = placePair(world, 14, true);
		rumStill = world.getTileEntity(outlet.west().north());
		rumFoudre = world.getTileEntity(outlet.south(5).down());
		setFluid(rumStill, "OutputTank", rum);
		connect(outlet.south(), EnumFacing.NORTH);

		placeFloor(world, 20);
		placeVessel(world, pool.south(4), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterFoudre = world.getTileEntity(pool.south(4));
		setupWater();

		placeFloor(world, 26);
		outlet = new BlockPos(27, 100, 9);
		placeVessel(world, outlet.west().north(), "pot_still_wood_ironage_oak", EnumFacing.SOUTH);
		spiritStill = world.getTileEntity(outlet.west().north());
		setFluid(spiritStill, "OutputTank", rum);
		world.setBlockState(outlet.south(4), lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		barrel = world.getTileEntity(outlet.south(4));
		setFluid(barrel, "Tank", new FluidStack(rum, 15925));
		connect(outlet.south(), EnumFacing.NORTH);
	}

	private void setupWater() throws ReflectiveOperationException {
		ItemStack mill = stack("blocks.BlockPassiveGenerator$GeneratorType", "CREATIVE");
		Block generator = Block.getBlockFromItem(mill.getItem());
		BlockPos pos = pool.west(2).up();
		IBlockState state = generator.getStateFromMeta(mill.getMetadata());
		world.setBlockState(pos, state);
		generator.onBlockPlacedBy(world, pos, state, player, mill);

		for (BlockPos source : BlockPos.getAllInBox(pool.north(), pool.east())) {
			world.setBlockState(source, Blocks.WATER.getDefaultState());
		}

		Object node = connect(pool.up(), EnumFacing.DOWN);
		IItemHandler slots = (IItemHandler)node.getClass().getField("upgradeHandler").get(node);
		ItemStack upgrade = stack("items.ItemIngredients$Type", "UPGRADE_MINING");
		require(slots.insertItem(0, upgrade, false) == null, "Mining upgrade rejected");
	}

	private static ItemStack stack(String type, String field) throws ReflectiveOperationException {
		Object entry = Class.forName(XU + type).getField(field).get(null);
		return (ItemStack)Class.forName(XU + "backend.entries.IItemStackMaker").getMethod("newStack").invoke(entry);
	}

	private Object connect(BlockPos start, EnumFacing source) throws ReflectiveOperationException {
		Class<?> holder = Class.forName(XU + "transfernodes.BlockTransferHolder");
		Class<?> part = Class.forName(XU + "transfernodes.Grocket");
		Object node = Class.forName(XU + "transfernodes.TransferNodeFluid").getConstructor().newInstance();

		for (int offset = 0; offset < 3; offset++) {
			require((boolean)holder.getMethod("placePipe", World.class, BlockPos.class, EntityPlayer.class)
				.invoke(null, world, start.south(offset), player), "Could not place Transfer Pipe");
		}

		require((boolean)holder.getMethod("placeGrocket", EntityPlayer.class, World.class, BlockPos.class, part, EnumFacing.class)
			.invoke(null, player, world, start, node, source), "Could not mount Transfer Node");
		return node;
	}

	private void checkPipeFace(BlockPos end) throws ReflectiveOperationException {
		IBlockState pipe = world.getBlockState(end);
		PropertyBool south = (PropertyBool)pipe.getBlock().getBlockState().getProperty("blocked_south");
		require(south != null, "Missing Transfer Pipe side");
		world.setBlockState(end, pipe.withProperty(south, true));
		require(!(boolean)meadStill.getClass().getMethod("hasConnectedInlet").invoke(meadStill),
			"Blocked pipe enabled Flood");
		world.setBlockState(end, pipe);
	}

	private static void open(TileEntity vessel, String valve) throws ReflectiveOperationException {
		vessel.getClass().getMethod("set" + valve + "Open", boolean.class).invoke(vessel, true);
		require((boolean)vessel.getClass().getMethod("is" + valve + "Open").invoke(vessel),
			"Cannot open " + valve + " at " + vessel.getPos());
	}

	private FluidStack bufferedMead() throws ReflectiveOperationException {
		return (FluidStack)meadNode.getClass().getMethod("getFluid").invoke(meadNode);
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		// With no logged-in players, WorldServer stops ticking transfer nodes after 300 ticks.
		world.resetUpdateEntityTick();
		ticks++;

		try {
			if (ticks == 10) {
				checkTank(meadSource, "Tank", mead, mead.amount);
				open(meadSource, "Outlet");
				open(rumFoudre, "Inlet");
				open(rumStill, "Outlet");
				open(waterFoudre, "Inlet");
				open(spiritStill, "Outlet");
			}

			if (ticks == 160) {
				checkTank(meadStill, "InputTank", mead, 0);
				FluidStack buffered = bufferedMead();
				require(mead.isFluidEqual(buffered) && buffered.amount > 0, "Missing or altered mead in node");
				checkTank(meadSource, "Tank", mead, mead.amount - buffered.amount);
				open(meadStill, "Inlet");

				checkTank(barrel, "Tank", rum, 16000);
				IFluidHandler tap = barrel.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
				require(new FluidStack(rum, 16000).isFluidStackIdentical(tap.drain(16000, true)), "Wrong barrel contents");
			}

			// A node can take several search cycles to deliver the last partial bucket.
			if (ticks > 160 && ticks % 20 == 0) {
				int water = amount(waterFoudre, "Tank");
				FluidStack buffered = bufferedMead();
				int received = amount(meadStill, "InputTank");
				int inTransit = buffered == null ? 0 : buffered.amount;
				require(received + inTransit + amount(meadSource, "Tank") == mead.amount,
					"Mead volume changed in transit");

				if (ticks < TIMEOUT && (received < mead.amount || amount(rumFoudre, "Tank") < rum.amount
						|| amount(barrel, "Tank") < rum.amount - 75 || water <= 1000)) return;

				checkTank(meadSource, "Tank", mead, 0);
				checkTank(meadStill, "InputTank", mead, mead.amount);
				checkTank(rumStill, "OutputTank", rum, 0);
				checkTank(rumFoudre, "Tank", rum, rum.amount);
				checkTank(spiritStill, "OutputTank", rum, 0);
				checkTank(barrel, "Tank", rum, rum.amount - 75);
				require(water > 1000, "Expected renewable water, got " + water);
				checkTank(waterFoudre, "Tank", new FluidStack(FluidRegistry.WATER, water), water);
				for (BlockPos source : BlockPos.getAllInBox(pool.north(), pool.east())) {
					require(world.getBlockState(source) == Blocks.WATER.getDefaultState(), "Water source consumed");
				}
				LogManager.getLogger().info("IAF EXTRA UTILITIES 2 PASSED: {} mB renewable water, tagged mead and rum, blocked lines", water);
				passed.run();
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate Extra Utilities 2 line", failure);
		}
	}
}
