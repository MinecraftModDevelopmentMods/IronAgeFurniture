package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.block.ConnectedRackBlock;

import net.minecraft.block.material.Material;


public abstract class RackBlock extends ConnectedRackBlock {
	protected RackBlock(Material materialIn, float resistance, float hardness) {
		super(materialIn, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

}
