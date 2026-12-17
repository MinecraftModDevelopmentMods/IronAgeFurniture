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
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Separate relay networks for Brewing's automatic outlet, active extraction and a renewable water supply. */
final class ActuallyAdditionsProbe {
	private final MinecraftServer server;
	private final Runnable passed;
	private final TileEntity meadSource, meadStill, rumStill, rumFoudre;
	private final TileEntity sourceBarrel, targetBarrel, waterCollector, waterFoudre;
	private final FluidStack mead, rum;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		MinecraftForge.EVENT_BUS.register(new ActuallyAdditionsProbe(server, passed));
	}

	private ActuallyAdditionsProbe(MinecraftServer server, Runnable passed) {
		this.server = server;
		this.passed = passed;

		WorldServer world = server.worldServerForDimension(0);
		EntityPlayer player = FakePlayerFactory.getMinecraft(world);

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 3751, age);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 2250, spirit);

		BlockPos outlet = placePair(world, 8, false);
		meadSource = world.getTileEntity(outlet.west().north());
		meadStill = world.getTileEntity(outlet.south(5).down());
		setFluid(meadSource, "Tank", mead);
		connect(world, outlet, player, false);

		outlet = placePair(world, 14, true);
		rumStill = world.getTileEntity(outlet.west().north());
		rumFoudre = world.getTileEntity(outlet.south(5).down());
		setFluid(rumStill, "OutputTank", rum);
		connect(world, outlet, player, false);

		placeFloor(world, 20);
		outlet = new BlockPos(21, 100, 9);
		// Neither barrel pushes, so this transfer can only succeed if the source relay actively pulls.
		IBlockState barrel = lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState();
		world.setBlockState(outlet, barrel);
		world.setBlockState(outlet.south(4), barrel);
		sourceBarrel = world.getTileEntity(outlet);
		targetBarrel = world.getTileEntity(outlet.south(4));
		setFluid(sourceBarrel, "Tank", rum);
		setFluid(targetBarrel, "Tank", new FluidStack(rum, 15925));
		connect(world, outlet, player, true);

		placeFloor(world, 26);
		BlockPos collector = new BlockPos(27, 100, 9);
		placeVessel(world, collector.south(5).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterFoudre = world.getTileEntity(collector.south(5).down());
		placeCollector(world, collector);
		waterCollector = world.getTileEntity(collector);
		connect(world, collector, player, false);
	}

	private static void placeCollector(WorldServer world, BlockPos collector) {
		// The collector faces one corner of a 2x2 pool with a solid floor.
		BlockPos corner = collector.north();
		for (BlockPos pos : BlockPos.getAllInBox(corner.north().west(), corner)) {
			world.setBlockState(pos.down(), Blocks.STONE.getDefaultState());
			for (EnumFacing side : EnumFacing.HORIZONTALS) {
				BlockPos neighbour = pos.offset(side);
				if (world.isAirBlock(neighbour)) world.setBlockState(neighbour, Blocks.STONE.getDefaultState());
			}
			world.setBlockState(pos, Blocks.WATER.getDefaultState());
		}

		Block block = lookup("actuallyadditions:blockFluidCollector");
		world.setBlockState(collector, block.getStateFromMeta(EnumFacing.NORTH.getIndex()));
	}

	static void connect(WorldServer world, BlockPos source, EntityPlayer player, boolean pull) {
		BlockPos first = source.south();
		BlockPos second = source.south(3);
		Block relay = lookup("actuallyadditions:blockLaserRelayFluids");
		require(world.setBlockState(first, relay.getStateFromMeta(EnumFacing.SOUTH.getIndex())), "Source relay");
		require(world.setBlockState(second, relay.getStateFromMeta(EnumFacing.NORTH.getIndex())), "Destination relay");

		ItemStack wrench = new ItemStack(Item.getByNameOrId("actuallyadditions:itemLaserWrench"));
		for (BlockPos pos : new BlockPos[] { first, second }) {
			EnumActionResult result = wrench.getItem().onItemUse(wrench, player, world, pos,
				EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 0.5F, 0.5F);
			require(result == EnumActionResult.SUCCESS, "Laser Wrench failed at " + pos);
		}

		// A compass cycles from both directions to output only, then input only.
		if (pull) {
			cycleMode(world, first, player);
			cycleMode(world, first, player);
			cycleMode(world, second, player);
		}
	}

	private static void cycleMode(WorldServer world, BlockPos pos, EntityPlayer player) {
		IBlockState state = world.getBlockState(pos);
		require(state.getBlock().onBlockActivated(world, pos, state, player, EnumHand.MAIN_HAND,
			new ItemStack(Items.COMPASS), EnumFacing.UP, 0.5F, 0.5F, 0.5F), "Compass failed at " + pos);
	}

	private static void open(TileEntity vessel, String valve) throws ReflectiveOperationException {
		vessel.getClass().getMethod("set" + valve + "Open", boolean.class).invoke(vessel, true);
		require((boolean)vessel.getClass().getMethod("is" + valve + "Open").invoke(vessel),
			"Cannot open " + valve + " at " + vessel.getPos());
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		try {
			if (ticks == 10) {
				open(meadSource, "Outlet");
				open(rumFoudre, "Inlet");
				open(rumStill, "Outlet");
				open(waterFoudre, "Inlet");
			}

			if (ticks == 50) {
				checkTank(meadSource, "Tank", mead, mead.amount);
				checkTank(meadStill, "InputTank", mead, 0);
				open(meadStill, "Inlet");
			}

			require(amount(meadSource, "Tank") + amount(meadStill, "InputTank") == mead.amount, "Mead volume changed");
			require(amount(rumStill, "OutputTank") + amount(rumFoudre, "Tank") == rum.amount, "Rum volume changed");

			if (ticks == 130) {
				checkTank(meadSource, "Tank", mead, 0);
				checkTank(meadStill, "InputTank", mead, mead.amount);
				checkTank(rumStill, "OutputTank", rum, 0);
				checkTank(rumFoudre, "Tank", rum, rum.amount);
				checkTank(sourceBarrel, "Tank", rum, rum.amount - 75);
				checkTank(targetBarrel, "Tank", rum, 16000);

				int water = amount(waterFoudre, "Tank");
				int buffered = waterCollector.writeToNBT(new NBTTagCompound()).getInteger("Amount");
				require(water > 4000, "Collector did not refill from the pool: " + water);
				require((water + buffered) % 1000 == 0, "Water volume changed: " + water + " + " + buffered);
				checkTank(waterFoudre, "Tank", new FluidStack(FluidRegistry.WATER, water), water);
				LogManager.getLogger().info("IAF ACTUALLY ADDITIONS PASSED: {} mB water, {} mB buffered, tagged mead and rum, closed inlet, partial fill", water, buffered);
				passed.run();
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate brewing valves", failure);
		}
	}
}
