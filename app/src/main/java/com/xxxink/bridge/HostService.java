package com.xxxink.bridge;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.util.*;
import fi.iki.elonen.NanoHTTPD;
public class HostService extends Service {
 NanoHTTPD server;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int f,int id){
 if(i==null||"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("host","Website hosting",NotificationManager.IMPORTANCE_LOW));
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,HostService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
 startForeground(8080,new Notification.Builder(this,"host").setSmallIcon(android.R.drawable.ic_menu_share).setContentTitle("XXX!NK Pocket Host").setContentText("Local web server on port 8080").setOngoing(true).addAction(0,"Stop",stop).build());
 if(server!=null)return START_NOT_STICKY;
 String path=getSharedPreferences("host",0).getString("root","");
 if(path.isEmpty()){stopSelf();return START_NOT_STICKY;}
 final File root=new File(path);
 server=new NanoHTTPD("127.0.0.1",8080){
 public Response serve(IHTTPSession s){
 try{
 if(s.getMethod()!=Method.GET&&s.getMethod()!=Method.HEAD)return newFixedLengthResponse(Response.Status.METHOD_NOT_ALLOWED,"text/plain","Read only");
 String uri=s.getUri();if("/_pocket/widgets.json".equals(uri)){Response config=newFixedLengthResponse(Response.Status.OK,"application/json",WidgetRegistry.config(HostService.this));config.addHeader("Cache-Control","no-store");return config;}if(uri==null||uri.contains("\\")||uri.contains("\u0000"))return denied();
 File file=new File(root,uri.replaceFirst("^/+","")).getCanonicalFile();
 if(file.isDirectory()){file=new File(file,"index.html").getCanonicalFile();if(!file.isFile()&&uri.equals("/"))file=new File(root,"studio/index.html").getCanonicalFile();}
 if(!file.getPath().startsWith(root.getCanonicalPath()+File.separator))return denied();
 String relative=file.getPath().substring(root.getCanonicalPath().length()+1);
 for(String part:relative.split("/"))if(part.startsWith("."))return denied();
 String name=file.getName().toLowerCase(Locale.ROOT);
 if(!name.matches(".*\\.(html|htm|css|js|json|png|jpg|jpeg|gif|webp|svg|ico|woff|woff2|ttf|pdf|mp4|webm|mp3|wav|txt|avif)$"))return denied();
 if(!file.isFile())return newFixedLengthResponse(Response.Status.NOT_FOUND,"text/plain","Not found");
 String mime=NanoHTTPD.getMimeTypeForFile(name);
 Response response=newFixedLengthResponse(Response.Status.OK,mime,new FileInputStream(file),file.length());response.addHeader("X-Content-Type-Options","nosniff");return response;
 }catch(Exception e){return newFixedLengthResponse(Response.Status.INTERNAL_ERROR,"text/plain","Unable to serve file");}}
 Response denied(){return newFixedLengthResponse(Response.Status.FORBIDDEN,"text/plain","Not public");}
 };
 try{server.start(5000,false);}catch(IOException e){stopSelf();}
 return START_NOT_STICKY;
 }
 public void onDestroy(){if(server!=null)server.stop();super.onDestroy();}
}