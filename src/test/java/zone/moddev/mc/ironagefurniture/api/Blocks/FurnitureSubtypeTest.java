package zone.moddev.mc.ironagefurniture.api.Blocks;

import static org.junit.Assert.*;

import org.junit.BeforeClass;
import org.junit.Test;

import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;
import zone.moddev.mc.skysfurniturecore.api.block.CabinetBlock;
import zone.moddev.mc.skysfurniturecore.api.block.JoinedStorageBlock;
import zone.moddev.mc.skysfurniturecore.api.block.ProduceFurnitureBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.MultiPartChairBlock;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;

public class FurnitureSubtypeTest {

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void concreteDesignsInheritTheirMechanismsDirectlyFromCore() {
		for (Class<?> type : new Class<?>[] {SingleWoodBed.class, DoubleWoodBed.class,
				SingleCanopyBed.class, DoubleCanopyBed.class}) {
			assertSame(MultipartBedBlock.class, type.getSuperclass());
		}
		assertSame(MultiPartChairBlock.class, WingbackChair.class.getSuperclass());
		assertSame(MultiPartChairBlock.class, ThroneChair.class.getSuperclass());
		assertSame(ChairBlock.class, ShortStool.class.getSuperclass());
		assertSame(ChairBlock.class, TallStool.class.getSuperclass());
		assertSame(ChairBlock.class, ShieldChair.class.getSuperclass());
		assertSame(zone.moddev.mc.skysfurniturecore.api.lighting.FallingLampBlock.class, LightSourceLava.class.getSuperclass());
		assertSame(zone.moddev.mc.skysfurniturecore.api.lighting.SealedLightMountBlock.class, LightSourceSconceLavaFloor.class.getSuperclass());
		assertSame(zone.moddev.mc.skysfurniturecore.api.lighting.WallSealedLightMountBlock.class, LightSourceSconceLavaWall.class.getSuperclass());
		assertSame(ProduceFurnitureBlock.class, ProduceTray.class.getSuperclass());
		assertSame(ProduceFurnitureBlock.class, ProduceRack.class.getSuperclass());
		assertSame(CabinetBlock.class, HalfCabinet.class.getSuperclass());
		assertSame(JoinedStorageBlock.class, HalfDrawerUnit.class.getSuperclass());
		assertNotSame(SingleWoodBed.FRAME, DoubleWoodBed.FRAME);
		assertNotSame(SingleCanopyBed.FRAME, DoubleCanopyBed.FRAME);
		assertNotSame(WingbackChair.FRAME, ThroneChair.FRAME);
	}

	@Test
	public void obsoleteFamilyAdaptersAreNotLeftOnTheRuntimeClasspath() {
		for (String name : new String[] {"DoubleCanopyBedRight", "BedDesigns", "MultiBlockBed", "MultiBlockWoodBed", "MultiBlockChair", "Stool", "ProduceFurniture"}) {
			assertNull(name, getClass().getClassLoader().getResource("zone/moddev/mc/ironagefurniture/api/Blocks/" + name + ".class"));
		}
		assertNull(getClass().getClassLoader().getResource("zone/moddev/mc/ironagefurniture/api/Enumerations/ChairPart.class"));
	}

	@Test
	public void independentChairPartsKeepEveryPreviousMetadataValue() {
		Block[] chairs = {new WingbackChair(Material.WOOD, "wing", 10, 2), new ThroneChair(Material.WOOD, "throne", 10, 3)};
		String[] names = {"lower", "middle", "upper", "lower"};
		for (Block chair : chairs) {
			for (int metadata = 0; metadata < 16; metadata++) {
				IBlockState state = chair.getStateFromMeta(metadata);
				assertEquals(metadata < 12 ? metadata : metadata % 4, chair.getMetaFromState(state));
				assertTrue(state.toString().contains("part=" + names[metadata / 4]));
			}
		}
		assertNotEquals(WingbackChair.PART.getValueClass(), ThroneChair.PART.getValueClass());
	}
}
