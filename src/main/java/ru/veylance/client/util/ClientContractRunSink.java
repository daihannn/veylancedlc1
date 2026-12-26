package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;

public interface ClientContractRunSink {
    public void accept(FontRenderer.Face face, String str, int i);
}
