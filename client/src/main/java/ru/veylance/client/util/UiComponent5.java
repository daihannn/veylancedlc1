package ru.veylance.client.util;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.cosmetic.ProceduralKnifeModels;
import ru.veylance.client.gui.UiDrawing;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class UiComponent5 {
    private static final Map table41;
    private static final List entries48;
    private static final Map table42;
    public static final String[][] labelArray34;

    private UiComponent5() {
    }

    public static float visualThemes(ClickGuiScreen clickGuiScreen, GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, float f4) {
        ThemeManager instance = ThemeManager.INSTANCE;
        List list = instance.themes();
        int i = Math.max(1, (int)((f3 + 10.0F) / 36.0F));
        int i2 = list.size() + 1;
        Map map = (Map)(table41.computeIfAbsent(str, ((Function)((_p0) -> UiComponent5.readValue534((String)_p0)))));
        boolean empty = map.isEmpty();
        HashSet set = new HashSet();
        HashMap map2 = new HashMap();

        for (int i3 = 0; i3 < i2; i3++) {
            float obj = i3 % i * 36.0F;
            float f5 = i3 / i * 36.0F;
            String str2;
            if (i3 == list.size()) {
                str2 = "+";
            } else {
                ThemeManager.Theme obj2 = (ThemeManager.Theme)list.get(i3);
                String str3 = obj2.name() + "#" + obj2.primary() + "#" + obj2.second();
                str2 = str3 + "#" + map2.merge(str3, 1, ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue())))));
            }

            set.add(str2);
            float[] floats = (float[])(map.computeIfAbsent(str2, makeFunction13(obj, f5, empty)));
            floats[0] = UiDrawing.approach(floats[0], obj, f4, 14.0F);
            floats[1] = UiDrawing.approach(floats[1], f5, f4, 14.0F);
            floats[2] = UiDrawing.approach(floats[2], 1.0F, f4, 12.0F);
            float f14 = UiDrawing.smooth(floats[2]);
            float f6 = f + floats[0];
            float f7 = f2 + floats[1];
            float f8 = clickGuiScreen.hover(str + ".vt." + str2, f6, f7, 26.0F, 26.0F, f4);
            float f9 = UiDrawing.guiShapeRenderer20.opacity();
            if (f14 < 0.999F) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(f6 + 13.0F, f7 + 13.0F).scale(f14).translate(-(f6 + 13.0F), -(f7 + 13.0F));
                UiDrawing.guiShapeRenderer20.draw41(f9 * f14);
            }

            try {
                if (i3 == list.size()) {
                    UiDrawing.guiShapeRenderer20.render191(graphics, f6, f7, 26.0F, 26.0F, 13.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.06F + 0.05F * f8));
                    UiDrawing.render37(graphics, "plus", f6 + 13.0F, f7 + 13.0F, 12.0F, UiDrawing.computeIndex43());
                    clickGuiScreen.clickable(f6, f7, 26.0F, 26.0F, makeRunnable93(clickGuiScreen, f6, f7, 26.0F, instance), null);
                    if (f8 > 0.6F) {
                        clickGuiScreen.tooltip("Своя тема визуалов", f6 + 13.0F, f7 - 4.0F);
                    }
                } else {
                    ThemeManager.Theme obj3 = (ThemeManager.Theme)list.get(i3);
                    boolean flag = i3 == instance.activeThemeIndex();
                    float f10 = clickGuiScreen.anim(str + ".vt.on." + str2, flag ? 1.0F : 0.0F, f4, 14.0F);
                    if (f10 > 0.01F) {
                        UiDrawing.guiShapeRenderer20.outline(graphics, f6 - 3.0F, f7 - 3.0F, 32.0F, 32.0F, 16.0F, UiDrawing.blendColor3(-1, 0.9F * f10), 2.0F);
                    }

                    float obj4 = 1.5F * f8 * (1.0F - f10);
                    dot(graphics, f6 - obj4, f7 - obj4, 26.0F + 2.0F * obj4, obj3);
                    boolean flag2 = !instance.isBuiltinTheme(obj3);
                    if (f8 > 0.6F) {
                        clickGuiScreen.tooltip(obj3.displayName() + (flag2 ? " · ПКМ — удалить" : ""), f6 + 13.0F, f7 - 4.0F);
                    }

                    float obj5 = floats[0];
                    float f11 = floats[1];
                    clickGuiScreen.clickable(
                        f6,
                        f7,
                        26.0F,
                        26.0F,
                        makeRunnable94(instance, obj3),
                        flag2 ? makeFlag2(instance, obj3, str, obj5, f11) : null
                    );
                }
            } finally {
                if (f14 < 0.999F) {
                    graphics.pose().popMatrix();
                    UiDrawing.guiShapeRenderer20.draw41(f9);
                }
            }
        }

        map.keySet().retainAll(set);
        Iterator it = entries48.iterator();

        while (it.hasNext()) {
            ClientSupportGhost obj6 = (ClientSupportGhost)it.next();
            if (obj6.key().equals(str)) {
                obj6.left()[0] = UiDrawing.approach(obj6.left()[0], 0.0F, f4, 12.0F);
                float f12 = UiDrawing.smooth(obj6.left()[0]);
                if (f12 < 0.02F) {
                    it.remove();
                } else {
                    float obj7 = 13.0F;
                    float f13 = UiDrawing.guiShapeRenderer20.opacity();
                    float f15 = f + obj6.x();
                    float f16 = f2 + obj6.y();
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(f15 + obj7, f16 + obj7).scale(0.4F + 0.6F * f12).translate(-(f15 + obj7), -(f16 + obj7));
                    UiDrawing.guiShapeRenderer20.draw41(f13 * f12);
                    dot(graphics, f15, f16, 26.0F, obj6.theme());
                    UiDrawing.guiShapeRenderer20.draw41(f13);
                    graphics.pose().popMatrix();
                }
            }
        }

        return (i2 + i - 1) / i * 36.0F - 10.0F;
    }

    private static void dot(GuiGraphicsExtractor graphics, float f, float f2, float f3, ThemeManager.Theme theme) {
        UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, f3, f3 / 2.0F, theme.primary());
        if ((theme.second() & 16777215) != (theme.primary() & 16777215)) {
            UiDrawing.guiShapeRenderer20.render189(graphics, f + f3 / 2.0F, f2 + f3 / 2.0F, f3 / 2.0F, 0.0F, 2, 0, 0.0F, theme.second(), false);
        }
    }

    public static void coverSwap(GuiGraphicsExtractor graphics, String str, Identifier id, float f, float f2, float f3, float f4) {
        Object[] obj = (Object[])(table42.computeIfAbsent(str, makeFunction14(id)));
        if (!Objects.equals(obj[0], id)) {
            obj[1] = obj[0];
            obj[0] = id;
            obj[2] = System.nanoTime();
        }

        float obj2 = Math.min(1.0F, (float)(System.nanoTime() - (Long)obj[2]) / 4.5E8F);
        float f5 = 1.0F - (1.0F - obj2) * (1.0F - obj2) * (1.0F - obj2);
        float f6 = UiDrawing.guiShapeRenderer20.opacity();
        if (f5 < 1.0F) {
            UiDrawing.guiShapeRenderer20.draw41(f6 * (1.0F - f5));
            render85(graphics, (Identifier)obj[1], f, f2, f3, f4, 1.0F);
        }

        UiDrawing.guiShapeRenderer20.draw41(f6 * f5);
        render85(graphics, id, f, f2, f3, f4, 1.08F - 0.08F * f5);
        UiDrawing.guiShapeRenderer20.draw41(f6);
    }

    private static void render85(GuiGraphicsExtractor graphics, Identifier id, float f, float f2, float f3, float f4, float f5) {
        if (id != null) {
            float obj = (1.0F - 1.0F / f5) / 2.0F;
            UiDrawing.guiShapeRenderer20.render190(graphics, id, f, f2, f3, f3, f4, obj, 1.0F - obj, obj, 1.0F - obj, -1, false);
        } else {
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, f3, f4, UiDrawing.computeIndex18());
            UiDrawing.render37(graphics, "music", f + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.24F, UiDrawing.mute());
        }
    }

    public static String ago(long l) {
        if (l <= 0L) {
            return "давно";
        } else {
            long obj = (System.currentTimeMillis() - l) / 60000L;
            if (obj < 1L) {
                return "только что";
            } else if (obj < 60L) {
                return obj + " мин назад";
            } else if (obj < 1440L) {
                return obj / 60L + " ч назад";
            } else {
                return obj < 2880L ? "вчера" : DateTimeFormatter.ofPattern("dd.MM.yy").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(l));
            }
        }
    }

    public static List wrap(String str, float f, float f2, int i) {
        ArrayList obj = new ArrayList();
        if (str != null && !str.isBlank()) {
            StringBuilder stringBuilder = new StringBuilder();

            for (String str2 : str.split(" ")) {
                String obj2 = stringBuilder.isEmpty() ? str2 : stringBuilder + " " + str2;
                if (UiDrawing.width(UiDrawing.face14, obj2, f2) > f && !stringBuilder.isEmpty()) {
                    obj.add(stringBuilder.toString());
                    stringBuilder = new StringBuilder(str2);
                } else {
                    stringBuilder = new StringBuilder(obj2);
                }
            }

            if (!stringBuilder.isEmpty()) {
                obj.add(stringBuilder.toString());
            }

            return obj.subList(0, Math.min(i, obj.size()));
        } else {
            return obj;
        }
    }

    public static List wrap(String str, float f, float f2) {
        return wrap(str, f, f2, 3);
    }

    public static void nextSkin() {
        List obj = ProceduralKnifeModels.SKINS;
        String str = CosmeticManager.INSTANCE.resolveLabel17();

        for (int i = 0; i < obj.size(); i++) {
            if (((ProceduralKnifeModels.Skin)obj.get(i)).id().equals(str)) {
                CosmeticManager.INSTANCE.process75(((ProceduralKnifeModels.Skin)obj.get((i + 1) % obj.size())).id());
                return;
            }
        }
    }

    private static Object[] lmb_coverSwap_0(Identifier id, String str) {
        return new Object[]{id, null, 0L};
    }

    private static void lmb_visualThemes_5(ThemeManager themeManager, ThemeManager.Theme theme, String str, float f, float f2) {
        if (themeManager.remove(theme)) {
            entries48.add(new ClientSupportGhost(str, theme, f, f2, new float[]{1.0F}));
        }
    }

    private static void lmb_visualThemes_4(ThemeManager themeManager, ThemeManager.Theme theme) {
        themeManager.selectTheme(theme);
    }

    private static void lmb_visualThemes_2(ClickGuiScreen clickGuiScreen, float f, float f2, float f3, ThemeManager themeManager) {
        clickGuiScreen.pickColor(UiDrawing.computeIndex16(), f - 100.0F, f2 + f3 + 6.0F, makeIntConsumer4(themeManager));
    }

    private static void lmb_visualThemes_3(ThemeManager themeManager, int i) {
        themeManager.addCustomTheme(i, RenderColors.mix(i, 16777215, 0.35F));
    }

    private static float[] lmb_visualThemes_1(float f, float f2, boolean flag, String str) {
        return new float[]{f, f2, flag ? 1.0F : 0.0F};
    }

    private static Map lmb_visualThemes_0(String str) {
        return new HashMap();
    }

    public static Function<String, float[]> makeFunction13(float f, float f2, boolean flag) {
        return (_p0) -> UiComponent5.readValue535(f, f2, flag, (String)_p0);
    }

    public static Runnable makeRunnable93(ClickGuiScreen clickGuiScreen, float f, float f2, float f3, ThemeManager themeManager) {
        return () -> { UiComponent5.writeValue396(clickGuiScreen, f, f2, f3, themeManager); };
    }

    public static Runnable makeRunnable94(ThemeManager themeManager, ThemeManager.Theme theme) {
        return () -> { UiComponent5.writeValue397(themeManager, theme); };
    }

    public static Runnable makeFlag2(ThemeManager themeManager, ThemeManager.Theme theme, String str, float f, float f2) {
        return () -> { UiComponent5.writeValue398(themeManager, theme, str, f, f2); };
    }

    public static Function<String, Object[]> makeFunction14(Identifier id) {
        return (_p0) -> UiComponent5.readValue536(id, (String)_p0);
    }

    public static IntConsumer makeIntConsumer4(ThemeManager themeManager) {
        return (_p0) -> { UiComponent5.writeValue399(themeManager, _p0); };
    }

    public static Map readValue534(String str) {
        return lmb_visualThemes_0(str);
    }

    public static float[] readValue535(float f, float f2, boolean flag, String str) {
        return lmb_visualThemes_1(f, f2, flag, str);
    }

    public static void writeValue396(ClickGuiScreen clickGuiScreen, float f, float f2, float f3, ThemeManager themeManager) {
        lmb_visualThemes_2(clickGuiScreen, f, f2, f3, themeManager);
    }

    public static void writeValue397(ThemeManager themeManager, ThemeManager.Theme theme) {
        lmb_visualThemes_4(themeManager, theme);
    }

    public static void writeValue398(ThemeManager themeManager, ThemeManager.Theme theme, String str, float f, float f2) {
        lmb_visualThemes_5(themeManager, theme, str, f, f2);
    }

    public static Object[] readValue536(Identifier id, String str) {
        return lmb_coverSwap_0(id, str);
    }

    public static void writeValue399(ThemeManager themeManager, int i) {
        lmb_visualThemes_3(themeManager, i);
    }

    static {
        HashMap obj = new HashMap();
        table41 = obj;
        ArrayList arrayList = new ArrayList();
        entries48 = arrayList;
        HashMap hashMap = new HashMap();
        table42 = hashMap;
        String[][] strings = new String[15][];
        String[] strings2 = new String[]{
            "Как создать с нуля",
            "1. Нажми «Создать» — появится script-N.lua с готовой шапкой и откроется в редакторе.",
            "2. Поменяй @name (имя файла) и @description, напиши код, сохрани (Ctrl+S).",
            "3. Скрипт сам появится в списке и в ClickGui → Misc как модуль — включай его там."
        };
        ((Object[])strings)[0] = strings2;
        String[] strings3 = new String[]{
            "Название модуля",
            "Строка «-- @module Имя» в шапке задаёт, как модуль называется в ClickGui (Misc), HUD и Keybinds.",
            "Без неё берётся имя файла без .lua/.js. Изменения подхватываются сами через пару секунд после сохранения."
        };
        ((Object[])strings)[1] = strings3;
        String[] strings4 = new String[]{
            "Настройки модуля",
            "Каждая строка «-- @setting» в шапке добавляет настройку модулю в ClickGui:",
            "-- @setting toggle id \"Название\" true            — переключатель (true/false по умолчанию)",
            "-- @setting slider id \"Название\" мин макс знач [ед.] — ползунок с целыми числами, ед. — подпись (необяз.)",
            "-- @setting mode id \"Название\" A|B|C A             — выбор из вариантов через |, затем вариант по умолчанию",
            "id — латиница/цифры/_, по нему значение сохраняется в конфиге; «Название» — то, что видно в GUI."
        };
        ((Object[])strings)[2] = strings4;
        String[] strings5 = new String[]{
            "Как устроен код",
            "Скрипт — обычный Lua-файл: шапка-комментарии, затем функции-события, которые клиент вызывает сам.",
            "Объявляй только нужные события; глобальные переменные живут, пока модуль включён (сбрасываются при выключении).",
            "Код выполняется в песочнице (без файлов, процессов и Java): .lua — движок LuaJ, .js — движок Rhino (ES6). API одинаковый."
        };
        ((Object[])strings)[3] = strings5;
        String[] strings6 = new String[]{
            "События (функции)",
            "function onEnable()          — модуль включили",
            "function onDisable()         — модуль выключили",
            "function onTick()            — каждый игровой тик, 20 раз в секунду (логика, таймеры)",
            "function onChat(message)     — пришло сообщение в чат; message — текст без цветов",
            "function onKey(key, pressed) — нажатие/отпускание клавиши (key — имя: \"R\", \"LShift\"…)",
            "function onRender2D(ctx)     — рисование поверх экрана (HUD), каждый кадр",
            "function onRender3D(ctx)     — рисование в мире (боксы, линии), каждый кадр"
        };
        ((Object[])strings)[4] = strings6;
        String[] strings7 = new String[]{
            "Настройки в коде",
            "settings.get(\"id\") — текущее значение настройки из шапки (@setting): true/false, число или строка варианта.",
            "Пример: if settings.get(\"notify\") then chat.print(\"готово\") end"
        };
        ((Object[])strings)[5] = strings7;
        String[] strings8 = new String[]{
            "Игрок и мир",
            "player.name(), player.health(), player.pos() → x, y, z, player.onGround(), player.sneaking()",
            "world.players() — список игроков рядом (у каждого name(), health(), distance())",
            "chat.send(\"текст\") — отправить в чат сервера, chat.print(\"текст\") — показать только себе",
            "client.fps(), client.ping(), client.time() — секунды с запуска; notify(\"Заголовок\", \"текст\") — уведомление Veylance"
        };
        ((Object[])strings)[6] = strings8;
        String[] strings9 = new String[]{
            "Визуалы 2D (onRender2D)",
            "ctx.width, ctx.height — размер экрана; координаты в пикселях от левого верхнего угла.",
            "ctx.rect(x, y, w, h, radius, color) — скруглённый прямоугольник; ctx.outline(x, y, w, h, radius, color, толщина)",
            "ctx.text(\"текст\", x, y, size, color) — текст шрифтом Veylance; ctx.textWidth(\"текст\", size) — ширина",
            "ctx.icon(\"heart\", x, y, size, color) — иконка из набора клиента; ctx.blur(x, y, w, h, radius) — стекло с блюром",
            "Цвет — 0xAARRGGBB (0xFF6DB7FF — акцент), или theme.accent() — цвет текущей темы."
        };
        ((Object[])strings)[7] = strings9;
        String[] strings10 = new String[]{
            "Визуалы 3D (onRender3D)",
            "ctx.box(игрок, color[, fill]) — рамка вокруг игрока из world.players(); fill=false — только рёбра",
            "ctx.blockBox(x, y, z, color) — вокруг блока; ctx.area(x1, y1, z1, x2, y2, z2, color) — произвольная область",
            "ctx.line(x1, y1, z1, x2, y2, z2, color) — линия в мире; ctx.tracer(игрок, color) — линия от прицела к игроку"
        };
        ((Object[])strings)[8] = strings10;
        String[] strings11 = new String[]{
            "JavaScript (.js)",
            "Те же события и объекты: function onTick() {…}, settings.get('id'), chat.send('gg'), ctx.rect(…).",
            "Отличия от Lua: player.pos() возвращает массив [x, y, z] (есть и player.x()/y()/z()), строки склеиваются через +.",
            "Пример: function onRender3D(ctx) { for (const p of world.players()) if (p.distance() < 10) ctx.box(p, 0xFF6DB7FF) }"
        };
        ((Object[])strings)[9] = strings11;
        String[] strings12 = new String[]{
            "Советы",
            "Тяжёлое (поиск игроков, подсчёты) делай в onTick и сохраняй в переменные, а в onRender только рисуй.",
            "Для задержек считай тики: local t = 0  →  в onTick: t = t + 1; if t >= 20 then … t = 0 end (это 1 секунда).",
            "Ошибки и print() попадают в «Лог» под кодом. Сохраняй Ctrl+S — модуль подхватит изменения сам."
        };
        ((Object[])strings)[10] = strings12;
        String[] strings13 = new String[]{
            "Где лежат скрипты",
            "Папка config/veylance-scripts (кнопка «Папка»). Поддерживаются файлы .lua и .js.",
            "«Загрузить» сохраняет скрипт из буфера обмена; имя берётся из строки «-- @name».",
            ""
        };
        ((Object[])strings)[11] = strings13;
        String[] strings14 = new String[]{
            "Шапка скрипта",
            "Первые строки-комментарии описывают скрипт и показываются в списке:",
            "@name — имя файла, @version — версия, @author — автор, @description — описание.",
            ""
        };
        ((Object[])strings)[12] = strings14;
        String[] strings15 = new String[]{
            "Включение",
            "Тумблер в списке включает скрипт, «Перезагрузить» перечитывает файл с диска.",
            "«Удалить» убирает файл (копия остаётся рядом с расширением .deleted).",
            ""
        };
        ((Object[])strings)[13] = strings15;
        String[] strings16 = new String[]{
            "Выполнение",
            "Скрипт запускается при включении модуля и останавливается при выключении; Ctrl+S перезапускает его.",
            "Ошибки и print() видны в «Логе». После 5 ошибок подряд скрипт останавливается и модуль выключается.",
            "Слишком долгий код (например бесконечный цикл) обрывается с ошибкой, игра не зависает."
        };
        ((Object[])strings)[14] = strings16;
        labelArray34 = strings;
    }
}
