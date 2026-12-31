package com.jaga.sekolah;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.FrameLayout;
import android.opengl.GLSurfaceView;

public class MainActivity extends Activity {
    private final Game game=new Game(System.nanoTime());
    private GLSurfaceView gl; private Hud hud;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_FULLSCREEN);
        gl=new GLSurfaceView(this);
        gl.setEGLContextClientVersion(2);
        gl.setRenderer(new Gambar(game));
        hud=new Hud(this,game);
        FrameLayout f=new FrameLayout(this); f.addView(gl); f.addView(hud); setContentView(f);
    }
    @Override public void onWindowFocusChanged(boolean f){
        super.onWindowFocusChanged(f);
        if(f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override protected void onPause(){ super.onPause(); gl.onPause(); hud.pause(); }
    @Override protected void onResume(){ super.onResume(); gl.onResume(); hud.resume(); }
    @Override public void onBackPressed(){
        synchronized(game){
            if(game.state==Game.MAIN) game.state=Game.JEDA;
            else if(game.state==Game.JEDA) game.state=Game.MAIN;
            else if(game.state!=Game.MENU) game.state=Game.MENU;
            else super.onBackPressed();
        }
    }
}
