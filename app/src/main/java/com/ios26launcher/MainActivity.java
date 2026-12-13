package com.ios26launcher;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root, body;
  ArrayList<AppInfo> apps = new ArrayList<>();
  int white=Color.WHITE;
  static class AppInfo { String name,pkg; Drawable icon; AppInfo(String n,String p,Drawable i){name=n;pkg=p;icon=i;} }

  public void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(0xff252c58);
    getWindow().setNavigationBarColor(Color.BLACK);
    getWindow().getDecorView().setSystemUiVisibility(0);
    loadApps(); home();
  }
  void loadApps(){
    apps.clear(); PackageManager pm=getPackageManager();
    Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);
    for(ResolveInfo r:pm.queryIntentActivities(q,0)){
      String p=r.activityInfo.packageName;
      if(!p.equals(getPackageName())) apps.add(new AppInfo(r.loadLabel(pm).toString(),p,r.loadIcon(pm)));
    }
    Collections.sort(apps,(a,b)->a.name.compareToIgnoreCase(b.name));
  }
  GradientDrawable bg(int c,int rad){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(rad);d.setStroke(1,0x30ffffff);return d;}
  TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
  LinearLayout linear(boolean horizontal){LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?0:1);return l;}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
  void frame(){
    root=linear(false);root.setPadding(17,8,17,9);
    GradientDrawable wallpaper=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff283b78,0xff55599b,0xff9675b0,0xffd58eae,0xffe9a9b5});
    root.setBackground(wallpaper);setContentView(root);
  }
  String time(){return new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());}
  String date(){return new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("es","UY")).format(new Date());}
  void home(){
    frame();
    LinearLayout top=linear(true);top.setGravity(Gravity.CENTER_VERTICAL);
    TextView small=label(time(),14,white,true);small.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    top.addView(small,new LinearLayout.LayoutParams(0,34,1));
    top.addView(label("●  Wi-Fi  ▰",13,white,true));root.addView(top);
    root.addView(label(date(),17,white,false),lp(-1,30));
    TextView clock=label(time(),65,white,false);clock.setLetterSpacing(0.04f);root.addView(clock,lp(-1,82));
    TextView widget=label("☀️  Buen día\nTu espacio personal",19,white,true);
    widget.setBackground(bg(0x55ffffff,30));LinearLayout.LayoutParams wp=lp(-1,76);wp.setMargins(0,5,0,13);root.addView(widget,wp);
    TextView search=label("⌕   Buscar",17,white,false);search.setBackground(bg(0x55ffffff,28));root.addView(search,lp(-1,46));
    search.setOnClickListener(v->library(""));
    body=linear(false);body.setGravity(Gravity.CENTER);body.setPadding(0,0,0,8);
    root.addView(body,new LinearLayout.LayoutParams(-1,0,1));

    // Mostrar aplicaciones reales instaladas; no depender de una lista fija de paquetes.
    ArrayList<AppInfo> featured=new ArrayList<>();
    String[] preferred={"com.android.settings","com.samsung.android.settings","com.android.chrome","com.sec.android.app.sbrowser","com.whatsapp","com.google.android.youtube","com.google.android.gm","com.android.vending","com.google.android.apps.photos","com.google.android.apps.maps"};
    for(String p:preferred){AppInfo a=find(p);if(a!=null&&!featured.contains(a))featured.add(a);}
    for(AppInfo a:apps){if(featured.size()>=20)break;if(!featured.contains(a))featured.add(a);}
    int count=Math.min(16,featured.size());
    for(int k=0;k<count;k+=4){
      LinearLayout line=linear(true);line.setGravity(Gravity.CENTER);
      for(int j=k;j<Math.min(k+4,count);j++){
        AppInfo a=featured.get(j);LinearLayout cell=linear(false);cell.setGravity(Gravity.CENTER);
        ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cell.addView(iv,lp(55,55));
        TextView n=label(a.name,11,white,true);n.setMaxLines(1);n.setEllipsize(android.text.TextUtils.TruncateAt.END);
        cell.addView(n,lp(-1,22));
        line.addView(cell,new LinearLayout.LayoutParams(0,88,1));
        cell.setOnClickListener(v->launch(a.pkg));
      }
      body.addView(line);
    }
    LinearLayout dock=linear(true);dock.setGravity(Gravity.CENTER);dock.setPadding(7,5,7,5);
    dock.setBackground(bg(0x66ffffff,38));
    AppInfo[] dockApps={findFirst(new String[]{"com.android.dialer","com.google.android.dialer","com.samsung.android.dialer"}),
      findFirst(new String[]{"com.android.mms","com.google.android.apps.messaging","com.samsung.android.messaging"}),
      findFirst(new String[]{"com.android.chrome","com.sec.android.app.sbrowser"}),
      findFirst(new String[]{"com.android.camera2","com.sec.android.app.camera","com.samsung.android.camera"})};
    for(AppInfo a:dockApps){
      if(a==null){View spacer=new View(this);dock.addView(spacer,new LinearLayout.LayoutParams(0,54,1));continue;}
      ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
      dock.addView(iv,new LinearLayout.LayoutParams(0,54,1));iv.setOnClickListener(v->launch(a.pkg));
    }
    LinearLayout.LayoutParams dp=lp(-1,66);dp.setMargins(0,4,0,2);root.addView(dock,dp);
    TextView dots=label("●   ●   ●",12,white,true);root.addView(dots,lp(-1,24));dots.setOnClickListener(v->library(""));
    root.setOnTouchListener(new View.OnTouchListener(){float y;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0)y=e.getY();if(e.getAction()==1&&y-e.getY()>70&&y<100){control();return true;}return true;}});
  }
  AppInfo find(String p){for(AppInfo a:apps)if(a.pkg.equals(p))return a;return null;}
  AppInfo findFirst(String[] ps){for(String p:ps){AppInfo a=find(p);if(a!=null)return a;}return null;}
  void launch(String p){try{Intent i=getPackageManager().getLaunchIntentForPackage(p);if(i!=null)startActivity(i);else Toast.makeText(this,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}catch(Exception e){}}
  void library(String initial){
    frame();LinearLayout top=linear(true);TextView title=label("Biblioteca de apps",24,white,true);title.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);top.addView(title,new LinearLayout.LayoutParams(0,54,1));TextView x=label("✕",22,white,true);top.addView(x,lp(44,54));x.setOnClickListener(v->home());root.addView(top);
    EditText input=new EditText(this);input.setSingleLine(true);input.setTextColor(white);input.setHintTextColor(0xccffffff);input.setHint("Buscar aplicaciones");input.setBackground(bg(0x44ffffff,25));root.addView(input,lp(-1,48));
    GridView grid=new GridView(this);grid.setNumColumns(4);grid.setVerticalSpacing(14);grid.setAdapter(new Adapter(apps));root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));grid.setOnItemClickListener((a,v,pos,id)->launch(((AppInfo)a.getItemAtPosition(pos)).pkg));
    input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){ArrayList<AppInfo> f=new ArrayList<>();for(AppInfo a:apps)if(a.name.toLowerCase().contains(s.toString().toLowerCase()))f.add(a);grid.setAdapter(new Adapter(f));}public void afterTextChanged(Editable e){}});
    input.setText(initial);
  }
  class Adapter extends BaseAdapter {ArrayList<AppInfo>d;Adapter(ArrayList<AppInfo>x){d=x;}public int getCount(){return d.size();}public Object getItem(int p){return d.get(p);}public long getItemId(int p){return p;}public View getView(int p,View old,android.view.ViewGroup par){AppInfo a=d.get(p);LinearLayout c=linear(false);c.setGravity(Gravity.CENTER);ImageView i=new ImageView(MainActivity.this);i.setImageDrawable(a.icon);c.addView(i,lp(52,52));TextView n=label(a.name,10,white,false);n.setMaxLines(2);c.addView(n,lp(-1,36));return c;}}
  void control(){
    frame();TextView title=label("Centro de control",25,white,true);title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);root.addView(title,lp(-1,70));
    String[][] a={{"✈","Modo avión","⚙","Ajustes"},{"◉","Wi-Fi","ᛒ","Bluetooth"},{"☾","No molestar","▣","Pantalla"}};
    for(String[] r:a){LinearLayout row=linear(true);for(int i=0;i<4;i+=2){TextView t=label(r[i]+"\n"+r[i+1],15,white,true);t.setBackground(bg(0x55ffffff,24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,94,1);p.setMargins(5,5,5,5);row.addView(t,p);String action=r[i+1];t.setOnClickListener(v->action(action));}root.addView(row);}
    TextView back=label("Volver al inicio",16,white,true);root.addView(back,lp(-1,64));back.setOnClickListener(v->home());
  }
  void action(String a){try{if(a.equals("Ajustes"))startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));else if(a.equals("Wi-Fi"))startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));else if(a.equals("Bluetooth"))startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));else if(a.equals("Pantalla"))startActivity(new Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS));else startActivity(new Intent(android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS));}catch(Exception e){Toast.makeText(this,"Acceso no disponible",Toast.LENGTH_SHORT).show();}}
  @Override public void onBackPressed(){home();}
}
