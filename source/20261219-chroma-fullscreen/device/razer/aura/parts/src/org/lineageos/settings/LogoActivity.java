package org.lineageos.settings;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class LogoActivity extends Activity {
    private static final HandlerThread worker = new HandlerThread("AuraLogo");
    static { worker.start(); }
    private static final Handler io = new Handler(worker.getLooper());
    private static final String BASE = "/sys/class/leds/lp5523:channel";
    private static final String DEVICE = BASE + "0/device/";
    private static final String[][] PROGRAMS = {
        {"01C00015002A9C0026FF4A00A0074C537E006C00E00855103C00A18963103400A30C57164800590D5000E00437BC4A00E1007400A19648006C0E5A00429EA00400009C0123FF34124C004018A00863205A00610A480046614468E080690848007400A18FE0087400A1124A104400E00245874E0055206000A00600009C0226FF40FFE0802BF14C00670E5800E10016DF4A0050206C00A00300000000000000000000000000000000000000000000000000000000000000000000000000000000", "03", "21", "3E"},
        {"01FF01C00001004000020004008000080010010000209C000DFF9C010CFFE004E0089C029C84442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A008E0809C059C8709FF442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A004E0809C089C8A11FF442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A004000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000", "0B", "22", "35"},
        {"01FF01C00001004000020004008000080010010000209C000DFF9C010CFFE004E0089C089C8A442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A008E0809C059C8709FF442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A004E0809C029C8411FF442312DC9D8011FF9D8020FF9D8011FF9D80442312DC9D8011FF9D80A004000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000", "0B", "22", "35"},
        {"01C00015002A9C000DFF7E002E009000910484600400BF87BF87BF0502005A00E004E008920484600400BF91BF91BF0F02007E007E007E006000E004E008A0059C010DFF7E002E009000910484600400BF87BF87BF05E080920484600400BF8EBF8EBF0CE080A0059C020DFF7E002E009000910484600400BF87BF87BF05E080920484600400BF8EBF8EBF0CE080A005000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000", "03", "20", "34"},
    };
    private static final int[] CHANNELS = {1,2,1,2,1,2,0,0,0};
    private static final String[] KEYS = {"red","green","blue","level"};
    private static final int[] DEFAULTS = {0,255,0,200};
    private static volatile String error;
    private static boolean listening;
    private static boolean lastOff; // AuraLogo worker only
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("logo", MODE_PRIVATE);
    }
    private static void write(String node,String data) throws IOException {
        try(FileOutputStream out=new FileOutputStream(node)) {
            out.write(data.getBytes(StandardCharsets.US_ASCII));
        }
    }
    private static void apply(Context c) {
        SharedPreferences p=prefs(c);
        boolean off=!p.getBoolean("enabled",false) || (p.getBoolean("lock",false)
                && (!c.getSystemService(PowerManager.class).isInteractive()
                || c.getSystemService(KeyguardManager.class).isKeyguardLocked()));
        int mode=p.getInt("mode",0);
        int level=p.getInt("level",200);
        try {
            for(int i=1;i<=3;i++) write(DEVICE+"engine"+i+"_mode","disabled");
            write(DEVICE+"master_fader_leds","111111111");
            write(DEVICE+"master_fader1",Integer.toString(off?0:level));
            if(off || mode==0) {
                for(int i=0;i<9;i++){
                    int k=CHANNELS[i];
                    int value=off?0:p.getInt(KEYS[k],DEFAULTS[k]);
                    write(BASE+i+"/brightness", Integer.toString(value));
                }
            } else {
                String[] program=PROGRAMS[mode-1];
                write(DEVICE+"memory",program[0]);
                for(int i=1;i<=3;i++) write(DEVICE+"prog_"+i+"_start",program[i]);
                write(DEVICE+"run_engine","1");
            }
            lastOff=off;
            error=null;
        } catch(IOException e) {
            error=e.getMessage();
            android.util.Log.e("AuraLogo","LED write failed",e);
        }
    }
    static synchronized void restore(Context c) {
        Context app=c.getApplicationContext();
        if(!listening){
            IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);
            f.addAction(Intent.ACTION_SCREEN_ON);
            f.addAction(Intent.ACTION_USER_PRESENT);
            app.registerReceiver(new BroadcastReceiver(){
                public void onReceive(Context ctx,Intent i){
                    boolean sleep=Intent.ACTION_SCREEN_OFF.equals(i.getAction());
                    if(!sleep || prefs(app).getBoolean("lock",false)) restore(app);
                }
            },f,Context.RECEIVER_NOT_EXPORTED);
            // USER_PRESENT may precede the final keyguard transition.
            app.getSystemService(KeyguardManager.class).addKeyguardLockedStateListener(
                    app.getMainExecutor(), locked -> {
                        if(prefs(app).getBoolean("lock",false)) restore(app);
                    });
            listening=true;
        }
        SharedPreferences p=prefs(app);
        if(!p.contains("enabled")) return;
        if(!p.contains("mode")) p.edit().putInt("mode",p.getBoolean("pulse",false)?4:0).apply();
        io.removeCallbacksAndMessages(null);
        io.postDelayed(()->apply(app),60);
        if(p.getBoolean("enabled",false) && p.getBoolean("lock",false)
                && app.getSystemService(PowerManager.class).isInteractive()) {
            // Re-read live state, never force the light on after a rapid relock.
            io.postDelayed(()->{
                if(error!=null || lastOff) apply(app);
            },850);
        }
    }

    private LinearLayout box;
    private SharedPreferences p;
    private TextView status;
    private boolean zh;
    private int pad;
    private String tr(String cn,String en){return zh?cn:en;}
    private void update(){
        restore(this);
        io.postDelayed(()->status.post(()->status.setText(error==null?"":error)),120);
    }
    private void toggle(String key,String text){
        Switch sw=new Switch(this);
        sw.setText(text); sw.setTextSize(17); sw.setMinHeight(2*pad);
        sw.setChecked(p.getBoolean(key,false));
        sw.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean(key,on).apply();update();});
        box.addView(sw);
    }
    private int value(int k){return p.getInt(KEYS[k],DEFAULTS[k]);}
    private String hex(){return String.format(Locale.ROOT,"#%02X%02X%02X",value(0),value(1),value(2));}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        p=prefs(this);
        restore(this);
        zh=getResources().getConfiguration().getLocales().get(0).getLanguage().equals("zh");
        ScrollView scroll=new ScrollView(this);
        box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        pad=(int)(24*getResources().getDisplayMetrics().density);
        box.setPadding(pad,pad,pad,pad*2);
        scroll.setOnApplyWindowInsetsListener((view,insets)->{
            android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout());
            int header=getActionBar()==null?0:Math.max(getActionBar().getHeight(),pad*2);
            view.setPadding(bars.left,bars.top+header,bars.right,bars.bottom);
            return insets;
        });
        scroll.addView(box); setContentView(scroll);
        status=new TextView(this);
        toggle("enabled",tr("开启背灯","Logo light"));
        toggle("lock",tr("锁屏时关闭背灯","Turn off when locked"));
        String[] names=zh?new String[]{"纯颜色","光谱变色","波浪（左到右）","波浪（右到左）","呼吸"}:
            new String[]{"Color","Spectrum","Wave (left to right)","Wave (right to left)","Breathe"};
        Button mode=new Button(this);
        mode.setText(tr("模式 · ","Mode · ")+names[p.getInt("mode",0)]);
        mode.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(tr("灯光模式","Lighting mode"))
            .setSingleChoiceItems(names,p.getInt("mode",0),(dialog,k)->{
                p.edit().putInt("mode",k).apply();
                mode.setText(tr("模式 · ","Mode · ")+names[k]);dialog.dismiss();update();
            }).show());
        box.addView(mode);
        View sample=new View(this);
        sample.setBackgroundColor(Color.parseColor(hex()));
        box.addView(sample,-1,pad);
        EditText color=new EditText(this), level=new EditText(this);
        color.setSingleLine();color.setText(hex());color.setHint("#RRGGBB");
        level.setInputType(InputType.TYPE_CLASS_NUMBER);level.setText(""+value(3));
        level.setHint("0–255");
        color.setContentDescription(tr("颜色代码","Color code"));
        level.setContentDescription(tr("亮度","Brightness"));
        LinearLayout row=new LinearLayout(this);
        row.addView(color,new LinearLayout.LayoutParams(0,-2,2));
        row.addView(level,new LinearLayout.LayoutParams(0,-2,1));
        Button save=new Button(this);save.setText(tr("应用","Apply"));row.addView(save);box.addView(row);
        String[] labels=zh?new String[]{"红","绿","蓝","亮度"}:new String[]{"Red","Green","Blue","Brightness"};
        SeekBar[] bars=new SeekBar[4];
        for(int i=0;i<4;i++){
            int k=i;
            SeekBar bar=bars[k]=new SeekBar(this);
            bar.setMax(255);bar.setProgress(value(k));bar.setContentDescription(labels[k]);
            TextView label=new TextView(this);
            label.setPadding(0,pad/2,0,0);label.setText(labels[k]+"   "+value(k));
            box.addView(label);box.addView(bar,-1,2*pad);
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar s,int v,boolean user){
                    label.setText(labels[k]+"   "+v);
                    if(!user)return;
                    p.edit().putInt(KEYS[k],v).apply();
                    if(k==3) level.setText(""+v);
                    else {color.setText(hex());sample.setBackgroundColor(Color.parseColor(hex()));}
                    update();
                }
                public void onStartTrackingTouch(SeekBar s){}
                public void onStopTrackingTouch(SeekBar s){}
            });
        }
        save.setOnClickListener(v->{
            String rgb=color.getText().toString().trim();
            if(!rgb.matches("#?[0-9a-fA-F]{6}")){color.setError("#RRGGBB");return;}
            String num=level.getText().toString();
            if(!num.matches("[0-9]{1,3}") || Integer.parseInt(num)>255){level.setError("0–255");return;}
            int c=Color.parseColor(rgb.startsWith("#")?rgb:"#"+rgb);
            int[] vals={Color.red(c),Color.green(c),Color.blue(c),Integer.parseInt(num)};
            SharedPreferences.Editor edit=p.edit();
            for(int i=0;i<4;i++){edit.putInt(KEYS[i],vals[i]);bars[i].setProgress(vals[i]);}
            edit.apply();sample.setBackgroundColor(c);color.setText(hex());update();
        });
        box.addView(status);
    }
}
