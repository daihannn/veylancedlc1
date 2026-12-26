package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.module.misc.NameProtectModule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;

public final class UiComponent11 {
    private UiComponent11() {
    }

    public static ClientSupportLine of(Component component, int i, float f) {
        if (component == null) {
            return ClientSupportLine.EMPTY;
        }

        ArrayList obj = new ArrayList();
        component.visit(makeStyledContentConsumer4(obj, i, f), Style.EMPTY);
        return invoke12(obj, f);
    }

    public static ClientSupportLine plain(String str, int i, float f) {
        ArrayList obj = new ArrayList();
        process367(obj, str, Style.EMPTY, i, f);
        return invoke12(obj, f);
    }

    public static ClientSupportLine[] around(ClientSupportLine line, String str, float f) {
        int obj = formatText16(line).toLowerCase(Locale.ROOT).lastIndexOf(str.toLowerCase(Locale.ROOT));
        if (obj < 0) {
            return new ClientSupportLine[]{ClientSupportLine.EMPTY, ClientSupportLine.EMPTY};
        }

        int obj2 = obj + str.length();
        int i = 0;
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();

        for (ClientSupportSegment segment : line.segments()) {
            int obj3 = i + segment.text().length();
            if (i < obj) {
                list.add(resolveSegment2(segment, 0, Math.min(obj3, obj) - i, f));
            }

            if (obj3 > obj2) {
                list2.add(resolveSegment2(segment, Math.max(i, obj2) - i, segment.text().length(), f));
            }

            i = obj3;
        }

        return new ClientSupportLine[]{protect(invoke12(list, f), f), protect(invoke12(list2, f), f)};
    }

    public static ClientSupportLine protect(ClientSupportLine line, float f) {
        if (!line.isEmpty() && NameProtectModule.active()) {
            MutableComponent obj = Component.empty();

            for (ClientSupportSegment segment : line.segments()) {
                Style obj2 = segment.style().withColor(TextColor.fromRgb(segment.color() & 16777215));
                obj.append(Component.literal(segment.text()).setStyle(obj2));
            }

            Component obj3 = NameProtectModule.resolveComponent3(obj);
            return obj3 == obj ? line : of(obj3, -1, f);
        } else {
            return line;
        }
    }

    public static float draw(GuiGraphicsExtractor graphics, ClientSupportLine line, float f, float f2, float f3) {
        float obj = f;

        for (ClientSupportSegment segment : line.segments()) {
            if (segment.vanilla()) {
                render179(graphics, segment, obj, f2, f3);
            } else {
                GuiShapeRenderer.INSTANCE.text(graphics, HudDrawing.face22, segment.text(), obj, f2, f3, segment.color());
            }

            obj += segment.width();
        }

        return obj - f;
    }

