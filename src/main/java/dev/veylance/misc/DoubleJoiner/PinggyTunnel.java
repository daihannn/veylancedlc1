package dev.veylance.misc.DoubleJoiner;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;


public final class PinggyTunnel {
    static final int DEFAULT_LIFETIME_SECONDS=3600;
    public record Event(long generation,String type,String address,String message,long expiresAt) {}
    private static final String PREFIX="VEYLANCE_PINGGY ";
    private final Path runtime;
    private final int lifetimeSeconds;
    private Session current;
    private long generation;
    private static final class Session {
        final long generation;
        final Path stop;
        volatile Process process;
        volatile boolean cancelled;
        Session(long generation,Path stop){this.generation=generation;this.stop=stop;}
    }

    public PinggyTunnel(Path runtime){this(runtime,DEFAULT_LIFETIME_SECONDS);}
    PinggyTunnel(Path runtime,int lifetimeSeconds){
        if(lifetimeSeconds<1||lifetimeSeconds>3600)throw new IllegalArgumentException("Tunnel lifetime must be 1–3600 seconds");
        this.runtime=runtime.toAbsolutePath().normalize();this.lifetimeSeconds=lifetimeSeconds;
    }
    public synchronized boolean active(){return current!=null;}
    public synchronized long start(int port,Consumer<Event> listener){
        if(current!=null)return 0;
        if(port<1024||port>65535)throw new IllegalArgumentException("Invalid guest port");
        var session=new Session(++generation,runtime.resolve("stop-"+UUID.randomUUID()+".txt"));
        current=session;
        Thread.ofVirtual().name("DoubleJoiner-Pinggy").start(()->run(session,port,listener));
        return session.generation;
    }
    public void stop(){
        Session session;
        synchronized(this){session=current;if(session==null||session.cancelled)return;session.cancelled=true;}
        try{Files.createDirectories(runtime);Files.writeString(session.stop,"stop",StandardCharsets.UTF_8);}
        catch(IOException ignored){}
        Thread.ofVirtual().name("DoubleJoiner-Pinggy-stop").start(()->{
            var child=session.process;
            if(child==null)return;
            try{if(child.waitFor(4,TimeUnit.SECONDS))return;}catch(InterruptedException e){Thread.currentThread().interrupt();}
            child.descendants().forEach(p->p.destroyForcibly());child.destroyForcibly();
        });
    }
    private synchronized boolean isCurrent(Session session){return current==session&&!session.cancelled;}
    private void run(Session session,int port,Consumer<Event> listener){
        boolean reportedError=false,reportedStop=false;
        try{
            Files.createDirectories(runtime);
            var script=runtime.resolve("Start-Pinggy.ps1");
            try(var source=PinggyTunnel.class.getResourceAsStream("/assets/veylance/doublejoin/Start-Pinggy.ps1")){
                if(source==null)throw new IOException("В сборке отсутствует скрипт Pinggy");
                Files.write(script,source.readAllBytes());
            }
            if(!isCurrent(session))return;
            String windows=System.getenv("WINDIR");
            if(windows==null)throw new IOException("Автотуннель пока поддерживает Windows");
            var powershell=Path.of(windows,"System32","WindowsPowerShell","v1.0","powershell.exe");
            var builder=new ProcessBuilder(powershell.toString(),"-NoProfile","-NonInteractive","-ExecutionPolicy","Bypass",
                "-File",script.toString(),"-LocalPort",Integer.toString(port),"-RuntimeDirectory",runtime.toString(),
                "-StopFile",session.stop.toString(),"-OwnerPid",Long.toString(ProcessHandle.current().pid()),
                "-LifetimeSeconds",Integer.toString(lifetimeSeconds));
            builder.redirectErrorStream(true);
            Process child=builder.start();session.process=child;
            if(!isCurrent(session))Files.writeString(session.stop,"stop",StandardCharsets.UTF_8);
            try(var reader=child.inputReader(StandardCharsets.UTF_8)){
                String line;
                while((line=reader.readLine())!=null){
                    if(!line.startsWith(PREFIX)||line.length()>4096)continue;
                    var value=JsonParser.parseString(line.substring(PREFIX.length())).getAsJsonObject();
                    String type=value.get("type").getAsString();
                    if((type.equals("ready")||type.equals("starting"))&&!isCurrent(session))continue;
                    if(type.equals("error"))reportedError=true;
                    if(type.equals("stopped"))reportedStop=true;
                    listener.accept(new Event(session.generation,type,
                        value.has("address")?value.get("address").getAsString():"",
                        value.has("message")?value.get("message").getAsString():value.has("reason")?value.get("reason").getAsString():"",
                        value.has("expiresAt")?value.get("expiresAt").getAsLong():0));
                }
            }
            child.waitFor();
            if(!reportedStop&&!reportedError&&isCurrent(session))
                listener.accept(new Event(session.generation,"error","","Не удалось запустить PowerShell-скрипт Pinggy",0));
        }catch(Exception e){
            if(isCurrent(session))listener.accept(new Event(session.generation,"error","",e.getMessage()==null?e.toString():e.getMessage(),0));
        }finally{
            var child=session.process;
            if(child!=null&&child.isAlive()){child.descendants().forEach(p->p.destroyForcibly());child.destroyForcibly();}
            synchronized(this){if(current==session)current=null;}
            if(!reportedStop)listener.accept(new Event(session.generation,"stopped","","closed",0));
            try{Files.deleteIfExists(session.stop);}catch(IOException ignored){}
        }
    }
}
