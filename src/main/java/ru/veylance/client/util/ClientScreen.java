package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.gui.BaseMenuScreen;
import ru.veylance.client.gui.ClickGuiColorPicker;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.gui.ClickGuiSettings;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.config.ConfigProfileStore;
import ru.veylance.client.cosmetic.CosmeticIconCache;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.cosmetic.CosmeticProxyBackgroundSwitches;
import ru.veylance.client.gui.CustomFontAtlasCache;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.gui.MenuTheme;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.cosmetic.ProceduralKnifeModels;
import ru.veylance.client.account.ProxyConnectivityTest;
import ru.veylance.client.account.ProxyManager;
import ru.veylance.client.gui.ProxyScreen;
import ru.veylance.client.script.ScriptRepository;
import ru.veylance.client.api.SoundCloudPlayer;
import ru.veylance.client.api.SoundCloudWave;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.Blaze3D;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

public final class ClientScreen {
    private final ClickGuiScreen clickGuiScreen1;
    private GuiGraphicsExtractor guiGraphicsExtractor3;
    private float ratio457;
    private long stamp76;
    private final Map table33 = new HashMap();
    public InlineTextField inlineTextField9;
    private final InlineTextField inlineTextField10 = new InlineTextField("Написать в #global", 400, ((Runnable)(() -> { ClientScreen.writeValue694(); })));
    private final InlineTextField configName = new InlineTextField("Название конфига", 24, () -> {});
    private final InlineTextField inlineTextField11 = new InlineTextField("Код обмена", 262144, ((Runnable)(() -> { ClientScreen.writeValue695(); })));
    private final InlineTextField inlineTextField12 = new InlineTextField("client_id или ссылка с ним", 400, ((Runnable)(() -> { ClientScreen.writeValue696(); })));
    private final InlineTextField inlineTextField13 = new InlineTextField("0", 12, ((Runnable)(() -> { ClientScreen.writeValue697(); })));
    private String label221 = "";
    private String label223 = "";
    private String label224 = ClientChatService.CHANNELS[0];
    private String label225 = "";
    private long stamp77;
    private AutoBuyManager.Entry entry124;
    private int count255;
    private int count256;
    private int count257 = -1;
    private float ratio458 = 180.0F;
    private float ratio459;
    public static final float ratio460 = 620.0F;
    public static final float ratio461 = 46.0F;
    private final Map table34 = new HashMap();
    private final Map table35 = new HashMap();
    private final Map table36 = new HashMap();
    private final List entries37 = new ArrayList();
    private float ratio462 = 24.0F;
    private Runnable runnable3;
    private final InlineTextField inlineTextField14 = new InlineTextField("Поиск треков", 80, ((Runnable)(() -> { ClientScreen.writeValue698(); })));
    private final UiComponent8 cls_0354 = new UiComponent8();
    private int count258;
    private long stamp78;
    private boolean enabled81;
    private static final int count259 = 16;
    private float ratio463;
    private float ratio464;
    private float ratio465;
    private float ratio466;
    private int count260;
    private static final int[][] countArray12;
    private static final int[][] countArray13;
    private BackgroundClientManager.Bot bot20;
    private long stamp79;
    private static final int[] countArray14;
    private boolean enabled82;
    private boolean enabled83;
    private final Map table37 = new IdentityHashMap();
    private static final float ratio467 = 0.26F;
    private MacroManager.Macro macro1;
    private MacroManager.Macro macro3;
    private MacroManager.Step step1;
    private final InlineTextField inlineTextField15 = new InlineTextField("Название", 40, makeRunnable124(this));
    private final InlineTextField inlineTextField16 = new InlineTextField("Значение", 120, makeRunnable125(this));
    private static final float ratio468 = 22.0F;
    private static final String[] labelArray31;
    private int count261;
    private String label226 = "";
    private String label227 = "";
    private float[] ratioArray33;
    private long stamp80;
    private static final DateTimeFormatter dateTimeFormatter1;
    private static final DateTimeFormatter dateTimeFormatter5;
    private List entries38;
    private final Map table38 = new HashMap();
    private static final float ratio469 = 148.0F;
    private float[] ratioArray34;
    private boolean enabled84;
    private String label229 = "";
    private List entries39 = List.of();
    private static final List entries40;
    private int count262 = Integer.MIN_VALUE;
    private boolean enabled85;
    private final Object[] stateArray = new Object[]{null, null, 0L};
    private final Set tracked9 = new HashSet();
    private final InlineTextField inlineTextField17 = new InlineTextField("Поиск людей и сообщений", 64, ((Runnable)(() -> { ClientScreen.writeValue701(); })));
    private String label230 = "";
    private static final Pattern pattern1;
    private String label231 = "";
    private final InlineTextField inlineTextField18 = new InlineTextField("Ник бота…", 200, ((Runnable)(() -> { ClientScreen.writeValue702(); })));
    private BackgroundClientManager.Bot bot21;

    public ClientScreen(ClickGuiScreen clickGuiScreen) {
        this.clickGuiScreen1 = clickGuiScreen;
    }

    private void status(String str) {
        this.label225 = str;
        this.stamp77 = System.nanoTime();
    }

    private float compute53(String str, String str2, String str3, String str4, float f, float f2, float f3, ClientContractBody body) {
        this.clickGuiScreen1.surface(this.guiGraphicsExtractor3, f, f2, f3, 620.0F, 12.0F);
        boolean headerless = str.equals("co.preview") || str.equals("co.grid") || str.equals("sc.edit");
        if (!headerless) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 6, f2 + 6, f3 - 12, 34, UiDrawing.r(8), UiDrawing.accent(0.07F));
        WidgetDrawing.drawWidgetIcon(this.guiGraphicsExtractor3, str3, f + 21.0F, f2 + 23.0F, 14.0F, UiDrawing.accent());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, str2, 13.0F, f3 - 110.0F), f + 36.0F, f2 + 23.0F, 13.0F, UiDrawing.computeIndex47());
        if (str4 != null) {
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, str4, f + f3 - 14.0F, f2 + 23.5F, 11.0F, UiDrawing.mute());
        }

        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 12.0F, f2 + 46.0F - 1.0F, f3 - 24.0F, 1.0F, 0.0F, UiDrawing.line());
        }
        float f4 = this.table36.containsKey(str)
            ? Math.clamp((Float)this.table35.getOrDefault(str, 0.0F), 0.0F, (Float)this.table36.get(str))
            : Math.max(0.0F, (Float)this.table35.getOrDefault(str, 0.0F));
        this.table35.put(str, f4);
        float f5 = UiDrawing.approach((Float)this.table34.getOrDefault(str, 0.0F), f4, this.ratio457, 16.0F);
        this.table34.put(str, f5);
        ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        float f6 = f2 + (headerless ? 0 : 46.0F);
        float f7 = f2 + 620.0F;
        UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, f, f6, f3, f7 - f6);
        int i = this.clickGuiScreen1.regionMark();
        float f8 = body.draw(f + 4.0F, f6 + 6.0F - f5, f3 - 8.0F);
        UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        this.clickGuiScreen1.clipRegions(i, f6, f7);
        this.table36.put(str, Math.max(0.0F, f8 + 12.0F - (f7 - f6)));
        this.entries37.add(new Object[]{str, f, f6, f3, f7 - f6});
        this.ratio459 = Math.max(this.ratio459, 620.0F);
        return f3;
    }

    public void restoreScrolls(Map map) {
        map.forEach(makeBiConsumer4(this));
    }

    public Map scrollPositions() {
        return this.table35;
    }

    public void scroll(float f, float f2, float f3) {
        for (Object[] args : (Iterable<Object[]>)(Object)(this.entries37)) {
            if (UiDrawing.check20(f, f2, (Float)args[1], (Float)args[2], (Float)args[3], (Float)args[4])) {
                String obj = (String)args[0];
                this.table35.put(obj, Math.clamp((Float)this.table35.getOrDefault(obj, 0.0F) - f3 * 48.0F, 0.0F, (Float)this.table36.getOrDefault(obj, 0.0F)));
                return;
            }
        }
    }

    private float compute55(
        String str,
        float f,
        float f2,
        float f3,
        String str2,
        String str3,
        boolean flag,
        boolean flag2,
        Consumer consumer,
        Consumer consumer2,
        Runnable task,
        Runnable task2,
        boolean flag3
    ) {
        float obj = str3 == null ? 30.0F : 40.0F;
        float f4 = this.clickGuiScreen1.hover("cp.row." + str, f, f2, f3, obj, this.ratio457);
        float f5 = this.clickGuiScreen1.anim("cp.sel." + str, flag2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
        if (Math.max(f5, f4) > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, obj, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex18(), Math.max(f5, 0.5F * f4)));
        }

        float obj2 = f2 + obj / 2.0F;
        float f6 = f + 8.0F;
        if (consumer != null) {
            consumer.accept(new float[]{f6, obj2});
            f6 += this.ratio462;
        } else {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f6, obj2 - 2.5F, 5.0F, 5.0F, 2.5F, flag ? UiDrawing.accent() : UiDrawing.line());
            f6 += 13.0F;
        }

        FontRenderer.Face obj3 = flag3 ? UiDrawing.face18 : (!flag && !flag2 ? UiDrawing.face15 : UiDrawing.face16);
        float f7 = f3 - (f6 - f) - 70.0F;
        UiDrawing.compute16(
            this.guiGraphicsExtractor3,
            "cp.row.name." + str,
            obj3,
            UiDrawing.resolveLabel5(obj3, str2, 12.0F, f7),
            f6,
            str3 == null ? obj2 : obj2 - 7.0F,
            12.0F,
            !flag && !flag2 ? UiDrawing.computeIndex43() : UiDrawing.computeIndex47()
        );
        if (str3 != null) {
            UiDrawing.measure11(
                this.guiGraphicsExtractor3, "cp.row.sub." + str, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str3, 11.0F, f7), f6, obj2 + 8.0F, 11.0F, UiDrawing.mute()
            );
        }

        if (consumer2 != null) {
            consumer2.accept(new float[]{f + f3 - 8.0F, obj2});
        }

        if (task != null || task2 != null) {
            this.clickGuiScreen1.clickable(f, f2, f3, obj, task, task2);
        }

        return obj + 1.0F;
    }

    private float compute57(String str, float f, float f2) {
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face18, str, f + 8.0F, f2 + 8.0F + 6.5F, 10.0F, UiDrawing.mute());
        return 25.0F;
    }

    private void draw17(String str, String str2, float f, float f2, float f3) {
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str, f, f2, 12.0F, UiDrawing.computeIndex47());
        if (str2 != null) {
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face18, str2, f + f3, f2, 11.0F, UiDrawing.computeIndex43());
        }
    }

    private void slider(String str, float f, float f2, float f3, float f4, Consumer consumer) {
        float obj = this.clickGuiScreen1.anim("cp.sl." + str, Math.max(0.0F, Math.min(1.0F, f4)), this.ratio457, 22.0F);
        float f5 = this.clickGuiScreen1.hover("cp.slh." + str, f - 4.0F, f2 - 2.0F, f3 + 8.0F, 16.0F, this.ratio457);
        UiDrawing.slider(this.guiGraphicsExtractor3, f, f2 + 6.0F, f3, obj, f5, 3.0F, 12.0F);
        this.clickGuiScreen1.clickable(f - 6.0F, f2 - 4.0F, f3 + 12.0F, 20.0F, makeRunnable127(this, consumer, f, f3), null);
    }

    private void actionSurface(float x, float y, float width, float height, float hover, boolean primary) {
        var renderer = UiDrawing.guiShapeRenderer20;
        int ink = UiDrawing.computeIndex47();
        float radius = Math.min(height/2, UiDrawing.r(10));
        int fill = primary ? UiDrawing.computeIndex30(hover)
            : UiDrawing.blendColor3(ink, 0.065F + 0.055F*hover);
        renderer.render191(this.guiGraphicsExtractor3,x,y,width,height,radius,fill);
        renderer.outline(this.guiGraphicsExtractor3,x,y,width,height,radius,
            UiDrawing.blendColor3(ink,0.06F + 0.1F*hover),1);
    }

    private void configHint(float x, float y, float w, String icon, String title, String hint) {
        var g = this.guiGraphicsExtractor3;
        float cx = x + w/2;
        UiDrawing.guiShapeRenderer20.render191(g,x,y,w,144,UiDrawing.r(12),UiDrawing.blendColor3(UiDrawing.computeIndex47(),0.038F));
        UiDrawing.guiShapeRenderer20.render191(g,cx-20,y+20,40,40,UiDrawing.r(12),UiDrawing.accent(0.13F));
        WidgetDrawing.drawWidgetIcon(g,icon,cx,y+40,18,UiDrawing.accent());
        UiDrawing.measure8(g,UiDrawing.face16,title,cx,y+84,14,UiDrawing.computeIndex47());
        UiDrawing.measure8(g,UiDrawing.face15,UiDrawing.resolveLabel5(UiDrawing.face15,hint,12,w-20),cx,y+108,12,UiDrawing.computeIndex43());
    }

    private float compute33(String str, float f, float f2, float f3, String str2, String str3, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.btn." + str, f, f2, f3, 30.0F, this.ratio457);
        this.actionSurface(f,f2,f3,30,obj,flag);

        int obj2 = flag ? UiDrawing.computeIndex36() : UiDrawing.computeIndex47();
        float f4 = (str3 == null ? 0.0F : UiDrawing.width(UiDrawing.face16, str3, 12.0F)) + (str2 == null ? 0 : 12 + (str3 == null ? 0 : 6));
        float f5 = f + (f3 - f4) / 2.0F;
        if (str2 != null) {
            UiDrawing.icon(this.guiGraphicsExtractor3, str2, f5, f2 + 9.0F, 12.0F, obj2);
            f5 += 18.0F;
        }

        if (str3 != null) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, str3, f5, f2 + 15.0F, 12.0F, obj2);
        }

        this.clickGuiScreen1.clickable(f, f2, f3, 30.0F, task, null);
        return 30.0F;
    }

    private void draw21(String str, String[] strings, int i, float f, float f2, float f3, IntConsumer intConsumer) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 26.0F, UiDrawing.r(7.0F), UiDrawing.computeIndex18());
        float f4 = (f3 - 4.0F - 2 * (strings.length - 1)) / strings.length;
        float f5 = this.clickGuiScreen1.anim("cp.seg." + str, i, this.ratio457, 16.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 2.0F + f5 * (f4 + 2.0F), f2 + 2.0F, f4, 22.0F, 5.0F, UiDrawing.accent());

        for (int i2 = 0; i2 < strings.length; i2++) {
            float obj = f + 2.0F + i2 * (f4 + 2.0F);
            float f6 = Math.max(0.0F, 1.0F - Math.abs(f5 - i2));
            float f7 = this.clickGuiScreen1.hover("cp.seg." + str + i2, obj, f2 + 2.0F, f4, 22.0F, this.ratio457);
            UiDrawing.measure8(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, strings[i2], 11.0F, f4 - 4.0F),
                obj + f4 / 2.0F,
                f2 + 13.0F,
                11.0F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f7), UiDrawing.computeIndex36(), f6)
            );
            this.clickGuiScreen1.clickable(obj, f2 + 2.0F, f4, 22.0F, makeRunnable128(intConsumer, i2), null);
        }
    }

    private void draw12(InlineTextField inlineTextField, String str, float f, float f2, float f3, float f4, boolean flag, String str2, Runnable task) {
        float obj = this.clickGuiScreen1.anim("cp.f." + str, inlineTextField.focused ? 1.0F : 0.0F, this.ratio457, 16.0F);
        float f5 = this.clickGuiScreen1.hover("cp.fh." + str, f, f2, f3, f4, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f4, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.03F * f5));
        UiDrawing.guiShapeRenderer20
            .outline(
                this.guiGraphicsExtractor3,
                f,
                f2,
                f3,
                f4,
                7.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * f5), UiDrawing.blendColor3(UiDrawing.accent(), 0.55F), obj),
                1.0F
            );
        float f6 = f + 10.0F;
        if (str2 != null) {
            UiDrawing.icon(this.guiGraphicsExtractor3, str2, f6, f2 + f4 / 2.0F - 6.0F, 12.0F, UiDrawing.mute());
            f6 += 18.0F;
        }

        inlineTextField.draw(this.guiGraphicsExtractor3, f6, f2 + f4 / 2.0F, f + f3 - 10.0F - f6, 12.0F, UiDrawing.computeIndex47(), UiDrawing.mute(), this.ratio457, this.stamp76);
        ClickGuiScreen clickGuiScreen = this.clickGuiScreen1;
        Runnable task2 = makeRunnable129(this, inlineTextField, task);
        Objects.requireNonNull(inlineTextField);
        clickGuiScreen.clickable(f, f2, f3, f4, task2, makeRunnable130(inlineTextField));
    }

    public void blur() {
        for (InlineTextField inlineTextField : new InlineTextField[]{this.inlineTextField10, this.inlineTextField11, this.inlineTextField12, this.inlineTextField13, this.inlineTextField15, this.inlineTextField16, this.inlineTextField14, this.inlineTextField18}) {
            inlineTextField.focused = false;
        }

        if (this.cls_0354.enabled79) {
            this.cls_0354.enabled79 = false;
            if (this.cls_0354.enabled80) {
                this.cls_0354.save();
            }
        }

        this.inlineTextField9 = null;
        this.enabled85 = false;
    }

    public boolean keyPressed(KeyEvent keyEvent) {
        if (this.enabled85) {
            this.enabled85 = false;
            int i = keyEvent.key();
            CosmeticManager.INSTANCE.apply5(i != 41 && i != 42 ? i : -1);
            return true;
        }

        if (this.macro3 != null) {
            int obj3 = keyEvent.key();
            if (obj3 == 41) {
                this.macro3 = null;
                return true;
            }

            if (obj3 != 225 && obj3 != 229 && obj3 != 224 && obj3 != 228 && obj3 != 226 && obj3 != 230) {
                if (obj3 != 42 && obj3 != 76) {
                    int obj2 = keyEvent.modifiers();
                    this.macro3.key = obj3;
                    this.macro3.shift = (obj2 & 1) != 0;
                    this.macro3.ctrl = (obj2 & 2) != 0;
                    this.macro3.alt = (obj2 & 4) != 0;
                } else {
                    this.macro3.key = -1;
                }

                MacroManager.INSTANCE.save();
                this.macro3 = null;
                return true;
            } else {
                return true;
            }
        } else if (this.cls_0354.enabled79) {
            if (keyEvent.key() == 41) {
                this.blur();
                return true;
            } else {
                this.cls_0354.keyPressed(keyEvent);
                return true;
            }
        } else if (this.inlineTextField9 != null && this.inlineTextField9.focused) {
            int obj = keyEvent.key();
            if (obj == 41) {
                this.blur();
                return true;
            }

            if (obj != 40 && obj != 88) {
                this.inlineTextField9.keyPressed(keyEvent, Minecraft.getInstance());
                return true;
            }

            if (this.runnable3 != null) {
                this.runnable3.run();
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.inlineTextField9 == this.inlineTextField10 && VeylanceApiClient.computeIndex67() > 0) {
            return true;
        } else if (this.cls_0354.enabled79) {
            this.cls_0354.charTyped(characterEvent);
            return true;
        } else {
            return this.inlineTextField9 != null && this.inlineTextField9.focused && this.inlineTextField9.charTyped(characterEvent);
        }
    }

    public boolean typing() {
        return this.enabled85 || this.macro3 != null || this.cls_0354.enabled79 || this.inlineTextField9 != null && this.inlineTextField9.focused;
    }

    public boolean scrollCode(float f, float f2, double d) {
        if (this.count260 != 0 && UiDrawing.check20(f, f2, this.ratio463, this.ratio464, this.ratio465, this.ratio466)) {
            int obj = Math.max(1, (int)Math.round(Math.abs(d) * 3.0));
            int i = Math.clamp(this.count258 + (d < 0.0 ? obj : -obj), 0, this.count260);
            if (i == this.count258) {
                return false;
            }

            this.count258 = i;
            return true;
        } else {
            return false;
        }
    }

    private void draw28(String str, float[] floats, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.anim("cp.tg." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.toggle(this.guiGraphicsExtractor3, floats[0] - 24.0F, floats[1] - 7.0F, 24.0F, 14.0F, obj, 0.0F);
        this.clickGuiScreen1.clickable(floats[0] - 28.0F, floats[1] - 10.0F, 32.0F, 20.0F, task, null);
    }

    private int[] computeIndex57(float f, float f2) {
        int obj = Math.max(0, Math.min(this.cls_0354.entries36.size() - 1, this.count258 + (int)Math.floor((this.clickGuiScreen1.ratio377 - f - 12.0F + 3.0F) / 22.0F)));
        String str = (String)this.cls_0354.entries36.get(obj);
        int i = str.length();

        for (int i2 = 0; i2 < str.length(); i2++) {
            if (f2
                    + UiDrawing.width(UiDrawing.face19, str.substring(0, i2 + 1), 12.0F)
                    - UiDrawing.width(UiDrawing.face19, str.substring(i2, i2 + 1), 12.0F) / 2.0F
                > this.clickGuiScreen1.ratio376) {
                i = i2;
                break;
            }
        }

        return new int[]{obj, i};
    }

    private void process70(int i, int i2) {
        int obj = Math.min(i, i2);
        int i3 = Math.max(i, i2);
        this.cls_0354.caret(obj, 0, false);
        if (i3 + 1 < this.cls_0354.entries36.size()) {
            this.cls_0354.caret(i3 + 1, 0, true);
        } else {
            this.cls_0354.caret(i3, ((String)this.cls_0354.entries36.get(i3)).length(), true);
        }
    }

    public void renderStandaloneMusic(GuiGraphicsExtractor graphics, float x, float y, float width) {
        this.render73(graphics, 1F / 60F, System.nanoTime());
        this.entries37.clear();
        this.compute51(x, y, width);
    }

    private void render73(GuiGraphicsExtractor graphics, float f, long l) {
        this.guiGraphicsExtractor3 = graphics;
        this.ratio457 = f;
        this.stamp76 = l;
    }

    public float dropDown(GuiGraphicsExtractor graphics, int i, float f, float f2, long l) {
        this.render73(graphics, f2, l);
        this.ratio459 = 0.0F;
        this.count260 = 0;

        float[] floats = switch (i) {
            case 5, 6, 12, 13 -> new float[]{266,266,270};
            case 9 -> new float[]{276,534};
            case 7, 8 -> new float[]{246,564};
            case 11 -> new float[]{204,402,196};
            case 10 -> SoundCloudPlayer.INSTANCE.hasClientId() ? new float[]{266,266,270} : new float[]{405,405};
            default -> null;
        };
        if (floats == null) {
            return 0.0F;
        }

        this.entries37.clear();
        float f3 = -8.0F;

        for (float f4 : floats) {
            f3 += f4 + 8.0F;
        }

        float obj = 318;
        switch (i) {
            case 5:
                obj = this.compute38(obj, f, floats[0]);
                obj = this.compute37(obj, f, floats[1]);
                this.process52(obj, f, floats[2]);
                break;
            case 6:
                obj = this.compute63(obj, f, floats[0]);
                obj = this.compute62(obj, f, floats[1]);
                this.draw26(obj, f, floats[2]);
                break;
            case 7:
                obj = this.compute56(obj, f, floats[0]);
                this.process68(obj, f, floats[1]);
                break;
            case 8:
                obj = this.compute50(obj, f, floats[0]);
                MacroManager.Macro macro = this.resolveMacro();
                this.compute53(
                    "mc.edit",
                    macro == null ? "Редактор" : macro.name,
                    "macro",
                    macro == null ? null : macro.mode.label,
                    obj,
                    f,
                    floats[1],
                    makeFloats1(this, macro)
                );
                break;
            case 9:
                obj = this.compute40(obj, f, floats[0]);
                obj = this.compute39(obj, f, floats[1]);

                break;
            case 10:
                if (!SoundCloudPlayer.INSTANCE.hasClientId()) {
                    obj = this.compute51(obj, f, floats[0]);
                    this.reset9(obj, f, floats[1]);
                } else {
                    obj = this.compute51(obj, f, floats[0]);
                    obj = this.compute52(obj, f, floats[1]);
                    this.process65(obj, f, floats[2]);
                }
                break;
            case 11:
                obj = this.compute47(obj, f, floats[0]);
                this.process63(obj, f, floats[1]);
                this.ircParticipants(obj+floats[1]+8,f,floats[2]);
                break;
            case 12:
                obj = this.compute35(obj, f, floats[0]);
                obj = this.compute34(obj, f, floats[1]);
                this.process50(obj, f, floats[2]);
                break;
            case 13:
                obj = this.compute31(obj, f, floats[0]);
                obj = this.compute30(obj, f, floats[1]);
                this.compute32(obj, f, floats[2]);
        }

        return this.ratio459;
    }

    public void drawStatus(GuiGraphicsExtractor graphics, float f) {
        if (!this.label225.isEmpty() && System.nanoTime() - this.stamp77 < 2500000000L) {
            UiDrawing.measure8(graphics, UiDrawing.face15, this.label225, 960.0F, f, 12.0F, UiDrawing.computeIndex43());
        }
    }

    private void draw24(float[] floats, int i, float f) {
        int[] obj = countArray12[Math.max(0, Math.min(5, i))];
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, floats[0], floats[1] - f / 2.0F, f, f, f / 4.0F, 0xFF000000 | obj[0]);
        UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, floats[0], floats[1] - f / 2.0F, f, f, f / 4.0F, UiDrawing.line(), 1.0F);
        float f2 = f * 0.37F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, floats[0] + (f - f2) / 2.0F, floats[1] - f2 / 2.0F, f2, f2, 2.0F, 0xFF000000 | obj[1]);
    }

    private void draw27(float f, float f2, int i) {
        int[] obj = countArray13[Math.max(0, Math.min(5, i))];
        int i2 = i != 1 && i != 5 ? 956301311 : 939524096;
        int i3 = 0xFF000000 | obj[2];
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, 172.0F, 76.0F, 7.0F, 0xFF000000 | obj[0]);

        for (int i4 = 0; i4 < 2; i4++) {
            float obj2 = f + 8.0F + i4 * 58;
            float f3 = f2 + 8.0F;
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2, f3, 52.0F, 60.0F, 5.0F, 0xFF000000 | obj[1]);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2 + 6.0F, f3 + 8.0F, 32.0F, 3.0F, 1.5F, i2);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2 + 6.0F, f3 + 19.0F, 20.0F, 3.0F, 1.5F, i4 == 0 ? i3 : i2);
            if (i4 == 0) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2 + 2.0F, f3 + 19.0F, 2.0F, 9.0F, 1.0F, i3);
            }

            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2 + 6.0F, f3 + 30.0F, 32.0F, 3.0F, 1.5F, i2);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2 + 6.0F, f3 + 41.0F, 32.0F, 3.0F, 1.5F, i2);
        }

        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 150.0F, f2 + 10.0F, 10.0F, 10.0F, 5.0F, i3);
    }

    private void draw25(String str, float f, float f2, String str2, int i, boolean flag, Runnable task, Runnable task2) {
        float obj = this.clickGuiScreen1.hover("cp.thc." + str, f, f2, 190.0F, 116.0F, this.ratio457);
        float f3 = this.clickGuiScreen1.anim("cp.thc.s." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20
            .render191(
                this.guiGraphicsExtractor3,
                f,
                f2,
                190.0F,
                116.0F,
                10.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * obj), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f3)
            );
        UiDrawing.guiShapeRenderer20
            .outline(
                this.guiGraphicsExtractor3,
                f,
                f2,
                190.0F,
                116.0F,
                10.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * obj), UiDrawing.blendColor3(UiDrawing.accent(), 0.45F), f3),
                1.0F
            );
        this.draw27(f + 9.0F, f2 + 9.0F, i);
        FontRenderer.Face face = f3 > 0.5F ? UiDrawing.face16 : UiDrawing.face15;
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            face,
            UiDrawing.resolveLabel5(face, str2, 12.0F, 150.0F),
            f + 10.0F,
            f2 + 100.0F,
            12.0F,
            UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), Math.max(f3, obj))
        );
        if (f3 > 0.01F) {
            UiDrawing.icon(this.guiGraphicsExtractor3, "check", f + 190.0F - 22.0F, f2 + 94.0F, 12.0F, UiDrawing.blendColor3(UiDrawing.accent(), f3));
        }

        this.clickGuiScreen1.clickable(f, f2, 190.0F, 116.0F, task, task2);
    }

    private float compute63(float f, float f2, float f3) {
        ThemeManager instance = ThemeManager.INSTANCE;
        List list = instance.customLooks();
        int i = ThemePresets.CARDS.size() + list.size();
        this.compute53(
            "th.presets",
            "Пресеты",
            "palette",
            i + " " + BaseMenuScreen.plural(i, "тема", "темы", "тем"),
            f,
            f2,
            f3,
            makeF31(this, instance, list)
        );
        return f + f3 + 8.0F;
    }

    private void reset8(BackgroundClientManager.Bot bot) {
        long obj = System.currentTimeMillis();
        if (this.bot20 == bot && obj - this.stamp79 < 3000L) {
            this.bot20 = null;
            BackgroundClientManager.INSTANCE.process4(bot);
        } else {
            this.bot20 = bot;
            this.stamp79 = obj;
            this.status("Нажмите ещё раз, чтобы " + bot.label1 + " вышел с сервера");
        }
    }

    private void draw30(String str, float f, float f2, float f3, String str2, String str3, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.wb." + str, f, f2, f3, 32.0F, this.ratio457);
        this.actionSurface(f,f2,f3,32,obj,flag);
        int i = flag ? UiDrawing.computeIndex36() : UiDrawing.computeIndex47();
        float f4 = UiDrawing.width(UiDrawing.face16, str3, 11.5F) + (str2 == null ? 0 : 18);
        float f5 = f + (f3 - f4) / 2.0F;
        if (str2 != null) {
            UiDrawing.icon(this.guiGraphicsExtractor3, str2, f5, f2 + 10.0F, 12.0F, i);
            f5 += 18.0F;
        }

        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, str3, f5, f2 + 16.0F, 11.5F, i);
        this.clickGuiScreen1.clickable(f, f2, f3, 32.0F, task, null);
    }

    private void draw14(String str, float f, float f2) {
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str, f, f2 + 7.0F, 10.5F, UiDrawing.mute());
    }

    private void draw16(String str, float f, float f2, float f3, String str2, String str3, String str4, float f4, Consumer consumer) {
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str2, f, f2 + 8.0F, 11.5F, UiDrawing.computeIndex47());
        float f5 = str4.isEmpty() ? 0.0F : UiDrawing.width(UiDrawing.face14, str4, 11.0F);
        if (f5 > 0.0F) {
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, str4, f + f3, f2 + 8.5F, 11.0F, UiDrawing.mute());
        }

        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, str3, f + f3 - f5, f2 + 8.5F, 11.0F, UiDrawing.computeIndex47());
        float f6 = f2 + 26.0F;
        float f7 = this.clickGuiScreen1.anim("cp.fs." + str, Math.max(0.0F, Math.min(1.0F, f4)), this.ratio457, 22.0F);
        float f8 = this.clickGuiScreen1.hover("cp.fsh." + str, f - 4.0F, f6 - 8.0F, f3 + 8.0F, 16.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f6 - 2.0F, f3, 4.0F, 2.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.1F));
        if (ThemeManager.INSTANCE.gradient()) {
            UiDrawing.guiShapeRenderer20.render186(this.guiGraphicsExtractor3, f, f6 - 2.0F, Math.max(4.0F, f3 * f7), 4.0F, 2.0F, UiDrawing.accent(), 0);
        } else {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f6 - 2.0F, Math.max(4.0F, f3 * f7), 4.0F, 2.0F, UiDrawing.accent());
        }

        UiDrawing.render39(this.guiGraphicsExtractor3, f + f3 * f7, f6, 14.0F + 1.5F * f8);
        this.clickGuiScreen1.clickable(f - 6.0F, f6 - 10.0F, f3 + 12.0F, 20.0F, makeRunnable132(this, consumer, f, f3), null);
    }

    private float compute44(String str, float f, float f2, float f3, String str2, String str3, boolean flag, Runnable task) {
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str2, f, f2 + 8.0F, 11.5F, UiDrawing.computeIndex47());
        if (str3 != null) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str3, 10.0F, f3 - 44.0F), f, f2 + 24.0F, 10.0F, UiDrawing.mute());
        }

        float obj = this.clickGuiScreen1.anim("cp.ft." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        float f4 = this.clickGuiScreen1.hover("cp.fth." + str, f, f2, f3, str3 == null ? 18.0F : 32.0F, this.ratio457);
        float f5 = f2 + (str3 == null ? 0 : 7);
        UiDrawing.toggle(this.guiGraphicsExtractor3, f + f3 - 28.0F, f5, 28.0F, 16.0F, obj, f4);
        this.clickGuiScreen1.clickable(f, f2 - 2.0F, f3, str3 == null ? 20.0F : 34.0F, task, null);
        return str3 == null ? 30.0F : 44.0F;
    }

    private float compute62(float f, float f2, float f3) {
        ThemeManager instance = ThemeManager.INSTANCE;
        this.compute53("th.colors", "Цвета", "sliders", null, f, f2, f3, makeCls_0005Body(this, instance));
        return f + f3 + 8.0F;
    }

    private void draw26(float f, float f2, float f3) {
        ThemeManager instance = ThemeManager.INSTANCE;
        this.compute53("th.ui", "Интерфейс", "monitor", null, f, f2, f3, makeCls_0005Body2(this, instance));
    }

    private void draw15(String str, String[] strings, int i, float f, float f2, float f3, IntConsumer intConsumer) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 32.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        float f4 = (f3 - 6.0F - 2 * (strings.length - 1)) / strings.length;
        float f5 = this.clickGuiScreen1.anim("cp.fseg." + str, i, this.ratio457, 16.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 3.0F + f5 * (f4 + 2.0F), f2 + 3.0F, f4, 26.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.09F));

        for (int i2 = 0; i2 < strings.length; i2++) {
            float obj = f + 3.0F + i2 * (f4 + 2.0F);
            float f6 = Math.max(0.0F, 1.0F - Math.abs(f5 - i2));
            float f7 = this.clickGuiScreen1.hover("cp.fseg." + str + i2, obj, f2 + 3.0F, f4, 26.0F, this.ratio457);
            FontRenderer.Face face = f6 > 0.5F ? UiDrawing.face16 : UiDrawing.face15;
            UiDrawing.measure8(
                this.guiGraphicsExtractor3,
                face,
                strings[i2],
                obj + f4 / 2.0F,
                f2 + 16.0F,
                11.0F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), 0.6F * f7), UiDrawing.computeIndex47(), f6)
            );
            this.clickGuiScreen1.clickable(obj, f2 + 3.0F, f4, 26.0F, makeRunnable133(intConsumer, i2), null);
        }
    }

    private static int computeIndex58(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException failure) {
            return 0;
        }

    }

    private void process62() {
        String obj = Minecraft.getInstance().keyboardHandler.getClipboard().strip();
        this.status(ThemeManager.INSTANCE.importLook(obj) ? "Тема добавлена" : "В буфере обмена нет темы Veylance");
    }

    private float compute46(String str, float f, float f2, float f3) {
        ThemeManager instance = ThemeManager.INSTANCE;
        float f4 = f3 - 36.0F;
        float f5 = this.clickGuiScreen1.anim("cp.fonts." + str, this.enabled83 ? 1.0F : 0.0F, this.ratio457, 14.0F);
        float f6 = this.clickGuiScreen1.hover("cp.font." + str, f, f2, f4, 30.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20
            .render191(
                this.guiGraphicsExtractor3,
                f,
                f2,
                f4,
                30.0F,
                UiDrawing.r(7.0F),
                UiDrawing.mix(UiDrawing.computeIndex18(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.15F), 0.5F * Math.max(f6, f5))
            );
        String str2 = instance.font() == 3 ? instance.customFont() : new String[]{"Geist", "SF Pro", "Suisse"}[Math.min(2, instance.font())];
        UiDrawing.measure11(this.guiGraphicsExtractor3, "cp.font.name." + str, UiDrawing.face15, str2, f + 10.0F, f2 + 15.0F, 12.0F, UiDrawing.computeIndex47());
        this.guiGraphicsExtractor3.pose().pushMatrix();
        this.guiGraphicsExtractor3.pose().translate(f + f4 - 16.0F, f2 + 15.0F);
        this.guiGraphicsExtractor3.pose().rotate((float) Math.PI * f5);
        UiDrawing.icon(this.guiGraphicsExtractor3, "chevd", -6.0F, -6.0F, 12.0F, UiDrawing.computeIndex43());
        this.guiGraphicsExtractor3.pose().popMatrix();
        this.clickGuiScreen1.clickable(f, f2, f4, 30.0F, makeRunnable134(this), null);
        float f7 = f + f3 - 30.0F;
        float f8 = this.clickGuiScreen1.hover("cp.fontdir." + str, f7, f2, 30.0F, 30.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20
            .render191(this.guiGraphicsExtractor3, f7, f2, 30.0F, 30.0F, UiDrawing.r(7.0F), UiDrawing.mix(UiDrawing.computeIndex18(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.15F), 0.5F * f8));
        UiDrawing.render37(this.guiGraphicsExtractor3, "folder", f7 + 15.0F, f2 + 15.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f8));
        this.clickGuiScreen1.clickable(f7, f2, 30.0F, 30.0F, ((Runnable)(() -> { ClientScreen.writeValue710(); })), null);
        if (f8 > 0.6F) {
            this.clickGuiScreen1.tooltip("Папка шрифтов", f7 + 15.0F, f2 - 4.0F);
        }

        float obj4 = f2 + 30.0F;
        if (f5 < 0.01F) {
            return obj4;
        }

        ArrayList obj = new ArrayList(CustomFontAtlasCache.listFamilies().keySet());
        float f9 = 3 + obj.size();
        float f10 = 6.0F + f9 * 28.0F + 4.0F;
        float f11 = f10 * UiDrawing.smooth(f5);
        float f12 = UiDrawing.guiShapeRenderer20.opacity();
        ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, f, obj4 + 4.0F, f3, f11);
        UiDrawing.guiShapeRenderer20.draw41(f12 * UiDrawing.smooth(f5));
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, obj4 + 4.0F, f3, f10, UiDrawing.r(8.0F), UiDrawing.computeIndex18());
        float f13 = obj4 + 7.0F;

        for (int i = 0; i < 3 + obj.size(); i++) {
            boolean obj2 = i >= 3;
            String str3 = obj2 ? (String)obj.get(i - 3) : null;
            String str4 = obj2 ? str3 : new String[]{"Geist", "SF Pro", "Suisse"}[i];
            boolean flag = obj2 ? instance.font() == 3 && str3.equals(instance.customFont()) : instance.font() == i;
            FontRenderer.Face face = obj2
                ? (CustomFontAtlasCache.ready(str3) && flag ? FontRenderer.Face.CUSTOM_MEDIUM : UiDrawing.face15)
                : UiDrawing.faces(i)[1];
            if (obj2 && flag && !CustomFontAtlasCache.ready(str3)) {
                str4 = str4 + " · готовится…";
            }

            float obj3 = this.clickGuiScreen1.hover("cp.fr." + str + str4, f + 3.0F, f13, f3 - 6.0F, 28.0F, this.ratio457);
            float f14 = this.clickGuiScreen1.anim("cp.fr.on." + str + str4, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
            if (Math.max(obj3, f14) > 0.01F) {
                UiDrawing.guiShapeRenderer20
                    .render191(this.guiGraphicsExtractor3, f + 3.0F, f13, f3 - 6.0F, 28.0F, UiDrawing.r(6.0F), UiDrawing.blendColor3(UiDrawing.computeIndex17(), Math.max(f14, 0.7F * obj3)));
            }

            UiDrawing.text(
                this.guiGraphicsExtractor3,
                face,
                UiDrawing.resolveLabel5(face, str4, 12.0F, f3 - 44.0F),
                f + 12.0F,
                f13 + 14.0F,
                12.0F,
                UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), Math.max(obj3, f14))
            );
            if (f14 > 0.01F) {
                UiDrawing.icon(this.guiGraphicsExtractor3, "check", f + f3 - 24.0F, f13 + 8.0F, 12.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), f14));
            }

            if (f5 > 0.9F) {
                this.clickGuiScreen1.clickable(f + 3.0F, f13, f3 - 6.0F, 28.0F, makeRunnable135(this, i, instance, str3), null);
            }

            f13 += 28.0F;
        }

        UiDrawing.guiShapeRenderer20.draw41(f12);
        UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        return obj4 + 4.0F + f11;
    }

    private void leave(Object obj) {
        this.table37.putIfAbsent(obj, System.nanoTime());
    }

    private float compute58(Object obj, Runnable task) {
        Long obj2 = (Long)this.table37.get(obj);
        if (obj2 == null) {
            return 1.0F;
        } else {
            float obj3 = (float)(System.nanoTime() - obj2) / 1.0E9F / 0.26F;
            if (obj3 >= 1.0F) {
                this.table37.remove(obj);
                task.run();
                return 0.0F;
            } else {
                return 1.0F - obj3 * obj3 * (3.0F - 2.0F * obj3);
            }
        }
    }

    private float compute45(Object obj, Runnable task, float f, float f2, float f3, ClientContractBlock block) {
        float obj2 = this.compute58(obj, task);
        if (obj2 <= 0.0F) {
            return 0.0F;
        }

        if (obj2 >= 1.0F) {
            return block.draw(f2);
        }

        float obj3 = UiDrawing.guiShapeRenderer20.opacity();
        ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        float orDefault = (Float)(this.table33.getOrDefault("fold." + System.identityHashCode(obj), 40.0F));
        UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, f - 2.0F, f2, f3 + 4.0F, orDefault * obj2);
        UiDrawing.guiShapeRenderer20.draw41(obj3 * obj2);
        this.guiGraphicsExtractor3.pose().pushMatrix();
        this.guiGraphicsExtractor3.pose().translate(-14.0F * (1.0F - obj2), 0.0F);
        float f4 = block.draw(f2);
        this.guiGraphicsExtractor3.pose().popMatrix();
        UiDrawing.guiShapeRenderer20.draw41(obj3);
        UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        this.table33.put("fold." + System.identityHashCode(obj), f4);
        return f4 * obj2;
    }

    private void process57(MacroManager.Macro macro) {
        this.leave(macro);
    }

    private InlineTextField resolveInlineTextField() {
        return this.inlineTextField16;
    }

    private String resolveLabel14() {
        return this.inlineTextField15.text.isBlank() ? "Макрос" : this.inlineTextField15.text;
    }

    private MacroManager.Macro resolveMacro() {
        List obj = MacroManager.INSTANCE.macros();
        if (this.macro1 != null && obj.contains(this.macro1)) {
            return this.macro1;
        }

        this.macro1 = null;
        if (!obj.isEmpty()) {
            this.reset11((MacroManager.Macro)obj.getFirst());
        }

        return this.macro1;
    }

    private void reset11(MacroManager.Macro macro) {
        if (macro != this.macro1) {
            this.macro1 = macro;
            this.step1 = null;
            this.inlineTextField15.set(macro == null ? "" : macro.name);
        }
    }

    private float measure18(MacroManager.Macro macro, float f, float f2) {
        boolean obj = this.macro3 == macro;
        String str = obj ? "..." : (macro.key < 0 ? "не назначена" : String.join(" + ", macro.bindParts()));
        float f3 = Math.max(40.0F, UiDrawing.width(UiDrawing.face18, str, 11.0F) + 14.0F);
        float f4 = obj ? 0.5F + 0.5F * (float)Math.sin(System.nanoTime() / 1.6E8) : 0.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2 - 11.0F, f3, 22.0F, UiDrawing.r(6.0F), UiDrawing.computeIndex18());
        UiDrawing.guiShapeRenderer20
            .outline(
                this.guiGraphicsExtractor3, f, f2 - 11.0F, f3, 22.0F, UiDrawing.r(6.0F), UiDrawing.mix(UiDrawing.line(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.6F), f4), 1.0F
            );
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face18, str, f + f3 / 2.0F, f2, 11.0F, !obj && macro.key < 0 ? UiDrawing.mute() : UiDrawing.computeIndex47());
        return f3;
    }

    private float compute50(float f, float f2, float f3) {
        MacroManager instance = MacroManager.INSTANCE;
        List list = instance.macros();
        MacroManager.Macro macro = this.resolveMacro();
        this.compute53("mc.list", "Макросы", "macro", String.valueOf(list.size()), f, f2, f3, makeCls_0005Body3(this, list, instance, macro));
        return f + f3 + 8.0F;
    }

    private float compute43(float f, float f2, float f3) {
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Создайте макрос — «Новый макрос»", f + f3 / 2.0F, f2 + 50.0F, 13.0F, UiDrawing.computeIndex43());
        return 100.0F;
    }

    private float compute49(MacroManager.Macro macro, float f, float f2, float f3) {
        MacroManager instance = MacroManager.INSTANCE;
        if (this.macro1 != macro) {
            this.reset11(macro);
        }

        this.draw17("Название", null, f, f2 + 8.0F, f3);
        this.draw12(this.inlineTextField15, "mc.name", f, f2 + 20.0F, f3, 32.0F, false, "edit", makeRunnable149(this));
        f2 += 62.0F;
        this.draw17("Клавиша", this.macro3 == macro ? "нажмите клавишу · Esc" : "ПКМ — сбросить", f, f2 + 8.0F, f3);
        float f4 = this.measure18(macro, f, f2 + 32.0F);
        this.clickGuiScreen1.clickable(f, f2 + 21.0F, f4, 22.0F, makeRunnable152(this, macro), makeRunnable153(macro, instance));
        float f5 = f2 + 52.0F;
        this.draw17("Срабатывание", null, f, f5 + 8.0F, f3);
        MacroManager.Mode[] modeArr = MacroManager.Mode.values();
        String[] strings = new String[modeArr.length];

        for (int i = 0; i < modeArr.length; i++) {
            strings[i] = modeArr[i].label;
        }

        this.draw21("mc.mode", strings, macro.mode.ordinal(), f, f5 + 20.0F, f3, makeIntConsumer7(macro, modeArr, instance));
        f2 = f5 + 56.0F;
        this.draw17("Действия", macro.steps.size() + " шагов", f, f2 + 8.0F, f3);
        float f6 = f2 + 22.0F;

        for (MacroManager.Step step : (Iterable<MacroManager.Step>)(Object)(new ArrayList(macro.steps))) {
            f6 += this.compute45(step, makeRunnable156(this, macro, step, instance), f, f6, f3, makeCls_0004Block(this, macro, step, f, f3));
        }

        return this.measure17(macro, f, f6, f3);
    }

    private float compute61(MacroManager.Macro macro, MacroManager.Step step, float f, float f2, float f3) {
        boolean obj = step == this.step1;
        String str = String.valueOf(System.identityHashCode(step));
        float f4 = this.clickGuiScreen1.hover("mc.step." + str, f, f2, f3, 30.0F, this.ratio457);
        float f5 = this.clickGuiScreen1.anim("mc.stsel." + str, obj ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 30.0F, UiDrawing.r(7.0F), UiDrawing.blendColor3(UiDrawing.computeIndex18(), 0.6F + 0.4F * Math.max(f4, f5)));
        if (f5 > 0.01F) {
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f, f2, f3, 30.0F, UiDrawing.r(7.0F), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.35F * f5), 1.0F);
        }

        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 8.0F, f2 + 7.0F, 16.0F, 16.0F, UiDrawing.r(5.0F), step.type.color);
        UiDrawing.render37(this.guiGraphicsExtractor3, step.type.icon, f + 16.0F, f2 + 15.0F, 10.0F, -16053492);
        float f6 = UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, step.type.label, f + 32.0F, f2 + 15.0F, 12.0F, UiDrawing.computeIndex47());
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face18,
            UiDrawing.resolveLabel5(UiDrawing.face18, step.summary(), 11.0F, f3 - 40.0F - f6 - 30.0F),
            f + 40.0F + f6,
            f2 + 15.0F,
            11.0F,
            UiDrawing.computeIndex43()
        );
        UiDrawing.render37(this.guiGraphicsExtractor3, "x", f + f3 - 14.0F, f2 + 15.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.35F + 0.5F * f4));
        Runnable task = makeRunnable165(this, step);
        this.clickGuiScreen1.clickable(f + f3 - 26.0F, f2, 26.0F, 30.0F, task, null);
        this.clickGuiScreen1.clickable(f, f2, f3 - 26.0F, 30.0F, makeRunnable167(this, step), task);
        float f8 = f2 + 34.0F;
        float f7 = UiDrawing.smooth(f5);
        if (f7 > 0.01F) {
            if (obj) {
                float obj2 = UiDrawing.guiShapeRenderer20.opacity();
                ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
                UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, f - 2.0F, f8 - 2.0F, f3 + 4.0F, 36.0F * f7 + 2.0F);
                UiDrawing.guiShapeRenderer20.draw41(obj2 * f7);
                this.guiGraphicsExtractor3.pose().pushMatrix();
                this.guiGraphicsExtractor3.pose().translate(0.0F, -8.0F * (1.0F - f7));
                this.draw12(this.inlineTextField16, "mc.val", f, f8, f3, 30.0F, true, step.type.icon, makeRunnable168(this));
                this.guiGraphicsExtractor3.pose().popMatrix();
                UiDrawing.guiShapeRenderer20.draw41(obj2);
                UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
            }

            f8 += 36.0F * f7;
        }

        return f8 - f2;
    }

    private float measure17(MacroManager.Macro macro, float f, float f2, float f3) {
        MacroManager instance = MacroManager.INSTANCE;
        float f4 = f;
        float f5 = f2 + 2.0F;

        for (MacroManager.StepType stepType : MacroManager.StepType.values()) {
            float obj = 27.0F + UiDrawing.width(UiDrawing.face15, stepType.menuLabel, 11.0F) + 10.0F;
            if (f4 + obj > f + f3) {
                f4 = f;
                f5 += 30.0F;
            }

            float obj2 = this.clickGuiScreen1.hover("mc.add." + stepType, f4, f5, obj, 24.0F, this.ratio457);
            UiDrawing.guiShapeRenderer20
                .render191(this.guiGraphicsExtractor3, f4, f5, obj, 24.0F, UiDrawing.r(6.0F), UiDrawing.mix(UiDrawing.computeIndex18(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.15F), 0.5F * obj2));
            UiDrawing.icon(this.guiGraphicsExtractor3, "plus", f4 + 10.0F, f5 + 6.0F, 12.0F, stepType.color);
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, stepType.menuLabel, f4 + 27.0F, f5 + 12.0F, 11.0F, UiDrawing.computeIndex47());
            this.clickGuiScreen1.clickable(f4, f5, obj, 24.0F, makeRunnable169(this, stepType, macro, instance), null);
            f4 += obj + 6.0F;
        }

        f2 = f5 + 36.0F;
        float f6 = (f3 - 6.0F) / 2.0F;
        this.compute33("mc.del", f, f2, f6, "trash", "Удалить", false, makeRunnable173(this, macro));
        this.compute33("mc.test", f + f6 + 6.0F, f2, f6, "play", instance.running(macro) ? "Стоп" : "Тест", true, makeRunnable176(instance, macro));
        return f2 + 38.0F;
    }

    private ScriptRepository.Script resolveScript(List list) {
        for (ScriptRepository.Script script : (Iterable<ScriptRepository.Script>)(Object)(list)) {
            if (script.file().equals(this.label223)) {
                return script;
            }
        }

        if (list.isEmpty()) {
            return null;
        }

        this.label223 = ((ScriptRepository.Script)list.getFirst()).file();
        return (ScriptRepository.Script)list.getFirst();
    }

    private float compute56(float f, float f2, float f3) {
        ScriptRepository instance = ScriptRepository.INSTANCE;
        List list = instance.scripts();
        this.resolveScript(list);
        String str = list.size() + " " + resolveLabel15(list.size());
        this.compute53("sc.list", "Скрипты", "code", str, f, f2, f3, makeCls_0005Body4(this, list, instance));
        float f4 = f2 + 620.0F - 12.0F - 32.0F;
        float f5 = f + 12.0F;
        // Reserve room for the MCP action so it remains visible at the right edge.
        float f6 = f3 - 24.0F - 152.0F;
        float f7 = this.clickGuiScreen1.hover("cp.sc.new", f5, f4, f6, 32.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f5, f4, f6, 32.0F, 9.0F, UiDrawing.computeIndex30(f7));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face16, "Новый скрипт", f5 + f6 / 2.0F, f4 + 16.0F, 11.5F, UiDrawing.computeIndex36());
        this.clickGuiScreen1.clickable(f5, f4, f6, 32.0F, makeRunnable184(this, instance), null);
        String[][] strings = new String[][]{{"folder", "Папка со скриптами"}, {"upload", "Вставить из буфера"}, {"list", this.enabled81 ? "К редактору" : "Инструкция"}};
        Runnable[] taskArr = new Runnable[]{makeRunnable185(instance), makeRunnable186(this), makeRunnable189(this)};

        for (int i = 0; i < strings.length; i++) {
            float obj = f5 + f6 + 6.0F + i * 38.0F;
            float f8 = this.clickGuiScreen1.hover("cp.sc.x" + i, obj, f4, 32.0F, 32.0F, this.ratio457);
            boolean flag = i == 2 && this.enabled81;
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f4, 32.0F, 32.0F, 9.0F, flag ? UiDrawing.accent(0.16F) : UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.04F * f8));
            UiDrawing.icon(
                this.guiGraphicsExtractor3,
                strings[i][0],
                obj + 16.0F - 6.5F,
                f4 + 16.0F - 6.5F,
                13.0F,
                flag ? UiDrawing.accent() : UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f8)
            );
            if (f8 > 0.6F) {
                this.clickGuiScreen1.tooltip(strings[i][1], obj + 16.0F, f4 - 6.0F);
            }

            this.clickGuiScreen1.clickable(obj, f4, 32.0F, 32.0F, taskArr[i], null);
        }

        float mcpX = f5 + f6 + 6.0F + strings.length * 38.0F;
        float mcpHover = this.clickGuiScreen1.hover("cp.sc.mcp", mcpX, f4, 32.0F, 32.0F, this.ratio457);
        boolean mcpOn = McpServerController.running();
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, mcpX, f4, 32.0F, 32.0F, 9.0F,
            mcpOn ? UiDrawing.accent(0.16F) : UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.04F * mcpHover));
        UiDrawing.icon(this.guiGraphicsExtractor3, "terminal", mcpX + 9.5F, f4 + 9.5F, 13.0F,
            mcpOn ? UiDrawing.accent() : UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), mcpHover));
        if (mcpHover > 0.6F) this.clickGuiScreen1.tooltip(mcpOn ? "MCP запущен — скопировать адрес" : "Запустить MCP", mcpX + 16.0F, f4 - 6.0F);
        this.clickGuiScreen1.clickable(mcpX, f4, 32.0F, 32.0F, () -> {
            McpServerController.start();
            Minecraft.getInstance().keyboardHandler.setClipboard(McpServerController.ENDPOINT);
            this.status(McpServerController.message() + " (адрес скопирован)");
        }, null);

        return f + f3 + 8.0F;
    }

    private static String resolveLabel15(int i) {
        int obj = i % 10;
        int i2 = i % 100;
        return obj == 1 && i2 != 11 ? "локальный" : "локальных";
    }

    private void draw20(ScriptRepository scriptRepository, ScriptRepository.Script script, float f, float f2, float f3) {
        boolean obj = scriptRepository.enabled(script);
        boolean flag = script.file().equals(this.label223);
        String str = script.file();
        float f4 = this.clickGuiScreen1.hover("cp.sc.card." + str, f, f2, f3, 50.0F, this.ratio457);
        float f5 = this.clickGuiScreen1.anim("cp.sc.sel." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20
            .render191(this.guiGraphicsExtractor3, f, f2, f3, 50.0F, 10.0F, UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f4), UiDrawing.accent(0.1F), f5));
        if (f5 > 0.01F) {
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f, f2, f3, 50.0F, 10.0F, UiDrawing.accent(0.45F * f5), 1.0F);
        }

        UiDrawing.icon(this.guiGraphicsExtractor3, "file", f + 10.0F, f2 + 18.0F, 14.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.accent(), f5));
        float f6 = f3 - 34.0F - 48.0F;
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, script.file(), 11.5F, f6), f + 34.0F, f2 + 18.5F, 11.5F, UiDrawing.computeIndex47());
        String str2 = script.description() != null && !script.description().isBlank() ? script.description() : script.lines().size() + " строк";
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str2, 10.0F, f6), f + 34.0F, f2 + 33.5F, 10.0F, UiDrawing.mute());
        float f7 = this.clickGuiScreen1.anim("cp.sc.on." + str, obj ? 1.0F : 0.0F, this.ratio457, 14.0F);
        float f8 = this.clickGuiScreen1.hover("cp.sc.tg." + str, f + f3 - 44.0F, f2 + 12.0F, 40.0F, 26.0F, this.ratio457);
        UiDrawing.toggle(this.guiGraphicsExtractor3, f + f3 - 10.0F - 28.0F, f2 + 17.0F, 28.0F, 16.0F, f7, f8);
        this.clickGuiScreen1.clickable(f + f3 - 46.0F, f2 + 8.0F, 42.0F, 34.0F, makeRunnable190(scriptRepository, script), null);
        this.clickGuiScreen1.clickable(f, f2, f3 - 46.0F, 50.0F, makeRunnable191(this, script), makeRunnable192(this, script));
    }

    private void process61() {
        this.blur();
        String str = ScriptRepository.INSTANCE.importText(Minecraft.getInstance().keyboardHandler.getClipboard());
        if (str.isEmpty()) {
            this.status("В буфере обмена нет текста скрипта");
        } else {
            this.label223 = str;
            this.enabled81 = false;
            this.status("Импортирован «" + str + "»");
        }
    }

    private void process54(String str, String str2) {
        this.status(ScriptRepository.INSTANCE.copySource(str, str2) ? "Скрипт скопирован в буфер обмена" : "Не удалось скопировать скрипт");
    }

    private void process58(ScriptRepository.Script script) {
        this.clickGuiScreen1
            .confirm(
                new ClickGuiScreen.Confirm(
                    "trash",
                    "Удалить скрипт?",
                    "«" + script.file() + "» уйдёт в папку .deleted.",
                    null,
                    null,
                    "Удалить",
                    "trash",
                    2,
                    makeRunnable193(this, script)
                )
            );
    }

    private void process69(float f, float f2, float f3) {
        this.compute53("sc.help", "Инструкция", "list", null, f, f2, f3, makeCls_0005Body5(this));
    }

    private void process68(float f, float f2, float f3) {
        if (this.enabled81) {
            this.process69(f, f2, f3);
        } else {
            ScriptRepository instance = ScriptRepository.INSTANCE;
            ScriptRepository.Script script = this.resolveScript(instance.scripts());
            this.compute53("sc.edit", "Редактор", "terminal", null, f, f2, f3, makeCls_0005Body6(this, script, instance));
        }
    }

    private static String resolveLabel13(int i) {
        int obj = i % 10;
        int i2 = i % 100;
        if (obj == 1 && i2 != 11) {
            return "строка";
        } else {
            return obj >= 2 && obj <= 4 && (i2 < 12 || i2 > 14) ? "строки" : "строк";
        }
    }

    private float key(String str, float f, float f2) {
        float obj = UiDrawing.width(UiDrawing.face18, str, 10.0F) + 12.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f - obj, f2 - 10.0F, obj, 20.0F, 5.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face18, str, f - obj / 2.0F, f2, 10.0F, UiDrawing.computeIndex43());
        return f - obj;
    }

    private void draw10(String str, float f, float f2, String str2) {
        boolean obj = ThemeManager.INSTANCE.light();
        int i = obj ? -6668353 : -3770147;
        int i2 = obj ? -13726914 : -7351926;
        int i3 = obj ? -4754406 : -1002412;
        int i4 = obj ? -14717003 : -8402689;
        int i5 = UiDrawing.computeIndex43();
        int i6 = UiDrawing.computeIndex47();
        String str3 = str2.equals("js") ? "//" : "--";
        int i7 = 0;
        int i8 = str.length();
        float f3 = f;

        while (i7 < i8) {
            char obj2 = str.charAt(i7);
            int i9 = i7;
            int i10;
            if (str.startsWith(str3, i7)) {
                i7 = i8;
                i10 = UiDrawing.mute();
            } else if (obj2 == '"' || obj2 == '\'' || obj2 == '`') {
                i7++;

                for (; i7 < i8 && str.charAt(i7) != obj2; i7++) {
                    if (str.charAt(i7) == '\\') {
                        i7++;
                    }
                }

                i7 = Math.min(i8, i7 + 1);
                i10 = i2;
            } else if (!Character.isDigit(obj2)) {
                if (!Character.isLetter(obj2) && obj2 != '_' && obj2 != '$') {
                    i7++;
                    i10 = i5;
                } else {
                    while (i7 < i8 && (Character.isLetterOrDigit(str.charAt(i7)) || str.charAt(i7) == '_' || str.charAt(i7) == '$')) {
                        i7++;
                    }

                    String obj3 = str.substring(i9, i7);
                    boolean flag = i9 > 0 && str.charAt(i9 - 1) == '.';

                    i10 = switch (obj3) {
                        case "local", "function", "if", "then", "else", "elseif", "end", "return", "const", "let", "var", "for", "while", "do", "in", "of", "new", "true", "false", "nil", "null", "and", "or", "not", "break", "continue", "async", "await" -> i;
                        case "veylance", "chat", "player", "world", "hud", "client", "mc" -> flag ? i5 : i4;
                        default -> flag ? i5 : i6;
                    };
                }
            } else {
                while (i7 < i8 && (Character.isLetterOrDigit(str.charAt(i7)) || str.charAt(i7) == '.' || str.charAt(i7) == '_')) {
                    i7++;
                }

                i10 = i3;
            }

            String obj4 = str.substring(i9, i7);
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face19, obj4, f3, f2, 12.0F, i10);
            f3 += UiDrawing.width(UiDrawing.face19, obj4, 12.0F);
            if (f3 > f + 900.0F) {
                break;
            }
        }
    }

    public boolean dismissPopup(float f, float f2) {
        if (this.label226.isEmpty()) {
            return false;
        }

        if (System.nanoTime() - this.stamp80 > 250000000L) {
            this.label226 = "";
            return false;
        }

        if (this.ratioArray33 != null && UiDrawing.check20(f, f2, this.ratioArray33[0], this.ratioArray33[1], this.ratioArray33[2], this.ratioArray33[3])) {
            return false;
        }

        this.label226 = "";
        return true;
    }

    private static String normalizeText2(String str) {
        String obj = str.toLowerCase(Locale.ROOT).replace(" ", "");
        if (obj.contains("fun") || obj.startsWith("ft")) {
            return "FunTime";
        } else if (obj.contains("holy") || obj.startsWith("hw")) {
            return "HolyWorld";
        } else if (!obj.contains("really") && !obj.startsWith("rw")) {
            return !obj.contains("spooky") && !obj.startsWith("st") ? "" : "SpookyTime";
        } else {
            return "ReallyWorld";
        }
    }

    private static String resolveLabel10(String str) {
        String obj = normalizeText2(str);

        return switch (obj) {
            case "FunTime" -> "mc.funtime.su";
            case "HolyWorld" -> "mc.holyworld.ru";
            case "ReallyWorld" -> "mc.reallyworld.ru";
            case "SpookyTime" -> "spookytime.net";
            default -> "Локальный конфиг";
        };
    }

    private static String formatText5(long l) {
        return l <= 0L ? "—" : dateTimeFormatter1.format(Instant.ofEpochMilli(l));
    }

    private static String formatText7(long l) {
        return l <= 0L ? "—" : dateTimeFormatter5.format(Instant.ofEpochMilli(l));
    }

    private void draw22(String str, float f, float f2, float f3) {
        String obj = str.toLowerCase(Locale.ROOT);
        String str2 = obj.contains("fun") ? "funtime" : (obj.contains("holy") ? "holyworld" : (obj.contains("spooky") ? "spookytime" : null));
        if (str2 != null) {
            UiDrawing.guiShapeRenderer20
                .render190(
                    this.guiGraphicsExtractor3,
                    Identifier.fromNamespaceAndPath("veylance", "textures/gui/servers/" + str2 + ".png"),
                    f,
                    f2,
                    f3,
                    f3,
                    9.0F,
                    0.0F,
                    1.0F,
                    0.0F,
                    1.0F,
                    -1,
                    false
                );
        } else {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f3, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "file", f + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.4F, UiDrawing.computeIndex43());
        }
    }

    private void process71(String str, float[] floats, float f) {
        this.draw22(str, floats[0], floats[1] - f / 2.0F, f);
    }

    private float compute38(float f, float f2, float f3) {
        ConfigProfileStore instance = ConfigProfileStore.INSTANCE;
        List list = instance.names();
        String str = instance.active();
        if (!list.contains(this.label221)) {
            this.label221 = list.contains(str) ? str : (list.isEmpty() ? "" : (String)list.getFirst());
        }

        String obj = labelArray31[this.count261];
        List list2 = list.stream().filter(makePredicate42(this, obj)).toList();
        this.compute53("cf.local", "Локальные", "file", String.valueOf(list.size()), f, f2, f3, makeCls_0005Body7(this, obj, list2, instance, str, list));
        if (this.ratioArray34 != null) {
            float obj2 = this.ratioArray34[1];
            if (obj2 + 148.0F > f2 + 620.0F - 6.0F) {
                obj2 = this.ratioArray34[2] - 148.0F - 4.0F;
            }

            this.process53(this.ratioArray34[0], obj2);
            this.ratioArray34 = null;
        } else if (this.label226.isEmpty()) {
            this.label227 = "";
        }

        return f + f3 + 8.0F;
    }

    private void draw11(String str, boolean flag, String str2, float f, float f2, float f3) {
        boolean obj = flag && str.equals(str2);
        boolean flag2 = flag && str.equals(this.label221);
        float f4 = this.clickGuiScreen1.hover("cp.cfc." + str, f, f2, f3, 54.0F, this.ratio457);
        float f5 = this.clickGuiScreen1.anim("cp.cfc.s." + str, flag2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20
            .render191(
                this.guiGraphicsExtractor3,
                f,
                f2,
                f3,
                54.0F,
                10.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f4), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f5)
            );
        if (f5 > 0.01F) {
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f, f2, f3, 54.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * f5), 1.0F);
        }

        this.draw22(str, f + 10.0F, f2 + 10.0F, 34.0F);
        float f6 = f + 54.0F;
        float f7 = f3 - 54.0F - 40.0F - (obj ? 84 : 0);
        String str3 = UiDrawing.resolveLabel5(UiDrawing.face16, str, 12.0F, f7);
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, str3, f6, f2 + 19.0F, 12.0F, UiDrawing.computeIndex47());
        if (obj) {
            float obj2 = f6 + UiDrawing.width(UiDrawing.face16, str3, 12.0F) + 6.0F;
            float f8 = 22.0F + UiDrawing.width(UiDrawing.face15, "Загружен", 9.5F) + 6.0F;
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2, f2 + 10.0F, f8, 18.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.16F));
            UiDrawing.icon(this.guiGraphicsExtractor3, "check", obj2 + 6.0F, f2 + 13.0F, 12.0F, UiDrawing.accent());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Загружен", obj2 + 22.0F, f2 + 19.0F, 9.5F, UiDrawing.accent());
        }

        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, ((String)this.table38.getOrDefault(str, "")), f6, f2 + 38.0F, 10.5F, UiDrawing.mute());
        float f9 = f + f3 - 24.0F;
        float f10 = this.clickGuiScreen1.hover("cp.cfd." + str, f9 - 4.0F, f2 + 13.0F, 22.0F, 28.0F, this.ratio457);
        if (f10 > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9 - 4.0F, f2 + 15.0F, 22.0F, 24.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * f10));
        }

        UiDrawing.icon(this.guiGraphicsExtractor3, "dots", f9, f2 + 20.0F, 14.0F, UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex47(), f10));
        if (flag) {
            this.clickGuiScreen1.clickable(f, f2, f3, 54.0F, makeRunnable194(this, str), makeRunnable195(this, str));
            this.clickGuiScreen1.clickable(f9 - 4.0F, f2 + 13.0F, 22.0F, 28.0F, makeRunnable196(this, str), null);
        }
    }

    private void process53(float f, float f2) {
        ConfigProfileStore instance = ConfigProfileStore.INSTANCE;
        String str = this.label227;
        boolean flag = str.equals(this.label226);
        String[] strings = new String[]{"Загрузить", "Копировать в буфер", "Дублировать", "В облако", "Удалить"};
        String[] strings2 = new String[]{"bolt", "copy", "layers", "upload", "trash"};
        float f3 = strings.length * 28 + 8;
        float f4 = f - 178.0F;
        float f5 = this.clickGuiScreen1.anim("cp.cfm", flag ? 1.0F : 0.0F, this.ratio457, flag ? 13.0F : 18.0F);
        if (!flag && f5 < 0.004F) {
            this.label227 = "";
            this.ratioArray33 = null;
        } else {
            float obj = UiDrawing.smooth(f5);
            float f6 = UiDrawing.guiShapeRenderer20.opacity();
            this.ratioArray33 = flag ? new float[]{f4, f2, 178.0F, f3} : null;
            this.stamp80 = System.nanoTime();
            float f7 = 0.9F + 0.1F * obj;
            this.guiGraphicsExtractor3.pose().pushMatrix();
            this.guiGraphicsExtractor3.pose().translate(f, f2 - 6.0F * (1.0F - obj));
            this.guiGraphicsExtractor3.pose().scale(f7, f7);
            this.guiGraphicsExtractor3.pose().translate(-f, -f2);
            UiDrawing.guiShapeRenderer20.draw41(f6 * obj);
            this.clickGuiScreen1.surface(this.guiGraphicsExtractor3, f4, f2, 178.0F, f3, 9.0F);
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f4, f2, 178.0F, f3, UiDrawing.r(9.0F), UiDrawing.line(), 1.0F);
            if (flag) {
                this.clickGuiScreen1.clickable(f4, f2, 178.0F, f3, ((Runnable)(() -> { ClientScreen.writeValue732(); })), null);
            }

            for (int i = 0; i < strings.length; i++) {
                float obj2 = f2 + 4.0F + i * 28;
                float f8 = this.clickGuiScreen1.hover("cp.cfm.i" + i, f4 + 4.0F, obj2, 170.0F, 28.0F, this.ratio457);
                float f9 = UiDrawing.smooth(Math.max(0.0F, Math.min(1.0F, f5 * 1.6F - i * 0.12F)));
                UiDrawing.guiShapeRenderer20.draw41(f6 * obj * f9);
                boolean flag2 = i == 4;
                int i2 = flag2 ? UiDrawing.mix(-1748141, -36752, f8) : UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f8);
                if (f8 > 0.01F) {
                    UiDrawing.guiShapeRenderer20
                        .render191(
                            this.guiGraphicsExtractor3,
                            f4 + 4.0F,
                            obj2,
                            170.0F,
                            28.0F,
                            6.0F,
                            flag2 ? UiDrawing.blendColor3(-1748141, 0.12F * f8) : UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * f8)
                        );
                }

                UiDrawing.icon(this.guiGraphicsExtractor3, strings2[i], f4 + 12.0F, obj2 + 8.0F, 12.0F, i2);
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, strings[i], f4 + 32.0F, obj2 + 14.0F, 11.5F, i2);
                if (flag) {
                    this.clickGuiScreen1.clickable(f4 + 4.0F, obj2, 170.0F, 28.0F, makeRunnable197(this, i, instance, str), null);
                }
            }

            UiDrawing.guiShapeRenderer20.draw41(f6);
            this.guiGraphicsExtractor3.pose().popMatrix();
        }
    }

    private void draw19() {
        if (!this.enabled84) {
            this.enabled84 = true;
            ProfileCloud.myConfigs(makeConsumer18(this), makeConsumer19(this));
        }
    }

    private float compute36(String str, float f, float f2, float f3) {
        this.draw19();
        float f4 = f2;
        if (this.entries39.isEmpty()) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "cloud", f + 22.0F, f2 + 32.0F, 15.0F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                this.label229.isEmpty() ? "Облачных конфигов пока нет" : "Облако недоступно",
                f + 44.0F,
                f2 + 24.0F,
                12.0F,
                UiDrawing.computeIndex47()
            );
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face14,
                UiDrawing.resolveLabel5(UiDrawing.face14, this.label229.isEmpty() ? "Нажмите «В облако» у конфига, чтобы получить код" : this.label229, 10.5F, f3 - 56.0F),
                f + 44.0F,
                f2 + 42.0F,
                10.5F,
                UiDrawing.mute()
            );
            return 74.0F;
        }

        for (VeylanceApiClient.CloudConfig cloudConfig : (Iterable<VeylanceApiClient.CloudConfig>)(Object)(this.entries39)) {
            String obj = cloudConfig.code();
            float f5 = this.clickGuiScreen1.hover("cp.cl." + str + obj, f, f2, f3, 53.0F, this.ratio457);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 53.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f5));
            UiDrawing.render37(this.guiGraphicsExtractor3, "cloud", f + 17.5F, f2 + 26.5F, 15.0F, UiDrawing.computeIndex43());
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, cloudConfig.name(), 12.0F, f3 - 100.0F), f + 35.0F, f2 + 18.0F, 12.0F, UiDrawing.computeIndex47()
            );
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face14,
                UiDrawing.resolveLabel5(UiDrawing.face14, "Синхр. " + formatText7(cloudConfig.created()) + " · " + obj, 10.5F, f3 - 100.0F),
                f + 35.0F,
                f2 + 37.0F,
                10.5F,
                UiDrawing.mute()
            );
            float f6 = f + f3 - 24.0F;
            float f7 = this.clickGuiScreen1.hover("cp.cld." + str + obj, f6 - 5.0F, f2 + 13.0F, 24.0F, 27.0F, this.ratio457);
            if (f7 > 0.01F) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f6 - 5.0F, f2 + 14.0F, 24.0F, 25.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * f7));
            }

            UiDrawing.icon(this.guiGraphicsExtractor3, "download", f6, f2 + 20.0F, 14.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f7));
            float f8 = f6 - 30.0F;
            float f9 = this.clickGuiScreen1.hover("cp.clt." + str + obj, f8 - 5.0F, f2 + 13.0F, 24.0F, 27.0F, this.ratio457);
            if (f9 > 0.01F) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f8 - 5.0F, f2 + 14.0F, 24.0F, 25.0F, 6.0F, UiDrawing.blendColor3(-1748141, 0.12F * f9));
            }

            UiDrawing.icon(this.guiGraphicsExtractor3, "trash", f8, f2 + 20.0F, 14.0F, UiDrawing.mix(UiDrawing.computeIndex43(), -1748141, f9));
            if (f7 > 0.6F) {
                this.clickGuiScreen1.tooltip("Скачать в локальные", f6 + 7.0F, f2 + 10.0F);
            }

            if (f9 > 0.6F) {
                this.clickGuiScreen1.tooltip("Удалить из облака", f8 + 7.0F, f2 + 10.0F);
            }

            String obj2 = cloudConfig.name();
            this.clickGuiScreen1.clickable(f, f2, f3, 53.0F, makeRunnable198(this, obj), null);
            this.clickGuiScreen1.clickable(f6 - 5.0F, f2 + 13.0F, 24.0F, 27.0F, makeRunnable199(this, obj), null);
            this.clickGuiScreen1.clickable(f8 - 5.0F, f2 + 13.0F, 24.0F, 27.0F, makeRunnable200(this, obj, obj2), null);
            f2 += 63.0F;
        }

        return f2 - 10.0F - f4;
    }

    private void process56(String str) {
        this.status("Удаляю " + str + "…");
        ProfileCloud.deleteConfig(str, makeRunnable201(this, str), makeConsumer20(this));
    }

    private void process59(String str) {
        this.status("Загружаю " + str + "…");
        ProfileCloud.download(str, makeConsumer21(this), makeConsumer22(this));
    }

    private void process73(String str) {
        this.status("Загружаю «" + str + "» в облако…");
        ProfileCloud.uploadConfig(str, ConfigProfileStore.INSTANCE.readProfile(str), makeConsumer23(this), makeConsumer24(this));
    }

    private float compute37(float f, float f2, float f3) {
        this.compute53(
            "cf.cloud", "Облако", "cloud", this.enabled84 && !this.entries39.isEmpty() ? String.valueOf(this.entries39.size()) : null, f, f2, f3, makeCls_0005Body8(this)
        );
        return f + f3 + 8.0F;
    }

    private void process52(float f, float f2, float f3) {
        ConfigProfileStore instance = ConfigProfileStore.INSTANCE;
        String str = this.label221;
        this.compute53("cf.details", "Детали", "sliders", null, f, f2, f3, makeCls_0005Body9(this, str, instance));
    }

    private void process60() {
        String obj = (this.inlineTextField11.text.isBlank() ? Minecraft.getInstance().keyboardHandler.getClipboard() : this.inlineTextField11.text).strip().toUpperCase(Locale.ROOT);
        String localProfile = ConfigProfileStore.INSTANCE.profileForLocalCode(obj);
        if (obj.matches("VEY-[A-F0-9]{16}")) {
            this.process59(obj);
            this.inlineTextField11.clear();
            this.blur();
        } else if (!localProfile.isEmpty()) {
            if (!ConfigProfileStore.INSTANCE.load(localProfile)) {
                this.status("Не удалось загрузить локальный профиль");
                return;
            }
            ConfigProfileStore.INSTANCE.rememberActiveProfile(localProfile);
            this.label221 = localProfile;
            this.status("Локальный конфиг: «" + localProfile + "»");
            this.inlineTextField11.clear();
            this.blur();
        } else if (obj.startsWith("VEY-") || obj.startsWith("NTX-")) {
            this.status("Старый код. Попросите автора загрузить профиль на VDS");
        } else {
            String obj2 = ConfigProfileStore.INSTANCE
                .importProfile(this.inlineTextField11.text.isBlank() ? Minecraft.getInstance().keyboardHandler.getClipboard() : this.inlineTextField11.text, "Импорт");
            this.status(obj2.isEmpty() ? "Это не конфиг Veylance" : "Импортирован «" + obj2 + "»");
            if (!obj2.isEmpty()) {
                this.label221 = obj2;
                this.inlineTextField11.clear();
                this.blur();
            }
        }
    }

    private float compute40(float f, float f2, float f3) {
        CosmeticManager instance = CosmeticManager.INSTANCE;
        this.compute53("co.preview", "Превью", "eye", null, f, f2, f3, makeCls_0005Body10(this, instance));
        return f + f3 + 8.0F;
    }

    private void player(float f, float f2, float f3, float f4, float f5) {
        if (this.check33(f2, f4)) {
            this.model(Minecraft.getInstance().player, f, f2, f3, f4, f5, CosmeticManager.INSTANCE.walking());
        }
    }

    private void model(Entity entity2, float f, float f2, float f3, float f4, float f5, boolean flag) {
        EntityRenderState obj;
        if(entity2 == null) {
            var avatar = new net.minecraft.client.renderer.entity.state.AvatarRenderState();
            avatar.entityType=net.minecraft.world.entity.EntityTypes.PLAYER;
            avatar.skin=net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin();
            avatar.boundingBoxWidth=0.6F;
            avatar.boundingBoxHeight=1.8F;
            avatar.eyeHeight=1.62F;
            avatar.ageScale=1;
            avatar.scale=1;
            avatar.lightCoords=15728880;
            avatar.pose=net.minecraft.world.entity.Pose.STANDING;
            avatar.showHat=avatar.showJacket=avatar.showLeftPants=avatar.showRightPants=true;
            avatar.showLeftSleeve=avatar.showRightSleeve=true;
            avatar.id=-1;
            obj=avatar;
        } else obj=Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity2, 1.0F);
        if (obj instanceof LivingEntityRenderState livingEntityRenderState) {
            livingEntityRenderState.bodyRot = f5;
            livingEntityRenderState.yRot = 0.0F;
            if (flag) {
                livingEntityRenderState.walkAnimationPos = (float)(System.nanoTime() % 1000000000000L) / 1.0E9F * 6.0F;
                livingEntityRenderState.walkAnimationSpeed = 0.7F;
            } else {
                livingEntityRenderState.walkAnimationSpeed = 0.0F;
            }

            livingEntityRenderState.xRot = 0.0F;
            livingEntityRenderState.boundingBoxWidth = livingEntityRenderState.boundingBoxWidth / livingEntityRenderState.scale;
            livingEntityRenderState.boundingBoxHeight = livingEntityRenderState.boundingBoxHeight / livingEntityRenderState.scale;
            livingEntityRenderState.scale = 1.0F;
        }

        obj.nameTag = null;
        Vector2f vector2f2 = this.guiGraphicsExtractor3.pose().transformPosition(f, f2, new Vector2f());
        Vector2f vector2f = this.guiGraphicsExtractor3.pose().transformPosition(f + f3, f2 + f4, new Vector2f());
        float f6 = (float)Math.hypot(this.guiGraphicsExtractor3.pose().m00(), this.guiGraphicsExtractor3.pose().m01());
        ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        this.guiGraphicsExtractor3.pose().pushMatrix();
        this.guiGraphicsExtractor3.pose().identity();
        if (screenRectangle != null) {
            this.guiGraphicsExtractor3.enableScissor(screenRectangle.left(), screenRectangle.top(), screenRectangle.right(), screenRectangle.bottom());
        }

        try {
            this.guiGraphicsExtractor3
                .entity(
                    obj,
                    170.0F * f6 * Math.max(0.01F, UiDrawing.guiShapeRenderer20.opacity()),
                    new Vector3f(0.0F, obj.boundingBoxHeight / 2.0F + 0.0625F, 0.0F),
                    new Quaternionf().rotateZ((float) Math.PI),
                    null,
                    Math.round(vector2f2.x),
                    Math.round(vector2f2.y),
                    Math.round(vector2f.x),
                    Math.round(vector2f.y)
                );
        } finally {
            if (screenRectangle != null) {
                this.guiGraphicsExtractor3.disableScissor();
            }

            this.guiGraphicsExtractor3.pose().popMatrix();
        }
    }

    private List resolveList6() {
        if (this.count255 < 0) {
            Stream obj2 = CosmeticManager.entries41.stream();
            CosmeticManager instance = CosmeticManager.INSTANCE;
            Objects.requireNonNull(CosmeticManager.INSTANCE);
            return obj2.filter(makePredicate43(instance)).toList();
        } else {
            String obj = (String)entries40.get(this.count255);
            return CosmeticManager.entries41.stream().filter(makePredicate44(obj)).toList();
        }
    }

    private float compute41(float f, float f2, float f3) {
        float obj = f;

        for (int i = -1; i < entries40.size(); i++) {
            if (i < 0 && CosmeticManager.INSTANCE.computeIndex60() == 0) {
                if (this.count255 < 0) {
                    this.count255 = 0;
                }
            } else {
                String obj2 = i < 0 ? "★ Избранное" : (String)entries40.get(i);
                float f4 = UiDrawing.width(UiDrawing.face15, obj2, 11.0F) + 20.0F;
                if (obj > f && obj + f4 > f + f3) {
                    obj = f;
                    f2 += 32.0F;
                }

                float obj3 = this.clickGuiScreen1.anim("co.tab.on" + i, i == this.count255 ? 1.0F : 0.0F, this.ratio457, 14.0F);
                float f5 = this.clickGuiScreen1.hover("co.tab" + i, obj, f2, f4, 26.0F, this.ratio457);
                UiDrawing.guiShapeRenderer20
                    .render191(
                        this.guiGraphicsExtractor3,
                        obj,
                        f2,
                        f4,
                        26.0F,
                        7.0F,
                        UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.04F * f5), UiDrawing.blendColor3(UiDrawing.accent(), 0.16F), obj3)
                    );
                UiDrawing.text(
                    this.guiGraphicsExtractor3,
                    UiDrawing.face15,
                    obj2,
                    obj + 10.0F,
                    f2 + 13.0F,
                    11.0F,
                    UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f5), UiDrawing.accent(), obj3)
                );
                this.clickGuiScreen1.clickable(obj, f2, f4, 26.0F, makeRunnable202(this, i), null);
                obj += f4 + 6.0F;
            }
        }

        return f2 + 36.0F;
    }

    private boolean check33(float f, float f2) {
        ScreenRectangle obj = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        if (obj == null) {
            return true;
        }

        float obj2 = this.guiGraphicsExtractor3.pose().m11() * f + this.guiGraphicsExtractor3.pose().m21();
        return obj.height() > 0 && obj2 < obj.bottom() && obj2 + this.guiGraphicsExtractor3.pose().m11() * f2 > obj.top();
    }

    private float compute39(float f, float f2, float f3) {
        List obj = this.resolveList6();
        this.compute53("co.grid", "Гардероб", "shirt", String.valueOf(obj.size()), f, f2, f3, makeCls_0005Body11(this, obj, f2));
        return f + f3 + 8.0F;
    }

    private static String resolveLabel16(CosmeticManager.Slot slot) {
        return switch (CosmeticProxyBackgroundSwitches.CASE_BY_COSMETIC_SLOT[slot.ordinal()]) {
            case 1 -> "Шляпа";
            case 2 -> "Лицо";
            case 3 -> "Шея";
            case 4 -> "Спина";
            case 5 -> "Крылья";
            case 6 -> "Часы";
            case 7 -> "Питомец";
            case 8 -> "Транспорт";
            case 9 -> "Нож";
            case 10 -> "Тотем";
            case 11 -> "Золотое яблоко";
            case 12 -> "Зачарованное яблоко";
            case 13 -> "Якорь возрождения";
            case 14 -> "Кристалл Края";
            default -> throw new MatchException(null, null);
        };
    }

    private float compute59(CosmeticManager.Slot slot, CosmeticManager.Item item, float f, float f2, float f3, float f4) {
        return this.compute60(slot, item, resolveLabel16(slot), CosmeticManager.category(slot), f, f2, f3, f4);
    }

    private float compute60(CosmeticManager.Slot slot, CosmeticManager.Item item, String str, String str2, float f, float f2, float f3, float f4) {
        String obj = "co.slot." + (item != null ? slot : str2);
        float f5 = this.clickGuiScreen1.appear("co.slot.in." + str2 + "." + (item == null ? "-" : item.id()), this.ratio457);
        float f6 = UiDrawing.guiShapeRenderer20.opacity();
        UiDrawing.guiShapeRenderer20.draw41(f6 * f5);
        this.guiGraphicsExtractor3.pose().pushMatrix();
        this.guiGraphicsExtractor3.pose().translate(16.0F * (1.0F - f5), 0.0F);

        try {
            float obj2 = this.clickGuiScreen1.hover(obj, f, f2, f3, 54.0F, this.ratio457);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 54.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * obj2));
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 10.0F, f2 + 10.0F, 34.0F, 34.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), item == null ? 0.04F : 0.06F));
            if (item == null) {
                UiDrawing.render37(this.guiGraphicsExtractor3, "plus", f + 27.0F, f2 + 27.0F, 12.0F, UiDrawing.computeIndex43());
            } else if (!CosmeticIconCache.draw(this.guiGraphicsExtractor3, item, f + 12.0F, f2 + 12.0F, 30.0F, 30.0F, f4)) {
                UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, item.texture(), f + 15.0F, f2 + 15.0F, 24.0F, 24.0F, 2.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, true);
            }

            boolean obj3 = item != null && slot == CosmeticManager.Slot.KNIFE;
            CosmeticManager instance = CosmeticManager.INSTANCE;
            String str3 = item == null ? str : resolveLabel16(slot);
            if (obj3) {
                str3 = str3
                    + " · "
                    + ProceduralKnifeModels.findSkinOrDefault(instance.resolveLabel17()).name()
                    + " · "
                    + (this.enabled85 ? "клавиша…" : (instance.computeIndex61() < 0 ? "осмотр: нет" : "осмотр: " + KeybindNames.bind(instance.computeIndex61())));
            }

            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str3, 10.5F, f3 - 100.0F), f + 54.0F, f2 + 18.0F, 10.5F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                item == null ? "—" : UiDrawing.resolveLabel5(UiDrawing.face16, item.name(), 12.0F, f3 - 100.0F),
                f + 54.0F,
                f2 + 36.0F,
                12.0F,
                item == null ? UiDrawing.computeIndex43() : UiDrawing.computeIndex47()
            );
            if (item != null) {
                float obj4 = f + f3 - 25.0F;
                float f7 = this.clickGuiScreen1.hover(obj + ".x", obj4 - 5.0F, f2 + 14.0F, 23.0F, 26.0F, this.ratio457);
                if (f7 > 0.01F) {
                    UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj4 - 5.0F, f2 + 15.0F, 23.0F, 24.0F, 6.0F, UiDrawing.blendColor3(-1748141, 0.12F * f7));
                }

                UiDrawing.icon(this.guiGraphicsExtractor3, "trash", obj4, f2 + 21.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), -1748141, f7));
                if (obj3) {
                    this.clickGuiScreen1.clickable(f, f2, f3 - 32.0F, 54.0F, ((Runnable)(() -> { UiComponent5.nextSkin(); })), makeRunnable203(this));
                    if (obj2 > 0.6F && f7 < 0.1F) {
                        this.clickGuiScreen1.tooltip("ЛКМ — скин · ПКМ — клавиша осмотра", f + f3 / 2.0F, f2 - 4.0F);
                    }
                } else {
                    this.clickGuiScreen1.clickable(f, f2, f3 - 32.0F, 54.0F, makeRunnable204(this, slot), null);
                }

                this.clickGuiScreen1.clickable(obj4 - 5.0F, f2 + 14.0F, 23.0F, 26.0F, makeRunnable205(item), null);
            } else {
                this.clickGuiScreen1.clickable(f, f2, f3, 54.0F, makeRunnable206(this, str2), null);
            }
        } finally {
            this.guiGraphicsExtractor3.pose().popMatrix();
            UiDrawing.guiShapeRenderer20.draw41(f6);
        }

        return 64.0F;
    }

    private void process66(CosmeticManager.Slot slot) {
        this.process67(CosmeticManager.category(slot));
    }

    private void process67(String str) {
        int obj = entries40.indexOf(str);
        if (obj >= 0) {
            this.count255 = obj;
        }
    }

    private void process55(float f, float f2, float f3) {
        CosmeticManager instance = CosmeticManager.INSTANCE;
        List list = instance.resolveList8();
        this.compute53("co.worn", "Надето", "user", list.isEmpty() ? null : String.valueOf(list.size()), f, f2, f3, makeCls_0005Body12(this, list, instance));
    }

    private void reset9(float f, float f2, float f3) {
        this.compute53("mu.connect", "SoundCloud", "cloud", "не подключено", f, f2, f3, makeCls_0005Body13(this));
    }

    private void reset10() {
        if (SoundCloudPlayer.INSTANCE.check65(this.inlineTextField12.text) && SoundCloudPlayer.INSTANCE.hasClientId()) {
            this.inlineTextField12.clear();
            this.blur();
            this.status("SoundCloud подключён");
        } else {
            this.status("Не похоже на ключ: нужен client_id из 32 букв и цифр");
        }
    }

    private Identifier cover() {
        SoundCloudPlayer.Result obj = SoundCloudPlayer.INSTANCE.current();
        return obj == null ? null : MusicArtworkCache.get(obj.artwork());
    }

    private static String time(long l) {
        long obj = Math.max(0L, l / 1000L);
        return obj / 60L + ":" + String.format("%02d", obj % 60L);
    }

    private Identifier resolveIdentifier() {
        return SoundCloudPlayer.INSTANCE.active() ? this.cover() : MediaPlaybackService.INSTANCE.cover();
    }

    private void album(float f, float f2, float f3, float f4) {
        Identifier obj = this.resolveIdentifier();
        Object[] args = this.stateArray;
        if (!Objects.equals(args[0], obj)) {
            args[1] = args[0];
            args[0] = obj;
            args[2] = System.nanoTime();
        }

        float obj2 = Math.min(1.0F, (float)(System.nanoTime() - (Long)args[2]) / 4.5E8F);
        float f5 = 1.0F - (1.0F - obj2) * (1.0F - obj2) * (1.0F - obj2);
        float f6 = UiDrawing.guiShapeRenderer20.opacity();
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f4, 12.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        if (f5 < 1.0F && args[1] != null) {
            UiDrawing.guiShapeRenderer20.draw41(f6 * (1.0F - f5));
            drawAlbumArtwork((Identifier)args[1], f, f2, f3, f4);
        }

        UiDrawing.guiShapeRenderer20.draw41(f6 * f5);
        if (obj != null) {
            drawAlbumArtwork(obj, f, f2, f3, f4);
        } else {
            UiDrawing.guiShapeRenderer20.render186(this.guiGraphicsExtractor3, f, f2, f3, f4, UiDrawing.r(12), UiDrawing.accent(0.18F), 3);
            for (int i=-24; i<=24; i++) {
                float distance = Math.abs(i);
                if (distance < 5) continue;
                float height = 6 + (float)(Math.pow(Math.sin(i*1.23),2)*(25-distance)*3);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3,
                    f+f3/2+i*f3/54-2,f2+(f4-height)/2,4,height,2,UiDrawing.accent(0.38F));
            }
            UiDrawing.render37(this.guiGraphicsExtractor3, "music", f + f3 / 2.0F, f2 + f4 / 2.0F, 40.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.25F));
        }

        UiDrawing.guiShapeRenderer20.draw41(f6);
    }

    private void drawAlbumArtwork(Identifier id, float x, float y, float width, float height) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id).getTextureView();
        float sourceAspect = texture.getWidth(0) / (float)Math.max(1, texture.getHeight(0));
        float targetAspect = width / height;
        float u = 1, v = 1;
        if (sourceAspect > targetAspect) u = targetAspect / sourceAspect;
        else v = sourceAspect / targetAspect;
        UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, id, x, y, width, height,
            12, (1 - u) / 2, (1 + u) / 2, (1 - v) / 2, (1 + v) / 2, -1, false);
    }

    private float compute51(float f, float f2, float f3) {
        SoundCloudPlayer instance = SoundCloudPlayer.INSTANCE;
        MediaPlaybackService instance2 = MediaPlaybackService.INSTANCE;
        MediaPlaybackService.Track track = instance2.track();
        String str = track == null ? null : instance2.app();
        this.compute53(
            "mu.player",
            "Сейчас играет",
            "music",
            str != null && !str.isBlank() ? str : null,
            f,
            f2,
            f3,
            makeF32(this, track, instance, instance2)
        );
        return f + f3 + 8.0F;
    }

    private void control(String str, float f, float f2, float f3, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.mu.c." + str, f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, this.ratio457);
        float f4 = this.clickGuiScreen1.anim("cp.mu.c.on." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        if (Math.max(obj, f4) > 0.01F) {
            UiDrawing.guiShapeRenderer20
                .render191(this.guiGraphicsExtractor3, f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, f3 / 2.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * obj + 0.08F * f4));
        }

        UiDrawing.render37(
            this.guiGraphicsExtractor3,
            str,
            f,
            f2,
            f3 > 34.0F ? 16.0F : 14.0F,
            UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), obj), UiDrawing.accent(), f4)
        );
        this.clickGuiScreen1.clickable(f - f3 / 2.0F, f2 - f3 / 2.0F, f3, f3, task, null);
    }

    private float compute64(String str, float f, float f2, float f3, int i, SoundCloudPlayer.Result result, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.mu.r." + str, f, f2, f3, 44.0F, this.ratio457);
        float f4 = this.clickGuiScreen1.anim("cp.mu.r.on." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        if (Math.max(obj, f4) > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 44.0F, 8.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), Math.max(0.05F * f4, 0.04F * obj)));
        }

        if (flag) {
            UiDrawing.render37(this.guiGraphicsExtractor3, "music", f + 16.0F, f2 + 22.0F, 12.0F, UiDrawing.accent());
        } else {
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, String.valueOf(i), f + 16.0F, f2 + 22.0F, 10.5F, UiDrawing.mute());
        }

        Identifier obj2 = MusicArtworkCache.get(result.artwork());
        if (obj2 != null) {
            UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, obj2, f + 34.0F, f2 + 6.0F, 32.0F, 32.0F, 6.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 34.0F, f2 + 6.0F, 32.0F, 32.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "music", f + 50.0F, f2 + 22.0F, 12.0F, UiDrawing.mute());
        }

        float obj3 = f3 - 76.0F - 46.0F;
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face16,
            UiDrawing.resolveLabel5(UiDrawing.face16, result.title(), 11.5F, obj3),
            f + 76.0F,
            f2 + 15.0F,
            11.5F,
            UiDrawing.mix(UiDrawing.computeIndex47(), UiDrawing.accent(), f4)
        );
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, result.artist(), 10.5F, obj3), f + 76.0F, f2 + 31.0F, 10.5F, UiDrawing.mute());
        if (result.duration() > 0L) {
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, time(result.duration()), f + f3 - 10.0F, f2 + 22.0F, 10.5F, UiDrawing.mute());
        }

        this.clickGuiScreen1.clickable(f, f2, f3, 44.0F, task, null);
        return 50.0F;
    }

    private float compute52(float f, float f2, float f3) {
        SoundCloudPlayer instance = SoundCloudPlayer.INSTANCE;
        List list = instance.queue();
        int i = instance.active() ? instance.queueIndex() : list.size();
        int i2 = Math.max(0, list.size() - Math.max(0, i));
        List list2 = instance.searchResults();
        boolean flag = !this.inlineTextField14.text.isBlank() && (!list2.isEmpty() || instance.searching());
        String str = flag
            ? list2.size() + " " + BaseMenuScreen.plural(list2.size(), "трек", "трека", "треков")
            : (i2 == 0 ? null : i2 + " " + BaseMenuScreen.plural(i2, "трек", "трека", "треков"));
        this.compute53(
            "mu.queue",
            flag ? "Поиск" : "Очередь",
            flag ? "search" : "grid",
            str,
            f,
            f2,
            f3,
            makeF33(this, instance, list2, flag, i2, i, list)
        );
        return f + f3 + 8.0F;
    }

    private void process65(float f, float f2, float f3) {
        SoundCloudPlayer instance = SoundCloudPlayer.INSTANCE;
        this.compute53("mu.settings", "Настройки", "sliders", null, f, f2, f3, makeCls_0005Body14(this, instance));
    }

    private boolean hasMatch5() {
        return this.label224.startsWith("@");
    }

    private float compute48(String str, float f, float f2, float f3) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();

        for (String str2 : (Iterable<String>)(Object)(ChatSession.users)) {
            if (str2.toLowerCase(Locale.ROOT).contains(str)) {
                linkedHashSet.add(str2);
            }
        }

        for (DirectMessageStore.Dialog dialog : (Iterable<DirectMessageStore.Dialog>)(Object)(DirectMessageStore.list())) {
            if (dialog.peer.toLowerCase(Locale.ROOT).contains(str)) {
                linkedHashSet.add(dialog.peer);
            }
        }

        String obj2 = ClientChatService.nick();
        this.draw14("Люди", f, f2 + 2.0F);
        float f7 = f2 + 20.0F;
        int i = 0;

        for (String str3 : (Iterable<String>)(Object)(linkedHashSet)) {
            if (i++ >= 6) {
                break;
            }

            float obj = this.clickGuiScreen1.appear("cp.irc.sp." + str + "." + str3, this.ratio457);
            float f4 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f4 * obj);
            float f5 = this.clickGuiScreen1.hover("cp.irc.sp." + str3, f, f7, f3, 38.0F, this.ratio457);
            if (f5 > 0.01F) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f7, f3, 38.0F, 8.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F * f5));
            }

            AvatarTextures.draw(this.guiGraphicsExtractor3, str3, f + 8.0F, f7 + 7.0F, 24.0F, 6.0F);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 25.0F, f7 + 24.0F, 9.0F, 9.0F, 4.5F, UiDrawing.computeIndex17());
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 26.0F, f7 + 25.0F, 7.0F, 7.0F, 3.5F, ClientChatService.online(str3) ? -11746422 : -10063998);
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, str3, 11.5F, f3 - 60.0F), f + 42.0F, f7 + 19.0F, 11.5F, UiDrawing.computeIndex47());
            if (!str3.equalsIgnoreCase(obj2)) {
                this.clickGuiScreen1.clickable(f, f7, f3, 38.0F, makeRunnable207(this, str3), () -> toggleIrcCard(str3));
            }

            UiDrawing.guiShapeRenderer20.draw41(f4);
            f7 += 42.0F;
        }

        if (linkedHashSet.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Никого не нашли", f + 2.0F, f7 + 10.0F, 10.5F, UiDrawing.mute());
            f7 += 24.0F;
        }

        this.draw14("Сообщения", f, f7 + 10.0F);
        float f8 = f7 + 28.0F;
        ArrayList list2 = new ArrayList();

        for (String str4 : ClientChatService.CHANNELS) {
            for (ClientChatService.Message message : (Iterable<ClientChatService.Message>)(Object)(ClientChatService.messages(str4))) {
                if (!message.system() && (message.text().toLowerCase(Locale.ROOT).contains(str) || message.from().toLowerCase(Locale.ROOT).contains(str))) {
                    list2.add(new MessageSearchResult(str4, "#" + formatText4(str4), message.from(), message.text(), message.time()));
                }
            }
        }

        for (DirectMessageStore.Dialog dialog2 : (Iterable<DirectMessageStore.Dialog>)(Object)(DirectMessageStore.list())) {
            for (DirectMessageStore.Msg msg : (Iterable<DirectMessageStore.Msg>)(Object)(DirectMessageStore.messages(dialog2.peer))) {
                if (!msg.invite() && msg.text().toLowerCase(Locale.ROOT).contains(str)) {
                    list2.add(
                        new MessageSearchResult(
                            "@" + dialog2.peer, dialog2.peer, msg.self() ? obj2 : dialog2.peer, msg.text(), DirectMessageStore.clock(msg.at())
                        )
                    );
                }
            }
        }

        Collections.reverse(list2);
        int i2 = 0;

        for (MessageSearchResult messageSearchResult : (Iterable<MessageSearchResult>)(Object)(list2)) {
            if (i2++ >= 8) {
                break;
            }

            float obj3 = this.clickGuiScreen1.appear("cp.irc.sm." + str + "." + i2, this.ratio457);
            float f9 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f9 * obj3);
            float f6 = this.clickGuiScreen1.hover("cp.irc.sm." + i2, f, f8, f3, 45.0F, this.ratio457);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f8, f3, 45.0F, 8.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.03F + 0.04F * f6));
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, messageSearchResult.from() + " · " + messageSearchResult.where(), 11.0F, f3 - 60.0F),
                f + 10.0F,
                f8 + 15.0F,
                11.0F,
                UiDrawing.computeIndex47()
            );
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, messageSearchResult.time(), f + f3 - 10.0F, f8 + 15.0F, 10.0F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, messageSearchResult.text(), 10.5F, f3 - 20.0F), f + 10.0F, f8 + 32.0F, 10.5F, UiDrawing.computeIndex43()
            );
            this.clickGuiScreen1.clickable(f, f8, f3, 45.0F, makeRunnable208(this, messageSearchResult), null);
            UiDrawing.guiShapeRenderer20.draw41(f9);
            f8 += 49.0F;
        }

        if (list2.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Ничего не нашли", f + 2.0F, f8 + 10.0F, 10.5F, UiDrawing.mute());
            f8 += 24.0F;
        }

        return f8 + 6.0F;
    }

    private static String formatText4(String str) {
        return switch (str) {
            case "global" -> "общий";
            case "trade" -> "торговля";
            default -> str;
        };
    }

    private static String formatText6(int i) {
        return i >= 1000 ? i / 1000 + " " + String.format(Locale.ROOT, "%03d", i % 1000) : String.valueOf(i);
    }

    private void draw29(float f, float f2, int i) {
        String obj = i > 99 ? "99+" : String.valueOf(i);
        float f3 = Math.max(18.0F, UiDrawing.width(UiDrawing.face16, obj, 9.5F) + 10.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f - f3, f2 - 9.0F, f3, 18.0F, 9.0F, UiDrawing.accent());
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face16, obj, f - f3 / 2.0F, f2, 9.5F, UiDrawing.computeIndex36());
    }

    private float compute47(float f, float f2, float f3) {
        HashSet obj = new HashSet();

        for (String str : ClientChatService.CHANNELS) {
            obj.addAll(ClientChatService.users(str));
        }

        ClientChatService.State obj2 = ClientChatService.state();
        String str2 = obj2 == ClientChatService.State.ONLINE
            ? formatText6(obj.size()) + " онлайн"
            : (obj2 == ClientChatService.State.CONNECTING ? "подключение…" : ChatSession.error.isBlank() ? "офлайн" : ChatSession.error);
        this.compute53("irc.chats", "IRC", "message", str2, f, f2, f3, makeCls_0005Body15(this));
        return f + f3 + 8.0F;
    }

    private float compute54(String str, float f, float f2) {
        if (str != null && !str.isBlank()) {
            String obj = str.toLowerCase(Locale.ROOT);
            int i;
            String str2;
            if (obj.contains("dev") || obj.contains("admin") || obj.contains("owner")) {
                i = -1748141;
                str2 = obj.contains("dev") ? "Dev" : Character.toUpperCase(str.charAt(0)) + str.substring(1);
            } else if (!obj.contains("beta") && !obj.contains("tester")) {
                if (!obj.contains("prem") && !obj.contains("plus") && !obj.contains("vip") && !obj.contains("media")) {
                    return 0.0F;
                }

                i = UiDrawing.accent();
                str2 = Character.toUpperCase(str.charAt(0)) + str.substring(1);
            } else {
                i = -1002412;
                str2 = "Beta";
            }

            float obj2 = UiDrawing.width(UiDrawing.face16, str2, 9.0F) + 10.0F;
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2 - 8.0F, obj2, 16.0F, 4.0F, UiDrawing.blendColor3(i, 0.16F));
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, str2, f + 5.0F, f2, 9.0F, i);
            return obj2 + 6.0F;
        } else {
            return 0.0F;
        }
    }

    private String expandedUser = "";

    private void toggleIrcCard(String name) {
        expandedUser = name.equalsIgnoreCase(expandedUser) ? "" : name;
    }

    private void ircParticipants(float x, float y, float width) {
        java.util.Set<String> users=new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for(String channel:ClientChatService.CHANNELS) {
            for(Object user:ClientChatService.users(channel)) users.add(user.toString());
        }
        this.compute53("irc.users","В сети","user",String.valueOf(users.size()),x,y,width,(left,top,w)->{
            if(users.isEmpty()) {
                UiDrawing.text(this.guiGraphicsExtractor3,FontRenderer.Face.SF_REGULAR,
                    ClientChatService.state()==ClientChatService.State.ONLINE ? "Нет участников" : "Нет подключения",
                    left+8,top+24,12,UiDrawing.mute());
                return 48;
            }
            float row=top+8;
            for(String user:users) {
                float cy=row+18;
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3,left+8,row+2,30,30,15,UiDrawing.accent(0.14F));
                UiDrawing.measure8(this.guiGraphicsExtractor3,FontRenderer.Face.SF_BOLD,
                    user.substring(0,1).toUpperCase(java.util.Locale.ROOT),left+23,cy,13,UiDrawing.accent());
                UiDrawing.text(this.guiGraphicsExtractor3,FontRenderer.Face.SF_REGULAR,
                    UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR,user,13,w-57),
                    left+47,cy-5,13,UiDrawing.computeIndex47());
                UiDrawing.text(this.guiGraphicsExtractor3,FontRenderer.Face.SF_REGULAR,
                    "В сети",left+47,cy+11,11,UiDrawing.mute());
                boolean self = user.equalsIgnoreCase(ClientChatService.nick());
                this.clickGuiScreen1.clickable(left,row,w,40,self ? () -> toggleIrcCard(user) :
                    () -> {this.label224="@"+user;this.blur();}, () -> toggleIrcCard(user));
                row+=44;
                if (user.equalsIgnoreCase(expandedUser)) {
                    var info = self ? IrcPresence.current : ChatSession.profiles.get(user);
                    float height = self ? 109 : 83;
                    UiDrawing.guiShapeRenderer20.render191(guiGraphicsExtractor3,left+4,row,w-8,height,10,UiDrawing.accent(.075F));
                    UiDrawing.icon(guiGraphicsExtractor3,"user",left+13,row+10,12,UiDrawing.accent());
                    String place = info == null ? "Нет данных" : info.place();
                    UiDrawing.text(guiGraphicsExtractor3,UiDrawing.face16,UiDrawing.resolveLabel5(UiDrawing.face16,place,11,w-46),left+31,row+16,11,UiDrawing.computeIndex47());
                    String session = info == null ? "—" : IrcPresence.duration(info.session());
                    String total = info == null ? "—" : IrcPresence.duration(info.total());
                    String since = info == null ? "—" : java.time.LocalTime.now().minusSeconds(info.session()).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
                    String[] lines = {"В клиенте с " + since, "Сеанс  ·  " + session, "Всего  ·  " + total};
                    for(int j=0;j<lines.length;j++) UiDrawing.text(guiGraphicsExtractor3,UiDrawing.face15,
                        UiDrawing.resolveLabel5(UiDrawing.face15,lines[j],10.5F,w-30),left+14,row+36+j*17,10.5F,UiDrawing.computeIndex43());
                    if (self) {
                        UiDrawing.text(guiGraphicsExtractor3,UiDrawing.face16,IrcPresence.share ? "Скрыть сервер" : "Показывать сервер",left+14,row+94,11,UiDrawing.accent());
                        clickGuiScreen1.clickable(left+6,row+83,w-12,24,IrcPresence::toggle,null);
                    }
                    row+=height+6;
                }
            }
            return row-top;
        });
    }

    private void process63(float f, float f2, float f3) {
        boolean obj = this.hasMatch5();
        String str = obj ? this.label224.substring(1) : formatText4(this.label224);
        String str2 = obj
            ? (ClientChatService.online(this.label224.substring(1)) ? "в сети" : "не в сети")
            : formatText6(ClientChatService.users(this.label224).size()) + " онлайн";
        if (obj) {
            DirectMessageStore.viewing(this.label224.substring(1));
        } else {
            ClientChatService.viewing(this.label224);
            DirectMessageStore.viewing(null);
        }

        this.compute53("irc.chat", str, obj ? "user" : "hash", str2, f, f2, f3, makeCls_0005Body16(this, obj));
    }

    private void process72() {
        String obj = ConfigProfileStore.INSTANCE.active();
        if (obj != null && !obj.isEmpty()) {
            this.status("Загружаю «" + obj + "» в облако…");
            ProfileCloud.uploadConfig(obj, ConfigProfileStore.INSTANCE.readProfile(obj), makeConsumer27(this), makeConsumer28(this));
        } else {
            this.status("Нет активного конфига");
        }
    }

    private void process64() {
        int obj = VeylanceApiClient.computeIndex67();
        if (obj > 0) {
            this.status(VeylanceApiClient.check43() ? "Чат заблокирован ещё на " + obj + " с" : "Можно писать через " + obj + " с");
        } else {
            String obj2 = VeylanceApiClient.normalizeText3(this.inlineTextField10.text);
            if (obj2 != null && !this.inlineTextField10.text.equals(this.label231)) {
                this.label231 = this.inlineTextField10.text;
                this.status(obj2 + " · Enter ещё раз — отправить");
            } else {
                this.label231 = "";
                if (this.hasMatch5()) {
                    if (DirectMessageStore.send(this.label224.substring(1), this.inlineTextField10.text)) {
                        this.inlineTextField10.clear();
                    }
                } else if (ClientChatService.say(this.label224, this.inlineTextField10.text)) {
                    this.inlineTextField10.clear();
                }
            }
        }
    }

    private void draw9(AutoBuyManager.Entry entry, float f, float f2, float f3) {
        ItemStack obj = entry.icon();
        if (!obj.isEmpty()) {
            HudDrawing.item(this.guiGraphicsExtractor3, obj, f, f2, f3);
        } else {
            UiDrawing.render37(this.guiGraphicsExtractor3, "box", f + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.6F, UiDrawing.mute());
        }
    }

    private float compute35(float f, float f2, float f3) {
        AutoBuyManager instance = AutoBuyManager.INSTANCE;
        if (this.entry124 != null && !instance.entries19.contains(this.entry124)) {
            this.entry124 = null;
        }

        if (this.entry124 == null && !instance.entries19.isEmpty()) {
            this.entry124 = (AutoBuyManager.Entry)instance.entries19.getFirst();
        }

        long obj = instance.entries19.stream().filter(((Predicate)((_p0) -> ClientScreen.readValue1098((AutoBuyManager.Entry)_p0)))).count();
        this.compute53(
            "ab.list",
            "Предметы",
            "cart",
            instance.entries19.isEmpty() ? null : obj + " из " + instance.entries19.size(),
            f,
            f2,
            f3,
            makeF34(this, instance)
        );
        return f + f3 + 8.0F;
    }

    private static int computeIndex56(BackgroundClientManager.State state) {
        return switch (CosmeticProxyBackgroundSwitches.CASE_BY_CLIENT_STATE[state.ordinal()]) {
            case 1 -> -11746422;
            case 2 -> -1002412;
            case 3 -> -1748141;
            case 4 -> UiDrawing.mute();
            case 5 -> UiDrawing.accent();
            default -> throw new MatchException(null, null);
        };
    }

    private static String resolveLabel11(BackgroundClientManager.Bot bot) {
        if (bot.enabled2 && bot.state11 == BackgroundClientManager.State.ONLINE) {
            return "Ваш аккаунт";
        }

        if (bot.state11 != BackgroundClientManager.State.KICKED) {
            return bot.state11.label7;
        }

        int obj = BackgroundClientManager.INSTANCE.computeIndex5(bot);
        return BackgroundClientManager.INSTANCE.check3() && obj > 0 ? "Кик · " + obj + " с" : "Кик";
    }

    private float measure19(float f, float f2, String str, int i, float f3, float f4) {
        float obj = UiDrawing.width(UiDrawing.face15, str, f4) + 14.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f - obj, f2 - f3 / 2.0F, obj, f3, f3 > 20.0F ? 7.0F : 6.0F, UiDrawing.blendColor3(i, 0.15F));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, str, f - obj / 2.0F, f2, f4, i);
        return obj;
    }

    private void draw23(String str, float f, float f2, float f3, float f4, String str2, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.sq." + str, f, f2, f3, f4, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f4, 9.0F, flag ? UiDrawing.computeIndex30(obj) : UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.04F * obj));
        UiDrawing.render37(this.guiGraphicsExtractor3, str2, f + f3 / 2.0F, f2 + f4 / 2.0F, 13.0F, flag ? UiDrawing.computeIndex36() : UiDrawing.computeIndex47());
        this.clickGuiScreen1.clickable(f, f2, f3, f4, task, null);
    }

    private void draw18(String str, String str2, float f, float f2, int i, Runnable task) {
        float obj = UiDrawing.width(UiDrawing.face15, str2, 10.5F);
        float f3 = this.clickGuiScreen1.hover("cp.ln." + str, f - obj - 4.0F, f2 - 8.0F, obj + 8.0F, 16.0F, this.ratio457);
        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, str2, f, f2, 10.5F, UiDrawing.mix(i, UiDrawing.computeIndex47(), f3 * 0.5F));
        this.clickGuiScreen1.clickable(f - obj - 4.0F, f2 - 8.0F, obj + 8.0F, 16.0F, task, null);
    }

    private void draw6(BackgroundClientManager.Bot bot, float f, float f2, float f3) {
        Minecraft minecraft = Minecraft.getInstance();
        PlayerInfo playerInfo = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(bot.uUID);
        Identifier id = (playerInfo != null ? playerInfo.getSkin() : DefaultPlayerSkin.get(bot.uUID)).body().texturePath();
        float f4 = f3 * 0.26F;
        UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, id, f, f2, f3, f3, f4, 0.125F, 0.25F, 0.125F, 0.25F, -1, true);
        UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, id, f, f2, f3, f3, f4, 0.625F, 0.75F, 0.125F, 0.25F, -1, true);
    }

    private float compute31(float f, float f2, float f3) {
        BackgroundClientManager instance = BackgroundClientManager.INSTANCE;
        List list = instance.bots();
        if (this.bot21 != null && !list.contains(this.bot21)) {
            this.bot21 = null;
        }

        if (this.bot21 == null && !list.isEmpty()) {
            this.bot21 = (BackgroundClientManager.Bot)list.getFirst();
        }

        this.compute53(
            "bt.list",
            "Боты",
            "users",
            list.isEmpty() ? null : instance.online() + " из " + list.size(),
            f,
            f2,
            f3,
            makeF35(this, instance, list)
        );
        return f + f3 + 8.0F;
    }

    private static String formatText3(long l) {
        return l >= 3600L
            ? String.format(Locale.ROOT, "%d:%02d:%02d", l / 3600L, l / 60L % 60L, l % 60L)
            : String.format(Locale.ROOT, "%02d:%02d", l / 60L, l % 60L);
    }

    private static String normalizeText(ProxyConnectivityTest.Result result) {
        int obj = result.text().indexOf("IP ");
        return obj >= 0 ? result.text().substring(obj + 3).trim() : "работает";
    }

    private float compute30(float f, float f2, float f3) {
        BackgroundClientManager instance = BackgroundClientManager.INSTANCE;
        BackgroundClientManager.Bot bot = this.bot21;
        this.compute53(
            "bt.info", bot == null ? "Бот" : bot.label1, "user", bot == null ? null : bot.state11.label7, f, f2, f3, makeCls_0005Body17(this, bot, instance)
        );
        return f + f3 + 8.0F;
    }

    private void draw7(BackgroundClientManager.Bot bot, float f, float f2, float f3, float f4, boolean flag) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f4, 10.0F, -15921388);
        if (bot.state11 == BackgroundClientManager.State.CONTROLLED) {
            if (!UiDrawing.guiShapeRenderer20.check342(this.guiGraphicsExtractor3, f, f2, f3, f4, 10.0F, -1)) {
                UiDrawing.render37(this.guiGraphicsExtractor3, "monitor", f + f3 / 2.0F, f2 + f4 / 2.0F - 10.0F, 16.0F, UiDrawing.mute());
                UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Кадр игры недоступен", f + f3 / 2.0F, f2 + f4 / 2.0F + 12.0F, 11.0F, UiDrawing.computeIndex43());
            }
        } else {
            UiDrawing.guiShapeRenderer20.render186(this.guiGraphicsExtractor3, f, f2, f3, f4, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.2F), 3);
            if (!flag) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, f4, 10.0F, 1493172224);
                UiDrawing.render37(this.guiGraphicsExtractor3, "unplug", f + f3 / 2.0F, f2 + f4 / 2.0F - 10.0F, 16.0F, UiDrawing.mute());
                UiDrawing.measure8(
                    this.guiGraphicsExtractor3,
                    UiDrawing.face15,
                    bot.state11 == BackgroundClientManager.State.CONNECTING ? "Подключение…" : "Бот не в игре",
                    f + f3 / 2.0F,
                    f2 + f4 / 2.0F + 12.0F,
                    11.0F,
                    UiDrawing.computeIndex43()
                );
            } else {
                Minecraft minecraft = Minecraft.getInstance();
                Player player = minecraft.level != null ? minecraft.level.getPlayerByUUID(bot.uUID) : null;
                if (player != null) {
                    float obj = 180.0F + (float)Math.sin(this.stamp76 / 1.0E9 * 0.8) * 25.0F;
                    this.model(player, f + f3 - 120.0F, f2 + 6.0F, 100.0F, f4 - 12.0F, obj, false);
                } else {
                    UiDrawing.render37(this.guiGraphicsExtractor3, "monitor", f + f3 / 2.0F, f2 + f4 / 2.0F - 10.0F, 16.0F, UiDrawing.mute());
                    UiDrawing.measure8(
                        this.guiGraphicsExtractor3,
                        UiDrawing.face15,
                        "Экран виден, когда вы играете за этот аккаунт",
                        f + f3 / 2.0F,
                        f2 + f4 / 2.0F + 12.0F,
                        10.5F,
                        UiDrawing.computeIndex43()
                    );
                }

                String obj2 = Math.round(bot.coord) + "  " + Math.round(bot.coord2) + "  " + Math.round(bot.coord3);
                float f5 = UiDrawing.width(UiDrawing.face15, obj2, 9.5F) + 14.0F;
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f + 8.0F, f2 + 8.0F, f5, 18.0F, 6.0F, 1929379840);
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, obj2, f + 15.0F, f2 + 17.0F, 9.5F, -854792);
            }
        }
    }

    private void draw8(float f, float f2, float f3, String str, String str2, int i) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 57.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str, f + 12.0F, f2 + 17.0F, 10.5F, UiDrawing.mute());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, str2, f + 12.0F, f2 + 37.0F, 15.0F, i);
    }

    private static int computeIndex59(ProxyManager.Type type) {
        return switch (CosmeticProxyBackgroundSwitches.CASE_BY_PROXY_TYPE[type.ordinal()]) {
            case 1 -> UiDrawing.accent();
            case 2 -> -1002412;
            case 3 -> UiDrawing.computeIndex43();
            default -> throw new MatchException(null, null);
        };
    }

    private float compute32(float f, float f2, float f3) {
        BackgroundClientManager instance = BackgroundClientManager.INSTANCE;
        List list = ProxyManager.INSTANCE.proxies();
        this.compute53(
            "bt.proxy",
            "Прокси",
            "server",
            list.isEmpty() ? null : Integer.toString(list.size()),
            f,
            f2,
            f3,
            makeF36(this, instance, list)
        );
        return f + f3 + 8.0F;
    }

    private void draw13(String str, float f, float f2, float f3, float f4, String str2, boolean flag, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.chip." + str, f, f2, f3, f4, this.ratio457);
        float f5 = this.clickGuiScreen1.anim("cp.chip.on." + str, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20
            .render191(
                this.guiGraphicsExtractor3,
                f,
                f2,
                f3,
                f4,
                7.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.04F * obj), UiDrawing.blendColor3(UiDrawing.accent(), 0.16F), f5)
            );
        UiDrawing.measure8(
            this.guiGraphicsExtractor3,
            UiDrawing.face15,
            UiDrawing.resolveLabel5(UiDrawing.face15, str2, 11.0F, f3 - 8.0F),
            f + f3 / 2.0F,
            f2 + f4 / 2.0F,
            11.0F,
            UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), obj), UiDrawing.accent(), f5)
        );
        if (task != null) {
            this.clickGuiScreen1.clickable(f, f2, f3, f4, task, null);
        }
    }

    private static String resolveLabel12(String str) {
        String[] obj = str.split("=");
        String str3 = obj[0];

        String str2 = switch (str3) {
            case "sharpness" -> "Острота";
            case "unbreaking" -> "Прочность";
            case "mending" -> "Починка";
            case "protection" -> "Защита";
            case "efficiency" -> "Эффективность";
            case "fire_aspect" -> "Заговор огня";
            case "looting" -> "Добыча";
            case "power" -> "Сила";
            case "infinity" -> "Бесконечность";
            case "feather_falling" -> "Невесомость";
            case "thorns" -> "Шипы";
            case "fortune" -> "Удача";
            case "silk_touch" -> "Шёлковое касание";
            case "knockback" -> "Отдача";
            case "depth_strider" -> "Подводная ходьба";
            default -> obj[0].replace('_', ' ');
        };
        if (obj.length < 2) {
            return str2;
        }

        String[] obj2 = new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        int i = computeIndex58(obj[1]);
        return !str2.equals("Починка") && !str2.equals("Бесконечность") && !str2.equals("Шёлковое касание")
            ? str2 + " " + (i > 0 && i < obj2.length ? obj2[i] : obj[1])
            : str2;
    }

    private float compute34(float f, float f2, float f3) {
        AutoBuyManager instance = AutoBuyManager.INSTANCE;
        AutoBuyManager.Entry entry = this.entry124;
        this.compute53("ab.item", entry == null ? "Предмет" : entry.label175, "sliders", null, f, f2, f3, makeCls_0005Body18(this, entry, instance));
        return f + f3 + 8.0F;
    }

    private void process51(AutoBuyManager.Entry entry) {
        try {
            entry.stamp27 = Math.max(1L, Long.parseLong(this.inlineTextField13.text.replaceAll("[^0-9]", "").isBlank() ? "0" : this.inlineTextField13.text.replaceAll("[^0-9]", "")));
        } catch (NumberFormatException numberFormatException) {
        }

        AutoBuyManager.INSTANCE.save();
        this.blur();

    }

    private void process50(float f, float f2, float f3) {
        AutoBuyManager instance = AutoBuyManager.INSTANCE;
        this.compute53(
            "ab.log",
            "Лог покупок",
            "file",
            instance.entries20.isEmpty() ? null : instance.entries20.size() + " записей",
            f,
            f2,
            f3,
            makeF37(this, instance)
        );
    }

    private float item(String str, float f, float f2, float f3, String str2, String str3, boolean flag, Consumer consumer, Consumer consumer2, Runnable task) {
        float obj = str3 == null ? 44.0F : 52.0F;
        float f4 = this.clickGuiScreen1.hover("cp.it." + str, f, f2, f3, obj, this.ratio457);
        if (f4 > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, obj, 12.0F, UiDrawing.blendColor3(UiDrawing.computeIndex18(), 0.45F * f4));
        }

        float obj2 = f2 + obj / 2.0F;
        float f5 = f + 12.0F;
        if (consumer != null) {
            consumer.accept(new float[]{f5, obj2});
            f5 += 38.0F;
        }

        float obj3 = f3 - (f5 - f) - 110.0F;
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            flag ? UiDrawing.face16 : UiDrawing.face15,
            UiDrawing.resolveLabel5(UiDrawing.face16, str2, 14.0F, obj3),
            f5,
            str3 == null ? obj2 : obj2 - 8.0F,
            14.0F,
            flag ? UiDrawing.computeIndex47() : UiDrawing.computeIndex43()
        );
        if (str3 != null) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str3, 11.0F, obj3), f5, obj2 + 9.0F, 11.0F, UiDrawing.mute());
        }

        if (consumer2 != null) {
            consumer2.accept(new float[]{f + f3 - 12.0F, obj2});
        }

        if (task != null) {
            this.clickGuiScreen1.clickable(f, f2, f3 - (consumer2 != null ? 50 : 0), obj, task, null);
        }

        return obj + 4.0F;
    }

    private float compute42(String str, float f, float f2, float f3, String str2, String str3, Runnable task) {
        float obj = this.clickGuiScreen1.hover("cp.dash." + str, f, f2, f3, 44.0F, this.ratio457);
        if (obj > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f, f2, f3, 44.0F, 12.0F, UiDrawing.blendColor3(UiDrawing.computeIndex18(), 0.5F * obj));
        }

        WidgetDrawing.drawDashedBorder(this.guiGraphicsExtractor3, f, f2, f3, 44.0F, 12.0F, UiDrawing.mix(UiDrawing.line(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.3F), obj));
        UiDrawing.icon(this.guiGraphicsExtractor3, str2, f + 12.0F, f2 + 15.0F, 14.0F, UiDrawing.computeIndex43());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str3, f + 34.0F, f2 + 22.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), obj));
        this.clickGuiScreen1.clickable(f, f2, f3, 44.0F, task, null);
        return 48.0F;
    }

    public static String panelSubtitle(int i) {
        return switch (i) {
            case 5 -> ConfigProfileStore.INSTANCE.names().size() + " локальных";
            case 6 -> 6 + ThemeManager.INSTANCE.customLooks().size() + " пресетов";
            case 7 -> {
                Stream obj = ScriptRepository.INSTANCE.scripts().stream();
                ScriptRepository instance = ScriptRepository.INSTANCE;
                Objects.requireNonNull(ScriptRepository.INSTANCE);
                yield obj.filter(makePredicate45(instance)).count() + " из " + ScriptRepository.INSTANCE.scripts().size() + " активно";
            }
            case 8 -> MacroManager.INSTANCE.macros().size() + " макросов";
            case 9 -> CosmeticManager.INSTANCE.resolveList8().size() + " надето";
            case 10 -> SoundCloudPlayer.INSTANCE.hasClientId() ? "SoundCloud" : "не подключено";
            case 11 -> ClientChatService.state() == ClientChatService.State.ONLINE ? "в сети" : "не подключено";
            case 12 -> AutoBuyManager.INSTANCE.entries19.size() + " предметов";
            case 13 -> BackgroundClientManager.INSTANCE.online() + " из " + BackgroundClientManager.INSTANCE.bots().size() + " в игре";
            default -> "";
        };
    }

    private float lmb_buyLog_0(AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        float f6 = f5 + 58.0F;
        long l = autoBuyManager.entries20.stream().filter(((Predicate)((_p0) -> ClientScreen.readValue1106((AutoBuyManager.LogLine)_p0)))).count();
        String[][] strings = new String[][]{
            {"Потрачено", AutoBuyManager.shortMoney(autoBuyManager.stamp33)},
            {"Выгода", (autoBuyManager.stamp34 > 0L ? "+" : "") + AutoBuyManager.shortMoney(autoBuyManager.stamp34)},
            {"Куплено", String.valueOf(Math.max(l, autoBuyManager.stamp32))}
        };
        float f7 = (f4 - 16.0F) / 3.0F;

        for (int i = 0; i < 3; i++) {
            float obj2 = obj + i * (f7 + 8.0F);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj2, f6, f7, 57.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, strings[i][0], obj2 + 12.0F, f6 + 17.0F, 10.5F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, strings[i][1], obj2 + 12.0F, f6 + 37.0F, 15.0F, i == 1 && autoBuyManager.stamp34 > 0L ? -11746422 : UiDrawing.computeIndex47());
        }

        f6 = f5 + 125.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 98.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        long l2 = System.currentTimeMillis() / 3600000L;
        int[] ints = new int[12];
        int i2 = 1;

        for (AutoBuyManager.LogLine logLine : (Iterable<AutoBuyManager.LogLine>)(Object)(autoBuyManager.entries20)) {
            if (!logLine.tooExpensive()) {
                long obj3 = l2 - logLine.time() / 3600000L;
                if (obj3 >= 0L && obj3 < 12L) {
                    i2 = Math.max(i2, ++ints[11 - (int)obj3]);
                }
            }
        }

        DateTimeFormatter obj6 = DateTimeFormatter.ofPattern("HH:00").withZone(ZoneId.systemDefault());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Покупки по часам", obj + 12.0F, f6 + 19.0F, 11.0F, UiDrawing.computeIndex43());
        UiDrawing.measure10(
            this.guiGraphicsExtractor3,
            UiDrawing.face14,
            obj6.format(Instant.ofEpochMilli((l2 - 11L) * 3600000L)) + " – " + obj6.format(Instant.ofEpochMilli((l2 + 1L) * 3600000L)),
            obj + f4 - 12.0F,
            f6 + 19.5F,
            10.5F,
            UiDrawing.mute()
        );
        float f13 = (f4 - 24.0F - 66.0F) / 12.0F;

        for (int i3 = 0; i3 < 12; i3++) {
            float obj4 = this.clickGuiScreen1.anim("cp.ab.bar" + i3, (float)ints[i3] / i2, this.ratio457, 10.0F);
            float f8 = Math.max(4.0F, 40.0F * obj4);
            float f9 = obj + 12.0F + i3 * (f13 + 6.0F);
            UiDrawing.guiShapeRenderer20
                .render191(
                    this.guiGraphicsExtractor3,
                    f9,
                    f6 + 86.0F - f8,
                    f13,
                    f8,
                    3.0F,
                    i3 == 11 ? UiDrawing.accent() : UiDrawing.blendColor3(UiDrawing.accent(), ints[i3] > 0 ? 0.35F : 0.12F)
                );
            if (this.clickGuiScreen1.hover("cp.ab.barh" + i3, f9, f6 + 40.0F, f13, 48.0F, this.ratio457) > 0.6F) {
                this.clickGuiScreen1
                    .tooltip(
                        obj6.format(Instant.ofEpochMilli((l2 - 11L + i3) * 3600000L))
                            + " · "
                            + ints[i3]
                            + " "
                            + BaseMenuScreen.plural(ints[i3], "покупка", "покупки", "покупок"),
                        f9 + f13 / 2.0F,
                        f6 + 82.0F - f8
                    );
            }
        }

        this.draw14("Последние", obj, f5 + 235.0F);
        float f12 = f5 + 259.0F;
        if (autoBuyManager.entries20.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Покупок пока нет — включите модуль AutoBuy", obj + 2.0F, f12 + 10.0F, 11.0F, UiDrawing.mute());
            f12 += 30.0F;
        }

        DateTimeFormatter obj7 = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

        for (int i4 = 0; i4 < Math.min(30, autoBuyManager.entries20.size()); i4++) {
            AutoBuyManager.LogLine obj9 = (AutoBuyManager.LogLine)autoBuyManager.entries20.get(i4);
            float f15 = this.clickGuiScreen1.appear("cp.ab.log." + obj9.time() + obj9.item(), this.ratio457);
            float f10 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f10 * f15);
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, obj7.format(Instant.ofEpochMilli(obj9.time())), obj, f12 + 10.0F, 10.5F, UiDrawing.mute());
            ItemStack stack = AutoBuyManager.stackOf(obj9.item());
            if (!stack.isEmpty()) {
                HudDrawing.item(this.guiGraphicsExtractor3, stack, obj + 42.0F, f12 + 2.0F, 16.0F);
            }

            String obj5 = obj9.tooExpensive() ? "дорого" : "−" + AutoBuyManager.money(obj9.price());
            float f11 = UiDrawing.width(UiDrawing.face15, obj5, 11.0F);
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face15,
                UiDrawing.resolveLabel5(UiDrawing.face15, obj9.name(), 11.5F, f4 - 68.0F - f11 - 12.0F),
                obj + 68.0F,
                f12 + 10.0F,
                11.5F,
                obj9.tooExpensive() ? UiDrawing.computeIndex43() : UiDrawing.computeIndex47()
            );
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, obj5, obj + f4, f12 + 10.0F, 11.0F, obj9.tooExpensive() ? UiDrawing.mute() : -1748141);
            UiDrawing.guiShapeRenderer20.draw41(f10);
            f12 += 30.0F * f15;
        }

        if (!autoBuyManager.entries20.isEmpty()) {
            float obj8 = f12 + 6.0F;
            float f14 = this.clickGuiScreen1.hover("cp.ab.clear", obj, obj8, f4, 28.0F, this.ratio457);
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Очистить лог", obj + f4 / 2.0F, obj8 + 14.0F, 11.0F, UiDrawing.mix(UiDrawing.mute(), -1748141, f14));
            ClickGuiScreen clickGuiScreen = this.clickGuiScreen1;
            Objects.requireNonNull(autoBuyManager);
            clickGuiScreen.clickable(obj, obj8, f4, 28.0F, makeRunnable209(autoBuyManager), null);
            f12 = obj8 + 30.0F;
        }

        return f12 - f2;
    }

    private static boolean lmb_buyLog_1(AutoBuyManager.LogLine logLine) {
        return !logLine.tooExpensive();
    }

    private float lmb_buyItem_0(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        if (entry == null) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Выберите или добавьте предмет", obj, f5 + 72.0F, 11.5F, UiDrawing.computeIndex43());
            return 40.0F;
        }

        float obj2 = f5 + 58.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj2, f4, 62.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        this.draw9(entry, obj + 12.0F, obj2 + 12.0F, 38.0F);
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, entry.label175, 14.0F, f4 - 76.0F), obj + 62.0F, obj2 + 23.0F, 14.0F, UiDrawing.computeIndex47());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, entry.label168, 10.5F, f4 - 76.0F), obj + 62.0F, obj2 + 42.0F, 10.5F, UiDrawing.mute());
        this.draw14("Макс. цена", obj, f5 + 132.0F);
        if (!this.inlineTextField13.focused) {
            this.inlineTextField13.set(Long.toString(entry.stamp27));
        }

        this.draw12(this.inlineTextField13, "ab.price", obj, f5 + 156.0F, f4, 28.0F, true, "coins", makeRunnable210(this, entry));
        this.draw14("Количество", obj, f5 + 199.0F);
        int[] ints = new int[]{1, 4, 16, 64};
        float f6 = (f4 - 18.0F) / 4.0F;

        for (int i = 0; i < 4; i++) {
            int obj3 = ints[i];
            this.draw13(
                "ab.cnt" + i,
                obj + i * (f6 + 6.0F),
                f5 + 223.0F,
                f6,
                28.0F,
                String.valueOf(obj3),
                entry.count164 == obj3,
                makeRunnable211(entry, obj3, autoBuyManager)
            );
        }

        this.draw14("Зачарования", obj, f5 + 263.0F);
        float f10 = f5 + 287.0F;
        float f7 = UiDrawing.width(UiDrawing.face15, "Любые", 11.0F) + 20.0F;
        this.draw13("ab.ench.any", obj, f10, f7, 24.0F, "Любые", entry.entries18.isEmpty(), makeRunnable212(entry, autoBuyManager));
        float f9 = obj + (f7 + 6.0F);

        for (String str : (Iterable<String>)(Object)(new ArrayList(entry.entries18))) {
            String obj4 = resolveLabel12(str);
            float f8 = UiDrawing.width(UiDrawing.face15, obj4, 11.0F) + 20.0F;
            if (f9 + f8 > obj + f4) {
                f9 = obj;
                f10 += 30.0F;
            }

            this.draw13("ab.ench." + str, f9, f10, f8, 24.0F, obj4, true, makeRunnable213(entry, str, autoBuyManager));
            f9 += f8 + 6.0F;
        }

        float obj5 = f10 + 34.0F;
        this.draw14("Проверка", obj, obj5 + 2.0F);
        this.draw16("ab.interval", obj, obj5 + 26.0F, f4, "Интервал", String.valueOf(autoBuyManager.count172), " мс", (autoBuyManager.count172 - 300) / 2700.0F, makeConsumer29(autoBuyManager));
        this.compute44("ab.notify", obj, obj5 + 69.0F, f4, "Уведомлять о покупке", null, autoBuyManager.enabled53, makeRunnable214(autoBuyManager));
        float f11 = Math.max(obj5 + 69.0F + 30.0F, f5 + 576.0F);
        this.draw30("ab.delete", obj, f11, 96.0F, "trash", "Удалить", false, makeRunnable215(this, autoBuyManager, entry));
        this.draw30("ab.save", obj + 104.0F, f11, f4 - 104.0F, "save", "Сохранить", true, makeRunnable216(this, entry, autoBuyManager));
        return f11 + 36.0F - f2;
    }

    private void lmb_buyItem_8(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        this.process51(entry);
        autoBuyManager.save();
        this.status("Сохранено");
    }

    private void lmb_buyItem_7(AutoBuyManager autoBuyManager, AutoBuyManager.Entry entry) {
        this.entry124 = null;
        autoBuyManager.remove(entry);
        this.status("Удалено: " + entry.label175);
    }

    private static void lmb_buyItem_6(AutoBuyManager autoBuyManager) {
        autoBuyManager.enabled53 = !autoBuyManager.enabled53;
        autoBuyManager.save();
    }

    private static void lmb_buyItem_5(AutoBuyManager autoBuyManager, Float f) {
        autoBuyManager.count172 = 300 + Math.round(f * 2700.0F / 50.0F) * 50;
        autoBuyManager.save();
    }

    private static void lmb_buyItem_4(AutoBuyManager.Entry entry, String str, AutoBuyManager autoBuyManager) {
        entry.entries18.remove(str);
        autoBuyManager.save();
    }

    private static void lmb_buyItem_3(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        entry.entries18.clear();
        autoBuyManager.save();
    }

    private static void lmb_buyItem_2(AutoBuyManager.Entry entry, int i, AutoBuyManager autoBuyManager) {
        entry.count164 = i;
        autoBuyManager.save();
    }

    private void lmb_buyItem_1(AutoBuyManager.Entry entry) {
        this.process51(entry);
    }

    private float lmb_botProxies_0(BackgroundClientManager backgroundClientManager, List list, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 6.0F;
        float f6 = (f4 - 16.0F) / 3.0F;
        long l = backgroundClientManager.computeKey();
        this.draw8(obj, f5 + 12.0F, f6, "Прокси", Integer.toString(list.size()), UiDrawing.computeIndex47());
        this.draw8(obj + f6 + 8.0F, f5 + 12.0F, f6, "Живые", Long.toString(backgroundClientManager.aliveProxies()), -11746422);
        this.draw8(obj + 2.0F * (f6 + 8.0F), f5 + 12.0F, f6, "Ср. пинг", l < 0L ? "—" : l + " ms", UiDrawing.computeIndex47());
        this.draw14("Список", obj, f5 + 79.0F);
        if (!list.isEmpty()) {
            float obj6 = obj + f4;
            float f13 = f5 + 86.0F;
            int i5 = UiDrawing.accent();
            Objects.requireNonNull(backgroundClientManager);
            this.draw18("bt.testall", "Проверить все", obj6, f13, i5, makeRunnable217(backgroundClientManager));
        }

        ProxyManager.Proxy obj2 = this.bot21 == null ? null : backgroundClientManager.resolveProxy(this.bot21);
        float f7 = f5 + 103.0F;

        for (int i = 0; i < list.size(); i++) {
            ProxyManager.Proxy obj3 = (ProxyManager.Proxy)list.get(i);
            String str = "bt.px" + i;
            float f8 = this.clickGuiScreen1.hover("cp." + str, obj, f7, f4, 50.0F, this.ratio457);
            float f9 = this.clickGuiScreen1.anim("cp.s." + str, obj3.equals(obj2) ? 1.0F : 0.0F, this.ratio457, 14.0F);
            UiDrawing.guiShapeRenderer20
                .render191(
                    this.guiGraphicsExtractor3,
                    obj,
                    f7,
                    f4,
                    50.0F,
                    10.0F,
                    UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f8), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f9)
                );
            if (f9 > 0.01F) {
                UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, f7, f4, 50.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * f9), 1.0F);
            }

            int obj4 = computeIndex59(obj3.type());
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 10.0F, f7 + 14.0F, 52.0F, 22.0F, 6.0F, UiDrawing.blendColor3(obj4, 0.14F));
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, obj3.type().label, obj + 36.0F, f7 + 25.0F, 9.5F, obj4);
            ProxyConnectivityTest.Result result2 = backgroundClientManager.result(obj3);
            String str2 = backgroundClientManager.hasMatch3(obj3)
                ? "проверка…"
                : (result2 == null ? "не проверен" : (result2.ok() ? (result2.millis() >= 0L ? result2.millis() + " ms" : "ok") : "нет ответа"));
            int i2 = backgroundClientManager.hasMatch3(obj3) || result2 == null ? UiDrawing.mute() : (!result2.ok() ? -1748141 : (result2.millis() > 150L ? -1002412 : -11746422));
            float f10 = UiDrawing.width(UiDrawing.face15, str2, 11.0F) + 11.0F;
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, obj3.host(), 11.5F, f4 - 90.0F - f10),
                obj + 72.0F,
                f7 + 17.5F,
                11.5F,
                UiDrawing.computeIndex47()
            );
            String str3 = ":" + obj3.port() + (obj3.hasLogin() ? " · " + obj3.user() : "");
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str3, 10.5F, f4 - 150.0F), obj + 72.0F, f7 + 34.0F, 10.5F, UiDrawing.mute());
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 - 12.0F - f10, f7 + 13.0F, 6.0F, 6.0F, 3.0F, i2);
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, str2, obj + f4 - 12.0F, f7 + 16.0F, 11.0F, i2);
            int i3 = backgroundClientManager.computeIndex3(obj3);
            UiDrawing.measure10(
                this.guiGraphicsExtractor3,
                UiDrawing.face15,
                i3 == 0 ? "свободен" : i3 + " " + BaseMenuScreen.plural(i3, "бот", "бота", "ботов"),
                obj + f4 - 12.0F,
                f7 + 33.0F,
                10.0F,
                UiDrawing.mute()
            );
            this.clickGuiScreen1.clickable(obj, f7, f4, 50.0F, makeRunnable218(this, backgroundClientManager, obj3), makeRunnable219(i));
            f7 += 60.0F;
        }

        if (list.isEmpty()) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f7, f4, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "server", obj + 22.0F, f7 + 32.0F, 15.0F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Прокси не добавлены", obj + 44.0F, f7 + 24.0F, 12.0F, UiDrawing.computeIndex47());
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face14,
                UiDrawing.resolveLabel5(UiDrawing.face14, "Импорт из буфера: host:port:user:pass или socks5://…", 10.5F, f4 - 56.0F),
                obj + 44.0F,
                f7 + 42.0F,
                10.5F,
                UiDrawing.mute()
            );
            f7 += 74.0F;
        }

        float obj5 = Math.max(f7 + 2.0F, f5 + 405.0F);
        this.draw14("Распределение по ботам", obj, obj5);
        BackgroundClientManager.Mode[] modeArr = BackgroundClientManager.Mode.values();
        String[] strings = new String[modeArr.length];

        for (int i4 = 0; i4 < modeArr.length; i4++) {
            strings[i4] = modeArr[i4].label5;
        }

        this.draw15("bt.mode", strings, backgroundClientManager.mode().ordinal(), obj, obj5 + 24.0F, f4, makeIntConsumer9(backgroundClientManager, modeArr));
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, backgroundClientManager.mode().label6, 10.0F, f4), obj, obj5 + 72.5F, 10.0F, UiDrawing.mute());
        float f11 = obj5 + 88.0F;
        this.compute44("bt.reconnect", obj, f11, f4, "Переподключать после кика", null, backgroundClientManager.check3(), makeRunnable220(backgroundClientManager));
        this.compute44("bt.keep", obj, f11 + 40.0F, f4, "Оставаться на сервере при выходе", null, backgroundClientManager.keepOnLeave(), makeRunnable221(backgroundClientManager));
        float f12 = Math.max(f11 + 84.0F, f5 + 530.0F);
        this.draw30("bt.import", obj, f12, 112.0F, "download", "Импорт", false, makeRunnable222(this, backgroundClientManager));
        this.draw30("bt.addproxy", obj + 120.0F, f12, f4 - 120.0F, "plus", "Добавить прокси", true, ((Runnable)(() -> { ClientScreen.writeValue770(); })));
        return f12 + 36.0F - f2;
    }

    private static void lmb_botProxies_7() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new ProxyScreen(minecraft.gui.screen()));
    }

    private void lmb_botProxies_6(BackgroundClientManager backgroundClientManager) {
        int obj = backgroundClientManager.computeIndex4(Minecraft.getInstance().keyboardHandler.getClipboard());
        this.status(obj == 0 ? "В буфере нет прокси (host:port:user:pass)" : "Импортировано прокси: " + obj);
    }

    private static void lmb_botProxies_5(BackgroundClientManager backgroundClientManager) {
        backgroundClientManager.process9(!backgroundClientManager.keepOnLeave());
    }

    private static void lmb_botProxies_4(BackgroundClientManager backgroundClientManager) {
        backgroundClientManager.process8(!backgroundClientManager.check3());
    }

    private static void lmb_botProxies_3(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Mode[] modeArr, int i) {
        backgroundClientManager.process10(modeArr[i]);
    }

    private static void lmb_botProxies_2(int i) {
        ProxyManager.INSTANCE.remove(i);
    }

    private void lmb_botProxies_1(BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        if (this.bot21 == null) {
            backgroundClientManager.test(proxy);
        } else {
            backgroundClientManager.process11(this.bot21, proxy);
            if (backgroundClientManager.result(proxy) == null) {
                backgroundClientManager.test(proxy);
            }

            this.status("Прокси назначен боту " + this.bot21.label1);
        }
    }

    private float lmb_botDetails_0(BackgroundClientManager.Bot bot, BackgroundClientManager backgroundClientManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 6.0F;
        if (bot == null) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f5 + 12.0F, f4, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "user", obj + 22.0F, f5 + 44.0F, 15.0F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Бот не выбран", obj + 44.0F, f5 + 36.0F, 12.0F, UiDrawing.computeIndex47());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14,"Выберите бота в списке",10.5F,f4-56), obj + 44.0F, f5 + 54.0F, 10.5F, UiDrawing.mute());
            return f5 + 88.0F - f2;
        }

        boolean obj2 = bot.state11 == BackgroundClientManager.State.ONLINE;
        int i = computeIndex56(bot.state11);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f5 + 12.0F, f4, 62.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        this.draw6(bot, obj + 12.0F, f5 + 24.0F, 38.0F);
        String str = obj2 && bot.stamp3 >= 0L ? (bot.enabled2 ? "Ваш аккаунт · " : "В игре · ") + bot.stamp3 + " ms" : resolveLabel11(bot);
        float f6 = UiDrawing.width(UiDrawing.face15, str, 11.0F) + 14.0F;
        UiDrawing.text(
            this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, bot.label1, 14.0F, f4 - 80.0F - f6), obj + 62.0F, f5 + 35.0F, 14.0F, UiDrawing.computeIndex47()
        );
        boolean flag = bot.state11 == BackgroundClientManager.State.CONTROLLED;
        String str2 = flag
            ? "Вы играете за него · " + backgroundClientManager.resolveLabel2() + " ждёт на сервере"
            : (
                bot.enabled2
                    ? (backgroundClientManager.check4(bot) ? "Ваша основа · на паузе, не выходила с " : "Ваша основа · в фоне на ") + bot.label4
                    : (
                        obj2
                            ? bot.label4 + " · " + formatText3(bot.computeKey2()) + " в игре"
                            : (
                                bot.state11 == BackgroundClientManager.State.KICKED && !bot.label3.isEmpty()
                                    ? bot.label3
                                    : (bot.state11 == BackgroundClientManager.State.CONNECTING ? "Подключение к " + bot.label4 : "Не подключён")
                            )
                    )
            );
        UiDrawing.text(
            this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str2, 10.5F, f4 - 80.0F - f6), obj + 62.0F, f5 + 54.0F, 10.5F, UiDrawing.mute()
        );
        this.measure19(obj + f4 - 12.0F, f5 + 43.0F, str, i, 26.0F, 11.0F);
        ProxyManager.Proxy proxy = backgroundClientManager.resolveProxy(bot);
        this.draw14("Прокси", obj, f5 + 84.0F);
        if (proxy != null) {
            this.draw18("bt.check", backgroundClientManager.hasMatch3(proxy) ? "Проверка…" : "Проверить", obj + f4, f5 + 91.0F, UiDrawing.accent(), makeRunnable223(backgroundClientManager, proxy));
        }

        float obj3 = f5 + 108.0F;
        float f7 = this.clickGuiScreen1.hover("cp.bt.pf", obj, obj3, f4, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj3, f4, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.03F * f7));
        UiDrawing.icon(this.guiGraphicsExtractor3, proxy == null ? "link" : "server", obj + 10.0F, obj3 + 8.0F, 12.0F, UiDrawing.mute());
        String str3 = proxy == null ? "Без прокси" : proxy.address() + (proxy.hasLogin() ? " · " + proxy.user() : "");
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face15,
            UiDrawing.resolveLabel5(UiDrawing.face15, str3, 11.5F, f4 - 110.0F),
            obj + 30.0F,
            obj3 + 14.0F,
            11.5F,
            proxy == null ? UiDrawing.computeIndex43() : UiDrawing.computeIndex47()
        );
        if (proxy != null) {
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, proxy.type().label, obj + f4 - 28.0F, obj3 + 14.0F, 10.5F, UiDrawing.mute());
        }

        UiDrawing.icon(this.guiGraphicsExtractor3, "chevd", obj + f4 - 20.0F, obj3 + 9.0F, 10.0F, UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex47(), f7));
        this.clickGuiScreen1.clickable(obj, obj3, f4, 28.0F, makeRunnable224(this, proxy, backgroundClientManager, bot, obj2), makeRunnable225(backgroundClientManager, bot));
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Внешний IP", obj, f5 + 153.0F, 10.5F, UiDrawing.mute());
        ProxyConnectivityTest.Result result2 = proxy == null ? null : backgroundClientManager.result(proxy);
        String str4 = proxy == null
            ? "напрямую, без прокси"
            : (
                backgroundClientManager.hasMatch3(proxy)
                    ? "проверка…"
                    : (result2 == null ? "не проверен" : (result2.ok() ? normalizeText(result2) + (result2.millis() >= 0L ? " · " + result2.millis() + " ms" : "") : result2.text()))
            );
        int i2 = result2 != null && !result2.ok() ? -1748141 : UiDrawing.computeIndex43();
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str4, 10.5F, f4 - 70.0F), obj + 64.0F, f5 + 153.0F, 10.5F, i2);
        this.draw14("Экран бота", obj, f5 + 170.0F);
        if (obj2) {
            float obj4 = 0.55F + 0.45F * (float)Math.abs(Math.sin(this.stamp76 / 1.0E9 * 2.4));
            String str5 = "LIVE" + (bot.stamp3 >= 0L ? " · " + bot.stamp3 + " ms" : "");
            float f8 = UiDrawing.width(UiDrawing.face15, str5, 10.5F);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 - f8 - 11.0F, f5 + 174.0F, 6.0F, 6.0F, 3.0F, UiDrawing.blendColor3(-1748141, obj4));
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, str5, obj + f4, f5 + 177.0F, 10.5F, UiDrawing.computeIndex43());
        } else {
            UiDrawing.measure10(
                this.guiGraphicsExtractor3, UiDrawing.face15, flag ? "это ваш экран" : "нет связи", obj + f4, f5 + 177.0F, 10.5F, flag ? UiDrawing.accent() : UiDrawing.mute()
            );
        }

        this.draw7(bot, obj, f5 + 194.0F, f4, 128.0F, obj2);
        LocalPlayer player2 = flag ? Minecraft.getInstance().player : null;
        this.draw14("Инвентарь", obj, f5 + 332.0F);
        int i5 = bot.computeIndex7();
        if (player2 != null) {
            i5 = 0;

            for (int i6 = 9; i6 <= 44; i6++) {
                if (!player2.inventoryMenu.getSlot(i6).getItem().isEmpty()) {
                    i5++;
                }
            }
        }

        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, i5 + " / 36", obj + f4, f5 + 339.0F, 10.5F, UiDrawing.mute());
        float f10 = obj + (f4 - 320.0F) / 2.0F;

        for (int i3 = 0; i3 < 4; i3++) {
            float obj5 = i3 < 3 ? f5 + 356.0F + i3 * 36 : f5 + 470.0F;

            for (int i4 = 0; i4 < 9; i4++) {
                int obj6 = i3 < 3 ? 9 + i3 * 9 + i4 : 36 + i4;
                float f9 = f10 + i4 * 36;
                boolean flag2 = i3 == 3 && i4 == (player2 != null ? player2.getInventory().getSelectedSlot() : bot.count9);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9, obj5, 32.0F, 32.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), flag2 ? 0.08F : 0.05F));
                if (flag2 && (obj2 || player2 != null)) {
                    UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f9, obj5, 32.0F, 32.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.55F), 1.0F);
                }

                ItemStack obj7 = player2 != null ? player2.inventoryMenu.getSlot(obj6).getItem() : bot.itemStackArray[obj6];
                if (!obj7.isEmpty()) {
                    HudDrawing.item(this.guiGraphicsExtractor3, obj7, f9 + 4.0F, obj5 + 4.0F, 24.0F);
                    if (obj7.getCount() > 1) {
                        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face16, Integer.toString(obj7.getCount()), f9 + 30.0F, obj5 + 25.0F, 9.0F, -1);
                    }

                    if (this.clickGuiScreen1.hover("cp.bt.slot" + obj6, f9, obj5, 32.0F, 32.0F, this.ratio457) > 0.5F) {
                        this.status(obj7.getHoverName().getString());
                    }
                }
            }
        }

        float obj8 = f5 + 530.0F;
        if (flag) {
            String obj10 = "Вернуться в " + backgroundClientManager.resolveLabel2();
            Objects.requireNonNull(backgroundClientManager);
            this.draw30("bt.back", obj, obj8, f4, "logout", obj10, true, makeRunnable226(backgroundClientManager));
            return obj8 + 36.0F - f2;
        }

        if (!bot.enabled2) {
            this.draw30("bt.enter", obj, obj8, 120.0F, "login", "Зайти", true, makeRunnable229(this, backgroundClientManager, bot));
            return obj8 + 36.0F - f2;
        }

        boolean obj9 = this.bot20 == bot && System.currentTimeMillis() - this.stamp79 < 3000L;
        if (!backgroundClientManager.check4(bot) && backgroundClientManager.resolveBot() == null && Minecraft.getInstance().player != null) {
            this.draw30(
                "bt.leave",
                obj,
                obj8,
                f4,
                "unplug",
                obj9 ? "Нажмите ещё раз — выйти с сервера" : "Выйти с сервера",
                false,
                makeFalse(this, bot)
            );
        } else {
            this.draw30("bt.home", obj, obj8, f4 - 112.0F, "logout", "Вернуться в " + bot.label1, true, makeRunnable227(this, backgroundClientManager, bot));
            this.draw30("bt.leave", obj + f4 - 104.0F, obj8, 104.0F, "unplug", obj9 ? "Точно?" : "Выйти", false, makeRunnable228(this, bot));
        }

        return obj8 + 36.0F - f2;
    }

    private void lmb_botDetails_7(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        String obj = backgroundClientManager.resolveLabel(bot);
        if (obj != null) {
            this.status(obj);
        }
    }

    private void lmb_botDetails_6(BackgroundClientManager.Bot bot) {
        this.reset8(bot);
    }

    private void lmb_botDetails_5(BackgroundClientManager.Bot bot) {
        this.reset8(bot);
    }

    private void lmb_botDetails_4(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        String obj = backgroundClientManager.resolveLabel(bot);
        if (obj != null) {
            this.status(obj);
        }
    }

    private static void lmb_botDetails_3(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        backgroundClientManager.process11(bot, null);
    }

    private void lmb_botDetails_2(ProxyManager.Proxy proxy, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, boolean flag) {
        List obj = ProxyManager.INSTANCE.proxies();
        if (obj.isEmpty()) {
            this.status("Добавьте прокси в панели справа");
        } else {
            int obj2 = proxy == null ? -1 : obj.indexOf(proxy);
            ProxyManager.Proxy proxy2 = obj2 + 1 < obj.size() ? (ProxyManager.Proxy)obj.get(obj2 + 1) : null;
            backgroundClientManager.process11(bot, proxy2);
            if (proxy2 != null && backgroundClientManager.result(proxy2) == null) {
                backgroundClientManager.test(proxy2);
            }

            if (flag) {
                this.status("Прокси применится после переподключения");
            }
        }
    }

    private static void lmb_botDetails_1(BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        backgroundClientManager.test(proxy);
    }

    private float lmb_botList_0(BackgroundClientManager backgroundClientManager, List list, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 6.0F;
        Runnable task = makeRunnable230(this, backgroundClientManager);
        this.draw12(this.inlineTextField18, "bt.nick", obj, f5 + 12.0F, f4 - 40.0F, 28.0F, false, "user", task);
        this.draw23("bt.add", obj + f4 - 32.0F, f5 + 12.0F, 32.0F, 28.0F, "plus", true, task);
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face14,
            UiDrawing.resolveLabel5(UiDrawing.face14, "Несколько ников — через запятую · # заменится на случайную цифру", 10.0F, f4),
            obj,
            f5 + 56.5F,
            10.0F,
            UiDrawing.mute()
        );
        this.draw14("Аккаунты", obj, f5 + 73.0F);
        float f6 = f5 + 97.0F;
        Minecraft minecraft = Minecraft.getInstance();
        String name = minecraft.getUser().getName();
        if (backgroundClientManager.resolveBot2(name) == null) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 54.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.07F));
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, f6, f4, 54.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.25F), 1.0F);
            PlayerInfo playerInfo = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(minecraft.getUser().getProfileId());
            Identifier id = (playerInfo != null ? playerInfo.getSkin() : DefaultPlayerSkin.get(minecraft.getUser().getProfileId())).body().texturePath();
            UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, id, obj + 10.0F, f6 + 10.0F, 34.0F, 34.0F, 8.8F, 0.125F, 0.25F, 0.125F, 0.25F, -1, true);
            UiDrawing.guiShapeRenderer20.render190(this.guiGraphicsExtractor3, id, obj + 10.0F, f6 + 10.0F, 34.0F, 34.0F, 8.8F, 0.625F, 0.75F, 0.125F, 0.25F, -1, true);
            float f7 = UiDrawing.width(UiDrawing.face15, "Вы", 9.5F) + 14.0F;
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, name, 12.0F, f4 - 100.0F - f7), obj + 54.0F, f6 + 20.0F, 12.0F, UiDrawing.computeIndex47()
            );
            ServerData currentServer = minecraft.getCurrentServer();
            String str = minecraft.player == null
                ? "Не на сервере"
                : (currentServer != null ? "Текущий аккаунт · " + currentServer.ip : "Текущий аккаунт · одиночная игра");
            UiDrawing.icon(this.guiGraphicsExtractor3, "user", obj + 54.0F, f6 + 33.0F, 10.0F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str, 10.5F, f4 - 112.0F - f7), obj + 69.0F, f6 + 38.0F, 10.5F, UiDrawing.mute()
            );
            this.measure19(obj + f4 - 12.0F, f6 + 27.0F, "Вы", UiDrawing.accent(), 18.0F, 9.5F);
            f6 += 64.0F;
        }

        for (BackgroundClientManager.Bot bot : (Iterable<BackgroundClientManager.Bot>)(Object)(list)) {
            String obj2 = "bt." + bot.label1;
            boolean flag2 = bot == this.bot21;
            float f9 = this.clickGuiScreen1.hover("cp." + obj2, obj, f6, f4, 54.0F, this.ratio457);
            float f10 = this.clickGuiScreen1.anim("cp.s." + obj2, flag2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
            UiDrawing.guiShapeRenderer20
                .render191(
                    this.guiGraphicsExtractor3,
                    obj,
                    f6,
                    f4,
                    54.0F,
                    10.0F,
                    UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f9), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f10)
                );
            if (f10 > 0.01F) {
                UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, f6, f4, 54.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * f10), 1.0F);
            }

            this.draw6(bot, obj + 10.0F, f6 + 10.0F, 34.0F);
            String str2 = resolveLabel11(bot);
            float f8 = UiDrawing.width(UiDrawing.face15, str2, 9.5F) + 14.0F;
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, bot.label1, 12.0F, f4 - 100.0F - f8), obj + 54.0F, f6 + 20.0F, 12.0F, UiDrawing.computeIndex47()
            );
            ProxyManager.Proxy proxy = backgroundClientManager.resolveProxy(bot);
            String str3 = bot.enabled2
                ? "Основа · стоит на сервере, пакеты идут"
                : (
                    bot.state11 == BackgroundClientManager.State.KICKED && !bot.label3.isEmpty()
                        ? bot.label3
                        : (proxy == null ? (bot.label2.isEmpty() ? "Без прокси" : "Прокси удалён") : proxy.type().label + " · " + proxy.host())
                );
            UiDrawing.icon(this.guiGraphicsExtractor3, proxy == null ? "link" : "server", obj + 54.0F, f6 + 33.0F, 10.0F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str3, 10.5F, f4 - 112.0F - f8), obj + 69.0F, f6 + 38.0F, 10.5F, UiDrawing.mute()
            );
            this.measure19(obj + f4 - 12.0F, f6 + 27.0F, str2, computeIndex56(bot.state11), 18.0F, 9.5F);
            boolean flag = bot.state11 != BackgroundClientManager.State.CONTROLLED && !bot.enabled2;
            this.clickGuiScreen1.clickable(obj, f6, f4, 54.0F, makeRunnable231(this, bot), flag ? makeRunnable232(this, backgroundClientManager, bot) : null);
            f6 += 64.0F;
        }

        if (list.isEmpty()) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "users", obj + 22.0F, f6 + 32.0F, 15.0F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Ботов пока нет", obj + 44.0F, f6 + 24.0F, 12.0F, UiDrawing.computeIndex47());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14,"Добавьте ник в поле выше",10.5F,f4-56), obj + 44.0F, f6 + 42.0F, 10.5F, UiDrawing.mute());
            f6 += 74.0F;
        }

        return Math.max(f6, f5 + 566.0F) - f2;
    }

    private void lmb_botList_3(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        backgroundClientManager.remove(bot);
        if (this.bot21 == bot) {
            this.bot21 = null;
        }
    }

    private void lmb_botList_2(BackgroundClientManager.Bot bot) {
        this.bot21 = bot;
    }

    private void lmb_botList_1(BackgroundClientManager backgroundClientManager) {
        List obj = backgroundClientManager.add(this.inlineTextField18.text);
        if (obj.isEmpty()) {
            this.status("Ник: 3–16 символов — латиница, цифры, _");
        } else {
            this.inlineTextField18.clear();
            this.bot21 = (BackgroundClientManager.Bot)obj.getLast();
            this.status("Добавлено: " + obj.size());
        }
    }

    private static void lmb_new_8() {
    }

    private float lmb_buyList_1(AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        float f6 = f5 + 58.0F;

        for (AutoBuyManager.Entry entry : (Iterable<AutoBuyManager.Entry>)(Object)(new ArrayList(autoBuyManager.entries19))) {
            String obj2 = "ab" + System.identityHashCode(entry);
            boolean flag = entry == this.entry124;
            float f7 = this.clickGuiScreen1.hover("cp." + obj2, obj, f6, f4, 48.0F, this.ratio457);
            float f8 = this.clickGuiScreen1.anim("cp.s." + obj2, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
            UiDrawing.guiShapeRenderer20
                .render191(
                    this.guiGraphicsExtractor3,
                    obj,
                    f6,
                    f4,
                    48.0F,
                    10.0F,
                    UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f7), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f8)
                );
            if (f8 > 0.01F) {
                UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, f6, f4, 48.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * f8), 1.0F);
            }

            this.draw9(entry, obj + 9.0F, f6 + 12.0F, 24.0F);
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, entry.label175, 11.5F, f4 - 100.0F),
                obj + 43.0F,
                f6 + 16.5F,
                11.5F,
                entry.enabled50 ? UiDrawing.computeIndex47() : UiDrawing.computeIndex43()
            );
            UiDrawing.icon(this.guiGraphicsExtractor3, "coins", obj + 43.0F, f6 + 28.0F, 10.0F, entry.enabled50 ? UiDrawing.computeIndex43() : UiDrawing.mute());
            String str = "≤ " + AutoBuyManager.money(entry.stamp27) + (entry.count164 > 1 ? " / " + entry.count164 + " шт" : "");
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, str, obj + 57.0F, f6 + 33.0F, 10.5F, entry.enabled50 ? UiDrawing.computeIndex43() : UiDrawing.mute());
            float f9 = this.clickGuiScreen1.anim("cp.tg." + obj2, entry.enabled50 ? 1.0F : 0.0F, this.ratio457, 14.0F);
            UiDrawing.toggle(this.guiGraphicsExtractor3, obj + f4 - 37.0F, f6 + 16.0F, 28.0F, 16.0F, f9, 0.0F);
            this.clickGuiScreen1.clickable(obj, f6, f4 - 44.0F, 48.0F, makeRunnable233(this, entry), makeRunnable234(this, entry, autoBuyManager));
            this.clickGuiScreen1.clickable(obj + f4 - 44.0F, f6, 44.0F, 48.0F, makeRunnable235(entry, autoBuyManager), null);
            f6 += 58.0F;
        }

        if (autoBuyManager.entries19.isEmpty()) {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.render37(this.guiGraphicsExtractor3, "cart", obj + 22.0F, f6 + 32.0F, 15.0F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Список пуст", obj + 44.0F, f6 + 24.0F, 12.0F, UiDrawing.computeIndex47());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Возьмите предмет в руку и нажмите «Добавить»", obj + 44.0F, f6 + 42.0F, 10.5F, UiDrawing.mute());
            f6 += 74.0F;
        }

        this.draw14("Сервер", obj, f6 + 2.0F);
        float f10 = f6 + 26.0F;
        AutoBuyManager.Server[] serverArr = AutoBuyManager.Server.values();
        String[] strings = new String[serverArr.length];

        for (int i = 0; i < serverArr.length; i++) {
            strings[i] = serverArr[i].label181;
        }

        this.draw15("ab.server", strings, autoBuyManager.server1.ordinal(), obj, f10, f4, makeIntConsumer10(autoBuyManager, serverArr));
        f6 = f10 + 42.0F;
        float f11 = Math.max(f6, f5 + 576.0F);
        this.draw30("ab.add", obj, f11, f4, "plus", "Добавить предмет", false, makeRunnable236(this, autoBuyManager));
        return f11 + 36.0F - f2;
    }

    private void lmb_buyList_6(AutoBuyManager autoBuyManager) {
        AutoBuyManager.Entry obj = autoBuyManager.addFromHand(Minecraft.getInstance());
        if (obj == null) {
            this.status("Возьмите предмет в руку");
        } else {
            this.entry124 = obj;
        }
    }

    private static void lmb_buyList_5(AutoBuyManager autoBuyManager, AutoBuyManager.Server[] serverArr, int i) {
        autoBuyManager.server1 = serverArr[i];
        autoBuyManager.save();
    }

    private static void lmb_buyList_4(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        entry.enabled50 = !entry.enabled50;
        autoBuyManager.save();
    }

    private void lmb_buyList_3(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        if (this.entry124 == entry) {
            this.entry124 = null;
        }

        autoBuyManager.remove(entry);
    }

    private void lmb_buyList_2(AutoBuyManager.Entry entry) {
        this.entry124 = entry;
        this.inlineTextField13.set(Long.toString(entry.stamp27));
    }

    private static boolean lmb_buyList_0(AutoBuyManager.Entry entry) {
        return entry.enabled50;
    }

    private void lmb_shareActiveConfig_1(String str) {
        this.status("Облако: " + str);
    }

    private void lmb_shareActiveConfig_0(String str) {
        this.inlineTextField10.set((this.inlineTextField10.text.isBlank() ? "" : this.inlineTextField10.text.strip() + " ") + str);
        this.enabled84 = false;
        this.status("Код " + str + " вставлен в сообщение");
    }

    private float lmb_ircChat_0(boolean flag, float f, float f2, float f3) {
        float obj = f + 12.0F;
        float f4 = f3 - 24.0F;
        float f5 = f2 - 52.0F;
        if (!this.label224.equals(this.label230)) {
            this.label230 = this.label224;
            this.clickGuiScreen1.resetAnim("irc.chat.in", 0.0F);
        }

        float obj2 = UiDrawing.smooth(this.clickGuiScreen1.anim("irc.chat.in", 1.0F, this.ratio457, 8.0F));
        float f6 = UiDrawing.guiShapeRenderer20.opacity();
        ArrayList list = new ArrayList();
        if (flag) {
            String obj3 = this.label224.substring(1);
            String name = ClientChatService.nick();

            for (DirectMessageStore.Msg msg : (Iterable<DirectMessageStore.Msg>)(Object)(DirectMessageStore.messages(obj3))) {
                list.add(
                    new String[]{
                        msg.self() ? name : obj3,
                        DirectMessageStore.clock(msg.at()),
                        msg.invite() ? "приглашение на сервер " + msg.inviteAddress() : msg.text(),
                        msg.self() ? "1" : ""
                    }
                );
            }
        } else {
            for (ClientChatService.Message message : (Iterable<ClientChatService.Message>)(Object)(ClientChatService.messages(this.label224))) {
                if (!message.system()) {
                    list.add(new String[]{message.from(), message.time(), message.text(), message.self() ? "1" : ""});
                }
            }
        }

        float obj6 = f5 + 552.0F;
        new ArrayList();
        float f14 = 0.0F;
        float f15 = obj6 - (f5 + 58.0F) - 12.0F;
        int i = list.size();

        for (int i2 = list.size() - 1; i2 >= 0; i = i2--) {
            String[] obj4 = (String[])list.get(i2);
            float f7 = 20 + UiComponent5.wrap(obj4[2], f4 - 42.0F, 12.0F, 4).size() * 18;
            if (pattern1.matcher(obj4[2]).find()) {
                f7 += 66.0F;
            }

            if (f14 + f7 + 14.0F > f15) {
                break;
            }

            f14 += f7 + 14.0F;
        }

        float obj7 = obj6 - 12.0F - f14;
        UiDrawing.guiShapeRenderer20.draw41(f6 * obj2);
        this.guiGraphicsExtractor3.pose().pushMatrix();
        this.guiGraphicsExtractor3.pose().translate(0.0F, 18.0F * (1.0F - obj2));
        if (list.isEmpty()) {
            UiDrawing.measure8(
                this.guiGraphicsExtractor3,
                UiDrawing.face15,
                ClientChatService.state() != ClientChatService.State.ONLINE && !flag ? "Подключитесь к IRC слева" : "Сообщений пока нет",
                obj + f4 / 2.0F,
                f5 + 300.0F,
                12.0F,
                UiDrawing.computeIndex43()
            );
            UiDrawing.measure8(
                this.guiGraphicsExtractor3,
                UiDrawing.face14,
                flag ? "Напишите первым" : "Сообщения в канале видят все пользователи Veylance",
                obj + f4 / 2.0F,
                f5 + 320.0F,
                10.5F,
                UiDrawing.mute()
            );
        } else {
            float obj8 = obj7 - 28.0F;
            if (obj8 > f5 + 58.0F) {
                float obj9 = UiDrawing.width(UiDrawing.face15, "Сегодня", 10.5F);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj8 + 7.0F, (f4 - obj9) / 2.0F - 10.0F, 1.0F, 0.0F, UiDrawing.line());
                UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Сегодня", obj + f4 / 2.0F, obj8 + 7.0F, 10.5F, UiDrawing.mute());
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + (f4 + obj9) / 2.0F + 10.0F, obj8 + 7.0F, (f4 - obj9) / 2.0F - 10.0F, 1.0F, 0.0F, UiDrawing.line());
            }
        }

        for (int i3 = i; i3 < list.size(); i3++) {
            String[] obj10 = (String[])list.get(i3);
            List list2 = UiComponent5.wrap(obj10[2], f4 - 42.0F, 12.0F, 4);
            AvatarTextures.draw(this.guiGraphicsExtractor3, obj10[0], obj, obj7, 32.0F, 8.0F);
            float f8 = obj + 42.0F;
            float f19 = f8 + (UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, obj10[0], f8, obj7 + 8.0F, 12.0F, UiDrawing.computeIndex47()) + 6.0F);
            if (!obj10[3].isEmpty()) {
                float obj5 = UiDrawing.width(UiDrawing.face16, "Вы", 9.0F) + 10.0F;
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f19, obj7, obj5, 16.0F, 4.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.16F));
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Вы", f19 + 5.0F, obj7 + 8.0F, 9.0F, UiDrawing.accent());
                f8 = f19 + (obj5 + 6.0F);
            } else {
                f8 = f19 + this.compute54(VeylanceApiClient.role(obj10[0]), f19, obj7 + 8.0F);
            }

            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, obj10[1], f8, obj7 + 8.5F, 10.0F, UiDrawing.mute());
            float f20 = obj7 + 28.0F;

            for (String str : (Iterable<String>)(Object)(list2)) {
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, str, obj + 42.0F, f20, 12.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), 0.6F));
                f20 += 18.0F;
            }

            Matcher obj12 = pattern1.matcher(obj10[2]);
            if (obj12.find()) {
                String obj13 = obj12.group();
                float f9 = obj + 42.0F;
                float f10 = f20 - 6.0F;
                float f11 = Math.min(394.0F, f4 - 42.0F);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9, f10, f11, 58.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
                UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f9, f10, f11, 58.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F), 1.0F);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9 + 11.0F, f10 + 11.0F, 36.0F, 36.0F, 8.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.16F));
                UiDrawing.render37(this.guiGraphicsExtractor3, "file", f9 + 29.0F, f10 + 29.0F, 15.0F, UiDrawing.accent());
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Конфиг Veylance", f9 + 57.0F, f10 + 21.0F, 12.0F, UiDrawing.computeIndex47());
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face18, obj13, f9 + 57.0F, f10 + 39.0F, 10.5F, UiDrawing.mute());
                float f12 = f9 + f11 - 104.0F;
                float f13 = this.clickGuiScreen1.hover("cp.irc.imp." + i3, f12, f10 + 15.0F, 93.0F, 28.0F, this.ratio457);
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f12, f10 + 15.0F, 93.0F, 28.0F, 9.0F, UiDrawing.computeIndex30(f13));
                UiDrawing.icon(this.guiGraphicsExtractor3, "download", f12 + 14.0F, f10 + 22.5F, 13.0F, UiDrawing.computeIndex36());
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Импорт", f12 + 34.0F, f10 + 29.0F, 11.5F, UiDrawing.computeIndex36());
                this.clickGuiScreen1.clickable(f12, f10 + 15.0F, 93.0F, 28.0F, makeRunnable237(this, obj13), null);
                f20 += 66.0F;
            }

            obj7 = f20 + 6.0F;
        }

        this.guiGraphicsExtractor3.pose().popMatrix();
        UiDrawing.guiShapeRenderer20.draw41(f6);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f - 4.0F, obj6 - 1.0F, f3 + 8.0F, 1.0F, 0.0F, UiDrawing.line());
        float f16 = obj6 + 12.0F;
        float f17 = this.clickGuiScreen1.hover("cp.irc.attach", obj, f16, 32.0F, 32.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f16, 32.0F, 32.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.05F * f17));
        UiDrawing.render37(this.guiGraphicsExtractor3, "plus", obj + 16.0F, f16 + 16.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f17));
        this.clickGuiScreen1.clickable(obj, f16, 32.0F, 32.0F, makeRunnable238(this), null);
        if (f17 > 0.6F) {
            this.clickGuiScreen1.tooltip("Поделиться активным конфигом", obj + 16.0F, f16 - 4.0F);
        }

        this.inlineTextField10.placeholder = flag ? "Написать " + this.label224.substring(1) : "Написать в #" + formatText4(this.label224);
        this.draw12(this.inlineTextField10, "irc.input", obj + 40.0F, f16, f4 - 120.0F, 32.0F, false, null, makeRunnable239(this));
        float f18 = this.clickGuiScreen1.hover("cp.irc.paste", obj + f4 - 72.0F, f16, 32.0F, 32.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 - 72.0F, f16, 32.0F, 32.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.05F * f18));
        UiDrawing.render37(this.guiGraphicsExtractor3, "copy", obj + f4 - 56.0F, f16 + 16.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f18));
        this.clickGuiScreen1.clickable(obj + f4 - 72.0F, f16, 32.0F, 32.0F, makeRunnable240(this), null);
        if (f18 > 0.6F) {
            this.clickGuiScreen1.tooltip("Вставить из буфера", obj + f4 - 56.0F, f16 - 4.0F);
        }

        float obj11 = this.clickGuiScreen1.hover("cp.irc.send", obj + f4 - 32.0F, f16, 32.0F, 32.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 - 32.0F, f16, 32.0F, 32.0F, 9.0F, UiDrawing.computeIndex30(obj11));
        UiDrawing.render37(this.guiGraphicsExtractor3, "send", obj + f4 - 16.0F, f16 + 16.0F, 14.0F, UiDrawing.computeIndex36());
        this.clickGuiScreen1.clickable(obj + f4 - 32.0F, f16, 32.0F, 32.0F, makeRunnable241(this), null);
        return obj6 + 56.0F - f2;
    }

    private void lmb_ircChat_2() {
        String obj = Minecraft.getInstance().keyboardHandler.getClipboard().replace('\n', ' ').strip();
        if (!obj.isEmpty()) {
            this.inlineTextField10.set(this.inlineTextField10.text + obj);
        }
    }

    private void lmb_ircChat_1(String str) {
        this.process59(str);
    }

    private float lmb_ircChats_0(float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.draw12(this.inlineTextField17, "irc.search", obj, f5 + 58.0F, f4, 30.0F, false, "search", ((Runnable)(() -> { ClientScreen.writeValue790(); })));
        String str = this.inlineTextField17.text.strip().toLowerCase(Locale.ROOT);
        if (!str.isEmpty()) {
            return this.compute48(str, obj, f5 + 98.0F, f4) - f2;
        }

        this.draw14("Каналы", obj, f5 + 100.0F);
        float f6 = f5 + 118.0F;

        for (String str2 : ClientChatService.CHANNELS) {
            boolean obj2 = str2.equals(this.label224);
            int i = obj2 ? 0 : ClientChatService.unread(str2);
            float f7 = this.clickGuiScreen1.hover("cp.irc.ch." + str2, obj, f6, f4, 32.0F, this.ratio457);
            float f8 = this.clickGuiScreen1.anim("cp.irc.ch.on." + str2, obj2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
            if (Math.max(f7, f8) > 0.01F) {
                UiDrawing.guiShapeRenderer20
                    .render191(
                        this.guiGraphicsExtractor3,
                        obj,
                        f6,
                        f4,
                        32.0F,
                        8.0F,
                        UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F * f7), UiDrawing.blendColor3(UiDrawing.accent(), 0.12F), f8)
                    );
            }

            UiDrawing.icon(this.guiGraphicsExtractor3, "hash", obj + 10.0F, f6 + 10.0F, 13.0F, obj2 ? UiDrawing.accent() : UiDrawing.mute());
            FontRenderer.Face face = !obj2 && i <= 0 ? UiDrawing.face15 : UiDrawing.face16;
            UiDrawing.text(this.guiGraphicsExtractor3, face, formatText4(str2), obj + 31.0F, f6 + 16.0F, 12.0F, !obj2 && i <= 0 ? UiDrawing.computeIndex43() : UiDrawing.computeIndex47());
            if (i > 0) {
                this.draw29(obj + f4 - 10.0F, f6 + 16.0F, i);
            } else {
                UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, formatText6(ClientChatService.users(str2).size()), obj + f4 - 10.0F, f6 + 16.5F, 10.5F, UiDrawing.mute());
            }

            this.clickGuiScreen1.clickable(obj, f6, f4, 32.0F, makeRunnable242(this, str2), null);
            f6 += 36.0F;
        }

        this.draw14("Личные сообщения", obj, f6 + 10.0F);
        float f10 = f6 + 28.0F;
        List list2 = DirectMessageStore.list();
        if (list2.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Пока пусто — напишите /msg ник", obj + 2.0F, f10 + 12.0F, 10.5F, UiDrawing.mute());
            f10 += 28.0F;
        }

        for (DirectMessageStore.Dialog dialog : (Iterable<DirectMessageStore.Dialog>)(Object)(list2)) {
            DirectMessageStore.Msg obj3 = dialog.last();
            String str4 = "@" + dialog.peer;
            boolean flag = this.label224.equalsIgnoreCase(str4);
            float f11 = this.clickGuiScreen1.hover("cp.irc.dm." + dialog.peer, obj, f10, f4, 45.0F, this.ratio457);
            float f12 = this.clickGuiScreen1.anim("cp.irc.dm.on." + dialog.peer, flag ? 1.0F : 0.0F, this.ratio457, 14.0F);
            if (Math.max(f11, f12) > 0.01F) {
                UiDrawing.guiShapeRenderer20
                    .render191(
                        this.guiGraphicsExtractor3,
                        obj,
                        f10,
                        f4,
                        45.0F,
                        8.0F,
                        UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F * f11), UiDrawing.blendColor3(UiDrawing.accent(), 0.12F), f12)
                    );
            }

            AvatarTextures.draw(this.guiGraphicsExtractor3, dialog.peer, obj + 8.0F, f10 + 7.5F, 30.0F, 7.5F);
            boolean flag2 = ClientChatService.online(dialog.peer);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 29.5F, f10 + 29.0F, 11.0F, 11.0F, 5.5F, UiDrawing.computeIndex17());
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 30.5F, f10 + 30.0F, 9.0F, 9.0F, 4.5F, flag2 ? -11746422 : -10063998);
            float f9 = f4 - 48.0F - (dialog.unread > 0 ? 30 : 10);
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, (dialog.pinned ? "· " : "") + dialog.peer, 11.5F, f9),
                obj + 48.0F,
                f10 + 15.0F,
                11.5F,
                UiDrawing.computeIndex47()
            );
            String str3 = obj3 == null ? "" : (obj3.invite() ? "приглашение на сервер" : obj3.text());
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                UiDrawing.face14,
                UiDrawing.resolveLabel5(UiDrawing.face14, str3, 10.5F, f9),
                obj + 48.0F,
                f10 + 31.0F,
                10.5F,
                dialog.unread > 0 ? UiDrawing.computeIndex43() : UiDrawing.mute()
            );
            if (dialog.unread > 0) {
                this.draw29(obj + f4 - 10.0F, f10 + 22.5F, dialog.unread);
            }

            this.clickGuiScreen1.clickable(obj, f10, f4, 45.0F, makeRunnable243(this, str4), makeRunnable244(dialog));
            f10 += 49.0F;
        }

        return f10 + 6.0F - f2;
    }

    private static void lmb_ircChats_4(DirectMessageStore.Dialog dialog) {
        DirectMessageStore.togglePin(dialog.peer);
    }

    private void lmb_ircChats_3(String str) {
        this.label224 = str;
    }

    private void lmb_ircChats_2(String str) {
        this.label224 = str;
    }

    private static void lmb_ircChats_1() {
    }

    private void lmb_ircSearchResults_1(MessageSearchResult messageSearchResult) {
        this.label224 = messageSearchResult.open();
        this.inlineTextField17.clear();
    }

    private void lmb_ircSearchResults_0(String str) {
        this.label224 = "@" + str;
        this.inlineTextField17.clear();
    }

    private static void lmb_new_7() {
    }

    private float lmb_musicSettings_0(SoundCloudPlayer soundCloudPlayer, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.draw14("Источник", obj, f5 + 60.0F);
        String[] strings = new String[]{"SoundCloud", "Системный"};
        int i = soundCloudPlayer.active() ? 0 : (MediaPlaybackService.INSTANCE.peekTrack() != null ? 1 : -1);
        float f6 = (f4 - 6.0F) / 2.0F;

        for (int i2 = 0; i2 < 2; i2++) {
            float obj2 = obj + i2 * (f6 + 6.0F);
            float f7 = f5 + 84.0F;
            float f8 = this.clickGuiScreen1.hover("cp.mu.src" + i2, obj2, f7, f6, 28.0F, this.ratio457);
            float f9 = this.clickGuiScreen1.anim("cp.mu.src.on" + i2, i == i2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
            UiDrawing.guiShapeRenderer20
                .render191(
                    this.guiGraphicsExtractor3,
                    obj2,
                    f7,
                    f6,
                    28.0F,
                    7.0F,
                    UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.04F * f8), UiDrawing.blendColor3(UiDrawing.accent(), 0.16F), f9)
                );
            UiDrawing.measure8(
                this.guiGraphicsExtractor3,
                UiDrawing.face15,
                strings[i2],
                obj2 + f6 / 2.0F,
                f7 + 14.0F,
                11.0F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f8), UiDrawing.accent(), f9)
            );
            this.clickGuiScreen1.clickable(obj2, f7, f6, 28.0F, makeRunnable245(this, i2, soundCloudPlayer), null);
        }

        float obj3 = f5 + 122.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj3, f4, 51.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        String name = Minecraft.getInstance().getUser().getName();
        MenuTheme.avatar(this.guiGraphicsExtractor3, name, obj + 10.0F, obj3 + 10.5F, 30.0F, 15.0F);
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "SoundCloud подключён", obj + 50.0F, obj3 + 18.0F, 11.5F, UiDrawing.computeIndex47());
        String str = soundCloudPlayer.key();
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face14,
            "client_id · " + (str.length() > 4 ? "••••" + str.substring(str.length() - 4) : "—"),
            obj + 50.0F,
            obj3 + 35.0F,
            10.5F,
            UiDrawing.mute()
        );
        float f11 = UiDrawing.width(UiDrawing.face15, "Выйти", 10.5F);
        float f12 = this.clickGuiScreen1.hover("cp.mu.logout", obj + f4 - f11 - 18.0F, obj3 + 14.0F, f11 + 12.0F, 24.0F, this.ratio457);
        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, "Выйти", obj + f4 - 10.0F, obj3 + 26.0F, 10.5F, UiDrawing.mix(-1748141, -34182, f12));
        this.clickGuiScreen1.clickable(obj + f4 - f11 - 18.0F, obj3 + 14.0F, f11 + 12.0F, 24.0F, makeRunnable246(this, soundCloudPlayer), null);
        this.draw14("Громкость", obj, f5 + 185.0F);
        float f13 = f5 + 209.0F;
        String str2 = String.valueOf(Math.round(soundCloudPlayer.volume() * 100.0F));
        float f14 = soundCloudPlayer.volume();
        Objects.requireNonNull(soundCloudPlayer);
        this.draw16("mu.vol", obj, f13, f4, "Громкость", str2, " %", f14, makeConsumer30(soundCloudPlayer));
        this.draw14("Поведение", obj, f5 + 260.0F);
        float f10 = f5 + 286.0F;
        HudSettings instance = HudSettings.INSTANCE;
        ClickGuiSettings instance2 = ClickGuiSettings.INSTANCE;
        f10 += this.compute44(
                "mu.hud",
                obj,
                f10,
                f4,
                "Показывать в HUD",
                "Виджет Media на экране",
                instance.enabled(HudSettings.Widget.MEDIA),
                makeRunnable247(instance)
            )
            - 4.0F;
        f10 += this.compute44("mu.pause", obj, f10, f4, "Пауза в меню", "Ставить на паузу при Esc", instance2.musicPause(), makeRunnable248(instance2))
            - 4.0F;
        f10 += this.compute44(
                "mu.keys", obj, f10, f4, "Горячие клавиши", "Alt+P — пауза, Alt+← / → — треки", instance2.musicHotkeys(), makeRunnable249(instance2)
            )
            - 4.0F;
        return f10 - f2;
    }

    private static void lmb_musicSettings_5(ClickGuiSettings clickGuiSettings) {
        clickGuiSettings.setMusicHotkeys(!clickGuiSettings.musicHotkeys());
    }

    private static void lmb_musicSettings_4(ClickGuiSettings clickGuiSettings) {
        clickGuiSettings.setMusicPause(!clickGuiSettings.musicPause());
    }

    private static void lmb_musicSettings_3(HudSettings hudSettings) {
        hudSettings.toggle(HudSettings.Widget.MEDIA);
    }

    private void lmb_musicSettings_2(SoundCloudPlayer soundCloudPlayer) {
        soundCloudPlayer.check65("");
        this.status("Вставьте новый ключ");
    }

    private void lmb_musicSettings_1(int i, SoundCloudPlayer soundCloudPlayer) {
        if (i == 0 && !soundCloudPlayer.active()) {
            SoundCloudWave.INSTANCE.start();
        } else if (i == 1 && soundCloudPlayer.active()) {
            soundCloudPlayer.stop();
            this.status("Показываю системный плеер");
        }
    }

    private float lmb_musicQueue_0(SoundCloudPlayer soundCloudPlayer, List list, boolean flag, int i, int i2, List list2, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F + 58.0F;
        SoundCloudWave instance = SoundCloudWave.INSTANCE;
        float f6 = this.clickGuiScreen1.hover("cp.mu.wave", obj, f5, f4, 64.0F, this.ratio457);
        float f7 = this.clickGuiScreen1.anim("cp.mu.wave.on", instance.active() ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20
            .render191(
                this.guiGraphicsExtractor3,
                obj,
                f5,
                f4,
                64.0F,
                10.0F,
                UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f6), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), Math.max(f7, 0.6F))
            );
        UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, f5, f4, 64.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * Math.max(f7, 0.6F)), 1.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 13.0F, f5 + 13.0F, 38.0F, 38.0F, 19.0F, UiDrawing.computeIndex30(f6));
        boolean flag2 = instance.active() && soundCloudPlayer.active() && soundCloudPlayer.track() != null && soundCloudPlayer.track().playing();
        UiDrawing.render37(
            this.guiGraphicsExtractor3, instance.building() ? "refresh" : (flag2 ? "pause" : "play"), obj + 32.0F + (flag2 ? 0 : 1), f5 + 32.0F, 14.0F, UiDrawing.computeIndex36()
        );
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Моя волна", obj + 63.0F, f5 + 24.0F, 12.5F, UiDrawing.computeIndex47());
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            UiDrawing.face14,
            instance.building() ? "Подбираю треки…" : "Бесконечный поток под ваш вкус",
            obj + 63.0F,
            f5 + 41.0F,
            10.5F,
            UiDrawing.mute()
        );
        this.clickGuiScreen1.clickable(obj, f5, f4, 64.0F, makeRunnable250(instance, soundCloudPlayer), null);
        float f11 = f5 + 72.0F;
        this.draw12(this.inlineTextField14, "mu.search", obj, f11, f4, 28.0F, false, "search", makeRunnable251(this, soundCloudPlayer));
        if (this.inlineTextField14.text.isBlank() && !list.isEmpty()) {
            soundCloudPlayer.process142();
        }

        f5 = f11 + 36.0F;
        if (flag) {
            this.draw14("Результаты", obj, f5 + 2.0F);
            float f13 = f5 + 22.0F;
            if (list.isEmpty()) {
                UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Ищу «" + soundCloudPlayer.resolveLabel38() + "»…", obj + 2.0F, f13 + 12.0F, 11.5F, UiDrawing.mute());
                return f13 + 30.0F - f2;
            }

            for (int i4 = 0; i4 < Math.min(list.size(), 20); i4++) {
                SoundCloudPlayer.Result obj3 = (SoundCloudPlayer.Result)list.get(i4);
                float f8 = this.clickGuiScreen1.appear("cp.mu.s." + obj3.id(), this.ratio457);
                float f14 = UiDrawing.guiShapeRenderer20.opacity();
                UiDrawing.guiShapeRenderer20.draw41(f14 * f8);
                f13 += f8 * this.compute64("s" + obj3.id(), obj, f13, f4, i4 + 1, obj3, false, makeRunnable252(soundCloudPlayer, list, i4));
                UiDrawing.guiShapeRenderer20.draw41(f14);
            }

            return f13 - f2;
        } else {
            this.draw14("Далее", obj, f5 + 2.0F);
            float f12 = f5 + 22.0F;
            if (i == 0) {
                UiDrawing.text(
                    this.guiGraphicsExtractor3, UiDrawing.face14, "Очередь пуста — включите «Мою волну» или найдите трек", obj + 2.0F, f12 + 12.0F, 11.5F, UiDrawing.mute()
                );
                return f12 + 30.0F - f2;
            }

            for (int i3 = Math.max(0, i2); i3 < Math.min(list2.size(), i2 + 30); i3++) {
                SoundCloudPlayer.Result obj2 = (SoundCloudPlayer.Result)list2.get(i3);
                boolean flag3 = i3 == i2 && soundCloudPlayer.active();
                float f9 = this.clickGuiScreen1.appear("cp.mu.q." + obj2.id(), this.ratio457);
                float f10 = UiDrawing.guiShapeRenderer20.opacity();
                UiDrawing.guiShapeRenderer20.draw41(f10 * f9);
                f12 += f9 * this.compute64("q" + obj2.id(), obj, f12, f4, i3 - i2 + 1, obj2, flag3, makeRunnable253(soundCloudPlayer, list2, i3));
                UiDrawing.guiShapeRenderer20.draw41(f10);
            }

            return f12 - f2;
        }
    }

    private static void lmb_musicQueue_4(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        soundCloudPlayer.play(list, i);
    }

    private static void lmb_musicQueue_3(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        soundCloudPlayer.play(list, i);
    }

    private void lmb_musicQueue_2(SoundCloudPlayer soundCloudPlayer) {
        if (!this.inlineTextField14.text.isBlank()) {
            soundCloudPlayer.search(this.inlineTextField14.text);
        }
    }

    private static void lmb_musicQueue_1(SoundCloudWave soundCloudWave, SoundCloudPlayer soundCloudPlayer) {
        if (soundCloudWave.active() && soundCloudPlayer.active()) {
            soundCloudPlayer.toggle();
        } else {
            soundCloudWave.start();
        }
    }

    private float lmb_musicPlayer_0(MediaPlaybackService.Track track, SoundCloudPlayer soundCloudPlayer, MediaPlaybackService mediaPlaybackService, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.album(obj, f5 + 58.0F, f4, 250.0F);
        float f6 = f5 + 320.0F;
        UiDrawing.measure11(
            this.guiGraphicsExtractor3,
            "cp.mu.title",
            FontRenderer.Face.SF_MEDIUM,
            UiDrawing.resolveLabel5(FontRenderer.Face.SF_MEDIUM, track == null ? "Ничего не играет" : track.title(), 16.0F, f4 - 28.0F),
            obj,
            f6 + 10.0F,
            16.0F,
            UiDrawing.computeIndex47()
        );
        String str = track == null
            ? "Запустите музыку в системном плеере или браузере"
            : (track.album() != null && !track.album().isBlank() ? track.artist() + " · " + track.album() : track.artist());
        UiDrawing.measure11(this.guiGraphicsExtractor3, "cp.mu.artist", FontRenderer.Face.SF_REGULAR, UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR, str, 11.5F, f4 - 28.0F), obj, f6 + 31.0F, 11.5F, UiDrawing.computeIndex43());
        SoundCloudPlayer.Result result = soundCloudPlayer.current();
        boolean flag = result != null && this.tracked9.contains(result.id());
        float f7 = this.clickGuiScreen1.hover("cp.mu.like", obj + f4 - 20.0F, f6 + 8.0F, 24.0F, 24.0F, this.ratio457);
        float f8 = this.clickGuiScreen1.anim("cp.mu.liked", flag ? 1.0F : 0.0F, this.ratio457, 12.0F);
        UiDrawing.render37(
            this.guiGraphicsExtractor3,
            flag ? "heartf" : "heart",
            obj + f4 - 8.0F,
            f6 + 20.0F,
            16.0F + 2.0F * f8 * (1.0F - f8) * 2.0F,
            UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f7), -1748141, f8)
        );
        this.clickGuiScreen1.clickable(obj + f4 - 20.0F, f6 + 8.0F, 24.0F, 24.0F, makeRunnable254(this, result), null);
        f6 = f5 + 371.0F;
        long l = track == null ? 0L : track.positionNow();
        long l2 = track == null ? 0L : track.duration();
        float f9 = l2 > 0L ? Math.min(1.0F, (float)l / (float)l2) : 0.0F;
        float f10 = this.clickGuiScreen1.anim("cp.mu.seek", f9, this.ratio457, 18.0F);
        float f11 = this.clickGuiScreen1.hover("cp.mu.seekh", obj - 4.0F, f6 - 4.0F, f4 + 8.0F, 14.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6 + 2.0F, f4, 4.0F, 2.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.1F));
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6 + 2.0F, Math.max(4.0F, f4 * f10), 4.0F, 2.0F, UiDrawing.accent());
        float f12 = 12.0F + 2.0F * f11;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 * f10 - f12 / 2.0F, f6 + 4.0F - f12 / 2.0F, f12, f12, f12 / 2.0F, -1);
        this.clickGuiScreen1.clickable(obj - 6.0F, f6 - 6.0F, f4 + 12.0F, 18.0F, makeRunnable255(this, mediaPlaybackService, obj, f4), null);
        UiDrawing.text(this.guiGraphicsExtractor3, FontRenderer.Face.SF_REGULAR, time(l), obj, f6 + 19.0F, 10.5F, UiDrawing.mute());
        UiDrawing.measure10(this.guiGraphicsExtractor3, FontRenderer.Face.SF_REGULAR, time(l2), obj + f4, f6 + 19.0F, 10.5F, UiDrawing.mute());
        float f13 = f5 + 432.0F;
        float f14 = obj + f4 / 2.0F;
        float f16 = f14 - 92.0F;
        boolean flag3 = mediaPlaybackService.shuffleEnabled();
        Objects.requireNonNull(mediaPlaybackService);
        this.control("shuffle", f16, f13, 32.0F, flag3, makeRunnable256(mediaPlaybackService));
        f16 = f14 - 48.0F;
        Objects.requireNonNull(mediaPlaybackService);
        this.control("prev", f16, f13, 36.0F, false, makeRunnable257(mediaPlaybackService));
        boolean flag2 = track != null && track.playing();
        float f15 = this.clickGuiScreen1.hover("cp.mu.play", f14 - 23.0F, f13 - 23.0F, 46.0F, 46.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f14 - 23.0F - f15, f13 - 23.0F - f15, 46.0F + 2.0F * f15, 46.0F + 2.0F * f15, 23.0F + f15, UiDrawing.computeIndex30(f15));
        UiDrawing.render37(this.guiGraphicsExtractor3, flag2 ? "pause" : "play", f14 + (flag2 ? 0.0F : 1.5F), f13, 18.0F, UiDrawing.computeIndex36());
        this.clickGuiScreen1.clickable(f14 - 23.0F, f13 - 23.0F, 46.0F, 46.0F, makeRunnable258(track, mediaPlaybackService), null);
        f16 = f14 + 48.0F;
        Objects.requireNonNull(mediaPlaybackService);
        this.control("next", f16, f13, 36.0F, false, makeRunnable259(mediaPlaybackService));
        f16 = f14 + 92.0F;
        flag3 = mediaPlaybackService.repeatMode() != 0;
        Objects.requireNonNull(mediaPlaybackService);
        this.control("repeat", f16, f13, 32.0F, flag3, makeRunnable260(mediaPlaybackService));
        f6 = f5 + 467.0F;
        List list = LyricsService.INSTANCE.lines(track);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 59.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        if (list.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, FontRenderer.Face.SF_REGULAR, "♪  " + (track == null ? "тишина" : "instrumental"), obj + 12.0F, f6 + 19.0F, 11.0F, UiDrawing.mute());
            UiDrawing.text(
                this.guiGraphicsExtractor3,
                FontRenderer.Face.SF_MEDIUM,
                track == null ? "Здесь появится текст песни" : "Текст недоступен для этого трека",
                obj + 12.0F,
                f6 + 40.0F,
                11.5F,
                UiDrawing.computeIndex43()
            );
        } else {
            int obj2 = 0;

            for (int i = 0; i < list.size(); i++) {
                if (((LyricsService.Line)list.get(i)).time() <= l) {
                    obj2 = i;
                }
            }

            String obj3 = ((LyricsService.Line)list.get(obj2)).text();
            String str2 = obj2 + 1 < list.size() ? ((LyricsService.Line)list.get(obj2 + 1)).text() : "";
            UiDrawing.measure11(
                this.guiGraphicsExtractor3,
                "cp.mu.ly.a",
                FontRenderer.Face.SF_MEDIUM,
                UiDrawing.resolveLabel5(FontRenderer.Face.SF_MEDIUM, obj3.isBlank() ? "♪" : obj3, 11.5F, f4 - 24.0F),
                obj + 12.0F,
                f6 + 20.0F,
                11.5F,
                UiDrawing.computeIndex47()
            );
            UiDrawing.measure11(
                this.guiGraphicsExtractor3,
                "cp.mu.ly.b",
                FontRenderer.Face.SF_REGULAR,
                UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR, str2, 11.0F, f4 - 24.0F),
                obj + 12.0F,
                f6 + 40.0F,
                11.0F,
                UiDrawing.mute()
            );
        }

        return f6 + 59.0F + 4.0F - f2;
    }

    private static void lmb_musicPlayer_4(MediaPlaybackService.Track track, MediaPlaybackService mediaPlaybackService) {
        if (track != null) {
            mediaPlaybackService.toggle();
        } else {
            SoundCloudWave.INSTANCE.start();
        }
    }

    private void lmb_musicPlayer_2(MediaPlaybackService mediaPlaybackService, float f, float f2) {
        Consumer obj = makeConsumer31(mediaPlaybackService, f, f2);
        this.clickGuiScreen1.consumer1 = obj;
        obj.accept(this.clickGuiScreen1.ratio376);
    }

    private static void lmb_musicPlayer_3(MediaPlaybackService mediaPlaybackService, float f, float f2, Float f3) {
        MediaPlaybackService.Track obj = mediaPlaybackService.peekTrack();
        if (obj != null && obj.duration() > 0L) {
            mediaPlaybackService.seek(Math.round((double)obj.duration() * Math.max(0.0F, Math.min(1.0F, (f3 - f) / f2))));
        }
    }

    private void lmb_musicPlayer_1(SoundCloudPlayer.Result result) {
        if (result != null && this.tracked9.add(result.id())) {
            SoundCloudWave.INSTANCE.toggleLike(result.id());
            this.status("Добавлено в «Мою волну»");
        }
    }

    private float lmb_musicConnect_0(float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 + 8.0F;

        for (String str : (Iterable<String>)(Object)(UiComponent5.wrap("Подключите аккаунт, чтобы слушать плейлисты и лайки в игре.", f4, 12.0F, 3))) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, str, obj, f5 + 8.0F, 12.0F, UiDrawing.computeIndex43());
            f5 += 17.0F;
        }

        float obj2 = f5 + 6.0F;
        String[] strings = new String[]{"Войдите на soundcloud.com", "F12 → Network, фильтр client_id", "Скопируйте client_id (32 символа)"};
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj2, f4, strings.length * 32, UiDrawing.r(9.0F), UiDrawing.computeIndex17());
        UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj, obj2, f4, strings.length * 32, 9.0F, UiDrawing.line(), 1.0F);

        for (int i = 0; i < strings.length; i++) {
            if (i > 0) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 1.0F, obj2 + i * 32, f4 - 2.0F, 1.0F, 0.0F, UiDrawing.line());
            }

            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face18, String.valueOf(i + 1), obj + 10.0F, obj2 + i * 32 + 16.0F, 11.0F, UiDrawing.mute());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, strings[i], obj + 30.0F, obj2 + i * 32 + 16.0F, 12.0F, UiDrawing.computeIndex47());
        }

        f5 = obj2 + (strings.length * 32 + 14);
        this.draw17("Ключ", "Ctrl V", obj, f5 + 8.0F, f4);
        this.draw12(this.inlineTextField12, "mu.key", obj, f5 + 20.0F, f4, 30.0F, true, "lock", makeRunnable261(this));
        f5 += 62.0F;
        float f6 = (f4 - 6.0F) / 2.0F;
        this.compute33("mu.connect", obj, f5, f6 + 20.0F, null, "Подключить", true, makeRunnable262(this));
        this.compute33("mu.paste", obj + f6 + 26.0F, f5, f6 - 20.0F, null, "Из буфера", false, makeRunnable263(this));
        f5 += 40.0F;
        UiDrawing.icon(this.guiGraphicsExtractor3, "lock", obj, f5 + 2.0F, 11.0F, UiDrawing.mute());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Ключ хранится только локально", obj + 17.0F, f5 + 8.0F, 11.0F, UiDrawing.mute());
        return f5 + 20.0F - f2;
    }

    private void lmb_musicConnect_1() {
        this.inlineTextField12.set(Minecraft.getInstance().keyboardHandler.getClipboard().strip());
        this.reset10();
    }

    private float lmb_cosmeticWorn_0(List list, CosmeticManager cosmeticManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F + 58.0F;
        float f6 = (float)(System.nanoTime() % 3600000000000L) / 1.0E9F;

        for (String str : (Iterable<String>)(Object)(entries40)) {
            boolean obj2 = false;

            for (CosmeticManager.Item item : (Iterable<CosmeticManager.Item>)(Object)(list)) {
                if (item.category().equals(str)) {
                    f5 += this.compute60(item.slot(), item, str, str, obj, f5, f4, f6);
                    obj2 = true;
                }
            }

            if (!obj2) {
                f5 += this.compute60(null, null, str, str, obj, f5, f4, f6);
            }
        }

        this.draw14("Видимость", obj, f5 + 2.0F);
        f5 += 26.0F;
        f5 += this.compute44("co.self", obj, f5, f4, "Показывать себе", "Косметика видна от 1-го лица", cosmeticManager.check35(), makeRunnable264(cosmeticManager)) - 4.0F;
        f5 += this.compute44("co.others", obj, f5, f4, "Видеть косметику других", "Только пользователи Veylance", cosmeticManager.check34(), makeRunnable265(cosmeticManager)) - 4.0F;
        return f5 - f2;
    }

    private static void lmb_cosmeticWorn_2(CosmeticManager cosmeticManager) {
        cosmeticManager.process76(!cosmeticManager.check34());
    }

    private static void lmb_cosmeticWorn_1(CosmeticManager cosmeticManager) {
        cosmeticManager.process77(!cosmeticManager.check35());
    }

    private void lmb_slotCard_3(String str) {
        this.process67(str);
    }

    private static void lmb_slotCard_2(CosmeticManager.Item item) {
        CosmeticManager.INSTANCE.remove(item);
    }

    private void lmb_slotCard_1(CosmeticManager.Slot slot) {
        this.process66(slot);
    }

    private void lmb_slotCard_0() {
        this.enabled85 = true;
    }

    private float lmb_cosmeticGrid_0(List list, float f, float f2, float f3, float f4) {
        float obj = f2 + 8.0F;
        float f5 = f4 - 16.0F;
        float cellWidth=(f5-16)/3;
        float f6 = f3 - 52.0F;
        float f7 = this.compute41(obj, f6 + 58.0F, f5);
        float f8 = (float)(System.nanoTime() % 3600000000000L) / 1.0E9F;
        if (this.count255 != this.count262) {
            this.count262 = this.count255;
            this.clickGuiScreen1.resetAnim("co.grid.in", 0.0F);
        }

        float obj2 = this.clickGuiScreen1.anim("co.grid.in", 1.0F, this.ratio457, 7.0F);
        float f9 = UiDrawing.guiShapeRenderer20.opacity();

        for (int i = 0; i < list.size(); i++) {
            CosmeticManager.Item obj3 = (CosmeticManager.Item)list.get(i);
            float f10 = obj + i % 3 * (cellWidth+8);
            float f11 = f7 + i / 3 * 159;
            if (this.check33(f11, 151.0F)) {
                float obj4 = Math.clamp((f11 - f - 46.0F) / 159.0F, 0.0F, 3.0F);
                float f12 = UiDrawing.smooth(Math.max(0.0F, Math.min(1.0F, obj2 * 1.8F - i % 3 * 0.08F - obj4 * 0.14F)));
                UiDrawing.guiShapeRenderer20.draw41(f9 * f12);
                this.guiGraphicsExtractor3.pose().pushMatrix();
                this.guiGraphicsExtractor3.pose().translate(0.0F, 14.0F * (1.0F - f12));

                try {
                    boolean obj5 = CosmeticManager.INSTANCE.hasMatch6(obj3);
                    float f13 = this.clickGuiScreen1.hover("co.it" + obj3.id(), f10, f11, cellWidth, 151.0F, this.ratio457);
                    float f14 = this.clickGuiScreen1.anim("co.it.on" + obj3.id(), obj5 ? 1.0F : 0.0F, this.ratio457, 14.0F);
                    UiDrawing.guiShapeRenderer20
                        .render191(
                            this.guiGraphicsExtractor3,
                            f10,
                            f11,
                            cellWidth,
                            151.0F,
                            10.0F,
                            UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F + 0.03F * f13), UiDrawing.blendColor3(UiDrawing.accent(), 0.1F), f14)
                        );
                    if (f14 > 0.01F) {
                        UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f10, f11, cellWidth, 151.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.45F * f14), 1.0F);
                    }

                    UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f10 + 8.0F, f11 + 8.0F, cellWidth-16, 94.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
                    if (!CosmeticIconCache.draw(this.guiGraphicsExtractor3, obj3, f10 + 12.0F, f11 + 12.0F, cellWidth-24, 86.0F, f8)) {
                        UiDrawing.guiShapeRenderer20
                            .render190(this.guiGraphicsExtractor3, obj3.texture(), f10+(cellWidth-72)/2, f11 + 8.0F + 28.0F, 72.0F, 72.0F, 2.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, true);
                    }

                    boolean obj8 = CosmeticManager.INSTANCE.hasMatch7(obj3);
                    UiDrawing.text(
                        this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj3.name(), 11.5F, cellWidth-34), f10 + 8.0F, f11 + 125.0F, 11.5F, UiDrawing.computeIndex47()
                    );
                    if (f14 > 0.01F) {
                        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f10 + cellWidth - 32.0F, f11 + 14.0F, 18.0F, 18.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.accent(), f14));
                        UiDrawing.render37(this.guiGraphicsExtractor3, "check", f10 + cellWidth - 23.0F, f11 + 23.0F, 11.0F, UiDrawing.blendColor3(UiDrawing.computeIndex36(), f14));
                    }

                    float obj9 = f10 + cellWidth - 26.0F;
                    float f15 = this.clickGuiScreen1.hover("co.fav" + obj3.id(), obj9, f11 + 113.0F, 22.0F, 24.0F, this.ratio457);
                    float f16 = this.clickGuiScreen1.anim("co.fav.on" + obj3.id(), obj8 ? 1.0F : 0.0F, this.ratio457, 14.0F);
                    if (f15 > 0.01F) {
                        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj9, f11 + 114.0F, 22.0F, 22.0F, 6.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F * f15));
                    }

                    float obj6 = 1.0F + 0.25F * f16 * (1.0F - f16) * 4.0F;
                    if (f16 > 0.5F) {
                        UiDrawing.render37(this.guiGraphicsExtractor3, "star", obj9 + 11.0F, f11 + 125.0F, 12.0F * obj6, -1002412);
                    } else {
                        UiDrawing.render37(this.guiGraphicsExtractor3, "staro", obj9 + 11.0F, f11 + 125.0F, 12.0F, UiDrawing.mix(UiDrawing.mute(), -1002412, 0.7F * f15));
                    }

                    this.clickGuiScreen1.clickable(f10, f11, cellWidth, 151.0F, makeRunnable266(obj3), null);
                    this.clickGuiScreen1.clickable(obj9, f11 + 113.0F, 22.0F, 24.0F, makeRunnable267(obj3), null);
                } finally {
                    this.guiGraphicsExtractor3.pose().popMatrix();
                    UiDrawing.guiShapeRenderer20.draw41(f9);
                }
            }
        }

        int obj7 = (list.size() + 2) / 3;
        return f7 + obj7 * 159 - 12.0F + 4.0F - f3;
    }

    private static void lmb_cosmeticGrid_2(CosmeticManager.Item item) {
        CosmeticManager.INSTANCE.apply8(item);
    }

    private static void lmb_cosmeticGrid_1(CosmeticManager.Item item) {
        CosmeticManager.INSTANCE.toggle(item);
    }

    private void lmb_cosmeticTabs_0(int i) {
        this.count255 = i;
    }

    private static boolean lmb_cosmeticItems_0(String str, CosmeticManager.Item item) {
        return item.category().equals(str);
    }

    private float lmb_cosmeticPreview_0(CosmeticManager cosmeticManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        float f6 = f5 + 58.0F;
        this.player(obj, f6, f4, 500.0F, this.clickGuiScreen1.anim("co.yaw", this.ratio458, this.ratio457, 8.0F));

        int obj2 = this.ratio458 > 135.0F ? 0 : (this.ratio458 < 45.0F ? 1 : 2);
        this.draw15("co.view", new String[]{"Спереди", "Сзади", "Сбоку"}, obj2, obj, f5 + 606.0F, f4, makeIntConsumer11(this));
        this.compute44("co.walk", obj, f5 + 642.0F, f4, "Анимация ходьбы", null, cosmeticManager.walking(), makeRunnable268(cosmeticManager));
        return f5 + 642.0F + 20.0F - f2;
    }

    private static void lmb_cosmeticPreview_2(CosmeticManager cosmeticManager) {
        cosmeticManager.apply7(!cosmeticManager.walking());
    }

    private void lmb_cosmeticPreview_1(int i) {
        this.ratio458 = i == 0 ? 180.0F : (i == 1 ? 0.0F : 90.0F);
    }

    private void lmb_importCode_1(String str) {
        this.status("Облако: " + str);
    }

    private void lmb_importCode_0(JsonObject jsonObject) {
        String obj = ConfigProfileStore.INSTANCE.importProfile(jsonObject.get("data").getAsString(), jsonObject.get("name").getAsString());
        this.status(obj.isEmpty() ? "Это не конфиг Veylance" : "Из облака: «" + obj + "»");
        if (!obj.isEmpty()) {
            this.label221 = obj;
            this.inlineTextField11.clear();
            this.blur();
        }
    }

    private float lmb_configDetails_0(String str, ConfigProfileStore configProfileStore, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        if (str.isEmpty()) {
            this.configHint(obj,f5+238,f4,"file","Сведения о конфиге","Выберите профиль в списке слева");
            return 340;
        }

        boolean obj2 = str.equals(configProfileStore.active());
        float f6 = f5 + 58.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 68.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        this.draw22(str, obj + 12.0F, f6 + 12.0F, 44.0F);
        float f7 = f4 - 60.0F - (obj2 ? 80 : 12);
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, str, 14.0F, f7), obj + 60.0F, f6 + 26.0F, 14.0F, UiDrawing.computeIndex47());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, resolveLabel10(str), obj + 60.0F, f6 + 45.0F, 10.5F, UiDrawing.mute());
        if (obj2) {
            float obj3 = UiDrawing.width(UiDrawing.face15, "Активен", 11.0F);
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, "Активен", obj + f4 - 12.0F, f6 + 34.0F, 11.0F, UiDrawing.accent());
            UiDrawing.icon(this.guiGraphicsExtractor3, "bolt", obj + f4 - 12.0F - obj3 - 16.0F, f6 + 28.0F, 12.0F, UiDrawing.accent());
        }

        f6 = f5 + 136.0F;
        int i3 = configProfileStore.enabledModuleCount(str);
        int i = configProfileStore.boundKeyCount(str);
        String[][] strings = new String[][]{
            {String.valueOf(i3), BaseMenuScreen.plural(i3, "модуль", "модуля", "модулей")},
            {String.format(Locale.ROOT, "%.1f KB", configProfileStore.size(str) / 1024.0), "размер"},
            {String.valueOf(i), BaseMenuScreen.plural(i, "бинд", "бинда", "биндов")}
        };
        float f8 = (f4 - 16.0F) / 3.0F;

        for (int i2 = 0; i2 < 3; i2++) {
            float obj4 = obj + i2 * (f8 + 8.0F);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj4, f6, f8, 56.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, strings[i2][0], obj4 + 12.0F, f6 + 20.0F, 15.0F, UiDrawing.computeIndex47());
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, strings[i2][1], obj4 + 12.0F, f6 + 39.0F, 10.5F, UiDrawing.mute());
        }

        this.draw14("Информация", obj, f5 + 204.0F);
        f6 = f5 + 228.0F;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 107.0F, 10.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
        String[][] strings2 = new String[][]{
            {"Автор", ClientProfile.name()},
            {"Изменён", formatText7(configProfileStore.modifiedTime(str))},
            {"Создан", formatText7(configProfileStore.created(str))},
            {"Версия клиента", "Veylance " + FabricLoader.getInstance().getModContainer("veylance").map(((Function)((_p0) -> ClientScreen.readValue1108((ModContainer)_p0)))).orElse("26.3")}
        };

        for (int i4 = 0; i4 < strings2.length; i4++) {
            float obj5 = f6 + 19.0F + i4 * 23;
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, strings2[i4][0], obj + 12.0F, obj5, 11.0F, UiDrawing.computeIndex43());
            UiDrawing.measure10(
                this.guiGraphicsExtractor3, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, strings2[i4][1], 11.0F, f4 - 140.0F), obj + f4 - 12.0F, obj5, 11.0F, UiDrawing.computeIndex47()
            );
        }

        this.draw14("Код для обмена", obj, f5 + 347.0F);
        f6 = f5 + 371.0F;
        String str2 = (String)(this.entries39.stream().filter(makePredicate46(str)).map(((Function)((_p0) -> ((VeylanceApiClient.CloudConfig)_p0).code()))).findFirst().orElse(""));
        this.draw19();
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4 - 37.0F, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F));
        UiDrawing.text(
            this.guiGraphicsExtractor3,
            str2.isEmpty() ? UiDrawing.face15 : UiDrawing.face18,
            str2.isEmpty() ? "Создать код на VDS" : str2,
            obj + 10.0F,
            f6 + 14.0F,
            11.5F,
            str2.isEmpty() ? UiDrawing.mute() : UiDrawing.computeIndex47()
        );
        float f12 = obj + f4 - 29.0F;
        float f9 = this.clickGuiScreen1.hover("cp.cf.copy", f12, f6, 29.0F, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f12, f6, 29.0F, 28.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.05F * f9));
        UiDrawing.render37(this.guiGraphicsExtractor3, "copy", f12 + 14.5F, f6 + 14.0F, 13.0F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f9));
        this.clickGuiScreen1.clickable(f12, f6, 29.0F, 28.0F, makeRunnable269(this, str2, configProfileStore, str), null);
        float f10 = f5 + 576.0F;
        float f11 = (f4 - 8.0F) / 2.0F;
        this.draw30("cf.load", obj, f10, f11, obj2 ? "save" : "bolt", obj2 ? "Сохранить" : "Загрузить", true, makeRunnable270(this, obj2, configProfileStore, str));
        this.draw30("cf.cloud.up", obj + f11 + 8.0F, f10, f11, "upload", "В облако", false, makeRunnable271(this, str));
        return f10 + 36.0F - f2;
    }

    private void lmb_configDetails_5(String str) {
        this.process73(str);
    }

    private void lmb_configDetails_4(boolean flag, ConfigProfileStore configProfileStore, String str) {
        if (flag) {
            this.status(configProfileStore.save(str) ? "Сохранён «" + str + "»" : "Не удалось сохранить");
        } else if (configProfileStore.load(str)) {
            configProfileStore.rememberActiveProfile(str);
            this.status("Загружен «" + str + "»");
        }
    }

    private void lmb_configDetails_3(String str, ConfigProfileStore configProfileStore, String str2) {
        this.process73(str2);
    }

    private static boolean lmb_configDetails_2(String str, VeylanceApiClient.CloudConfig cloudConfig) {
        return cloudConfig.name().equals(str);
    }

    private static String lmb_configDetails_1(ModContainer modContainer) {
        return modContainer.getMetadata().getVersion().getFriendlyString();
    }

    private float lmb_configCloud_0(float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.draw14("Мои конфиги", obj, f5 + 58.0F + 2.0F);
        float f6 = f5 + 84.0F;
        f6 += this.compute36("cf.cl", obj, f6, f4) + 16.0F;
        this.draw14("Импорт по коду", obj, f6 + 2.0F);
        f6 += 26.0F;
        this.draw12(this.inlineTextField11, "cf.code", obj, f6, f4 - 37.0F, 28.0F, true, null, makeRunnable272(this));
        float f7 = obj + f4 - 29.0F;
        float f8 = this.clickGuiScreen1.hover("cp.cf.code.ok", f7, f6, 29.0F, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f7, f6, 29.0F, 28.0F, 9.0F, UiDrawing.computeIndex30(f8));
        UiDrawing.render37(this.guiGraphicsExtractor3, "download", f7 + 14.5F, f6 + 14.0F, 13.0F, UiDrawing.computeIndex36());
        this.clickGuiScreen1.clickable(f7, f6, 29.0F, 28.0F, makeRunnable273(this), null);
        return f6 + 36.0F - f2;
    }

    private void lmb_uploadConfig_1(String str) {
        this.status("Облако: " + str);
    }

    private void lmb_uploadConfig_0(String str) {
        Minecraft.getInstance().keyboardHandler.setClipboard(str);
        this.status("В облаке · код " + str + " скопирован");
        this.enabled84 = false;
    }

    private void lmb_downloadCode_1(String str) {
        this.status("Облако: " + str);
    }

    private void lmb_downloadCode_0(JsonObject jsonObject) {
        String obj = ConfigProfileStore.INSTANCE.importProfile(jsonObject.get("data").getAsString(), jsonObject.get("name").getAsString());
        this.status(obj.isEmpty() ? "Это не конфиг Veylance" : "Из облака: «" + obj + "»");
        if (!obj.isEmpty()) {
            this.label221 = obj;
        }
    }

    private void lmb_deleteCloud_2(String str) {
        this.status("Облако: " + str);
    }

    private void lmb_deleteCloud_0(String str) {
        this.entries39 = this.entries39.stream().filter(makePredicate47(str)).toList();
        this.enabled84 = false;
        this.status("Удалено из облака");
    }

    private static boolean lmb_deleteCloud_1(String str, VeylanceApiClient.CloudConfig cloudConfig) {
        return !cloudConfig.code().equals(str);
    }

    private void lmb_cloudList_2(String str, String str2) {
        this.clickGuiScreen1
            .confirm(
                new ClickGuiScreen.Confirm(
                    "trash",
                    "Удалить из облака?",
                    "Код " + str + " перестанет работать у всех, с кем вы им поделились.",
                    str2,
                    str,
                    "Удалить",
                    "trash",
                    2,
                    makeRunnable274(this, str)
                )
            );
    }

    private void lmb_cloudList_3(String str) {
        this.process56(str);
    }

    private void lmb_cloudList_1(String str) {
        this.process59(str);
    }

    private void lmb_cloudList_0(String str) {
        Minecraft.getInstance().keyboardHandler.setClipboard(str);
        this.status("Код " + str + " скопирован");
    }

    private void lmb_loadCloud_1(String str) {
        this.label229 = str;
    }

    private void lmb_loadCloud_0(List list) {
        this.label229 = "";
        this.entries39 = list;
    }

    private void lmb_configMenu_1(int i, ConfigProfileStore configProfileStore, String str) {
        this.label226 = "";
        switch (i) {
            case 0:
                if (configProfileStore.load(str)) {
                    configProfileStore.rememberActiveProfile(str);
                    this.status("Загружен «" + str + "»");
                }
                break;
            case 1:
                Minecraft.getInstance().keyboardHandler.setClipboard(configProfileStore.readProfile(str));
                this.status("Конфиг скопирован в буфер обмена");
                break;
            case 2:
                String obj = configProfileStore.resolveLabel29(str);
                if (!obj.isEmpty()) {
                    this.label221 = obj;
                    this.status("Создан «" + obj + "»");
                }
                break;
            case 3:
                this.process73(str);
                break;
            default:
                this.clickGuiScreen1
                    .confirm(
                        new ClickGuiScreen.Confirm(
                            "trash",
                            "Удалить конфиг?",
                            "Конфиг будет удалён с компьютера.",
                            str,
                            null,
                            "Удалить",
                            "trash",
                            2,
                            makeRunnable275(this, configProfileStore, str)
                        )
                    );
        }
    }

    private void lmb_configMenu_2(ConfigProfileStore configProfileStore, String str) {
        this.status(configProfileStore.delete(str) ? "Удалён «" + str + "»" : "Не удалось удалить");
    }

    private static void lmb_configMenu_0() {
    }

    private void lmb_configRow_2(String str) {
        this.label226 = str.equals(this.label226) ? "" : str;
    }

    private void lmb_configRow_1(String str) {
        this.label226 = str.equals(this.label226) ? "" : str;
    }

    private void lmb_configRow_0(String str) {
        this.label221 = str;
        this.label226 = "";
    }

    private float lmb_configLocal_1(String str, List list, ConfigProfileStore configProfileStore, String str2, List list2, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        float f6 = f5 + 58.0F;
        float f7 = this.clickGuiScreen1.hover("cp.cf.filter", obj, f6, f4, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f6, f4, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.03F * f7));
        UiDrawing.measure11(
            this.guiGraphicsExtractor3,
            "cp.cf.filter.t",
            UiDrawing.face15,
            this.count261 == 0 ? "Фильтр по серверу" : str,
            obj + 10.0F,
            f6 + 14.0F,
            11.5F,
            this.count261 == 0 ? UiDrawing.mute() : UiDrawing.computeIndex47()
        );
        UiDrawing.icon(this.guiGraphicsExtractor3, "down", obj + f4 - 18.0F, f6 + 8.0F, 12.0F, UiDrawing.mute());
        this.clickGuiScreen1.clickable(obj, f6, f4, 28.0F, makeRunnable276(this), makeRunnable277(this));
        float f8 = f5 + 96.0F;
        float[] floats = null;
        boolean flag = this.entries38 == null;
        if (flag) {
            this.entries38 = new ArrayList();
        }

        for (int i = 0; i < list.size(); i++) {
            String obj2 = (String)list.get(i);
            if (!this.entries38.contains(obj2)) {
                this.clickGuiScreen1.resetAnim("cp.cfe." + obj2, flag ? 1.0F : 0.0F);
                int i2 = i == 0 ? 0 : this.entries38.indexOf(list.get(i - 1)) + 1;
                this.entries38.add(Math.max(0, Math.min(i2, this.entries38.size())), obj2);
            }
        }

        ArrayList obj5 = new ArrayList();

        for (String str3 : (Iterable<String>)(Object)(this.entries38)) {
            boolean obj3 = list.contains(str3);
            float f9 = UiDrawing.smooth(this.clickGuiScreen1.anim("cp.cfe." + str3, obj3 ? 1.0F : 0.0F, this.ratio457, obj3 ? 9.0F : 11.0F));
            if (!obj3 && f9 < 0.01F) {
                obj5.add(str3);
            } else {
                if (obj3) {
                    int obj4 = configProfileStore.enabledModuleCount(str3);
                    this.table38.put(str3, obj4 + " " + BaseMenuScreen.plural(obj4, "модуль", "модуля", "модулей") + " · " + formatText5(configProfileStore.modifiedTime(str3)));
                }

                ScreenRectangle obj7 = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
                UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, obj - 2.0F, f8 - 2.0F, f4 + 4.0F, Math.max(0.5F, 58.0F * f9));
                float f10 = UiDrawing.guiShapeRenderer20.opacity();
                UiDrawing.guiShapeRenderer20.draw41(f10 * f9);
                this.guiGraphicsExtractor3.pose().pushMatrix();
                this.guiGraphicsExtractor3.pose().translate(0.0F, -8.0F * (1.0F - f9));
                this.draw11(str3, obj3, str2, obj, f8, f4);
                if (obj3 && str3.equals(this.label227)) {
                    floats = new float[]{obj + f4 - 6.0F, f8 + 42.0F, f8 + 13.0F};
                }

                this.guiGraphicsExtractor3.pose().popMatrix();
                UiDrawing.guiShapeRenderer20.draw41(f10);
                UiDrawing.guiShapeRenderer20.draw40(obj7);
                f8 += 64.0F * f9;
            }
        }

        this.entries38.removeAll(obj5);

        for (String str4 : (Iterable<String>)(Object)(obj5)) {
            this.table38.remove(str4);
        }

        if (list.isEmpty()) {
            this.configHint(obj,f8+92,f4,"folder",
                list2.isEmpty() ? "Конфигов пока нет" : "Нет профилей для этого сервера",
                list2.isEmpty() ? "Создайте профиль или импортируйте настройки" : "Выберите другой сервер или сбросьте фильтр");
            f8 += 244;
        }

        float obj6 = Math.max(f8, f5 + 538.0F);
        Runnable createProfile = makeRunnable278(this, list2, configProfileStore);
        this.draw12(this.configName, "cf.name", obj, obj6, f4, 28, true, null, createProfile);
        obj6 += 38;
        float f11 = (f4 - 8.0F) / 2.0F;
        this.draw30("cf.new", obj, obj6, f11, "plus", "Создать", true, makeRunnable278(this, list2, configProfileStore));
        this.draw30("cf.import", obj + f11 + 8.0F, obj6, f11, "download", "Импорт", false, makeRunnable279(this));
        if (!this.label226.isEmpty() && !this.label226.equals(this.label227)) {
            this.label227 = this.label226;
            this.clickGuiScreen1.resetAnim("cp.cfm", 0.0F);
        }

        this.ratioArray34 = floats;
        return obj6 + 32.0F + 4.0F - f2;
    }

    private void lmb_configLocal_4(List list, ConfigProfileStore configProfileStore) {
        String obj = configName.text.strip();
        if (obj.isEmpty()) {
            int suffix = 1;
            do { obj = "Конфиг " + suffix++; } while (list.contains(obj));
        }
        if (ConfigProfileStore.sanitizeProfileName(obj).isEmpty()) {
            this.status("Имя: до 24 букв, цифр, пробелов, _ или -");
            return;
        }
        for (Object existing : list) {
            if (obj.equalsIgnoreCase(existing.toString())) {
                this.status("Такое имя уже занято");
                return;
            }
        }
        configName.clear();
        this.blur();
        this.count261 = 0;
        if (configProfileStore.save(obj)) {
            configProfileStore.rememberActiveProfile(obj);
            this.label221 = obj;
            this.status("Сохранён «" + obj + "»");
        }
    }

    private void lmb_configLocal_3() {
        this.count261 = (this.count261 + labelArray31.length - 1) % labelArray31.length;
    }

    private void lmb_configLocal_2() {
        this.count261 = (this.count261 + 1) % labelArray31.length;
    }

    private boolean lmb_configLocal_0(String str, String str2) {
        return this.count261 == 0 || (this.count261 == 5 ? normalizeText2(str2).isEmpty() : normalizeText2(str2).equals(str));
    }

    private void drawScriptConsole(ScriptRepository scriptRepository,float obj,float obj10,float f4) {
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj10, f4, 1.0F, 0.0F, UiDrawing.line());
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj10 + 1.0F, f4, 136.0F, 0.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.02F));
        UiDrawing.icon(this.guiGraphicsExtractor3, "terminal", obj + 16.0F, obj10 + 13.0F, 12.0F, UiDrawing.computeIndex47());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face16, "Консоль", obj + 36.0F, obj10 + 18.5F, 11.5F, UiDrawing.computeIndex47());
        float f25 = UiDrawing.width(UiDrawing.face15, "Очистить", 10.5F);
        float f26 = this.clickGuiScreen1.hover("cp.sc.clear", obj + f4 - 16.0F - f25 - 4.0F, obj10 + 10.0F, f25 + 8.0F, 18.0F, this.ratio457);
        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face15, "Очистить", obj + f4 - 16.0F, obj10 + 19.0F, 10.5F, UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex47(), f26));
        ClickGuiScreen clickGuiScreen = this.clickGuiScreen1;
        float f28 = obj + f4 - 16.0F - f25 - 4.0F;
        float f29 = obj10 + 10.0F;
        float f30 = f25 + 8.0F;
        Objects.requireNonNull(scriptRepository);
        clickGuiScreen.clickable(f28, f29, f30, 18.0F, makeRunnable284(scriptRepository), null);
        List list = scriptRepository.log();
        float f27 = obj10 + 39.0F;
        if (list.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face19, "пусто", obj + 16.0F, f27, 11.0F, UiDrawing.mute());
        }

        for (int i6 = 0; i6 < Math.min(3, list.size()); i6++) {
            ScriptRepository.LogLine obj12 = (ScriptRepository.LogLine)list.get(i6);
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face19, obj12.time(), obj + 16.0F, f27, 11.0F, UiDrawing.mute());
            int i7 = obj12.good() ? WidgetDrawing.computeIndex75() : UiDrawing.computeIndex43();
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face19, UiDrawing.resolveLabel5(UiDrawing.face19, obj12.text(), 11.0F, f4 - 79.0F - 16.0F), obj + 79.0F, f27, 11.0F, i7);
            f27 += 20.0F;
        }

    }

    private float lmb_scriptEditor_0(ScriptRepository.Script script, ScriptRepository scriptRepository, float f, float f2, float f3) {
        float obj = f - 4.0F;
        float f4 = f3 + 8.0F;
        float f5 = f2 - 6.0F;
        if (script == null) {
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Выберите или создайте скрипт", obj + f4 / 2.0F, f5 + 290.0F, 13.0F, UiDrawing.computeIndex43());
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face14, "«Новый скрипт» слева", obj + f4 / 2.0F, f5 + 310.0F, 11.0F, UiDrawing.mute());
            this.drawScriptConsole(scriptRepository,obj,f5+484,f4);
            return 562.0F;
        }

        if (!script.file().equals(this.cls_0354.label220)) {
            if (this.cls_0354.enabled80) {
                this.cls_0354.save();
            }

            this.cls_0354.load(script.file(), script.lines());
            this.count258 = 0;
        } else if (!this.cls_0354.enabled80 && !this.cls_0354.enabled79) {
            ArrayList obj2 = new ArrayList();

            for (String str : script.lines()) {
                obj2.add(str.replace("\t", "    "));
            }

            if (!obj2.equals(this.cls_0354.entries36) && (!obj2.isEmpty() || this.cls_0354.entries36.size() != 1 || !((String)this.cls_0354.entries36.getFirst()).isEmpty())) {
                this.cls_0354.load(script.file(), script.lines());
            }
        }

        boolean obj7 = scriptRepository.enabled(script);
        float f20 = f5 + 8.0F;
        float f21 = f20 + 14.0F;
        String displayFile=UiDrawing.resolveLabel5(UiDrawing.face15,script.file(),11.5F,135);
        float f6 = UiDrawing.width(UiDrawing.face15, displayFile, 11.5F);
        float f7 = this.clickGuiScreen1.anim("cp.sc.dirty", this.cls_0354.enabled80 ? 1.0F : 0.0F, this.ratio457, 14.0F);
        float f8 = 29.0F + f6 + 10.0F + 10.0F * f7;
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 12.0F, f20, f8, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F));
        UiDrawing.icon(this.guiGraphicsExtractor3, "file", obj + 22.0F, f21 - 6.0F, 12.0F, UiDrawing.accent());
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, displayFile, obj + 41.0F, f21, 11.5F, UiDrawing.computeIndex47());
        if (f7 > 0.01F) {
            UiDrawing.guiShapeRenderer20
                .render191(this.guiGraphicsExtractor3, obj + 41.0F + f6 + 7.0F - 3.0F * f7, f21 - 3.0F * f7, 6.0F * f7, 6.0F * f7, 3.0F * f7, WidgetDrawing.blendColor8());
        }

        float obj3 = obj + 12.0F + f8 + 8.0F;
        float f10 = obj + f4 - 12.0F;
        float f11 = UiDrawing.width(UiDrawing.face16, obj7 ? "Остановить" : "Запустить", 11.5F) + 28.0F;
        float f12 = this.clickGuiScreen1.hover("cp.sc.run", f10 - f11, f20, f11, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f10 - f11, f20, f11, 28.0F, 9.0F, obj7 ? UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.08F + 0.04F * f12) : UiDrawing.computeIndex30(f12));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face16, obj7 ? "Остановить" : "Запустить", f10 - f11 / 2.0F, f21, 11.5F, obj7 ? UiDrawing.computeIndex47() : UiDrawing.computeIndex36());
        this.clickGuiScreen1.clickable(f10 - f11, f20, f11, 28.0F, makeRunnable280(this, scriptRepository, script, obj7), null);
        f10 -= f11 + 8.0F;
        float f13 = this.clickGuiScreen1.hover("cp.sc.save", f10 - 90.0F, f20, 90.0F, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f10 - 90.0F, f20, 90.0F, 28.0F, 9.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.04F * f13));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face16, "Сохранить", f10 - 45.0F, f21, 11.5F, UiDrawing.computeIndex47());
        this.clickGuiScreen1.clickable(f10 - 90.0F, f20, 90.0F, 28.0F, makeRunnable281(this, scriptRepository, script), null);
        f10 -= 98.0F;
        float f22 = f10;
        float f14 = this.clickGuiScreen1.hover("cp.sc.copy", f22 - 28.0F, f20, 28.0F, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f22 - 28.0F, f20, 28.0F, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F * f14));
        UiDrawing.icon(this.guiGraphicsExtractor3, "copy", f22 - 20.5F, f21 - 6.5F, 13.0F, UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex47(), f14));
        if (f14 > 0.6F) {
            this.clickGuiScreen1.tooltip("Скопировать в буфер", f22 - 14.0F, f20 - 6.0F);
        }

        this.clickGuiScreen1.clickable(f22 - 28.0F, f20, 28.0F, 28.0F, makeRunnable282(this), null);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, f5 + 48.0F, f4, 1.0F, 0.0F, UiDrawing.line());
        float f15 = f5 + 49.0F;
        float f16 = obj + 45.0F;
        int i = this.cls_0354.entries36.size();
        int i2 = 18;
        if (this.cls_0354.enabled79 && this.cls_0354.stamp75 != this.stamp78) {
            this.stamp78 = this.cls_0354.stamp75;
            if (this.cls_0354.count251 < this.count258) {
                this.count258 = this.cls_0354.count251;
            }

            if (this.cls_0354.count251 >= this.count258 + i2) {
                this.count258 = this.cls_0354.count251 - i2 + 1;
            }
        }

        this.count258 = Math.max(0, Math.min(this.count258, Math.max(0, i - i2)));
        this.count260 = Math.max(0, i - i2);
        this.ratio463 = obj;
        this.ratio464 = f15;
        this.ratio465 = f4;
        this.ratio466 = 425.0F;
        ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        UiDrawing.guiShapeRenderer20.render185(this.guiGraphicsExtractor3, obj, f15, f4, 425.0F);

        for (int i3 = 0; i3 < i2 + 1 && this.count258 + i3 < i; i3++) {
            int obj4 = this.count258 + i3;
            float f17 = f15 + 12.0F + i3 * 22.0F + 8.0F;
            boolean flag = this.cls_0354.enabled79 && obj4 == this.cls_0354.count251;
            if (flag && !this.cls_0354.hasSelection()) {
                UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f16, f17 - 8.0F, obj + f4 - f16, 16.0F, 0.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.04F));
            }

            if (this.cls_0354.hasSelection()) {
                int[] obj5 = this.cls_0354.range();
                if (obj4 >= obj5[0] && obj4 <= obj5[2]) {
                    String obj6 = (String)this.cls_0354.entries36.get(obj4);
                    int i4 = obj4 == obj5[0] ? Math.min(obj5[1], obj6.length()) : 0;
                    int i5 = obj4 == obj5[2] ? Math.min(obj5[3], obj6.length()) : obj6.length();
                    float f18 = f16 + UiDrawing.width(UiDrawing.face19, obj6.substring(0, i4), 12.0F);
                    float f19 = f16 + UiDrawing.width(UiDrawing.face19, obj6.substring(0, i5), 12.0F) + (obj4 < obj5[2] ? 7 : 0);
                    if (f19 > f18) {
                        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f18, f17 - 10.0F, f19 - f18, 20.0F, 3.0F, UiDrawing.blendColor3(UiDrawing.accent(), 0.32F));
                    }
                }
            }

            UiDrawing.measure10(
                this.guiGraphicsExtractor3,
                UiDrawing.face19,
                String.valueOf(obj4 + 1),
                obj + 31.0F,
                f17,
                12.0F,
                flag ? UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.9F) : UiDrawing.blendColor3(UiDrawing.mute(), 0.7F)
            );
            String str4 = (String)this.cls_0354.entries36.get(obj4);
            this.draw10(str4, f16, f17, script.language());
            if (flag) {
                float obj11 = f16 + UiDrawing.width(UiDrawing.face19, str4.substring(0, Math.min(this.cls_0354.count252, str4.length())), 12.0F);
                double d = (System.nanoTime() - this.cls_0354.stamp75) / 1.0E9;
                if (d < 0.6 || d % 1.0 < 0.55) {
                    UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj11, f17 - 7.5F, 2.0F, 15.0F, 0.0F, UiDrawing.accent());
                }
            }
        }

        UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        if (i > i2) {
            float obj8 = Math.max(18.0F, 425.0F * i2 / i);
            float f23 = f15 + 4.0F + (417.0F - obj8) * this.count258 / Math.max(1, i - i2);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + f4 - 6.0F, f23, 3.0F, obj8, 1.5F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.12F));
        }

        this.clickGuiScreen1.clickable(obj, f15, f4, 425.0F, makeRunnable283(this, f16, f15, 425.0F, i2), null);
        float f24 = this.clickGuiScreen1.anim("cp.code.hint", this.cls_0354.enabled79 ? 0.0F : 1.0F, this.ratio457, 10.0F);
        if (f24 > 0.01F) {
            float obj9 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(obj9 * f24);
            UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, "нажмите, чтобы писать", obj + f4 - 16.0F, f15 + 425.0F - 14.0F, 10.5F, UiDrawing.mute());
            UiDrawing.guiShapeRenderer20.draw41(obj9);
        }

        this.drawScriptConsole(scriptRepository,obj,f5+484,f4);
        return 562.0F;
    }

    private void lmb_scriptEditor_4(float f, float f2, float f3, int i) {
        this.blur();
        this.cls_0354.enabled79 = true;
        boolean flag = this.clickGuiScreen1.ratio376 < f - 4.0F;
        int[] ints = this.computeIndex57(f2, f);
        if (flag) {
            this.process70(ints[0], ints[0]);
        } else {
            this.cls_0354.caret(ints[0], ints[1], false);
        }

        this.clickGuiScreen1.consumer1 = makeConsumer32(this, f2, f3, i, f, flag, ints);
    }

    private void lmb_scriptEditor_5(float f, float f2, int i, float f3, boolean flag, int[] ints, Float f4) {
        if (this.clickGuiScreen1.ratio377 < f && this.count258 > 0) {
            this.count258--;
        } else if (this.clickGuiScreen1.ratio377 > f + f2 && this.count258 < Math.max(0, this.cls_0354.entries36.size() - i)) {
            this.count258++;
        }

        int[] obj = this.computeIndex57(f, f3);
        if (flag) {
            this.process70(ints[0], obj[0]);
        } else {
            this.cls_0354.caret(obj[0], obj[1], true);
        }

        this.stamp78 = this.cls_0354.stamp75;
    }

    private void lmb_scriptEditor_3() {
        this.process54(this.cls_0354.label220, this.cls_0354.enabled80 ? this.cls_0354.text() : null);
    }

    private void lmb_scriptEditor_2(ScriptRepository scriptRepository, ScriptRepository.Script script) {
        this.cls_0354.save();
        scriptRepository.reload(script);
        scriptRepository.log(script.file() + " сохранён", true);
    }

    private void lmb_scriptEditor_1(ScriptRepository scriptRepository, ScriptRepository.Script script, boolean flag) {
        if (this.cls_0354.enabled80) {
            this.cls_0354.save();
        }

        scriptRepository.toggle(script);
        scriptRepository.log(script.file() + (flag ? " остановлен" : " запущен"), !flag);
    }

    private float lmb_scriptGuide_0(float f, float f2, float f3) {
        float obj = f2 + 14.0F;

        for (String[] strings : UiComponent5.labelArray34) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face18, strings[0].toUpperCase(Locale.ROOT), f + 8.0F, obj, 10.0F, UiDrawing.mute());
            float f4 = obj + 18.0F;

            for (int i = 1; i < strings.length; i++) {
                if (!strings[i].isEmpty()) {
                    for (String str : (Iterable<String>)(Object)(UiComponent5.wrap(strings[i], f3 - 16.0F, 12.0F, 6))) {
                        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, str, f + 8.0F, f4, 12.0F, UiDrawing.computeIndex43());
                        f4 += 17.0F;
                    }
                }
            }

            obj = f4 + 10.0F;
        }

        return obj - f2;
    }

    private void lmb_deleteScript_0(ScriptRepository.Script script) {
        this.blur();
        this.cls_0354.label220 = "";
        ScriptRepository.INSTANCE.delete(script);
        if (this.label223.equals(script.file())) {
            this.label223 = "";
        }
    }

    private void lmb_scriptCard_2(ScriptRepository.Script script) {
        this.process58(script);
    }

    private void lmb_scriptCard_1(ScriptRepository.Script script) {
        this.blur();
        this.label223 = script.file();
        this.enabled81 = false;
    }

    private static void lmb_scriptCard_0(ScriptRepository scriptRepository, ScriptRepository.Script script) {
        scriptRepository.toggle(script);
    }

    private void lmb_scriptList_3() {
        this.blur();
        this.enabled81 = !this.enabled81;
    }

    private static void lmb_scriptList_2(ScriptRepository scriptRepository) {
        Blaze3D.openPath(scriptRepository.directory());
    }

    private void lmb_scriptList_1(ScriptRepository scriptRepository) {
        this.blur();
        String str = scriptRepository.create();
        if (!str.isEmpty()) {
            this.label223 = str;
            this.enabled81 = false;
        }
    }

    private float lmb_scriptList_0(List list, ScriptRepository scriptRepository, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 + 6.0F;
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, "Локальные", obj, f5 + 8.0F, 10.5F, UiDrawing.mute());
        float f7 = f5 + 26.0F;

        for (ScriptRepository.Script script : (Iterable<ScriptRepository.Script>)(Object)(list)) {
            float obj2 = this.clickGuiScreen1.appear("cp.sc.in." + script.file(), this.ratio457);
            float f6 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f6 * obj2);
            this.draw20(scriptRepository, script, obj, f7, f4);
            UiDrawing.guiShapeRenderer20.draw41(f6);
            f7 += 60.0F * obj2;
        }

        if (list.isEmpty()) {
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "Скриптов пока нет", obj + f4 / 2.0F, f7 + 22.0F, 12.0F, UiDrawing.computeIndex43());
            UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face14, "Создайте новый или вставьте из буфера", obj + f4 / 2.0F, f7 + 40.0F, 10.5F, UiDrawing.mute());
            f7 += 60.0F;
        }

        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "ПКМ по скрипту — удалить", obj, f7 + 6.0F, 10.5F, UiDrawing.mute());
        return f7 + 20.0F + 44.0F - f2;
    }

    private static void lmb_macroEditorTail_2(MacroManager macroManager, MacroManager.Macro macro) {
        if (macroManager.running(macro)) {
            macroManager.stop(macro);
        } else {
            macroManager.start(macro, false);
        }
    }

    private void lmb_macroEditorTail_1(MacroManager.Macro macro) {
        this.process57(macro);
    }

    private void lmb_macroEditorTail_0(MacroManager.StepType stepType, MacroManager.Macro macro, MacroManager macroManager) {
        MacroManager.Step step = new MacroManager.Step(stepType, stepType.defaultValue);
        macro.steps.add(step);
        this.step1 = step;
        this.inlineTextField16.set(step.value);
        macroManager.save();
    }

    private void lmb_stepRow_1(MacroManager.Step step) {
        this.step1 = this.step1 == step ? null : step;
        if (this.step1 != null) {
            this.inlineTextField16.set(step.value);
        }
    }

    private void lmb_stepRow_0(MacroManager.Step step) {
        this.leave(step);
    }

    private float lmb_macroEditor_4(MacroManager.Macro macro, MacroManager.Step step, float f, float f2, float f3) {
        return this.compute61(macro, step, f, f3, f2);
    }

    private void lmb_macroEditor_3(MacroManager.Macro macro, MacroManager.Step step, MacroManager macroManager) {
        macro.steps.remove(step);
        if (this.step1 == step) {
            this.step1 = null;
        }

        macroManager.save();
    }

    private static void lmb_macroEditor_2(MacroManager.Macro macro, MacroManager.Mode[] modeArr, MacroManager macroManager, int i) {
        macro.mode = modeArr[i];
        macroManager.save();
    }

    private static void lmb_macroEditor_1(MacroManager.Macro macro, MacroManager macroManager) {
        macro.key = -1;
        macroManager.save();
    }

    private void lmb_macroEditor_0(MacroManager.Macro macro) {
        this.macro3 = this.macro3 == macro ? null : macro;
    }

    private float lmb_macroList_0(List list, MacroManager macroManager, MacroManager.Macro macro, float f, float f2, float f3) {
        float obj = f2;

        for (MacroManager.Macro macro2 : (Iterable<MacroManager.Macro>)(Object)(new ArrayList(list))) {
            obj += this.compute45(macro2, makeRunnable285(this, macroManager, macro2), f, obj, f3, makeCls_0004Block2(this, macro2, f, f3, macro, macroManager));
        }

        if (list.isEmpty()) {
            UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face14, "Макросов нет", f + 8.0F, obj + 15.0F, 12.0F, UiDrawing.mute());
            obj += 30.0F;
        }

        obj += 6.0F;
        this.compute33("mc.new", f, obj, f3, "plus", "Новый макрос", true, makeRunnable286(this, macroManager));
        return obj + 30.0F + 4.0F - f2;
    }

    private void lmb_macroList_7(MacroManager macroManager) {
        this.reset11(macroManager.create());
    }

    private float lmb_macroList_2(MacroManager.Macro macro, float f, float f2, MacroManager.Macro macro2, MacroManager macroManager, float f3) {
        return this.compute55(
            "mc" + System.identityHashCode(macro),
            f,
            f3,
            f2,
            macro.name,
            macro.summary(),
            macro.enabled,
            macro == macro2,
            null,
            makeNull(this, macro, macroManager),
            makeRunnable287(this, macro),
            makeRunnable288(this, macro),
            false
        );
    }

    private void lmb_macroList_6(MacroManager.Macro macro) {
        this.process57(macro);
    }

    private void lmb_macroList_5(MacroManager.Macro macro) {
        this.reset11(macro);
    }

    private void lmb_macroList_3(MacroManager.Macro macro, MacroManager macroManager, float[] floats) {
        this.draw28("mc" + System.identityHashCode(macro), floats, macro.enabled, makeRunnable289(macro, macroManager));
    }

    private static void lmb_macroList_4(MacroManager.Macro macro, MacroManager macroManager) {
        macro.enabled = !macro.enabled;
        macroManager.save();
    }

    private void lmb_macroList_1(MacroManager macroManager, MacroManager.Macro macro) {
        macroManager.delete(macro);
        if (this.macro1 == macro) {
            this.macro1 = null;
        }
    }

    private void lmb_new_6() {
        if (this.step1 != null) {
            this.step1.value = this.resolveInlineTextField().text;
            MacroManager.INSTANCE.save();
        }
    }

    private void lmb_new_5() {
        if (this.macro1 != null) {
            this.macro1.name = this.resolveLabel14();
            MacroManager.INSTANCE.save();
        }
    }

    private void lmb_fontPicker_2(int i, ThemeManager themeManager, String str) {
        if (i < 3) {
            themeManager.setFont(i);
        } else {
            themeManager.setCustomFont(str);
        }

        this.enabled83 = false;
    }

    private static void lmb_fontPicker_1() {
        Blaze3D.openPath(CustomFontAtlasCache.ensureFontDirectory());
    }

    private void lmb_fontPicker_0() {
        this.enabled83 = !this.enabled83;
    }

    private static void lmb_figSegm_0(IntConsumer intConsumer, int i) {
        intConsumer.accept(i);
    }

    private float lmb_themeInterface_0(ThemeManager themeManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.draw14("Масштаб", obj, f5 + 60.0F);
        float f6 = ClickGuiSettings.INSTANCE.scale() / 0.84F;
        float[] floats = new float[]{0.9F, 1.0F, 1.25F, 1.1F};
        int i = 1;

        for (int i2 = 0; i2 < 4; i2++) {
            if (Math.abs(floats[i2] - f6) < 0.03F) {
                i = i2;
            }
        }

        this.draw15("th.scale", new String[]{"90%", "100%", "125%", "Авто"}, i, obj, f5 + 88.0F, f4, makeIntConsumer12(floats));
        this.draw14("Поведение", obj, f5 + 136.0F);
        float f15 = f5 + 164.0F;
        f15 += this.compute44("anim", obj, f15, f4, "Анимации", "Плавное открытие панелей и модулей", themeManager.animations(), makeRunnable290(themeManager));
        f15 += this.compute44("snd", obj, f15, f4, "Звуки", "Щелчок при включении модуля", themeManager.sounds(), makeRunnable291(themeManager));
        f15 += this.compute44("tips", obj, f15, f4, "Подсказки", "Описание модуля при наведении", themeManager.tooltips(), makeRunnable292(themeManager));
        this.draw14("Шрифт", obj, f5 + 298.0F);
        float f7 = f5 + 326.0F;
        float f8 = this.compute46("dd", obj, f7, 334.0F);
        float f9 = obj + f4 - 62.0F;
        float f10 = this.clickGuiScreen1.hover("cp.fsz", f9, f7, 62.0F, 28.0F, this.ratio457);
        float f11 = this.clickGuiScreen1.anim("cp.fsz.o", this.enabled82 ? 1.0F : 0.0F, this.ratio457, 14.0F);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9, f7, 62.0F, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.03F * Math.max(f10, f11)));
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face15, themeManager.fontSize() + " px", f9 + 10.0F, f7 + 14.0F, 11.5F, UiDrawing.computeIndex47());
        UiDrawing.icon(this.guiGraphicsExtractor3, "down", f9 + 62.0F - 20.0F, f7 + 8.0F, 12.0F, UiDrawing.mute());
        this.clickGuiScreen1.clickable(f9, f7, 62.0F, 28.0F, makeRunnable293(this), null);
        float f12 = f7 + 28.0F;
        if (f11 > 0.01F) {
            float obj2 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(obj2 * UiDrawing.smooth(f11));
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9, f7 + 32.0F, 62.0F, 84.0F, 7.0F, UiDrawing.computeIndex18());

            for (int i3 = 0; i3 < 3; i3++) {
                int obj3 = 11 + i3;
                float f13 = f7 + 35.0F + i3 * 26;
                float f14 = this.clickGuiScreen1.hover("cp.fsz." + obj3, f9 + 3.0F, f13, 56.0F, 26.0F, this.ratio457);
                boolean flag = themeManager.fontSize() == obj3;
                if (flag || f14 > 0.01F) {
                    UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f9 + 3.0F, f13, 56.0F, 26.0F, 5.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), flag ? 0.08F : 0.06F * f14));
                }

                UiDrawing.text(
                    this.guiGraphicsExtractor3, flag ? UiDrawing.face16 : UiDrawing.face15, obj3 + " px", f9 + 10.0F, f13 + 13.0F, 11.5F, flag ? UiDrawing.computeIndex47() : UiDrawing.computeIndex43()
                );
                if (f11 > 0.9F) {
                    this.clickGuiScreen1.clickable(f9 + 3.0F, f13, 56.0F, 26.0F, makeRunnable294(this, themeManager, obj3), null);
                }
            }

            UiDrawing.guiShapeRenderer20.draw41(obj2);
            f12 = f7 + 32.0F + 84.0F * UiDrawing.smooth(f11);
        }

        f15 = Math.max(f5 + 383.0F, Math.max(f8, f12) + 29.0F);
        float f16 = (f4 - 8.0F) / 2.0F;
        Objects.requireNonNull(themeManager);
        this.draw30("th.reset", obj, f15, f16, "reset", "Сбросить", false, makeRunnable295(themeManager));
        this.draw30("th.save", obj + f16 + 8.0F, f15, f16, "save", "Сохранить", true, makeRunnable296(this, themeManager));
        return f15 + 40.0F - f2;
    }

    private void lmb_themeInterface_7(ThemeManager themeManager) {
        this.status("Сохранено: «" + themeManager.saveCustomLook() + "»");
    }

    private void lmb_themeInterface_6(ThemeManager themeManager, int i) {
        themeManager.setFontSize(i);
        this.enabled82 = false;
    }

    private void lmb_themeInterface_5() {
        this.enabled82 = !this.enabled82;
    }

    private static void lmb_themeInterface_4(ThemeManager themeManager) {
        themeManager.setTooltips(!themeManager.tooltips());
    }

    private static void lmb_themeInterface_3(ThemeManager themeManager) {
        themeManager.setSounds(!themeManager.sounds());
    }

    private static void lmb_themeInterface_2(ThemeManager themeManager) {
        themeManager.setAnimations(!themeManager.animations());
    }

    private static void lmb_themeInterface_1(float[] floats, int i) {
        ClickGuiSettings.INSTANCE.setScale(0.84F * floats[i]);
    }

    private float lmb_themeColors_0(ThemeManager themeManager, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f3 - 16.0F;
        float f5 = f2 - 52.0F;
        this.draw14("Акцент", obj, f5 + 60.0F);
        int i = UiDrawing.computeIndex16() & 16777215;
        boolean flag = false;

        for (int i2 = 0; i2 < countArray14.length; i2++) {
            int obj2 = countArray14[i2];
            boolean flag2 = themeManager.accent() == 5 && themeManager.customAccent() == obj2;
            flag |= flag2;
            float f6 = obj + (i2 % 4) * 48;
            float f7 = f5 + 88.0F + (i2 / 4) * 48;
            float f8 = this.clickGuiScreen1.anim("cp.acc." + i2, flag2 ? 1.0F : 0.0F, this.ratio457, 14.0F);
            float f9 = this.clickGuiScreen1.hover("cp.acch." + i2, f6, f7, 38.0F, 38.0F, this.ratio457);
            if (f8 > 0.01F) {
                UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, f6 - 3.0F, f7 - 3.0F, 44.0F, 44.0F, 22.0F, UiDrawing.blendColor3(-1, 0.9F * f8), 2.0F);
            }

            float obj3 = 1.5F * f9 * (1.0F - f8);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, f6 - obj3, f7 - obj3, 38.0F + 2.0F * obj3, 38.0F + 2.0F * obj3, 19.0F + obj3, 0xFF000000 | obj2);
            this.clickGuiScreen1.clickable(f6, f7, 38.0F, 38.0F, makeRunnable297(themeManager, obj2), null);
        }

        float obj4 = obj + (countArray14.length % 4) * 48F;
        float f10 = f5 + 88.0F + (countArray14.length / 4) * 48F;
        float f11 = this.clickGuiScreen1.hover("cp.acc.plus", obj4, f10, 38.0F, 38.0F, this.ratio457);
        if (!flag && themeManager.accent() == 5) {
            UiDrawing.guiShapeRenderer20.outline(this.guiGraphicsExtractor3, obj4 - 3.0F, f10 - 3.0F, 44.0F, 44.0F, 22.0F, UiDrawing.blendColor3(-1, 0.9F), 2.0F);
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj4, f10, 38.0F, 38.0F, 19.0F, 0xFF000000 | themeManager.customAccent());
        } else {
            UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj4, f10, 38.0F, 38.0F, 19.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.05F * f11));
            UiDrawing.render37(this.guiGraphicsExtractor3, "plus", obj4 + 19.0F, f10 + 19.0F, 12.0F, UiDrawing.computeIndex43());
        }

        this.clickGuiScreen1.clickable(obj4, f10, 38.0F, 38.0F, makeRunnable298(this, themeManager, obj4, f10), null);
        f5 += 64.0F;
        obj4 = f5 + 128.0F;
        f10 = this.clickGuiScreen1.hover("cp.hex", obj, obj4, 334.0F, 28.0F, this.ratio457);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj, obj4, 334.0F, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F + 0.03F * f10));
        UiDrawing.text(this.guiGraphicsExtractor3, UiDrawing.face18, ClickGuiColorPicker.hex(i).toUpperCase(Locale.ROOT), obj + 10.0F, obj4 + 14.0F, 11.5F, UiDrawing.computeIndex47());
        UiDrawing.measure10(this.guiGraphicsExtractor3, UiDrawing.face14, "HEX", obj + 334.0F - 10.0F, obj4 + 14.5F, 10.5F, UiDrawing.mute());
        this.clickGuiScreen1.clickable(obj, obj4, 334.0F, 28.0F, makeRunnable299(this, i, obj, obj4, themeManager), null);
        UiDrawing.guiShapeRenderer20.render191(this.guiGraphicsExtractor3, obj + 342.0F, obj4, 46.0F, 28.0F, 7.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.05F));
        UiDrawing.measure8(this.guiGraphicsExtractor3, UiDrawing.face15, "100%", obj + 342.0F + 23.0F, obj4 + 14.0F, 11.5F, UiDrawing.computeIndex47());
        this.draw14("Панели", obj, f5 + 172.0F);
        this.draw16(
            "op",
            obj,
            f5 + 200.0F,
            f4,
            "Прозрачность",
            String.valueOf(themeManager.windowOpacity()),
            " %",
            (themeManager.windowOpacity() - 40) / 60.0F,
            makeConsumer33(themeManager)
        );
        this.draw16("round", obj, f5 + 247.0F, f4, "Скругление", String.valueOf(themeManager.round()), " px", themeManager.round() / 20.0F, makeConsumer34(themeManager));
        this.draw16(
            "blur",
            obj,
            f5 + 294.0F,
            f4,
            "Размытие фона",
            String.valueOf(themeManager.blurStrength()),
            "",
            (themeManager.blurStrength() - 40) / 60.0F,
            makeConsumer35(themeManager)
        );
        this.draw14("Эффекты", obj, f5 + 343.0F);
        f11 = f5 + 371.0F;
        f11 += this.compute44("grad", obj, f11, f4, "Градиент акцента", "Плавный переход на активных элементах", themeManager.gradient(), makeRunnable300(themeManager));
        f11 += this.compute44("glow", obj, f11, f4, "Свечение", "Мягкое свечение вокруг акцента", themeManager.glow(), makeRunnable301(themeManager));
        this.draw14("Цвет визуалов", obj, f11 + 6.0F);
        f11 += 30.0F;
        f11 += UiComponent5.visualThemes(this.clickGuiScreen1, this.guiGraphicsExtractor3, "dd", obj, f11, f4, this.ratio457) + 10.0F;
        return f11 - f2;
    }

    private static void lmb_themeColors_8(ThemeManager themeManager) {
        themeManager.setGlow(!themeManager.glow());
    }

    private static void lmb_themeColors_7(ThemeManager themeManager) {
        themeManager.setGradient(!themeManager.gradient());
    }

    private static void lmb_themeColors_6(ThemeManager themeManager, Float f) {
        themeManager.setBlurStrength(40 + Math.round(f * 60.0F));
    }

    private static void lmb_themeColors_5(ThemeManager themeManager, Float f) {
        themeManager.setRound(Math.round(f * 20.0F));
    }

    private static void lmb_themeColors_4(ThemeManager themeManager, Float f) {
        themeManager.setWindowOpacity(40 + Math.round(f * 60.0F));
    }

    private void lmb_themeColors_3(int i, float f, float f2, ThemeManager themeManager) {
        ClickGuiScreen obj = this.clickGuiScreen1;
        float f3 = f + 60.0F;
        float f4 = f2 + 34.0F;
        Objects.requireNonNull(themeManager);
        obj.pickColor(i, f3, f4, makeIntConsumer13(themeManager));
    }

    private void lmb_themeColors_2(ThemeManager themeManager, float f, float f2) {
        ClickGuiScreen obj = this.clickGuiScreen1;
        int i = themeManager.customAccent();
        float f3 = f - 100.0F;
        float f4 = f2 + 32.0F;
        Objects.requireNonNull(themeManager);
        obj.pickColor(i, f3, f4, makeIntConsumer14(themeManager));
    }

    private static void lmb_themeColors_1(ThemeManager themeManager, int i) {
        themeManager.setCustomAccent(i);
    }

    private void lmb_figSlider_0(Consumer consumer, float f, float f2) {
        Consumer obj = makeConsumer36(consumer, f, f2);
        this.clickGuiScreen1.consumer1 = obj;
        obj.accept(this.clickGuiScreen1.ratio376);
    }

    private static void lmb_figSlider_1(Consumer consumer, float f, float f2, Float f3) {
        consumer.accept(Math.max(0.0F, Math.min(1.0F, (f3 - f) / f2)));
    }

    private float lmb_themePresets_0(ThemeManager themeManager, List list, float f, float f2, float f3) {
        float obj = f + 8.0F;
        float f4 = f2 + 6.0F;

        for (int row = 0; row < ThemePresets.CARDS.size(); row++) {
            int i = ThemePresets.CARDS.get(row);
            this.draw25(
                "pr" + i,
                obj + Math.max(0,(f3-204)/2),
                f4 + row * 127,
                ThemePresets.NAMES.get(ThemePresets.index(i)),
                i,
                themeManager.preset() == i,
                makeRunnable302(themeManager, i),
                null
            );
        }

        float obj3 = f4 + ThemePresets.CARDS.size() * 127 + 10;

        for (int i2 = 0; i2 < list.size(); i2++) {
            String[] obj2 = (String[])list.get(i2);
            this.draw25(
                "cu" + i2,
                obj + Math.max(0,(f3-204)/2),
                obj3 + i2 * 127,
                obj2[0],
                ThemePresets.normalize(computeIndex58(obj2[1])),
                false,
                makeFalse2(themeManager, obj2),
                makeRunnable303(themeManager, i2)
            );
        }

        if (!list.isEmpty()) {
            obj3 += list.size() * 127;
        }

        this.draw30("th.new", obj, obj3, f3-16, "plus", "Создать свою тему", false, makeRunnable304(this, themeManager));
        f4 = obj3 + 40.0F;
        this.draw30("th.import", obj, f4, f3-16, "download", "Импорт из буфера", false, makeRunnable305(this));
        return f4 + 32.0F - f2;
    }

    private void lmb_themePresets_4(ThemeManager themeManager) {
        this.status("Сохранено: «" + themeManager.saveCustomLook() + "»");
    }

    private static void lmb_themePresets_3(ThemeManager themeManager, int i) {
        themeManager.removeCustomLook(i);
    }

    private static void lmb_themePresets_2(ThemeManager themeManager, String[] strings) {
        themeManager.applyCustomLook(strings);
    }

    private static void lmb_themePresets_1(ThemeManager themeManager, int i) {
        themeManager.setPreset(i);
    }

    private float lmb_dropDown_0(MacroManager.Macro macro, float f, float f2, float f3) {
        return macro == null ? this.compute43(f, f2, f3) : this.compute49(macro, f + 4.0F, f2, f3 - 8.0F) - f2;
    }

    private static void lmb_new_4() {
    }

    private void lmb_field_0(InlineTextField inlineTextField, Runnable task) {
        this.blur();
        inlineTextField.focused = true;
        this.inlineTextField9 = inlineTextField;
        this.runnable3 = task;
        inlineTextField.press(this.clickGuiScreen1.ratio376);
    }

    private static void lmb_segm_0(IntConsumer intConsumer, int i) {
        intConsumer.accept(i);
    }

    private void lmb_slider_0(Consumer consumer, float f, float f2) {
        Consumer obj = makeConsumer37(consumer, f, f2);
        this.clickGuiScreen1.consumer1 = obj;
        obj.accept(this.clickGuiScreen1.ratio376);
    }

    private static void lmb_slider_1(Consumer consumer, float f, float f2, Float f3) {
        consumer.accept(Math.max(0.0F, Math.min(1.0F, (f3 - f) / f2)));
    }

    private void lmb_restoreScrolls_0(String str, Float f) {
        if (!str.startsWith("col.")) {
            this.table34.put(str, f);
            this.table35.put(str, f);
        }
    }

    private static void lmb_new_3() {
    }

    private static void lmb_new_2() {
    }

    private static void lmb_new_1() {
    }

    private static void lmb_new_0() {
    }

    private static Function<CosmeticManager.Item, String> resolveFunction21() {
        return ((Function)((_p0) -> ((CosmeticManager.Item)_p0).category()));
    }

    public static Runnable makeRunnable124(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue699(cls_0228); };
    }

    public static Runnable makeRunnable125(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue700(cls_0228); };
    }

    public static BiConsumer<String, Float> makeBiConsumer4(ClientScreen cls_0228) {
        return (_p0, _p1) -> { ClientScreen.writeValue703(cls_0228, (String)_p0, (Float)_p1); };
    }

    public static Runnable makeRunnable127(ClientScreen cls_0228, Consumer consumer, float f, float f2) {
        return () -> { ClientScreen.writeValue704(cls_0228, consumer, f, f2); };
    }

    public static Runnable makeRunnable128(IntConsumer intConsumer, int i) {
        return () -> { ClientScreen.writeValue705(intConsumer, i); };
    }

    public static Runnable makeRunnable129(ClientScreen cls_0228, InlineTextField inlineTextField, Runnable task) {
        return () -> { ClientScreen.writeValue706(cls_0228, inlineTextField, task); };
    }

    public static Runnable makeRunnable130(InlineTextField inlineTextField) {
        return () -> { inlineTextField.clear(); };
    }

    public static ClientContractBody makeFloats1(ClientScreen cls_0228, MacroManager.Macro macro) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1072(cls_0228, macro, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF31(ClientScreen cls_0228, ThemeManager themeManager, List list) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1073(cls_0228, themeManager, list, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable132(ClientScreen cls_0228, Consumer consumer, float f, float f2) {
        return () -> { ClientScreen.writeValue707(cls_0228, consumer, f, f2); };
    }

    public static ClientContractBody makeCls_0005Body(ClientScreen cls_0228, ThemeManager themeManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1075(cls_0228, themeManager, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body2(ClientScreen cls_0228, ThemeManager themeManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1076(cls_0228, themeManager, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable133(IntConsumer intConsumer, int i) {
        return () -> { ClientScreen.writeValue708(intConsumer, i); };
    }

    public static Runnable makeRunnable134(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue709(cls_0228); };
    }

    public static Runnable makeRunnable135(ClientScreen cls_0228, int i, ThemeManager themeManager, String str) {
        return () -> { ClientScreen.writeValue711(cls_0228, i, themeManager, str); };
    }

    public static ClientContractBody makeCls_0005Body3(ClientScreen cls_0228, List list, MacroManager macroManager, MacroManager.Macro macro) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1077(cls_0228, list, macroManager, macro, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable149(ClientScreen cls_0228) {
        return () -> { cls_0228.blur(); };
    }

    public static Runnable makeRunnable152(ClientScreen cls_0228, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue712(cls_0228, macro); };
    }

    public static Runnable makeRunnable153(MacroManager.Macro macro, MacroManager macroManager) {
        return () -> { ClientScreen.writeValue713(macro, macroManager); };
    }

    public static IntConsumer makeIntConsumer7(MacroManager.Macro macro, MacroManager.Mode[] modeArr, MacroManager macroManager) {
        return (_p0) -> { ClientScreen.writeValue714(macro, modeArr, macroManager, _p0); };
    }

    public static Runnable makeRunnable156(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager.Step step, MacroManager macroManager) {
        return () -> { ClientScreen.writeValue715(cls_0228, macro, step, macroManager); };
    }

    public static ClientContractBlock makeCls_0004Block(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager.Step step, float f, float f2) {
        return (_p0) -> ClientScreen.readValue1079(cls_0228, macro, step, _p0, f2, _p0);
    }

    public static Runnable makeRunnable165(ClientScreen cls_0228, MacroManager.Step step) {
        return () -> { ClientScreen.writeValue716(cls_0228, step); };
    }

    public static Runnable makeRunnable167(ClientScreen cls_0228, MacroManager.Step step) {
        return () -> { ClientScreen.writeValue717(cls_0228, step); };
    }

    public static Runnable makeRunnable168(ClientScreen cls_0228) {
        return () -> { cls_0228.blur(); };
    }

    public static Runnable makeRunnable169(ClientScreen cls_0228, MacroManager.StepType stepType, MacroManager.Macro macro, MacroManager macroManager) {
        return () -> { ClientScreen.writeValue718(cls_0228, stepType, macro, macroManager); };
    }

    public static Runnable makeRunnable173(ClientScreen cls_0228, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue719(cls_0228, macro); };
    }

    public static Runnable makeRunnable176(MacroManager macroManager, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue720(macroManager, macro); };
    }

    public static ClientContractBody makeCls_0005Body4(ClientScreen cls_0228, List list, ScriptRepository scriptRepository) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1080(cls_0228, list, scriptRepository, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable184(ClientScreen cls_0228, ScriptRepository scriptRepository) {
        return () -> { ClientScreen.writeValue721(cls_0228, scriptRepository); };
    }

    public static Runnable makeRunnable185(ScriptRepository scriptRepository) {
        return () -> { ClientScreen.writeValue722(scriptRepository); };
    }

    public static Runnable makeRunnable186(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue723(cls_0228); };
    }

    public static Runnable makeRunnable189(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue724(cls_0228); };
    }

    public static Runnable makeRunnable190(ScriptRepository scriptRepository, ScriptRepository.Script script) {
        return () -> { ClientScreen.writeValue725(scriptRepository, script); };
    }

    public static Runnable makeRunnable191(ClientScreen cls_0228, ScriptRepository.Script script) {
        return () -> { ClientScreen.writeValue726(cls_0228, script); };
    }

    public static Runnable makeRunnable192(ClientScreen cls_0228, ScriptRepository.Script script) {
        return () -> { ClientScreen.writeValue727(cls_0228, script); };
    }

    public static Runnable makeRunnable193(ClientScreen cls_0228, ScriptRepository.Script script) {
        return () -> { ClientScreen.writeValue728(cls_0228, script); };
    }

    public static ClientContractBody makeCls_0005Body5(ClientScreen cls_0228) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1081(cls_0228, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body6(ClientScreen cls_0228, ScriptRepository.Script script, ScriptRepository scriptRepository) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1082(cls_0228, script, scriptRepository, _p0, _p1, _p2);
    }

    public static Predicate<String> makePredicate42(ClientScreen cls_0228, String str) {
        return (_p0) -> ClientScreen.readValue1083(cls_0228, str, (String)_p0);
    }

    public static ClientContractBody makeCls_0005Body7(ClientScreen cls_0228, String str, List list, ConfigProfileStore configProfileStore, String str2, List list2) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1084(cls_0228, str, list, configProfileStore, str2, list2, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable194(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue729(cls_0228, str); };
    }

    public static Runnable makeRunnable195(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue730(cls_0228, str); };
    }

    public static Runnable makeRunnable196(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue731(cls_0228, str); };
    }

    public static Runnable makeRunnable197(ClientScreen cls_0228, int i, ConfigProfileStore configProfileStore, String str) {
        return () -> { ClientScreen.writeValue733(cls_0228, i, configProfileStore, str); };
    }

    public static Consumer<List> makeConsumer18(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue734(cls_0228, (List)_p0); };
    }

    public static Consumer<String> makeConsumer19(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue735(cls_0228, (String)_p0); };
    }

    public static Runnable makeRunnable198(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue736(cls_0228, str); };
    }

    public static Runnable makeRunnable199(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue737(cls_0228, str); };
    }

    public static Runnable makeRunnable200(ClientScreen cls_0228, String str, String str2) {
        return () -> { ClientScreen.writeValue738(cls_0228, str, str2); };
    }

    public static Runnable makeRunnable201(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue739(cls_0228, str); };
    }

    public static Consumer<String> makeConsumer20(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue740(cls_0228, (String)_p0); };
    }

    public static Consumer<JsonObject> makeConsumer21(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue741(cls_0228, (JsonObject)_p0); };
    }

    public static Consumer<String> makeConsumer22(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue742(cls_0228, (String)_p0); };
    }

    public static Consumer<String> makeConsumer23(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue743(cls_0228, (String)_p0); };
    }

    public static Consumer<String> makeConsumer24(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue744(cls_0228, (String)_p0); };
    }

    public static ClientContractBody makeCls_0005Body8(ClientScreen cls_0228) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1086(cls_0228, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body9(ClientScreen cls_0228, String str, ConfigProfileStore configProfileStore) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1087(cls_0228, str, configProfileStore, _p0, _p1, _p2);
    }

    public static Consumer<JsonObject> makeConsumer25(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue745(cls_0228, (JsonObject)_p0); };
    }

    public static Consumer<String> makeConsumer26(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue746(cls_0228, (String)_p0); };
    }

    public static ClientContractBody makeCls_0005Body10(ClientScreen cls_0228, CosmeticManager cosmeticManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1088(cls_0228, cosmeticManager, _p0, _p1, _p2);
    }

    public static Predicate<CosmeticManager.Item> makePredicate43(CosmeticManager cosmeticManager) {
        return (_p0) -> cosmeticManager.hasMatch7((CosmeticManager.Item)_p0);
    }

    public static Predicate<CosmeticManager.Item> makePredicate44(String str) {
        return (_p0) -> ClientScreen.readValue1089(str, (CosmeticManager.Item)_p0);
    }

    public static Runnable makeRunnable202(ClientScreen cls_0228, int i) {
        return () -> { ClientScreen.writeValue747(cls_0228, i); };
    }

    public static ClientContractBody makeCls_0005Body11(ClientScreen cls_0228, List list, float f) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1090(cls_0228, list, _p0, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable203(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue748(cls_0228); };
    }

    public static Runnable makeRunnable204(ClientScreen cls_0228, CosmeticManager.Slot slot) {
        return () -> { ClientScreen.writeValue749(cls_0228, slot); };
    }

    public static Runnable makeRunnable205(CosmeticManager.Item item) {
        return () -> { ClientScreen.writeValue750(item); };
    }

    public static Runnable makeRunnable206(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue751(cls_0228, str); };
    }

    public static ClientContractBody makeCls_0005Body12(ClientScreen cls_0228, List list, CosmeticManager cosmeticManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1091(cls_0228, list, cosmeticManager, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body13(ClientScreen cls_0228) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1092(cls_0228, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF32(ClientScreen cls_0228, MediaPlaybackService.Track track, SoundCloudPlayer soundCloudPlayer, MediaPlaybackService mediaPlaybackService) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1093(cls_0228, track, soundCloudPlayer, mediaPlaybackService, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF33(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer, List list, boolean flag, int i, int i2, List list2) {
        return (_p0, _p1, _p2) -> {
            return ClientScreen.readValue1094(
            cls_0228, soundCloudPlayer, list, flag, i, i2, list2, _p0, _p1, _p2
            );
        };
    }

    public static ClientContractBody makeCls_0005Body14(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1095(cls_0228, soundCloudPlayer, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable207(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue752(cls_0228, str); };
    }

    public static Runnable makeRunnable208(ClientScreen cls_0228, MessageSearchResult messageSearchResult) {
        return () -> { ClientScreen.writeValue753(cls_0228, messageSearchResult); };
    }

    public static ClientContractBody makeCls_0005Body15(ClientScreen cls_0228) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1096(cls_0228, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body16(ClientScreen cls_0228, boolean flag) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1097(cls_0228, flag, _p0, _p1, _p2);
    }

    public static Consumer<String> makeConsumer27(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue754(cls_0228, (String)_p0); };
    }

    public static Consumer<String> makeConsumer28(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue755(cls_0228, (String)_p0); };
    }

    public static ClientContractBody makeF34(ClientScreen cls_0228, AutoBuyManager autoBuyManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1100(cls_0228, autoBuyManager, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF35(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, List list) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1101(cls_0228, backgroundClientManager, list, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body17(ClientScreen cls_0228, BackgroundClientManager.Bot bot, BackgroundClientManager backgroundClientManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1102(cls_0228, bot, backgroundClientManager, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF36(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, List list) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1103(cls_0228, backgroundClientManager, list, _p0, _p1, _p2);
    }

    public static ClientContractBody makeCls_0005Body18(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1104(cls_0228, entry, autoBuyManager, _p0, _p1, _p2);
    }

    public static ClientContractBody makeF37(ClientScreen cls_0228, AutoBuyManager autoBuyManager) {
        return (_p0, _p1, _p2) -> ClientScreen.readValue1105(cls_0228, autoBuyManager, _p0, _p1, _p2);
    }

    public static Predicate<ScriptRepository.Script> makePredicate45(ScriptRepository scriptRepository) {
        return (_p0) -> scriptRepository.enabled((ScriptRepository.Script)_p0);
    }

    public static Runnable makeRunnable209(AutoBuyManager autoBuyManager) {
        return () -> { autoBuyManager.clearLog(); };
    }

    public static Runnable makeRunnable210(ClientScreen cls_0228, AutoBuyManager.Entry entry) {
        return () -> { ClientScreen.writeValue756(cls_0228, entry); };
    }

    public static Runnable makeRunnable211(AutoBuyManager.Entry entry, int i, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue757(entry, i, autoBuyManager); };
    }

    public static Runnable makeRunnable212(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue758(entry, autoBuyManager); };
    }

    public static Runnable makeRunnable213(AutoBuyManager.Entry entry, String str, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue759(entry, str, autoBuyManager); };
    }

    public static Consumer<Float> makeConsumer29(AutoBuyManager autoBuyManager) {
        return (_p0) -> { ClientScreen.writeValue760(autoBuyManager, (Float)_p0); };
    }

    public static Runnable makeRunnable214(AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue761(autoBuyManager); };
    }

    public static Runnable makeRunnable215(ClientScreen cls_0228, AutoBuyManager autoBuyManager, AutoBuyManager.Entry entry) {
        return () -> { ClientScreen.writeValue762(cls_0228, autoBuyManager, entry); };
    }

    public static Runnable makeRunnable216(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue763(cls_0228, entry, autoBuyManager); };
    }

    public static Runnable makeRunnable217(BackgroundClientManager backgroundClientManager) {
        return () -> { backgroundClientManager.process12(); };
    }

    public static Runnable makeRunnable218(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        return () -> { ClientScreen.writeValue764(cls_0228, backgroundClientManager, proxy); };
    }

    public static Runnable makeRunnable219(int i) {
        return () -> { ClientScreen.writeValue765(i); };
    }

    public static IntConsumer makeIntConsumer9(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Mode[] modeArr) {
        return (_p0) -> { ClientScreen.writeValue766(backgroundClientManager, modeArr, _p0); };
    }

    public static Runnable makeRunnable220(BackgroundClientManager backgroundClientManager) {
        return () -> { ClientScreen.writeValue767(backgroundClientManager); };
    }

    public static Runnable makeRunnable221(BackgroundClientManager backgroundClientManager) {
        return () -> { ClientScreen.writeValue768(backgroundClientManager); };
    }

    public static Runnable makeRunnable222(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager) {
        return () -> { ClientScreen.writeValue769(cls_0228, backgroundClientManager); };
    }

    public static Runnable makeRunnable223(BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        return () -> { ClientScreen.writeValue771(backgroundClientManager, proxy); };
    }

    public static Runnable makeRunnable224(
        ClientScreen cls_0228, ProxyManager.Proxy proxy, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, boolean flag
    ) {
        return () -> { ClientScreen.writeValue772(cls_0228, proxy, backgroundClientManager, bot, flag); };
    }

    public static Runnable makeRunnable225(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue773(backgroundClientManager, bot); };
    }

    public static Runnable makeRunnable226(BackgroundClientManager backgroundClientManager) {
        return () -> { backgroundClientManager.back(); };
    }

    public static Runnable makeRunnable227(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue774(cls_0228, backgroundClientManager, bot); };
    }

    public static Runnable makeRunnable228(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue775(cls_0228, bot); };
    }

    public static Runnable makeFalse(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue776(cls_0228, bot); };
    }

    public static Runnable makeRunnable229(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue777(cls_0228, backgroundClientManager, bot); };
    }

    public static Runnable makeRunnable230(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager) {
        return () -> { ClientScreen.writeValue778(cls_0228, backgroundClientManager); };
    }

    public static Runnable makeRunnable231(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue779(cls_0228, bot); };
    }

    public static Runnable makeRunnable232(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        return () -> { ClientScreen.writeValue780(cls_0228, backgroundClientManager, bot); };
    }

    public static Runnable makeRunnable233(ClientScreen cls_0228, AutoBuyManager.Entry entry) {
        return () -> { ClientScreen.writeValue781(cls_0228, entry); };
    }

    public static Runnable makeRunnable234(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue782(cls_0228, entry, autoBuyManager); };
    }

    public static Runnable makeRunnable235(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue783(entry, autoBuyManager); };
    }

    public static IntConsumer makeIntConsumer10(AutoBuyManager autoBuyManager, AutoBuyManager.Server[] serverArr) {
        return (_p0) -> { ClientScreen.writeValue784(autoBuyManager, serverArr, _p0); };
    }

    public static Runnable makeRunnable236(ClientScreen cls_0228, AutoBuyManager autoBuyManager) {
        return () -> { ClientScreen.writeValue785(cls_0228, autoBuyManager); };
    }

    public static Runnable makeRunnable237(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue786(cls_0228, str); };
    }

    public static Runnable makeRunnable238(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue787(cls_0228); };
    }

    public static Runnable makeRunnable239(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue788(cls_0228); };
    }

    public static Runnable makeRunnable240(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue789(cls_0228); };
    }

    public static Runnable makeRunnable241(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue788(cls_0228); };
    }

    public static Runnable makeRunnable242(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue791(cls_0228, str); };
    }

    public static Runnable makeRunnable243(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue792(cls_0228, str); };
    }

    public static Runnable makeRunnable244(DirectMessageStore.Dialog dialog) {
        return () -> { ClientScreen.writeValue793(dialog); };
    }

    public static Runnable makeRunnable245(ClientScreen cls_0228, int i, SoundCloudPlayer soundCloudPlayer) {
        return () -> { ClientScreen.writeValue794(cls_0228, i, soundCloudPlayer); };
    }

    public static Runnable makeRunnable246(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer) {
        return () -> { ClientScreen.writeValue795(cls_0228, soundCloudPlayer); };
    }

    public static Consumer<Float> makeConsumer30(SoundCloudPlayer soundCloudPlayer) {
        return (_p0) -> { soundCloudPlayer.setVolume(((Float)_p0).floatValue()); };
    }

    public static Runnable makeRunnable247(HudSettings hudSettings) {
        return () -> { ClientScreen.writeValue796(hudSettings); };
    }

    public static Runnable makeRunnable248(ClickGuiSettings clickGuiSettings) {
        return () -> { ClientScreen.writeValue797(clickGuiSettings); };
    }

    public static Runnable makeRunnable249(ClickGuiSettings clickGuiSettings) {
        return () -> { ClientScreen.writeValue798(clickGuiSettings); };
    }

    public static Runnable makeRunnable250(SoundCloudWave soundCloudWave, SoundCloudPlayer soundCloudPlayer) {
        return () -> { ClientScreen.writeValue799(soundCloudWave, soundCloudPlayer); };
    }

    public static Runnable makeRunnable251(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer) {
        return () -> { ClientScreen.writeValue800(cls_0228, soundCloudPlayer); };
    }

    public static Runnable makeRunnable252(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        return () -> { ClientScreen.writeValue801(soundCloudPlayer, list, i); };
    }

    public static Runnable makeRunnable253(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        return () -> { ClientScreen.writeValue802(soundCloudPlayer, list, i); };
    }

    public static Runnable makeRunnable254(ClientScreen cls_0228, SoundCloudPlayer.Result result) {
        return () -> { ClientScreen.writeValue803(cls_0228, result); };
    }

    public static Runnable makeRunnable255(ClientScreen cls_0228, MediaPlaybackService mediaPlaybackService, float f, float f2) {
        return () -> { ClientScreen.writeValue804(cls_0228, mediaPlaybackService, f, f2); };
    }

    public static Runnable makeRunnable256(MediaPlaybackService mediaPlaybackService) {
        return () -> { mediaPlaybackService.shuffle(); };
    }

    public static Runnable makeRunnable257(MediaPlaybackService mediaPlaybackService) {
        return () -> { mediaPlaybackService.previous(); };
    }

    public static Runnable makeRunnable258(MediaPlaybackService.Track track, MediaPlaybackService mediaPlaybackService) {
        return () -> { ClientScreen.writeValue805(track, mediaPlaybackService); };
    }

    public static Runnable makeRunnable259(MediaPlaybackService mediaPlaybackService) {
        return () -> { mediaPlaybackService.next(); };
    }

    public static Runnable makeRunnable260(MediaPlaybackService mediaPlaybackService) {
        return () -> { mediaPlaybackService.repeat(); };
    }

    public static Consumer<Float> makeConsumer31(MediaPlaybackService mediaPlaybackService, float f, float f2) {
        return (_p0) -> { ClientScreen.writeValue806(mediaPlaybackService, f, f2, (Float)_p0); };
    }

    public static Runnable makeRunnable261(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue807(cls_0228); };
    }

    public static Runnable makeRunnable262(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue807(cls_0228); };
    }

    public static Runnable makeRunnable263(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue808(cls_0228); };
    }

    public static Runnable makeRunnable264(CosmeticManager cosmeticManager) {
        return () -> { ClientScreen.writeValue809(cosmeticManager); };
    }

    public static Runnable makeRunnable265(CosmeticManager cosmeticManager) {
        return () -> { ClientScreen.writeValue810(cosmeticManager); };
    }

    public static Runnable makeRunnable266(CosmeticManager.Item item) {
        return () -> { ClientScreen.writeValue811(item); };
    }

    public static Runnable makeRunnable267(CosmeticManager.Item item) {
        return () -> { ClientScreen.writeValue812(item); };
    }

    public static IntConsumer makeIntConsumer11(ClientScreen cls_0228) {
        return (_p0) -> { ClientScreen.writeValue813(cls_0228, _p0); };
    }

    public static Runnable makeRunnable268(CosmeticManager cosmeticManager) {
        return () -> { ClientScreen.writeValue814(cosmeticManager); };
    }

    public static Predicate<VeylanceApiClient.CloudConfig> makePredicate46(String str) {
        return (_p0) -> ClientScreen.readValue1109(str, (VeylanceApiClient.CloudConfig)_p0);
    }

    public static Runnable makeRunnable269(ClientScreen cls_0228, String str, ConfigProfileStore configProfileStore, String str2) {
        return () -> { ClientScreen.writeValue815(cls_0228, str, configProfileStore, str2); };
    }

    public static Runnable makeRunnable270(ClientScreen cls_0228, boolean flag, ConfigProfileStore configProfileStore, String str) {
        return () -> { ClientScreen.writeValue816(cls_0228, flag, configProfileStore, str); };
    }

    public static Runnable makeRunnable271(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue817(cls_0228, str); };
    }

    public static Runnable makeRunnable272(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue818(cls_0228); };
    }

    public static Runnable makeRunnable273(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue818(cls_0228); };
    }

    public static Predicate<VeylanceApiClient.CloudConfig> makePredicate47(String str) {
        return (_p0) -> ClientScreen.readValue1111(str, (VeylanceApiClient.CloudConfig)_p0);
    }

    public static Runnable makeRunnable274(ClientScreen cls_0228, String str) {
        return () -> { ClientScreen.writeValue819(cls_0228, str); };
    }

    public static Runnable makeRunnable275(ClientScreen cls_0228, ConfigProfileStore configProfileStore, String str) {
        return () -> { ClientScreen.writeValue820(cls_0228, configProfileStore, str); };
    }

    public static Runnable makeRunnable276(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue821(cls_0228); };
    }

    public static Runnable makeRunnable277(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue822(cls_0228); };
    }

    public static Runnable makeRunnable278(ClientScreen cls_0228, List list, ConfigProfileStore configProfileStore) {
        return () -> { ClientScreen.writeValue823(cls_0228, list, configProfileStore); };
    }

    public static Runnable makeRunnable279(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue818(cls_0228); };
    }

    public static Runnable makeRunnable280(ClientScreen cls_0228, ScriptRepository scriptRepository, ScriptRepository.Script script, boolean flag) {
        return () -> { ClientScreen.writeValue824(cls_0228, scriptRepository, script, flag); };
    }

    public static Runnable makeRunnable281(ClientScreen cls_0228, ScriptRepository scriptRepository, ScriptRepository.Script script) {
        return () -> { ClientScreen.writeValue825(cls_0228, scriptRepository, script); };
    }

    public static Runnable makeRunnable282(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue826(cls_0228); };
    }

    public static Runnable makeRunnable283(ClientScreen cls_0228, float f, float f2, float f3, int i) {
        return () -> { ClientScreen.writeValue827(cls_0228, f, f2, f3, i); };
    }

    public static Runnable makeRunnable284(ScriptRepository scriptRepository) {
        return () -> { scriptRepository.clearLog(); };
    }

    public static Consumer<Float> makeConsumer32(ClientScreen cls_0228, float f, float f2, int i, float f3, boolean flag, int[] ints) {
        return (_p0) -> { ClientScreen.writeValue828(cls_0228, f, f2, i, f3, flag, ints, (Float)_p0); };
    }

    public static Runnable makeRunnable285(ClientScreen cls_0228, MacroManager macroManager, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue829(cls_0228, macroManager, macro); };
    }

    public static ClientContractBlock makeCls_0004Block2(
        ClientScreen cls_0228, MacroManager.Macro macro, float f, float f2, MacroManager.Macro macro2, MacroManager macroManager
    ) {
        return (_p0) -> ClientScreen.readValue1112(cls_0228, macro, _p0, f2, macro2, macroManager, _p0);
    }

    public static Runnable makeRunnable286(ClientScreen cls_0228, MacroManager macroManager) {
        return () -> { ClientScreen.writeValue830(cls_0228, macroManager); };
    }

    public static Consumer<float[]> makeNull(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager macroManager) {
        return (_p0) -> { ClientScreen.writeValue831(cls_0228, macro, macroManager, (float[])_p0); };
    }

    public static Runnable makeRunnable287(ClientScreen cls_0228, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue832(cls_0228, macro); };
    }

    public static Runnable makeRunnable288(ClientScreen cls_0228, MacroManager.Macro macro) {
        return () -> { ClientScreen.writeValue833(cls_0228, macro); };
    }

    public static Runnable makeRunnable289(MacroManager.Macro macro, MacroManager macroManager) {
        return () -> { ClientScreen.writeValue834(macro, macroManager); };
    }

    public static IntConsumer makeIntConsumer12(float[] floats) {
        return (_p0) -> { ClientScreen.writeValue835(floats, _p0); };
    }

    public static Runnable makeRunnable290(ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue836(themeManager); };
    }

    public static Runnable makeRunnable291(ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue837(themeManager); };
    }

    public static Runnable makeRunnable292(ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue838(themeManager); };
    }

    public static Runnable makeRunnable293(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue839(cls_0228); };
    }

    public static Runnable makeRunnable294(ClientScreen cls_0228, ThemeManager themeManager, int i) {
        return () -> { ClientScreen.writeValue840(cls_0228, themeManager, i); };
    }

    public static Runnable makeRunnable295(ThemeManager themeManager) {
        return () -> { themeManager.resetUi(); };
    }

    public static Runnable makeRunnable296(ClientScreen cls_0228, ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue841(cls_0228, themeManager); };
    }

    public static Runnable makeRunnable297(ThemeManager themeManager, int i) {
        return () -> { ClientScreen.writeValue842(themeManager, i); };
    }

    public static Runnable makeRunnable298(ClientScreen cls_0228, ThemeManager themeManager, float f, float f2) {
        return () -> { ClientScreen.writeValue843(cls_0228, themeManager, f, f2); };
    }

    public static Runnable makeRunnable299(ClientScreen cls_0228, int i, float f, float f2, ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue844(cls_0228, i, f, f2, themeManager); };
    }

    public static Consumer<Float> makeConsumer33(ThemeManager themeManager) {
        return (_p0) -> { ClientScreen.writeValue845(themeManager, (Float)_p0); };
    }

    public static Consumer<Float> makeConsumer34(ThemeManager themeManager) {
        return (_p0) -> { ClientScreen.writeValue846(themeManager, (Float)_p0); };
    }

    public static Consumer<Float> makeConsumer35(ThemeManager themeManager) {
        return (_p0) -> { ClientScreen.writeValue847(themeManager, (Float)_p0); };
    }

    public static Runnable makeRunnable300(ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue848(themeManager); };
    }

    public static Runnable makeRunnable301(ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue849(themeManager); };
    }

    public static IntConsumer makeIntConsumer13(ThemeManager themeManager) {
        return (_p0) -> { themeManager.setCustomAccent(_p0); };
    }

    public static IntConsumer makeIntConsumer14(ThemeManager themeManager) {
        return (_p0) -> { themeManager.setCustomAccent(_p0); };
    }

    public static Consumer<Float> makeConsumer36(Consumer consumer, float f, float f2) {
        return (_p0) -> { ClientScreen.writeValue850(consumer, f, f2, (Float)_p0); };
    }

    public static Runnable makeRunnable302(ThemeManager themeManager, int i) {
        return () -> { ClientScreen.writeValue851(themeManager, i); };
    }

    public static Runnable makeFalse2(ThemeManager themeManager, String[] strings) {
        return () -> { ClientScreen.writeValue852(themeManager, strings); };
    }

    public static Runnable makeRunnable303(ThemeManager themeManager, int i) {
        return () -> { ClientScreen.writeValue853(themeManager, i); };
    }

    public static Runnable makeRunnable304(ClientScreen cls_0228, ThemeManager themeManager) {
        return () -> { ClientScreen.writeValue854(cls_0228, themeManager); };
    }

    public static Runnable makeRunnable305(ClientScreen cls_0228) {
        return () -> { ClientScreen.writeValue855(cls_0228); };
    }

    public static Consumer<Float> makeConsumer37(Consumer consumer, float f, float f2) {
        return (_p0) -> { ClientScreen.writeValue856(consumer, f, f2, (Float)_p0); };
    }

    public static void writeValue694() {
        lmb_new_0();
    }

    public static void writeValue695() {
        lmb_new_1();
    }

    public static void writeValue696() {
        lmb_new_2();
    }

    public static void writeValue697() {
        lmb_new_3();
    }

    public static void writeValue698() {
        lmb_new_4();
    }

    public static void writeValue699(ClientScreen cls_0228) {
        cls_0228.lmb_new_5();
    }

    public static void writeValue700(ClientScreen cls_0228) {
        cls_0228.lmb_new_6();
    }

    public static void writeValue701() {
        lmb_new_7();
    }

    public static void writeValue702() {
        lmb_new_8();
    }

    public static void writeValue703(ClientScreen cls_0228, String str, Float f) {
        cls_0228.lmb_restoreScrolls_0(str, f);
    }

    public static void writeValue704(ClientScreen cls_0228, Consumer consumer, float f, float f2) {
        cls_0228.lmb_slider_0(consumer, f, f2);
    }

    public static void writeValue705(IntConsumer intConsumer, int i) {
        lmb_segm_0(intConsumer, i);
    }

    public static void writeValue706(ClientScreen cls_0228, InlineTextField inlineTextField, Runnable task) {
        cls_0228.lmb_field_0(inlineTextField, task);
    }

    public static float readValue1072(ClientScreen cls_0228, MacroManager.Macro macro, float f, float f2, float f3) {
        return cls_0228.lmb_dropDown_0(macro, f, f2, f3);
    }

    public static float readValue1073(ClientScreen cls_0228, ThemeManager themeManager, List list, float f, float f2, float f3) {
        return cls_0228.lmb_themePresets_0(themeManager, list, f, f2, f3);
    }

    public static void writeValue707(ClientScreen cls_0228, Consumer consumer, float f, float f2) {
        cls_0228.lmb_figSlider_0(consumer, f, f2);
    }

    public static float readValue1075(ClientScreen cls_0228, ThemeManager themeManager, float f, float f2, float f3) {
        return cls_0228.lmb_themeColors_0(themeManager, f, f2, f3);
    }

    public static float readValue1076(ClientScreen cls_0228, ThemeManager themeManager, float f, float f2, float f3) {
        return cls_0228.lmb_themeInterface_0(themeManager, f, f2, f3);
    }

    public static void writeValue708(IntConsumer intConsumer, int i) {
        lmb_figSegm_0(intConsumer, i);
    }

    public static void writeValue709(ClientScreen cls_0228) {
        cls_0228.lmb_fontPicker_0();
    }

    public static void writeValue710() {
        lmb_fontPicker_1();
    }

    public static void writeValue711(ClientScreen cls_0228, int i, ThemeManager themeManager, String str) {
        cls_0228.lmb_fontPicker_2(i, themeManager, str);
    }

    public static float readValue1077(ClientScreen cls_0228, List list, MacroManager macroManager, MacroManager.Macro macro, float f, float f2, float f3) {
        return cls_0228.lmb_macroList_0(list, macroManager, macro, f, f2, f3);
    }

    public static void writeValue712(ClientScreen cls_0228, MacroManager.Macro macro) {
        cls_0228.lmb_macroEditor_0(macro);
    }

    public static void writeValue713(MacroManager.Macro macro, MacroManager macroManager) {
        lmb_macroEditor_1(macro, macroManager);
    }

    public static void writeValue714(MacroManager.Macro macro, MacroManager.Mode[] modeArr, MacroManager macroManager, int i) {
        lmb_macroEditor_2(macro, modeArr, macroManager, i);
    }

    public static void writeValue715(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager.Step step, MacroManager macroManager) {
        cls_0228.lmb_macroEditor_3(macro, step, macroManager);
    }

    public static float readValue1079(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager.Step step, float f, float f2, float f3) {
        return cls_0228.lmb_macroEditor_4(macro, step, f, f2, f3);
    }

    public static void writeValue716(ClientScreen cls_0228, MacroManager.Step step) {
        cls_0228.lmb_stepRow_0(step);
    }

    public static void writeValue717(ClientScreen cls_0228, MacroManager.Step step) {
        cls_0228.lmb_stepRow_1(step);
    }

    public static void writeValue718(ClientScreen cls_0228, MacroManager.StepType stepType, MacroManager.Macro macro, MacroManager macroManager) {
        cls_0228.lmb_macroEditorTail_0(stepType, macro, macroManager);
    }

    public static void writeValue719(ClientScreen cls_0228, MacroManager.Macro macro) {
        cls_0228.lmb_macroEditorTail_1(macro);
    }

    public static void writeValue720(MacroManager macroManager, MacroManager.Macro macro) {
        lmb_macroEditorTail_2(macroManager, macro);
    }

    public static float readValue1080(ClientScreen cls_0228, List list, ScriptRepository scriptRepository, float f, float f2, float f3) {
        return cls_0228.lmb_scriptList_0(list, scriptRepository, f, f2, f3);
    }

    public static void writeValue721(ClientScreen cls_0228, ScriptRepository scriptRepository) {
        cls_0228.lmb_scriptList_1(scriptRepository);
    }

    public static void writeValue722(ScriptRepository scriptRepository) {
        lmb_scriptList_2(scriptRepository);
    }

    public static void writeValue723(ClientScreen cls_0228) {
        cls_0228.process61();
    }

    public static void writeValue724(ClientScreen cls_0228) {
        cls_0228.lmb_scriptList_3();
    }

    public static void writeValue725(ScriptRepository scriptRepository, ScriptRepository.Script script) {
        lmb_scriptCard_0(scriptRepository, script);
    }

    public static void writeValue726(ClientScreen cls_0228, ScriptRepository.Script script) {
        cls_0228.lmb_scriptCard_1(script);
    }

    public static void writeValue727(ClientScreen cls_0228, ScriptRepository.Script script) {
        cls_0228.lmb_scriptCard_2(script);
    }

    public static void writeValue728(ClientScreen cls_0228, ScriptRepository.Script script) {
        cls_0228.lmb_deleteScript_0(script);
    }

    public static float readValue1081(ClientScreen cls_0228, float f, float f2, float f3) {
        return cls_0228.lmb_scriptGuide_0(f, f2, f3);
    }

    public static float readValue1082(ClientScreen cls_0228, ScriptRepository.Script script, ScriptRepository scriptRepository, float f, float f2, float f3) {
        return cls_0228.lmb_scriptEditor_0(script, scriptRepository, f, f2, f3);
    }

    public static boolean readValue1083(ClientScreen cls_0228, String str, String str2) {
        return cls_0228.lmb_configLocal_0(str, str2);
    }

    public static float readValue1084(
        ClientScreen cls_0228, String str, List list, ConfigProfileStore configProfileStore, String str2, List list2, float f, float f2, float f3
    ) {
        return cls_0228.lmb_configLocal_1(str, list, configProfileStore, str2, list2, f, f2, f3);
    }

    public static void writeValue729(ClientScreen cls_0228, String str) {
        cls_0228.lmb_configRow_0(str);
    }

    public static void writeValue730(ClientScreen cls_0228, String str) {
        cls_0228.lmb_configRow_1(str);
    }

    public static void writeValue731(ClientScreen cls_0228, String str) {
        cls_0228.lmb_configRow_2(str);
    }

    public static void writeValue732() {
        lmb_configMenu_0();
    }

    public static void writeValue733(ClientScreen cls_0228, int i, ConfigProfileStore configProfileStore, String str) {
        cls_0228.lmb_configMenu_1(i, configProfileStore, str);
    }

    public static void writeValue734(ClientScreen cls_0228, List list) {
        cls_0228.lmb_loadCloud_0(list);
    }

    public static void writeValue735(ClientScreen cls_0228, String str) {
        cls_0228.lmb_loadCloud_1(str);
    }

    public static void writeValue736(ClientScreen cls_0228, String str) {
        cls_0228.lmb_cloudList_0(str);
    }

    public static void writeValue737(ClientScreen cls_0228, String str) {
        cls_0228.lmb_cloudList_1(str);
    }

    public static void writeValue738(ClientScreen cls_0228, String str, String str2) {
        cls_0228.lmb_cloudList_2(str, str2);
    }

    public static void writeValue739(ClientScreen cls_0228, String str) {
        cls_0228.lmb_deleteCloud_0(str);
    }

    public static void writeValue740(ClientScreen cls_0228, String str) {
        cls_0228.lmb_deleteCloud_2(str);
    }

    public static void writeValue741(ClientScreen cls_0228, JsonObject jsonObject) {
        cls_0228.lmb_downloadCode_0(jsonObject);
    }

    public static void writeValue742(ClientScreen cls_0228, String str) {
        cls_0228.lmb_downloadCode_1(str);
    }

    public static void writeValue743(ClientScreen cls_0228, String str) {
        cls_0228.lmb_uploadConfig_0(str);
    }

    public static void writeValue744(ClientScreen cls_0228, String str) {
        cls_0228.lmb_uploadConfig_1(str);
    }

    public static float readValue1086(ClientScreen cls_0228, float f, float f2, float f3) {
        return cls_0228.lmb_configCloud_0(f, f2, f3);
    }

    public static float readValue1087(ClientScreen cls_0228, String str, ConfigProfileStore configProfileStore, float f, float f2, float f3) {
        return cls_0228.lmb_configDetails_0(str, configProfileStore, f, f2, f3);
    }

    public static void writeValue745(ClientScreen cls_0228, JsonObject jsonObject) {
        cls_0228.lmb_importCode_0(jsonObject);
    }

    public static void writeValue746(ClientScreen cls_0228, String str) {
        cls_0228.lmb_importCode_1(str);
    }

    public static float readValue1088(ClientScreen cls_0228, CosmeticManager cosmeticManager, float f, float f2, float f3) {
        return cls_0228.lmb_cosmeticPreview_0(cosmeticManager, f, f2, f3);
    }

    public static boolean readValue1089(String str, CosmeticManager.Item item) {
        return lmb_cosmeticItems_0(str, item);
    }

    public static void writeValue747(ClientScreen cls_0228, int i) {
        cls_0228.lmb_cosmeticTabs_0(i);
    }

    public static float readValue1090(ClientScreen cls_0228, List list, float f, float f2, float f3, float f4) {
        return cls_0228.lmb_cosmeticGrid_0(list, f, f2, f3, f4);
    }

    public static void writeValue748(ClientScreen cls_0228) {
        cls_0228.lmb_slotCard_0();
    }

    public static void writeValue749(ClientScreen cls_0228, CosmeticManager.Slot slot) {
        cls_0228.lmb_slotCard_1(slot);
    }

    public static void writeValue750(CosmeticManager.Item item) {
        lmb_slotCard_2(item);
    }

    public static void writeValue751(ClientScreen cls_0228, String str) {
        cls_0228.lmb_slotCard_3(str);
    }

    public static float readValue1091(ClientScreen cls_0228, List list, CosmeticManager cosmeticManager, float f, float f2, float f3) {
        return cls_0228.lmb_cosmeticWorn_0(list, cosmeticManager, f, f2, f3);
    }

    public static float readValue1092(ClientScreen cls_0228, float f, float f2, float f3) {
        return cls_0228.lmb_musicConnect_0(f, f2, f3);
    }

    public static float readValue1093(
        ClientScreen cls_0228, MediaPlaybackService.Track track, SoundCloudPlayer soundCloudPlayer, MediaPlaybackService mediaPlaybackService, float f, float f2, float f3
    ) {
        return cls_0228.lmb_musicPlayer_0(track, soundCloudPlayer, mediaPlaybackService, f, f2, f3);
    }

    public static float readValue1094(
        ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer, List list, boolean flag, int i, int i2, List list2, float f, float f2, float f3
    ) {
        return cls_0228.lmb_musicQueue_0(soundCloudPlayer, list, flag, i, i2, list2, f, f2, f3);
    }

    public static float readValue1095(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer, float f, float f2, float f3) {
        return cls_0228.lmb_musicSettings_0(soundCloudPlayer, f, f2, f3);
    }

    public static void writeValue752(ClientScreen cls_0228, String str) {
        cls_0228.lmb_ircSearchResults_0(str);
    }

    public static void writeValue753(ClientScreen cls_0228, MessageSearchResult messageSearchResult) {
        cls_0228.lmb_ircSearchResults_1(messageSearchResult);
    }

    public static float readValue1096(ClientScreen cls_0228, float f, float f2, float f3) {
        return cls_0228.lmb_ircChats_0(f, f2, f3);
    }

    public static float readValue1097(ClientScreen cls_0228, boolean flag, float f, float f2, float f3) {
        return cls_0228.lmb_ircChat_0(flag, f, f2, f3);
    }

    public static void writeValue754(ClientScreen cls_0228, String str) {
        cls_0228.lmb_shareActiveConfig_0(str);
    }

    public static void writeValue755(ClientScreen cls_0228, String str) {
        cls_0228.lmb_shareActiveConfig_1(str);
    }

    public static boolean readValue1098(AutoBuyManager.Entry entry) {
        return lmb_buyList_0(entry);
    }

    public static float readValue1100(ClientScreen cls_0228, AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        return cls_0228.lmb_buyList_1(autoBuyManager, f, f2, f3);
    }

    public static float readValue1101(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, List list, float f, float f2, float f3) {
        return cls_0228.lmb_botList_0(backgroundClientManager, list, f, f2, f3);
    }

    public static float readValue1102(ClientScreen cls_0228, BackgroundClientManager.Bot bot, BackgroundClientManager backgroundClientManager, float f, float f2, float f3) {
        return cls_0228.lmb_botDetails_0(bot, backgroundClientManager, f, f2, f3);
    }

    public static float readValue1103(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, List list, float f, float f2, float f3) {
        return cls_0228.lmb_botProxies_0(backgroundClientManager, list, f, f2, f3);
    }

    public static float readValue1104(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        return cls_0228.lmb_buyItem_0(entry, autoBuyManager, f, f2, f3);
    }

    public static float readValue1105(ClientScreen cls_0228, AutoBuyManager autoBuyManager, float f, float f2, float f3) {
        return cls_0228.lmb_buyLog_0(autoBuyManager, f, f2, f3);
    }

    public static boolean readValue1106(AutoBuyManager.LogLine logLine) {
        return lmb_buyLog_1(logLine);
    }

    public static void writeValue756(ClientScreen cls_0228, AutoBuyManager.Entry entry) {
        cls_0228.lmb_buyItem_1(entry);
    }

    public static void writeValue757(AutoBuyManager.Entry entry, int i, AutoBuyManager autoBuyManager) {
        lmb_buyItem_2(entry, i, autoBuyManager);
    }

    public static void writeValue758(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        lmb_buyItem_3(entry, autoBuyManager);
    }

    public static void writeValue759(AutoBuyManager.Entry entry, String str, AutoBuyManager autoBuyManager) {
        lmb_buyItem_4(entry, str, autoBuyManager);
    }

    public static void writeValue760(AutoBuyManager autoBuyManager, Float f) {
        lmb_buyItem_5(autoBuyManager, f);
    }

    public static void writeValue761(AutoBuyManager autoBuyManager) {
        lmb_buyItem_6(autoBuyManager);
    }

    public static void writeValue762(ClientScreen cls_0228, AutoBuyManager autoBuyManager, AutoBuyManager.Entry entry) {
        cls_0228.lmb_buyItem_7(autoBuyManager, entry);
    }

    public static void writeValue763(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        cls_0228.lmb_buyItem_8(entry, autoBuyManager);
    }

    public static void writeValue764(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        cls_0228.lmb_botProxies_1(backgroundClientManager, proxy);
    }

    public static void writeValue765(int i) {
        lmb_botProxies_2(i);
    }

    public static void writeValue766(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Mode[] modeArr, int i) {
        lmb_botProxies_3(backgroundClientManager, modeArr, i);
    }

    public static void writeValue767(BackgroundClientManager backgroundClientManager) {
        lmb_botProxies_4(backgroundClientManager);
    }

    public static void writeValue768(BackgroundClientManager backgroundClientManager) {
        lmb_botProxies_5(backgroundClientManager);
    }

    public static void writeValue769(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager) {
        cls_0228.lmb_botProxies_6(backgroundClientManager);
    }

    public static void writeValue770() {
        lmb_botProxies_7();
    }

    public static void writeValue771(BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        lmb_botDetails_1(backgroundClientManager, proxy);
    }

    public static void writeValue772(ClientScreen cls_0228, ProxyManager.Proxy proxy, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, boolean flag) {
        cls_0228.lmb_botDetails_2(proxy, backgroundClientManager, bot, flag);
    }

    public static void writeValue773(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        lmb_botDetails_3(backgroundClientManager, bot);
    }

    public static void writeValue774(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botDetails_4(backgroundClientManager, bot);
    }

    public static void writeValue775(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botDetails_5(bot);
    }

    public static void writeValue776(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botDetails_6(bot);
    }

    public static void writeValue777(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botDetails_7(backgroundClientManager, bot);
    }

    public static void writeValue778(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager) {
        cls_0228.lmb_botList_1(backgroundClientManager);
    }

    public static void writeValue779(ClientScreen cls_0228, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botList_2(bot);
    }

    public static void writeValue780(ClientScreen cls_0228, BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot) {
        cls_0228.lmb_botList_3(backgroundClientManager, bot);
    }

    public static void writeValue781(ClientScreen cls_0228, AutoBuyManager.Entry entry) {
        cls_0228.lmb_buyList_2(entry);
    }

    public static void writeValue782(ClientScreen cls_0228, AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        cls_0228.lmb_buyList_3(entry, autoBuyManager);
    }

    public static void writeValue783(AutoBuyManager.Entry entry, AutoBuyManager autoBuyManager) {
        lmb_buyList_4(entry, autoBuyManager);
    }

    public static void writeValue784(AutoBuyManager autoBuyManager, AutoBuyManager.Server[] serverArr, int i) {
        lmb_buyList_5(autoBuyManager, serverArr, i);
    }

    public static void writeValue785(ClientScreen cls_0228, AutoBuyManager autoBuyManager) {
        cls_0228.lmb_buyList_6(autoBuyManager);
    }

    public static void writeValue786(ClientScreen cls_0228, String str) {
        cls_0228.lmb_ircChat_1(str);
    }

    public static void writeValue787(ClientScreen cls_0228) {
        cls_0228.process72();
    }

    public static void writeValue788(ClientScreen cls_0228) {
        cls_0228.process64();
    }

    public static void writeValue789(ClientScreen cls_0228) {
        cls_0228.lmb_ircChat_2();
    }

    public static void writeValue790() {
        lmb_ircChats_1();
    }

    public static void writeValue791(ClientScreen cls_0228, String str) {
        cls_0228.lmb_ircChats_2(str);
    }

    public static void writeValue792(ClientScreen cls_0228, String str) {
        cls_0228.lmb_ircChats_3(str);
    }

    public static void writeValue793(DirectMessageStore.Dialog dialog) {
        lmb_ircChats_4(dialog);
    }

    public static void writeValue794(ClientScreen cls_0228, int i, SoundCloudPlayer soundCloudPlayer) {
        cls_0228.lmb_musicSettings_1(i, soundCloudPlayer);
    }

    public static void writeValue795(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer) {
        cls_0228.lmb_musicSettings_2(soundCloudPlayer);
    }

    public static void writeValue796(HudSettings hudSettings) {
        lmb_musicSettings_3(hudSettings);
    }

    public static void writeValue797(ClickGuiSettings clickGuiSettings) {
        lmb_musicSettings_4(clickGuiSettings);
    }

    public static void writeValue798(ClickGuiSettings clickGuiSettings) {
        lmb_musicSettings_5(clickGuiSettings);
    }

    public static void writeValue799(SoundCloudWave soundCloudWave, SoundCloudPlayer soundCloudPlayer) {
        lmb_musicQueue_1(soundCloudWave, soundCloudPlayer);
    }

    public static void writeValue800(ClientScreen cls_0228, SoundCloudPlayer soundCloudPlayer) {
        cls_0228.lmb_musicQueue_2(soundCloudPlayer);
    }

    public static void writeValue801(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        lmb_musicQueue_3(soundCloudPlayer, list, i);
    }

    public static void writeValue802(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        lmb_musicQueue_4(soundCloudPlayer, list, i);
    }

    public static void writeValue803(ClientScreen cls_0228, SoundCloudPlayer.Result result) {
        cls_0228.lmb_musicPlayer_1(result);
    }

    public static void writeValue804(ClientScreen cls_0228, MediaPlaybackService mediaPlaybackService, float f, float f2) {
        cls_0228.lmb_musicPlayer_2(mediaPlaybackService, f, f2);
    }

    public static void writeValue805(MediaPlaybackService.Track track, MediaPlaybackService mediaPlaybackService) {
        lmb_musicPlayer_4(track, mediaPlaybackService);
    }

    public static void writeValue806(MediaPlaybackService mediaPlaybackService, float f, float f2, Float f3) {
        lmb_musicPlayer_3(mediaPlaybackService, f, f2, f3);
    }

    public static void writeValue807(ClientScreen cls_0228) {
        cls_0228.reset10();
    }

    public static void writeValue808(ClientScreen cls_0228) {
        cls_0228.lmb_musicConnect_1();
    }

    public static void writeValue809(CosmeticManager cosmeticManager) {
        lmb_cosmeticWorn_1(cosmeticManager);
    }

    public static void writeValue810(CosmeticManager cosmeticManager) {
        lmb_cosmeticWorn_2(cosmeticManager);
    }

    public static void writeValue811(CosmeticManager.Item item) {
        lmb_cosmeticGrid_1(item);
    }

    public static void writeValue812(CosmeticManager.Item item) {
        lmb_cosmeticGrid_2(item);
    }

    public static void writeValue813(ClientScreen cls_0228, int i) {
        cls_0228.lmb_cosmeticPreview_1(i);
    }

    public static void writeValue814(CosmeticManager cosmeticManager) {
        lmb_cosmeticPreview_2(cosmeticManager);
    }

    public static String readValue1108(ModContainer modContainer) {
        return lmb_configDetails_1(modContainer);
    }

    public static boolean readValue1109(String str, VeylanceApiClient.CloudConfig cloudConfig) {
        return lmb_configDetails_2(str, cloudConfig);
    }

    public static void writeValue815(ClientScreen cls_0228, String str, ConfigProfileStore configProfileStore, String str2) {
        cls_0228.lmb_configDetails_3(str, configProfileStore, str2);
    }

    public static void writeValue816(ClientScreen cls_0228, boolean flag, ConfigProfileStore configProfileStore, String str) {
        cls_0228.lmb_configDetails_4(flag, configProfileStore, str);
    }

    public static void writeValue817(ClientScreen cls_0228, String str) {
        cls_0228.lmb_configDetails_5(str);
    }

    public static void writeValue818(ClientScreen cls_0228) {
        cls_0228.process60();
    }

    public static boolean readValue1111(String str, VeylanceApiClient.CloudConfig cloudConfig) {
        return lmb_deleteCloud_1(str, cloudConfig);
    }

    public static void writeValue819(ClientScreen cls_0228, String str) {
        cls_0228.lmb_cloudList_3(str);
    }

    public static void writeValue820(ClientScreen cls_0228, ConfigProfileStore configProfileStore, String str) {
        cls_0228.lmb_configMenu_2(configProfileStore, str);
    }

    public static void writeValue821(ClientScreen cls_0228) {
        cls_0228.lmb_configLocal_2();
    }

    public static void writeValue822(ClientScreen cls_0228) {
        cls_0228.lmb_configLocal_3();
    }

    public static void writeValue823(ClientScreen cls_0228, List list, ConfigProfileStore configProfileStore) {
        cls_0228.lmb_configLocal_4(list, configProfileStore);
    }

    public static void writeValue824(ClientScreen cls_0228, ScriptRepository scriptRepository, ScriptRepository.Script script, boolean flag) {
        cls_0228.lmb_scriptEditor_1(scriptRepository, script, flag);
    }

    public static void writeValue825(ClientScreen cls_0228, ScriptRepository scriptRepository, ScriptRepository.Script script) {
        cls_0228.lmb_scriptEditor_2(scriptRepository, script);
    }

    public static void writeValue826(ClientScreen cls_0228) {
        cls_0228.lmb_scriptEditor_3();
    }

    public static void writeValue827(ClientScreen cls_0228, float f, float f2, float f3, int i) {
        cls_0228.lmb_scriptEditor_4(f, f2, f3, i);
    }

    public static void writeValue828(ClientScreen cls_0228, float f, float f2, int i, float f3, boolean flag, int[] ints, Float f4) {
        cls_0228.lmb_scriptEditor_5(f, f2, i, f3, flag, ints, f4);
    }

    public static void writeValue829(ClientScreen cls_0228, MacroManager macroManager, MacroManager.Macro macro) {
        cls_0228.lmb_macroList_1(macroManager, macro);
    }

    public static float readValue1112(ClientScreen cls_0228, MacroManager.Macro macro, float f, float f2, MacroManager.Macro macro2, MacroManager macroManager, float f3) {
        return cls_0228.lmb_macroList_2(macro, f, f2, macro2, macroManager, f3);
    }

    public static void writeValue830(ClientScreen cls_0228, MacroManager macroManager) {
        cls_0228.lmb_macroList_7(macroManager);
    }

    public static void writeValue831(ClientScreen cls_0228, MacroManager.Macro macro, MacroManager macroManager, float[] floats) {
        cls_0228.lmb_macroList_3(macro, macroManager, floats);
    }

    public static void writeValue832(ClientScreen cls_0228, MacroManager.Macro macro) {
        cls_0228.lmb_macroList_5(macro);
    }

    public static void writeValue833(ClientScreen cls_0228, MacroManager.Macro macro) {
        cls_0228.lmb_macroList_6(macro);
    }

    public static void writeValue834(MacroManager.Macro macro, MacroManager macroManager) {
        lmb_macroList_4(macro, macroManager);
    }

    public static void writeValue835(float[] floats, int i) {
        lmb_themeInterface_1(floats, i);
    }

    public static void writeValue836(ThemeManager themeManager) {
        lmb_themeInterface_2(themeManager);
    }

    public static void writeValue837(ThemeManager themeManager) {
        lmb_themeInterface_3(themeManager);
    }

    public static void writeValue838(ThemeManager themeManager) {
        lmb_themeInterface_4(themeManager);
    }

    public static void writeValue839(ClientScreen cls_0228) {
        cls_0228.lmb_themeInterface_5();
    }

    public static void writeValue840(ClientScreen cls_0228, ThemeManager themeManager, int i) {
        cls_0228.lmb_themeInterface_6(themeManager, i);
    }

    public static void writeValue841(ClientScreen cls_0228, ThemeManager themeManager) {
        cls_0228.lmb_themeInterface_7(themeManager);
    }

    public static void writeValue842(ThemeManager themeManager, int i) {
        lmb_themeColors_1(themeManager, i);
    }

    public static void writeValue843(ClientScreen cls_0228, ThemeManager themeManager, float f, float f2) {
        cls_0228.lmb_themeColors_2(themeManager, f, f2);
    }

    public static void writeValue844(ClientScreen cls_0228, int i, float f, float f2, ThemeManager themeManager) {
        cls_0228.lmb_themeColors_3(i, f, f2, themeManager);
    }

    public static void writeValue845(ThemeManager themeManager, Float f) {
        lmb_themeColors_4(themeManager, f);
    }

    public static void writeValue846(ThemeManager themeManager, Float f) {
        lmb_themeColors_5(themeManager, f);
    }

    public static void writeValue847(ThemeManager themeManager, Float f) {
        lmb_themeColors_6(themeManager, f);
    }

    public static void writeValue848(ThemeManager themeManager) {
        lmb_themeColors_7(themeManager);
    }

    public static void writeValue849(ThemeManager themeManager) {
        lmb_themeColors_8(themeManager);
    }

    public static void writeValue850(Consumer consumer, float f, float f2, Float f3) {
        lmb_figSlider_1(consumer, f, f2, f3);
    }

    public static void writeValue851(ThemeManager themeManager, int i) {
        lmb_themePresets_1(themeManager, i);
    }

    public static void writeValue852(ThemeManager themeManager, String[] strings) {
        lmb_themePresets_2(themeManager, strings);
    }

    public static void writeValue853(ThemeManager themeManager, int i) {
        lmb_themePresets_3(themeManager, i);
    }

    public static void writeValue854(ClientScreen cls_0228, ThemeManager themeManager) {
        cls_0228.lmb_themePresets_4(themeManager);
    }

    public static void writeValue855(ClientScreen cls_0228) {
        cls_0228.process62();
    }

    public static void writeValue856(Consumer consumer, float f, float f2, Float f3) {
        lmb_slider_1(consumer, f, f2, f3);
    }

    static {
        int[][] obj = new int[6][];
        int[] ints = new int[]{789517, 16777215};
        ((Object[])obj)[0] = ints;
        int[] ints2 = new int[]{16777215, 657931};
        ((Object[])obj)[1] = ints2;
        int[] ints3 = new int[]{5921378, 16777215};
        ((Object[])obj)[2] = ints3;
        int[] ints4 = new int[]{0, 16777215};
        ((Object[])obj)[3] = ints4;
        int[] ints5 = new int[]{1842207, 15000807};
        ((Object[])obj)[4] = ints5;
        int[] ints6 = new int[]{15921903, 1710618};
        ((Object[])obj)[5] = ints6;
        countArray12 = obj;
        int[][] ints7 = new int[6][];
        int[] ints8 = new int[]{987415, 1711398, 8686591};
        ((Object[])ints7)[0] = ints8;
        int[] ints9 = new int[]{15659253, 16777215, 4937192};
        ((Object[])ints7)[1] = ints9;
        int[] ints10 = new int[]{4869982, 7041411, 9212927};
        ((Object[])ints7)[2] = ints10;
        int[] ints11 = new int[]{0, 1184274, 8686591};
        ((Object[])ints7)[3] = ints11;
        int[] ints12 = new int[]{1842464, 2829361, 11843778};
        ((Object[])ints7)[4] = ints12;
        int[] ints13 = new int[]{15525336, 16447214, 12745530};
        ((Object[])ints7)[5] = ints13;
        countArray13 = ints7;
        int[] ints14 = new int[]{8686591, 6211826, 5030794, 15774804, 15029075, 15892162, 16777215};
        countArray14 = ints14;
        String[] strings = new String[]{"Все серверы", "FunTime", "HolyWorld", "ReallyWorld", "SpookyTime", "Другие"};
        labelArray31 = strings;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM");
        ZoneId zoneId = ZoneId.systemDefault();
        DateTimeFormatter dateTimeFormatter2 = dateTimeFormatter.withZone(zoneId);
        dateTimeFormatter1 = dateTimeFormatter2;
        DateTimeFormatter dateTimeFormatter3 = DateTimeFormatter.ofPattern("dd.MM · HH:mm");
        ZoneId zoneId2 = ZoneId.systemDefault();
        DateTimeFormatter dateTimeFormatter4 = dateTimeFormatter3.withZone(zoneId2);
        dateTimeFormatter5 = dateTimeFormatter4;
        Stream stream2 = CosmeticManager.entries41.stream();
        Function function = resolveFunction21();
        Stream stream3 = stream2.map(function);
        List list = stream3.distinct().toList();
        entries40 = list;
        Pattern pattern = Pattern.compile("NTX-[A-Z0-9]{4}-[A-Z0-9]{4}(?:-[A-Z0-9]{4})?");
        pattern1 = pattern;
    }
}

