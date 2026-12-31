package com.lampu.teras;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;

public class MainActivity extends Activity {
    private GameView v;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_FULLSCREEN);
        v=new GameView(this); setContentView(v);
    }
    @Override public void onWindowFocusChanged(boolean f){
        super.onWindowFocusChanged(f);
        if(f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override protected void onPause(){ super.onPause(); v.pause(); }
    @Override protected void onResume(){ super.onResume(); v.resume(); }
    @Override public void onBackPressed(){ if(!v.back()) super.onBackPressed(); }
}
