package zone.moddev.mc.ironagefurniture.fixture;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Loader;

/** Only in the test JAR: check the loaded stack and conserve fluid over real pipe pulses. */
final class Phase5StackProbe {

	private static final String WASH = "ironagefurniture_sugar_wash";

	private Phase5StackProbe() { }

	static void start(MinecraftServer server) {
		boolean ticking = false;
		try {
			Set<String> expected = verify(server);
			if (expected.contains("EnderIO") && expected.contains("ironagebrewing")) {
				EnderIoConduitProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("Mekanism") && expected.contains("ironagebrewing")) {
				MekanismPipeProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("thermaldynamics") && expected.contains("ironagebrewing")) {
				ThermalDynamicsProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("extrautils2") && expected.contains("ironagebrewing")) {
				ExtraUtilitiesProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("xnet") && expected.contains("ironagebrewing")) {
				XNetProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("Translocator") && expected.contains("ironagebrewing")) {
				TranslocatorProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("actuallyadditions") && expected.contains("ironagebrewing")) {
				ActuallyAdditionsProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("refinedstorage") && expected.contains("ironagebrewing")) {
				RefinedStorageProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("pressure") && expected.contains("ironagebrewing")) {
				PressurePipesProbe.start(server, () -> passed(expected));
				ticking = true;
			} else if (expected.contains("basesteam") || expected.contains("steamadvantage")) {
				SteamPumpProbe.start(server, expected.contains("basesteam"), () -> passed(expected));
				ticking = true;
			} else {
				passed(expected);
			}
		} finally {
			if (!ticking) server.initiateShutdown();
		}
	}

	private static Set<String> verify(MinecraftServer server) {
		Set<String> actual = new HashSet<>(Loader.instance().getIndexedModList().keySet());
		require(actual.remove("ironagefurniture"), "Furniture did not load");
		require(actual.remove("skysfurniturecore"), "Furniture Core did not load");
		actual.removeAll(Arrays.asList("minecraft", "mcp", "FML", "Forge", "forge",
				OptionalIntegrationRecipeProbe.MOD_ID));
		String expectedProperty = System.getProperty("iaf.probe.phase5Mods");
		Set<String> expected = new HashSet<>();
		if (!expectedProperty.isEmpty()) expected.addAll(Arrays.asList(expectedProperty.split(",")));
		require(actual.equals(expected), "Expected Phase 5 mods " + expected + ", got " + actual);
		Phase5FurnitureProbe.verify(server.worldServerForDimension(0), expected);
		if (expected.contains("MineTweaker3") && expected.contains("ironagebrewing")) {
			CraftTweakerProbe.verify(server.worldServerForDimension(0));
		}
		if (expected.contains("ironagebrewing")) {
			require(FluidRegistry.getFluid(WASH) != null, "Brewing did not register its wash");
		}
		if (expected.contains("basepower") || expected.contains("poweradvantage")) {
			String network = expected.contains("basepower") ? "basepower" : "poweradvantage";
			verifyTransfer(server.worldServerForDimension(0), network);
		}
		if (expected.contains("ironagebrewing") && expected.contains("immersiveengineering")) {
			verifyEngineeringPipes(server.worldServerForDimension(0), false);
			verifyEngineeringPipes(server.worldServerForDimension(0), true);
		}
		return expected;
	}

	private static void passed(Set<String> expected) {
		LogManager.getLogger().info("IAF PHASE 5 STACK PROBE PASSED: {}", expected);
	}

	static BlockPos placePair(WorldServer world, int column, boolean stillFirst) {
		placeFloor(world, column);
		String foudre = "foudre_wood_ironage_oak";
		String still = "pot_still_wood_ironage_oak";
		placeVessel(world, new BlockPos(column, 100, 8), stillFirst ? still : foudre, EnumFacing.SOUTH);
		placeVessel(world, new BlockPos(column + 1, 99, 14), stillFirst ? foudre : still, EnumFacing.NORTH);
		return new BlockPos(column + 1, 100, 9);
	}

