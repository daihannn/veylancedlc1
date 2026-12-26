package ru.veylance.client.util;

public interface EditableSprite {
    public int[] getArgbPixels();

    public void setArgbPixels(int[] ints);

    default String editorTitle() {
        return "Particle Editor";
    }
}
