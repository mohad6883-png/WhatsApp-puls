package com.whatsappplus;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
    final int green=Color.rgb(0,105,88), ink=Color.rgb(30,40,44), pale=Color.rgb(236,229,220);
    LinearLayout root, chatMessages;
    EditText composer;
    String activeName="";

    GradientDrawable bg(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d; }
    TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    LinearLayout vertical(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    LinearLayout horizontal(){ LinearLayout l=new LinearLayout(this); l.setGravity(Gravity.CENTER_VERTICAL); return l; }

    @Override public void onCreate(Bundle b){ super.onCreate(b); showHome(); }

    void showHome(){
        root=vertical(); root.setBackgroundColor(Color.WHITE);
        LinearLayout header=vertical(); header.setBackgroundColor(green);
        LinearLayout title=horizontal(); title.setPadding(18,14,18,8);
        TextView brand=label("WhatsApp Plus",23,Color.WHITE,true);
        title.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        title.addView(label("⌕",30,Color.WHITE,false)); TextView dots=label("⋮",28,Color.WHITE,true); dots.setPadding(18,0,0,0); title.addView(dots);
        header.addView(title);
        LinearLayout tabs=horizontal();
        String[] ts={"المحادثات","الحالة","المكالمات"};
        for(String s:ts){ TextView t=label(s,14,Color.WHITE,true); t.setGravity(Gravity.CENTER); t.setPadding(8,13,8,13); tabs.addView(t,new LinearLayout.LayoutParams(0,-2,1)); }
        header.addView(tabs); root.addView(header);
        ScrollView sc=new ScrollView(this); LinearLayout list=vertical();
        addContact(list,"أحمد","أهلاً، كيفك؟","10:42","أ");
        addContact(list,"العائلة","صورة","أمس","ع");
        addContact(list,"الأصدقاء","وينكم يا شباب؟","أمس","ص");
        addContact(list,"محمد","تمام، شكراً","الثلاثاء","م");
        addContact(list,"الدعم","مرحباً بك في التطبيق","الإثنين","د");
        sc.addView(list); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=horizontal(); nav.setGravity(Gravity.CENTER);
        String[] ns={"المحادثات","التحديثات","المجتمعات","المكالمات"};
        for(String s:ns){ TextView n=label("●\n"+s,11,green,true); n.setGravity(Gravity.CENTER); n.setPadding(3,10,3,10); nav.addView(n,new LinearLayout.LayoutParams(0,-2,1)); }
        root.addView(nav); setContentView(root);
    }

    void addContact(LinearLayout list,String name,String preview,String time,String initial){
        LinearLayout row=horizontal(); row.setPadding(14,11,14,11);
        TextView avatar=label(initial,22,Color.WHITE,true); avatar.setGravity(Gravity.CENTER); avatar.setBackground(bg(Color.rgb(0,150,130),100));
        row.addView(avatar,new LinearLayout.LayoutParams(52,52));
        LinearLayout info=vertical(); info.setPadding(13,0,0,0);
        info.addView(label(name,17,ink,true)); info.addView(label(preview,14,Color.GRAY,false));
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView tm=label(time,11,Color.GRAY,false); row.addView(tm);
        list.addView(row); View line=new View(this); line.setBackgroundColor(Color.rgb(238,238,238));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,1); lp.setMargins(78,0,0,0); list.addView(line,lp);
        row.setOnClickListener(v->showChat(name,initial));
    }

    void showChat(String name,String initial){
        activeName=name;
        root=vertical(); root.setBackgroundColor(pale);
        LinearLayout head=horizontal(); head.setPadding(10,12,12,12); head.setBackgroundColor(green);
        TextView back=label("‹",34,Color.WHITE,false); back.setPadding(4,0,12,0); back.setOnClickListener(v->showHome()); head.addView(back);
        TextView avatar=label(initial,18,green,true); avatar.setGravity(Gravity.CENTER); avatar.setBackground(bg(Color.WHITE,100));
        head.addView(avatar,new LinearLayout.LayoutParams(40,40));
        LinearLayout who=vertical(); who.setPadding(10,0,0,0); who.addView(label(name,18,Color.WHITE,true)); who.addView(label("متصل الآن (تجريبي)",11,Color.WHITE,false));
        head.addView(who,new LinearLayout.LayoutParams(0,-2,1)); head.addView(label("☎   ⋮",22,Color.WHITE,false)); root.addView(head);
        ScrollView scroll=new ScrollView(this); chatMessages=vertical(); chatMessages.setPadding(10,14,10,10);
        TextView date=label("اليوم",12,Color.DKGRAY,false); date.setGravity(Gravity.CENTER); chatMessages.addView(date);
        addBubble("مرحباً! هذه محادثة تجريبية في WhatsApp Plus.",false);
        scroll.addView(chatMessages); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar=horizontal(); bar.setPadding(7,7,7,7); bar.setBackgroundColor(Color.rgb(245,245,245));
        composer=new EditText(this); composer.setSingleLine(true); composer.setHint("اكتب رسالة"); composer.setTextSize(16); composer.setBackground(bg(Color.WHITE,28)); composer.setPadding(15,8,15,8);
        bar.addView(composer,new LinearLayout.LayoutParams(0,-2,1));
        Button send=new Button(this); send.setText("إرسال"); send.setTextColor(Color.WHITE); send.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        send.setOnClickListener(v->{String s=composer.getText().toString().trim(); if(!s.isEmpty()){addBubble(s,true);composer.setText("");}});
        bar.addView(send); root.addView(bar); setContentView(root);
    }

    void addBubble(String value,boolean mine){
        TextView b=label(value+"\n"+(mine?"12:45  ✓✓":"12:44"),15,ink,false); b.setPadding(13,9,13,7); b.setBackground(bg(mine?Color.rgb(214,248,202):Color.WHITE,18));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.gravity=mine?Gravity.END:Gravity.START; p.setMargins(3,5,3,5); chatMessages.addView(b,p);
    }
}
