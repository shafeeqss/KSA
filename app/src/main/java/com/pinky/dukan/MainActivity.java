package com.pinky.dukan;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.net.*;
public class MainActivity extends Activity {
  WebView web;
  protected void onCreate(Bundle b){
    super.onCreate(b);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.addJavascriptInterface(new Bridge(), "Android");
    web.loadUrl("file:///android_asset/index.html");
    setContentView(web);
  }
  class Bridge {
    @JavascriptInterface
    public void sendOtp(final int server, final String mobile){
      new Thread(() -> {
        String jawab;
        try{
          String url = "https://apigw.makemymeat.com/gateway/authentication/customer/otp";
          String data = "{\"business_unit_id\":\"5c502a3a-5f27-4fa6-b3bf-569f3f6a6927\",\"mobile\":\"" + mobile + "\"}";
          HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
          c.setRequestMethod("POST"); c.setDoOutput(true);
          c.setRequestProperty("User-Agent","Dart/3.12 (dart:io)");
          c.setRequestProperty("Content-Type","application/json");
          c.setRequestProperty("channel","mobile");
          c.getOutputStream().write(data.getBytes());
          BufferedReader r = new BufferedReader(new InputStreamReader(
            c.getResponseCode()<400 ? c.getInputStream() : c.getErrorStream()));
          StringBuilder s = new StringBuilder(); String line;
          while((line=r.readLine())!=null) s.append(line);
          jawab = c.getResponseCode() + " " + s.toString();
        }catch(Exception e){ jawab = "ERROR: " + e.getMessage(); }
        final String j = jawab.replace("'","").replace("\n"," ");
        runOnUiThread(() -> web.evaluateJavascript("onResult('"+j+"')", null));
      }).start();
    }
  }
}
