package com.sima.experiment;
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) { super.onCreate(state); setContentView(R.layout.main); TextView review=findViewById(R.id.review); review.setText(Jsoup.parse(Jsoup.clean("<p><b>Excellent game</b></p>", Safelist.basic())).text()); }
}
