package com.jaga.sekolah;

import android.media.*;
import java.util.Random;

final class Audio {
    private static final int R=22050;
    private AudioTrack drone, heart, step, chime, scare, song;
    Audio(){
        Random r=new Random(3);
        short[] d=new short[R*8];
        for(int i=0;i<d.length;i++){
            double t=i/(double)R;
            double a=Math.sin(2*Math.PI*55*t)+.7*Math.sin(2*Math.PI*58.25*t)+.25*Math.sin(2*Math.PI*110.5*t);
            d[i]=(short)(a*(2200+900*Math.sin(2*Math.PI*.25*t)));
        }
        drone=make(d,true);
        short[] h=new short[R];
        for(int i=0;i<h.length;i++){
            double t=i/(double)R, t2=t-.22;
            double a=Math.sin(2*Math.PI*60*t)*Math.exp(-t*22);
            if(t2>0) a+=.7*Math.sin(2*Math.PI*52*t2)*Math.exp(-t2*24);
            h[i]=(short)(a*22000);
        }
        heart=make(h,true);
        short[] s=new short[R/14];
        for(int i=0;i<s.length;i++) s[i]=(short)((r.nextInt(2000)-1000)*(1-i/(float)s.length)*2);
        step=make(s,false);
        short[] c=new short[R];
        for(int i=0;i<c.length;i++){ double t=i/(double)R; c[i]=(short)((Math.sin(2*Math.PI*880*t)+.5*Math.sin(2*Math.PI*1318*t))*Math.exp(-t*4)*7000); }
        chime=make(c,false);
        short[] j=new short[R];
        for(int i=0;i<j.length;i++){ double t=i/(double)R; j[i]=(short)(((r.nextInt(30000)-15000)+14000*Math.sin(2*Math.PI*(700-300*t)*t))*Math.exp(-t*2.5)); }
        scare=make(j,false);
        double[] n={659,784,880,784,659,587,523,587,659,523,440,0,523,587,659,587,523,494,440,440};
        short[] m=new short[n.length*R*2/5];
        int len=R*2/5;
        for(int k=0;k<n.length;k++) for(int i=0;i<len;i++){ double t=i/(double)R; m[k*len+i]=(short)(Math.sin(2*Math.PI*n[k]*t)*Math.exp(-t*5)*9000); }
        song=make(m,false);
    }
    private static AudioTrack make(short[] d,boolean loop){
        try{
            AudioTrack a=new AudioTrack(AudioManager.STREAM_MUSIC,R,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,d.length*2,AudioTrack.MODE_STATIC);
            a.write(d,0,d.length);
            if(loop) a.setLoopPoints(0,d.length,-1);
            return a;
        }catch(Exception e){ return null; }
    }
    private static void once(AudioTrack a){
        if(a==null) return;
        try{ a.stop(); a.reloadStaticData(); a.play(); }catch(Exception e){}
    }
    void step(){ once(step); }
    void chime(){ once(chime); }
    void scare(){ once(scare); }
    void song(){ once(song); }
    private boolean beating;
    void ambient(){ try{ drone.play(); }catch(Exception e){} }
    void heartbeat(boolean on){
        if(on==beating||heart==null) return;
        beating=on;
        try{ if(on) heart.play(); else heart.pause(); }catch(Exception e){}
    }
    void pause(){ heartbeat(false); try{ drone.pause(); song.pause(); }catch(Exception e){} }
}
