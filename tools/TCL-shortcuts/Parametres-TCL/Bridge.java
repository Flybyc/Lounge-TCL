package local.tcl.accessories;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import android.view.*;
public final class Bridge extends Activity {
 static final String P="com.amazon.tv.settings.v2";
 static final String[] screens={"controllers_bluetooth_devices.ControllersAndBluetoothActivity","network.NetworkActivity","display_sounds.DisplayAndSoundsActivity","applications.ApplicationsActivity","preferences.PreferencesActivity","device.DeviceActivity","accessibility.AccessibilityActivity","preferences.LanguageSelectActivity"};
 static final String[] labels={"Bluetooth et télécommandes","Réseau et Wi-Fi","Affichage et sons  •  choisir dans la grille","Applications","Préférences  •  choisir dans la grille","Appareil et stockage","Tous les paramètres Fire TV"};
 boolean open(int i){
  try {if(i==2 || i>=4 && i!=5){startActivity(new Intent("amazon.intent.action.MAINSETTINGS").setClassName("com.amazon.tv.launcher","com.amazon.tv.launcher.ui.MainSettingsActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;} startActivity(new Intent().setClassName(P,P+".tv."+screens[i]).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;}
  catch (android.content.ActivityNotFoundException | SecurityException e){Toast.makeText(this,"Menu indisponible sur cette TV",Toast.LENGTH_SHORT).show();return false;}
 }
 protected void onCreate(Bundle state){
  super.onCreate(state);
  String a=getIntent().getAction();
  int i=-1;
  if(a!=null)switch(a){
   case "com.android.tv.settings.ACCESSORIES_CONNECTED_DEVICES":case "android.settings.BLUETOOTH_SETTINGS":i=0;break;
   case "android.settings.NETWORK_SETTINGS":i=1;break;
   case "android.settings.SOUND_SETTINGS":case "android.settings.DISPLAY_SETTINGS":i=2;break;
   case "android.settings.ACCESSIBILITY_SETTINGS":i=6;break;
   case "android.settings.LOCALE_SETTINGS":i=7;break;
  }
  if("android.settings.SETTINGS".equals(a))i=8; if(i>=0 && open(i)){finish();return;}
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setBackgroundColor(0xff14171d);box.setPadding(100,50,100,25);
  TextView title=new TextView(this);title.setText("Paramètres TCL");title.setTextSize(28);title.setTextColor(0xffeeeeee);title.setPadding(16,0,0,24);box.addView(title);
  ListView list=new ListView(this);list.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,labels));list.setOnItemClickListener((p,v,n,id)->open(n));box.addView(list);setContentView(box);list.requestFocus();
 }
}
