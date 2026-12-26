package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public final class TextVariantCrossfade {
    private static final float DURATION_SECONDS = 0.24F;
    private final List mutableLayers = new ArrayList(3);
    private final List layerView = Collections.unmodifiableList(this.mutableLayers);
    private String text;
    private boolean variant;
    private float elapsedSeconds = 0.24F;

    public void animate(String text, boolean variant, float deltaSeconds) {
        if (this.text == null) {
            this.text = text;
            this.variant = variant;
            if (!text.isEmpty()) {
                this.mutableLayers.add(new TextVariantCrossfade.Layer(text, variant, 1.0F));
            }
        } else if (!this.text.equals(text) || this.variant != variant) {
            this.text = text;
            this.variant = variant;
            TextVariantCrossfade.Layer layer = null;

            for (TextVariantCrossfade.Layer layer2 : (Iterable<TextVariantCrossfade.Layer>)(Object)(this.mutableLayers)) {
                TextVariantCrossfade.Layer.writeValue630(layer2, TextVariantCrossfade.Layer.readAlpha2(layer2));
                TextVariantCrossfade.Layer.writeValue631(layer2, 0.0F);
                if (layer2.text.equals(text) && layer2.variant == variant) {
                    layer = layer2;
                }
            }

            if (!text.isEmpty()) {
                if (layer == null) {
                    layer = new TextVariantCrossfade.Layer(text, variant, 0.0F);
                    this.mutableLayers.add(layer);
                }

                TextVariantCrossfade.Layer.writeValue631(layer, 1.0F);
            }

            this.elapsedSeconds = 0.0F;
        }

        this.elapsedSeconds = Math.min(0.24F, this.elapsedSeconds + Math.max(0.0F, deltaSeconds));
        float f = this.elapsedSeconds / 0.24F;
        float f2 = f * f * (3.0F - 2.0F * f);

        for (TextVariantCrossfade.Layer layer4 : (Iterable<TextVariantCrossfade.Layer>)(Object)(this.mutableLayers)) {
            TextVariantCrossfade.Layer.writeValue632(
                layer4,
                TextVariantCrossfade.Layer.readStartAlpha(layer4)
                    + (TextVariantCrossfade.Layer.readTargetAlpha(layer4) - TextVariantCrossfade.Layer.readStartAlpha(layer4)) * f2
            );
        }

        if (this.elapsedSeconds == 0.24F) {
            this.mutableLayers.removeIf(((Predicate)((_p0) -> TextVariantCrossfade.readValue711((TextVariantCrossfade.Layer)_p0))));
        }

        while (this.mutableLayers.size() > 4) {
            TextVariantCrossfade.Layer obj = null;

            for (TextVariantCrossfade.Layer layer3 : (Iterable<TextVariantCrossfade.Layer>)(Object)(this.mutableLayers)) {
                if (TextVariantCrossfade.Layer.readTargetAlpha(layer3) == 0.0F
                    && (obj == null || TextVariantCrossfade.Layer.readAlpha2(layer3) < TextVariantCrossfade.Layer.readAlpha2(obj))) {
                    obj = layer3;
                }
            }

            if (obj == null) {
                break;
            }

            this.mutableLayers.remove(obj);
        }
    }

    public List layers() {
        return this.layerView;
    }

    private static boolean lmb_animate_0(TextVariantCrossfade.Layer layer) {
        return TextVariantCrossfade.Layer.readTargetAlpha(layer) == 0.0F;
    }

    public static boolean readValue711(TextVariantCrossfade.Layer layer) {
        return lmb_animate_0(layer);
    }

    public static final class Layer {
        public final String text;
        public final boolean variant;
        private float alpha;
        private float startAlpha;
        private float targetAlpha;

        public Layer(String str, boolean flag, float f) {
            this.text = str;
            this.variant = flag;
            this.alpha = this.startAlpha = this.targetAlpha = f;
        }

        public float alpha() {
            return this.alpha;
        }

        public static float readAlpha2(TextVariantCrossfade.Layer layer) {
            return layer.alpha;
        }

        public static void writeValue630(TextVariantCrossfade.Layer layer, float f) {
            layer.startAlpha = f;
        }

        public static void writeValue631(TextVariantCrossfade.Layer layer, float f) {
            layer.targetAlpha = f;
        }

        public static float readStartAlpha(TextVariantCrossfade.Layer layer) {
            return layer.startAlpha;
        }

        public static float readTargetAlpha(TextVariantCrossfade.Layer layer) {
            return layer.targetAlpha;
        }

        public static void writeValue632(TextVariantCrossfade.Layer layer, float f) {
            layer.alpha = f;
        }
    }

}
