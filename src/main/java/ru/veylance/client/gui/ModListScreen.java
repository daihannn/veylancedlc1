package ru.veylance.client.gui;
import ru.veylance.client.util.SodiumVideoScreenFactory;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ModListScreen extends BaseMenuScreen {
    private static final Logger logger3;
    private static final float ratio191 = 1040.0F;
    private static final float ratio192 = 680.0F;
    private static final float ratio193 = 440.0F;
    private static final float ratio194 = 200.0F;
    private static final float ratio195 = 32.0F;
    private static final float ratio196 = 286.0F;
    private static final float ratio197 = 50.0F;
    private static final float ratio198 = 224.0F;
    private static final float ratio199 = 46.0F;
    private static final float ratio200 = 810.0F;
    private static final float ratio201 = 472.0F;
    private static final float ratio202 = 356.0F;
    private static final float ratio203 = 976.0F;
    private static final float ratio204 = 438.0F;
    private static final float ratio205 = 10.0F;
    private static final float ratio206 = 476.0F;
    private static final float ratio207 = 78.0F;
    private static final float ratio208 = 88.0F;
    private static final float ratio209 = 48.0F;
    private static final Set tracked6;
    private final List entries17 = new ArrayList();
    private final Map table14 = new HashMap();
    private final Map table15 = new HashMap();
    private final BaseMenuScreen.Scroll scroll2 = new BaseMenuScreen.Scroll();
    private final MenuTextField menuTextField6;
    private float ratio210;

    public ModListScreen(Screen screen) {
        super(Component.literal("Моды"), screen);
        BaseMenuScreen.Scroll scroll = this.scroll2;
        Objects.requireNonNull(this.scroll2);
        this.menuTextField6 = new MenuTextField("Поиск модов", 48, makeRunnable27(scroll));
        this.entries16.add(this.menuTextField6);

        for (ModContainer modContainer : FabricLoader.getInstance().getAllMods()) {
            ModMetadata metadata = modContainer.getMetadata();
            if (!modContainer.getContainingMod().isPresent() && !tracked6.contains(metadata.getId()) && !"builtin".equals(metadata.getType())) {
                this.entries17
                    .add(
                        new ModListScreen.Mod(
                            modContainer, metadata.getId(), metadata.getName(), metadata.getVersion().getFriendlyString(), metadata.getDescription().strip()
                        )
                    );
            }
        }

        this.entries17.sort(Comparator.comparing(((Function)((_p0) -> ModListScreen.readValue435((ModListScreen.Mod)_p0)))));
        this.process39();
    }

    private void process39() {
        List obj;
        try {
            obj = FabricLoader.getInstance().getEntrypointContainers("modmenu", Object.class);
        } catch (Throwable failure) {
            obj = List.of();
        }

        for (EntrypointContainer entrypointContainer : (Iterable<EntrypointContainer>)(Object)(obj)) {
            try {
                Object entrypoint = entrypointContainer.getEntrypoint();
                Method method = entrypoint.getClass().getMethod("getModConfigScreenFactory");
                method.setAccessible(true);
                Object obj2 = method.invoke(entrypoint);
                if (obj2 != null) {
                    Method obj3 = null;

                    for (Method method2 : obj2.getClass().getMethods()) {
                        if (method2.getName().equals("create") && method2.getParameterCount() == 1) {
                            obj3 = method2;
                        }
                    }

                    if (obj3 != null) {
                        obj3.setAccessible(true);
                        this.table14.put(entrypointContainer.getProvider().getMetadata().getId(), makeFunction8(obj3, obj2));
                    }
                }
            } catch (Throwable failure2) {
                logger3.debug("No settings entry for {}", entrypointContainer.getProvider().getMetadata().getId(), failure2);
            }
        }

    }

    private Runnable resolveRunnable(ModListScreen.Mod mod) {
        if (mod.id().equals("viafabricplus")) {
            return makeReturn202(this);
        }

        if (mod.id().equals("sodium")) {
            return makeReturn203(this);
        }

        Function obj = (Function)this.table14.get(mod.id());
        return obj == null ? null : makeRunnable28(this, obj);
    }

    private List resolveList2() {
        String obj = this.menuTextField6.label146.strip().toLowerCase(Locale.ROOT);
        if (obj.isEmpty()) {
            return this.entries17;
        }

        ArrayList obj2 = new ArrayList();

        for (ModListScreen.Mod mod : (Iterable<ModListScreen.Mod>)(Object)(this.entries17)) {
            if (mod.name().toLowerCase(Locale.ROOT).contains(obj) || mod.id().contains(obj)) {
                obj2.add(mod);
            }
        }

        return obj2;
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor graphics, float f, long l) {
        this.panel(graphics, 440.0F, 200.0F, 1040.0F, 680.0F);
        this.title(graphics, "Моды", this.entries17.size() + " " + plural(this.entries17.size(), "мод", "мода", "модов"), 472.0F, 1448.0F, 258.0F);
        this.menuTextField6.draw(graphics, 472.0F, 286.0F, 976.0F, 50.0F, f, l);
        List list = this.resolveList2();
        int i = (list.size() + 1) / 2;
        float f2 = i == 0 ? 0.0F : i * 88.0F - 10.0F;
        this.scroll2.clamp(f2, 438.0F);
        this.scroll2.animate(f);
        guiShapeRenderer16.render184(graphics, 470.0F, 356.0F, 980.0F, 438.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
        boolean flag = MenuTheme.inside(this.ratio144, this.ratio145, 472.0F, 356.0F, 976.0F, 438.0F);

        for (int i2 = 0; i2 < list.size(); i2++) {
            float obj = 472.0F + i2 % 2 * 486.0F;
            float f3 = 356.0F + i2 / 2 * 88.0F - this.scroll2.ratio142;
            ModListScreen.Mod mod = (ModListScreen.Mod)list.get(i2);
            if (!(f3 + 78.0F < 356.0F) && !(f3 > 794.0F)) {
                this.render35(graphics, mod, obj, f3, flag, f, screenRectangle);
            } else {
                this.animate("mod:" + mod.id(), 0.0F, f, 16.0F);
            }
        }

        guiShapeRenderer16.draw37();
        this.ratio210 = MenuTheme.approach(this.ratio210, list.isEmpty() ? 1.0F : 0.0F, f, 9.0F);
        this.emptyNote(graphics, IconRenderer.Set.CLIENT_2, 79, "Ничего не найдено", 960.0F, 575.0F, this.ratio210, l);
        this.scrollbar(graphics, 1444.0F, 356.0F, 438.0F, f2, this.scroll2);
        this.backButton(graphics, 472.0F, 810.0F, 224.0F, 46.0F, f);
    }

    private void render35(GuiGraphicsExtractor graphics, ModListScreen.Mod mod, float f, float f2, boolean flag, float f3, ScreenRectangle screenRectangle) {
        Runnable obj = this.resolveRunnable(mod);
        String str = "mod:" + mod.id();
        float f4 = flag && obj != null ? this.hover(str, f, f2, 476.0F, 78.0F, f3) : this.animate(str, 0.0F, f3, 16.0F);
        int i = MenuTheme.accent();
        guiShapeRenderer16.render191(graphics, f, f2, 476.0F, 78.0F, 16.0F, MenuTheme.mix(150994943, 352321535, f4));
        guiShapeRenderer16.outline(graphics, f, f2, 476.0F, 78.0F, 16.0F, MenuTheme.mix(268435455, MenuTheme.computeIndex11(i, 0.45F), f4), 1.0F);
        float f5 = f + 15.0F;
        float f6 = f2 + 15.0F;
        Identifier id2 = this.icon(mod);
        if (id2 != null) {
            guiShapeRenderer16.render190(graphics, id2, f5, f6, 48.0F, 48.0F, 12.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            guiShapeRenderer16.render191(graphics, f5, f6, 48.0F, 48.0F, 12.0F, MenuTheme.computeIndex11(i, 0.14F));
            guiShapeRenderer16.icon(graphics, "menu-mods", f5 + 13.0F, f6 + 13.0F, 22.0F, MenuTheme.mix(-4998716, i, 0.6F));
        }

        float obj2 = f5 + 48.0F + 14.0F;
        float f7 = f + 476.0F - 16.0F - 20.0F * f4;
        guiShapeRenderer16.render184(graphics, obj2, Math.max(356.0F, f2), Math.max(0.0F, f7 - obj2), Math.max(0.0F, Math.min(794.0F, f2 + 78.0F) - Math.max(356.0F, f2)));
        MenuTheme.text(graphics, face1, mod.name(), obj2, f2 + 31.0F, 16.0F, -657672);
        float f8 = fontRenderer1.width(face1, mod.name(), 16.0F);
        MenuTheme.text(graphics, mod.version(), obj2 + f8 + 8.0F, f2 + 31.0F, 12.0F, -7432797);
        String str2 = obj == null ? (mod.description().isEmpty() ? "Без настроек" : mod.description()) : "Настройки мода";
        int i2 = str2.indexOf(10);
        MenuTheme.text(
            graphics, i2 >= 0 ? str2.substring(0, i2) : str2, obj2, f2 + 53.0F, 12.0F, obj == null ? -7432797 : MenuTheme.mix(-7432797, i, 0.7F)
        );
        guiShapeRenderer16.draw40(screenRectangle);
        if (f4 > 0.01F) {
            float obj3 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(obj3 * f4);
            guiShapeRenderer16.icon(graphics, "menu-arrow", f + 476.0F - 28.0F + 3.0F * f4, f2 + 39.0F - 6.5F, 13.0F, i);
            guiShapeRenderer16.draw41(obj3);
        }

        if (flag && obj != null) {
            this.clickable(f, f2, 476.0F, 78.0F, obj, null);
        }
    }

    private Identifier icon(ModListScreen.Mod mod) {
        if (this.table15.containsKey(mod.id())) {
            return (Identifier)this.table15.get(mod.id());
        }

        Identifier obj = null;

        try {
            Optional iconPath = mod.container().getMetadata().getIconPath(64);
            ModContainer modContainer = mod.container();
            Objects.requireNonNull(modContainer);
            Optional opt = iconPath.flatMap(makeFunction9(modContainer));
            if (opt.isPresent()) {
                try (InputStream inputStream = Files.newInputStream((Path)opt.get())) {
                    NativeImage obj2 = NativeImage.read(inputStream);
                    obj = Identifier.fromNamespaceAndPath("veylance", "mods/" + mod.id().replaceAll("[^a-z0-9_.-]", "_"));
                    this.minecraft.getTextureManager().register(obj, new DynamicTexture(makeSupplier5(mod), obj2));
                }
            }
        } catch (Throwable err) {
            if (!(err instanceof LinkageError) && !(err instanceof Exception)) {
                throw Exceptions.rethrow(err);
            }

            logger3.debug("No icon for {}", mod.id(), err);
            obj = null;
        }

        this.table15.put(mod.id(), obj);
        return obj;

    }

    @Override
    public void removed() {
        for (Identifier id : (Iterable<Identifier>)(Object)(this.table15.values())) {
            if (id != null) {
                this.minecraft.getTextureManager().release(id);
            }
        }

        this.table15.clear();
        super.removed();
    }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        if (!MenuTheme.inside(f, f2, 472.0F, 356.0F, 976.0F, 438.0F)) {
            return false;
        }

        this.scroll2.ratio143 -= (float)d * 88.0F;
        return true;
    }

    private static String lmb_icon_0(ModListScreen.Mod mod) {
        return "Veylance mod icon " + mod.id();
    }

    private void lmb_opener_2(Function func) {
        Screen obj = (Screen)func.apply(this);
        if (obj != null) {
            this.minecraft.gui.setScreen(obj);
        }
    }

    private void lmb_opener_1() {
        Screen obj = SodiumVideoScreenFactory.sodiumVideo(this);
        if (obj != null) {
            this.minecraft.gui.setScreen(obj);
        }
    }

    private void lmb_opener_0() {
        this.minecraft.gui.setScreen(new ProtocolVersionScreen(this));
    }

    private static Screen lmb_collectConfigs_0(Method method, Object obj, Screen screen) {
        try {
            return (Screen)method.invoke(obj, screen);
        } catch (Throwable failure) {
            if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    private static String lmb_new_0(ModListScreen.Mod mod) {
        return mod.name().toLowerCase(Locale.ROOT);
    }

    public static Runnable makeRunnable27(BaseMenuScreen.Scroll scroll) {
        return () -> { scroll.reset(); };
    }

    public static Function<Screen, Screen> makeFunction8(Method method, Object obj) {
        return new ModListScreen.FunctionHandler2(method, obj);
    }

    public static Runnable makeReturn202(ModListScreen modListScreen) {
        return () -> { ModListScreen.writeValue274(modListScreen); };
    }

    public static Runnable makeReturn203(ModListScreen modListScreen) {
        return () -> { ModListScreen.writeValue275(modListScreen); };
    }

    public static Runnable makeRunnable28(ModListScreen modListScreen, Function func) {
        return () -> { ModListScreen.writeValue276(modListScreen, func); };
    }

    public static Function<String, Optional> makeFunction9(ModContainer modContainer) {
        return (_p0) -> modContainer.findPath((String)_p0);
    }

    public static Supplier<String> makeSupplier5(ModListScreen.Mod mod) {
        return () -> ModListScreen.readValue437(mod);
    }

    public static String readValue435(ModListScreen.Mod mod) {
        return lmb_new_0(mod);
    }

    public static Screen readValue436(Method method, Object obj, Screen screen) {
        return lmb_collectConfigs_0(method, obj, screen);
    }

    public static void writeValue274(ModListScreen modListScreen) {
        modListScreen.lmb_opener_0();
    }

    public static void writeValue275(ModListScreen modListScreen) {
        modListScreen.lmb_opener_1();
    }

    public static void writeValue276(ModListScreen modListScreen, Function func) {
        modListScreen.lmb_opener_2(func);
    }

    public static String readValue437(ModListScreen.Mod mod) {
        return lmb_icon_0(mod);
    }

    @Override
    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return super.shouldCloseOnEsc();
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    @Override
    public boolean isInputCaptured() {
        return super.isInputCaptured();
    }

    @Override
    public boolean capturesInput() {
        return super.capturesInput();
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseScrolled(double d3, double d, double d2, double d4) {
        return super.mouseScrolled(d3, d, d2, d4);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    @Override
    public void added() {
        super.added();
    }

    static {
        Logger logger = LogUtils.getLogger();
        logger3 = logger;
        Set set = Set.of("java", "minecraft", "fabricloader", "mixinextras", "veylance");
        tracked6 = set;
    }

    public record Mod(ModContainer container, String id, String name, String version, String description) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, ModListScreen.Mod.class, "container;id;name;version;description", "1:container\n1:id\n1:name\n1:version\n1:description"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, ModListScreen.Mod.class, "container;id;name;version;description", "1:container\n1:id\n1:name\n1:version\n1:description"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, ModListScreen.Mod.class, "container;id;name;version;description", "1:container\n1:id\n1:name\n1:version\n1:description"
            );
        }
    }

    public static final class FunctionHandler2 implements Function {
        private final Method capture0;
        private final Object capture1;

        public FunctionHandler2(Method method, Object obj) {
            this.capture0 = method;
            this.capture1 = obj;
        }

        @Override
        public Object apply(Object obj) {
            return ModListScreen.readValue436(this.capture0, this.capture1, (Screen)obj);
        }
    }

}
