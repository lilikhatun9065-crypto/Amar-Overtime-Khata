package com.example.overtimekhata;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private DB db;
    private LinearLayout root;
    private int selectedYear, selectedMonth;
    private final String[] months = {"জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর"};
    private final NumberFormat money = NumberFormat.getInstance(new Locale("bn", "BD"));

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DB(this);
        Calendar c = Calendar.getInstance();
        selectedYear = c.get(Calendar.YEAR);
        selectedMonth = c.get(Calendar.MONTH) + 1;
        showHome();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(16),dp(12),dp(16),dp(20));
        l.setBackgroundColor(Color.rgb(246,248,247)); return l;
    }
    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void space(LinearLayout p, int h) { View v = new View(this); p.addView(v, new LinearLayout.LayoutParams(1,dp(h))); }
    private void card(LinearLayout p, View child) {
        LinearLayout wrap = new LinearLayout(this); wrap.setPadding(dp(14),dp(12),dp(14),dp(12)); wrap.setBackground(bg(Color.WHITE,16));
        wrap.addView(child); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(10); p.addView(wrap,lp);
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextSize(14); return b;
    }
    private String tk(long n) { return "৳ " + money.format(n); }
    private long salary() { return getPreferences(0).getLong("salary",0); }
    private long rate() { return getPreferences(0).getLong("rate",0); }

    private void showHome() {
        root = column();
        TextView title = text("আমার ওভারটাইম খাতা",24,Color.rgb(20,74,64),true);
        root.addView(title); root.addView(text("আপনার দৈনিক ও মাসিক ওভারটাইমের হিসাব",13,Color.DKGRAY,false));
        space(root,14);

        LinearLayout stats = row();
        stats.addView(statCard("মূল বেতন",tk(salary())), new LinearLayout.LayoutParams(0,-2,1));
        View gap = new View(this); stats.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
        stats.addView(statCard("ওভারটাইম হার",tk(rate())+" / ঘণ্টা"),new LinearLayout.LayoutParams(0,-2,1));
        root.addView(stats);
        space(root,12);

        Button settings = button("মূল বেতন ও ওভারটাইমের হার সেট করুন");
        settings.setOnClickListener(v -> showSettings()); root.addView(settings);
        space(root,12);

        LinearLayout yearRow = row();
        yearRow.addView(text(" " + selectedYear + " সালের ১২টি মাসের খাতা",18,Color.BLACK,true),new LinearLayout.LayoutParams(0,-2,1));
        Button refresh = button("আজ");
        refresh.setOnClickListener(v -> { Calendar c=Calendar.getInstance(); selectedYear=c.get(Calendar.YEAR); selectedMonth=c.get(Calendar.MONTH)+1; showHome(); });
        yearRow.addView(refresh); root.addView(yearRow); space(root,8);

        for (int r=0;r<4;r++) {
            LinearLayout line = row();
            for (int c=0;c<3;c++) {
                final int m=r*3+c+1;
                LinearLayout tile = new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER); tile.setPadding(dp(4),dp(12),dp(4),dp(12));
                tile.setBackground(bg(Color.WHITE,14));
                tile.addView(text("📖",22,Color.BLACK,false));
                TextView name=text(months[m-1],14,Color.rgb(28,65,57),true); name.setGravity(Gravity.CENTER); tile.addView(name);
                long total=db.monthAmount(selectedYear,m);
                TextView amount=text(tk(total),12,Color.DKGRAY,false); amount.setGravity(Gravity.CENTER); tile.addView(amount);
                tile.setOnClickListener(v -> { selectedMonth=m; showMonth(); });
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(3),dp(3),dp(3),dp(3)); line.addView(tile,lp);
            }
            root.addView(line);
        }
        space(root,8);
        root.addView(text("নোট: প্রতিদিনের এন্ট্রির তারিখ ফোনের তারিখ অনুযায়ী নিজে থেকে বসবে।",12,Color.GRAY,false));
        setContentView(wrapScroll(root));
    }

    private View statCard(String label, String value) {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12),dp(12),dp(12),dp(12)); box.setBackground(bg(Color.WHITE,14));
        box.addView(text(label,12,Color.GRAY,false)); box.addView(text(value,18,Color.rgb(20,74,64),true)); return box;
    }

    private ScrollView wrapScroll(View v) {
        ScrollView s=new ScrollView(this); s.setFillViewport(true); s.addView(v); return s;
    }

    private void showSettings() {
        LinearLayout form=new LinearLayout(this); form.setPadding(dp(18),dp(8),dp(18),dp(4)); form.setOrientation(LinearLayout.VERTICAL);
        EditText sal=new EditText(this); sal.setInputType(2); sal.setSingleLine(true); sal.setHint("মূল বেতন (টাকা)"); sal.setText(salary()==0?"":String.valueOf(salary()));
        EditText rat=new EditText(this); rat.setInputType(2); rat.setSingleLine(true); rat.setHint("প্রতি ঘণ্টার ওভারটাইম হার (টাকা)"); rat.setText(rate()==0?"":String.valueOf(rate()));
        form.addView(text("মূল বেতন",14,Color.DKGRAY,true)); form.addView(sal);
        form.addView(text("ওভারটাইমের হার (প্রতি ঘণ্টা)",14,Color.DKGRAY,true)); form.addView(rat);
        new AlertDialog.Builder(this).setTitle("স্থায়ী হিসাবের সেটিংস").setView(form)
            .setPositiveButton("সেভ করুন",(d,w)->{
                long s=parse(sal.getText().toString()), r=parse(rat.getText().toString());
                if(s<0||r<0){toast("সঠিক টাকা লিখুন");return;}
                getPreferences(0).edit().putLong("salary",s).putLong("rate",r).apply();
                showHome(); toast("সেটিংস সেভ হয়েছে");
            }).setNegativeButton("বাতিল",null).show();
    }
    private long parse(String s) { try { return Long.parseLong(s.trim()); } catch(Exception e){ return 0; } }
    private void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }

    private void showMonth() {
        root=column();
        LinearLayout top=row();
        Button back=button("← ফিরে যান"); back.setOnClickListener(v->showHome()); top.addView(back);
        top.addView(text("  "+months[selectedMonth-1]+" "+selectedYear,20,Color.rgb(20,74,64),true));
        root.addView(top); space(root,10);

        long hours=db.monthHours(selectedYear,selectedMonth);
        long amount=db.monthAmount(selectedYear,selectedMonth);
        long total=salary()+amount;
        root.addView(statCard("এই মাসের মোট ওভারটাইম",hours+" ঘণ্টা"));
        root.addView(statCard("এই মাসের ওভারটাইমের টাকা",tk(amount)));
        root.addView(statCard("মূল বেতন + ওভারটাইম = সর্বমোট",tk(total)));

        Calendar now=Calendar.getInstance();
        boolean isCurrent=now.get(Calendar.YEAR)==selectedYear && now.get(Calendar.MONTH)+1==selectedMonth;
        if(isCurrent) {
            Button add=button("＋ আজকের ওভারটাইম লিখুন");
            add.setTextSize(16); add.setOnClickListener(v->showEntryDialog()); root.addView(add);
        } else {
            root.addView(text("পুরোনো মাসের খাতা দেখছেন। নতুন এন্ট্রি শুধু চলতি মাসে যোগ করা যাবে।",12,Color.GRAY,false));
        }
        space(root,12);
        root.addView(text("দৈনিক হিসাব",18,Color.BLACK,true)); space(root,6);
        Cursor cur=db.entries(selectedYear,selectedMonth);
        if(cur.getCount()==0) root.addView(text("এই মাসে এখনো কোনো ওভারটাইম লেখা হয়নি।",14,Color.GRAY,false));
        while(cur.moveToNext()) {
            final int day=cur.getInt(0), h=cur.getInt(1);
            final long r=cur.getLong(2), a=cur.getLong(3);
            LinearLayout item=row(); item.setPadding(dp(12),dp(10),dp(12),dp(10)); item.setBackground(bg(Color.WHITE,12));
            LinearLayout info=new LinearLayout(this); info.setOrientation(LinearLayout.VERTICAL);
            info.addView(text(String.format(Locale.getDefault(),"%02d %s",day,months[selectedMonth-1]),15,Color.BLACK,true));
            info.addView(text(h+" ঘণ্টা × "+tk(r)+" = "+tk(a),13,Color.DKGRAY,false));
            item.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            if(isCurrent && day==now.get(Calendar.DAY_OF_MONTH)) {
                Button edit=button("সম্পাদনা"); edit.setOnClickListener(v->showEntryDialog()); item.addView(edit);
            }
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(7); root.addView(item,lp);
        }
        cur.close();
        setContentView(wrapScroll(root));
    }

    private void showEntryDialog() {
        Calendar c=Calendar.getInstance();
        int y=c.get(Calendar.YEAR), m=c.get(Calendar.MONTH)+1, day=c.get(Calendar.DAY_OF_MONTH);
        int oldHours=db.getHours(y,m,day);
        long oldRate=db.getRate(y,m,day);
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(dp(18),dp(8),dp(18),0);
        form.addView(text("তারিখ: "+day+" "+months[m-1]+" "+y+" (অটোমেটিক)",14,Color.DKGRAY,true));
        EditText hours=new EditText(this); hours.setInputType(2); hours.setSingleLine(true); hours.setHint("আজ কত পূর্ণ ঘণ্টা?"); if(oldHours>0)hours.setText(String.valueOf(oldHours));
        form.addView(hours);
        long appliedRate=oldHours>0?oldRate:rate();
        form.addView(text("এই এন্ট্রিতে প্রযোজ্য হার: "+tk(appliedRate)+" প্রতি ঘণ্টা",13,Color.GRAY,false));
        new AlertDialog.Builder(this).setTitle(oldHours>0?"আজকের হিসাব সম্পাদনা":"আজকের ওভারটাইম")
            .setView(form).setPositiveButton("সেভ করুন",(d,w)->{
                String val=hours.getText().toString().trim();
                if(val.isEmpty()){toast("ওভারটাইমের ঘণ্টা লিখুন");return;}
                int h; try{h=Integer.parseInt(val);}catch(Exception e){toast("শুধু পূর্ণ ঘণ্টা লিখুন");return;}
                if(h<0 || h>24){toast("০ থেকে ২৪ ঘণ্টার মধ্যে লিখুন");return;}
                if(h==0) db.deleteEntry(y,m,day);
                else db.saveEntry(y,m,day,h,oldHours>0?oldRate:rate());
                showMonth(); toast("হিসাব সেভ হয়েছে");
            }).setNeutralButton("এন্ট্রি মুছুন",(d,w)->{db.deleteEntry(y,m,day);showMonth();toast("এন্ট্রি মুছে ফেলা হয়েছে");})
            .setNegativeButton("বাতিল",null).show();
    }

    static class DB extends SQLiteOpenHelper {
        DB(Context c){super(c,"overtime_khata.db",null,1);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE entries (year INTEGER, month INTEGER, day INTEGER, hours INTEGER, rate INTEGER, amount INTEGER, PRIMARY KEY(year,month,day))");
        }
        public void onUpgrade(SQLiteDatabase d,int a,int b){}
        void saveEntry(int y,int m,int day,int h,long r){
            android.content.ContentValues v=new android.content.ContentValues();
            v.put("year",y);v.put("month",m);v.put("day",day);v.put("hours",h);v.put("rate",r);v.put("amount",h*r);
            getWritableDatabase().insertWithOnConflict("entries",null,v,SQLiteDatabase.CONFLICT_REPLACE);
        }
        void deleteEntry(int y,int m,int day){getWritableDatabase().delete("entries","year=? AND month=? AND day=?",new String[]{""+y,""+m,""+day});}
        int getHours(int y,int m,int day){Cursor c=getReadableDatabase().rawQuery("SELECT hours FROM entries WHERE year=? AND month=? AND day=?",new String[]{""+y,""+m,""+day});int x=0;if(c.moveToFirst())x=c.getInt(0);c.close();return x;}
        long getRate(int y,int m,int day){Cursor c=getReadableDatabase().rawQuery("SELECT rate FROM entries WHERE year=? AND month=? AND day=?",new String[]{""+y,""+m,""+day});long x=0;if(c.moveToFirst())x=c.getLong(0);c.close();return x;}
        Cursor entries(int y,int m){return getReadableDatabase().rawQuery("SELECT day,hours,rate,amount FROM entries WHERE year=? AND month=? ORDER BY day ASC",new String[]{""+y,""+m});}
        long monthHours(int y,int m){return sum(y,m,"hours");}
        long monthAmount(int y,int m){return sum(y,m,"amount");}
        long sum(int y,int m,String col){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM("+col+"),0) FROM entries WHERE year=? AND month=?",new String[]{""+y,""+m});long x=0;if(c.moveToFirst())x=c.getLong(0);c.close();return x;}
    }
}
