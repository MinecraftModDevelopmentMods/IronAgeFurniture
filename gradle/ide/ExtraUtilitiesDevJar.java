import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** LegacyDev renames the SRG methods to MCP names that XU2 already implements in the same class. */
final class ExtraUtilitiesDevJar {
	public static void main(String[] args) throws Exception {
		try (FileSystem jar = FileSystems.newFileSystem(Path.of(args[0]))) {
			Path root = jar.getPath("/com/rwtema/extrautils2");
			removeBridge(root.resolve("compatibility/RecipeCompat.class"), "func_77570_a", "getRecipeSize");
			removeBridge(root.resolve("crafting/NullRecipe.class"), "func_77570_a", "getRecipeSize");
			removeBridge(root.resolve("compatibility/ChunkGeneratorCompat.class"), "func_180513_a", "getStrongholdGen");
		}
	}

	private static void removeBridge(Path path, String srg, String mcp) throws Exception {
		ClassNode node = new ClassNode();
		new ClassReader(Files.readAllBytes(path)).accept(node, 0);

		MethodNode bridge = node.methods.stream().filter(method -> method.name.equals(srg)).findFirst().orElseThrow();
		if (node.methods.stream().noneMatch(method -> method.name.equals(mcp) && method.desc.equals(bridge.desc))) {
			throw new IllegalStateException("Missing " + mcp + bridge.desc + " in " + path);
		}

		node.methods.remove(bridge);
		ClassWriter writer = new ClassWriter(0);
		node.accept(writer);
		Files.write(path, writer.toByteArray());
	}
}
