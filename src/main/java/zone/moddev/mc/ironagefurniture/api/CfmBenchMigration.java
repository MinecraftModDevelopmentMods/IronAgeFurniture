package zone.moddev.mc.ironagefurniture.api;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import zone.moddev.mc.ironagefurniture.api.Blocks.Bench;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** CFM derives bench joins from neighbours. IAF saves each section as a single, end or middle. */
final class CfmBenchMigration {
	// Only join converted sections. A player may have deliberately placed a separate IAF bench beside them.
	private static final Map<Chunk, Set<BlockPos>> converted = new WeakHashMap<>();

	private CfmBenchMigration() { }

	static IBlockState connect(Chunk chunk, BlockPos pos, IBlockState state) {
		converted.computeIfAbsent(chunk, key -> new HashSet<>()).add(pos);
		EnumFacing facing = state.getValue(Bench.FACING);
		boolean left = joinNeighbour(chunk, pos.offset(facing.rotateYCCW()), state, BenchType.LEFT);
		boolean right = joinNeighbour(chunk, pos.offset(facing.rotateY()), state, BenchType.RIGHT);

		BenchType type = left ? (right ? BenchType.MIDDLE : BenchType.RIGHT)
			: (right ? BenchType.LEFT : BenchType.SINGLE);
		return state.withProperty(Bench.TYPE, type);
	}

	private static boolean joinNeighbour(Chunk chunk, BlockPos pos, IBlockState bench, BenchType end) {
		int x = pos.getX() >> 4;
		int z = pos.getZ() >> 4;
		Chunk neighbour = chunk;
		if (x != chunk.xPosition || z != chunk.zPosition) {
			// Loading an adjacent chunk here could recursively load the chunk being converted.
			neighbour = chunk.getWorld() == null ? null : chunk.getWorld().getChunkProvider().getLoadedChunk(x, z);
		}

		Set<BlockPos> benches = converted.get(neighbour);
		if (benches == null || !benches.contains(pos)) {
			return false;
		}

		IBlockState other = neighbour.getBlockState(pos);
		if (other.getBlock() != bench.getBlock() || other.getValue(Bench.FACING) != bench.getValue(Bench.FACING)) {
			return false;
		}

		BenchType type = other.getValue(Bench.TYPE) == BenchType.SINGLE ? end : BenchType.MIDDLE;
		IBlockState joined = other.withProperty(Bench.TYPE, type);
		ExtendedBlockStorage section = neighbour.getBlockStorageArray()[pos.getY() >> 4];
		section.set(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, joined);
		if (neighbour != chunk) {
			neighbour.setModified(true);
			neighbour.getWorld().notifyBlockUpdate(pos, other, joined, 2);
		}
		return true;
	}
}
