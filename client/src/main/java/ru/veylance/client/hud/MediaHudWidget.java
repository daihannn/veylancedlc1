package ru.veylance.client.hud;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.LyricsService;
import ru.veylance.client.util.MediaPlaybackService;
import ru.veylance.client.util.OtherProcessAudioMeter;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.util.UiSounds;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLMouse;

public final class MediaHudWidget implements HudWidget {
    private static final GuiShapeRenderer guiShapeRenderer26;
    private static final float ratio954 = 368.0F;
    private static final float ratio955 = 48.0F;
    private static final float ratio956 = 8.0F;
    private static final float ratio957 = 67.0F;
    private static final float ratio958 = 50.0F;
    private static final float ratio959 = 218.0F;
    private static final float ratio960 = 24.0F;
    private static final float ratio961 = 34.0F;
    private static final MediaPlaybackService.Track track1;
    private static final List entries67;
    private final float[] ratioArray62 = new float[3];
    private final float[] ratioArray63 = new float[3];
    private final MediaHudWidget.Marquee marquee = new MediaHudWidget.Marquee();
    private final MediaHudWidget.Marquee marquee2 = new MediaHudWidget.Marquee();
    private final MediaHudWidget.Marquee marquee3 = new MediaHudWidget.Marquee();
    private float ratio962;
    private float ratio963;
    private float ratio964;
    private float ratio965;
    private float ratio966;
    private float ratio967;
    private float ratio968;
    private float ratio969 = 1.0F;
    private int count410 = -1;
    private String label301 = "";
    private float ratio970;
    private float ratio971;
    private float ratio972;
    private float ratio973;
    private float ratio974;
    private long stamp127;
    private String label304 = "";
    private String label305 = "";
    private String label306 = "";
    private float ratio975 = -1.0F;
    private float ratio976 = -1.0F;
    private float ratio977 = 77.0F;
    private float ratio978 = 132.0F;
    private float ratio979 = -1.0F;
    private float ratio980 = -1.0F;
    private float ratio981 = -1.0F;
    private float ratio982;
    private final float[] ratioArray64 = new float[4];
    private float ratio983 = 0.2F;
    private float ratio984;

    private static MediaPlaybackService.Track resolveTrack() {
        MediaPlaybackService.Track obj = MediaPlaybackService.INSTANCE.track();
        return obj != null ? obj : track1;
    }

