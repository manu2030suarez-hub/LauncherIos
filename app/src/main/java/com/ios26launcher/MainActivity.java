package com.ios26launcher;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root, body;
  ArrayList<AppInfo> apps = new ArrayList<>();
  int white=Color.WHITE;
  static class AppInfo { String name,pkg; android.graphics.drawable.Drawable icon; AppInfo(String n,String p,android.graphics.drawable.Drawable i){name=n;pkg=p;icon=i;} }

  public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(48,65,125));getWindow().setNavigationBarColor(Color.BLACK); loadApps(); home();}
  void loadApps(){
    PackageManager pm=getPackageManager(); Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);
    for(ResolveInfo r:pm.queryIntentActivities(q,0)){String p=r.activityInfo.packageName;if(!p.equals(getPackageName()))apps.add(new AppInfo(r.loadLabel(pm).toString(),p,r.loadIcon(pm)));}
    Collections.sort(apps,(a,b)->a.name.compareToIgnoreCase(b.name));
  }
  GradientDrawable bg(int c,int rad){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(rad);return d;}
  TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
  LinearLayout linear(boolean horizontal){LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?0:1);return l;}
  void frame(){root=linear(false);root.setPadding(16,12,16,10);root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff263c82,0xff7569a9,0xffd98ea8}));setContentView(root);}
  void home(){
    frame();
    LinearLayout status=linear(true);TextView time=label(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),14,white,true);status.addView(time,new LinearLayout.LayoutParams(0,34,1));status.addView(label("●  Wi-Fi  ▰",12,white,true));root.addView(status);
    root.addView(label(new SimpleDateFormat("EEEE, d MMMM",new Locale("es")).format(new Date()),14,white,false));
    root.addView(label(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),54,white,false),new LinearLayout.LayoutParams(-1,78));
    TextView widget=label("☀   Buen día\nTu espacio personal",17,white,true);widget.setBackground(bg(0x44ffffff,30));LinearLayout.LayoutParams w=new LinearLayout.LayoutParams(-1,82);w.setMargins(2,12,2,16);root.addView(widget,w);
    TextView search=label("⌕   Buscar",16,white,false);search.setBackground(bg(0x44ffffff,28));root.addView(search,new LinearLayout.LayoutParams(-1,46));search.setOnClickListener(v->library(""));
    body=linear(false);body.setGravity(Gravity.CENTER);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
    String[] picks={"com.android.settings","com.android.chrome","com.whatsapp","com.google.android.youtube","com.google.android.gm","com.android.vending","com.google.android.apps.photos","com.google.android.apps.maps"};
    for(int k=0;k<picks.length;k+=4){LinearLayout line=linear(true);for(int j=k;j<Math.min(k+4,picks.length);j++){AppInfo a=find(picks[j]);if(a==null)continue;LinearLayout cell=linear(false);cell.setGravity(Gravity.CENTER);ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);cell.addView(iv,new LinearLayout.LayoutParams(52,52));TextView n=label(a.name,10,white,true);n.setMaxLines(1);cell.addView(n);line.addView(cell,new LinearLayout.LayoutParams(0,82,1));cell.setOnClickListener(v->launch(a.pkg));}body.addView(line);}
    LinearLayout dock=linear(true);dock.setGravity(Gravity.CENTER);dock.setBackground(bg(0x66ffffff,34));String[] p={"com.google.android.dialer","com.google.android.apps.messaging","com.android.chrome","com.android.camera2"};String[] em={"☎","✉","🌐","📷"};for(int i=0;i<4;i++){final String pkg=p[i];TextView t=label(em[i],26,white,true);dock.addView(t,new LinearLayout.LayoutParams(0,58,1));t.setOnClickListener(v->launch(pkg));}LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,66);dp.setMargins(2,10,2,4);root.addView(dock,dp);
    TextView dots=label("●   ●   ●",12,white,true);root.addView(dots);dots.setOnClickListener(v->library(""));
    root.setOnTouchListener(new View.OnTouchListener(){float y;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0)y=e.getY();if(e.getAction()==1&&e.getY()-y>70&&y<90){control();return true;}return true;}});
  }
  AppInfo find(String p){for(AppInfo a:apps)if(a.pkg.equals(p))return a;return null;}
  void launch(String p){try{Intent i=getPackageManager().getLaunchIntentForPackage(p);if(i!=null)startActivity(i);else Toast.makeText(this,"App no disponible",0).show();}catch(Exception e){}}
  void library(String initial){
    frame();LinearLayout top=linear(true);TextView title=label("Biblioteca de apps",24,white,true);title.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);top.addView(title,new LinearLayout.LayoutParams(0,54,1));TextView x=label("✕",22,white,true);top.addView(x,new LinearLayout.LayoutParams(44,54));x.setOnClickListener(v->home());root.addView(top);
    EditText input=new EditText(this);input.setSingleLine(true);input.setTextColor(white);input.setHintTextColor(0xccffffff);input.setHint("Buscar aplicaciones");input.setBackground(bg(0x44ffffff,25));root.addView(input,new LinearLayout.LayoutParams(-1,48));
    GridView grid=new GridView(this);grid.setNumColumns(4);grid.setVerticalSpacing(14);grid.setAdapter(new Adapter(apps));root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));grid.setOnItemClickListener((a,v,pos,id)->launch(((AppInfo)a.getItemAtPosition(pos)).pkg));
    input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){ArrayList<AppInfo> f=new ArrayList<>();for(AppInfo a:apps)if(a.name.toLowerCase().contains(s.toString().toLowerCase()))f.add(a);grid.setAdapter(new Adapter(f));}public void afterTextChanged(Editable e){}});
    input.setText(initial);
  }
  class Adapter extends BaseAdapter {ArrayList<AppInfo>d;Adapter(ArrayList<AppInfo>x){d=x;}public int getCount(){return d.size();}public Object getItem(int p){return d.get(p);}public long getItemId(int p){return p;}public View getView(int p,View old,android.view.ViewGroup par){AppInfo a=d.get(p);LinearLayout c=linear(false);c.setGravity(Gravity.CENTER);ImageView i=new ImageView(MainActivity.this);i.setImageDrawable(a.icon);c.addView(i,new LinearLayout.LayoutParams(48,48));TextView n=label(a.name,10,white,false);n.setMaxLines(2);c.addView(n,new LinearLayout.LayoutParams(-1,34));return c;}}
  void control(){
    frame();TextView title=label("Centro de control",25,white,true);title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);root.addView(title,new LinearLayout.LayoutParams(-1,70));
    String[][] a={{"✈","Modo avión","⚙","Ajustes"},{"◉","Wi-Fi","ᛒ","Bluetooth"},{"☾","No molestar","▣","Pantalla"}};
    for(String[] r:a){LinearLayout row=linear(true);for(int i=0;i<4;i+=2){TextView t=label(r[i]+"\n"+r[i+1],15,white,true);t.setBackground(bg(0x55ffffff,24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,94,1);p.setMargins(5,5,5,5);row.addView(t,p);String action=r[i+1];t.setOnClickListener(v->action(action));}root.addView(row);}
    TextView back=label("Volver al inicio",16,white,true);root.addView(back,new LinearLayout.LayoutParams(-1,64));back.setOnClickListener(v->home());
  }
  void action(String a){try{if(a.equals("Ajustes"))startActivity(new Intent(Settings.ACTION_SETTINGS));else if(a.equals("Wi-Fi"))startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));else if(a.equals("Bluetooth"))startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));else if(a.equals("Pantalla"))startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));else startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS));}catch(Exception e){Toast.makeText(this,"Acceso no disponible",0).show();}}
  @Override public void onBackPressed(){home();}
}
