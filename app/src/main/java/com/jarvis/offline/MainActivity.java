package com.jarvis.offline;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.Manifest;
import java.util.*;
import java.text.SimpleDateFormat;
import java.io.*;
import java.net.*;
import java.util.zip.*;
import org.vosk.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    TextToSpeech tts; LinearLayout chat; EditText input; ScrollView scroll;
    final int MIC=21; boolean ttsReady=false;
    @Override public void onCreate(Bundle b){super.onCreate(b); buildUi(); initVoice(); greet();}
    void initVoice(){tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS){ttsReady=true;tts.setLanguage(Locale.FRENCH);for(android.speech.tts.Voice v:tts.getVoices())if(v.getLocale().getLanguage().equals("fr")&&!v.isNetworkConnectionRequired()){tts.setVoice(v);break;}tts.setSpeechRate(.88f);tts.setPitch(.78f);}});}
    void buildUi(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(Color.rgb(8,15,29));
        TextView title=new TextView(this);title.setText("J A R V I S  //  V2");title.setTextColor(Color.rgb(40,220,255));title.setTextSize(24);title.setGravity(Gravity.CENTER);title.setPadding(12,20,12,16);root.addView(title);
        TextView sub=new TextView(this);sub.setText("Assistant vocal • calculs • savoir local • mémoire");sub.setTextColor(Color.LTGRAY);sub.setGravity(Gravity.CENTER);root.addView(sub);
        scroll=new ScrollView(this);chat=new LinearLayout(this);chat.setOrientation(1);chat.setPadding(12,8,12,8);scroll.addView(chat);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row=new LinearLayout(this);row.setPadding(8,8,8,8);input=new EditText(this);input.setSingleLine(true);input.setHint("Parle ou écris à JARVIS…");input.setTextColor(Color.WHITE);input.setHintTextColor(Color.GRAY);row.addView(input,new LinearLayout.LayoutParams(0,52,1));
        Button send=new Button(this);send.setText("Envoyer");send.setOnClickListener(v->{String s=input.getText().toString();input.setText("");handle(s);});row.addView(send);
        Button mic=new Button(this);mic.setText("🎙");mic.setOnClickListener(v->listenOnce());row.addView(mic);root.addView(row);
        LinearLayout tools=new LinearLayout(this);Button wake=new Button(this);wake.setText("Hey Jarvis (veille)");wake.setOnClickListener(v->startWake());tools.addView(wake,new LinearLayout.LayoutParams(0,52,1));
        Button model=new Button(this);model.setText("Installer voix hors ligne");model.setOnClickListener(v->downloadModel());tools.addView(model,new LinearLayout.LayoutParams(0,52,1));root.addView(tools);
        setContentView(root);
    }
    void bubble(String s,boolean user){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(16);t.setPadding(14,12,14,12);t.setBackgroundColor(user?Color.rgb(25,65,105):Color.rgb(25,37,54));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,6,0,6);chat.addView(t,p);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));}
    void reply(String s){bubble("JARVIS : "+s,false);say(s);remember(s);}
    void say(String s){if(ttsReady)tts.speak(s,TextToSpeech.QUEUE_ADD,null,"jarvis");}
    void greet(){reply("JARVIS version 2 en ligne. Je peux répondre à quelques questions embarquées, calculer, mémoriser une note et ouvrir certaines applications. La reconnaissance Vosk et l’écoute Hey Jarvis demandent l’installation du modèle français et l’autorisation du micro. Mon savoir reste limité : je préfère signaler ce que je ne sais pas.");}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(intent!=null&&intent.hasExtra("command"))handle(intent.getStringExtra("command"));else if(intent!=null&&intent.getBooleanExtra("wake",false))reply("Je vous écoute. Dites votre commande.");}
    void listenOnce(){try{Intent i=new Intent("android.speech.action.RECOGNIZE_SPEECH");i.putExtra("android.speech.extra.LANGUAGE_MODEL","free_form");i.putExtra("android.speech.extra.LANGUAGE","fr-FR");i.putExtra("android.speech.extra.PROMPT","Parle à JARVIS");startActivityForResult(i,10);}catch(Exception e){reply("Reconnaissance vocale système indisponible.");}}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&c==RESULT_OK&&d!=null){ArrayList<String>a=d.getStringArrayListExtra("android.speech.extra.RESULTS");if(a!=null&&!a.isEmpty())handle(a.get(0));}}
    void downloadModel(){
        new AlertDialog.Builder(this).setTitle("Modèle vocal français (41 Mo)").setMessage("Télécharger Vosk small français. Après installation, la reconnaissance peut fonctionner hors connexion. Le modèle demande environ 300 Mo de mémoire en fonctionnement.").setPositiveButton("Télécharger", (x,y)->new Thread(()->{
            try{URL u=new URL("https://alphacephei.com/vosk/models/vosk-model-small-fr-0.22.zip");HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(20000);c.setReadTimeout(60000);InputStream in=c.getInputStream();File zip=new File(getFilesDir(),"frmodel.zip");FileOutputStream out=new FileOutputStream(zip);byte[] b=new byte[8192];int n;while((n=in.read(b))>0)out.write(b,0,n);out.close();in.close();File dest=new File(getFilesDir(),"vosk-model");dest.mkdirs();ZipInputStream zi=new ZipInputStream(new FileInputStream(zip));ZipEntry e;byte[] buf=new byte[8192];while((e=zi.getNextEntry())!=null){String name=e.getName();String rel=name.substring(name.indexOf('/')+1);if(rel.isEmpty())continue;File f=new File(dest,rel);if(e.isDirectory())f.mkdirs();else{f.getParentFile().mkdirs();FileOutputStream fo=new FileOutputStream(f);int k;while((k=zi.read(buf))>0)fo.write(buf,0,k);fo.close();}zi.closeEntry();}zi.close();zip.delete();runOnUiThread(()->reply("Modèle français installé. Tu peux lancer l'écoute Hey Jarvis."));}catch(Exception e){runOnUiThread(()->reply("Échec du téléchargement ou de l'installation du modèle vocal."));}
        }).start()).setNegativeButton("Annuler",null).show();
    }
    void startWake(){if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);return;}File model=new File(getFilesDir(),"vosk-model");if(!new File(model,"am/final.mdl").exists()){reply("Installe d'abord le modèle vocal français avec le bouton dédié.");return;}Intent i=new Intent(this,WakeService.class);i.putExtra("model",model.getAbsolutePath());if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);reply("Écoute Hey Jarvis activée. Pour arrêter, utilise la notification JARVIS.");}
    void remember(String answer){getSharedPreferences("jarvis_memory",0).edit().putString("last_answer",answer).putLong("last_time",System.currentTimeMillis()).apply();}
    String knowledge(String q){String s=q.toLowerCase(Locale.FRENCH);
        if(s.contains("gravité")||s.contains("gravitation"))return "La gravitation est l'interaction entre les masses. Newton donne F = G m1 m2 / r². En relativité générale, elle est décrite comme la courbure de l'espace-temps.";
        if(s.contains("photosynth"))return "La photosynthèse convertit l'énergie lumineuse en énergie chimique : 6 CO₂ + 6 H₂O + lumière → C₆H₁₂O₆ + 6 O₂. Elle se déroule surtout dans les chloroplastes.";
        if(s.contains("atome")||s.contains("électron"))return "Un atome possède un noyau (protons et généralement neutrons) entouré d'électrons. Le nombre de protons détermine l'élément chimique; les électrons gouvernent une grande partie de la chimie.";
        if(s.contains("vitesse de la lumière"))return "La vitesse de la lumière dans le vide est exactement 299 792 458 m/s.";
        if(s.contains("newton")||s.contains("lois du mouvement"))return "Les lois de Newton : inertie; somme des forces égale masse × accélération (ΣF = ma); forces d'action et de réaction égales et opposées, appliquées à deux corps différents.";
        if(s.contains("pythagore"))return "Dans un triangle rectangle, a² + b² = c², où c est l'hypoténuse. Cette relation permet de trouver un côté si les deux autres sont connus.";
        if(s.contains("relativité"))return "La relativité restreinte relie espace et temps et établit que la vitesse de la lumière dans le vide est la même pour les observateurs inertiels. E = mc² exprime l'équivalence masse-énergie.";
        if(s.contains("énergie")&&s.contains("conservation"))return "Dans un système isolé, l'énergie totale se conserve, même si elle change de forme : cinétique, potentielle, thermique, chimique ou électrique.";
        if(s.contains("adn")||s.contains("génétique"))return "L'ADN est une molécule en double hélice formée de nucléotides. Ses séquences portent l'information génétique; l'expression des gènes contribue à la fabrication des ARN et protéines.";
        if(s.contains("cellule"))return "La cellule est l'unité de base du vivant. Les cellules eucaryotes possèdent un noyau et des organites; les procaryotes n'ont pas de noyau délimité par une membrane.";
        if(s.contains("climat")||s.contains("effet de serre"))return "L'effet de serre naturel retient une partie du rayonnement infrarouge et rend la Terre habitable. L'augmentation des gaz à effet de serre d'origine humaine renforce ce phénomène et réchauffe le climat.";
        if(s.contains("machine learning")||s.contains("intelligence artificielle"))return "L'intelligence artificielle regroupe des méthodes permettant à un système d'effectuer des tâches comme reconnaître, prédire ou générer. L'apprentissage automatique ajuste un modèle à partir de données; ses résultats restent à vérifier.";
        if(s.contains("calcul")||s.contains("math")||s.contains("raisonne"))return "Le moteur numérique accepte les parenthèses, priorités, puissances, racines, trigonométrie en degrés, logarithmes et fonctions usuelles. Il peut donner un résultat numérique mais n'est pas un CAS complet : pour une preuve ou un calcul symbolique avancé, il faut un moteur spécialisé.";
        if(s.contains("capacités")||s.contains("que sais-tu"))return "Je peux faire des calculs numériques avec fonctions, expliquer quelques notions scientifiques embarquées, mémoriser une note localement, donner date/heure, lancer certaines applications, écouter ponctuellement ou en service Vosk si installé. Mon savoir embarqué reste limité et extensible.";
        return null;
    }
    void handle(String raw){if(raw==null||raw.trim().isEmpty())return;bubble("Vous : "+raw,true);String s=raw.toLowerCase(Locale.FRENCH).trim();
        if(s.matches(".*\\b(bonjour|bonsoir|salut)\\b.*")){reply("Bonjour. Je suis à votre écoute. Que puis-je faire ?");return;}
        if(s.contains("heure")){reply("Il est "+new SimpleDateFormat("HH:mm",Locale.FRANCE).format(new Date())+".");return;}
        if(s.contains("date")){reply("Nous sommes le "+new SimpleDateFormat("dd/MM/yyyy",Locale.FRANCE).format(new Date())+".");return;}
        if(s.contains("souviens")||s.contains("mémoire")||s.contains("dernière réponse")){String m=getSharedPreferences("jarvis_memory",0).getString("last_answer","Je n'ai pas encore de souvenir enregistré.");reply("Mon dernier souvenir de réponse : "+m);return;}
        if(s.startsWith("note ")||s.startsWith("mémorise ")){String m=raw.substring(raw.indexOf(' ')+1);getSharedPreferences("jarvis_memory",0).edit().putString("note",m).apply();reply("Note enregistrée. Dis « rappelle ma note » pour la retrouver.");return;}
        if(s.contains("rappelle ma note")){reply(getSharedPreferences("jarvis_memory",0).getString("note","Aucune note enregistrée."));return;}
        if(s.contains("aide")||s.contains("capacités")){reply("Je peux : discuter par règles et savoir embarqué, calculer avec fonctions, mémoriser une note, donner date/heure, lancer certaines apps, utiliser le micro ponctuel ou tenter l'écoute Hey Jarvis avec le modèle Vosk téléchargé. Je ne suis pas encore un grand modèle de langage complet.");return;}
        if(s.startsWith("ouvre ")||s.startsWith("lance ")){openApp(s.replaceFirst("^(ouvre|lance)\\s+",""));return;}
        String q=knowledge(s);if(q!=null){reply(q);return;}
        if(s.startsWith("calcule ")||s.startsWith("calcul ")||s.startsWith("combien font ")||s.startsWith("résous ")||s.startsWith("resous ")||s.matches(".*[0-9].*[+*/x×÷^()-].*[0-9].*")||s.matches(".*(sqrt|sin|cos|tan|log|ln|exp|abs|asin|acos|atan|floor|ceil)\\s*\\(.*")){try{reply("Résultat : "+MathExpression.eval(s));return;}catch(Exception e){reply("Je n’ai pas compris cette expression. Exemples : sqrt(81), sin(30), log(100), 2^10, (5+3)*4. Les angles trigonométriques sont en degrés.");return;}}
        reply("Je ne possède pas encore cette information dans mon savoir embarqué. Je préfère l'admettre plutôt que d'inventer. La base de connaissances et le moteur de raisonnement pourront être étendus.");
    }
    void openApp(String n){PackageManager pm=getPackageManager();String[] names={"youtube","chrome","whatsapp","facebook","paramètres","settings","calculatrice","camera","caméra","maps","google"};String[] pkgs={"com.google.android.youtube","com.android.chrome","com.whatsapp","com.facebook.katana","com.android.settings","com.android.settings","com.google.android.calculator","com.android.camera","com.android.camera","com.google.android.apps.maps","com.google.android.googlequicksearchbox"};for(int k=0;k<names.length;k++)if(n.contains(names[k])){Intent i=pm.getLaunchIntentForPackage(pkgs[k]);if(i!=null){startActivity(i);reply("J'ouvre "+n+".");return;}}reply("Application introuvable : "+n);}
    @Override public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
