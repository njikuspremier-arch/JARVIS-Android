package com.jarvis.offline;
import android.content.*;import android.database.*;import android.database.sqlite.*;import java.util.*;
public class JarvisStore extends SQLiteOpenHelper{
 public JarvisStore(Context c){super(c,"jarvis_store.db",null,1);}
 public void onCreate(SQLiteDatabase d){
  d.execSQL("CREATE TABLE conversations(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,created INTEGER NOT NULL)");
  d.execSQL("CREATE TABLE messages(id INTEGER PRIMARY KEY AUTOINCREMENT,conversation_id INTEGER NOT NULL,role TEXT NOT NULL,body TEXT NOT NULL,created INTEGER NOT NULL)");
  d.execSQL("CREATE INDEX messages_conv ON messages(conversation_id)");
  d.execSQL("CREATE TABLE learned(id INTEGER PRIMARY KEY AUTOINCREMENT,prompt TEXT,answer TEXT,fact TEXT,keywords TEXT,created INTEGER NOT NULL)");
 }
 public void onUpgrade(SQLiteDatabase d,int o,int n){}
 public long newConversation(String t){ContentValues v=new ContentValues();v.put("title",t);v.put("created",System.currentTimeMillis());return getWritableDatabase().insert("conversations",null,v);}
 public void addMessage(long id,String role,String body){ContentValues v=new ContentValues();v.put("conversation_id",id);v.put("role",role);v.put("body",body);v.put("created",System.currentTimeMillis());getWritableDatabase().insert("messages",null,v);}
 public void setTitle(long id,String t){if(t==null||t.trim().isEmpty())return;ContentValues v=new ContentValues();String x=t.trim();v.put("title",x.length()>42?x.substring(0,42)+"…":x);getWritableDatabase().update("conversations",v,"id=? AND title=?",new String[]{""+id,"Nouvelle conversation"});}
 public ArrayList<String[]> conversations(){ArrayList<String[]> a=new ArrayList<>();Cursor c=getReadableDatabase().rawQuery("SELECT id,title FROM conversations ORDER BY created DESC",null);try{while(c.moveToNext())a.add(new String[]{c.getString(0),c.getString(1)});}finally{c.close();}return a;}
 public ArrayList<String[]> messages(long id){ArrayList<String[]> a=new ArrayList<>();Cursor c=getReadableDatabase().rawQuery("SELECT role,body FROM messages WHERE conversation_id=? ORDER BY id",new String[]{""+id});try{while(c.moveToNext())a.add(new String[]{c.getString(0),c.getString(1)});}finally{c.close();}return a;}
 public void clearConversation(long id){getWritableDatabase().delete("messages","conversation_id=?",new String[]{""+id});}
 public void learn(String p,String a,String f,String k){ContentValues v=new ContentValues();v.put("prompt",p);v.put("answer",a);v.put("fact",f);v.put("keywords",k);v.put("created",System.currentTimeMillis());getWritableDatabase().insert("learned",null,v);}
 public String findLearned(String s){Cursor c=getReadableDatabase().rawQuery("SELECT prompt,answer,fact,keywords FROM learned ORDER BY id DESC",null);try{while(c.moveToNext()){String p=c.getString(0),a=c.getString(1),f=c.getString(2),k=c.getString(3);if(p!=null&&!p.isEmpty()&&(s.equals(p)||s.contains(p)||p.contains(s)))return a;if(k!=null&&!k.isEmpty()){String[] ts=k.split(",");int h=0;for(String t:ts)if(t.length()>2&&s.contains(t))h++;if(h>=Math.min(2,ts.length)&&a!=null&&!a.isEmpty())return a;}if(f!=null&&!f.isEmpty()&&s.contains(f.toLowerCase(Locale.ROOT)))return a==null||a.isEmpty()?f:a;}}finally{c.close();}return null;}
 public int learnedCount(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM learned",null);try{return c.moveToFirst()?c.getInt(0):0;}finally{c.close();}}
}