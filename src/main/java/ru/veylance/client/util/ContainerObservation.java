package ru.veylance.client.util;

import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

public record ContainerObservation(RandomizableContainerBlockEntity container, MillisTimer observation) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText126((ContainerObservation)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum255((ContainerObservation)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public RandomizableContainerBlockEntity container() {
        Object instance = this;
        return (RandomizableContainerBlockEntity)(((ContainerObservation)instance).container);
        }

    public MillisTimer observation() {
        Object instance = this;
        return (MillisTimer)(((ContainerObservation)instance).observation);
        }

    private static String buildText126(ContainerObservation containerObservation) {
        return RecordSupport.toString(containerObservation, ContainerObservation.class, "container;observation", "1:container\n1:observation");
    }

    private static int calcNum255(ContainerObservation containerObservation) {
        return RecordSupport.hashCode(containerObservation, ContainerObservation.class, "container;observation", "1:container\n1:observation");
    }

    private static boolean evalCheck499(ContainerObservation containerObservation, Object obj) {
        return RecordSupport.equals(containerObservation, obj, ContainerObservation.class, "container;observation", "1:container\n1:observation");
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck499((ContainerObservation)instance, obj);
    }

}
