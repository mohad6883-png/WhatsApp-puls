package com.whatsappplus;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.TextUtils;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int green=Color.rgb(0,105,88), dark=Color.rgb(27,39,43), pale=Color.rgb(239,245,242);
    private LinearLayout root, list;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private ListenerRegistration chatListener, messageListener;
    private String currentChatId, currentChatTitle;
    private EditText phoneInput, codeInput, messageInput;
    private String verificationId;
    private boolean codeRequested=false;

    private GradientDrawable bg(int color,int radius){ GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d; }
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        if(FirebaseApp.initializeApp(this)==null){setupScreen();return;}
        auth=FirebaseAuth.getInstance();db=FirebaseFirestore.getInstance();
        if(auth.getCurrentUser()==null)loginScreen();else homeScreen();
    }
    private void setupScreen(){root=vertical();root.setGravity(Gravity.CENTER);root.setPadding(26,26,26,26);root.setBackgroundColor(Color.WHITE);TextView t=label("WhatsApp Plus",28,green,true);t.setGravity(Gravity.CENTER);TextView m=label("أضف google-services.json داخل مجلد app ثم فعّل Phone Authentication وFirestore وStorage في Firebase Console.",16,dark,false);m.setGravity(Gravity.CENTER);m.setPadding(0,20,0,0);root.addView(t);root.addView(m);setContentView(root);}
    private void loginScreen(){
        root=vertical();root.setGravity(Gravity.CENTER_HORIZONTAL);root.setPadding(24,45,24,24);root.setBackgroundColor(Color.WHITE);
        TextView title=label("WhatsApp Plus",30,green,true);title.setGravity(Gravity.CENTER);TextView sub=label("تواصل مع من تحب",16,Color.DKGRAY,false);sub.setGravity(Gravity.CENTER);root.addView(title);root.addView(sub);
        phoneInput=new EditText(this);phoneInput.setSingleLine(true);phoneInput.setInputType(3);phoneInput.setHint("رقم الهاتف الدولي مثال +9627XXXXXXXX");phoneInput.setBackground(bg(pale,14));phoneInput.setPadding(14,12,14,12);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=30;root.addView(phoneInput,p);
        codeInput=new EditText(this);codeInput.setSingleLine(true);codeInput.setInputType(2);codeInput.setHint("رمز SMS");codeInput.setVisibility(View.GONE);codeInput.setBackground(bg(pale,14));codeInput.setPadding(14,12,14,12);p=lp(-1,-2);p.topMargin=12;root.addView(codeInput,p);
        Button action=new Button(this);action.setText("إرسال رمز التحقق");p=lp(-1,-2);p.topMargin=16;root.addView(action,p);
        action.setOnClickListener(v->{String phone=phoneInput.getText().toString().trim();if(!codeRequested){if(!phone.matches("^\\+[1-9][0-9]{7,14}$")){toast("اكتب الرقم بالصيغة الدولية مثل +9627XXXXXXXX");return;}action.setEnabled(false);PhoneAuthOptions opts=PhoneAuthOptions.newBuilder(auth).setPhoneNumber(phone).setTimeout(60L,java.util.concurrent.TimeUnit.SECONDS).setActivity(this).setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){public void onVerificationCompleted(PhoneAuthCredential c){login(c,action);}public void onVerificationFailed(FirebaseException e){action.setEnabled(true);toast("تعذر إرسال الرمز: "+e.getLocalizedMessage());}public void onCodeSent(String id,PhoneAuthProvider.ForceResendingToken token){verificationId=id;codeRequested=true;codeInput.setVisibility(View.VISIBLE);action.setEnabled(true);action.setText("تأكيد الرمز");toast("تم إرسال رمز SMS");}}).build();PhoneAuthProvider.verifyPhoneNumber(opts);}else{String c=codeInput.getText().toString().trim();if(verificationId==null||c.length()<6){toast("أدخل رمز SMS");return;}action.setEnabled(false);login(PhoneAuthProvider.getCredential(verificationId,c),action);}});
        setContentView(root);
    }
    private void login(PhoneAuthCredential c,Button action){auth.signInWithCredential(c).addOnCompleteListener(this,t->{action.setEnabled(true);if(t.isSuccessful()){FirebaseUser u=auth.getCurrentUser();Map<String,Object> m=new HashMap<>();m.put("uid",u.getUid());m.put("phone",u.getPhoneNumber());m.put("updatedAt",FieldValue.serverTimestamp());db.collection("users").document(u.getUid()).set(m,SetOptions.merge()).addOnSuccessListener(x->homeScreen()).addOnFailureListener(e->{toast("تم الدخول لكن تعذر حفظ الحساب: "+e.getMessage());homeScreen();});}else toast("فشل التحقق من الرمز");});}
    private void header(String title,boolean back){LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(18,14,14,14);bar.setBackgroundColor(green);if(back){TextView b=label("‹",34,Color.WHITE,true);b.setPadding(0,0,18,0);b.setOnClickListener(v->homeScreen());bar.addView(b);}TextView t=label(title,21,Color.WHITE,true);bar.addView(t);root.addView(bar,lp(-1,-2));}
    private void homeScreen(){
        if(chatListener!=null){chatListener.remove();chatListener=null;}if(messageListener!=null){messageListener.remove();messageListener=null;}
        root=vertical();root.setBackgroundColor(Color.WHITE);header("WhatsApp Plus",false);
        LinearLayout tabs=new LinearLayout(this);tabs.setPadding(16,12,16,12);tabs.setBackgroundColor(pale);TextView chats=label("الدردشات",16,green,true);TextView status=label("الحالة",16,Color.GRAY,false);TextView calls=label("المكالمات",16,Color.GRAY,false);tabs.addView(chats,new LinearLayout.LayoutParams(0,-2,1));tabs.addView(status,new LinearLayout.LayoutParams(0,-2,1));tabs.addView(calls,new LinearLayout.LayoutParams(0,-2,1));root.addView(tabs);
        ScrollView scroll=new ScrollView(this);list=vertical();list.setPadding(12,8,12,12);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER_VERTICAL);bottom.setPadding(16,10,16,10);bottom.setBackgroundColor(pale);TextView info=label("محادثاتك",14,dark,true);bottom.addView(info,new LinearLayout.LayoutParams(0,-2,1));Button out=new Button(this);out.setText("خروج");out.setOnClickListener(v->{auth.signOut();loginScreen();});bottom.addView(out);root.addView(bottom);setContentView(root);
        TextView loading=label("جارٍ تحميل المحادثات...",15,Color.GRAY,false);loading.setGravity(Gravity.CENTER);list.addView(loading,lp(-1,100));
        String uid=auth.getCurrentUser().getUid();
        chatListener=db.collection("chats").whereArrayContains("members",uid).addSnapshotListener((snap,e)->{if(e!=null){list.removeAllViews();TextView err=label("تعذر تحميل المحادثات. تحقق من قواعد Firestore والإنترنت.",15,Color.RED,false);list.addView(err);return;}list.removeAllViews();if(snap==null||snap.isEmpty()){TextView empty=label("ما عندك محادثات لسه",19,dark,true);empty.setGravity(Gravity.CENTER);list.addView(empty,lp(-1,150));TextView help=label("ستظهر هنا المحادثات بعد إنشاء محادثة مع مستخدم آخر.",14,Color.GRAY,false);help.setGravity(Gravity.CENTER);list.addView(help);return;}for(DocumentSnapshot doc:snap.getDocuments()){String id=doc.getId();List<String> members=(List<String>)doc.get("members");String other="محادثة";if(members!=null)for(String m:members)if(!m.equals(uid))other=m;String title=doc.getString("title");if(title==null||title.trim().isEmpty())title="محادثة";final String chatTitle=title;LinearLayout item=new LinearLayout(this);item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(12,14,12,14);TextView avatar=label("●",25,green,true);item.addView(avatar,lp(48,48));LinearLayout words=vertical();TextView name=label(chatTitle,17,dark,true);TextView preview=label("اضغط لفتح المحادثة",13,Color.GRAY,false);words.addView(name);words.addView(preview);item.addView(words,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->chatScreen(id,chatTitle));list.addView(item);View line=new View(this);line.setBackgroundColor(0xffeeeeee);list.addView(line,lp(-1,1));}});
    }
    private void chatScreen(String id,String title){
        if(chatListener!=null){chatListener.remove();chatListener=null;}if(messageListener!=null){messageListener.remove();messageListener=null;}
        currentChatId=id;currentChatTitle=title;root=vertical();root.setBackgroundColor(Color.WHITE);header(title,true);
        ScrollView scroll=new ScrollView(this);LinearLayout messages=vertical();messages.setPadding(12,12,12,12);scroll.addView(messages);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout composer=new LinearLayout(this);composer.setGravity(Gravity.CENTER_VERTICAL);composer.setPadding(8,8,8,8);composer.setBackgroundColor(pale);
        messageInput=new EditText(this);messageInput.setSingleLine(false);messageInput.setMaxLines(4);messageInput.setHint("اكتب رسالة");messageInput.setBackground(bg(Color.WHITE,22));messageInput.setPadding(14,8,14,8);composer.addView(messageInput,new LinearLayout.LayoutParams(0,-2,1));
        Button send=new Button(this);send.setText("إرسال");composer.addView(send);send.setOnClickListener(v->{String body=messageInput.getText().toString().trim();if(body.isEmpty())return;send.setEnabled(false);Map<String,Object> m=new HashMap<>();m.put("senderId",auth.getCurrentUser().getUid());m.put("text",body);m.put("type","text");m.put("mediaUrl","");m.put("createdAt",FieldValue.serverTimestamp());db.collection("chats").document(id).collection("messages").add(m).addOnSuccessListener(x->{messageInput.setText("");send.setEnabled(true);}).addOnFailureListener(e->{send.setEnabled(true);toast("تعذر إرسال الرسالة: "+e.getMessage());});});
        root.addView(composer);setContentView(root);
        messageListener=db.collection("chats").document(id).collection("messages").orderBy("createdAt",Query.Direction.ASCENDING).addSnapshotListener((snap,e)->{messages.removeAllViews();if(e!=null){messages.addView(label("تعذر تحميل الرسائل: "+e.getMessage(),14,Color.RED,false));return;}if(snap!=null)for(DocumentSnapshot d:snap.getDocuments()){String body=d.getString("text");String sender=d.getString("senderId");boolean mine=auth.getCurrentUser().getUid().equals(sender);TextView bubble=label(body==null?"":body,16,dark,false);bubble.setPadding(14,10,14,10);bubble.setBackground(bg(mine?0xffd9fdd3:0xfff1f1f1,16));LinearLayout row=new LinearLayout(this);row.setGravity(mine?Gravity.RIGHT:Gravity.LEFT);row.addView(bubble,new LinearLayout.LayoutParams(-2,-2));LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=5;p.bottomMargin=5;messages.addView(row,p);}scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));});
    }
    @Override protected void onDestroy(){if(chatListener!=null)chatListener.remove();if(messageListener!=null)messageListener.remove();super.onDestroy();}
}
