package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.GroupedLightMountBlock;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;

/** Both torches share one holder and drop separately from its metal frame. */
public class LightSourceSconceTorchFloorTwin extends GroupedLightMountBlock {

	private final LightDefinition lightDefinition;

	public LightSourceSconceTorchFloorTwin(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(LightSourceSconceTorchFloor.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_floor_torch_twin"))
			.brightness(15)
			.contentCount(2)
			.capacity(2)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.CONTENT, () -> Blocks.TORCH)
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_TORCH_TWIN))
			.link(Link.LIT, () -> block(LightVariant.SCONCE_FLOOR_TORCH_TWIN))
			.link(Link.UNLIT, () -> block(LightVariant.SCONCE_FLOOR_TORCH_TWIN_UNLIT))
			.link(Link.EXTRA, () -> block(LightVariant.SCONCE_FLOOR_TORCH_TWIN))
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
			.useItem(stack -> stack.getItem() == Items.WATER_BUCKET, Link.UNLIT)
			.build();
	}

	@Override
	protected LightDefinition getLightDefinition() {
		return this.lightDefinition;
	}

	@Override
	protected LightAppearance getLightAppearance() {
		return IafLightAppearance.INSTANCE;
	}
}
