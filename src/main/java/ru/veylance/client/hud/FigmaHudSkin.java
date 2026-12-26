package ru.veylance.client.hud;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

/** Native, data-driven rendering of Figma frame 48:2. Coordinates are 1920x1080 units. */
public final class FigmaHudSkin {
    public static final int TEXT = 0xFFFFFFFF;
    public static final int SECONDARY = 0xFFE4E5EA;
    public static final int MUTED = 0xFF82848F;
    public static final int ACCENT = 0xFFFFB4CF;
    public static final int NEGATIVE = 0xFFF75A42;
    public static final FontRenderer.Face FONT = FontRenderer.Face.GEIST_BOLD;
    private static final GuiShapeRenderer SHAPE = GuiShapeRenderer.INSTANCE;
    private record Asset(Identifier id, float width, float height) {
        Asset(String path, float width, float height) {
            this(Identifier.fromNamespaceAndPath("veylance", "textures/hud/figma/" + path), width, height);
        }
    }
    private static final Map<String, Asset> assets = new HashMap<>();
    static {
        assets.put("8/imgGroup", new Asset("cb056aec4f8a004b.png", 291.88F, 36.0F));
        assets.put("8/imgLight", new Asset("56cf84a0d1fd239e.png", 291.88F, 36.0F));
        assets.put("8/imgLight1", new Asset("2732476845dbc8be.png", 120.0F, 44.0F));
        assets.put("8/imgIconCell", new Asset("6a1e3005351c3796.png", 40.0F, 36.0F));
        assets.put("8/imgIconUser", new Asset("232be05f79ffdd0a.png", 9.33328F, 11.6666F));
        assets.put("8/imgFill", new Asset("cdc96aeefa6516c9.png", 1.0F, 9.0F));
        assets.put("8/imgIconFps", new Asset("6f66902a48dc205b.png", 11.6666F, 11.6666F));
        assets.put("8/imgGroup1", new Asset("8866272e53a923c2.png", 11.3749F, 12.1041F));
        assets.put("44/imgGroup", new Asset("182204110a425104.png", 224.88F, 36.0F));
        assets.put("44/imgLight", new Asset("4f7f0380e4ed345a.png", 224.88F, 36.0F));
        assets.put("44/imgLight1", new Asset("6e78f5e01763ce95.png", 120.0F, 44.0F));
        assets.put("44/imgFill", new Asset("87b72145d6adb5f2.png", 40.0F, 36.0F));
        assets.put("44/imgLine", new Asset("c7ef5372f153ca5e.png", 1.0F, 36.0F));
        assets.put("44/imgGroup1", new Asset("8a5a9925d7fe55e9.png", 11.6666F, 10.5F));
        assets.put("44/imgFill1", new Asset("cdc96aeefa6516c9.png", 1.0F, 9.0F));
        assets.put("44/imgGroup2", new Asset("3d9da643e3f04925.png", 251.3F, 36.0F));
        assets.put("44/imgLight2", new Asset("7ef20ade15c96d19.png", 251.3F, 36.0F));
        assets.put("44/imgLight3", new Asset("7de6be619faeb033.png", 120.0F, 44.0F));
        assets.put("44/imgIconCell", new Asset("8c76b6f59af77fb0.png", 40.0F, 36.0F));
        assets.put("92/imgItemStrength", new Asset("b1090630674eed86.png", 136F, 136F));
        assets.put("92/imgItemSpeed", new Asset("6d463b67bea82d8a.png", 136F, 136F));
        assets.put("92/imgItemRegeneration", new Asset("ac42dfb627130b16.png", 128F, 128F));
        assets.put("92/imgItemFireResistance", new Asset("47bdaefed8012fa6.png", 128F, 128F));
        assets.put("92/imgItemSlowness", new Asset("8d30292011f4e16a.png", 128F, 128F));
        assets.put("92/imgItemWeakness", new Asset("5429fe17f2361602.png", 128F, 128F));
        assets.put("92/imgGroup", new Asset("a39beab57e540c65.png", 184.0F, 182.0F));
        assets.put("92/imgLight", new Asset("5ba2d0fa3e2293ef.png", 184.0F, 182.0F));
        assets.put("92/imgLight1", new Asset("841902c19433d969.png", 120.0F, 44.0F));
        assets.put("92/imgFill", new Asset("87095f25f4cd9bb0.png", 184.0F, 36.0F));
        assets.put("92/imgLine", new Asset("a5eab59d6bf369d7.png", 184.0F, 1.0F));
        assets.put("92/imgIconFlask", new Asset("e5ed8e8dd57a3e4e.png", 9.74814F, 10.156F));
        assets.put("92/imgIconClose", new Asset("50a8b27eb1870e24.png", 7.29F, 7.29F));
        assets.put("92/imgRing", new Asset("eb93959576d707de.png", 10.0136F, 10.0F));
        assets.put("92/imgRing1", new Asset("4329452d4639d3ff.png", 10.0029F, 10.0F));
        assets.put("92/imgRing2", new Asset("5103ba8a413b4185.png", 10.0F, 10.0F));
        assets.put("92/imgRing3", new Asset("14f9e8390e784421.png", 10.0006F, 10.0F));
        assets.put("92/imgRing4", new Asset("30276ce63be0cd0d.png", 10.0031F, 10.0F));
        assets.put("92/imgRing5", new Asset("461d2ec8ee2c52ac.png", 10.0F, 10.0F));
        assets.put("157/imgGroup", new Asset("4aaaed2fda00eb8d.png", 196.0F, 138.0F));
        assets.put("157/imgLight", new Asset("2682969ca7bff922.png", 196.0F, 138.0F));
        assets.put("157/imgLight1", new Asset("3d96d699212775ae.png", 120.0F, 44.0F));
        assets.put("157/imgFill", new Asset("6fcdc4e3527fd08d.png", 196.0F, 36.0F));
        assets.put("157/imgLine", new Asset("f7719856e1b22c20.png", 196.0F, 1.0F));
        assets.put("157/imgIconKeys", new Asset("38bad602958eb96d.png", 11.6666F, 8.16663F));
        assets.put("157/imgIconClose", new Asset("1042bc1508ab0a05.png", 7.29F, 7.29F));
        assets.put("157/imgGroup1", new Asset("100b378fe71eb619.png", 10.0017F, 10.0F));
        assets.put("157/imgBorder", new Asset("bf864ea5abe20cd5.png", 16.0F, 16.0F));
        assets.put("157/imgIconRun", new Asset("810e45d19c5bb615.png", 8.01381F, 9.98808F));
        assets.put("157/imgIconWing", new Asset("8818b5aca2dd1ab7.png", 9.99999F, 10.0F));
        assets.put("157/imgIconChest", new Asset("674ce2367dde8de1.png", 10.0F, 9.952F));
        assets.put("157/imgBorder1", new Asset("01ec971481f54c53.png", 23.45F, 16.0F));
        assets.put("214/imgItemEnderPearl", new Asset("fc004ab1106a3e14.png", 128F, 128F));
        assets.put("214/imgItemGoldenApple", new Asset("d22be0417835458c.png", 128F, 128F));
        assets.put("214/imgItemChorusFruit", new Asset("941a62b9d581d2f2.png", 128F, 128F));
        assets.put("214/imgGroup", new Asset("65940f0cbb231a2a.png", 184.0F, 122.0F));
        assets.put("214/imgLight", new Asset("b06c4452b8d2567a.png", 184.0F, 122.0F));
        assets.put("214/imgLight1", new Asset("6e78f5e01763ce95.png", 120.0F, 44.0F));
        assets.put("214/imgFill", new Asset("653d3183862e320c.png", 184.0F, 36.0F));
        assets.put("214/imgLine", new Asset("a5eab59d6bf369d7.png", 184.0F, 1.0F));
        assets.put("214/imgIconPulse", new Asset("d98c5502fc5eda7a.png", 11.6666F, 11.6666F));
        assets.put("214/imgIconClose", new Asset("1042bc1508ab0a05.png", 7.29F, 7.29F));
        assets.put("214/imgRing", new Asset("67d602948c25ed32.png", 10.0023F, 10.0F));
        assets.put("214/imgRing1", new Asset("fd1998373326b26e.png", 10.0F, 10.0F));
        assets.put("214/imgRing2", new Asset("92a1a125aaa0f6ea.png", 10.0006F, 10.0F));
        assets.put("253/imgImage1", new Asset("33c4ad25db57ff5b.png", 128F, 128F));
        assets.put("253/imgItemNetheriteSword", new Asset("bc146094696acec7.png", 128F, 128F));
        assets.put("253/imgItemTotemOfUndying", new Asset("f83bee66b43118e3.png", 128F, 128F));
        assets.put("253/imgItemDiamondHelmet", new Asset("275320d3665f556e.png", 128F, 128F));
        assets.put("253/imgItemDiamondChestplate", new Asset("3a5ed538898132a0.png", 128F, 128F));
        assets.put("253/imgItemDiamondLeggings", new Asset("786f125829aed5c8.png", 128F, 128F));
        assets.put("253/imgItemDiamondBoots", new Asset("04d2883095a4b808.png", 128F, 128F));
        assets.put("253/imgImage2", new Asset("789b41f39b5af569.png", 128F, 128F));
        assets.put("253/imgItemMace", new Asset("403a5142da39cd7e.png", 128F, 128F));
        assets.put("253/imgItemGoldenApple", new Asset("d22be0417835458c.png", 128F, 128F));
        assets.put("253/imgItemElytra", new Asset("ce746c247b823076.png", 128F, 128F));
        assets.put("253/imgImage3", new Asset("0337657f99605f74.png", 128F, 128F));
        assets.put("253/imgItemBow", new Asset("2a345108bab54d63.png", 128F, 128F));
        assets.put("253/imgGroup", new Asset("94086877c6b9224d.png", 184.0F, 158.0F));
        assets.put("253/imgLight", new Asset("97a637ba8e855f26.png", 184.0F, 158.0F));
        assets.put("253/imgLight1", new Asset("70151e77136e7322.png", 120.0F, 44.0F));
        assets.put("253/imgFill", new Asset("3b1154457a015212.png", 184.0F, 36.0F));
        assets.put("253/imgLine", new Asset("a5eab59d6bf369d7.png", 184.0F, 1.0F));
        assets.put("253/imgIconNear", new Asset("a8a53745061f31bc.png", 13.998F, 10.8864F));
        assets.put("253/imgIconClose", new Asset("e24de049bd325f93.png", 7.29F, 7.29F));
        assets.put("253/imgImage", new Asset("2000c8f112f5621b.png", 21.0F, 21.0F));
        assets.put("253/imgTrack", new Asset("bc8869ba22bb2626.png", 26.0F, 26.0F));
        assets.put("253/imgHp", new Asset("5130fdedd59c27f0.png", 26.0F, 26.0F));
        assets.put("253/imgHp1", new Asset("c306cf8c32093a8c.png", 19.2544F, 26.0012F));
        assets.put("253/imgIconX", new Asset("125d94144e6be77c.png", 6.0015F, 6.00184F));
        assets.put("253/imgHp2", new Asset("ae92f59c8bf5da50.png", 13.0F, 13.0F));
        assets.put("332/imgImage1", new Asset("132bc1bfbb3bb1dc.png", 128F, 128F));
        assets.put("332/imgImage2", new Asset("cc67a0884bb3f6a6.png", 128F, 128F));
        assets.put("332/imgImage3", new Asset("fc0e5c6df0e93bb3.png", 128F, 128F));
        assets.put("332/imgGroup", new Asset("0bbf56817c7e171c.png", 184.0F, 131.0F));
        assets.put("332/imgLight", new Asset("10e2b2d85aa4031e.png", 184.0F, 131.0F));
        assets.put("332/imgLight1", new Asset("a925928fcb7d9c99.png", 120.0F, 44.0F));
        assets.put("332/imgFill", new Asset("d195ce2a5a0a2922.png", 184.0F, 36.0F));
        assets.put("332/imgLine", new Asset("a5eab59d6bf369d7.png", 184.0F, 1.0F));
        assets.put("332/imgIconUsers", new Asset("8feb54168feedbcf.png", 11.0827F, 11.0839F));
        assets.put("332/imgIconClose", new Asset("59ca619dd9aa26ea.png", 7.29F, 7.29F));
        assets.put("332/imgImage", new Asset("47afadd09c698dbe.png", 15.0F, 15.0F));
        assets.put("332/imgTrack", new Asset("949de0e7aa6f028a.png", 20.0F, 20.0F));
        assets.put("332/imgHp", new Asset("8312e4ec34cde5a8.png", 20.0F, 20.0F));
        assets.put("332/imgHp1", new Asset("d15f7f123ce89286.png", 19.9434F, 20.0F));
        assets.put("332/imgHp2", new Asset("f97a513ec768e035.png", 10.0F, 13.01F));
        assets.put("389/imgImage1", new Asset("abb56722c6c724a4.png", 128F, 128F));
        assets.put("389/imgImage2", new Asset("72d1acc1619be46e.png", 128F, 128F));
        assets.put("389/imgImage3", new Asset("8386a2fd1caf79ef.png", 128F, 128F));
        assets.put("389/imgGroup", new Asset("7402099bc1024ab1.png", 184.0F, 116.0F));
        assets.put("389/imgLight", new Asset("fc5d9b8bbc6ef135.png", 184.0F, 116.0F));
        assets.put("389/imgLight1", new Asset("a925928fcb7d9c99.png", 120.0F, 44.0F));
        assets.put("389/imgFill", new Asset("a53436ddc5d1eedd.png", 184.0F, 36.0F));
        assets.put("389/imgLine", new Asset("a5eab59d6bf369d7.png", 184.0F, 1.0F));
        assets.put("389/imgIconShield", new Asset("57b548be189f03cb.png", 10.4999F, 11.6003F));
        assets.put("389/imgIconClose", new Asset("59ca619dd9aa26ea.png", 7.29F, 7.29F));
        assets.put("389/imgImage", new Asset("84ae0ad0ba5d18b3.png", 12.0F, 12.0F));
        assets.put("437/imgImage1", new Asset("2b4feec42ff0b15a.png", 500F, 500F));
        assets.put("437/imgGroup", new Asset("a176023376527475.png", 264.8F, 36.0F));
        assets.put("437/imgImage", new Asset("a096ae0e30419c0c.png", 20.0F, 20.0F));
        assets.put("437/imgIconPrev", new Asset("cfcda9ccd7183fd6.png", 8.33282F, 10.0012F));
        assets.put("437/imgIconPause", new Asset("3095f0a676a02007.png", 5.8334F, 7.08339F));
        assets.put("437/imgIconNext", new Asset("85efca5eec25f0a4.png", 8.33282F, 10.0012F));
        assets.put("437/imgRing", new Asset("0f5983fa1a9d45b6.png", 11.0F, 11.0F));
        assets.put("437/imgLight", new Asset("e104736d126a73e4.png", 264.8F, 36.0F));
        assets.put("437/imgLight1", new Asset("392fc0f5ce2ddb3d.png", 120.0F, 44.0F));
        assets.put("464/imgImage1", new Asset("72d1acc1619be46e.png", 128F, 128F));
        assets.put("464/imgItemNetheriteSword", new Asset("bc146094696acec7.png", 128F, 128F));
        assets.put("464/imgItemTotemOfUndying", new Asset("f83bee66b43118e3.png", 128F, 128F));
        assets.put("464/imgItemDiamondHelmet", new Asset("275320d3665f556e.png", 128F, 128F));
        assets.put("464/imgItemDiamondChestplate", new Asset("3a5ed538898132a0.png", 128F, 128F));
        assets.put("464/imgItemDiamondLeggings", new Asset("786f125829aed5c8.png", 128F, 128F));
        assets.put("464/imgItemDiamondBoots", new Asset("04d2883095a4b808.png", 128F, 128F));
        assets.put("464/imgGroup", new Asset("e411894bf9961b88.png", 206.0F, 58.0F));
        assets.put("464/imgFill", new Asset("7b7a2a93c587c963.png", 60.0F, 58.0F));
        assets.put("464/imgLine", new Asset("3f253c8f0422b6f5.png", 1.0F, 58.0F));
        assets.put("464/imgImage", new Asset("f325689da588b30e.png", 46.0F, 46.0F));
        assets.put("464/imgFill1", new Asset("1741f5769641379a.png", 122.0F, 8.0F));
        assets.put("464/imgValue", new Asset("78cdf88dc79702c1.png", 122.0F, 8.0F));
        assets.put("464/imgValue1", new Asset("919bc44094b347d3.png", 109.8F, 8.0F));
        assets.put("464/imgLight", new Asset("f0b2e935440d2d8c.png", 206.0F, 58.0F));
        assets.put("464/imgLight1", new Asset("3d96d699212775ae.png", 120.0F, 44.0F));
        assets.put("464/imgDurability", new Asset("3f8be1398236330d.png", 18.0F, 2.0F));
        assets.put("464/imgDurability1", new Asset("5d705fbf01b6b901.png", 18.0F, 2.0F));
        assets.put("464/imgDurability2", new Asset("b23fa6b0adfefb72.png", 18.0F, 2.0F));
        assets.put("464/imgDurability3", new Asset("91bd3fe84000ae6e.png", 18.0F, 2.0F));
        assets.put("464/imgDurability4", new Asset("c336f1b1179497a5.png", 18.0F, 2.0F));
        assets.put("464/imgDurability5", new Asset("4f055c03c754db6f.png", 18.0F, 2.0F));
        assets.put("537/imgItemStrength", new Asset("b1090630674eed86.png", 136F, 136F));
        assets.put("537/imgGroup", new Asset("b23f41dc26544d38.png", 210.78F, 36.0F));
        assets.put("537/imgFill", new Asset("ad128b19aadd4e55.png", 40.0F, 36.0F));
        assets.put("537/imgLine", new Asset("c7ef5372f153ca5e.png", 1.0F, 36.0F));
        assets.put("537/imgRing", new Asset("e5e1402669c670b2.png", 11.0F, 11.0F));
        assets.put("537/imgLight", new Asset("9b17fee978c7e209.png", 210.78F, 36.0F));
        assets.put("537/imgLight1", new Asset("3d96d699212775ae.png", 120.0F, 44.0F));
        assets.put("537/imgGroup1", new Asset("03752b0bd962c0a3.png", 233.14F, 36.0F));
        assets.put("537/imgIconCell", new Asset("7f7143ac814a8570.png", 40.0F, 36.0F));
        assets.put("537/imgBorder", new Asset("dc909e53120a52e4.png", 18.0F, 18.0F));
        assets.put("537/imgRing1", new Asset("737edb458c33701f.png", 11.0F, 11.0F));
        assets.put("537/imgLight2", new Asset("98e5ac9e4706336d.png", 233.14F, 36.0F));
        assets.put("537/imgLight3", new Asset("5472301a461adeea.png", 120.0F, 44.0F));
        assets.put("537/imgGroup2", new Asset("2a62377ae142da07.png", 237.47F, 36.0F));
        assets.put("537/imgFill1", new Asset("b9c8bb447f95140e.png", 40.0F, 36.0F));
        assets.put("537/imgGroup3", new Asset("fc2ff38a026a886f.png", 11.6686F, 11.6666F));
        assets.put("537/imgRing2", new Asset("e8ad38a409422862.png", 11.0F, 11.0F));
        assets.put("537/imgLight4", new Asset("22e505a85fc5b082.png", 237.47F, 36.0F));
        assets.put("537/imgLight5", new Asset("fb57236f959e253e.png", 120.0F, 44.0F));
        assets.put("604/imgItemDiamondHelmet", new Asset("275320d3665f556e.png", 128F, 128F));
        assets.put("604/imgItemDiamondChestplate", new Asset("3a5ed538898132a0.png", 128F, 128F));
        assets.put("604/imgItemDiamondLeggings", new Asset("786f125829aed5c8.png", 128F, 128F));
        assets.put("604/imgItemDiamondBoots", new Asset("04d2883095a4b808.png", 128F, 128F));
        assets.put("604/imgGroup", new Asset("37ad2272f41f89b0.png", 136.0F, 44.0F));
        assets.put("604/imgLight", new Asset("8c73009c31fca8cc.png", 136.0F, 44.0F));
        assets.put("604/imgLight1", new Asset("3d96d699212775ae.png", 120.0F, 44.0F));
        assets.put("604/imgFill", new Asset("843ae8387832ed0e.png", 18.0F, 2.0F));
        assets.put("604/imgValue", new Asset("3f8be1398236330d.png", 18.0F, 2.0F));
        assets.put("604/imgValue1", new Asset("b740c67afa71f1fb.png", 16.56F, 2.0F));
        assets.put("604/imgValue2", new Asset("7c328a7ad6f58687.png", 14.04F, 2.0F));
        assets.put("604/imgValue3", new Asset("9963b72ad2ddb0bb.png", 10.98F, 2.0F));
        assets.put("604/imgValue4", new Asset("ae3fd76fa525cd5f.png", 2.52002F, 2.0F));
        assets.put("650/imgItemDiamondSword", new Asset("4988d89ca013ba9e.png", 128F, 128F));
        assets.put("650/imgItemGoldenApple", new Asset("d22be0417835458c.png", 128F, 128F));
        assets.put("650/imgItemEnderPearl", new Asset("fc004ab1106a3e14.png", 128F, 128F));
        assets.put("650/imgItemEndCrystal", new Asset("270e4d99e400f5c3.png", 128F, 128F));
        assets.put("650/imgItemObsidian", new Asset("48a98c8fdc888fe6.png", 128F, 128F));
        assets.put("650/imgItemTotemOfUndying", new Asset("f83bee66b43118e3.png", 128F, 128F));
        assets.put("650/imgItemBow", new Asset("2a345108bab54d63.png", 128F, 128F));
        assets.put("650/imgItemGoldenCarrot", new Asset("284a77916aaee7c5.png", 128F, 128F));
        assets.put("650/imgItemExperienceBottle", new Asset("ebe29c686c33bb9f.png", 128F, 128F));
        assets.put("650/imgGroup", new Asset("1c37010d64974f24.png", 332.0F, 44.0F));
        assets.put("650/imgFill", new Asset("aa2d70411cd586e6.png", 36.0F, 36.0F));
        assets.put("650/imgFill1", new Asset("af24f7d9ab90e1b6.png", 1.0F, 12.0F));
        assets.put("701/imgItemNetheriteScrap", new Asset("56f5a14637ad6fe8.png", 128F, 128F));
        assets.put("701/imgItemSugar", new Asset("d562c5ffbc174f05.png", 128F, 128F));
        assets.put("701/imgItemDriedKelp", new Asset("0976291fef3a55dd.png", 128F, 128F));
        assets.put("701/imgItemFireCharge", new Asset("46d8a4cc8f16e2cc.png", 128F, 128F));
        assets.put("701/imgItemEnderEye", new Asset("e789587600d3e7cd.png", 128F, 128F));
        assets.put("701/imgGroup", new Asset("61f1ab87f5faf92d.png", 184.0F, 55.0F));
        assets.put("701/imgLight", new Asset("7c5b6beebe775456.png", 184.0F, 55.0F));
        assets.put("701/imgLight1", new Asset("a925928fcb7d9c99.png", 120.0F, 44.0F));
        assets.put("701/imgBorder", new Asset("bf864ea5abe20cd5.png", 16.0F, 16.0F));
        assets.put("701/imgFill", new Asset("af24f7d9ab90e1b6.png", 1.0F, 12.0F));
        assets.put("735/imgItemTotemOfUndying", new Asset("f83bee66b43118e3.png", 128F, 128F));
        assets.put("735/imgItemGoldenApple", new Asset("d22be0417835458c.png", 128F, 128F));
        assets.put("735/imgItemEnderPearl", new Asset("fc004ab1106a3e14.png", 128F, 128F));
        assets.put("735/imgItemArrow", new Asset("2a6d99262bd645a4.png", 128F, 128F));
        assets.put("735/imgItemWindCharge", new Asset("214845e137d6d207.png", 128F, 128F));
        assets.put("735/imgItemEndCrystal", new Asset("270e4d99e400f5c3.png", 128F, 128F));
        assets.put("735/imgItemObsidian", new Asset("48a98c8fdc888fe6.png", 128F, 128F));
        assets.put("735/imgItemCobweb", new Asset("611b297ffbc7eceb.png", 128F, 128F));
        assets.put("735/imgItemFireworkRocket", new Asset("2d8566149da135a5.png", 128F, 128F));
        assets.put("735/imgItemSplashPotion", new Asset("76944bdeb7d314cf.png", 128F, 128F));
        assets.put("735/imgItemElytra", new Asset("ce746c247b823076.png", 128F, 128F));
        assets.put("735/imgItemTrident", new Asset("5d298f7dd8bfcb05.png", 128F, 128F));
        assets.put("735/imgGroup", new Asset("faa4c345aa456eb3.png", 216.0F, 110.0F));
        assets.put("735/imgLight", new Asset("28b9e554ae0b48e0.png", 216.0F, 110.0F));
        assets.put("735/imgLight1", new Asset("a925928fcb7d9c99.png", 120.0F, 44.0F));
        assets.put("735/imgFill", new Asset("b0d7ea5242eadd1c.png", 216.0F, 36.0F));
        assets.put("735/imgLine", new Asset("8e947c3df59e999a.png", 216.0F, 1.0F));
        assets.put("735/imgIconBag", new Asset("b2732da2c0016370.png", 13.9981F, 12.2483F));
        assets.put("735/imgIconX", new Asset("1e61517fc1a654cf.png", 6.0015F, 6.00186F));
    }
    private FigmaHudSkin() {}
    public static int theme() {
        if(WidgetDrawing.styleOverride!=null&&WidgetDrawing.styleOverride.mode>=0)
            return switch(WidgetDrawing.styleOverride.mode){case 0->1;case 1->2;case 2->3;default->0;};
        var module=ru.veylance.client.module.ModuleRegistry.INSTANCE.getByClass(ru.veylance.client.module.visuals.HUDModule.class);
        return module instanceof ru.veylance.client.module.visuals.HUDModule hud?hud.hudTheme():0;
    }
    public static int themed(int color) {
        if(theme()!=2)return color;
        if(color==TEXT||color==SECONDARY)return 0xFF17181D;
        if(color==MUTED)return 0xFF6B6D78;
        if(color==ACCENT)return 0xFFB72F6D;
        return color;
    }
    public static void surface(GuiGraphicsExtractor g,float x,float y,float w,float h,float radius) {
        int mode=theme();
        if(mode==3&&ru.veylance.client.gui.WorldBlurRenderer.ready())
            WidgetDrawing.drawWorldBlurPanel(g,x,y,w,h,radius,-1);
        SHAPE.render191(g,x,y,w,h,radius,mode==2?0xFFFFFFFF:mode==1?0xFF000000:mode==3?0x9920222C:0xFF0D0F14);
    }
    public static float text(GuiGraphicsExtractor g, String value, float x, float centerY, float size, int color) {
        return UiDrawing.text(g, FONT, value, x, centerY, size, themed(color));
    }
    public static float width(String value, float size) { return UiDrawing.width(FONT, value, size); }
    public static String fit(String value, float size, float width) { return UiDrawing.resolveLabel5(FONT, value, size, Math.max(0,width)); }
    public static float right(GuiGraphicsExtractor g, String value, float x, float centerY, float size, int color) {
        return UiDrawing.measure10(g,FONT,value,x,centerY,size,themed(color));
    }
    public static void asset(GuiGraphicsExtractor g, String key, float x, float y) {
        Asset a=assets.get(key); if(a==null) throw new IllegalArgumentException("Unknown HUD asset: "+key);
        asset(g,key,x,y,a.width,a.height);
    }
    public static void asset(GuiGraphicsExtractor g, String key, float x, float y, float width, float height) {
        Asset a=assets.get(key); if(a==null) throw new IllegalArgumentException("Unknown HUD asset: "+key);
        SHAPE.render190(g,a.id,x,y,width,height,0,0,1,0,1,theme()==2?0xFF8A3860:-1,false);
    }
    public static void centered(GuiGraphicsExtractor g,String key,float cx,float cy) {
        Asset a=assets.get(key); asset(g,key,cx-a.width/2,cy-a.height/2);
    }
    private static void patch(GuiGraphicsExtractor g,Asset a,float x,float y,float w,float h,float u,float v,float du,float dv) {
        if(w>0 && h>0) SHAPE.render190(g,a.id,x,y,w,h,0,u/a.width,(u+du)/a.width,v/a.height,(v+dv)/a.height,-1,false);
    }
    /** Nine-slice keeps exported radii unchanged while rows and player names change. */
    public static void nine(GuiGraphicsExtractor g,String key,float x,float y,float w,float h,float corner) {
        surface(g,x,y,w,h,corner);
    }
    public static void panel(GuiGraphicsExtractor g,String node,float x,float y,float width,float height) {
        surface(g,x,y,width,height,14);
        if(theme()==0) {
            SHAPE.render191(g,x+12,y,18,2,1,ACCENT);
        }
    }
    public static void header(GuiGraphicsExtractor g,String node,float x,float y,float width,float height,String title,String icon,String count) {
        panel(g,node,x,y,width,height);
        centered(g,node+"/"+icon,x+20,y+18);
        text(g,title,x+32,y+18,12.5F,TEXT);
        if(count!=null) right(g,count,x+width-12,y+18,11.5F,MUTED);
        else if(assets.containsKey(node+"/imgIconClose")) centered(g,node+"/imgIconClose",x+width-18,y+18);
    }
    public static float listHeight(float rows,float step) { return 46+Math.max(0,rows)*step; }
    public static void ring(GuiGraphicsExtractor g,float cx,float cy,float progress,int color) {
        WidgetDrawing.ring(g,cx,cy,4,0.62F,progress,theme()==2?0xFFE0E1E7:0xFF30313A,themed(color));
    }
    public static float key(GuiGraphicsExtractor g,String key,float right,float cy) {
        float w=Math.max(15,width(key,10)+6);
        SHAPE.render191(g,right-w,cy-7.5F,w,15,3,theme()==2?0xFFF0F0F4:0xFF23252D);
        text(g,key,right-w+(w-width(key,10))/2,cy,10,TEXT); return w;
    }
    public static void bar(GuiGraphicsExtractor g,float x,float y,float width,float ratio,int color) {
        SHAPE.render191(g,x,y,width,2,1,theme()==2?0xFFE0E1E7:0xFF30313A);
        if(ratio>0) SHAPE.render191(g,x,y,Math.max(1,width*Math.clamp(ratio,0,1)),2,1,color);
    }
}
