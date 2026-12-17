package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.ShapedFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.AxisAlignedBB;

/** Small obsidian fragment formed when a lava vial meets water. */
public class ObsideanLump extends ShapedFurnitureBlock {

	public static final AxisAlignedBB SHAPE = FurnitureBounds.builder()
		.widthPixels(3).depthPixels(3).heightPixels(3)
		.centreXPixels(8.5).centreZPixels(7.5).build();

	public ObsideanLump(Material material, String name, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setSoundType(SoundType.STONE);
		this.setHarvestLevel("pickaxe", 1);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected AxisAlignedBB getFurnitureBounds() {
		return SHAPE;
	}

	@Override
	protected boolean rotatesBoundsWithFacing() {
		return false;
	}
}
