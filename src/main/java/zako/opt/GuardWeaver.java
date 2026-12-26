package zako.opt;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.Generated;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class GuardWeaver implements Opcodes {
    private static final String OPERATION = "Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;";
    private static final Set<String> WRAPPED = ConcurrentHashMap.newKeySet();
    private static final Set<String> HOT = Set.of("zakoopt$earlyCull", "zakoopt$renderType", "zakoopt$release");

    public static void weave(ClassNode target, String mixinClass, IMixinInfo mixin) {
        if (!mixinClass.contains(".mixin.entity.") && !mixinClass.contains(".mixin.particle.")) {
            Set<String> own = (Set<String>)mixin.getClassNode(0).methods.stream().map(((Function)((_p0) -> GuardWeaver.lmb_weave_0((MethodNode)_p0)))).filter(((Predicate)((_p0) -> GuardWeaver.lmb_weave_1((String)_p0)))).collect(Collectors.toSet());

            for (MethodNode m : List.copyOf(target.methods)) {
                int at = m.name.indexOf("zakoopt$");
                String merged = mergedFrom(m);
                if (at >= 0
                    && own.contains(m.name.substring(at))
                    && !HOT.contains(m.name.substring(at))
                    && (merged == null || merged.equals(mixinClass))
                    && !m.desc.contains("Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;")
                    && (m.access & 1280) == 0
                    && m.instructions.size() != 0
                    && WRAPPED.add(target.name + "." + m.name + m.desc)) {
                    wrap(target, m, mixinClass, m.name.substring(at), sugared(m));
                }
            }
        }
    }

    private static String mergedFrom(MethodNode m) {
        if (m.invisibleAnnotations != null) {
            for (AnnotationNode a : m.invisibleAnnotations) {
                if (a.desc.equals("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;")) {
                    for (int i = 0; i + 1 < a.values.size(); i += 2) {
                        if ("mixin".equals(a.values.get(i))) {
                            return (String)a.values.get(i + 1);
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean sugared(MethodNode m) {
        int params = (m.access & 8) != 0 ? 0 : 1;

        for (Type t : Type.getArgumentTypes(m.desc)) {
            params += t.getSize();
        }

        Set<Integer> stored = new HashSet<>();

        for (AbstractInsnNode insn : m.instructions) {
            if (insn instanceof VarInsnNode v && v.var >= params) {
                if (v.getOpcode() >= 21 && v.getOpcode() <= 25 && !stored.contains(v.var)) {
                    return true;
                }

                stored.add(v.var);
            } else if (insn instanceof IincInsnNode i && i.var >= params && !stored.contains(i.var)) {
                return true;
            }
        }

        return false;
    }

    private static void wrap(ClassNode c, MethodNode m, String mixinClass, String name, boolean inPlace) {
        boolean isStatic = (m.access & 8) != 0;
        boolean itf = (c.access & 512) != 0;
        Type ret = Type.getReturnType(m.desc);
        Type[] args = Type.getArgumentTypes(m.desc);
        int[] slots = new int[args.length];
        int slot = isStatic ? 0 : 1;

        for (int i = 0; i < args.length; i++) {
            slots[i] = slot;
            slot += args[i].getSize();
        }

        int access = 4098 | (isStatic ? 8 : 0);
        boolean fallsBack = ret.getSort() == 0 || args.length > 0 && args[0].equals(ret);
        if (fallsBack) {
            MethodNode fallback = new MethodNode(access, m.name + "$fallback", m.desc, null, null);
            fallback.instructions = fallback(args, slots, ret);
            fallback.maxStack = 2;
            fallback.maxLocals = slot;
            c.methods.add(fallback);
        }

        LabelNode start = new LabelNode();
        LabelNode end = new LabelNode();
        LabelNode handler = new LabelNode();
        InsnList w = new InsnList();
        if (inPlace) {
            m.instructions.insert(start);
            m.instructions.add(end);
        } else {
            MethodNode body = new MethodNode(access, m.name + "$body", m.desc, null, m.exceptions.toArray(new String[0]));
            body.instructions = m.instructions;
            body.tryCatchBlocks = m.tryCatchBlocks;
            body.localVariables = m.localVariables;
            body.visibleLocalVariableAnnotations = m.visibleLocalVariableAnnotations;
            body.invisibleLocalVariableAnnotations = m.invisibleLocalVariableAnnotations;
            body.maxStack = m.maxStack;
            body.maxLocals = m.maxLocals;
            c.methods.add(body);
            m.instructions = new InsnList();
            m.tryCatchBlocks = new ArrayList<>();
            m.localVariables = null;
            m.visibleLocalVariableAnnotations = null;
            m.invisibleLocalVariableAnnotations = null;
            w.add(start);
            call(w, c, body.name, m.desc, isStatic, itf, args, slots);
            w.add(new InsnNode(ret.getOpcode(172)));
            w.add(end);
        }

        w.add(handler);
        if (!fallsBack) {
            w.add(new InsnNode(89));
        }

        w.add(new LdcInsnNode(mixinClass));
        w.add(new LdcInsnNode(name));
        w.add(new MethodInsnNode(184, "zako/opt/Guard", "fail", "(Ljava/lang/Throwable;Ljava/lang/String;Ljava/lang/String;)V", false));
        if (fallsBack) {
            call(w, c, m.name + "$fallback", m.desc, isStatic, itf, args, slots);
            w.add(new InsnNode(ret.getOpcode(172)));
        } else {
            w.add(new InsnNode(191));
        }

        m.instructions.add(w);
        m.tryCatchBlocks.add(new TryCatchBlockNode(start, end, handler, "java/lang/RuntimeException"));
        m.tryCatchBlocks.add(new TryCatchBlockNode(start, end, handler, "java/lang/LinkageError"));
        m.maxStack = Math.max(m.maxStack, slot + 4);
        m.maxLocals = Math.max(m.maxLocals, slot);
    }

    private static void call(InsnList w, ClassNode c, String method, String desc, boolean isStatic, boolean itf, Type[] args, int[] slots) {
        if (!isStatic) {
            w.add(new VarInsnNode(25, 0));
        }

        for (int i = 0; i < args.length; i++) {
            w.add(new VarInsnNode(args[i].getOpcode(21), slots[i]));
        }

        w.add(new MethodInsnNode(isStatic ? 184 : 183, c.name, method, desc, itf));
    }

    private static InsnList fallback(Type[] args, int[] slots, Type ret) {
        InsnList h = new InsnList();
        if (ret.getSort() != 0) {
            h.add(new VarInsnNode(args[0].getOpcode(21), slots[0]));
        }

        h.add(new InsnNode(ret.getOpcode(172)));
        return h;
    }

    @Generated
    private GuardWeaver() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_weave_1(String n) {
        return n.startsWith("zakoopt$");
    }

    private static String lmb_weave_0(MethodNode m) {
        return m.name;
    }

}
