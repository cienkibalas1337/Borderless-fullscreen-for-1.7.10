package pl.borderless.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

/** Minecraft.toggleFullscreen (F11): wola BorderlessManager.onToggle(); jesli true -> koniec metody. */
public class BorderlessTransformer implements IClassTransformer {

    @Override
    @SuppressWarnings("unchecked")
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"net.minecraft.client.Minecraft".equals(transformedName)) return bytes;

        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);

        if (cn.version > Opcodes.V1_6) {
            System.out.println("[Borderless] Minecraft class version " + cn.version + " - pomijam hak F11");
            return bytes;
        }

        int hooked = 0;
        for (MethodNode m : (List<MethodNode>) cn.methods) {
            if (!"()V".equals(m.desc)) continue;
            if (!"toggleFullscreen".equals(m.name) && !"func_71352_k".equals(m.name)) continue;

            LabelNode cont = new LabelNode();
            InsnList hook = new InsnList();
            hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "pl/borderless/BorderlessManager", "onToggle", "()Z", false));
            hook.add(new JumpInsnNode(Opcodes.IFEQ, cont));
            hook.add(new InsnNode(Opcodes.RETURN));
            hook.add(cont);
            m.instructions.insert(hook);
            hooked++;
        }
        System.out.println("[Borderless] Hak F11 (toggleFullscreen) wstrzykniety: " + hooked);

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }
}
