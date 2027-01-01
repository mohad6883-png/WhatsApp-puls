package com.whatsappplus;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private final int green=Color.rgb(0,105,88), ink=Color.rgb(30,40,44);
    private LinearLayout root;
    private EditText phoneInput, codeInput;
    private Button verifyButton;
    private FirebaseAuth auth;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private boolean codeRequested=false;

    private GradientDrawable rounded(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void message(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (FirebaseApp.initializeApp(this)==null) {
            showSetupRequired();
            return;
        }
        auth=FirebaseAuth.getInstance();
        if(auth.getCurrentUser()!=null) showSignedIn(auth.getCurrentUser());
        else showPhoneLogin();
    }

    private void showSetupRequired() {
        root=column(); root.setGravity(Gravity.CENTER); root.setPadding(28,28,28,28); root.setBackgroundColor(Color.WHITE);
        TextView title=text("WhatsApp Plus",28,green,true); title.setGravity(Gravity.CENTER);
        TextView info=text("التطبيق جاهز لربط Firebase. أضف ملف google-services.json داخل مجلد app ثم فعّل Phone Authentication و Firestore من Firebase Console.",16,ink,false);
        info.setGravity(Gravity.CENTER); info.setPadding(0,22,0,22);
        root.addView(title); root.addView(info); setContentView(root);
    }

    private void showPhoneLogin() {
        root=column(); root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(24,42,24,24); root.setBackgroundColor(Color.WHITE);
        TextView title=text("WhatsApp Plus",29,green,true); title.setGravity(Gravity.CENTER);
        TextView subtitle=text("سجّل الدخول برقم هاتفك",16,Color.DKGRAY,false); subtitle.setGravity(Gravity.CENTER);
        phoneInput=new EditText(this); phoneInput.setSingleLine(true); phoneInput.setInputType(3);
        phoneInput.setHint("رقم الهاتف مع رمز الدولة، مثال +9627XXXXXXXX");
        phoneInput.setTextSize(16); phoneInput.setPadding(14,12,14,12); phoneInput.setBackground(rounded(Color.rgb(245,245,245),16));
        LinearLayout.LayoutParams field=new LinearLayout.LayoutParams(-1,-2); field.topMargin=28;
        root.addView(title); root.addView(subtitle); root.addView(phoneInput,field);

        codeInput=new EditText(this); codeInput.setSingleLine(true); codeInput.setInputType(2);
        codeInput.setHint("رمز SMS"); codeInput.setTextSize(18); codeInput.setPadding(14,12,14,12);
        codeInput.setBackground(rounded(Color.rgb(245,245,245),16)); codeInput.setVisibility(View.GONE);
        LinearLayout.LayoutParams codeParams=new LinearLayout.LayoutParams(-1,-2); codeParams.topMargin=14;
        root.addView(codeInput,codeParams);

        verifyButton=new Button(this); verifyButton.setText("إرسال رمز التحقق");
        verifyButton.setOnClickListener(v->{ if(!codeRequested) requestCode(); else verifyCode(); });
        LinearLayout.LayoutParams btn=new LinearLayout.LayoutParams(-1,-2); btn.topMargin=18;
        root.addView(verifyButton,btn);
        TextView privacy=text("لن نطلب منك مشاركة رمز التحقق مع أي شخص.",13,Color.GRAY,false);
        privacy.setGravity(Gravity.CENTER); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=20; root.addView(privacy,p);
        setContentView(root);
    }

    private void requestCode() {
        String phone=phoneInput.getText().toString().trim();
        if(!phone.matches("^\\+[1-9][0-9]{7,14}$")) {
            message("اكتب الرقم بالصيغة الدولية، مثل +9627XXXXXXXX"); return;
        }
        verifyButton.setEnabled(false); verifyButton.setText("جارٍ إرسال الرمز...");
        PhoneAuthOptions options=PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone).setTimeout(60L,TimeUnit.SECONDS).setActivity(this)
            .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override public void onVerificationCompleted(PhoneAuthCredential credential) { signIn(credential); }
                @Override public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                    verifyButton.setEnabled(true); verifyButton.setText("إعادة المحاولة");
                    message("تعذر إرسال الرمز: "+e.getLocalizedMessage());
                }
                @Override public void onCodeSent(String id,PhoneAuthProvider.ForceResendingToken token) {
                    verificationId=id; resendToken=token; codeRequested=true;
                    codeInput.setVisibility(View.VISIBLE); verifyButton.setEnabled(true); verifyButton.setText("تأكيد الرمز");
                    message("تم إرسال رمز التحقق برسالة SMS.");
                }
            }).build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyCode() {
        String code=codeInput.getText().toString().trim();
        if(verificationId==null || code.length()<6) { message("أدخل رمز SMS المكوّن من 6 أرقام."); return; }
        verifyButton.setEnabled(false);
        signIn(PhoneAuthProvider.getCredential(verificationId,code));
    }

    private void signIn(PhoneAuthCredential credential) {
        auth.signInWithCredential(credential).addOnCompleteListener(this,task->{
            verifyButton.setEnabled(true);
            if(task.isSuccessful()) {
                FirebaseUser user=auth.getCurrentUser();
                if(user!=null) saveProfileAndContinue(user);
            } else {
                message("فشل التحقق. تأكد من الرمز وحاول مرة ثانية.");
            }
        });
    }

    private void saveProfileAndContinue(FirebaseUser user) {
        Map<String,Object> profile=new HashMap<>();
        profile.put("phone",user.getPhoneNumber());
        profile.put("uid",user.getUid());
        profile.put("updatedAt",com.google.firebase.firestore.FieldValue.serverTimestamp());
        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
            .set(profile,SetOptions.merge())
            .addOnSuccessListener(v->showSignedIn(user))
            .addOnFailureListener(e->{
                message("تم تسجيل الدخول، لكن تعذر حفظ الملف الشخصي: "+e.getLocalizedMessage());
                showSignedIn(user);
            });
    }

    private void showSignedIn(FirebaseUser user) {
        root=column(); root.setPadding(24,36,24,24); root.setBackgroundColor(Color.WHITE);
        TextView title=text("أهلاً بك في WhatsApp Plus",24,green,true);
        TextView number=text(user.getPhoneNumber()==null?"تم تسجيل الدخول":user.getPhoneNumber(),17,ink,false);
        TextView note=text("تم تفعيل تسجيل الدخول برقم الهاتف. الخطوة التالية هي بناء المحادثات الحية وربط الإشعارات.",15,Color.DKGRAY,false);
        note.setPadding(0,20,0,20);
        Button logout=new Button(this); logout.setText("تسجيل الخروج"); logout.setOnClickListener(v->{auth.signOut();codeRequested=false;showPhoneLogin();});
        root.addView(title); root.addView(number); root.addView(note); root.addView(logout);
        user.getIdToken(true).addOnSuccessListener(token->{
            if(Boolean.TRUE.equals(token.getClaims().get("admin"))) {
                TextView admin=text("صلاحية مدير",15,green,true); admin.setPadding(0,18,0,0); root.addView(admin);
            }
        });
        setContentView(root);
    }
}
