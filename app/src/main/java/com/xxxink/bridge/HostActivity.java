package com.xxxink.bridge;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.util.zip.*;

public class HostActivity extends Activity {
 TextView status;
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,24,24,24);setContentView(l);
 status=new TextView(this);status.setText("XXX!NK Pocket Host\nImport the Webspace ZIP, then start hosting. Local origin: http://127.0.0.1:8080. Public HTTPS requires a separate tunnel.");l.addView(status);
 button(l,"Import Webspace ZIP",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 button(l,"Start hosting",()->startForegroundService(new Intent(this,HostService.class)));
 button(l,"Stop hosting",()->stopService(new Intent(this,HostService.class)));
 button(l,"Website widgets",()->WidgetRegistry.show(this));
 button(l,"Help",()->new AlertDialog.Builder(this).setMessage("Only imported public website files are served. PHP is not executed. Keep the phone online. A separate authenticated tunnel must connect your domain to port 8080.").setPositiveButton("OK",null).show());
 if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);
 }
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());l.addView(b);}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req!=1||res!=RESULT_OK||data==null)return;stopService(new Intent(this,HostService.class));status.setText("Importing...");new Thread(()->{File stage=new File(getFilesDir(),"site-stage-"+System.nanoTime());stage.mkdirs();try(ZipInputStream z=new ZipInputStream(getContentResolver().openInputStream(data.getData()))){ZipEntry e;long total=0;int count=0;byte[] buf=new byte[65536];while((e=z.getNextEntry())!=null){if(++count>50000)throw new IOException("Too many files");File f=new File(stage,e.getName());if(!f.getCanonicalPath().startsWith(stage.getCanonicalPath()+File.separator))throw new IOException("Unsafe ZIP path");if(e.isDirectory()){f.mkdirs();continue;}f.getParentFile().mkdirs();try(FileOutputStream o=new FileOutputStream(f)){int n;while((n=z.read(buf))!=-1){total+=n;if(total>2147483648L)throw new IOException("ZIP exceeds 2 GiB");o.write(buf,0,n);}}}File root=new File(stage,"xxxznx/public");if(!root.isDirectory())root=new File(stage,"public");if(!root.isDirectory())root=stage;getSharedPreferences("host",0).edit().putString("root",root.getCanonicalPath()).commit();runOnUiThread(()->status.setText("Imported. Start hosting. PHP pages require native replacements."));}catch(Exception ex){runOnUiThread(()->status.setText("Import failed: "+ex.getMessage()));}}).start();}
}