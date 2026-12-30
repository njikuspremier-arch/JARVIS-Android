package com.jarvis.offline;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.speech.tts.TextToSpeech;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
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
import org.json.JSONObject;

public class MainActivity extends Activity {
    TextToSpeech tts; LinearLayout chat; EditText input; ScrollView scroll; LinearLayout historyPanel; JarvisStore store; long conversationId=-1; boolean historyVisible=false; boolean firstUserMessage=true;
    final int MIC=21, CONTACT=22; String pendingContact=""; boolean pendingDial=false; boolean ttsReady=false; boolean pendingWakeStart=false; ArrayList<String[]> pendingChoices=null; boolean pendingChoiceDial=false;
    @Override public void onCreate(Bundle b){super.onCreate(b); store=new JarvisStore(this); conversationId=store.newConversation("Nouvelle conversation"); buildUi(); initVoice(); greet();}
    void initVoice(){
        tts=new TextToSpeech(this,status->{
            if(status==TextToSpeech.SUCCESS){
                ttsReady=true;
                tts.setLanguage(Locale.FRENCH);
                android.speech.tts.Voice selected=null;
                for(android.speech.tts.Voice v:tts.getVoices()){
                    if(!v.getLocale().getLanguage().equals("fr")||v.isNetworkConnectionRequired())continue;
                    String name=v.getName().toLowerCase(Locale.ROOT);
                    if(name.contains("tom")||name.contains("miro")||name.contains("male")||name.contains("masculine")){
                        selected=v;break;
                    }
                    if(selected==null)selected=v;
                }
                if(selected!=null)tts.setVoice(selected);
                tts.setSpeechRate(.88f);
                tts.setPitch(.88f);
            }
        });
    }
    void openNeuralVoiceSetup(){
        new AlertDialog.Builder(this)
            .setTitle("Voix masculine de JARVIS")
            .setMessage("JARVIS n’a pas encore son propre pack vocal masculin. Il utilise le moteur TTS Android. Sur ton téléphone, le raccourci vers les paramètres TTS n’est pas disponible. Essaie d’ouvrir l’écran officiel d’installation des données vocales Android : il peut proposer des voix françaises à télécharger. Cela ne garantit pas une voix masculine ni une voix façon film JARVIS.")
            .setPositiveButton("Installer les données vocales",(d,w)->{
                try{
                    Intent install=new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                    if(install.resolveActivity(getPackageManager())!=null)startActivity(install);
                    else Toast.makeText(this,"Aucun écran d’installation TTS n’est fourni par le moteur vocal Android installé.",Toast.LENGTH_LONG).show();
                }catch(Exception e){Toast.makeText(this,"Android ne fournit pas d’installateur TTS accessible sur cet appareil.",Toast.LENGTH_LONG).show();}
            })
            .setNegativeButton("Fermer",null).show();
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    android.graphics.drawable.GradientDrawable shape(int color,int stroke,int radius){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    Button hudButton(String label){
        Button b=new Button(this);b.setText(label);b.setTextSize(12);b.setAllCaps(false);
        b.setTextColor(Color.rgb(190,245,255));b.setMinHeight(dp(42));b.setMinimumHeight(dp(42));
        b.setPadding(dp(12),0,dp(12),0);b.setBackground(shape(Color.rgb(12,38,59),Color.rgb(35,150,184),14));
        return b;
    }
    void buildUi(){
        getWindow().setStatusBarColor(Color.rgb(3,10,20));
        getWindow().setNavigationBarColor(Color.rgb(3,10,20));
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        FrameLayout frame=new FrameLayout(this);
        HudBackground wallpaper=new HudBackground(this);frame.addView(wallpaper,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);
        root.setPadding(dp(12),dp(5),dp(12),dp(6));
        frame.addView(root,new FrameLayout.LayoutParams(-1,-1));

        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand=new TextView(this);brand.setText("JARVIS");brand.setTextColor(Color.rgb(65,225,255));
        brand.setTextSize(24);brand.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.BOLD));
        brand.setLetterSpacing(.20f);top.addView(brand,new LinearLayout.LayoutParams(0,dp(42),1));
        Button hist=hudButton("☰  Historique");hist.setOnClickListener(v->toggleHistory());
        Button fresh=hudButton("＋ Nouveau");fresh.setOnClickListener(v->newConversation());
        top.addView(hist,new LinearLayout.LayoutParams(-2,dp(40)));
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-2,dp(40));fp.setMargins(dp(6),0,0,0);top.addView(fresh,fp);
        root.addView(top);

        LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);hero.setGravity(Gravity.CENTER);
        TextView orb=new TextView(this);orb.setText("J");orb.setTextColor(Color.rgb(110,240,255));orb.setTextSize(28);
        orb.setGravity(Gravity.CENTER);orb.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        android.graphics.drawable.GradientDrawable halo=shape(Color.rgb(7,28,47),Color.rgb(52,220,250),60);
        halo.setShape(android.graphics.drawable.GradientDrawable.OVAL);orb.setBackground(halo);android.animation.ObjectAnimator pulse=android.animation.ObjectAnimator.ofFloat(orb,"alpha",0.68f,1f);pulse.setDuration(1500);pulse.setRepeatMode(android.animation.ValueAnimator.REVERSE);pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);pulse.start();
        LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(dp(62),dp(62));op.setMargins(0,dp(4),0,dp(3));hero.addView(orb,op);
        TextView status=new TextView(this);status.setText("SYSTÈME EN LIGNE  •  "+store.learnedCount()+" SAVOIRS PERSONNELS  •  "+OfflineKnowledge.size()+" FICHES");status.setTextColor(Color.rgb(111,190,211));status.setTextSize(10);status.setLetterSpacing(.12f);hero.addView(status);
        root.addView(hero);

        historyPanel=new LinearLayout(this);historyPanel.setOrientation(1);historyPanel.setPadding(dp(8),dp(4),dp(8),dp(4));
        historyPanel.setBackground(shape(Color.rgb(7,23,39),Color.rgb(28,117,145),12));historyPanel.setVisibility(View.GONE);
        root.addView(historyPanel,new LinearLayout.LayoutParams(-1,-2));

        scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);
        chat=new LinearLayout(this);chat.setOrientation(1);chat.setPadding(dp(3),dp(8),dp(3),dp(8));
        scroll.addView(chat,new ScrollView.LayoutParams(-1,-2));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,0,1);cp.setMargins(0,dp(2),0,dp(4));root.addView(scroll,cp);

        LinearLayout composer=new LinearLayout(this);composer.setOrientation(1);
        composer.setPadding(dp(8),dp(7),dp(8),dp(7));composer.setBackground(shape(Color.rgb(5,20,34),Color.rgb(27,119,151),16));
        LinearLayout entry=new LinearLayout(this);entry.setGravity(Gravity.CENTER_VERTICAL);
        input=new EditText(this);input.setSingleLine(false);input.setMinLines(1);input.setMaxLines(3);
        input.setTextSize(16);input.setTextColor(Color.WHITE);input.setHintTextColor(Color.rgb(125,159,174));
        input.setHint("Écris à JARVIS…");input.setPadding(dp(12),dp(7),dp(8),dp(7));
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setBackground(shape(Color.rgb(10,32,49),Color.rgb(25,107,135),12));
        entry.addView(input,new LinearLayout.LayoutParams(0,dp(52),1));
        Button send=hudButton("➤");send.setTextSize(17);send.setTextColor(Color.WHITE);
        send.setBackground(shape(Color.rgb(0,125,157),Color.rgb(70,220,245),12));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(58),dp(50));sp.setMargins(dp(7),0,0,0);entry.addView(send,sp);
        Button mic=hudButton("🎙");mic.setTextSize(18);mic.setOnClickListener(v->startSystemVoiceInput());
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(52),dp(50));mp.setMargins(dp(6),0,0,0);entry.addView(mic,mp);
        send.setOnClickListener(v->{String s=input.getText().toString().trim();if(!s.isEmpty()){input.setText("");handle(s);}});
        composer.addView(entry);

        HorizontalScrollView actionsScroll=new HorizontalScrollView(this);actionsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);
        Button wake=hudButton("◉  Hey Jarvis (diagnostic)");wake.setOnClickListener(v->startWake());actions.addView(wake,new LinearLayout.LayoutParams(-2,dp(38)));
        Button neural=hudButton("◉  Voix masculine / TTS");neural.setOnClickListener(v->openNeuralVoiceSetup());LinearLayout.LayoutParams nep=new LinearLayout.LayoutParams(-2,dp(38));nep.setMargins(dp(7),0,0,0);actions.addView(neural,nep);
        Button model=hudButton("↓  Modèle vocal français");model.setOnClickListener(v->downloadModel());
        LinearLayout.LayoutParams modp=new LinearLayout.LayoutParams(-2,dp(38));modp.setMargins(dp(7),0,0,0);actions.addView(model,modp);
        Button cloud=hudButton("☁  IA en ligne (clé API)");cloud.setOnClickListener(v->configureCloudAI());LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-2,dp(38));clp.setMargins(dp(7),0,0,0);actions.addView(cloud,clp);
        actionsScroll.addView(actions);LinearLayout.LayoutParams asp=new LinearLayout.LayoutParams(-1,dp(42));asp.setMargins(0,dp(5),0,0);composer.addView(actionsScroll,asp);
        root.addView(composer,new LinearLayout.LayoutParams(-1,-2));
        setContentView(frame);
    }
    class HudBackground extends View {
        final android.graphics.Paint p=new android.graphics.Paint(3);
        HudBackground(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        @Override protected void onDraw(android.graphics.Canvas canvas){
            super.onDraw(canvas);int w=getWidth(),h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,Color.rgb(3,11,23),Color.rgb(5,23,39),android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,w,h,p);p.setShader(null);
            p.setColor(Color.argb(22,54,194,224));p.setStrokeWidth(dp(1));
            float cx=w*.5f,cy=h*.24f;
            for(int r=dp(82);r<dp(230);r+=dp(26))canvas.drawCircle(cx,cy,r,p);
            for(int x=dp(12);x<w;x+=dp(26))canvas.drawLine(x,0,x,h,p);
            for(int y=dp(12);y<h;y+=dp(26))canvas.drawLine(0,y,w,y,p);
            p.setColor(Color.argb(32,40,206,238));p.setStrokeWidth(dp(1));
            canvas.drawCircle(cx,cy,dp(54),p);canvas.drawCircle(cx,cy,dp(72),p);
        }
    }
    void bubble(String s,boolean user){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.rgb(225,245,250));t.setTextSize(15);
        t.setLineSpacing(dp(2),1.0f);t.setPadding(dp(14),dp(11),dp(14),dp(11));
        t.setBackground(shape(user?Color.rgb(8,65,91):Color.rgb(12,31,49),user?Color.rgb(22,145,180):Color.rgb(36,100,125),14));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(5));
        chat.addView(t,p);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    void reply(String s){bubble("JARVIS : "+s,false);if(store!=null&&conversationId>0)store.addMessage(conversationId,"assistant",s);say(s);remember(s);}
    void say(String s){if(ttsReady)tts.speak(s,TextToSpeech.QUEUE_ADD,null,"jarvis");}
    void greet(){reply("JARVIS version 3.9 en ligne. Je peux consulter ma base de connaissances hors ligne, apprendre des faits durables, effectuer des calculs numériques, mémoriser des notes et ouvrir certaines applications. La transcription utilise Whisper Tiny multilingue configuré en français, et Hey Jarvis s'appuie sur le même modèle téléchargé. Mon savoir hors ligne reste limité : je préfère signaler ce que je ne sais pas.");}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(intent!=null&&intent.hasExtra("command"))handle(intent.getStringExtra("command"));else if(intent!=null&&intent.getBooleanExtra("wake",false))reply("Je vous écoute. Dites votre commande.");}

    void toggleHistory(){historyVisible=!historyVisible;historyPanel.setVisibility(historyVisible?View.VISIBLE:View.GONE);if(historyVisible)renderHistory();}
    void renderHistory(){historyPanel.removeAllViews();TextView h=new TextView(this);h.setText("HISTORIQUES — vider les messages conserve le titre");h.setTextColor(Color.rgb(40,220,255));h.setPadding(8,8,8,8);historyPanel.addView(h);for(String[] item:store.conversations()){LinearLayout line=new LinearLayout(this);TextView name=new TextView(this);name.setText("▸ "+item[1]);name.setTextColor(Color.WHITE);name.setTextSize(14);name.setPadding(8,10,8,10);line.addView(name,new LinearLayout.LayoutParams(0,-2,1));name.setOnClickListener(v->openConversation(Long.parseLong(item[0])));Button clear=new Button(this);clear.setText("Vider");clear.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Effacer les messages en conservant le titre ?").setPositiveButton("Effacer",(d,w)->{long id=Long.parseLong(item[0]);store.clearConversation(id);if(conversationId==id){chat.removeAllViews();bubble("Contenu effacé. Titre conservé.",false);}renderHistory();}).setNegativeButton("Annuler",null).show());line.addView(clear);historyPanel.addView(line);}}
    void openConversation(long id){conversationId=id;firstUserMessage=false;chat.removeAllViews();for(String[] m:store.messages(id))bubble(("user".equals(m[0])?"Vous : ":"JARVIS : ")+m[1],"user".equals(m[0]));historyVisible=false;historyPanel.setVisibility(View.GONE);}
    void newConversation(){conversationId=store.newConversation("Nouvelle conversation");firstUserMessage=true;chat.removeAllViews();reply("Nouvelle conversation. Que puis-je faire ?");if(historyVisible)renderHistory();}
    void startSystemVoiceInput(){
        try{
            if(!android.speech.SpeechRecognizer.isRecognitionAvailable(this)){
                reply("La reconnaissance vocale Android n’est pas disponible. Installe ou active l’application de reconnaissance vocale Google dans Android.");
                return;
            }
            Intent i=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,"fr-FR");
            i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"fr-FR");
            i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT,"Parle à JARVIS en français");
            i.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS,1);
            startActivityForResult(i,10);
        }catch(Exception e){reply("Impossible de lancer la dictée Android : "+e.getClass().getSimpleName()+". Jarvis reste ouvert.");}
    }
    void listenOnce(){
        if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){pendingWakeStart=false;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);return;}
        if(!whisperModelInstalled()){reply("Le moteur vocal Whisper français n'est pas installé. Appuie sur « Modèle vocal français » pour le télécharger directement dans Jarvis.");return;}
        final ProgressDialog p=new ProgressDialog(this);p.setTitle("Reconnaissance vocale Whisper");p.setMessage("Enregistrement… parle maintenant (8 secondes maximum).");p.setIndeterminate(true);p.setCancelable(false);p.show();
        new Thread(()->{File wav=new File(getCacheDir(),"jarvis-speech.wav");try{
            recordWav(wav,8000);
            runOnUiThread(()->p.setMessage("Whisper transcrit ta phrase en français…"));
            WhisperBridge.INSTANCE.initialize(getApplicationContext(),new File(getFilesDir(),"whisper-tiny.bin").getAbsolutePath());
            String text=WhisperBridge.INSTANCE.transcribe(wav.getAbsolutePath());
            runOnUiThread(()->{p.dismiss();if(text==null||text.trim().isEmpty())reply("Je n'ai pas réussi à reconnaître la phrase. Parle un peu plus près du micro et réessaie.");else handle(text);});
        }catch(Exception e){String msg=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();runOnUiThread(()->{p.dismiss();reply("La transcription Whisper a échoué : "+msg);});}finally{wav.delete();}},"Jarvis-Whisper-Transcription").start();
    }
    void recordWav(File target,int durationMs)throws Exception{
        int rate=16000,channel=AudioFormat.CHANNEL_IN_MONO,encoding=AudioFormat.ENCODING_PCM_16BIT;
        int min=AudioRecord.getMinBufferSize(rate,channel,encoding);if(min<=0)throw new IOException("Configuration micro invalide");
        AudioRecord rec=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,rate,channel,encoding,Math.max(min*2,8192));
        if(rec.getState()!=AudioRecord.STATE_INITIALIZED){rec.release();throw new IOException("Microphone non initialisé");}
        int samples=rate*durationMs/1000;byte[] pcm=new byte[samples*2];short[] buf=new short[4096];int at=0;
        try{rec.startRecording();long end=System.currentTimeMillis()+durationMs;while(at<samples*2&&System.currentTimeMillis()<end){int n=rec.read(buf,0,Math.min(buf.length,(samples*2-at)/2));if(n>0){for(int z=0;z<n&&at<pcm.length;z++){pcm[at++]=(byte)(buf[z]&255);pcm[at++]=(byte)((buf[z]>>8)&255);}}} }finally{try{rec.stop();}catch(Exception ignored){}rec.release();}
        try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(target)))){out.writeBytes("RIFF");writeLe(out,36+at,4);out.writeBytes("WAVE");out.writeBytes("fmt ");writeLe(out,16,4);writeLe(out,1,2);writeLe(out,1,2);writeLe(out,rate,4);writeLe(out,rate*2,4);writeLe(out,2,2);writeLe(out,16,2);out.writeBytes("data");writeLe(out,at,4);out.write(pcm,0,at);}
    }
    void writeLe(DataOutputStream o,int v,int n)throws IOException{for(int i=0;i<n;i++)o.writeByte((v>>(8*i))&255);}
@Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==MIC){if(grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED){if(pendingWakeStart){pendingWakeStart=false;startWake();}else listenOnce();}else reply("L'autorisation du microphone est nécessaire pour la reconnaissance vocale hors ligne.");}
        if(requestCode==CONTACT){if(grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED)searchContact(pendingContact,pendingDial);else reply("L'accès aux contacts est refusé. Tu peux l'autoriser dans les paramètres Android.");}if(requestCode==23){if(grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED)placeCall("le contact sélectionné",pendingContact);else reply("L’autorisation d’appel est refusée. Je ne peux pas lancer l’appel automatiquement.");}
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&c==RESULT_OK&&d!=null){ArrayList<String>a=d.getStringArrayListExtra("android.speech.extra.RESULTS");if(a!=null&&!a.isEmpty())handle(a.get(0));}}
    boolean whisperModelInstalled(){File f=new File(getFilesDir(),"whisper-tiny.bin");return f.isFile()&&f.length()>70000000;}
    boolean modelInstalled(){return whisperModelInstalled();}
    void downloadModel(){
        if(whisperModelInstalled()){reply("Le moteur Whisper Tiny multilingue est déjà installé. Il transcrit le français hors ligne.");return;}
        final ProgressDialog progress=new ProgressDialog(this);progress.setTitle("Moteur vocal français Whisper");progress.setMessage("Téléchargement direct du modèle (~78 Mo)…");progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);progress.setIndeterminate(false);progress.setCancelable(false);progress.setMax(100);progress.show();
        new Thread(()->{File tmp=new File(getFilesDir(),"whisper-tiny-download.tmp"),dest=new File(getFilesDir(),"whisper-tiny.bin");HttpURLConnection conn=null;try{
            URL url=new URL("https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin");conn=(HttpURLConnection)url.openConnection();conn.setConnectTimeout(25000);conn.setReadTimeout(120000);conn.setInstanceFollowRedirects(true);conn.setRequestProperty("User-Agent","JARVIS-Android/3.8");long offset=tmp.exists()?tmp.length():0;if(offset>0)conn.setRequestProperty("Range","bytes="+offset+"-");conn.connect();int code=conn.getResponseCode();if(offset>0&&code==200){offset=0;tmp.delete();}else if(offset>0&&code!=206)throw new IOException("Reprise du téléchargement refusée (HTTP "+code+")");else if(offset==0&&(code<200||code>=300))throw new IOException("HTTP "+code);long total=conn.getContentLengthLong()+(offset>0?offset:0);byte[] b=new byte[16384];long received=offset;try(InputStream in=conn.getInputStream();FileOutputStream out=new FileOutputStream(tmp,offset>0)){int n;while((n=in.read(b))!=-1){out.write(b,0,n);received+=n;if(total>0){int pct=(int)Math.min(100,received*100/total);runOnUiThread(()->{progress.setIndeterminate(false);progress.setProgress(pct);progress.setMessage("Whisper Tiny : "+pct+" % — téléchargement reprenable");});}}out.getFD().sync();}
            if(tmp.length()<70000000)throw new IOException("Le fichier téléchargé est incomplet (moins de 70 Mo)");if(dest.exists()&&!dest.delete())throw new IOException("Impossible de remplacer l'ancien modèle");if(!tmp.renameTo(dest))throw new IOException("Impossible d'installer le modèle dans le stockage privé de Jarvis");WhisperBridge.INSTANCE.initialize(getApplicationContext(),dest.getAbsolutePath());runOnUiThread(()->{progress.dismiss();reply("Whisper Tiny multilingue est installé et prêt. La transcription française fonctionne hors ligne, directement dans Jarvis.");});
        }catch(Exception e){String msg=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();runOnUiThread(()->{progress.dismiss();reply("Téléchargement ou initialisation de Whisper interrompu : "+msg+". Le fichier partiel est conservé; réappuie sur Modèle vocal français pour reprendre si le serveur le permet.");});}finally{if(conn!=null)conn.disconnect();}},"Jarvis-Whisper-Model-Download").start();
    }
    void deleteTree(File f){if(f==null||!f.exists())return;if(f.isDirectory()){File[] a=f.listFiles();if(a!=null)for(File x:a)deleteTree(x);}f.delete();}
