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
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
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
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** XNet moves fluid between endpoints on controller ticks. Each line has its own network and power source. */
public final class XNetProbe {
	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final TileEntity meadSource, meadStill, rumStill, rumFoudre, spiritStill, barrel;
	private final FluidStack mead, rum;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new XNetProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure XNet", failure);
		}
	}

	private XNetProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		EntityPlayer player = FakePlayerFactory.getMinecraft(world);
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
		connect(world, outlet, player, false);
		checkConnectorFace(world.getTileEntity(outlet.south(3)));

		outlet = placePair(world, 14, true);
		rumStill = world.getTileEntity(outlet.west().north());
		rumFoudre = world.getTileEntity(outlet.south(5).down());
		setFluid(rumStill, "OutputTank", rum);
		connect(world, outlet, player, true);

		placeFloor(world, 20);
		outlet = new BlockPos(21, 100, 9);
		placeVessel(world, outlet.west().north(), "pot_still_wood_ironage_oak", EnumFacing.SOUTH);
		spiritStill = world.getTileEntity(outlet.west().north());
		setFluid(spiritStill, "OutputTank", rum);
		world.setBlockState(outlet.south(4), lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		barrel = world.getTileEntity(outlet.south(4));
		setFluid(barrel, "Tank", new FluidStack(rum, 15925));
		connect(world, outlet, player, false);
	}

	static void connect(WorldServer world, BlockPos port, EntityPlayer player, boolean advanced) throws ReflectiveOperationException {
		BlockPos cable = port.south(2);
		String connector = advanced ? "xnet:advanced_connector" : "xnet:connector";
		place(world, cable.north(), player, connector);
		place(world, cable, player, "xnet:netcable");
		place(world, cable.south(), player, connector);
		place(world, cable.up(), player, "xnet:connector");
		TileEntity controller = place(world, cable.up(2), player, "xnet:controller");
		TileEntity power = place(world, cable.up(3), player, "rftools:powercell_creative");

		NBTTagCompound cell = power.writeToNBT(new NBTTagCompound());
		cell.setByte("m" + EnumFacing.DOWN.ordinal(), (byte)2); // Output towards the controller.
		power.readFromNBT(cell);

		// XNet assigns a consumer ID at placement. Use that ID just as a saved channel does.
		Class<?> data = Class.forName("mcjty.xnet.multiblock.XNetBlobData");
		Object networks = data.getMethod("getBlobData", World.class).invoke(null, world);
		Object network = data.getMethod("getWorldBlob", World.class).invoke(networks, world);
		NBTTagList endpoints = new NBTTagList();
		endpoints.appendTag(endpoint(network, cable.north(), EnumFacing.NORTH, advanced, true));
		endpoints.appendTag(endpoint(network, cable.south(), EnumFacing.SOUTH, advanced, false));

		NBTTagCompound channel = new NBTTagCompound();
		channel.setString("type", "xnet.fluid");
		channel.setBoolean("enabled", true);
		channel.setTag("connectors", endpoints);
		NBTTagCompound config = controller.writeToNBT(new NBTTagCompound());
		config.setTag("channel0", channel);
		controller.readFromNBT(config);
		controller.markDirty();
	}

	private static TileEntity place(WorldServer world, BlockPos pos, EntityPlayer player, String id) {
		Block block = lookup(id);
		IBlockState state = block.getDefaultState();
		require(world.setBlockState(pos, state), "Could not place " + id);
		block.onBlockPlacedBy(world, pos, state, player, new ItemStack(block));
		return world.getTileEntity(pos);
	}

	private static NBTTagCompound endpoint(Object network, BlockPos pos, EnumFacing side, boolean advanced, boolean extract)
			throws ReflectiveOperationException {
		Object id = network.getClass().getMethod("getConsumerAt", BlockPos.class).invoke(network, pos);
		require(id != null, "No connector at " + pos);
		NBTTagCompound endpoint = new NBTTagCompound();
		endpoint.setString("type", "xnet.fluid");
		endpoint.setInteger("consumerId", (int)id.getClass().getMethod("getId").invoke(id));
		endpoint.setInteger("side", side.ordinal());
		endpoint.setBoolean("advanced", advanced);
		endpoint.setByte("fluidMode", (byte)(extract ? 1 : 0));
		endpoint.setInteger("rate", 500);
		endpoint.setInteger("speed", 2);
		return endpoint;
	}

	private void checkConnectorFace(TileEntity connector) throws ReflectiveOperationException {
		java.lang.reflect.Method enable = connector.getClass().getMethod("setEnabled", EnumFacing.class, boolean.class);
		enable.invoke(connector, EnumFacing.SOUTH, false);
		require(!(boolean)meadStill.getClass().getMethod("hasConnectedInlet").invoke(meadStill),
			"Disabled connector face enabled Flood");
		enable.invoke(connector, EnumFacing.SOUTH, true);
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
				open(spiritStill, "Outlet");
			}

			if (ticks == 100) {
				checkTank(meadSource, "Tank", mead, mead.amount);
				checkTank(meadStill, "InputTank", mead, 0);
				open(meadStill, "Inlet");
				checkTank(barrel, "Tank", rum, 16000);
				checkTank(spiritStill, "OutputTank", rum, rum.amount - 75);
			}

			if (ticks > 100) {
				int received = amount(meadStill, "InputTank");
				require(received + amount(meadSource, "Tank") == mead.amount, "Mead volume changed in transit");
				if (received < mead.amount && ticks < 250) return;

				checkTank(meadSource, "Tank", mead, 0);
				checkTank(meadStill, "InputTank", mead, mead.amount);
				checkTank(rumStill, "OutputTank", rum, 0);
				checkTank(rumFoudre, "Tank", rum, rum.amount);
				checkTank(spiritStill, "OutputTank", rum, rum.amount - 75);
				checkTank(barrel, "Tank", rum, 16000);
				LogManager.getLogger().info("IAF XNET PASSED: tagged mead and rum, standard and advanced connectors, closed valve, partial fill");
				passed.run();
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate XNet line", failure);
		}
	}
}
