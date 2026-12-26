package ru.veylance.client.neuro;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import ru.veylance.client.util.Exceptions;

public final class NeuralTrainerWorker {
    private static final String TRAINER_RESOURCE_PREFIX = "assets/veylance/neuro/trainer/";

    private NeuralTrainerWorker() {
    }

    public static void train(String name_arg, int epochs, Consumer progress_arg, BiConsumer completion_arg) {
        Object name = name_arg;
        Object progress = progress_arg;
        Object completion = completion_arg;
        Runnable task = trainingTask((String)name, epochs, (Consumer)progress, (BiConsumer)completion);
        Thread thread = new Thread(task, "Veylance-Neuro-Trainer");
        thread.setDaemon(true);
        thread.start();
        }

    private static void lmb_train_0(String name_arg, int epochs, Consumer progress_arg, BiConsumer completion_arg) {
        Object name = name_arg;
        Object progress = progress_arg;
        Object completion = completion_arg;
        NeuralRotationModel.runTrainerProcessImpl(name, epochs, progress, completion);
        }

    private static Runnable trainingTask(String name, int epochs, Consumer progress, BiConsumer completion) {
        return makeReturn455(name, epochs, progress, completion);
    }

    private static String decodeText(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static Object readTrainerResourceImpl(Object resourceName) {
        try {
            try {
                Object obj = resourceName;
                ClassLoader classLoader = NeuralTrainerWorker.class.getClassLoader();
                String str = ("assets/veylance/neuro/trainer/" + resourceName);

                try (InputStream resourceAsStream = classLoader.getResourceAsStream(str)) {
                    if (resourceAsStream == null) {
                        String obj2 = ("В JAR нет тренера " + obj);
                        throw Exceptions.rethrow(new IllegalStateException(obj2));
                    } else {
                        byte[] obj3 = resourceAsStream.readAllBytes();
                        Charset utf8 = StandardCharsets.UTF_8;
                        return decodeText(obj3, utf8);
                    }
                }
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Runnable makeReturn455(String str, int i, Consumer consumer, BiConsumer biConsumer) {
        return () -> { NeuralTrainerWorker.writeValue551(str, i, consumer, biConsumer); };
    }

    public static void writeValue551(String str, int i, Consumer consumer, BiConsumer biConsumer) {
        lmb_train_0(str, i, consumer, biConsumer);
    }

}
