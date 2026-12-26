package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ClientSupport5;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.Sound.Type;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;

public final class KnifeSounds {
    public static final String RESOURCE_PREFIX = "sounds/knife/";

    private KnifeSounds() {
    }

    public static byte[] readBytes(Identifier resource) {
        if ("veylance".equals(resource.getNamespace()) && resource.getPath().startsWith("sounds/knife/") && resource.getPath().endsWith(".ogg")) {
            String obj = resource.getPath().substring("sounds/knife/".length(), resource.getPath().length() - 4);
            return ClientSupport5.get("snd/" + obj);
        } else {
            return null;
        }
    }

    public static void play(String soundName, float volume) {
        if (ClientSupport5.get("snd/" + soundName) != null) {
            Minecraft.getInstance().getSoundManager().play(new KnifeSounds.Instance(soundName, volume));
        }
    }

    public static final class Instance extends AbstractSoundInstance {
        private final String soundName;

        public Instance(String str, float f) {
            super(Identifier.fromNamespaceAndPath("veylance", "knife." + str), SoundSource.PLAYERS, RandomSource.create());
            this.soundName = str;
            this.volume = f;
            this.relative = true;
            this.attenuation = Attenuation.NONE;
        }

        @Override
        public WeighedSoundEvents getOrResolve(SoundManager soundManager) {
            this.soundEvent = new WeighedSoundEvents(this.identifier, null);
            this.sound = new Sound(
                Identifier.fromNamespaceAndPath("veylance", "knife/" + this.soundName),
                ConstantFloat.of(1.0F),
                ConstantFloat.of(1.0F),
                1,
                Type.FILE,
                false,
                false,
                16
            );
            this.soundEvent.addSound(this.sound);
            return this.soundEvent;
        }
    }
}
