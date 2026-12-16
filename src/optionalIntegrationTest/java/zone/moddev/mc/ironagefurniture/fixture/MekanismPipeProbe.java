package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import java.lang.reflect.Array;

import org.apache.logging.log4j.LogManager;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Test the multipart pipes on real server ticks, including liquid held in a blocked line. */
public final class MekanismPipeProbe {
	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final TileEntity[] foudres = new TileEntity[2];
	private final TileEntity[] receivingStills = new TileEntity[2];
	private final TileEntity[] drainingStills = new TileEntity[2];
	private final TileEntity[] barrels = new TileEntity[2];
	private final TileEntity waterFoudre;
	private final FluidStack rum;
	private final FluidStack mead;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new MekanismPipeProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Mekanism pipes", failure);
		}
	}

	private MekanismPipeProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		this.passed = passed;

		NBTTagCompound tags = new NBTTagCompound();
		tags.setInteger("FoudreAgeTicks", 48000);
		tags.setInteger("DistillationPasses", 2);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1750, tags);

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 1250, age);

		// Each vessel pair has one normal line and one pipe pulling at the outlet.
		installStillLine(0, 8, "BASIC", false);
		installStillLine(1, 14, "ADVANCED", true);
		installBarrelLine(0, 20, "ELITE", false);
		installBarrelLine(1, 26, "ULTIMATE", true);
		waterFoudre = installPump();
	}

	private void installStillLine(int index, int column, String tier, boolean pull) throws ReflectiveOperationException {
		BlockPos port = placePair(world, column, false);
		foudres[index] = world.getTileEntity(port.west().north());
		receivingStills[index] = world.getTileEntity(port.south(5).down());
		setFluid(foudres[index], "Tank", rum);
		connect(port, tier, pull);
		open(receivingStills[index], "setInletOpen");
		open(foudres[index], "setOutletOpen");
	}

	private void installBarrelLine(int index, int column, String tier, boolean pull) throws ReflectiveOperationException {
		placeFloor(world, column);
		BlockPos port = new BlockPos(column + 1, 100, 9);
		placeVessel(world, port.west().north(), "pot_still_wood_ironage_oak", EnumFacing.SOUTH);
		world.setBlockState(port.south(4), lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		drainingStills[index] = world.getTileEntity(port.west().north());
		barrels[index] = world.getTileEntity(port.south(4));
		setFluid(drainingStills[index], "OutputTank", rum);
		setFluid(barrels[index], "Tank", new FluidStack(rum, 15925));
		connect(port, tier, pull);
		open(drainingStills[index], "setOutletOpen");
	}

	private TileEntity installPump() throws ReflectiveOperationException {
		placeFloor(world, 32);
		BlockPos pump = new BlockPos(33, 99, 10);
		world.setBlockState(pump.down(), Blocks.WATER.getDefaultState());
		world.setBlockState(pump, lookup("mekanism:MachineBlock").getStateFromMeta(12));
		TileEntity machine = world.getTileEntity(pump);
		machine.getClass().getMethod("setEnergy", double.class).invoke(machine, 10000D);

		BlockPos base = pump.south(4);
		placeVessel(world, base, "foudre_wood_ironage_oak", EnumFacing.NORTH);
		connect(pump.up().north(), "BASIC", false);
		TileEntity vessel = world.getTileEntity(base);
		open(vessel, "setInletOpen");
		return vessel;
	}

	private static void open(TileEntity vessel, String method) throws ReflectiveOperationException {
		vessel.getClass().getMethod(method, boolean.class).invoke(vessel, true);
	}

	private void connect(BlockPos port, String tier, boolean pull) throws ReflectiveOperationException {
		// MCMultiPart installs the pipe and connects it to the network.
		Class<?> pipeTier = Class.forName("mekanism.common.Tier$PipeTier");
		Class<?> pipeClass = Class.forName("mekanism.common.multipart.PartMechanicalPipe");
		Class<?> helper = Class.forName("mcmultipart.multipart.MultipartHelper");
		Class<?> part = Class.forName("mcmultipart.multipart.IMultipart");

		for (int offset = 1; offset <= 3; offset++) {
			Object pipe = pipeClass.getConstructor(pipeTier).newInstance(pipeTier.getField(tier).get(null));
			if (pull && offset == 1) {
				Object modes = pipeClass.getField("connectionTypes").get(pipe);
				Object setting = modes.getClass().getComponentType().getField("PULL").get(null);
				Array.set(modes, EnumFacing.NORTH.ordinal(), setting);
			}

			BlockPos pos = port.south(offset);
			require(Boolean.TRUE.equals(helper.getMethod("addPartIfPossible", World.class, BlockPos.class, part)
				.invoke(null, world, pos, pipe)), "Could not install " + tier + " pipe at " + pos);
		}
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;
		if (ticks == 80) {
			for (int i = 0; i < foudres.length; i++) {
				checkTank(foudres[i], "Tank", rum, 0);
				checkTank(receivingStills[i], "InputTank", rum, rum.amount);
				setFluid(receivingStills[i], "InputTank", null);
				setFluid(foudres[i], "Tank", mead);
			}

			// The barrel has room for only 75 mB. The pipe must hold the rest until more space is available.
			for (int i = 0; i < barrels.length; i++) {
				checkTank(drainingStills[i], "OutputTank", rum, 0);
				checkTank(barrels[i], "Tank", rum, 16000);
				IFluidHandler barrel = barrels[i].getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
				require(new FluidStack(rum, 16000).isFluidStackIdentical(barrel.drain(16000, true)), "Wrong barrel contents");
			}
		}

		if (ticks != 140) return;
		try {
			for (int i = 0; i < foudres.length; i++) {
				checkTank(foudres[i], "Tank", mead, 0);
				checkTank(receivingStills[i], "InputTank", mead, mead.amount);
			}

			for (TileEntity barrel : barrels) {
				checkTank(barrel, "Tank", rum, rum.amount - 75);
			}

			FluidStack water = FluidStack.loadFluidStackFromNBT(waterFoudre.writeToNBT(new NBTTagCompound()).getCompoundTag("Tank"));
			require(water != null && water.getFluid() == FluidRegistry.WATER && water.amount >= 1000, "Pump did not fill foudre");
			LogManager.getLogger().info("IAF MEKANISM PASSED: {} mB pumped, four tiers, normal and pull, rum then mead, full barrels", water.amount);
			passed.run();
		} finally {
			MinecraftForge.EVENT_BUS.unregister(this);
			server.initiateShutdown();
		}
	}
}
