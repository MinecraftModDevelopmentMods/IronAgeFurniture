package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import org.apache.logging.log4j.LogManager;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Pressure Pipes routes offers immediately. A blocked line should leave the entire batch in its source. */
final class PressurePipesProbe {
	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final TileEntity foudre, still, rumSource, rumSink, waterSink, barrel;
	private final FluidStack mead, rum, water;
	private final BlockPos waterPump, barrelPump;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		MinecraftForge.EVENT_BUS.register(new PressurePipesProbe(server, passed));
	}

	private PressurePipesProbe(MinecraftServer server, Runnable passed) {
		this.server = server;
		this.passed = passed;
		world = server.worldServerForDimension(0);

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 3751, age);
		BlockPos outlet = placePair(world, 8, false);
		foudre = world.getTileEntity(outlet.north().west());
		still = world.getTileEntity(outlet.south(5).down());
		setFluid(foudre, "Tank", mead);
		connect(world, outlet);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 2250, spirit);
		outlet = placePair(world, 14, true);
		rumSource = world.getTileEntity(outlet.north().west());
		rumSink = world.getTileEntity(outlet.south(5).down());
		setFluid(rumSource, "OutputTank", rum);
		setFluid(rumSink, "Tank", new FluidStack(rum, 127925));
		connect(world, outlet);

		placeFloor(world, 20);
		water = new FluidStack(FluidRegistry.WATER, 128000);
		waterPump = new BlockPos(21, 100, 12);
		placeVessel(world, waterPump.south(2).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterSink = world.getTileEntity(waterPump.south(2).down());
		world.setBlockState(waterPump.north(), lookup("pressure:WaterSource").getDefaultState());
		pump(world, waterPump);

		// A pump must actively extract from a barrel. Use a finite batch to catch any over-drain.
		placeFloor(world, 26);
		barrelPump = new BlockPos(27, 100, 9);
		world.setBlockState(barrelPump.north(), lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		barrel = world.getTileEntity(barrelPump.north());
		setFluid(barrel, "Tank", rum);
		pump(world, barrelPump);
		connect(world, barrelPump);
		world.setBlockState(barrelPump.south(4), lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		setFluid(barrelSink(), "Tank", new FluidStack(rum, 14500));
	}

	private TileEntity barrelSink() {
		return world.getTileEntity(barrelPump.south(4));
	}

	static void connect(WorldServer world, BlockPos source) {
		int facing = EnumFacing.SOUTH.getIndex();
		world.setBlockState(source.south(), lookup("pressure:input").getStateFromMeta(facing));
		world.setBlockState(source.south(2), lookup("pressure:pipe").getDefaultState());
		world.setBlockState(source.south(3), lookup("pressure:output").getStateFromMeta(facing));
	}

	static void pump(WorldServer world, BlockPos pos) {
		world.setBlockState(pos, lookup("pressure:pump").getStateFromMeta(EnumFacing.SOUTH.getIndex()));
	}

	private static void open(TileEntity vessel, String valve) {
		try {
			vessel.getClass().getMethod("set" + valve + "Open", boolean.class).invoke(vessel, true);
			require((boolean)vessel.getClass().getMethod("is" + valve + "Open").invoke(vessel),
				"Cannot open " + valve + " at " + vessel.getPos());
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate brewing valves", failure);
		}
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		if (ticks == 10) {
			open(foudre, "Outlet");
			open(rumSource, "Outlet");
			open(rumSink, "Inlet");
			open(waterSink, "Inlet");
		}

		if (ticks == 35) {
			checkTank(foudre, "Tank", mead, mead.amount);
			checkTank(still, "InputTank", mead, 0);
			checkTank(waterSink, "Tank", water, 0);
			checkTank(barrel, "Tank", rum, rum.amount);
			open(still, "Inlet");
			world.setBlockState(waterPump.up(), Blocks.REDSTONE_BLOCK.getDefaultState());
			world.setBlockState(barrelPump.up(), Blocks.REDSTONE_BLOCK.getDefaultState());
		}

		if (ticks == 95) {
			checkTank(foudre, "Tank", mead, 0);
			checkTank(still, "InputTank", mead, mead.amount);
			checkTank(rumSource, "OutputTank", rum, rum.amount - 75);
			checkTank(rumSink, "Tank", rum, 128000);
			checkTank(waterSink, "Tank", water, water.amount);
			checkTank(barrel, "Tank", rum, rum.amount - 1500);
			checkTank(barrelSink(), "Tank", rum, 16000);

			LogManager.getLogger().info("IAF PRESSURE PIPES PASSED: locked inlet, aged mead, partial rum, powered water and barrel pumps");
			passed.run();
			MinecraftForge.EVENT_BUS.unregister(this);
			server.initiateShutdown();
		}
	}
}
