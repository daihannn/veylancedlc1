package zako.opt.entity;

import java.util.Iterator;
import java.util.NoSuchElementException;
import lombok.Generated;
import net.minecraft.client.model.geom.ModelPart;

public final class PartIterator implements Iterator<ModelPart> {
    public final ModelPart[] parts;
    public int next;

    @Override
    public boolean hasNext() {
        return this.next < this.parts.length;
    }

    public ModelPart next() {
        if (this.next >= this.parts.length) {
            throw new NoSuchElementException();
        } else {
            return this.parts[this.next++];
        }
    }

    @Generated
    public PartIterator(ModelPart[] parts) {
        this.parts = parts;
    }
}