	static void placeFloor(WorldServer world, int column) {
		for (int x = column - 2; x <= column + 3; x++) for (int z = 7; z <= 16; z++) {
			world.setBlockState(new BlockPos(x, 98, z), Blocks.STONE.getDefaultState());
			if (z < 13) world.setBlockState(new BlockPos(x, 99, z), Blocks.STONE.getDefaultState());
		}
	}

	private static void verifyEngineeringPipes(WorldServer world, boolean stillFirst) {
		BlockPos outletPos = placePair(world, stillFirst ? 24 : 8, stillFirst);
		TileEntity source = world.getTileEntity(outletPos.west().north());
		TileEntity sink = world.getTileEntity(outletPos.south(5).down());
		TileEntity outlet = world.getTileEntity(outletPos);
		String from = stillFirst ? "OutputTank" : "Tank";
		String to = stillFirst ? "Tank" : "InputTank";
		IBlockState pipe = lookup("immersiveengineering:metalDevice1").getStateFromMeta(6);

		for (int offset = 1; offset <= 3; offset++) {
			require(world.setBlockState(outletPos.south(offset), pipe), "Could not install IE pipe");
		}

		long initialTime = world.getTotalWorldTime();
		try {
			int capacity = stillFirst ? 128000 : sink.getClass().getField("INPUT_CAPACITY").getInt(null);
			NBTTagCompound tags = new NBTTagCompound();
			tags.setInteger("FoudreAgeTicks", 48000);
			tags.setInteger("DistillationPasses", 2);
			FluidStack drink = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1750, tags);
			setFluid(source, from, drink);
			setFluid(sink, to, new FluidStack(drink, capacity - 75));
			sink.getClass().getMethod("setInletOpen", boolean.class).invoke(sink, true);
			source.getClass().getMethod("setOutletOpen", boolean.class).invoke(source, true);
			require(Boolean.TRUE.equals(sink.getClass().getMethod("isInletOpen").invoke(sink))
					&& Boolean.TRUE.equals(source.getClass().getMethod("isOutletOpen").invoke(source)),
					"IE pipes did not unlock the valves, stillFirst=" + stillFirst);

			// A single unpressurised IE pipe accepts up to 50 mB per call.
			int remaining = drink.amount;
			for (int accepted : new int[]{50, 25, 0}) {
				pulse(world, (ITickable)outlet);
				remaining -= accepted;
				FluidStack received = FluidStack.loadFluidStackFromNBT(sink.writeToNBT(new NBTTagCompound()).getCompoundTag(to));
				require(amount(source, from) == remaining && new FluidStack(drink, capacity - 75 + drink.amount - remaining)
						.isFluidStackIdentical(received), "IE pipe changed volume or drink tags: " + amount(source, from)
						+ " remaining, " + amount(sink, to) + " received, expected " + accepted + " mB");
			}

			IFluidHandler tap = outlet.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.SOUTH);
			require(!outlet.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP)
					&& outlet.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.NORTH) == null,
					"An unrelated face exposes the outlet");
			require(tap != null && new FluidStack(drink, 100).isFluidStackIdentical(tap.drain(100, false))
					&& amount(source, from) == remaining, "Simulating extraction changed the outlet");
			require(new FluidStack(drink, 100).isFluidStackIdentical(tap.drain(100, true))
					&& amount(source, from) == remaining - 100, "Forge pull lost drink data");
			source.getClass().getMethod("setOutletOpen", boolean.class).invoke(source, false);
			require(tap.drain(100, true) == null, "A cached handler bypassed the closed valve");
			if (!stillFirst) {
				verifyEngineeringPump(world, source, sink, outlet, drink);
			}
			LogManager.getLogger().info("IAF IE PIPE PASSED: {} to {}, 50+25+0 mB, tagged pull and lock", from, to);
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Brewing vessels", failure);
		} finally {
			world.getWorldInfo().setWorldTotalTime(initialTime);
		}
	}

	private static void verifyEngineeringPump(WorldServer world, TileEntity source, TileEntity sink, TileEntity outlet,
			FluidStack drink) throws ReflectiveOperationException {
		BlockPos pos = outlet.getPos().south();
		world.setBlockState(pos, lookup("immersiveengineering:metalDevice0").getStateFromMeta(5));
		TileEntity pump = world.getTileEntity(pos);
		require(pump instanceof ITickable, "IE pump missing");
		NBTTagCompound state = pump.writeToNBT(new NBTTagCompound());
		int[] sides = new int[6];
		Arrays.fill(sides, -1);
		sides[EnumFacing.NORTH.ordinal()] = 0;
		sides[EnumFacing.SOUTH.ordinal()] = 1;
		state.setIntArray("sideConfig", sides);
		pump.readFromNBT(state);
		world.setBlockState(pos.east(), Blocks.REDSTONE_BLOCK.getDefaultState());

		setFluid(source, "Tank", drink);
		setFluid(sink, "InputTank", null);
		source.getClass().getMethod("setOutletOpen", boolean.class).invoke(source, true);
		((ITickable)pump).update();
		pulse(world, (ITickable)outlet);
		((ITickable)pump).update();
		require(amount(source, "Tank") == drink.amount && amount(sink, "InputTank") == 0,
				"IE pump can strip drink data: " + sink.writeToNBT(new NBTTagCompound()).getCompoundTag("InputTank")
				+ ", remaining=" + amount(source, "Tank"));

		setFluid(source, "Tank", new FluidStack(FluidRegistry.getFluid(WASH), 500));
		((ITickable)pump).update();
		int received = amount(sink, "InputTank");
		require(received > 0 && received + amount(source, "Tank") == 500, "IE pump failed to pull plain wash");
		LogManager.getLogger().info("IAF IE PUMP PASSED: protected drink tags and pulled {} mB of wash", received);
	}

	static void placeAdvantagePipes(WorldServer world, BlockPos outletPos, String network) {
		Block pipeBlock = lookup(network + ":fluid_pipe");
		for (int offset : new int[]{2, 1, 3}) {
			BlockPos pos = outletPos.south(offset);
			IBlockState state = pipeBlock.getDefaultState();
			world.setBlockState(pos, state);
			pipeBlock.onBlockPlacedBy(world, pos, state, null, new ItemStack(pipeBlock));
		}
	}

	private static void verifyTransfer(WorldServer world, String network) {
		BlockPos outletPos = placePair(world, 8, false);
		BlockPos sourcePos = outletPos.west().north();
		BlockPos sinkPos = outletPos.south(5).down();
		placeAdvantagePipes(world, outletPos, network);
		TileEntity source = world.getTileEntity(sourcePos);
		TileEntity sink = world.getTileEntity(sinkPos);
		TileEntity outlet = world.getTileEntity(outletPos);
		require(source != null && sink != null && outlet instanceof ITickable, "Missing Phase 5 vessel parts");
		try {
			int capacity = sink.getClass().getField("INPUT_CAPACITY").getInt(null);
			Fluid fluid = FluidRegistry.getFluid(WASH);
			setFluid(source, "Tank", new FluidStack(fluid, 4250));
			setFluid(sink, "InputTank", new FluidStack(fluid, capacity - 2750));
			sink.getClass().getMethod("setInletOpen", boolean.class).invoke(sink, true);
			source.getClass().getMethod("setOutletOpen", boolean.class).invoke(source, true);
			require(Boolean.TRUE.equals(sink.getClass().getMethod("isInletOpen").invoke(sink))
					&& Boolean.TRUE.equals(source.getClass().getMethod("isOutletOpen").invoke(source)),
					"A vessel did not recognize its attached pipe");
			// Populate both terminals' neighbor lists without letting their
			// normal transfer loop race the Brewing outlet being measured.
			for (int offset : new int[]{1, 3}) {
				TileEntity pipe = world.getTileEntity(outletPos.south(offset));
				require(pipe != null, "Missing terminal at offset " + offset);
				pipe.getClass().getMethod("tickUpdate", boolean.class).invoke(pipe, true);
			}

			long initialTime = world.getTotalWorldTime();
			int remaining = 4250;
			int filled = capacity - 2750;
			try {
				for (int amount : new int[]{1000, 1000, 750, 0}) {
					pulse(world, (ITickable)outlet);
					remaining -= amount;
					filled += amount;
					require(amount(source, "Tank") == remaining && amount(sink, "InputTank") == filled,
							network + " transfer did not conserve the accepted " + amount + " mB"
							+ "; source=" + amount(source, "Tank") + ", sink=" + amount(sink, "InputTank"));
				}

				verifyDrinkTags(world, source, sink, (ITickable)outlet);
			} finally {
				world.getWorldInfo().setWorldTotalTime(initialTime);
			}
			LogManager.getLogger().info("IAF PHASE 5 TRANSFER PASSED: {} accepted 1000+1000+750+0 mB", network);
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Brewing vessels", failure);
		}
	}

	private static void pulse(WorldServer world, ITickable outlet) {
		// The outlet at (9, 100, 9) has a six-tick offset.
		long now = world.getTotalWorldTime();
		world.getWorldInfo().setWorldTotalTime(now + 8 - ((now + 6) % 8));
		outlet.update();
	}

	private static void verifyDrinkTags(WorldServer world, TileEntity source, TileEntity sink, ITickable outlet) {
		Fluid rum = FluidRegistry.getFluid("ironagefurniture_rum");
		NBTTagCompound tags = new NBTTagCompound();
		tags.setInteger("FoudreAgeTicks", 48000);
		tags.setInteger("DistillationPasses", 2);
		FluidStack doubleRum = new FluidStack(rum, 1750, tags);
		setFluid(source, "Tank", doubleRum);
		setFluid(sink, "InputTank", null);

		pulse(world, outlet);
		pulse(world, outlet);
		FluidStack received = FluidStack.loadFluidStackFromNBT(
				sink.writeToNBT(new NBTTagCompound()).getCompoundTag("InputTank"));
		require(amount(source, "Tank") == 0 && doubleRum.isFluidStackIdentical(received),
				"Pipe changed the rum's volume, age or distillation count");

		// A still cannot distil a fourth time. A type-only offer would look single-distilled.
		tags.setInteger("DistillationPasses", 3);
		setFluid(source, "Tank", new FluidStack(rum, 1000, tags));
		setFluid(sink, "InputTank", null);
		pulse(world, outlet);
		require(amount(source, "Tank") == 1000 && amount(sink, "InputTank") == 0,
				"Still accepted triple-distilled rum through its inlet");
	}

	static void placeVessel(WorldServer world, BlockPos pos, String id, EnumFacing facing) {
		Block block = lookup("ironagebrewing:" + id);
		IBlockState state = block.getDefaultState().withProperty(BlockHorizontal.FACING, facing);
		require(world.setBlockState(pos, state), "Could not place " + id);
		block.onBlockPlacedBy(world, pos, state, null, new ItemStack(block));
	}

	static Block lookup(String name) {
		Block result = Block.getBlockFromName(name);
		require(result != null && result != Blocks.AIR, "Missing " + name);
		return result;
	}

	static void setFluid(TileEntity tile, String tag, FluidStack fluid) {
		NBTTagCompound data = tile.writeToNBT(new NBTTagCompound());
		data.setTag(tag, fluid == null ? new NBTTagCompound() : fluid.writeToNBT(new NBTTagCompound()));
		tile.readFromNBT(data);
	}

	static void checkTank(TileEntity vessel, String tank, FluidStack fluid, int expected) {
		NBTTagCompound data = vessel.writeToNBT(new NBTTagCompound()).getCompoundTag(tank);
		FluidStack actual = FluidStack.loadFluidStackFromNBT(data);
		require(expected == 0 ? actual == null : new FluidStack(fluid, expected).isFluidStackIdentical(actual),
			vessel.getPos() + " expected " + expected + " mB of " + fluid.getFluid().getName() + " with " + fluid.tag + ", got " + data);
	}

	static int amount(TileEntity tile, String tag) {
		return tile.writeToNBT(new NBTTagCompound()).getCompoundTag(tag).getInteger("Amount");
	}

	static void require(boolean pass, String message) {
		if (!pass) throw new IllegalStateException(message);
	}
}
