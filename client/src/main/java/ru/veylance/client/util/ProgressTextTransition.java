package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ProgressTextTransition {
    private static final float PROGRESS_RATE = 28.0F;
    private static final float TRANSITION_SECONDS = 0.16F;
    private static final float SLIDE_PIXELS = 9.0F;
    private final List mutableLayers = new ArrayList(2);
    private final List layerView = Collections.unmodifiableList(this.mutableLayers);
    private float progress;
    private float transitionElapsed;
    private String currentText;
    private String requestedText;
    private ProgressTextTransition.Layer currentLayer;
    private ProgressTextTransition.Layer outgoingLayer;

    public void update(float targetProgress, String text, float deltaSeconds) {
        String requestedText = text == null ? "" : text;
        float progress = Float.isFinite(targetProgress) ? Math.max(0.0F, Math.min(1.0F, targetProgress)) : this.progress;
        float f = Float.isFinite(deltaSeconds) ? Math.max(0.0F, deltaSeconds) : 0.0F;
        if (this.currentText == null) {
            this.progress = progress;
            this.currentText = this.requestedText = requestedText;
            this.currentLayer = new ProgressTextTransition.Layer(requestedText, 1.0F, 0.0F);
            this.mutableLayers.add(this.currentLayer);
        } else {
            this.progress = this.progress + (progress - this.progress) * (float)(-Math.expm1(-28.0F * f));
            if (Math.abs(progress - this.progress) < 1.0E-5F) {
                this.progress = progress;
            }

            this.requestedText = requestedText;
            if (this.outgoingLayer == null && !this.currentText.equals(this.requestedText)) {
                this.startTextTransition(this.requestedText);
            }

            while (this.outgoingLayer != null) {
                float obj = Math.min(f, Math.max(0.0F, 0.16F - this.transitionElapsed));
                this.transitionElapsed += obj;
                f -= obj;
                float f2 = Math.min(1.0F, this.transitionElapsed / 0.16F);
                float f3 = f2 * f2 * (3.0F - 2.0F * f2);
                ProgressTextTransition.Layer.writeValue591(this.outgoingLayer, 1.0F - f3);
                ProgressTextTransition.Layer.writeValue592(this.outgoingLayer, -9.0F * f3);
                ProgressTextTransition.Layer.writeValue591(this.currentLayer, f3);
                ProgressTextTransition.Layer.writeValue592(this.currentLayer, 9.0F * (1.0F - f3));
                if (this.transitionElapsed < 0.16F) {
                    break;
                }

                this.mutableLayers.remove(this.outgoingLayer);
                this.outgoingLayer = null;
                ProgressTextTransition.Layer.writeValue591(this.currentLayer, 1.0F);
                ProgressTextTransition.Layer.writeValue592(this.currentLayer, 0.0F);
                if (!this.currentText.equals(this.requestedText)) {
                    this.startTextTransition(this.requestedText);
                }

                if (f <= 0.0F) {
                    break;
                }
            }
        }
    }

    private void startTextTransition(String text) {
        this.outgoingLayer = this.currentLayer;
        this.currentLayer = new ProgressTextTransition.Layer(text, 0.0F, 9.0F);
        this.mutableLayers.add(this.currentLayer);
        this.currentText = text;
        this.transitionElapsed = 0.0F;
    }

    public float progress() {
        return this.progress;
    }

    public List layers() {
        return this.layerView;
    }

    public static final class Layer {
        private final String text;
        private float alpha;
        private float offset;

        public Layer(String str, float f, float f2) {
            this.text = str;
            this.alpha = f;
            this.offset = f2;
        }

        public String text() {
            return this.text;
        }

        public float alpha() {
            return this.alpha;
        }

        public float offset() {
            return this.offset;
        }

        public static void writeValue591(ProgressTextTransition.Layer layer, float f) {
            layer.alpha = f;
        }

        public static void writeValue592(ProgressTextTransition.Layer layer, float f) {
            layer.offset = f;
        }
    }
}
