package local.tcl.accessories;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
public final class Bridge extends Activity {
 protected void onCreate(Bundle state) {
  super.onCreate(state);
  try {
   startActivity(new Intent("android.settings.CONTROLLERS_SETTINGS").setPackage("com.amazon.tv.settings.v2").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  } catch (android.content.ActivityNotFoundException | SecurityException error) {
   android.widget.Toast.makeText(this,"Menu Bluetooth indisponible",1).show();
  } finally { finish(); }
 }
}
