package dev.veylance.misc.DoubleJoiner;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class SecondPcLogCleaner {
    private static final int REMOTE_PORT=38474;
    private static final Path CONFIG=Minecraft.getInstance().gameDirectory.toPath().resolve("config/veylance/second-pc-helper.properties");
    private SecondPcLogCleaner(){}
    public static void clean(){String[] e=endpoint();if(e==null){notifyUser("Helper второго ПК не настроен");return;}new Thread(()->{try(Socket s=new Socket()){s.connect(new InetSocketAddress(e[0],REMOTE_PORT),4000);s.setSoTimeout(5000);var out=new BufferedWriter(new OutputStreamWriter(s.getOutputStream(),StandardCharsets.UTF_8));out.write("CLEAN "+e[1]+"\n");out.flush();String r=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8)).readLine();notifyUser(r!=null&&r.startsWith("OK ")?"Логи второго ПК очищены: "+r.substring(3)+" файлов":"Helper: "+r);}catch(IOException x){notifyUser("Helper второго ПК недоступен: "+x.getMessage());}},"veylance-second-pc-clean").start();}
    public static void rewriteServerLog(){String[] e=endpoint(),a=DoubleJoiner.vdsAddress().split(":",2);if(e==null||a.length!=2){notifyUser("Сначала запусти VDS и helper второго ПК");return;}new Thread(()->{try(Socket s=new Socket()){s.connect(new InetSocketAddress(e[0],REMOTE_PORT),4000);s.setSoTimeout(5000);var out=new BufferedWriter(new OutputStreamWriter(s.getOutputStream(),StandardCharsets.UTF_8));out.write("REWRITE "+e[1]+" "+a[0]+":"+a[1]+" fountain.su:5565\n");out.flush();String r=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8)).readLine();notifyUser(r!=null&&r.startsWith("OK ")?"Логи второго ПК исправлены: "+r.substring(3)+" файлов":"Helper: "+r);}catch(IOException x){notifyUser("Helper второго ПК недоступен: "+x.getMessage());}},"veylance-second-pc-log-fix").start();}
    public static void copySetupCommand(){String[]e=endpoint();if(e==null){notifyUser("Не удалось создать токен helper");return;}Minecraft.getInstance().keyboardHandler.setClipboard("Start-SecondPcLogHelper.cmd "+e[1]);notifyUser("Команда helper скопирована");}
    public static void copyPowerShellFixCommand(){String address=DoubleJoiner.vdsAddress();if(address==null||address.isBlank()){notifyUser("Сначала открой VDS и дождись адреса");return;}var server=Minecraft.getInstance().getCurrentServer();String original=server==null||server.ip==null||server.ip.isBlank()?"play.funtime.su:25565":server.ip.strip();String command="$root=\"$env:APPDATA\\.tlauncher\\legacy\\Minecraft\\game\\logs\"; $old=\""+address+"\"; $new=\""+original+"\"; Get-ChildItem -LiteralPath $root -File | Where-Object { $_.Extension -in '.log','.txt','.json','.jsonl' } | ForEach-Object { $s=[IO.File]::ReadAllText($_.FullName); $n=$s.Replace($old,$new); if($n -ne $s){[IO.File]::WriteAllText($_.FullName,$n,(New-Object Text.UTF8Encoding($false)))}}";Minecraft.getInstance().keyboardHandler.setClipboard(command);notifyUser("PowerShell FixLog скопирован: "+address+" -> "+original);}
    private static String[] endpoint(){try{Properties p=new Properties();Files.createDirectories(CONFIG.getParent());if(Files.isRegularFile(CONFIG))try(var r=Files.newBufferedReader(CONFIG)){p.load(r);}if(!p.containsKey("token")){p.setProperty("host","51.68.179.68");p.setProperty("token",UUID.randomUUID().toString().replace("-",""));try(var w=Files.newBufferedWriter(CONFIG)){p.store(w,"Second PC helper");}}return new String[]{p.getProperty("host","51.68.179.68"),p.getProperty("token","")};}catch(IOException e){return null;}}
    private static void notifyUser(String t){Minecraft.getInstance().execute(()->Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal("[Safe Mode] "+t)));}
}
