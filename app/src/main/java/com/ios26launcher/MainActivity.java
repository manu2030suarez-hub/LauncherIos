package com.ios26launcher;

import android.app.*;
import android.service.notification.StatusBarNotification;
import android.provider.Settings;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.net.Uri;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  FrameLayout frame;
  LinearLayout root, grid;
  ArrayList<AppInfo> apps=new ArrayList<>(), homeApps=new ArrayList<>();
  int page=0, pageCount=1;
  Handler handler=new Handler();
  TextView clock, date, pageDots, statusTime, statusRight;
  int white=Color.WHITE;

  static class AppInfo {
    String name,pkg; Drawable icon;
    AppInfo(String n,String p,Drawable d){name=n;pkg=p;icon=d;}
  }

  Runnable clockTick=new Runnable(){public void run(){
    String now=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());
    if(clock!=null) clock.setText(now);
    if(statusTime!=null) statusTime.setText(now);
    if(date!=null) date.setText(new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("es","UY")).format(new Date()));
    handler.postDelayed(this,15000);
  }};

  class GestureFrame extends FrameLayout {
    float startX,startY; boolean horizontal=false, vertical=false;
    GestureFrame(Context c){super(c);}
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
      if(e.getAction()==MotionEvent.ACTION_DOWN){startX=e.getX();startY=e.getY();horizontal=false;vertical=false;return false;}
      if(e.getAction()==MotionEvent.ACTION_MOVE){
        float dx=e.getX()-startX,dy=e.getY()-startY;
        if(startY<dp(72)&&dy>dp(42)&&dy>Math.abs(dx)*1.2f){vertical=true;return true;}
        if(Math.abs(dx)>dp(38)&&Math.abs(dx)>Math.abs(dy)*1.25f){horizontal=true;return true;}
      }
      return false;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
      if(e.getAction()==MotionEvent.ACTION_UP&&vertical){showNotificationShade();vertical=false;return true;}
      if(e.getAction()==MotionEvent.ACTION_UP&&horizontal){
        float dx=e.getX()-startX;
        if(pageCount>1){page=(page+(dx<0?1:pageCount-1))%pageCount;renderGrid();refreshDots();}
        horizontal=false;return true;
      }
      if(e.getAction()==MotionEvent.ACTION_CANCEL){horizontal=false;vertical=false;}
      return horizontal||vertical;
    }
  }

  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(Color.TRANSPARENT);
    getWindow().setNavigationBarColor(Color.TRANSPARENT);
    if(Build.VERSION.SDK_INT>=28){WindowManager.LayoutParams a=getWindow().getAttributes();a.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;getWindow().setAttributes(a);}
    loadApps();showHome();
  }

  void systemBars(){
    // Full-screen immersive launcher: Android status/navigation bars stay hidden.
    // A swipe from the top edge temporarily reveals system UI; swipe again for notifications.
    getWindow().getDecorView().setSystemUiVisibility(
      View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
      View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
      View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
      View.SYSTEM_UI_FLAG_FULLSCREEN |
      View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
      View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    );
  }

  int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
  int statusBarHeight(){
    int id=getResources().getIdentifier("status_bar_height","dimen","android");
    return id>0?getResources().getDimensionPixelSize(id):dp(24);
  }
  GradientDrawable glass(int color,int radius){
    GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
    d.setStroke(dp(1),0x45ffffff);return d;
  }
  LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
  TextView label(String s,float size,boolean bold){
    TextView t=new TextView(this);t.setText(s);t.setTextColor(white);t.setTextSize(size);
    t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(true);
    if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
  }

  void loadApps(){
    PackageManager pm=getPackageManager();
    Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);
    for(ResolveInfo r:pm.queryIntentActivities(q,0)){
      String p=r.activityInfo.packageName;
      if(!p.equals(getPackageName()))apps.add(new AppInfo(r.loadLabel(pm).toString(),p,r.loadIcon(pm)));
    }
    Collections.sort(apps,(a,b)->a.name.compareToIgnoreCase(b.name));
    String[] priority={"com.android.settings","com.samsung.android.settings","com.whatsapp","com.google.android.youtube","com.android.chrome","com.sec.android.app.sbrowser","com.google.android.gm","com.android.vending","com.google.android.apps.photos","com.google.android.apps.maps"};
    for(String p:priority)for(AppInfo a:apps)if(a.pkg.equals(p)&&!homeApps.contains(a))homeApps.add(a);
    for(AppInfo a:apps)if(!homeApps.contains(a))homeApps.add(a);
    pageCount=Math.max(1,(homeApps.size()+15)/16);
  }

  void launch(AppInfo a){
    try{Intent i=getPackageManager().getLaunchIntentForPackage(a.pkg);if(i!=null)startActivity(i);}catch(Exception ignored){}
  }

  void base(){
    systemBars();
    frame=new GestureFrame(this);
    GradientDrawable wallpaper=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      new int[]{0xff203c78,0xff5269a5,0xffa17eae,0xffe2a0b7,0xfff3c1bd});
    frame.setBackground(wallpaper);setContentView(frame);
    root=column();
    // The custom iOS-style status strip replaces Android's visible status bar.
    root.setPadding(dp(15),0,dp(15),0);
    frame.addView(root,new FrameLayout.LayoutParams(-1,-1));
    addIosStatusBar();
  }


  void addIosStatusBar(){
    FrameLayout bar=new FrameLayout(this);
    bar.setPadding(dp(8),0,dp(8),0);
    statusTime=label(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),14,true);
    statusTime.setGravity(Gravity.CENTER);
    FrameLayout.LayoutParams left=new FrameLayout.LayoutParams(dp(58),dp(29),Gravity.LEFT|Gravity.CENTER_VERTICAL);
    bar.addView(statusTime,left);
    statusRight=label("▮▮▮   Wi-Fi   ▰",12,true);
    statusRight.setGravity(Gravity.CENTER);
    FrameLayout.LayoutParams right=new FrameLayout.LayoutParams(dp(112),dp(29),Gravity.RIGHT|Gravity.CENTER_VERTICAL);
    bar.addView(statusRight,right);
    root.addView(bar,lp(-1,30));
  }


  FrameLayout shadeOverlay;

  void showNotificationShade(){
    if(shadeOverlay!=null)return;
    shadeOverlay=new FrameLayout(this);
    shadeOverlay.setBackgroundColor(0xee171923);
    LinearLayout panel=column();panel.setPadding(dp(20),dp(26),dp(20),dp(20));
    shadeOverlay.addView(panel,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout top=row();
    TextView heading=label("Notificaciones",25,true);
    heading.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    top.addView(heading,new LinearLayout.LayoutParams(0,dp(54),1));
    TextView close=label("⌄",30,true);top.addView(close,lp(42,54));
    close.setOnClickListener(v->closeShade());panel.addView(top,lp(-1,54));
    TextView day=label(new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("es","UY")).format(new Date()),14,false);
    day.setGravity(Gravity.LEFT|Gravity.CENTER);panel.addView(day,lp(-1,28));
    LinearLayout actions=row();actions.setPadding(0,dp(12),0,dp(12));
    TextView settings=label("⚙  Permiso de notificaciones",13,true);
    settings.setBackground(glass(0x35ffffff,22));actions.addView(settings,new LinearLayout.LayoutParams(0,dp(42),1));
    settings.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(Exception ignored){}});
    TextView clear=label("Borrar",14,true);clear.setBackground(glass(0x35ffffff,22));
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(42),1);cp.setMargins(dp(8),0,0,0);actions.addView(clear,cp);
    clear.setOnClickListener(v->{if(NotificationAccess.instance!=null){for(StatusBarNotification n:NotificationAccess.instance.getActiveNotifications())NotificationAccess.instance.cancelNotification(n.getKey());}closeShade();});
    panel.addView(actions,lp(-1,58));
    ScrollView scroll=new ScrollView(this);LinearLayout cards=column();cards.setPadding(0,dp(4),0,dp(8));scroll.addView(cards);
    panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    if(NotificationAccess.instance==null){
      TextView info=label("Para ver tus notificaciones reales, activa el acceso de notificaciones para iOS 26 Launcher.",15,false);
      info.setPadding(dp(12),dp(18),dp(12),dp(18));info.setBackground(glass(0x35ffffff,20));cards.addView(info,lp(-1,-2));
      TextView grant=label("Activar permiso",15,true);grant.setBackground(glass(0x55ffffff,22));cards.addView(grant,lp(-1,54));
      grant.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(Exception ignored){}});
    } else {
      StatusBarNotification[] ns=NotificationAccess.instance.getActiveNotifications();
      if(ns==null||ns.length==0){TextView empty=label("No hay notificaciones",17,false);cards.addView(empty,lp(-1,80));}
      else for(StatusBarNotification n:ns){
        Notification no=n.getNotification();CharSequence title=no.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence body=no.extras.getCharSequence(Notification.EXTRA_TEXT);String app=n.getPackageName();
        try{app=(String)getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(app,0));}catch(Exception ignored){}
        LinearLayout card=column();card.setPadding(dp(14),dp(10),dp(14),dp(10));card.setBackground(glass(0x38ffffff,19));
        TextView source=label(app,11,true);source.setGravity(Gravity.LEFT|Gravity.CENTER);
        TextView t=label(title==null?app:title.toString(),15,true);t.setGravity(Gravity.LEFT|Gravity.CENTER);
        TextView msg=label(body==null?"":body.toString(),13,false);msg.setGravity(Gravity.LEFT|Gravity.TOP);msg.setMaxLines(4);
        card.addView(source,lp(-1,20));card.addView(t,lp(-1,24));card.addView(msg,lp(-1,-2));
        LinearLayout.LayoutParams cardP=lp(-1,-2);cardP.bottomMargin=dp(9);cards.addView(card,cardP);
        card.setOnClickListener(v->{try{if(no.contentIntent!=null)no.contentIntent.send();}catch(Exception ignored){}closeShade();});
      }
    }
    TextView lock=label("Bloquear pantalla",14,true);lock.setBackground(glass(0x35ffffff,22));panel.addView(lock,lp(-1,44));lock.setOnClickListener(v->lockDevice());
    TextView done=label("Toca ⌄ para cerrar",12,false);panel.addView(done,lp(-1,35));
    frame.addView(shadeOverlay,new FrameLayout.LayoutParams(-1,-1));
  }
  void closeShade(){if(shadeOverlay!=null){frame.removeView(shadeOverlay);shadeOverlay=null;}}
  void lockDevice(){
    DevicePolicyManager dpm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);
    ComponentName admin=new ComponentName(this,LauncherAdminReceiver.class);
    if(dpm.isAdminActive(admin)){dpm.lockNow();return;}
    Intent intent=new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
    intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,admin);
    intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,"Permite que iOS 26 Launcher bloquee la pantalla cuando toques Bloquear pantalla.");
    startActivity(intent);
  }

  void showHome(){
    page=Math.min(page,pageCount-1);base();

    date=label("",15.5f,true);date.setGravity(Gravity.CENTER);
    LinearLayout.LayoutParams dateP=lp(-1,26);dateP.topMargin=dp(1);root.addView(date,dateP);

    clock=label("",65,false);clock.setTextSize(65);clock.setGravity(Gravity.CENTER);
    clock.setSingleLine(true);clock.setIncludeFontPadding(false);
    LinearLayout.LayoutParams clockP=lp(-1,82);clockP.topMargin=dp(-2);root.addView(clock,clockP);

    // iOS-inspired medium widgets: weather and Find My.
    LinearLayout widgets=row();widgets.setGravity(Gravity.CENTER);widgets.setPadding(0,0,0,0);
    LinearLayout weather=column();weather.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    weather.setPadding(dp(13),dp(9),dp(8),dp(8));weather.setBackground(glass(0x55ffffff,23));
    TextView weatherPlace=label("MONTEVIDEO",10,true);weatherPlace.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    TextView weatherTemp=label("—°",38,false);weatherTemp.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    TextView weatherDesc=label("Clima de hoy",12,false);weatherDesc.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    weather.addView(weatherPlace,lp(-1,19));weather.addView(weatherTemp,lp(-1,47));weather.addView(weatherDesc,lp(-1,21));
    LinearLayout.LayoutParams weatherP=new LinearLayout.LayoutParams(0,dp(103),1);
    weatherP.setMargins(dp(1),dp(5),dp(5),dp(8));widgets.addView(weather,weatherP);
    weather.setOnClickListener(v->openWeather());

    LinearLayout find=column();find.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    find.setPadding(dp(12),dp(9),dp(8),dp(8));find.setBackground(glass(0x55ffffff,23));
    TextView findIcon=label("⌖",31,true);findIcon.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    TextView findTitle=label("Buscar",15,true);findTitle.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    TextView findSub=label("Dispositivos",10,false);findSub.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
    find.addView(findIcon,lp(-1,43));find.addView(findTitle,lp(-1,20));find.addView(findSub,lp(-1,17));
    LinearLayout.LayoutParams findP=new LinearLayout.LayoutParams(0,dp(103),1);
    findP.setMargins(dp(5),dp(5),dp(1),dp(8));widgets.addView(find,findP);
    find.setOnClickListener(v->openFindMy());
    root.addView(widgets,lp(-1,111));

    LinearLayout search=row();search.setGravity(Gravity.CENTER);
    search.setBackground(glass(0x38ffffff,22));
    TextView searchText=label("⌕     Buscar",15,false);search.addView(searchText);
    LinearLayout.LayoutParams sp=lp(-1,38);sp.setMargins(dp(2),0,dp(2),dp(5));root.addView(search,sp);
    search.setOnClickListener(v->showLibrary());

    grid=column();grid.setGravity(Gravity.CENTER);
    root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));renderGrid();

    pageDots=label(dots(),12,true);root.addView(pageDots,lp(-1,19));

    LinearLayout dock=row();dock.setGravity(Gravity.CENTER);
    dock.setPadding(dp(10),dp(5),dp(10),dp(5));dock.setBackground(glass(0x72ffffff,31));
    String[][] groups={
      {"com.android.dialer","com.google.android.dialer","com.samsung.android.dialer"},
      {"com.android.mms","com.google.android.apps.messaging","com.samsung.android.messaging"},
      {"com.android.chrome","com.sec.android.app.sbrowser"},
      {"com.android.camera2","com.sec.android.app.camera","com.samsung.android.camera"}
    };
    for(String[] group:groups){
      AppInfo a=find(group);
      if(a==null){View blank=new View(this);dock.addView(blank,new LinearLayout.LayoutParams(0,dp(52),1));continue;}
      ImageView icon=new ImageView(this);icon.setImageDrawable(a.icon);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
      LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,dp(52),1);
      ip.setMargins(dp(5),0,dp(5),0);dock.addView(icon,ip);icon.setOnClickListener(v->launch(a));
    }
    LinearLayout.LayoutParams dockP=lp(-1,68);dockP.setMargins(dp(5),dp(1),dp(5),dp(3));root.addView(dock,dockP);
    handler.removeCallbacks(clockTick);handler.post(clockTick);
  }

  void openWeather(){
    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q=clima+Montevideo+Uruguay")));}catch(Exception ignored){}
  }

  void openFindMy(){
    String[] packages={"com.google.android.apps.adm","com.google.android.apps.findmydevice"};
    for(String p:packages){
      try{Intent i=getPackageManager().getLaunchIntentForPackage(p);if(i!=null){startActivity(i);return;}}catch(Exception ignored){}
    }
    try{startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));}catch(Exception ignored){}
  }

  AppInfo find(String[] ids){
    for(String id:ids)for(AppInfo a:apps)if(a.pkg.equals(id))return a;return null;
  }
  String dots(){String s="";for(int i=0;i<pageCount;i++)s+=i==page?"●  ":"○  ";return s;}
  void refreshDots(){if(pageDots!=null)pageDots.setText(dots());}

  void renderGrid(){
    if(grid==null)return;grid.removeAllViews();
    int start=page*16,end=Math.min(start+16,homeApps.size());
    for(int k=start;k<end;k+=4){
      LinearLayout line=row();line.setGravity(Gravity.CENTER);
      for(int j=k;j<Math.min(k+4,end);j++){
        AppInfo a=homeApps.get(j);LinearLayout cell=column();cell.setGravity(Gravity.CENTER);
        ImageView im=new ImageView(this);im.setImageDrawable(a.icon);im.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cell.addView(im,lp(58,58));
        TextView name=label(a.name,10.5f,false);name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);cell.addView(name,lp(-1,19));
        line.addView(cell,new LinearLayout.LayoutParams(0,dp(81),1));
        cell.setOnClickListener(v->launch(a));
      }
      grid.addView(line,lp(-1,81));
    }
  }

  void showLibrary(){
    base();TextView title=label("Biblioteca de apps",25,true);root.addView(title,lp(-1,58));
    EditText search=new EditText(this);search.setSingleLine(true);search.setTextColor(white);
    search.setHintTextColor(0xccffffff);search.setHint("⌕  Buscar");
    search.setBackground(glass(0x48ffffff,24));root.addView(search,lp(-1,46));
    GridView list=new GridView(this);list.setNumColumns(4);list.setVerticalSpacing(dp(8));
    list.setAdapter(new AppAdapter(apps));root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
    list.setOnItemClickListener((p,v,pos,id)->launch((AppInfo)p.getItemAtPosition(pos)));
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence s,int st,int c,int a){}
      public void onTextChanged(CharSequence s,int st,int before,int count){
        ArrayList<AppInfo> filtered=new ArrayList<>();
        for(AppInfo a:apps)if(a.name.toLowerCase().contains(s.toString().toLowerCase()))filtered.add(a);
        list.setAdapter(new AppAdapter(filtered));
      }
      public void afterTextChanged(Editable e){}
    });
    TextView back=label("●   Volver al inicio",15,true);root.addView(back,lp(-1,48));
    back.setOnClickListener(v->showHome());
  }

  class AppAdapter extends BaseAdapter{
    ArrayList<AppInfo> data;AppAdapter(ArrayList<AppInfo>d){data=d;}
    public int getCount(){return data.size();}
    public Object getItem(int p){return data.get(p);}
    public long getItemId(int p){return p;}
    public View getView(int p,View old,android.view.ViewGroup parent){
      AppInfo a=data.get(p);LinearLayout c=column();c.setGravity(Gravity.CENTER);
      ImageView im=new ImageView(MainActivity.this);im.setImageDrawable(a.icon);c.addView(im,lp(52,52));
      TextView t=label(a.name,10.5f,false);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);
      c.addView(t,lp(-1,34));return c;
    }
  }

  void showControl(){
    base();root.addView(label("Centro de control",26,true),lp(-1,65));
    String[][] names={{"✈","Modo avión"},{"◉","Wi-Fi"},{"ᛒ","Bluetooth"},{"☾","No molestar"},{"☼","Brillo"},{"▣","Pantalla"}};
    for(int i=0;i<names.length;i+=2){
      LinearLayout line=row();
      for(int j=i;j<Math.min(i+2,names.length);j++){
        TextView tile=label(names[j][0]+"\n"+names[j][1],18,true);
        tile.setBackground(glass(0x65ffffff,25));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(100),1);
        p.setMargins(dp(5),dp(5),dp(5),dp(5));line.addView(tile,p);
        String action=names[j][1];tile.setOnClickListener(v->openSetting(action));
      }
      root.addView(line,lp(-1,110));
    }
    TextView back=label("Volver al inicio",16,true);root.addView(back,lp(-1,55));
    back.setOnClickListener(v->showHome());
  }

  void openSetting(String a){
    try{
      String action=android.provider.Settings.ACTION_SETTINGS;
      if(a.equals("Wi-Fi"))action=android.provider.Settings.ACTION_WIFI_SETTINGS;
      else if(a.equals("Bluetooth"))action=android.provider.Settings.ACTION_BLUETOOTH_SETTINGS;
      else if(a.equals("Pantalla")||a.equals("Brillo"))action=android.provider.Settings.ACTION_DISPLAY_SETTINGS;
      else if(a.equals("Modo avión"))action=android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS;
      startActivity(new Intent(action));
    }catch(Exception ignored){}
  }

  @Override public void onBackPressed(){if(shadeOverlay!=null){closeShade();return;}showHome();}
  @Override protected void onDestroy(){handler.removeCallbacks(clockTick);super.onDestroy();}
}