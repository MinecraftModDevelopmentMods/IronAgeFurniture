import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** LegacyDev maps PacketBuffer.func_150792_a to readVarInt, making PacketCustom's virtual call recursive. */
final class CodeChickenDevJar {
	public static void main(String[] args) throws Exception {
		try (FileSystem jar = FileSystems.newFileSystem(Path.of(args[0]))) {
			Path path = jar.getPath("/codechicken/lib/packet/PacketCustom.class");
			ClassNode node = new ClassNode();
			new ClassReader(Files.readAllBytes(path)).accept(node, 0);

			if (!"net/minecraft/network/PacketBuffer".equals(node.superName)) {
				throw new IllegalStateException("Unexpected PacketCustom superclass " + node.superName);
			}

			MethodNode reader = node.methods.stream()
				.filter(method -> method.name.equals("readVarInt") && method.desc.equals("()I"))
				.findFirst().orElseThrow();

			// The mapped PacketBuffer already implements the same public method. Inherit it directly.
			AbstractInsnNode[] code = Arrays.stream(reader.instructions.toArray())
				.filter(instruction -> instruction.getOpcode() >= 0).toArray(AbstractInsnNode[]::new);
			if (code.length != 3 || code[0].getOpcode() != Opcodes.ALOAD || code[2].getOpcode() != Opcodes.IRETURN
					|| !(code[1] instanceof MethodInsnNode call) || call.getOpcode() != Opcodes.INVOKEVIRTUAL
					|| !call.owner.equals(node.name) || !call.name.equals("func_150792_a") || !call.desc.equals(reader.desc)) {
				throw new IllegalStateException("Unexpected PacketCustom.readVarInt bridge");
			}

			node.methods.remove(reader);
			ClassWriter writer = new ClassWriter(0);
			node.accept(writer);
			Files.write(path, writer.toByteArray());
		}
	}
}