    private static void render179(GuiGraphicsExtractor graphics, ClientSupportSegment segment, float f, float f2, float f3) {
        int obj = Math.round(GuiShapeRenderer.INSTANCE.opacity() * (segment.color() >>> 24));
        if (obj > 3) {
            float obj2 = compute243(f3);
            float f4 = f2 + FontRenderer.INSTANCE.ascender(HudDrawing.face22, f3) - 7.0F * obj2 - 0.35F * obj2;
            int i = segment.color() & 16777215;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f, f4);
            graphics.pose().scale(obj2, obj2);
            graphics.text(
                Minecraft.getInstance().font,
                Component.literal(segment.text()).setStyle(segment.style().withColor(TextColor.fromRgb(i))),
                0,
                0,
                obj << 24 | i,
                false
            );
            graphics.pose().popMatrix();
        }
    }

    private static void process367(List list, String str, Style style, int i, float f) {
        int obj = style.getColor() == null ? i : 0xFF000000 | style.getColor().getValue();
        int i2 = obj;
        StringBuilder stringBuilder = new StringBuilder();

        for (int i3 = 0; i3 < str.length(); i3++) {
            char obj2 = str.charAt(i3);
            if (obj2 == 167 && i3 + 1 < str.length()) {
                char obj3 = Character.toLowerCase(str.charAt(i3 + 1));
                int i4 = obj3 == 'x' ? computeIndex164(str, i3) : -1;
                if (i4 >= 0) {
                    apply27(list, stringBuilder, i2, style, f);
                    i2 = 0xFF000000 | i4;
                    i3 += 13;
                    continue;
                }

                ChatFormatting byCode = ChatFormatting.getByCode(obj3);
                if (byCode != null) {
                    apply27(list, stringBuilder, i2, style, f);
                    if (byCode == ChatFormatting.RESET) {
                        i2 = obj;
                    } else {
                        TextColor obj4 = TextColor.fromLegacyFormat(byCode);
                        if (obj4 != null) {
                            i2 = 0xFF000000 | obj4.getValue();
                        }
                    }

                    i3++;
                    continue;
                }
            }

            stringBuilder.append(obj2);
        }

        apply27(list, stringBuilder, i2, style, f);
    }

    private static int computeIndex164(String str, int i) {
        if (i + 13 >= str.length()) {
            return -1;
        }

        int obj = 0;

        for (int i2 = 0; i2 < 6; i2++) {
            int obj2 = i + 2 + i2 * 2;
            if (str.charAt(obj2) != 167) {
                return -1;
            }

            int obj3 = Character.digit(str.charAt(obj2 + 1), 16);
            if (obj3 < 0) {
                return -1;
            }

            obj = obj << 4 | obj3;
        }

        return obj;
    }

    private static void apply27(List list, StringBuilder sb, int i, Style style, float f) {
        if (!sb.isEmpty()) {
            String obj = sb.toString();
            sb.setLength(0);
            list.add(resolveSegment(obj, i, style, f));
        }
    }

    private static ClientSupportSegment resolveSegment(String str, int i, Style style, float f) {
        boolean obj = !FontDescription.DEFAULT.equals(style.getFont()) || !hasMatch26(str);
        return new ClientSupportSegment(str, computeIndex165(i), style, obj, measure29(str, style, obj, f));
    }

    private static int computeIndex165(int i) {
        int obj = i >> 16 & 0xFF;
        int i2 = i >> 8 & 0xFF;
        int i3 = i & 0xFF;
        float f = (0.2126F * obj + 0.7152F * i2 + 0.0722F * i3) / 255.0F;
        if (f >= 0.2F) {
            return i;
        }

        float obj2 = 0.42F * (1.0F - f / 0.2F);
        return i & 0xFF000000
            | Math.round(obj + (255 - obj) * obj2) << 16
            | Math.round(i2 + (255 - i2) * obj2) << 8
            | Math.round(i3 + (255 - i3) * obj2);
    }

    private static boolean hasMatch26(String str) {
        int obj = 0;

        while (obj < str.length()) {
            int obj2 = str.codePointAt(obj);
            obj += Character.charCount(obj2);
            if (!Character.isWhitespace(obj2) && !FontRenderer.INSTANCE.hasGlyph(HudDrawing.face22, obj2)) {
                return false;
            }
        }

        return true;
    }

    private static float measure29(String str, Style style, boolean flag, float f) {
        return !flag ? HudDrawing.invoke6(str, f) : Minecraft.getInstance().font.width(FormattedText.of(str, style)) * compute243(f);
    }

    private static ClientSupportSegment resolveSegment2(ClientSupportSegment segment, int i, int i2, float f) {
        return resolveSegment(segment.text().substring(Math.max(0, i), Math.max(i, i2)), segment.color(), segment.style(), f);
    }

    private static ClientSupportLine invoke12(List list, float f) {
        ArrayList obj = new ArrayList(list.size());

        for (ClientSupportSegment segment : (Iterable<ClientSupportSegment>)(Object)(list)) {
            if (!segment.text().isEmpty()) {
                obj.add(segment);
            }
        }

        while (!obj.isEmpty() && ((ClientSupportSegment)obj.getFirst()).text().isBlank()) {
            obj.removeFirst();
        }

        while (!obj.isEmpty() && ((ClientSupportSegment)obj.getLast()).text().isBlank()) {
            obj.removeLast();
        }

        if (obj.isEmpty()) {
            return ClientSupportLine.EMPTY;
        }

        ClientSupportSegment first = (ClientSupportSegment)obj.getFirst();
        obj.set(0, resolveSegment(first.text().stripLeading(), first.color(), first.style(), f));
        ClientSupportSegment last = (ClientSupportSegment)obj.getLast();
        obj.set(obj.size() - 1, resolveSegment(last.text().stripTrailing(), last.color(), last.style(), f));
        float f2 = 0.0F;

        for (ClientSupportSegment segment2 : (Iterable<ClientSupportSegment>)(Object)(obj)) {
            f2 += segment2.width();
        }

        return new ClientSupportLine(List.copyOf(obj), f2);
    }

    private static String formatText16(ClientSupportLine line) {
        StringBuilder stringBuilder = new StringBuilder();

        for (ClientSupportSegment segment : line.segments()) {
            stringBuilder.append(segment.text());
        }

        return stringBuilder.toString();
    }

    private static float compute243(float f) {
        return f * 0.1F;
    }

    private static Optional lmb_of_0(List list, int i, float f, Style style, String str) {
        process367(list, str, style, i, f);
        return Optional.empty();
    }

    public static StyledContentConsumer makeStyledContentConsumer4(List list, int i, float f) {
        return (_p0, _p1) -> UiComponent11.readValue900(list, i, f, _p0, _p1);
    }

    public static Optional readValue900(List list, int i, float f, Style style, String str) {
        return lmb_of_0(list, i, f, style, str);
    }
}
