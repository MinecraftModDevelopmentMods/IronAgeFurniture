package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.apache.logging.log4j.LogManager;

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

/** Ender IO distributes fluids at the end of the server tick. Let its own networks run between checks. */
public final class EnderIoConduitProbe {
	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final FluidStack drink;
	private final TileEntity[] foudres = new TileEntity[2];
	private final TileEntity[] stills = new TileEntity[2];
	private final TileEntity waterBarrel;
	private final TileEntity waterFoudre;
	private final TileEntity spiritStill;
	private final TileEntity spiritBarrel;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new EnderIoConduitProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot assemble Ender IO conduits", failure);
		}
	}

	private EnderIoConduitProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		this.passed = passed;

		NBTTagCompound tags = new NBTTagCompound();
		tags.setInteger("FoudreAgeTicks", 48000);
		tags.setInteger("DistillationPasses", 2);
		drink = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1750, tags);

		for (int i = 0; i < 2; i++) {
			BlockPos port = placePair(world, 8 + i * 8, false);
			connect(port, i == 0 ? "LiquidConduit" : "AdvancedLiquidConduit");
			foudres[i] = world.getTileEntity(port.west().north());
			stills[i] = world.getTileEntity(port.south(5).down());
			setFluid(foudres[i], "Tank", drink);
			open(stills[i], "setInletOpen");
			open(foudres[i], "setOutletOpen");
		}

		// Put each destination opposite the wrong source. Both fluids must cross the bridge between the lines.
		BlockPos water = new BlockPos(25, 100, 9);
		BlockPos spirit = water.east(4);
		Phase5StackProbe.placeFloor(world, water.getX() - 1);
		Phase5StackProbe.placeFloor(world, spirit.getX() - 1);
		waterBarrel = barrel(water);
		placeVessel(world, spirit.south(5).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterFoudre = world.getTileEntity(spirit.south(5).down());
		placeVessel(world, spirit.west().north(), "pot_still_wood_ironage_oak", EnumFacing.SOUTH);
		spiritStill = world.getTileEntity(spirit.west().north());
		spiritBarrel = barrel(water.south(4));
		connect(water, "EnderLiquidConduit");
		connect(spirit, "EnderLiquidConduit");

		for (int x = 1; x < 4; x++) {
			install(water.south(2).east(x), "EnderLiquidConduit");
		}

		setFluid(waterBarrel, "Tank", new FluidStack(FluidRegistry.WATER, 2000));
		setFluid(waterFoudre, "Tank", new FluidStack(FluidRegistry.WATER, 500));
		setFluid(spiritStill, "OutputTank", drink);
		setFluid(spiritBarrel, "Tank", new FluidStack(drink, 15925));
		open(waterFoudre, "setInletOpen");
		open(spiritStill, "setOutletOpen");
	}

	private TileEntity barrel(BlockPos pos) {
		world.setBlockState(pos, lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		return world.getTileEntity(pos);
	}

	private static void open(TileEntity vessel, String method) throws ReflectiveOperationException {
		vessel.getClass().getMethod(method, boolean.class).invoke(vessel, true);
	}

	// Keep the other profiles runnable without linking their fixture JAR to Ender IO.
	private Object install(BlockPos pos, String type) throws ReflectiveOperationException {
		require(world.setBlockState(pos, lookup("enderio:blockConduitBundle").getDefaultState()), "Blocked conduit at " + pos);
		TileEntity bundle = world.getTileEntity(pos);
		Object pipe = Class.forName("crazypants.enderio.conduit.liquid." + type).getConstructor().newInstance();
		bundle.getClass().getMethod("addConduit", Class.forName("crazypants.enderio.conduit.IConduit")).invoke(bundle, pipe);
		return pipe;
	}

	private void connect(BlockPos port, String type) throws ReflectiveOperationException {
		Object input = install(port.south(), type);
		install(port.south(2), type);
		Object output = install(port.south(3), type);

		Class<?> mode = Class.forName("crazypants.enderio.conduit.ConnectionMode");
		Class<?> control = Class.forName("crazypants.enderio.machine.RedstoneControlMode");
		configure(input, "setConnectionMode", EnumFacing.NORTH, (Enum<?>)mode.getField("INPUT").get(null));
		configure(input, "setExtractionRedstoneMode", (Enum<?>)control.getField("IGNORE").get(null), EnumFacing.NORTH);
		configure(output, "setConnectionMode", EnumFacing.SOUTH, (Enum<?>)mode.getField("OUTPUT").get(null));
	}

	private static void configure(Object pipe, String name, Enum<?> first, Enum<?> second) {
		// Class.getMethod would resolve every renderer signature, including client-only texture classes.
		MethodType type = MethodType.methodType(void.class, first.getDeclaringClass(), second.getDeclaringClass());
		try {
			MethodHandles.publicLookup().findVirtual(pipe.getClass(), name, type).invoke(pipe, first, second);
		} catch (Throwable failure) {
			throw new IllegalStateException("Cannot configure Ender IO " + name, failure);
		}
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		// The basic conduit holds some of the drink in each segment even after the foudre empties.
		if (event.phase != TickEvent.Phase.END || ++ticks != 300) return;

		try {
			for (int i = 0; i < 2; i++) {
				check(foudres[i], "Tank", drink, 0);
				check(stills[i], "InputTank", drink, drink.amount);
			}

			FluidStack water = new FluidStack(FluidRegistry.WATER, 2500);
			check(waterBarrel, "Tank", water, 0);
			check(waterFoudre, "Tank", water, 2500);
			check(spiritStill, "OutputTank", drink, drink.amount - 75);
			check(spiritBarrel, "Tank", drink, 16000);
			LogManager.getLogger().info("IAF ENDER IO PASSED: basic and pressurised drink lines, shared water and spirit line, full barrel");
			passed.run();
		} finally {
			MinecraftForge.EVENT_BUS.unregister(this);
			server.initiateShutdown();
		}
	}

	private static void check(TileEntity vessel, String tank, FluidStack fluid, int expected) {
		NBTTagCompound data = vessel.writeToNBT(new NBTTagCompound()).getCompoundTag(tank);
		FluidStack actual = FluidStack.loadFluidStackFromNBT(data);
		require(expected == 0 ? actual == null : new FluidStack(fluid, expected).isFluidStackIdentical(actual),
			vessel.getPos() + " expected " + expected + " mB of " + fluid.getFluid().getName() + " with " + fluid.tag + ", got " + data);
	}
}
