package ru.veylance.client.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import ru.veylance.client.util.Exceptions;

public final class IconRenderer {
    public static final IconRenderer INSTANCE;
    private Map codepointsByName;

    private IconRenderer() {
    }

    public void draw(GuiGraphicsExtractor graphics, IconRenderer.Set set, int i, float f, float f2, float f3, int i2) {
        FontRenderer.INSTANCE.draw(graphics, IconRenderer.Set.readValue686(set), new String(Character.toChars(i)), f, f2, f3, i2);
    }

    public boolean draw(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        if (this.codepointsByName == null) {
            try (InputStream inputStream = IconRenderer.class.getResourceAsStream("/assets/veylance/fonts/design_icons-map.json")) {
                if (inputStream == null) {
                    throw Exceptions.rethrow(new IOException("Missing icon names"));
                }

                JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject();
                this.codepointsByName = new HashMap();
                asJsonObject.entrySet().forEach(makeConsumer6(this));
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    throw new IllegalStateException("Failed to load icon names", ioEx);
                }

                throw Exceptions.rethrow(failure);
            }
        }

        Integer obj = (Integer)this.codepointsByName.get(str);
        if (obj == null) {
            return false;
        }

        FontRenderer.INSTANCE.draw(graphics, FontRenderer.Face.DESIGN_ICONS, new String(Character.toChars(obj)), f, f2, f3, i);
        return true;

    }

    private void lmb_draw_0(Entry entry) {
        this.codepointsByName.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsInt());
    }

    public static Consumer<Entry> makeConsumer6(IconRenderer iconRenderer) {
        return (_p0) -> { IconRenderer.writeValue693(iconRenderer, (Entry)_p0); };
    }

    public static void writeValue693(IconRenderer iconRenderer, Entry entry) {
        iconRenderer.lmb_draw_0(entry);
    }

    static {
        IconRenderer instance = new IconRenderer();
        INSTANCE = instance;
    }

    public enum Set {
        GUI(FontRenderer.Face.ICON_GUI),
        CATEGORY(FontRenderer.Face.ICON_CATEGORY),
        CLIENT(FontRenderer.Face.ICON_CLIENT),
        CLIENT_2(FontRenderer.Face.ICON_CLIENT_2);

        private final FontRenderer.Face face21;

        Set(FontRenderer.Face face) {
            this.face21 = face;
        }

        private static IconRenderer.Set[] $values() {
            return new IconRenderer.Set[]{GUI, CATEGORY, CLIENT, CLIENT_2};
        }

        public static FontRenderer.Face readValue686(IconRenderer.Set set) {
            return set.face21;
        }
    }
}
