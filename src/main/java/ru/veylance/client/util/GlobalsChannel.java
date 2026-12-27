package ru.veylance.client.util;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class GlobalsChannel implements AutoCloseable {
    public record Group(String code, String dimension, String name) {}
    public record State(double[] position, float hp, float maximum, int armor, float height, float width, String action) {
        boolean validState() {
            return valid(position) && hp >= 0 && hp <= 4096 && maximum >= 1 && maximum <= 4096
                && armor >= 0 && armor <= 1024 && height >= .1f && height <= 8 && width >= .1f && width <= 8
                && action != null && action.length() <= 12;
        }
    }
    private record Packet(String name, String code, String dimension, String token, double[] point, State state, String target, int anarchy) {}
    private final String token = java.util.UUID.randomUUID().toString();
    private record PlayerEntry(String name, State state, int ttl, int anarchy) {}
    public record Peer(String name, State state, long expires, int anarchy) {}
    private record Entry(String name, double[] point, int ttl, String target, int anarchy) {}
    private record Reply(List<Entry> marks, List<PlayerEntry> peers, int online, String error) {}
    private record Aim(double[] point, String target, int anarchy) {}
    public volatile int anarchy = -1;
    private volatile State local;
    private volatile long updated;
    private volatile List<Peer> peers = List.of();
    public List<Peer> peers() { return peers; }
    public void update(State state) {
        local = state.validState() ? state : null;
        updated = System.nanoTime();
    }
    public record Mark(String name, double x, double y, double z, long expires, String target, int anarchy) {}
    public final Group group;
    private final ArrayBlockingQueue<Aim> outgoing = new ArrayBlockingQueue<>(1);
    private final Thread worker;
    private volatile boolean closed;
    private volatile List<Mark> marks = List.of();
    private volatile String status = "Подключение…";
    private volatile int online;
    private long nextSend;

    public GlobalsChannel(Group group) {
        this.group = group;
        worker = Thread.ofPlatform().daemon().name("Veylance Globals").unstarted(this::run);
        worker.start();
    }

    public List<Mark> marks() { return marks; }
    public String status() { return status; }
    public int online() { return online; }

    private static boolean valid(double[] p) {
        return p != null && p.length == 3 && Math.abs(p[0]) <= 30000000 &&
            Math.abs(p[1]) <= 4096 && Math.abs(p[2]) <= 30000000;
    }

    public boolean send(double x, double y, double z) {
        return send(x,y,z,"");
    }

    public boolean send(double x, double y, double z, String target) {
        double[] p = {x, y, z};
        long now = System.nanoTime();
        if (closed || online == 0 || !valid(p) || (nextSend != 0 && now - nextSend < 0)
                || !outgoing.offer(new Aim(p,target,anarchy))) return false;
        nextSend = now + 700_000_000L;
        return true;
    }

    private void run() {
        while (!closed) {
            try {
                while (!closed) {
                    Aim aim = outgoing.poll(250, TimeUnit.MILLISECONDS);
                    if (closed) return;
                    long start;
                    Reply reply;
                    try (var connection = new ChatConnection(8444)) {
                        if (closed) return;
                        start = System.nanoTime();
                        var packet = new Packet(group.name, group.code, group.dimension, token, aim == null ? null : aim.point,
                            start - updated < 1_000_000_000L ? local : null,
                            aim == null ? "" : aim.target, aim == null ? anarchy : aim.anarchy);
                        reply = connection.exchange(packet, Reply.class);
                    }
                    if (closed) return;
                    if (reply.error != null) throw new IOException("occupied");
                    if (reply.marks == null || reply.online < 1 || reply.online > 24 ||
                            reply.marks.size() > reply.online) throw new IOException("invalid reply");
                    var receivedMarks = reply.marks.stream()
                        .filter(e -> e != null && valid(e.point) && e.name != null && e.name.length() <= 32
                            && e.ttl > 0 && e.ttl <= 6000)
                        .map(e -> new Mark(e.name, e.point[0], e.point[1], e.point[2],
                            start + 60_000_000_000L, e.target == null ? "" : e.target, e.anarchy)).toList();
                    if (!receivedMarks.isEmpty()) {
                        var merged = new java.util.ArrayList<Mark>(marks);
                        for (Mark mark : receivedMarks) {
                            merged.removeIf(old -> old.name().equalsIgnoreCase(mark.name()));
                            merged.add(mark);
                        }
                        if (merged.size() > 3) merged = new java.util.ArrayList<>(merged.subList(merged.size() - 3, merged.size()));
                        marks = java.util.List.copyOf(merged);
                    }
                    if (reply.peers == null || reply.peers.size() >= reply.online) throw new IOException("invalid peers");
                    peers = reply.peers.stream().filter(p -> p != null && p.name != null && p.name.length() <= 32
                        && p.state != null && p.state.validState() && p.ttl > 0 && p.ttl <= 2000)
                        .map(p -> new Peer(p.name, p.state, start + p.ttl * 1_000_000L, p.anarchy)).toList();
                    status = "В группе: " + reply.online;
                    online = reply.online;
                }
            } catch (InterruptedException interrupted) {
                return;
            } catch (Exception failure) {
                online = 0;
                outgoing.clear();
                marks = List.of();
                peers = List.of();
                status = "occupied".equals(failure.getMessage()) ? "Ник занят или группа заполнена" : "Нет связи с VDS";
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException interrupted) {
                    return;
                }
            }
        }
    }

    public void close() {
        closed = true;
        worker.interrupt();
    }
}
