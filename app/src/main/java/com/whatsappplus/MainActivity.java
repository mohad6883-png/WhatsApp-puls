package com.whatsappplus;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
    LinearLayout root, messages;
    EditText input;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(245,247,248));
        TextView header = new TextView(this);
        header.setText("WhatsApp Plus  •  تجريبي"); header.setTextSize(20);
        header.setTextColor(Color.WHITE); header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(20,22,20,22); header.setBackgroundColor(Color.rgb(0,120,100));
        root.addView(header, new LinearLayout.LayoutParams(-1,-2));
        TextView intro = new TextView(this);
        intro.setText("مرحباً بك\nهذه نسخة أولية لواجهة التطبيق. المحادثات هنا تجريبية ومحلية وليست متصلة بالإنترنت.");
        intro.setTextSize(16); intro.setTextColor(Color.DKGRAY); intro.setPadding(18,18,18,18);
        root.addView(intro);
        messages = new LinearLayout(this); messages.setOrientation(LinearLayout.VERTICAL);
        TextView sample = new TextView(this); sample.setText("WhatsApp Plus\nابدأ محادثة تجريبية بكتابة رسالة بالأسفل.");
        sample.setTextSize(17); sample.setTextColor(Color.DKGRAY); sample.setPadding(18,18,18,18);
        messages.addView(sample);
        ScrollView scroll = new ScrollView(this); scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar = new LinearLayout(this); bar.setPadding(8,8,8,8); bar.setGravity(Gravity.CENTER_VERTICAL);
        input = new EditText(this); input.setSingleLine(true); input.setHint("اكتب رسالة تجريبية");
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        Button send = new Button(this); send.setText("إرسال");
        send.setOnClickListener(v -> {
            String value=input.getText().toString().trim();
            if(!value.isEmpty()) {
                TextView bubble=new TextView(this); bubble.setText(value);
                bubble.setTextSize(16); bubble.setTextColor(Color.BLACK);
                bubble.setPadding(16,12,16,12); bubble.setBackgroundColor(Color.rgb(210,245,220));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.gravity=Gravity.END; p.setMargins(8,6,8,6);
                messages.addView(bubble,p); input.setText("");
            }
        });
        bar.addView(send); root.addView(bar); setContentView(root);
    }
}
