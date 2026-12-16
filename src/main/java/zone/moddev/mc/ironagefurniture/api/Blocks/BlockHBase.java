package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.Enumerations.Rotation;
import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.AxisAlignedBB;

/** IAF-facing horizontal block base; translates the public IAF Rotation values to Core's rotation type. */
public class BlockHBase extends HorizontalFurnitureBlock {

	public BlockHBase(Material material) {
		super(material);
	}

	public static AxisAlignedBB RotateBB(Rotation rotation, AxisAlignedBB bounds) {
		return HorizontalFurnitureBlock.RotateBB(
			zone.moddev.mc.skysfurniturecore.api.seating.Rotation.valueOf(rotation.name()), bounds);
	}
}
