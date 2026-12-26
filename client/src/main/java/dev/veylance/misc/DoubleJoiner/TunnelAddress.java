package dev.veylance.misc.DoubleJoiner;

import java.net.IDN;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


public record TunnelAddress(String host,int port) {
    public static TunnelAddress parse(String input){
        String text=input==null?"":input.strip();
        if(text.regionMatches(true,0,"tcp://",0,6))text=text.substring(6);
        int separator=text.lastIndexOf(':');
        if(separator<=0||separator==text.length()-1||text.chars().anyMatch(Character::isWhitespace))throw invalid();
        String host=text.substring(0,separator),number=text.substring(separator+1);
        if(host.startsWith("[")&&host.endsWith("]")){
            host=host.substring(1,host.length()-1);
            if(!host.matches("[0-9A-Fa-f:.]+")||!host.contains(":"))throw invalid();
        }else{
            if(host.contains(":")||host.contains("/")||host.contains("@")||host.contains("?")||host.contains("#"))throw invalid();
            try{host=IDN.toASCII(host,IDN.USE_STD3_ASCII_RULES).toLowerCase(java.util.Locale.ROOT);}catch(IllegalArgumentException e){throw invalid();}
            if(host.isEmpty()||host.length()>253)throw invalid();
        }
        if(!number.matches("[0-9]{1,5}"))throw invalid();
        int port=Integer.parseInt(number);if(port<1||port>65535)throw invalid();
        return new TunnelAddress(host,port);
    }
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Нужен полный адрес туннеля host:port. Копируй внешний адрес Pinggy вместе с его портом.");}
    public String address(){return (host.contains(":")?"["+host+"]":host)+":"+port;}
    public record Check(boolean reachable,String message){}

    public Check check(){
        InetAddress[] addresses;
        var lookup=new CompletableFuture<InetAddress[]>();
        Thread.ofVirtual().name("DoubleJoiner-tunnel-DNS").start(()->{
            try{lookup.complete(InetAddress.getAllByName(host));}catch(Exception e){lookup.completeExceptionally(e);}
        });
        try{addresses=lookup.get(4,TimeUnit.SECONDS);}
        catch(TimeoutException e){return new Check(false,"DNS не ответил при проверке туннеля. Адрес не скопирован; повтори проверку.");}
        catch(InterruptedException e){Thread.currentThread().interrupt();return new Check(false,"Проверка адреса отменена.");}
        catch(Exception e){return new Check(false,"Не удалось найти имя туннеля в DNS. Старый адрес Pinggy мог перестать действовать. Нажми «Сгенерировать адрес туннеля»; адрес не скопирован.");}
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(3);
        for(var ip:addresses){
            int remaining=(int)Math.max(1,TimeUnit.NANOSECONDS.toMillis(deadline-System.nanoTime()));
            if(System.nanoTime()>=deadline)break;
            try(var socket=new Socket()){socket.connect(new InetSocketAddress(ip,port),remaining);return new Check(true,"");}
            catch(Exception ignored){}
        }
        return new Check(false,"Имя найдено, но внешний порт туннеля недоступен. Проверь, что Pinggy запущен и скопирован его внешний порт. Адрес не скопирован.");
    }
}
