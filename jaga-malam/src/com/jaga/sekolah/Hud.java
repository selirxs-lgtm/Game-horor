package com.jaga.sekolah;

import android.content.*;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class Hud extends View {
    private final Game g;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Audio audio=new Audio();
    private final SharedPreferences sp;
    private final List<RectF> tombol=new ArrayList<RectF>();
    private final List<Runnable> aksi=new ArrayList<Runnable>();
    private float W,H,u,joyX,joyY,dx,dy,lookX,stepT;
    private int joyId=-1, lookId=-1, lastState=-1, lastMalam;
    private long last;

    Hud(Context c,Game game){ super(c); g=game; sp=c.getSharedPreferences("save",0); }
    void pause(){ audio.pause(); lepas(); synchronized(g){ if(g.state==Game.MAIN) g.state=Game.JEDA; } }
    void resume(){ audio.ambient(); last=0; invalidate(); }
    private void lepas(){ joyId=lookId=-1; dx=dy=0; }

    private void txt(Canvas c,String s,float x,float y,float size,int col,Paint.Align al){
        p.setStyle(Paint.Style.FILL); p.setColor(col); p.setTextSize(size); p.setTextAlign(al); p.setShadowLayer(size*.15f,0,0,0xff000000); c.drawText(s,x,y,p); p.clearShadowLayer();
    }
    private void paragraf(Canvas c,String s,float y,float size){
        p.setTextSize(size); String line="";
        for(String k:s.split(" ")){
            String n=line.length()==0?k:line+" "+k;
            p.setTextSize(size);
            if(p.measureText(n)>W*.84f){ txt(c,line,W/2,y,size,0xffe8e2d8,Paint.Align.CENTER); y+=size*1.4f; line=k; } else line=n;
        }
        txt(c,line,W/2,y,size,0xffe8e2d8,Paint.Align.CENTER);
    }
    private void btn(Canvas c,float cx,float cy,float bw,float bh,String label,int warna,Runnable r){
        RectF f=new RectF(cx-bw/2,cy-bh/2,cx+bw/2,cy+bh/2);
        p.setStyle(Paint.Style.FILL); p.setColor(warna); c.drawRoundRect(f,u*.2f,u*.2f,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u*.04f); p.setColor(0xffd8c090); c.drawRoundRect(f,u*.2f,u*.2f,p);
        txt(c,label,cx,cy+bh*.14f,Math.min(bh*.4f,u*.5f),0xffffffff,Paint.Align.CENTER);
        tombol.add(f); aksi.add(r);
    }

    @Override protected void onDraw(Canvas c){
        W=getWidth(); H=getHeight(); u=H/9f;
        long now=System.nanoTime(); float dt=last==0?0:Math.min(.05f,(now-last)/1e9f); last=now;
        tombol.clear(); aksi.clear();
        synchronized(g){
            g.update(dt,dx,-dy);
            if(g.state!=lastState){
                if(g.state==Game.KAGET){ audio.scare(); lepas(); }
                if(g.state==Game.CERITA){ lepas(); audio.song(); sp.edit().putInt("malam",g.malam).apply(); }
                lastState=g.state;
            }
            audio.heartbeat((g.state==Game.MAIN&&g.waktu<45)||g.state==Game.KAGET);
            if(g.state==Game.MAIN&&g.bergerak){ stepT-=dt; if(stepT<=0){ audio.step(); stepT=.36f; } }
            layar(c);
        }
        postInvalidateOnAnimation();
    }

    private void layar(Canvas c){
        if(g.state==Game.MENU){
            c.drawColor(0xcc000000);
            txt(c,"JAGA MALAM",W/2,u*2.4f,u*1.3f,0xffff5a4a,Paint.Align.CENTER);
            txt(c,"Sekolah angker. Temukan yang tidak beres.",W/2,u*3.4f,u*.45f,0xffd8d0c0,Paint.Align.CENTER);
            final int saved=sp.getInt("malam",0);
            btn(c,W/2,u*5,W*.4f,u*1.1f,"Mulai dari Malam 1",0xcc5a1a1a,new Runnable(){ public void run(){ g.mulai(0); }});
            if(saved>0) btn(c,W/2,u*6.5f,W*.4f,u*1.1f,"Lanjut Malam "+(saved+1),0xcc3a2a1a,new Runnable(){ public void run(){ g.mulai(saved); }});
        } else if(g.state==Game.CERITA){
            c.drawColor(0xf2000000);
            txt(c,g.keTamat?"FAJAR":"MALAM "+(g.malam+1),W/2,u*1.8f,u*.8f,0xffd8a657,Paint.Align.CENTER);
            paragraf(c,g.pages[g.page],u*3.6f,u*.48f);
            txt(c,"ketuk untuk lanjut",W/2,H-u*.6f,u*.34f,0xff8a827a,Paint.Align.CENTER);
        } else if(g.state==Game.TAMAT){
            c.drawColor(0xf2000000);
            txt(c,"TAMAT",W/2,u*3.5f,u*1.4f,0xffd8a657,Paint.Align.CENTER);
            btn(c,W/2,u*6,W*.35f,u*1.1f,"Menu utama",0xcc3a2a1a,new Runnable(){ public void run(){ sp.edit().putInt("malam",0).apply(); g.state=Game.MENU; }});
        } else if(g.state==Game.KAGET){
            if(g.kaget>2.4f){
                c.drawColor(0xf0100000);
                txt(c,"KAMU SALAH",W/2,u*3,u*1.1f,0xffff3a3a,Paint.Align.CENTER);
                txt(c,g.sebab,W/2,u*4.4f,u*.46f,0xffe8e2d8,Paint.Align.CENTER);
                btn(c,W/2,u*6,W*.42f,u*1.1f,"Ulangi Malam "+(g.malam+1),0xcc5a1a1a,new Runnable(){ public void run(){ g.siapkan(); g.state=Game.MAIN; }});
                btn(c,W/2,u*7.5f,W*.3f,u*.9f,"Menu",0xcc222222,new Runnable(){ public void run(){ g.state=Game.MENU; }});
            }
        } else {
            int r=g.ruang(), sisa=(int)Math.ceil(g.waktu);
            txt(c,"Malam "+(g.malam+1)+"/7   Kelas selesai "+g.selesai()+"/"+Game.KELAS[g.malam],u*.3f,u*.6f,u*.4f,0xffffd890,Paint.Align.LEFT);
            txt(c,"Waktu "+sisa/60+":"+(sisa%60<10?"0":"")+sisa%60,u*.3f,u*1.2f,u*.4f,sisa<45?0xffff5050:0xffd0d0d0,Paint.Align.LEFT);
            String info=r<0?"Koridor. Pintu biru = contoh, kuning = belum diperiksa.":r==0?"KELAS CONTOH: hafalkan baik-baik.":g.dinilai[r]?"Kelas "+r+" sudah diperiksa.":"Kelas "+r+": ada yang berbeda?";
            txt(c,info,W/2,u*1.9f,u*.36f,0xffffffff,Paint.Align.CENTER);
            if(g.msgT>0) txt(c,g.msg,W/2,u*2.6f,u*.45f,0xff70ff90,Paint.Align.CENTER);
            if(g.state==Game.JEDA){
                c.drawColor(0xcc000000);
                btn(c,W/2,u*3.5f,W*.4f,u*1.1f,"Lanjut",0xcc3a2a1a,new Runnable(){ public void run(){ g.state=Game.MAIN; }});
                btn(c,W/2,u*5,W*.4f,u*1.1f,"Menu utama",0xcc3a2a1a,new Runnable(){ public void run(){ g.state=Game.MENU; }});
                return;
            }
            float jx=joyId>=0?joyX:u*1.9f, jy=joyId>=0?joyY:H-u*1.9f;
            p.setStyle(Paint.Style.FILL); p.setColor(0x33ffffff); c.drawCircle(jx,jy,u*1.3f,p);
            p.setColor(0x88ffffff); c.drawCircle(jx+dx*u,jy+dy*u,u*.55f,p);
            if(r>0&&!g.dinilai[r]){
                btn(c,W-u*4.3f,H-u*1.1f,u*2.4f,u*1.4f,"AMAN",0xbb1f6b35,new Runnable(){ public void run(){ g.nilai(false); if(g.state==Game.MAIN) audio.chime(); }});
                btn(c,W-u*1.6f,H-u*1.1f,u*2.6f,u*1.4f,"ANOMALI",0xbb8a1f1f,new Runnable(){ public void run(){ g.nilai(true); if(g.state==Game.MAIN) audio.chime(); }});
            }
            btn(c,W-u*.9f,u*.8f,u*1.2f,u*.9f,"II",0x88222222,new Runnable(){ public void run(){ g.state=Game.JEDA; lepas(); }});
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        int act=e.getActionMasked(), i=e.getActionIndex(), id=e.getPointerId(i);
        synchronized(g){
            if(act==MotionEvent.ACTION_DOWN||act==MotionEvent.ACTION_POINTER_DOWN){
                float x=e.getX(i), y=e.getY(i);
                for(int k=0;k<tombol.size();k++) if(tombol.get(k).contains(x,y)){ Runnable r=aksi.get(k); tombol.clear(); aksi.clear(); r.run(); return true; }
                if(g.state==Game.CERITA){ g.lanjut(); return true; }
                if(g.state==Game.MAIN){
                    if(x<W/2&&joyId<0){ joyId=id; joyX=x; joyY=y; }
                    else if(x>=W/2&&lookId<0){ lookId=id; lookX=x; }
                }
            } else if(act==MotionEvent.ACTION_MOVE){
                int k=e.findPointerIndex(joyId);
                if(k>=0){ float a=(e.getX(k)-joyX)/u, b=(e.getY(k)-joyY)/u, l=(float)Math.hypot(a,b); if(l>1){a/=l;b/=l;} dx=a; dy=b; }
                k=e.findPointerIndex(lookId);
                if(k>=0){ g.yaw-=(e.getX(k)-lookX)/W*4.5f; lookX=e.getX(k); }
            } else if(act==MotionEvent.ACTION_CANCEL) lepas();
            else if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_POINTER_UP){
                if(id==joyId){ joyId=-1; dx=dy=0; }
                if(id==lookId) lookId=-1;
            }
        }
        return true;
    }
}