void startWake(){reply("Hey Jarvis en écoute permanente est temporairement désactivé pour éviter les arrêts forcés du téléphone. Le moteur Whisper en boucle peut provoquer un crash natif ou saturer la mémoire. Utilise le bouton 🎙 pour dicter à Jarvis sans fermer l’application. Le mode réveil sera réactivé après correction du service d’écoute et test mémoire.");}
    void remember(String answer){getSharedPreferences("jarvis_memory",0).edit().putString("last_answer",answer).putLong("last_time",System.currentTimeMillis()).apply();}
    // Nettoie les phrases, corrige quelques erreurs fréquentes et ramène les synonymes vers des intentions connues.
    String normalize(String raw){
        String s=LanguageUnderstanding.clean(raw);
        s=java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+","");
        s=s.replaceAll("[’‘´]","'");
        s=s.replaceAll("\\b(jarv[iy]s|jerv[iy]s)\\b","jarvis");
        s=s.replaceAll("\\b(calculez|calculer|calculler|calcul|calcule moi|fait le calcul)\\b","calcule");
        s=s.replaceAll("\\b(ouvrir|ouvres|open|lancer|lance|demarre|démarre)\\b","ouvre");
        s=s.replaceAll("\\b(c'est quoi|c quoi|qu'est ce que|quest ce que|que signifie|definition de)\\b","definition");
        s=s.replaceAll("\\b(explique moi|peux tu expliquer|detaille)\\b","explique");
        s=s.replaceAll("\\b(gravitee|graviter|gravitation)\\b","gravite");
        s=s.replaceAll("\\b(photosynthese|photosynthèse)\\b","photosynthese");
        s=s.replaceAll("\\b(inteligence artificielle|intelligence artificielle|ia)\\b","intelligence artificielle");
        s=s.replaceAll("\\b(s'il te plait|stp|svp)\\b","");
        s=s.replaceAll("\\b(combien vaut|combien fait)\\b","combien font");
        s=s.replaceAll("\\b(sa veut dire|ca veut dire)\\b","ça veut dire");
        s=s.replaceAll("\\b(memorise|memoriser)\\b","mémorise");
        s=s.replaceAll("\\b(rappel moi)\\b","rappelle moi");
        s=s.replaceAll("(?<=\\d),(?=\\d)",".");
        s=s.replaceAll("[!?.,;:]+"," ").replaceAll("\\s+"," ").trim();
        return s;
    }
    boolean hasAny(String s,String... words){for(String w:words)if(s.contains(w))return true;return false;}
    String knowledge(String q){String original=q==null?"":q.toLowerCase(Locale.ROOT);String s=normalize(q)+" "+original;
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
        if(hasAny(s,"planète","terre","système solaire"))return "La Terre est la troisième planète du Soleil. Elle tourne sur elle-même en environ 24 heures et autour du Soleil en environ 365,25 jours. Le système solaire comprend le Soleil, huit planètes et de nombreux petits corps.";
        if(hasAny(s,"lune","satellite naturel"))return "La Lune est le satellite naturel de la Terre. Elle réfléchit la lumière du Soleil et ses phases apparentes dépendent de la géométrie Soleil-Terre-Lune.";
        if(hasAny(s,"eau","h2o"))return "L'eau est H₂O : chaque molécule contient deux atomes d'hydrogène et un atome d'oxygène. À pression ordinaire, elle gèle près de 0 °C et bout près de 100 °C.";
        if(hasAny(s,"ph","acidité","acide et base"))return "Le pH mesure l'acidité d'une solution aqueuse : en convention courante, pH inférieur à 7 acide, 7 neutre et supérieur à 7 basique à 25 °C.";
        if(hasAny(s,"électricité","courant électrique","tension"))return "Le courant électrique est un déplacement net de charges. La tension est une différence de potentiel. Pour un conducteur ohmique, la loi d'Ohm est U = R × I.";
        if(hasAny(s,"force","masse et poids","poids d'un objet"))return "La masse mesure l'inertie en kilogrammes; le poids est une force gravitationnelle en newtons. Près de la surface terrestre, P = m × g avec g ≈ 9,81 m/s².";
        if(hasAny(s,"vitesse","accélération"))return "La vitesse moyenne vaut distance divisée par durée. L'accélération décrit la variation de vitesse par unité de temps et s'exprime en m/s².";
        if(hasAny(s,"division cellulaire","mitose","méiose"))return "La mitose produit généralement deux cellules filles génétiquement proches de la cellule mère. La méiose produit des cellules haploïdes et contribue à la diversité génétique.";
        if(hasAny(s,"respiration cellulaire","respiration des cellules"))return "La respiration cellulaire libère de l'énergie utilisable à partir de nutriments, souvent avec du dioxygène. Chez les eucaryotes, une grande partie se déroule dans les mitochondries.";
        if(hasAny(s,"évolution","sélection naturelle"))return "L'évolution biologique correspond aux changements héréditaires des populations au fil des générations. La sélection naturelle favorise, dans un environnement donné, certains traits qui améliorent la reproduction.";
        if(hasAny(s,"big bang","origine de l'univers"))return "Le modèle du Big Bang décrit l'évolution de l'Univers depuis un état très chaud et dense il y a environ 13,8 milliards d'années. Il ne décrit pas simplement une explosion dans un espace préexistant.";
        if(hasAny(s,"trou noir","black hole"))return "Un trou noir est une région de l'espace-temps dont la gravité est si intense qu'au-delà de l'horizon des événements, aucun signal ne peut s'échapper vers l'extérieur.";
        if(hasAny(s,"météo","temps qu'il fait","climat et météo"))return "La météo décrit l'état de l'atmosphère à court terme; le climat décrit les tendances et statistiques météorologiques sur de longues périodes.";
        if(hasAny(s,"démocratie","république"))return "La démocratie est un système où le pouvoir politique dépend du peuple, souvent par des élections et des institutions. Une république est un régime où la fonction de chef d'État n'est généralement pas héréditaire; les deux notions ne sont pas synonymes.";
        if(hasAny(s,"fraction","pourcentage"))return "Un pourcentage est une fraction sur 100. Pour calculer p % de N, on fait N × p ÷ 100. Une fraction a/b représente a divisé par b, avec b non nul.";
        if(hasAny(s,"équation du second degré","quadratique"))return "Une équation ax² + bx + c = 0 avec a non nul a pour discriminant Δ = b² − 4ac. Si Δ > 0, elle a deux racines réelles; Δ = 0, une racine double; Δ < 0, pas de racine réelle.";
        if(hasAny(s,"dérivée","derivee"))return "La dérivée mesure le taux de variation instantané d'une fonction. Quelques règles : (xⁿ)' = n xⁿ⁻¹, (sin x)' = cos x en radians, et (f+g)' = f'+g'.";
        if(hasAny(s,"intégrale","integrale"))return "Une intégrale définie peut représenter une accumulation ou une aire algébrique. Le théorème fondamental relie intégration et dérivation : une primitive F de f donne ∫ₐᵇ f(x)dx = F(b)−F(a).";
        if(hasAny(s,"univers","cosmos"))return "L'Univers observable contient des galaxies, étoiles, planètes, gaz et matière/énergie dont une partie est encore mal comprise. Les observations indiquent une expansion cosmique.";
        if(hasAny(s,"langage de programmation","programmer","algorithme"))return "Un algorithme est une suite finie d'étapes pour résoudre un problème. Un langage de programmation permet d'exprimer ces étapes sous une forme exécutable par un ordinateur.";
        if(hasAny(s,"internet","web"))return "Internet est un réseau mondial de réseaux utilisant notamment TCP/IP. Le Web est un service qui fonctionne dessus et utilise des ressources reliées par des URL, souvent accessibles via HTTP/HTTPS.";
        if(hasAny(s,"sécurité informatique","mot de passe"))return "Pour protéger un compte, utilise un mot de passe unique et long, active l'authentification à deux facteurs, garde les logiciels à jour et évite de partager les codes de connexion.";
        if(hasAny(s,"synonyme","vocabulaire","sémantique","semantique","comprends-tu","comprendre une phrase"))return "Je reconnais quelques synonymes, formulations proches et fautes fréquentes grâce à des règles de normalisation. Je ne comprends pas encore librement toutes les phrases : si un mot est inconnu ou si la demande est trop ambiguë, je peux demander une reformulation.";
        if(s.contains("capacites")||s.contains("que sais tu")||s.contains("qu'est ce que tu sais")||s.contains("que peux tu faire"))return "Je peux faire des calculs numériques avec fonctions, expliquer quelques notions scientifiques embarquées, mémoriser une note localement, donner date/heure, lancer certaines applications, transcrire en français avec Whisper hors ligne et activer Hey Jarvis avec Whisper. Mon savoir embarqué reste limité et extensible.";
        return null;
    }
    boolean learnFrom(String raw,String normalized){
        String r=raw.trim().toLowerCase(Locale.ROOT);
        java.util.regex.Matcher m;
        m=java.util.regex.Pattern.compile("^(?:on dit )?(.+?) en (.+?)[,:]\\s*(.+)$",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(r);
        if(m.matches()){String subject=m.group(1).trim(),language=m.group(2).trim(),answer=m.group(3).trim();saveLearned("comment dit on "+subject+" en "+language,answer,subject+" en "+language+" : "+answer,subject+" "+language);return true;}
        m=java.util.regex.Pattern.compile("^(.+?) en (.+?)\\s+(?:se dit|veut dire|signifie|c'est|est)\\s+(.+)$",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(r);
        if(m.matches()){String subject=m.group(1).trim(),context=m.group(2).trim(),answer=m.group(3).trim();saveLearned(subject+" en "+context,answer,subject+" en "+context+" : "+answer,subject+" "+context);return true;}
        m=java.util.regex.Pattern.compile("^(?:apprends|retiens|memorise|mémorise) que (.+?)\\s*(?:=|:|,|\\best\\b|\\bc'est\\b|\\bse dit\\b)\\s*(.+)$",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(r);
        if(m.matches()){String subject=m.group(1).trim(),answer=m.group(2).trim();saveLearned(subject,answer,subject+" : "+answer,subject);return true;}
        return false;
    }
    void saveLearned(String prompt,String answer,String fact,String terms){
        String p=normalize(prompt);String k=keywords(normalize(terms));
        store.learn(p,answer,fact,k);
        reply("Apprentissage enregistré dans ma mémoire permanente : "+fact+". Cette connaissance survivra à l'effacement des messages de cette conversation.");
    }

    // Android action layer: web search, contact lookup/call handoff and local audio.
    void summarizeWebPage(String address){
        String key=getSharedPreferences("jarvis_cloud",0).getString("api_key","");
        if(key.isEmpty()||!hasInternet()){reply("Pour lire et résumer une page web, configure d'abord l'IA connectée et vérifie Internet. Les réponses hors ligne restent disponibles.");return;}
        bubble("JARVIS : Je lis la page et prépare une synthèse…",false);
        new Thread(()->{try{
            String page=WebResearch.fetchText(address);
            String question="Résume et analyse cette page web en français clair. Distingue les faits principaux, les points importants et les limites éventuelles. N'invente rien; précise si le contenu semble incomplet. URL : "+address+"\\nCONTENU EXTRAIT :\\n"+page;
            askCloud(question,key);
        }catch(Exception e){runOnUiThread(()->reply("Lecture de la page impossible : "+e.getMessage()));}}).start();
    }
    void searchWeb(String query){String key=getSharedPreferences("jarvis_cloud",0).getString("api_key","");if(key.isEmpty()){reply("Pour répondre aux recherches web directement dans Jarvis, configure une clé IA dans le bouton IA connectée. Aucun navigateur ne sera ouvert automatiquement.");return;}if(!hasInternet()){reply("Internet est désactivé. Je peux répondre avec mes connaissances hors ligne, mais pas faire une recherche actuelle.");return;}askCloud("Recherche sur le Web et réponds directement dans Jarvis à cette question : "+query+". Utilise les sources web si disponibles, indique les faits importants et signale l'incertitude.",key);}
    void searchContact(String name,boolean dial){if(name==null||name.trim().isEmpty()){reply("Dis le nom de la personne à appeler.");return;}
        if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.READ_CONTACTS)!=PackageManager.PERMISSION_GRANTED){pendingContact=name;pendingDial=dial;requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},CONTACT);return;}
        try{
            android.database.Cursor cur=getContentResolver().query(android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER},
                android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME+" LIKE ?",new String[]{"%"+name+"%"},
                android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME+" ASC");
            if(cur==null){reply("Je ne peux pas accéder aux contacts.");return;}
            ArrayList<String[]> matches=new ArrayList<>();
            while(cur.moveToNext()&&matches.size()<8)matches.add(new String[]{cur.getString(0),cur.getString(1)});
            cur.close();
            if(matches.isEmpty()){reply("Aucun contact trouvé pour "+name+". Vérifie que les contacts sont autorisés.");return;}
            if(matches.size()==1){String[] m=matches.get(0);if(dial)placeCall(m[0],m[1]);else reply(m[0]+" : "+m[1]);return;}
            String[] labels=new String[matches.size()];for(int x=0;x<matches.size();x++)labels[x]=matches.get(x)[0]+" — "+matches.get(x)[1];
            pendingChoices=matches;pendingChoiceDial=dial;StringBuilder list=new StringBuilder("J’ai trouvé plusieurs contacts : ");for(int x=0;x<matches.size();x++)list.append("\n").append(x+1).append(". ").append(matches.get(x)[0]);reply(list+"\nDis le numéro du choix ou le nom complet.");
        }catch(SecurityException e){reply("Autorise l'accès aux contacts dans les paramètres Android puis réessaie.");}catch(Exception e){reply("Erreur lors de la recherche de contact.");}
    }
    void placeCall(String name,String number){try{if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.CALL_PHONE)!=PackageManager.PERMISSION_GRANTED){pendingContact=number;requestPermissions(new String[]{Manifest.permission.CALL_PHONE},23);reply("L’autorisation d’appel est nécessaire une seule fois. Après accord Android, Jarvis lancera l’appel directement.");return;}Intent call=new Intent(Intent.ACTION_CALL,Uri.parse("tel:"+Uri.encode(number)));if(call.resolveActivity(getPackageManager())!=null){startActivity(call);reply("Lancement de l’appel vers "+name+".");}else{Intent dial=new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(number)));if(dial.resolveActivity(getPackageManager())!=null){startActivity(dial);reply("Android ne permet pas l’appel direct ici. Le composeur est ouvert pour "+name+".");}else reply("Aucune application téléphonique n’est disponible.");}}catch(SecurityException e){reply("Android a refusé l’appel. Vérifie l’autorisation Téléphone.");}catch(Exception e){reply("Impossible de lancer l’appel vers "+name+" ("+e.getClass().getSimpleName()+").");}}
    void reportBattery(){
        Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(i==null){reply("Je ne peux pas lire l'état de la batterie.");return;}
        int level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        int pct=(level>=0&&scale>0)?Math.round(level*100f/scale):-1;
        int status=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
        String charging=(status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL)?" et en charge":"";
        reply(pct>=0?"Batterie à "+pct+" %"+charging+".":"Niveau de batterie indisponible.");
    }
    void adjustVolume(boolean up){
        try{android.media.AudioManager a=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);if(a!=null){a.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,up?android.media.AudioManager.ADJUST_RAISE:android.media.AudioManager.ADJUST_LOWER,android.media.AudioManager.FLAG_SHOW_UI);reply(up?"J'augmente le volume multimédia.":"Je baisse le volume multimédia.");}}
        catch(Exception e){reply("Le réglage du volume n'est pas disponible.");}
    }
    void openSystemSettings(String kind){
        Intent i;
        if("bluetooth".equals(kind))i=new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
        else if("wifi".equals(kind))i=new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS);
        else if("alarme".equals(kind))i=new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS);
        else i=new Intent(android.provider.Settings.ACTION_SETTINGS);
        try{startActivity(i);reply("J'ouvre les réglages "+kind+" d'Android.");}
        catch(Exception e){reply("Android ne permet pas d'ouvrir ces réglages sur ce téléphone.");}
    }
    void createTimer(String raw){
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s*(secondes?|secs?|minutes?|mins?|heures?|h)",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(raw);
        if(!m.find()){reply("Pour créer un minuteur, dis par exemple : « minuteur 5 minutes ».");return;}
        int n=Integer.parseInt(m.group(1));String unit=m.group(2).toLowerCase(Locale.ROOT);int seconds=n;
        if(unit.startsWith("min"))seconds=n*60;else if(unit.startsWith("h"))seconds=n*3600;
        try{Intent i=new Intent(android.provider.AlarmClock.ACTION_SET_TIMER).putExtra(android.provider.AlarmClock.EXTRA_LENGTH,seconds).putExtra(android.provider.AlarmClock.EXTRA_MESSAGE,"Minuteur JARVIS").putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI,false);startActivity(i);reply("Je transmets un minuteur de "+n+" "+unit+" à l'application Horloge Android pour validation.");}
        catch(Exception e){reply("Impossible d'ouvrir l'application Horloge pour ce minuteur.");}
    }
    void openLocalMusic(){
        try{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.parse("content://media/external/audio/media"),"audio/*");i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);reply("J'essaie d'ouvrir le lecteur audio pour ta musique locale. Le lecteur installé choisira les morceaux.");}
        catch(Exception e){reply("Je n'ai pas trouvé de lecteur audio pour la musique locale.");}
    }
    boolean isWebRequest(String s){return s.startsWith("cherche sur internet ")||s.startsWith("recherche internet ")||s.startsWith("recherche sur le web ")||s.startsWith("google ")||s.startsWith("cherche en ligne ")||s.startsWith("actualite ");}
    String webQuery(String s){return s.replaceFirst("^(cherche sur internet|recherche internet|recherche sur le web|google|cherche en ligne|actualite)\\s*","").trim();}
    void configureCloudAI(){
        EditText key=new EditText(this);key.setSingleLine(true);key.setHint("Clé API Gemini (Google AI Studio)");key.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);key.setText(getSharedPreferences("jarvis_cloud",0).getString("api_key",""));
        new AlertDialog.Builder(this).setTitle("Cerveau IA connecté").setMessage("Jarvis utilise Gemini via l’API Google : ce n’est pas un compte IA déjà inclus dans l’application, donc une clé API est nécessaire pour envoyer ta question au modèle distant et recevoir sa réponse dans le chat Jarvis. La clé est stockée dans les préférences locales de l’app. Internet est requis et l’usage peut être soumis aux quotas ou conditions du fournisseur. Sans clé ou sans réseau, Jarvis reste en mode hors ligne.").setView(key).setPositiveButton("Enregistrer",(d,w)->{String k=key.getText().toString().trim();getSharedPreferences("jarvis_cloud",0).edit().putString("api_key",k).apply();Toast.makeText(this,k.isEmpty()?"Clé effacée — mode hors ligne":"Clé API enregistrée",Toast.LENGTH_LONG).show();reply(k.isEmpty()?"Clé effacée. Je reste en mode hors ligne.":"Clé enregistrée. Mon cerveau cloud sera utilisé pour les questions générales lorsque le réseau sera disponible.");}).setNeutralButton("Tester",(d,w)->{String k=key.getText().toString().trim();if(k.isEmpty())Toast.makeText(this,"Saisis d’abord une clé API Gemini.",Toast.LENGTH_LONG).show();else{Toast.makeText(this,"Test Gemini lancé — la réponse apparaîtra dans le chat Jarvis.",Toast.LENGTH_LONG).show();askCloud("Réponds simplement : connexion testée.",k);}}).setNegativeButton("Annuler",null).show();
    }
    boolean hasInternet(){try{android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);if(cm==null)return false;android.net.Network n=cm.getActiveNetwork();if(n==null)return false;android.net.NetworkCapabilities c=cm.getNetworkCapabilities(n);return c!=null&&c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)&&c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);}catch(Exception e){return false;}}
    void askCloud(String question,String key){
        bubble("JARVIS : Je réfléchis avec l'IA connectée…",false);
        new Thread(()->{try{StringBuilder prompt=new StringBuilder("Tu es JARVIS, assistant Android francophone. Réponds en français clair, logique, structuré et adapté à la question. Ne prétends pas effectuer une action Android si elle n'a pas été exécutée. Si tu ignores un fait ou s'il est incertain, dis-le.\\nGuides de raisonnement et connaissances : ");for(String note:CloudBrainNotes.TOPICS)prompt.append(note).append(" ");ArrayList<String[]> recent=store.messages(conversationId);int from=Math.max(0,recent.size()-8);prompt.append("\\nContexte récent de conversation : ");for(int ri=from;ri<recent.size();ri++){String[] turn=recent.get(ri);prompt.append("user".equals(turn[0])?"\\nUtilisateur : ":"\\nJARVIS : ").append(turn[1]);}prompt.append("\\nQuestion utilisateur : ").append(question);String context=prompt.toString();JSONObject part=new JSONObject().put("text",context);JSONObject body=new JSONObject().put("contents",new org.json.JSONArray().put(new JSONObject().put("parts",new org.json.JSONArray().put(part)))).put("generationConfig",new JSONObject().put("temperature",0.35).put("maxOutputTokens",1800)).put("tools",new org.json.JSONArray().put(new JSONObject().put("google_search",new JSONObject())));URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="+URLEncoder.encode(key,"UTF-8"));HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setRequestMethod("POST");c.setConnectTimeout(20000);c.setReadTimeout(60000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes("UTF-8"));}int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);String json=out.toString("UTF-8");if(code<200||code>=300)throw new IOException("Erreur API "+code+" : "+json);JSONObject root=new JSONObject(json);String answer=root.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim();runOnUiThread(()->reply(answer));c.disconnect();}catch(Exception e){runOnUiThread(()->reply("L'IA connectée n'a pas répondu ("+e.getMessage()+"). Je peux continuer hors ligne ou réessayer quand le réseau/la clé API sera corrigé."));}}).start();
    }
    void handle(String raw){if(raw==null||raw.trim().isEmpty())return;bubble("Vous : "+raw,true);if(store!=null&&conversationId>0){store.addMessage(conversationId,"user",raw);if(firstUserMessage){store.setTitle(conversationId,raw);firstUserMessage=false;}}if(raw.toLowerCase(Locale.ROOT).matches("(?s).*(résume|resume|analyse|explique|lis)\\s+(cette\\s+)?(page|site|lien)\\s+https?://.*")){
            java.util.regex.Matcher um=java.util.regex.Pattern.compile("https?://[^\\s]+",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(raw);
            if(um.find()){summarizeWebPage(um.group());return;}
        }
        String s=normalize(raw);
        if(pendingChoices!=null){
            String choice=s.trim();int index=-1;
            try{index=Integer.parseInt(choice.replaceAll("[^0-9]",""))-1;}catch(Exception ignored){}
            if(index>=0&&index<pendingChoices.size()){
                String[] selected=pendingChoices.get(index);pendingChoices=null;
                if(pendingChoiceDial)placeCall(selected[0],selected[1]);else reply(selected[0]+" : "+selected[1]);return;
            }
            for(String[] candidate:pendingChoices){
                String candidateName=normalize(candidate[0]);
                if(candidateName.equals(s)||candidateName.contains(s)){
                    pendingChoices=null;
                    if(pendingChoiceDial)placeCall(candidate[0],candidate[1]);else reply(candidate[0]+" : "+candidate[1]);return;
                }
            }
        }
        android.content.SharedPreferences prefs=getSharedPreferences("jarvis_memory",0);
        boolean follow=s.matches("^(et )?(pourquoi|comment|explique davantage|explique|developpe|detaille|donne un exemple|et ensuite|et ca|et cela|et lui|et elle|plus precisement|continue|resume|qu est ce que cela signifie|quelle est la difference|peux tu preciser|dis en plus|plus simplement|simple|repete|répète|pourquoi ca|comment ca).*$");
        if(follow){String topic=prefs.getString("last_topic","");if(!topic.isEmpty())s=normalize(topic)+" "+s;}
        else if(!s.matches(".*\\b(bonjour|bonsoir|salut|heure|date)\\b.*"))prefs.edit().putString("last_topic",raw).apply();

        // Conversation memory commands (persistent transcript, separate learned facts).
        if(s.contains("resume notre conversation")||s.contains("résume notre conversation")||s.contains("resume la conversation")||s.contains("resume ce qu'on a dit")){
            ArrayList<String[]> msgs=store.messages(conversationId);StringBuilder summary=new StringBuilder("Dans cette conversation, nous avons parlé de : ");
            int start=Math.max(0,msgs.size()-10);int shown=0;
            for(int i=start;i<msgs.size();i++){String[] m=msgs.get(i);if("user".equals(m[0])){if(shown++>0)summary.append(" ; ");String body=m[1];summary.append(body.length()>95?body.substring(0,95)+"…":body);}}
            if(shown==0)summary.append("rien encore.");reply(summary.toString());return;
        }
        if(s.contains("qu'est ce que je t'ai demande")||s.contains("que t'ai je demande")||s.contains("ma derniere question")||s.contains("derniere demande")){
            ArrayList<String[]> msgs=store.messages(conversationId);for(int i=msgs.size()-1;i>=0;i--)if("user".equals(msgs.get(i)[0])){reply("Ta dernière demande était : "+msgs.get(i)[1]);return;}reply("Tu ne m'as pas encore posé de question dans cette conversation.");return;
        }
        if(s.contains("reformule ta derniere reponse")||s.contains("redis autrement")||s.contains("explique ta derniere reponse")){
            String answer=prefs.getString("last_answer","");if(answer.isEmpty())reply("Je n'ai pas encore de réponse à reformuler.");else reply("Je peux la reformuler plus simplement : "+answer);return;
        }
        if(learnFrom(raw,s))return;
        String learned=store.findLearned(s);if(learned!=null){reply("D'après ce que tu m'as appris : "+learned);return;}
        if(s.matches(".*\\b(bonjour|bonsoir|salut)\\b.*")){reply("Bonjour. Je suis à votre écoute. Que puis-je faire ?");return;}
        if(s.contains("heure")){reply("Il est "+new SimpleDateFormat("HH:mm",Locale.FRANCE).format(new Date())+".");return;}
        if(s.contains("date")){reply("Nous sommes le "+new SimpleDateFormat("dd/MM/yyyy",Locale.FRANCE).format(new Date())+".");return;}
        if(s.contains("souviens")||s.contains("memoire")||s.contains("derniere reponse")){String m=getSharedPreferences("jarvis_memory",0).getString("last_answer","Je n'ai pas encore de souvenir enregistré.");reply("Mon dernier souvenir de réponse : "+m);return;}
        if(s.startsWith("note ")||s.startsWith("memorise ")){String m=raw.substring(raw.indexOf(' ')+1);getSharedPreferences("jarvis_memory",0).edit().putString("note",m).apply();reply("Note enregistrée. Dis « rappelle ma note » pour la retrouver.");return;}
        if(s.contains("rappelle ma note")){reply(getSharedPreferences("jarvis_memory",0).getString("note","Aucune note enregistrée."));return;}
        if(s.startsWith("rappelle moi ")||s.startsWith("rappelle-moi ")){if(JarvisReminder.scheduleFromFrench(this,raw))reply("Rappel programmé localement. Je te notifierai au moment prévu.");else reply("Je peux programmer un rappel relatif : « rappelle-moi de réviser dans 20 minutes ».");return;}
        if(s.contains("aide")||s.contains("capacites")){reply("Je peux discuter avec mon savoir embarqué, comprendre certaines formulations proches et fautes fréquentes, suivre un sujet sur quelques échanges, rappeler la dernière question ou reformuler ma réponse, calculer, apprendre des faits durables, mémoriser une note, donner date/heure, lancer les apps installées, rechercher un contact, ouvrir le composeur, lancer la musique locale, ouvrir une recherche Internet, utiliser la transcription Whisper hors ligne et Hey Jarvis avec Whisper. Mon dialogue et mon raisonnement restent limités : je ne suis pas encore un modèle génératif.");return;}

        if(s.contains("batterie")||s.contains("niveau de charge")){reportBattery();return;}
        if(s.contains("augmente le volume")||s.contains("monte le volume")||s.contains("volume plus fort")){adjustVolume(true);return;}
        if(s.contains("baisse le volume")||s.contains("diminue le volume")||s.contains("volume moins fort")){adjustVolume(false);return;}
        if(s.contains("bluetooth")){openSystemSettings("bluetooth");return;}
        if(s.contains("wifi")||s.contains("wi fi")){openSystemSettings("wifi");return;}
        if(s.contains("ouvre les alarmes")||s.contains("ouvre alarme")||s.contains("réveille moi")){openSystemSettings("alarme");return;}
        if(s.contains("minuteur")||s.contains("timer")){createTimer(raw);return;}
        if(isWebRequest(s)){searchWeb(webQuery(s));return;}
        if(s.contains("musique locale")||s.contains("joue ma musique")||s.contains("ouvre musique")||s.contains("lance musique")||s.contains("mes morceaux")){openLocalMusic();return;}
        if(s.startsWith("appelle ")||s.startsWith("appel ")){searchContact(s.replaceFirst("^(appelle|appel)\\s+","").trim(),true);return;}
        if(s.startsWith("numero de ")||s.startsWith("numéro de ")||s.startsWith("telephone de ")||s.startsWith("téléphone de ")||s.startsWith("contact ")){searchContact(s.replaceFirst("^(numero de|numéro de|telephone de|téléphone de|contact)\\s+","").trim(),false);return;}
        if(s.contains("eteins le telephone")||s.contains("éteins le téléphone")||s.contains("arrete le telephone")||s.contains("arrête le téléphone")||s.contains("shutdown")){reply("Android interdit à une application ordinaire d'éteindre directement le téléphone. Je ne peux pas le faire sans privilèges système ou un service d'accessibilité spécial. Utilise le bouton d'alimentation ou le menu système pour l'éteindre.");return;}
        if(s.startsWith("ouvre ")||s.startsWith("lance ")){openApp(s.replaceFirst("^(ouvre|lance)\\s+",""));return;}
        if(s.startsWith("calcule ")||s.startsWith("calcul ")||s.startsWith("combien font ")||s.startsWith("resous ")||s.matches(".*[0-9].*(?:[+*/x×÷^()-]|\\bplus\\b|\\bmoins\\b|\\bfois\\b|\\bdivise par\\b|\\bmultiplie par\\b).*[0-9].*")||s.matches(".*(sqrt|cbrt|sin|cos|tan|sinh|cosh|tanh|log|ln|exp|abs|asin|acos|atan|floor|ceil)\\s*\\(.*")||s.matches(".*\\d+!.*")){try{java.math.BigInteger exact=MathExpression.evalInteger(s);if(exact!=null){reply("Résultat exact : "+exact.toString());return;}reply("Résultat : "+MathExpression.eval(s));return;}catch(Exception e){reply("Je n’ai pas compris cette expression. Exemples : sqrt(81), sin(30), log(100), 2^10, (5+3)*4. Les angles trigonométriques sont en degrés.");return;}}
        String cloudKey=getSharedPreferences("jarvis_cloud",0).getString("api_key","");
        if(!cloudKey.isEmpty()&&hasInternet()&&!isDeviceAction(s)&&!isWebRequest(s)){askCloud(raw,cloudKey);return;}
        String dialog=OfflineDialogue.answer(s,prefs.getString("last_topic",raw));if(dialog!=null){reply(dialog);return;}
        String pack=OfflineKnowledge.answer(s);if(pack!=null){reply(pack);return;}
        String q=knowledge(s);if(q!=null){reply(q);return;}
        reply("Je n'ai pas trouvé de réponse fiable dans mes connaissances hors ligne. Reformule si possible ou configure l'IA connectée pour que je puisse te répondre directement. Je ne lance pas de navigateur et je ne propose pas de fiche d'entraînement.");
    }
    boolean isDeviceAction(String s){return s.startsWith("ouvre ")||s.startsWith("lance ")||s.startsWith("appelle ")||s.startsWith("appel ")||s.startsWith("numero de ")||s.startsWith("numéro de ")||s.startsWith("contact ")||s.contains("musique locale")||s.contains("joue ma musique")||s.startsWith("calcule ")||s.startsWith("calcul ")||s.startsWith("combien font ")||s.startsWith("resous ")||s.contains("eteins le telephone")||s.contains("éteins le téléphone");}
    String keywords(String x){StringBuilder b=new StringBuilder();for(String w:x.split(" "))if(w.length()>2){if(b.length()>0)b.append(",");b.append(w);}return b.toString();}
    void openApp(String n){
        PackageManager pm=getPackageManager();
        String[] names={"youtube","chrome","whatsapp","facebook","parametres","settings","calculatrice","camera","maps","google"};
        String[] pkgs={"com.google.android.youtube","com.android.chrome","com.whatsapp","com.facebook.katana","com.android.settings","com.android.settings","com.google.android.calculator","com.android.camera","com.google.android.apps.maps","com.google.android.googlequicksearchbox"};
        String q=normalize(n);
        for(int k=0;k<names.length;k++)if(q.contains(names[k])){Intent i=pm.getLaunchIntentForPackage(pkgs[k]);if(i!=null){startActivity(i);reply("J'ouvre "+n+".");return;}}
        try{
            for(android.content.pm.ApplicationInfo app:pm.getInstalledApplications(PackageManager.GET_META_DATA)){
                String label=normalize(pm.getApplicationLabel(app).toString());
                String pkg=normalize(app.packageName);
                if((label.equals(q)||label.contains(q)||q.contains(label)||pkg.endsWith(q.replace(" ","")))){
                    Intent i=pm.getLaunchIntentForPackage(app.packageName);
                    if(i!=null){startActivity(i);reply("J'ouvre "+pm.getApplicationLabel(app)+".");return;}
                }
            }
        }catch(Exception ignored){}
        reply("Je ne trouve pas d'application correspondant à : "+n);
    }
    @Override public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
