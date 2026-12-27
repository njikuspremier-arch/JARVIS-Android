package com.jarvis.offline;

import java.io.*;
import java.net.*;
import java.nio.charset.Charset;
import java.util.regex.*;

/** Récupération prudente de pages publiques pour synthèse par le cerveau cloud. */
public final class WebResearch {
    private WebResearch() {}
    public static String fetchText(String address) throws Exception {
        if(address==null) throw new IOException("Adresse absente");
        String u=address.trim();
        if(!u.matches("(?i)^https?://[^\\s]+$")) throw new IOException("Utilise une URL http ou https valide");
        URL url=new URL(u);
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        c.setInstanceFollowRedirects(true);
        c.setConnectTimeout(15000); c.setReadTimeout(25000);
        c.setRequestProperty("User-Agent","JARVIS-Android/2.3 (page text reader)");
        c.setRequestProperty("Accept","text/html,text/plain,application/xhtml+xml");
        try {
            int code=c.getResponseCode();
            if(code<200||code>=300) throw new IOException("Le site répond HTTP "+code);
            String type=c.getContentType();
            if(type!=null&&!type.toLowerCase().contains("text")&&!type.toLowerCase().contains("html")&&!type.toLowerCase().contains("xml"))
                throw new IOException("Ce lien ne semble pas être une page texte");
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()){
                byte[] b=new byte[8192]; int n; int total=0;
                while((n=in.read(b))!=-1 && total<500000){int take=Math.min(n,500000-total);out.write(b,0,take);total+=take;if(take<n)break;}
            }
            String charset="UTF-8";
            if(type!=null){Matcher m=Pattern.compile("charset=([^; ]+)",Pattern.CASE_INSENSITIVE).matcher(type);if(m.find())charset=m.group(1).replace("\"","");}
            String html=new String(out.toByteArray(),Charset.forName(charset));
            html=html.replaceAll("(?is)<(script|style|noscript|svg)[^>]*>.*?</\\1>"," ");
            html=html.replaceAll("(?is)<(header|footer|nav|aside)[^>]*>.*?</\\1>"," ");
            html=html.replaceAll("(?s)<[^>]+>"," ");
            html=html.replace("&nbsp;"," ").replace("&amp;","&").replace("&lt;","<").replace("&gt;",">").replace("&quot;","\"").replace("&#39;","'");
            html=html.replaceAll("\\s+"," ").trim();
            if(html.length()<80)throw new IOException("La page contient trop peu de texte lisible");
            return html.substring(0,Math.min(18000,html.length()));
        } finally {c.disconnect();}
    }
}