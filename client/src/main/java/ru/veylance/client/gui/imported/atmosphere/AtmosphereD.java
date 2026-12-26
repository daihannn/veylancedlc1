package ru.veylance.client.gui.imported.atmosphere;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import ru.veylance.client.module.*;

/** Native settings adapter for the original SystemDLC field offsets. Aurora is excluded. */
public final class AtmosphereD {
    private final Map<Integer,Setting<?>> fields=new LinkedHashMap<>();
    private final Map<Integer,ColorSetting> colors=new LinkedHashMap<>();
    private final List<Setting<?>> settings=new ArrayList<>();
    private final ChoiceSetting mode=new ChoiceSetting("systemMode","Режим атмосферы",List.of("Рассвет","Пыль","Снег","Япония","Осень","Светлячки","Хэллоуин","Гроза"),"Рассвет");
    private ChoiceSetting quality;
    public AtmosphereD() {
        settings.add(mode);
        try(InputStream input=getClass().getResourceAsStream("/assets/veylance/imported/recoin/atmosphere/systemdlc/settings.json")) {
            if(input==null)throw new IOException("Missing source atmosphere settings");
            JsonArray entries=JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String,String> groups=new HashMap<>();
            for(JsonElement entry:entries) {
                JsonObject o=entry.getAsJsonObject();
                if(o.get("type").getAsString().equals("group"))groups.put(o.get("key").getAsString(),group(o.get("key").getAsString()));
            }
            for(JsonElement entry:entries) {
                JsonObject o=entry.getAsJsonObject();
                String key=o.get("key").getAsString(),type=o.get("type").getAsString();
                if(key.equals("mode")||type.equals("group")||key.contains("aurora"))continue;
                int offset=o.get("nativeMemberOffset").getAsInt()+240;
                String label=o.get("label").getAsString();
                String parent=o.has("parent")&&!o.get("parent").isJsonNull()?o.get("parent").getAsString():null;
                java.util.function.BooleanSupplier visible=()->parent==null?visible(key):a().equals(groups.get(parent));
                Setting<?> setting;
                switch(type) {
                    case "number" -> {
                        int min=Math.round(o.get("min").getAsFloat()*1000),step=Math.max(1,Math.round(o.get("step").getAsFloat()*1000));
                        int max=min+Math.round((o.get("max").getAsFloat()*1000-min)/step)*step;
                        int value=Math.clamp(min+Math.round((o.get("default").getAsFloat()*1000-min)/step)*step,min,max);
                        setting=new SliderSetting("sys_"+Integer.toHexString(offset)+"_"+key,label,min,max,step,value,"",1000);
                    }
                    case "boolean" -> setting=new BooleanSetting("sys_"+Integer.toHexString(offset)+"_"+key,label,o.get("default").getAsBoolean());
                    case "color" -> {
                        ColorSetting color=new ColorSetting("sys_"+Integer.toHexString(offset)+"_"+key,label,parseColor(o.get("default").getAsString()));
                        colors.put(offset,color);setting=color;
                    }
                    case "toggle_color" -> {
                        BooleanSetting enabled=new BooleanSetting("sys_"+Integer.toHexString(offset)+"_"+key+"_enabled",label,o.get("default").getAsBoolean());
                        ColorSetting color=new ColorSetting("sys_"+Integer.toHexString(offset)+"_"+key+"_color",label+" — цвет",parseColor(o.get("color").getAsString()));
                        enabled.setVisibility(visible);color.setVisibility(()->visible.getAsBoolean()&&enabled.getValue());
                        fields.put(offset+240,enabled);colors.put(offset+488,color);
                        settings.add(enabled);settings.add(color);continue;
                    }
                    case "select" -> {
                        quality=new ChoiceSetting("sys_"+Integer.toHexString(offset)+"_"+key,label,List.of("Низкое","Среднее","Высокое"),"Среднее");setting=quality;
                    }
                    default -> throw new IllegalArgumentException("Unknown source setting type: "+type);
                }
                setting.setVisibility(visible);fields.put(offset,setting);settings.add(setting);
            }
        } catch(IOException failure) { throw new IllegalStateException("Unable to load source atmosphere settings",failure); }
    }
    private static int parseColor(String color) { return (int)Long.parseUnsignedLong(color.substring(2),16); }
    private static String group(String key) {
        if(key.startsWith("halloween_"))return "halloween";
        if(key.startsWith("japan_"))return "japan";
        if(key.startsWith("autumn_"))return "autumn";
        return key.equals("storm")?"storm":"snow";
    }
    private boolean visible(String key) {
        return switch(key) {
            case "density","scatter_height","god_rays","softness","dawn_color" -> b()==-1;
            case "gusts","quality" -> b()==6;
            default -> b()!=-1;
        };
    }
    public String a() {
        return switch(mode.getValue()) {
            case "Пыль" -> "dust";case "Снег" -> "snow";case "Япония" -> "japan";case "Осень" -> "autumn";
            case "Светлячки" -> "fireflies";case "Хэллоуин" -> "halloween";case "Гроза" -> "storm";default -> "dawn";
        };
    }
    public int b() { return switch(a()) { case "dust" -> 0;case "snow" -> 1;case "japan" -> 3;case "autumn" -> 4;case "fireflies" -> 5;case "halloween" -> 6;case "storm" -> 7;default -> -1; }; }
    public int c() { return quality==null?1:switch(quality.getValue()) { case "Низкое" -> 0;case "Высокое" -> 2;default -> 1; }; }
    public float a(int offset) {
        Setting<?> setting=fields.get(offset);
        if(setting instanceof SliderSetting slider)return slider.getValue()/1000F;
        throw new IllegalArgumentException("Unknown source atmosphere number: "+offset);
    }
    public float b(int offset) { return a(offset)*.01F; }
    public boolean c(int offset) {
        Setting<?> setting=fields.get(offset);
        if(setting instanceof BooleanSetting flag)return flag.getValue();
        throw new IllegalArgumentException("Unknown source atmosphere flag: "+offset);
    }
    public int d(int offset) {
        ColorSetting color=colors.get(offset);
        if(color==null)throw new IllegalArgumentException("Unknown source atmosphere color: "+offset);
        return color.getValue()|0xFF000000;
    }
    public List<Setting<?>> settings() { return List.copyOf(settings); }
}
