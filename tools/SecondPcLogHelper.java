import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public final class SecondPcLogHelper {
    private static final int LOCAL_PORT = 39500, REMOTE_PORT = 38474;
    private static final Path DEFAULT_LOGS = Path.of(System.getProperty("user.home"), "AppData", "Roaming", ".tlauncher", "legacy", "Minecraft", "game", "logs").toAbsolutePath().normalize();
    public static void main(String[] args) throws Exception {
        Map<String,String> o=parse(args); String token=o.getOrDefault("token","").trim();
        Path logs=Path.of(o.getOrDefault("logs",DEFAULT_LOGS.toString())).toAbsolutePath().normalize();
        if(token.length()<16 || !Files.isDirectory(logs)) throw new IllegalArgumentException("logs path is missing: "+logs);
        Process ssh=new ProcessBuilder(o.getOrDefault("ssh","ssh"),"-N","-o","ExitOnForwardFailure=yes","-o","ServerAliveInterval=15","-o","ServerAliveCountMax=2","-i",o.getOrDefault("key","relay_ed25519"),"-o","UserKnownHostsFile="+o.getOrDefault("knownHosts","known_hosts"),"-o","StrictHostKeyChecking=yes","-R","0.0.0.0:"+REMOTE_PORT+":127.0.0.1:"+LOCAL_PORT,o.getOrDefault("user","veylance-relay")+"@"+o.getOrDefault("host","51.68.179.68")).inheritIO().start();
        Runtime.getRuntime().addShutdownHook(new Thread(()->ssh.destroy()));
        System.out.println("READY logs="+logs+" remotePort="+REMOTE_PORT);
        try(ServerSocket server=new ServerSocket(LOCAL_PORT,8,InetAddress.getLoopbackAddress())) { while(true) try(Socket c=server.accept()){handle(c,token,logs);} }
    }
    private static void handle(Socket s,String token,Path logs)throws IOException { s.setSoTimeout(5000); BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream())); BufferedWriter out=new BufferedWriter(new OutputStreamWriter(s.getOutputStream())); String line=in.readLine(); if(line==null||!line.startsWith("CLEAN ")&&!line.startsWith("REWRITE ")){out.write("ERR command\n");out.flush();return;} String[] parts=line.split(" ",4); if(parts.length<2||!java.security.MessageDigest.isEqual(token.getBytes(),parts[1].getBytes())){out.write("ERR auth\n");out.flush();return;} if(parts[0].equals("CLEAN")){int n=0;try(var paths=Files.walk(logs)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList()){if(p.equals(logs)||Files.isSymbolicLink(p))continue;if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)){Files.deleteIfExists(p);n++;}}}out.write("OK "+n+"\n");out.flush();return;} if(parts.length<4||parts[3].length()>256){out.write("ERR args\n");out.flush();return;} String[] replacement=parts[3].split(" ",2); if(replacement.length!=2){out.write("ERR args\n");out.flush();return;} int n=0; try(var paths=Files.walk(logs)){for(Path p:paths.toList()){String name=p.getFileName().toString().toLowerCase(Locale.ROOT);if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&(name.endsWith(".log")||name.endsWith(".txt")||name.endsWith(".json")||name.endsWith(".jsonl"))&&Files.size(p)<=8*1024*1024){String text=Files.readString(p);String changed=text.replace(replacement[0],replacement[1]);if(!changed.equals(text)){Files.writeString(p,changed);n++;}}}}out.write("OK "+n+"\n");out.flush(); }
    private static Map<String,String> parse(String[] a){Map<String,String>m=new HashMap<>();for(int i=0;i+1<a.length;i+=2)if(a[i].startsWith("--"))m.put(a[i].substring(2),a[i+1]);return m;}
}