    private static List resolveList20(MediaPlaybackService.Track track) {
        return track == track1 ? entries67 : LyricsService.INSTANCE.lines(track);
    }

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.MEDIA;
    }

    @Override
    public float width(Minecraft mc) {
        return 264.8F;
    }

    @Override
    public float height(Minecraft mc) {
        return 36F;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return MediaPlaybackService.INSTANCE.track() != null;
    }

    private float compute129() {
        return 34.0F;
    }

    private void process138(float f) {
        float obj = OtherProcessAudioMeter.INSTANCE.peak();
        if (!Float.isNaN(obj)) {
            this.ratio983 = Math.max(obj, this.ratio983 - f * 0.25F * this.ratio983);
            this.ratio983 = Math.max(0.04F, this.ratio983);
            this.ratio984 = this.ratio984 + (obj - this.ratio984) * Math.min(1.0F, f * 6.0F);
            float[] floats2 = new float[]{16.0F, 12.0F, 14.0F, 10.0F};
            float[] floats = new float[]{1.0F, 0.85F, 0.95F, 0.75F};
            double d = System.nanoTime() / 1.0E9;

            for (int i2 = 0; i2 < 4; i2++) {
                float obj3 = Math.max(0.0F, obj - this.ratio984 * 0.85F) / this.ratio983;
                float f2 = obj / this.ratio983;
                float f3 = 0.82F + 0.18F * (float)Math.sin(d * (7.3 + i2 * 2.9) + i2 * 1.7);
                float f4 = (float)Math.pow(Math.min(1.0F, (0.55F * f2 + 0.9F * obj3) * floats[i2] * f3), 1.2);
                if (f4 > this.ratioArray64[i2]) {
                    this.ratioArray64[i2] = this.ratioArray64[i2] + (f4 - this.ratioArray64[i2]) * Math.min(1.0F, f * 60.0F);
                } else {
                    this.ratioArray64[i2] = this.ratioArray64[i2] + (f4 - this.ratioArray64[i2]) * Math.min(1.0F, f * floats2[i2]);
                }
            }
        } else {
            double obj2 = System.nanoTime() / 1.0E9;

            for (int i = 0; i < 4; i++) {
                this.ratioArray64[i] = (float)(0.35 + 0.65 * Math.abs(Math.sin(obj2 * (3.1 + i * 0.7) + i * 1.3)));
            }
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        this.process138(deltaSeconds);
        MediaPlaybackService.Track track2 = resolveTrack();
        if (!track2.key().equals(this.label304)) {
            if (!this.label304.isEmpty()) {
                int obj = this.label304.indexOf(0);
                this.label305 = this.label304.substring(0, obj);
                this.label306 = this.label304.substring(obj + 1);
                this.ratio969 = 0.0F;
            }

            this.label304 = track2.key();
            this.count410 = -1;
            this.ratio966 = 0.0F;
        }

        this.ratio969 = HudDrawing.approach(this.ratio969, 1.0F, deltaSeconds, 7.0F);
        float f7 = track2.duration() > 0L ? (float)track2.positionNow() / (float)track2.duration() : 0.0F;
        if (this.ratio982 > 0.0F) {
            this.ratio982 -= deltaSeconds;
            if (!(Math.abs(f7 - this.ratio981) < 0.02F) && !(this.ratio982 <= 0.0F)) {
                f7 = this.ratio981;
            } else {
                this.ratio982 = 0.0F;
            }
        }

        this.ratio963 = HudDrawing.approach(this.ratio963, f7, deltaSeconds, Math.abs(f7 - this.ratio963) > 0.2F ? 18.0F : 12.0F);
        this.ratio967 = HudDrawing.approach(this.ratio967, track2.playing() ? 1.0F : 0.0F, deltaSeconds, 14.0F);
        this.ratio966 = HudDrawing.approach(this.ratio966, track2 != track1 && MediaPlaybackService.INSTANCE.cover() != null ? 1.0F : 0.0F, deltaSeconds, 8.0F);
        List list = resolveList20(track2);
        this.ratio965 = HudDrawing.approach(this.ratio965, list.isEmpty() ? 0.0F : 1.0F, deltaSeconds, 8.0F);
        int i = computeIndex80(list, track2.positionNow());
        if (i != this.count410) {
            this.ratio973 = i == this.count410 + 1 ? this.ratio971 : 0.0F;
            this.ratio971 = 0.0F;
            this.ratio972 = this.count410 >= 0 && i == this.count410 + 1 ? Math.min(1.5F, this.ratio964 + 1.0F) : 0.0F;
            this.stamp127 = System.nanoTime();
            this.count410 = i;
            this.ratio970 = 0.0F;
        }

        float obj2 = Math.min(1.0F, (float)(System.nanoTime() - this.stamp127) / 5.5E8F);
        obj2 = obj2 < 0.5F ? 4.0F * obj2 * obj2 * obj2 : 1.0F - (float)Math.pow(-2.0F * obj2 + 2.0F, 3.0) / 2.0F;
        this.ratio964 = this.ratio972 * (1.0F - obj2);
        String str = track2.artist().isBlank() ? "" : "· " + track2.artist();
        float f = Math.min(110.0F, WidgetDrawing.width(WidgetDrawing.face26, str, 11.0F));
        this.marquee.update(track2.title(), WidgetDrawing.face24, 12.0F, 218.0F - (f > 0.0F ? f + 6.0F : 0.0F), deltaSeconds);
        this.marquee2.update(str, WidgetDrawing.face26, 11.0F, f, deltaSeconds);
        String str2 = this.count410 >= 0 && this.count410 < list.size() ? ((LyricsService.Line)list.get(this.count410)).text() : "";
        this.label301 = str2;
        float f2 = WidgetDrawing.width(WidgetDrawing.face24, str2, 14.5F);
        float f3 = Math.max(0.0F, f2 - 336.0F);
        if (f3 > 0.0F && this.count410 >= 0 && this.count410 < list.size()) {
            long obj3 = ((LyricsService.Line)list.get(this.count410)).time();
            long l = this.count410 + 1 < list.size() ? ((LyricsService.Line)list.get(this.count410 + 1)).time() : obj3 + 4000L;
            float f5 = Math.max(0.0F, Math.min(1.0F, (float)(track2.positionNow() - obj3) / (float)Math.max(1L, l - obj3)));
            this.ratio970 = Math.max(0.0F, Math.min(f3, f2 * f5 - 235.2F));
        } else {
            this.ratio970 = 0.0F;
        }

        this.ratio971 = HudDrawing.approach(this.ratio971, this.ratio970, deltaSeconds, 8.0F);
        String str4 = this.count410 - 1 >= 0 && this.count410 - 1 < list.size() ? ((LyricsService.Line)list.get(this.count410 - 1)).text() : "";
        String str3 = this.count410 + 1 >= 0 && this.count410 + 1 < list.size() ? ((LyricsService.Line)list.get(this.count410 + 1)).text() : "";
        float f8 = Math.max(
            WidgetDrawing.width(WidgetDrawing.face24, str2, 14.5F),
            Math.max(WidgetDrawing.width(WidgetDrawing.face26, str4, 11.5F), WidgetDrawing.width(WidgetDrawing.face26, str3, 11.5F))
        );
        float f4 = Math.max(200.0F, Math.min(368.0F, f8 + 32.0F));
        this.ratio974 = this.ratio974 <= 0.0F ? f4 : HudDrawing.approach(this.ratio974, f4, deltaSeconds, 9.0F);
        boolean flag = minecraft.gui.screen() instanceof ChatScreen;
        if (flag) {
            float obj4 = HudRenderer.scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            double guiScale = minecraft.getWindow().getGuiScale();
            float f6 = 1.0F * HudRenderer.INSTANCE.scaleOf(this.id());
            this.ratio975 = (float)(minecraft.mouseHandler.xpos() / guiScale / obj4 - HudRenderer.INSTANCE.widgetX(this.id())) / f6;
            this.ratio976 = (float)(minecraft.mouseHandler.ypos() / guiScale / obj4 - HudRenderer.INSTANCE.widgetY(this.id())) / f6;
        } else {
            this.ratio975 = this.ratio976 = -1.0F;
        }

        for (int i2 = 0; i2 < 3; i2++) {
            this.ratioArray62[i2] = HudDrawing.approach(this.ratioArray62[i2], flag && this.hit(i2, this.ratio975, this.ratio976) ? 1.0F : 0.0F, deltaSeconds, 16.0F);
            this.ratioArray63[i2] = HudDrawing.approach(this.ratioArray63[i2], 0.0F, deltaSeconds, 9.0F);
        }

        if (this.ratio980 >= 0.0F) {
            if (flag && (SDLMouse.nSDL_GetMouseState(0L, 0L) & SDLMouse.SDL_BUTTON_LMASK) != 0) {
                this.ratio980 = this.compute132(this.ratio975);
            } else {
                MediaPlaybackService.Track obj5 = MediaPlaybackService.INSTANCE.track();
                if (flag && obj5 != null && obj5.duration() > 0L) {
                    MediaPlaybackService.INSTANCE.seek(Math.round((double)obj5.duration() * this.ratio980));
                    this.ratio963 = this.ratio979 >= 0.0F ? this.ratio979 : this.ratio980;
                    this.ratio981 = this.ratio980;
                    this.ratio982 = 1.5F;
                }

                this.ratio980 = -1.0F;
            }
        }

        boolean obj6 = flag && this.check64(this.ratio975, this.ratio976);
        this.ratio968 = HudDrawing.approach(this.ratio968, !obj6 && !(this.ratio980 >= 0.0F) ? 0.0F : 1.0F, deltaSeconds, 12.0F);
        this.ratio962 = HudDrawing.approach(this.ratio962, this.ratio980 >= 0.0F ? 1.0F : 0.0F, deltaSeconds, 14.0F);
        float f9 = this.ratio980 >= 0.0F ? this.ratio980 : (obj6 ? this.compute132(this.ratio975) : -1.0F);
        if (f9 >= 0.0F) {
            this.ratio979 = this.ratio979 < 0.0F ? f9 : HudDrawing.approach(this.ratio979, f9, deltaSeconds, this.ratio980 >= 0.0F ? 22.0F : 18.0F);
        }
    }

    private static float compute130(int i) {
        return 180F+i*21.5F;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        MediaPlaybackService.Track track=resolveTrack();
        FigmaHudSkin.panel(graphics,"437",x,y,264.8F,36);
        Identifier cover=track==track1?null:MediaPlaybackService.INSTANCE.cover();
        if(cover!=null)guiShapeRenderer26.render190(graphics,cover,x+10,y+8,20,20,5,0,1,0,1,-1,false);
        else WidgetDrawing.drawCenteredIcon(graphics,"music",x+20,y+18,12,FigmaHudSkin.ACCENT);
        String title=FigmaHudSkin.fit(track.title(),12,88);
        float tw=FigmaHudSkin.text(graphics,title,x+40,y+18,12,FigmaHudSkin.TEXT);
        FigmaHudSkin.text(graphics,FigmaHudSkin.fit(track.artist(),10.5F,Math.max(0,157-40-tw-4)),x+44+tw,y+18.5F,10.5F,FigmaHudSkin.MUTED);
        FigmaHudSkin.centered(graphics,"437/imgIconPrev",x+180,y+18);
        if(track.playing())FigmaHudSkin.centered(graphics,"437/imgIconPause",x+201.5F,y+18);
        else WidgetDrawing.drawCenteredIcon(graphics,"play",x+201.5F,y+18,9,FigmaHudSkin.MUTED);
        FigmaHudSkin.centered(graphics,"437/imgIconNext",x+223,y+18);
        FigmaHudSkin.ring(graphics,x+246,y+18,this.ratio963,FigmaHudSkin.ACCENT);
    }

    private void control(GuiGraphicsExtractor graphics, int i, float f, float f2, String str, float f3, float f4, float f5) {
        if (!(f4 <= 0.01F)) {
            float obj = this.ratioArray62[i];
            float f6 = this.ratioArray63[i];
            float f7 = f3 * (0.85F + 0.15F * f4);
            float f8 = f + compute130(i);
            if ((obj > 0.01F || f6 > 0.01F) && f4 > 0.5F) {
                guiShapeRenderer26.render191(graphics, f8 - 10.0F, f2 - 10.0F, 20.0F, 20.0F, 6.0F, WidgetDrawing.white(0.08F * obj + 0.06F * f6));
            }

            guiShapeRenderer26.draw41(f5 * f4);
            WidgetDrawing.drawCenteredIcon(graphics, str, f8, f2, f7, UiDrawing.mix(WidgetDrawing.textArgb(), WidgetDrawing.accent(), obj));
            guiShapeRenderer26.draw41(f5);
        }
    }

    private void lyrics(GuiGraphicsExtractor graphics, float f, float f2, MediaPlaybackService.Track track, float f3) {
        List obj = resolveList20(track);
        if (!obj.isEmpty()) {
            float obj2 = this.ratio974 > 0.0F ? this.ratio974 : 200.0F;
            float f4 = f + (368.0F - obj2) / 2.0F;
            float f5 = obj2 - 32.0F;
            guiShapeRenderer26.draw41(f3 * this.ratio965);
            guiShapeRenderer26.render191(graphics, f4, f2, obj2, 67.0F, 10.0F, WidgetDrawing.blendColor12());
            guiShapeRenderer26.render184(graphics, f4 + 6.0F, f2 + 2.0F, obj2 - 12.0F, 63.0F);
            float f6 = f2 + 33.5F;
            int i = WidgetDrawing.white(WidgetDrawing.compute125());

            for (int i2 = -2; i2 <= 2; i2++) {
                int obj3 = this.count410 + i2;
                if (obj3 >= 0 && obj3 < obj.size()) {
                    float obj4 = i2 + this.ratio964;
                    float f7 = Math.max(0.0F, 1.0F - Math.abs(obj4));
                    float f8 = Math.max(0.0F, Math.min(1.0F, 1.7F - Math.abs(obj4)));
                    float f9 = f6 + obj4 * 20.0F;
                    float f10 = 11.5F + 3.0F * f7;
                    String str = ((LyricsService.Line)obj.get(obj3)).text();
                    float f11;
                    if (obj3 < this.count410) {
                        f11 = 1.0F;
                    } else if (obj3 > this.count410) {
                        f11 = 0.0F;
                    } else {
                        long obj5 = ((LyricsService.Line)obj.get(obj3)).time();
                        long l = obj3 + 1 < obj.size() ? ((LyricsService.Line)obj.get(obj3 + 1)).time() : obj5 + 4000L;
                        f11 = Math.max(0.0F, Math.min(1.0F, (float)(track.positionNow() - obj5) / (float)Math.max(1L, l - obj5)));
                    }

                    int obj9 = UiDrawing.mix(i, WidgetDrawing.textArgb(), f7);
                    int i3 = UiDrawing.mix(i, WidgetDrawing.dim(), f7);
                    float f14 = obj3 == this.count410 ? this.ratio971 : (obj3 == this.count410 - 1 ? this.ratio973 : 0.0F);

                    for (int i4 = 0; i4 < 2; i4++) {
                        FontRenderer.Face obj6 = i4 == 0 ? WidgetDrawing.face26 : WidgetDrawing.face24;
                        float f12 = i4 == 0 ? 1.0F - f7 : f7;
                        if (!(f12 < 0.01F)) {
                            float obj7 = WidgetDrawing.width(obj6, str, f10);
                            float f13 = obj7 <= f5 ? f4 + (obj2 - obj7) / 2.0F : f4 + 16.0F - Math.min(f14, obj7 - f5);
                            guiShapeRenderer26.draw41(f3 * this.ratio965 * f8 * f12);
                            if (f11 < 0.999F) {
                                WidgetDrawing.text(graphics, obj6, str, f13, f9, f10, i3);
                            }

                            if (f11 > 0.001F) {
                                ScreenRectangle obj8 = guiShapeRenderer26.resolveScreenRectangle2();
                                guiShapeRenderer26.render185(graphics, f13 - 1.0F, f9 - f10, obj7 * f11 + 1.0F, f10 * 2.0F);
                                WidgetDrawing.text(graphics, obj6, str, f13, f9, f10, obj9);
                                guiShapeRenderer26.draw40(obj8);
                            }
                        }
                    }
                }
            }

            guiShapeRenderer26.draw37();
            guiShapeRenderer26.draw41(f3);
        }
    }

    private boolean hit(int i, float f, float f2) {
        float cx=compute130(i); return f>=cx-9 && f<cx+9 && f2>=8 && f2<28;
    }

    private float compute132(float f) {
        return Math.max(0.0F, Math.min(1.0F, (f - this.ratio977) / Math.max(1.0F, this.ratio978)));
    }

    private boolean check64(float f, float f2) {
        return false;
    }

    public boolean click(float f, float f2) {
        MediaPlaybackService.Track obj = MediaPlaybackService.INSTANCE.track();
        if (obj == null) {
            return false;
        }

        if (this.check64(f, f2) && obj.duration() > 0L) {
            this.ratio980 = this.compute132(f);
            return true;
        }

        for (int i = 0; i < 3; i++) {
            if (this.hit(i, f, f2)) {
                switch (i) {
                    case 0:
                        MediaPlaybackService.INSTANCE.previous();
                        break;
                    case 1:
                        MediaPlaybackService.INSTANCE.toggle();
                        break;
                    default:
                        MediaPlaybackService.INSTANCE.next();
                }

                this.ratioArray63[i] = 1.0F;
                UiSounds.play(UiSounds.Sound.MODULE_ON);
                return true;
            }
        }

        return false;
    }

    private static int computeIndex80(List list, long l) {
        int obj = -1;
        int i = 0;

        while (i < list.size() && ((LyricsService.Line)list.get(i)).time() <= l + 150L) {
            obj = i++;
        }

        return Math.max(0, obj);
    }

    private static String time(long l) {
        long obj = Math.max(0L, l / 1000L);
        return obj / 60L + ":" + String.format("%02d", obj % 60L);
    }

    private static float compute131(float f) {
        float obj = Math.max(0.0F, Math.min(1.0F, f));
        return 1.0F - (1.0F - obj) * (1.0F - obj) * (1.0F - obj);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer26 = instance;
        MediaPlaybackService.Track track = new MediaPlaybackService.Track("Название трека", "Исполнитель", "", false, 74000L, 184000L, 0L);
        track1 = track;
        LyricsService.Line line = new LyricsService.Line(60000L, "Текущая строка песни");
        LyricsService.Line line2 = new LyricsService.Line(80000L, "Следующая строка");
        LyricsService.Line line3 = new LyricsService.Line(100000L, "♪");
        List list = List.of(line, line2, line3);
        entries67 = list;
    }

    public static final class Marquee {
        private static final float ratio943 = 0.7F;
        private static final float ratio944 = 0.45F;
        private static final float ratio945 = 1.1F;
        public float ratio946;
        private String label300 = "";
        private float ratio947;
        private float ratio948;
        private float ratio949;
        private float ratio950;
        private float ratio951;
        private float ratio952;
        private float ratio953;
        private final List entries66 = new ArrayList();
        private int count409;
        private boolean enabled145;

        public void update(String str, FontRenderer.Face face, float f, float f2, float f3) {
            if (!str.equals(this.label300) || f != this.ratio947 || f2 != this.ratio948) {
                this.label300 = str;
                this.ratio947 = f;
                this.ratio948 = f2;
                this.ratio946 = this.ratio950 = this.ratio951 = 0.0F;
                this.ratio952 = this.ratio953 = 0.0F;
                this.ratio949 = 0.7F;
                this.count409 = 0;
                this.enabled145 = false;
                this.entries66.clear();
                float f4 = WidgetDrawing.width(face, str, f) - f2;
                if (f4 > 0.0F) {
                    this.entries66.add(0.0F);

                    for (int i = 1; i < str.length(); i++) {
                        if (str.charAt(i - 1) == ' ' && str.charAt(i) != ' ') {
                            float obj = WidgetDrawing.width(face, str.substring(0, i), f);
                            if (obj >= f4) {
                                break;
                            }

                            if (obj - (Float)this.entries66.getLast() > 6.0F) {
                                this.entries66.add(obj);
                            }
                        }
                    }

                    this.entries66.add(f4);
                }
            }

            if (this.entries66.isEmpty()) {
                this.ratio946 = 0.0F;
            } else if (this.ratio952 < this.ratio953) {
                this.ratio952 = Math.min(this.ratio953, this.ratio952 + f3);
                float f5 = this.ratio952 / this.ratio953;
                float f7 = f5 < 0.5F ? 4.0F * f5 * f5 * f5 : 1.0F - (float)Math.pow(-2.0F * f5 + 2.0F, 3.0) / 2.0F;
                this.ratio946 = this.ratio950 + (this.ratio951 - this.ratio950) * f7;
            } else {
                this.ratio946 = this.ratio951;
                this.ratio949 -= f3;
                if (!(this.ratio949 > 0.0F)) {
                    int obj2 = this.count409 == this.entries66.size() - 1 ? 0 : this.count409 + 1;
                    this.enabled145 = obj2 == 0;
                    this.ratio950 = this.ratio946;
                    this.ratio951 = (Float)this.entries66.get(obj2);
                    this.count409 = obj2;
                    float f6 = Math.abs(this.ratio951 - this.ratio950);
                    this.ratio953 = this.enabled145 ? Math.min(1.4F, 0.5F + f6 / 160.0F) : Math.min(0.7F, 0.28F + f6 / 220.0F);
                    this.ratio952 = 0.0F;
                    this.ratio949 = this.enabled145 ? 0.7F : (obj2 == this.entries66.size() - 1 ? 1.1F : 0.45F);
                }
            }
        }
    }
}
