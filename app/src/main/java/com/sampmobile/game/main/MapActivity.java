package com.sampmobile.game.main;

import android.app.Activity;
import android.os.Bundle;
import com.sampmobile.game.R;

public class MapActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map); // usa seu XML com o mapa grande
    }
}
