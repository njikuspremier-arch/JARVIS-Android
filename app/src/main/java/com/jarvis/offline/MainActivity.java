package com.jarvis.offline;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import java.util.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {
    TextToSpeech tts;
    LinearLayout chat;
    EditText input;
    ScrollView scroll;
    final int VOICE=10;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        tts=new TextToSpeech(this,status->{ if(status==TextToSpeech.SUCCESS) tts.setLanguage(Locale.FRENCH); });
        buildUi();
        say("Bonjour. Je suis JARVIS, assistant Android local. Je peux répondre à quelques demandes, calculer et ouvrir des applications. La reconnaissance vocale utilise le service vocal disponible sur le téléphone.");
    }
    void buildUi(){
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(12,18,32));
        TextView title=new TextView(this); title.setText("J A R V I S  •  Assistant"); title.setTextColor(Color.rgb(80,220,255)); title.setTextSize(22); title.setGravity(Gravity.CENTER); title.setPadding(12,18,12,16); root.addView(title);
        scroll=new ScrollView(this); chat=new LinearLayout(this); chat.setOrientation(1); chat.setPadding(12,8,12,8); scroll.addView(chat); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row=new LinearLayout(this); row.setPadding(8,8,8,12);
        input=new EditText(this); input.setSingleLine(true); input.setHint("Écris une commande…"); input.setTextColor(Color.WHITE); input.setHintTextColor(Color.GRAY); row.addView(input,new LinearLayout.LayoutParams(0,52,1));
        Button send=new Button(this); send.setText("Envoyer"); send.setOnClickListener(v->{String s=input.getText().toString().trim();input.setText("");handle(s);}); row.addView(send);
        Button mic=new Button(this); mic.setText("🎙"); mic.setOnClickListener(v->listen()); row.addView(mic); root.addView(row);
        setContentView(root);
    }
    void bubble(String text,boolean user){
        TextView t=new TextView(this); t.setText(text); t.setTextColor(Color.WHITE); t.setTextSize(16); t.setPadding(14,12,14,12); t.setBackgroundColor(user?Color.rgb(30,70,110):Color.rgb(32,42,58));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6); chat.addView(t,p); scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    void reply(String s){bubble("JARVIS : "+s,false);say(s);}
    void say(String s){if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_ADD,null,"jarvis");}
    void listen(){
        try { Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fr-FR"); i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Parle à JARVIS"); startActivityForResult(i,VOICE); }
        catch(Exception e){reply("La reconnaissance vocale n'est pas disponible sur cet appareil.");}
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==VOICE&&c==RESULT_OK&&d!=null){ArrayList<String> a=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())handle(a.get(0));}}
    void handle(String raw){
        if(raw==null||raw.trim().isEmpty())return; String s=raw.trim().toLowerCase(Locale.FRENCH); bubble("Vous : "+raw,true);
        if(s.matches(".*\\b(bonjour|bonsoir|salut)\\b.*")){reply("Bonjour. En quoi puis-je vous aider ?");return;}
        if(s.contains("heure")){reply("Il est "+new SimpleDateFormat("HH:mm",Locale.FRANCE).format(new Date())+".");return;}
        if(s.contains("date")){reply("Nous sommes le "+new SimpleDateFormat("dd/MM/yyyy",Locale.FRANCE).format(new Date())+".");return;}
        if(s.startsWith("calcul")||s.startsWith("combien")||s.matches(".*[0-9].*[+*/x-].*[0-9].*")){
            String expr=s.replace("calcul","").replace("combien font","").replace("combien","").replace(" ","").replace("×","*").replace("x","*");
            try{double v=eval(expr);reply("Le résultat est "+(v==(long)v?Long.toString((long)v):Double.toString(v)));}catch(Exception e){reply("Je n'ai pas pu interpréter ce calcul. Exemple : 12 + 4 * 3.");}return;
        }
        if(s.startsWith("ouvre ")||s.startsWith("lance ")||s.startsWith("ouvrir ")){String name=s.replaceFirst("^(ouvre|ouvrir|lance)\\s+","").trim();openApp(name);return;}
        if(s.contains("aide")||s.contains("que peux-tu faire")){reply("Je peux donner l'heure et la date, effectuer des calculs simples, lancer certaines applications et répondre à des salutations. Je n'ai pas encore de grand modèle conversationnel hors ligne.");return;}
        reply("Je ne connais pas encore la réponse à cette demande. Essaie « aide », « quelle heure est-il ? », « calcule 12 + 4 » ou « ouvre YouTube ».");
    }
    double eval(String e){
        if(e.isEmpty())throw new IllegalArgumentException();
        return new Object(){int p=-1;int ch(){return ++p<e.length()?e.charAt(p):-1;}int c;void next(){c=ch();}boolean eat(int x){while(c==' ')next();if(c==x){next();return true;}return false;}
        double parse(){next();double x=sum();if(c!=-1)throw new RuntimeException();return x;}
        double sum(){double x=prod();for(;;){if(eat('+'))x+=prod();else if(eat('-'))x-=prod();else return x;}}
        double prod(){double x=atom();for(;;){if(eat('*'))x*=atom();else if(eat('/'))x/=atom();else return x;}}
        double atom(){if(eat('+'))return atom();if(eat('-'))return -atom();double x;int st=p;if(eat('(')){x=sum();eat(')');return x;}while(c>='0'&&c<='9'||c=='.')next();if(st==p)throw new RuntimeException();x=Double.parseDouble(e.substring(st,p));return x;}
        }.parse();
    }
    void openApp(String n){
        PackageManager pm=getPackageManager();
        String[] names={"youtube","chrome","whatsapp","facebook","paramètres","settings","calculatrice","camera","caméra","maps","google"};
        String[] pkgs={"com.google.android.youtube","com.android.chrome","com.whatsapp","com.facebook.katana","com.android.settings","com.android.settings","com.google.android.calculator","com.android.camera","com.android.camera","com.google.android.apps.maps","com.google.android.googlequicksearchbox"};
        for(int k=0;k<names.length;k++)if(n.contains(names[k])){Intent i=pm.getLaunchIntentForPackage(pkgs[k]);if(i!=null){startActivity(i);reply("J'ouvre "+n+".");return;}}
        reply("Je n'ai pas trouvé d'application correspondant à "+n+".");
    }
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
