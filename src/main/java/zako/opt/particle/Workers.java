package zako.opt.particle;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntConsumer;
import lombok.Generated;
import zako.opt.cpu.CorePin;

public final class Workers {
    static final int COUNT = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() - 2));
    private static final AtomicInteger THREAD_ID = new AtomicInteger();
    private static final ExecutorService POOL = Executors.newFixedThreadPool(COUNT, ((ThreadFactory)((_p0) -> Workers.lmb_static_0(_p0))));

    public static Throwable run(int blocks, IntConsumer task) {
        Workers.Job job = new Workers.Job(blocks, task);

        for (int h = Math.min(COUNT, blocks - 1); h > 0; h--) {
            ExecutorService pool = POOL;
            Objects.requireNonNull(job);
            pool.execute(makeRunnable188(job));
        }

        job.run();

        while (job.completed.get() < blocks) {
            Thread.onSpinWait();
        }

        return job.error.get();
    }

    public static Workers.Stream stream(IntConsumer task) {
        Workers.Stream stream = new Workers.Stream(task);
        stream.start();
        return stream;
    }

    public static Workers.Stream idleStream(IntConsumer task) {
        return new Workers.Stream(task);
    }

    @Generated
    private Workers() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Thread lmb_static_0(Runnable r) {
        Thread t = new Thread(r, "zakoopt-worker-" + THREAD_ID.incrementAndGet());
        t.setDaemon(true);
        return t;
    }

    public static Runnable makeRunnable188(Workers.Job job) {
        return () -> { job.run(); };
    }

    private static final class Job {
        final int blocks;
        final IntConsumer task;
        final AtomicInteger next = new AtomicInteger();
        final AtomicInteger completed = new AtomicInteger();
        final AtomicReference<Throwable> error = new AtomicReference<>();

        Job(int blocks, IntConsumer task) {
            this.blocks = blocks;
            this.task = task;
        }

        void run() {
            CorePin.check();

            int b;
            while ((b = this.next.getAndIncrement()) < this.blocks) {
                try {
                    if (this.error.get() == null) {
                        this.task.accept(b);
                    }
                } catch (Throwable failure) {
                    this.error.compareAndSet(null, failure);
                } finally {
                    this.completed.incrementAndGet();
                }
            }
        }
    }

    public static final class Stream {
        final IntConsumer task;
        final AtomicInteger next = new AtomicInteger();
        final AtomicInteger completed = new AtomicInteger();
        final AtomicReference<Throwable> error = new AtomicReference<>();
        volatile int ready;
        volatile int total = -1;
        private boolean started;

        Stream(IntConsumer task) {
            this.task = task;
        }

        public void start() {
            if (!this.started) {
                this.started = true;

                for (int h = Workers.COUNT; h > 0; h--) {
                    Workers.POOL.execute(makeRunnable187(this));
                }
            }
        }

        public void publish(int count) {
            this.ready = count;
        }

        public Throwable finish(int count) {
            this.ready = count;
            this.total = count;
            this.work();

            while (this.completed.get() < count) {
                Thread.onSpinWait();
            }

            return this.error.get();
        }

        public Throwable await(int count) {
            this.ready = Math.max(this.ready, count);

            while (this.completed.get() < count) {
                int n = this.next.get();
                if (n < count && this.next.compareAndSet(n, n + 1)) {
                    this.runItem(n);
                } else {
                    Thread.onSpinWait();
                }
            }

            return this.error.get();
        }

        private void runItem(int n) {
            try {
                if (this.error.get() == null) {
                    this.task.accept(n);
                }
            } catch (Throwable failure) {
                this.error.compareAndSet(null, failure);
            } finally {
                this.completed.incrementAndGet();
            }
        }

        void work() {
            CorePin.check();

            while (true) {
                int n = this.next.get();
                if (n >= this.ready) {
                    int t = this.total;
                    if (t >= 0 && n >= t) {
                        return;
                    }

                    Thread.onSpinWait();
                } else if (this.next.compareAndSet(n, n + 1)) {
                    this.runItem(n);
                }
            }
        }

        public static Runnable makeRunnable187(Workers.Stream stream) {
            return new Workers.Stream.RunnableHandler4(stream);
        }

        public static final class RunnableHandler4 implements Runnable {
            private final Workers.Stream capture0;

            public RunnableHandler4(Workers.Stream stream) {
                this.capture0 = stream;
            }

            @Override
            public void run() {
                this.capture0.work();
            }
        }
    }
}
