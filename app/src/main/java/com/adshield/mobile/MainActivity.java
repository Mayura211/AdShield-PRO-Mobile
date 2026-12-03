package com.adshield.mobile;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import org.json.*;
import org.mozilla.geckoview.*;
import java.util.*;

public class MainActivity extends Activity {
    private static GeckoRuntime runtime;
    private GeckoSession session;
    private GeckoView browser;
    private LinearLayout root, bar;
    private TextView status, address;
    private boolean ready=false, failed=false, canBack=false, full=false;
    private String currentUrl="", currentName="";
    private final int bg=0xff101d19, panel=0xff20342c, green=0xff70e4ac, fg=0xffedf7f1, muted=0xffaec6b9;
    private final ArrayList<Entry> entries=new ArrayList<>();
    private static class Entry { String name,url; Entry(String n,String u){name=n;url=u;} }
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);readEntries();home();initEngine();}
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
    private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));return d;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void pad(View v,int n){v.setPadding(dp(n),dp(n),dp(n),dp(n));}
    private Button button(String label,Runnable cb){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(fg);b.setBackground(shape(panel));b.setOnClickListener(v->cb.run());return b;}
    private void gap(LinearLayout l,int h){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
    private void readEntries(){String raw=getPreferences(0).getString("entries",null);if(raw!=null){try{JSONArray a=new JSONArray(raw);for(int i=0;i<a.length();i++){JSONObject e=a.getJSONObject(i);String u=e.getString("url");if(valid(u))entries.add(new Entry(e.getString("name"),u));}return;}catch(Exception ignored){entries.clear();}}
        entries.add(new Entry("YouTube","https://m.youtube.com/"));entries.add(new Entry("Facebook","https://m.facebook.com/"));entries.add(new Entry("Instagram","https://www.instagram.com/"));entries.add(new Entry("TikTok","https://www.tiktok.com/"));}
    private void save(){JSONArray a=new JSONArray();for(Entry e:entries){try{JSONObject o=new JSONObject();o.put("name",e.name);o.put("url",e.url);a.put(o);}catch(Exception ignored){}}getPreferences(0).edit().putString("entries",a.toString()).apply();}
    private boolean valid(String s){try{Uri u=Uri.parse(s);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&!u.getHost().isEmpty()&&u.getUserInfo()==null;}catch(Exception e){return false;}}
    private void initEngine(){ready=false;failed=false;updateStatus();try{if(runtime==null)runtime=GeckoRuntime.create(getApplicationContext());runtime.getWebExtensionController().ensureBuiltIn("resource://android/assets/extension/","mobile@adshield.local").then(ext->{runOnUiThread(()->{ready=ext!=null;failed=!ready;updateStatus();});return null;},err->{android.util.Log.e("AdShield", "Extension init failed", err);runOnUiThread(()->{failed=true;ready=false;updateStatus();});return null;});}catch(Exception e){android.util.Log.e("AdShield", "Runtime init failed", e);failed=true;updateStatus();}}
    private void updateStatus(){if(status!=null){status.setText(ready?"Filter extension installed • beta":failed?"Filtering initialization failed — tap to retry":"Starting filtering engine…");status.setTextColor(ready?green:muted);}}
    private void home(){closePage();root=column();root.setBackgroundColor(bg);pad(root,18);setContentView(root);TextView title=text("AdShield PRO",30,green);title.setTypeface(null,Typeface.BOLD);root.addView(title);root.addView(text("MOBILE  /  DIRECT CONNECTION",12,muted));gap(root,18);status=text("",15,green);pad(status,15);status.setBackground(shape(panel));status.setOnClickListener(v->{if(failed)initEngine();});root.addView(status);updateStatus();gap(root,18);root.addView(text("My web apps",20,fg));gap(root,10);
        ScrollView sc=new ScrollView(this);LinearLayout list=column();sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        for(int i=0;i<entries.size();i+=2){LinearLayout row=new LinearLayout(this);for(int j=i;j<Math.min(i+2,entries.size());j++){Entry e=entries.get(j);LinearLayout tile=column();pad(tile,18);tile.setBackground(shape(panel));TextView icon=text(e.name.substring(0,1).toUpperCase(Locale.ROOT),32,green);icon.setTypeface(null,Typeface.BOLD);tile.addView(icon);gap(tile,8);tile.addView(text(e.name,18,fg));tile.addView(text(Uri.parse(e.url).getHost(),11,muted));tile.setOnClickListener(v->open(e));tile.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle(e.name).setItems(new String[]{"Remove shortcut"},(d,w)->{entries.remove(e);save();home();}).show();return true;});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(0,0,dp(8),dp(10));row.addView(tile,p);}if(row.getChildCount()==1)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));list.addView(row);}
        gap(root,8);root.addView(button("+ Add web app",this::add));gap(root,8);root.addView(text("No VPN • No proxy • Web versions only\nLong press a shortcut to remove it. Test on Wi-Fi first.",12,muted));}
    private void add(){LinearLayout box=column();pad(box,18);EditText name=new EditText(this);name.setHint("App name");name.setSingleLine();box.addView(name);EditText url=new EditText(this);url.setHint("https://example.com");url.setInputType(17);url.setSingleLine();box.addView(url);AlertDialog d=new AlertDialog.Builder(this).setTitle("Add web app").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Add",null).create();d.setOnShowListener(x->d.getButton(-1).setOnClickListener(v->{String n=name.getText().toString().trim(),u=url.getText().toString().trim();if(n.isEmpty()||!valid(u)){url.setError("Enter a name and a valid HTTPS URL");return;}entries.add(new Entry(n,u));save();d.dismiss();home();}));d.show();}
    private void open(Entry e){if(!ready){Toast.makeText(this,"Filtering engine is not ready. Retry from home.",Toast.LENGTH_LONG).show();return;}closePage();currentName=e.name;currentUrl=e.url;root=column();root.setBackgroundColor(bg);setContentView(root);bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);pad(bar,6);root.addView(bar);bar.addView(button("Home",this::home));address=text(Uri.parse(e.url).getHost(),13,fg);address.setSingleLine(true);address.setEllipsize(android.text.TextUtils.TruncateAt.END);address.setPadding(dp(8),0,dp(8),0);bar.addView(address,new LinearLayout.LayoutParams(0,-2,1));bar.addView(button("↻",()->{if(session!=null)session.reload();}));browser=new GeckoView(this);root.addView(browser,new LinearLayout.LayoutParams(-1,0,1));session=new GeckoSession();session.setNavigationDelegate(new GeckoSession.NavigationDelegate(){
      @Override public void onCanGoBack(GeckoSession s,boolean b){canBack=b;}
      @Override public void onLocationChange(GeckoSession s,String url,List<GeckoSession.PermissionDelegate.ContentPermission> p,Boolean user){currentUrl=url==null?"":url;if(address!=null)address.setText(url==null?"":String.valueOf(Uri.parse(url).getHost()));}
      @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s,LoadRequest r){if(!valid(r.uri))return GeckoResult.fromValue(AllowOrDeny.DENY);return null;}
      @Override public GeckoResult<GeckoSession> onNewSession(GeckoSession s,String u){if(valid(u))s.loadUri(u);return null;}
    });session.setContentDelegate(new GeckoSession.ContentDelegate(){@Override public void onFullScreen(GeckoSession s,boolean v){full=v;bar.setVisibility(v?View.GONE:View.VISIBLE);getWindow().getDecorView().setSystemUiVisibility(v?5894:0);}});session.open(runtime);browser.setSession(session);session.loadUri(e.url);}
    private void closePage(){if(browser!=null){browser.releaseSession();browser=null;}if(session!=null){session.close();session=null;}canBack=false;full=false;getWindow().getDecorView().setSystemUiVisibility(0);}
    @Override public void onBackPressed(){if(session==null){super.onBackPressed();return;}if(full){session.exitFullScreen();return;}if(canBack)session.goBack();else home();}
    @Override protected void onDestroy(){closePage();super.onDestroy();}
}
