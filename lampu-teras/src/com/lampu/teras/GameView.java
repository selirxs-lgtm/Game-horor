package com.lampu.teras;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class GameView extends View {
    private static final int MENU=0, TEKS=1, MAIN=2, KODE=3, PILIH=4, JEDA=5, TAMAT=6;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG), gelap=new Paint();
    private final SharedPreferences sp;
    private final Audio audio=new Audio();
    private World w;
    private int state=MENU, kenangan, joyId=-1;
    private float joyX,joyY,dx,dy,stepT,t,scareT,msgT,W,H,u;
    private long last;
    private String msg="", ketik="", judul="";
    private String[] pages; private int page; private Runnable after;
    private World.Obj kodeObj;
    private final List<RectF> tombol=new ArrayList<RectF>();
    private final List<Runnable> aksi=new ArrayList<Runnable>();

    public GameView(Context c){
        super(c);
        sp=c.getSharedPreferences("save",0);
        kenangan=sp.getInt("kenangan",0);
    }
    void pause(){ audio.pause(); joyId=-1; dx=dy=0; if(state==MAIN) state=JEDA; }
    void resume(){ audio.ambient(); last=0; invalidate(); }
    boolean back(){
        if(state==MAIN){ state=JEDA; return true; }
        if(state==KODE||state==JEDA){ state=MAIN; return true; }
        if(state!=MENU){ state=MENU; return true; }
        return false;
    }

    private void cerita(String head,String teks,Runnable r){
        judul=head; pages=teks.split("#"); page=0; after=r; state=TEKS; joyId=-1; dx=dy=0; audio.heartbeat(false);
    }
    private void mulai(final int n){
        sp.edit().putInt("bab",n).apply();
        w=new World(n);
        cerita(w.bab.judul,w.bab.buka,new Runnable(){ public void run(){ state=MAIN; }});
    }
    private void pesan(String s){ msg=s; msgT=3.5f; }
    private int jumlahKenangan(){ return Integer.bitCount(kenangan); }

    private void interaksi(){
        if(w.hidden){ w.hidden=false; w.grace=Math.max(w.grace,.8f); return; }
        final World.Obj o=w.near();
        if(o==null){ pesan("Tidak ada apa-apa di sini."); return; }
        Runnable lanjut=new Runnable(){ public void run(){ state=MAIN; }};
        switch(o.t){
            case 'N': cerita("Catatan",o.teks,lanjut); break;
            case 'K': o.done=true; w.hasKey=true; w.open('K'); audio.chime(); cerita("Kunci",o.teks,lanjut); break;
            case 'I': o.done=true; audio.chime(); cerita("Ditemukan "+w.items(true)+"/"+w.items(false),o.teks,lanjut); break;
            case 'M': o.done=true; audio.song(); kenangan|=1<<w.nomor; sp.edit().putInt("kenangan",kenangan).apply(); cerita("Kenangan "+jumlahKenangan()+"/8",o.teks,lanjut); break;
            case 'B': o.done=true; w.battery=100; audio.chime(); pesan("Baterai senter penuh."); break;
            case 'H': w.hidden=true; pesan("Kamu bersembunyi. Tekan AKSI untuk keluar."); break;
            case 'C': kodeObj=o; ketik=""; state=KODE; joyId=-1; dx=dy=0; break;
            case 'S':
                if(w.tekan(o)){ audio.chime(); pesan(w.seqDone?"Urutan benar! Sesuatu terbuka.":o.teks+" ("+w.seqPos+"/4)"); }
                else { audio.scare(); pesan("Urutan salah. Ulangi dari awal."); }
                break;
            case 'E':
                if(!w.exitReady()){ pesan("Belum bisa. "+tujuan()); break; }
                audio.chime();
                if(w.nomor==Data.BAB.length-1){ state=PILIH; audio.song(); }
                else cerita(w.bab.judul,w.bab.tutup,new Runnable(){ public void run(){ mulai(w.nomor+1); }});
                break;
        }
    }
    private String tujuan(){
        if(w.nomor==7) return "Temui Sekar, lalu pergi ke lampu teras.";
        if(w.has('K')&&!w.hasKey) return "Cari kunci rumah.";
        if(w.has('I')&&w.items(true)<w.items(false)) return "Kumpulkan benda: "+w.items(true)+"/"+w.items(false);
        if(w.has('C')&&!w.codeDone) return "Cari petunjuk dan buka gembok.";
        if(w.has('S')&&!w.seqDone) return "Tekan 4 penanda sesuai urutan petunjuk.";
        return "Cari pintu keluar (cahaya hijau).";
    }
    private void akhir(final int e){
        String s;
        if(e==0) s="Aku tidak sanggup. Lampu kubiarkan menyala.#Aku duduk menunggu di teras, malam demi malam, seperti Ibu.#AKHIR: MENUNGGU";
        else if(e==1) s="Tanganku gemetar saat menekan sakelar.#\"Makasih, Mas,\" bisiknya, lalu kursi itu kosong.#Ibu bangun paginya. Kami menangis lama sekali. Untuk pertama kali, bersama.#AKHIR: MERELAKAN";
        else s="Aku berlutut. \"Maaf Mas tidak sempat menangkapmu.\"#Sekar tertawa. \"Mas lompat tiga kali. Aku lihat.\"#Kami melipat satu perahu kertas, lalu aku yang mematikan lampu.#Sebulan kemudian Ibu sehat. Di sungai itu kini ada pagar, kami pasang bersama warga.#Sesekali aku masih sedih. Tapi aku tidak lagi menghukum diriku.#AKHIR SEJATI: PERAHU KERTAS";
        cerita("Lampu Teras",s,new Runnable(){ public void run(){ state=TAMAT; }});
    }

    /* ---------- gambar ---------- */
    private void txt(Canvas c,String s,float x,float y,float size,int col,Paint.Align al){
        p.setStyle(Paint.Style.FILL); p.setShader(null); p.setColor(col); p.setTextSize(size); p.setTextAlign(al); c.drawText(s,x,y,p);
    }
    private float paragraf(Canvas c,String s,float y,float size,int col){
        p.setTextSize(size);
        String line="";
        for(String k:s.split(" ")){
            String n=line.length()==0?k:line+" "+k;
            if(p.measureText(n)>W*.84f){ txt(c,line,W/2,y,size,col,Paint.Align.CENTER); y+=size*1.4f; line=k; p.setTextSize(size); }
            else line=n;
        }
        txt(c,line,W/2,y,size,col,Paint.Align.CENTER);
        return y+size*1.4f;
    }
    private void btn(Canvas c,float cx,float cy,float bw,float bh,String label,Runnable r){
        RectF f=new RectF(cx-bw/2,cy-bh/2,cx+bw/2,cy+bh/2);
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(0xcc2a1a1a); c.drawRoundRect(f,u*.2f,u*.2f,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u*.04f); p.setColor(0xffb9925a); c.drawRoundRect(f,u*.2f,u*.2f,p);
        txt(c,label,cx,cy+bh*.15f,Math.min(bh*.42f,u*.55f),0xfff0e2c4,Paint.Align.CENTER);
        tombol.add(f); aksi.add(r);
    }

    @Override protected void onDraw(Canvas c){
        W=getWidth(); H=getHeight(); u=H/9f;
        long now=System.nanoTime();
        float dt=last==0?0:Math.min(.05f,(now-last)/1e9f);
        last=now; t+=dt;
        if(state==MAIN) langkah(dt);
        tombol.clear(); aksi.clear();
        c.drawColor(0xff050406);
        if(state==MENU) menu(c);
        else if(state==TEKS){
            txt(c,judul,W/2,u*1.6f,u*.7f,0xffd8a657,Paint.Align.CENTER);
            paragraf(c,pages[page],u*3.4f,u*.48f,0xffe8e2d8);
            txt(c,"ketuk untuk lanjut  "+(page+1)+"/"+pages.length,W/2,H-u*.6f,u*.34f,0xff77706a,Paint.Align.CENTER);
        } else if(state==PILIH){
            txt(c,"Sekar menatapmu. Lampu teras berdengung.",W/2,u*2,u*.55f,0xffe8e2d8,Paint.Align.CENTER);
            btn(c,W/2,u*3.7f,W*.6f,u*1.1f,"Biarkan lampu menyala",new Runnable(){ public void run(){ akhir(0); }});
            btn(c,W/2,u*5.2f,W*.6f,u*1.1f,"Matikan lampu",new Runnable(){ public void run(){ akhir(1); }});
            if(jumlahKenangan()==8) btn(c,W/2,u*6.7f,W*.6f,u*1.1f,"Minta maaf, lalu lipat perahu bersama",new Runnable(){ public void run(){ akhir(2); }});
            else txt(c,"(Ada pilihan tersembunyi. Kenangan: "+jumlahKenangan()+"/8)",W/2,u*6.8f,u*.36f,0xff77706a,Paint.Align.CENTER);
        } else if(state==TAMAT){
            txt(c,"TAMAT",W/2,u*3,u*1.3f,0xffd8a657,Paint.Align.CENTER);
            txt(c,"Kenangan terkumpul: "+jumlahKenangan()+"/8",W/2,u*4.4f,u*.5f,0xffe8e2d8,Paint.Align.CENTER);
            txt(c,"Terima kasih sudah menemani Raka pulang.",W/2,u*5.3f,u*.45f,0xffe8e2d8,Paint.Align.CENTER);
            btn(c,W/2,u*7,W*.35f,u*1.1f,"Menu utama",new Runnable(){ public void run(){ state=MENU; }});
        } else {
            dunia(c);
            if(state==KODE) keypad(c);
            else if(state==JEDA){
                c.drawColor(0xcc000000);
                txt(c,"JEDA",W/2,u*2,u*.8f,0xffd8a657,Paint.Align.CENTER);
                btn(c,W/2,u*3.8f,W*.4f,u*1.1f,"Lanjut",new Runnable(){ public void run(){ state=MAIN; }});
                btn(c,W/2,u*5.3f,W*.4f,u*1.1f,"Ulangi bab",new Runnable(){ public void run(){ mulai(w.nomor); }});
                btn(c,W/2,u*6.8f,W*.4f,u*1.1f,"Menu utama",new Runnable(){ public void run(){ state=MENU; }});
            }
        }
        postInvalidateOnAnimation();
    }
    private void menu(Canvas c){
        float g=.75f+.25f*(float)Math.sin(t*3)*(float)Math.sin(t*7.3f);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(W/2,u*1.8f,u*5,new int[]{Color.argb((int)(150*g),255,190,90),0},null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,W,H,p); p.setShader(null);
        txt(c,"LAMPU TERAS",W/2,u*2.4f,u*1.3f,0xfff3d9a4,Paint.Align.CENTER);
        txt(c,"sebuah cerita horor tentang pulang",W/2,u*3.3f,u*.45f,0xffb0a494,Paint.Align.CENTER);
        final int saved=sp.getInt("bab",0);
        btn(c,W/2,u*4.7f,W*.4f,u*1.1f,"Cerita baru",new Runnable(){ public void run(){ kenangan=0; sp.edit().putInt("kenangan",0).apply(); mulai(0); }});
        if(saved>0) btn(c,W/2,u*6.2f,W*.4f,u*1.1f,"Lanjutkan Bab "+(saved+1),new Runnable(){ public void run(){ mulai(saved); }});
        txt(c,"Pakai earphone, mainkan di ruang gelap.",W/2,H-u*.6f,u*.35f,0xff77706a,Paint.Align.CENTER);
    }
    private void keypad(Canvas c){
        c.drawColor(0xdd000000);
        final int len=kodeObj.arg.length();
        String shown="";
        for(int i=0;i<len;i++) shown+=(i<ketik.length()?""+ketik.charAt(i):"_")+" ";
        txt(c,shown.trim(),W/2,u*1.6f,u*.9f,0xffd8a657,Paint.Align.CENTER);
        String[] k={"1","2","3","4","5","6","7","8","9","Tutup","0","Hapus"};
        for(int i=0;i<12;i++){
            final String s=k[i];
            btn(c,W/2+(i%3-1)*u*2.2f,u*3f+(i/3)*u*1.4f,u*2,u*1.2f,s,new Runnable(){ public void run(){
                if(s.equals("Tutup")){ state=MAIN; return; }
                if(s.equals("Hapus")){ if(ketik.length()>0) ketik=ketik.substring(0,ketik.length()-1); return; }
                ketik+=s; audio.step();
                if(ketik.length()==len){
                    if(ketik.equals(kodeObj.arg)){ w.codeDone=true; kodeObj.done=true; w.open('C'); audio.chime(); state=MAIN; pesan("Gembok terbuka."); }
                    else { ketik=""; audio.scare(); }
                }
            }});
        }
    }
    private void langkah(float dt){
        float len=(float)Math.hypot(dx,dy);
        if(len>.15f){ w.move(dx,dy,dt); stepT-=dt*len; if(stepT<=0&&!w.hidden){ audio.step(); stepT=.34f; } }
        float d=w.update(dt);
        audio.heartbeat(d<6);
        if(msgT>0) msgT-=dt;
        if(scareT>0) scareT-=dt;
        if(d<.6f){
            audio.scare(); scareT=1.6f; w.respawn(); joyId=-1; dx=dy=0;
            pesan("Bayangan itu menangkapmu. Kamu terbangun di awal bab.");
        }
    }
    private void dunia(Canvas c){
        float s=u*1.15f, ox=W/2-w.px*s, oy=H/2-w.py*s;
        p.setShader(null); p.setStyle(Paint.Style.FILL);
        int x0=Math.max(0,(int)(-ox/s)), x1=Math.min(w.w-1,(int)((W-ox)/s)+1);
        int y0=Math.max(0,(int)(-oy/s)), y1=Math.min(w.h-1,(int)((H-oy)/s)+1);
        for(int x=x0;x<=x1;x++) for(int y=y0;y<=y1;y++){
            float a=ox+x*s, b=oy+y*s; int m=w.map[x][y];
            p.setColor(m==1?w.bab.dinding:w.bab.lantai); c.drawRect(a,b,a+s+1,b+s+1,p);
            if(m==0&&((x+y)&1)==0){ p.setColor(0x12ffffff); c.drawRect(a,b,a+s,b+s,p); }
            if(m==1){ p.setColor(0x22ffffff); c.drawRect(a,b,a+s,b+s*.12f,p); }
            if(m==2){ p.setColor(0xff4a3324); c.drawRect(a+s*.08f,b+s*.15f,a+s*.92f,b+s*.9f,p); p.setColor(0xff6a4a32); c.drawRect(a+s*.08f,b+s*.15f,a+s*.92f,b+s*.35f,p); }
            if(m==3){ p.setColor(0xff7a1f1f); c.drawRect(a,b,a+s,b+s,p); p.setColor(0xffd8a657); c.drawCircle(a+s/2,b+s/2,s*.15f,p); }
        }
        for(World.Obj o:w.objs){
            float a=ox+o.x*s, b=oy+o.y*s;
            if(o.done&&(o.t=='K'||o.t=='I'||o.t=='M'||o.t=='B')) continue;
            float bob=(float)Math.sin(t*3+o.x)*s*.07f;
            switch(o.t){
                case 'N': p.setColor(0xffe8e2c8); c.drawRect(a-s*.2f,b-s*.27f,a+s*.2f,b+s*.27f,p); p.setColor(0xff555555); for(int i=-1;i<2;i++) c.drawRect(a-s*.13f,b+i*s*.12f,a+s*.13f,b+i*s*.12f+s*.03f,p); break;
                case 'K': p.setColor(0xffe0b34a); c.drawCircle(a-s*.15f,b+bob,s*.16f,p); c.drawRect(a-s*.05f,b-s*.05f+bob,a+s*.32f,b+s*.05f+bob,p); c.drawRect(a+s*.2f,b+bob,a+s*.28f,b+s*.18f+bob,p); break;
                case 'I': p.setColor(0xffff8a3d); c.drawCircle(a,b+bob,s*.22f,p); p.setColor(0xfffff0b0); c.drawCircle(a,b+bob,s*.09f,p); break;
                case 'M': p.setColor(0xff8fd4ff); Path h=new Path(); h.moveTo(a-s*.32f,b+bob); h.lineTo(a+s*.32f,b+bob); h.lineTo(a+s*.16f,b+s*.2f+bob); h.lineTo(a-s*.16f,b+s*.2f+bob); h.close(); c.drawPath(h,p); Path l=new Path(); l.moveTo(a,b-s*.3f+bob); l.lineTo(a+s*.18f,b+bob); l.lineTo(a-s*.18f,b+bob); l.close(); c.drawPath(l,p); break;
                case 'B': p.setColor(0xff55cc66); c.drawRect(a-s*.14f,b-s*.24f,a+s*.14f,b+s*.24f,p); c.drawRect(a-s*.06f,b-s*.32f,a+s*.06f,b-s*.24f,p); break;
                case 'H': p.setColor(0xff5b3a22); c.drawRect(a-s*.45f,b-s*.55f,a+s*.45f,b+s*.45f,p); p.setColor(0xff2a1a0e); c.drawRect(a-s*.03f,b-s*.55f,a+s*.03f,b+s*.45f,p); break;
                case 'C': p.setColor(0xff999999); c.drawRect(a-s*.3f,b-s*.3f,a+s*.3f,b+s*.3f,p); txt(c,"123",a,b+s*.08f,s*.25f,0xff000000,Paint.Align.CENTER); break;
                case 'S': { int[] col={0xffd23b3b,0xffeeeeee,0xffe8c63a,0xff3b7bd2}; p.setColor(col[Integer.parseInt(o.arg)]); c.drawCircle(a,b,s*.3f,p); if(o.done){ p.setColor(0xff55ff77); c.drawCircle(a,b,s*.12f,p);} txt(c,o.teks,a,b-s*.42f,s*.25f,0xffffffff,Paint.Align.CENTER); break; }
                case 'E': p.setColor(w.exitReady()?0xff3fae62:0xff553333); c.drawRect(a-s*.4f,b-s*.55f,a+s*.4f,b+s*.45f,p); p.setColor(0xffd8a657); c.drawCircle(a+s*.2f,b,s*.07f,p); break;
            }
        }
        if(w.nomor==7){ float a=ox+16.5f*s, b=oy+3*s; anak(c,a,b,s); }
        if(!w.hidden) anak2(c,W/2,H/2,s);
        gelapkan(c,s);
        for(World.Ghost g:w.ghosts) hantu(c,ox+g.x*s,oy+g.y*s,s,g.chase);
        hud(c,s);
    }
    private void anak(Canvas c,float a,float b,float s){
        p.setColor(0xfff1e6d8); c.drawCircle(a,b-s*.22f,s*.18f,p); c.drawRect(a-s*.17f,b-s*.05f,a+s*.17f,b+s*.38f,p);
        p.setColor(0xffd23b3b); c.drawCircle(a+s*.14f,b-s*.36f,s*.08f,p);
    }
    private void anak2(Canvas c,float a,float b,float s){
        p.setColor(0x66000000); c.drawOval(new RectF(a-s*.3f,b+s*.2f,a+s*.3f,b+s*.4f),p);
        p.setColor(0xff3d6a8a); c.drawRect(a-s*.2f,b-s*.08f,a+s*.2f,b+s*.3f,p);
        p.setColor(0xffd9a878); c.drawCircle(a,b-s*.24f,s*.18f,p);
        p.setColor(0xff1a1208); c.drawArc(new RectF(a-s*.19f,b-s*.44f,a+s*.19f,b-s*.1f),180,180,true,p);
    }
    private void gelapkan(Canvas c,float s){
        float r=s*(w.hidden?1.6f:w.light&&w.battery>0?4.8f:2.1f);
        if(w.light&&w.battery<20&&Math.sin(t*23)>.6) r*=.7f;
        if(w.nomor==7) r=s*7;
        gelap.setShader(new RadialGradient(W/2,H/2,r,new int[]{0x00000000,0x55000000,0xf7000000},new float[]{0f,.6f,1f},Shader.TileMode.CLAMP));
        c.drawRect(0,0,W,H,gelap);
    }
    private void hantu(Canvas c,float a,float b,float s,boolean chase){
        float d=(float)Math.hypot(a-W/2,b-H/2)/s;
        if(d>7&&!chase) return;
        int al=(int)Math.max(40,230-d*24);
        float bob=(float)Math.sin(t*5)*s*.08f;
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(al,12,8,14));
        Path q=new Path(); q.moveTo(a-s*.42f,b+s*.55f); q.quadTo(a-s*.35f,b-s*.9f+bob,a,b-s*.8f+bob); q.quadTo(a+s*.35f,b-s*.9f+bob,a+s*.42f,b+s*.55f);
        q.lineTo(a+s*.2f,b+s*.3f); q.lineTo(a,b+s*.55f); q.lineTo(a-s*.2f,b+s*.3f); q.close(); c.drawPath(q,p);
        p.setColor(Color.argb(Math.min(255,al+40),255,chase?40:220,chase?40:220));
        c.drawCircle(a-s*.12f,b-s*.45f+bob,s*.055f,p); c.drawCircle(a+s*.12f,b-s*.45f+bob,s*.055f,p);
    }
    private void hud(Canvas c,float s){
        txt(c,w.bab.judul,u*.3f,u*.55f,u*.36f,0xffd8a657,Paint.Align.LEFT);
        txt(c,tujuan(),u*.3f,u*1.05f,u*.32f,0xffc8c0b4,Paint.Align.LEFT);
        txt(c,"Senter "+(int)w.battery+"%",u*.3f,u*1.55f,u*.32f,w.battery<20?0xffff5555:0xff99cc99,Paint.Align.LEFT);
        if(msgT>0) txt(c,msg,W/2,u*2.2f,u*.4f,0xffffffff,Paint.Align.CENTER);
        if(scareT>0){
            c.drawColor(Color.argb((int)(Math.min(1,scareT)*220),60,0,0));
            hantu(c,W/2,H/2+u,u*5,true);
            txt(c,msg,W/2,H-u,u*.42f,0xffffffff,Paint.Align.CENTER);
        }
        if(state!=MAIN) return;
        float jx=joyId>=0?joyX:u*1.9f, jy=joyId>=0?joyY:H-u*1.9f;
        p.setStyle(Paint.Style.FILL); p.setColor(0x33ffffff); c.drawCircle(jx,jy,u*1.3f,p);
        p.setColor(0x77ffffff); c.drawCircle(jx+dx*u,jy+dy*u,u*.55f,p);
        World.Obj o=w.near();
        btn(c,W-u*1.5f,H-u*1.5f,u*2,u*1.8f,w.hidden?"KELUAR":"AKSI"+(o!=null?" !":""),new Runnable(){ public void run(){ interaksi(); }});
        btn(c,W-u*3.9f,H-u*1.1f,u*2,u*1.1f,w.light?"Senter: ON":"Senter: OFF",new Runnable(){ public void run(){ w.light=!w.light; }});
        btn(c,W-u*.9f,u*.8f,u*1.2f,u*.9f,"II",new Runnable(){ public void run(){ state=JEDA; joyId=-1; dx=dy=0; }});
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        int act=e.getActionMasked(), i=e.getActionIndex(), id=e.getPointerId(i);
        if(act==MotionEvent.ACTION_DOWN||act==MotionEvent.ACTION_POINTER_DOWN){
            float x=e.getX(i), y=e.getY(i);
            if(state==TEKS){
                if(++page>=pages.length){ page=pages.length-1; if(after!=null) after.run(); }
                return true;
            }
            for(int k=0;k<tombol.size();k++) if(tombol.get(k).contains(x,y)){ Runnable r=aksi.get(k); tombol.clear(); aksi.clear(); r.run(); return true; }
            if(state==MAIN&&x<W/2&&joyId<0){ joyId=id; joyX=x; joyY=y; }
        } else if(act==MotionEvent.ACTION_MOVE){
            int k=e.findPointerIndex(joyId);
            if(k>=0){
                float a=(e.getX(k)-joyX)/u, b=(e.getY(k)-joyY)/u, l=(float)Math.hypot(a,b);
                if(l>1){ a/=l; b/=l; }
                dx=a; dy=b;
            }
        } else if(act==MotionEvent.ACTION_CANCEL||((act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_POINTER_UP)&&id==joyId)){
            joyId=-1; dx=dy=0;
        }
        return true;
    }
}
