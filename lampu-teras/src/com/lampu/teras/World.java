package com.lampu.teras;

import java.util.*;

/* Logika permainan, tanpa kode Android agar bisa diuji. */
final class World {
    static final int RW=10, RH=8;
    static final class Obj { char t; float x,y; String arg="", teks=""; boolean done; }
    static final class Ghost { float x,y,sx,sy,tx,ty,lost; boolean chase; }

    final Data.Bab bab; final int nomor, w, h;
    final int[][] map;
    final List<Obj> objs=new ArrayList<Obj>();
    final List<Ghost> ghosts=new ArrayList<Ghost>();
    final List<int[]> locks=new ArrayList<int[]>();
    float px,py,battery=100,grace=6;
    boolean hidden,light=true,hasKey,codeDone,seqDone;
    int seqPos=0;
    private final Random rnd=new Random(7);

    World(int n){
        nomor=n; bab=Data.BAB[n]; w=bab.cols*RW+1; h=bab.rows*RH+1; map=new int[w][h];
        for(int x=0;x<w;x++) for(int y=0;y<h;y++) if(x%RW==0||y%RH==0) map[x][y]=1;
        for(int r=0;r<bab.cols*bab.rows;r++){
            int ox=(r%bab.cols)*RW+1, oy=(r/bab.cols)*RH+1;
            int[][] f={{1,1},{7,1},{1,5},{7,5},{2,1},{6,5}};
            for(int i=0;i<f.length;i++) if(i<4 ? (r+i+n)%4!=0 : (r+n)%3==0) map[ox+f[i][0]][oy+f[i][1]]=2;
        }
        for(String s:bab.links.split(" ")){ int[] d=door(s); map[d[0]][d[1]]=0; }
        if(bab.lock.length()>0){ String[] p=bab.lock.split(":"); int[] d=door(p[0]); map[d[0]][d[1]]=3; locks.add(new int[]{d[0],d[1],p[1].charAt(0)}); }
        for(String s:bab.benda){
            String[] p=s.split("\\|",-1);
            int r=Integer.parseInt(p[1]);
            float x=(r%bab.cols)*RW+1+Integer.parseInt(p[2])+.5f, y=(r/bab.cols)*RH+1+Integer.parseInt(p[3])+.5f;
            map[(int)x][(int)y]=0;
            if(p[0].equals("G")){ Ghost g=new Ghost(); g.x=g.sx=g.tx=x; g.y=g.sy=g.ty=y; ghosts.add(g); continue; }
            Obj o=new Obj(); o.t=p[0].charAt(0); o.x=x; o.y=y; o.arg=p[4]; o.teks=p[5]; objs.add(o);
        }
        px=RW/2+.5f-0f; py=RH/2+.5f;
        px=5.5f; py=4.5f;
    }
    private int[] door(String s){
        String[] p=s.split("-"); int a=Integer.parseInt(p[0]), b=Integer.parseInt(p[1]);
        int lo=Math.min(a,b), hi=Math.max(a,b);
        int ox=(lo%bab.cols)*RW, oy=(lo/bab.cols)*RH;
        if(hi-lo==1 && lo/bab.cols==hi/bab.cols) return new int[]{ox+RW,oy+4};
        if(hi-lo==bab.cols) return new int[]{ox+5,oy+RH};
        throw new IllegalStateException("ruang tidak bersebelahan "+s);
    }
    boolean solid(int x,int y){ return x<0||y<0||x>=w||y>=h||map[x][y]!=0; }
    private boolean free(float x,float y){
        float r=.28f;
        return !solid((int)(x-r),(int)(y-r))&&!solid((int)(x+r),(int)(y-r))&&!solid((int)(x-r),(int)(y+r))&&!solid((int)(x+r),(int)(y+r));
    }
    void move(float dx,float dy,float dt){
        if(hidden) return;
        float s=3.6f*dt;
        if(free(px+dx*s,py)) px+=dx*s; else if(Math.abs(dy)<.35f) py+=Math.signum((float)Math.floor(py)+.5f-py)*Math.min(s,Math.abs((float)Math.floor(py)+.5f-py));
        if(free(px,py+dy*s)) py+=dy*s; else if(Math.abs(dx)<.35f) px+=Math.signum((float)Math.floor(px)+.5f-px)*Math.min(s,Math.abs((float)Math.floor(px)+.5f-px));
    }
    void open(char cond){ for(int[] l:locks) if(l[2]==cond) map[l[0]][l[1]]=0; }
    int items(boolean got){ int n=0; for(Obj o:objs) if(o.t=='I'&&(!got||o.done)) n++; return n; }
    boolean has(char t){ for(Obj o:objs) if(o.t==t) return true; return false; }
    boolean exitReady(){
        return items(true)==items(false) && (!has('C')||codeDone) && (!has('S')||seqDone) && (!has('K')||hasKey);
    }
    Obj near(){
        Obj best=null; float bd=1.5f;
        for(Obj o:objs){
            if(o.done && (o.t=='K'||o.t=='I'||o.t=='M'||o.t=='B'||o.t=='C'||o.t=='S')) continue;
            float d=(float)Math.hypot(o.x-px,o.y-py);
            if(d<bd){bd=d;best=o;}
        }
        return best;
    }
    /* true bila urutan benar sejauh ini */
    boolean tekan(Obj o){
        if(Integer.parseInt(o.arg)==seqPos){
            o.done=true; seqPos++;
            if(seqPos==4){ seqDone=true; open('S'); }
            return true;
        }
        seqPos=0; for(Obj s:objs) if(s.t=='S') s.done=false;
        return false;
    }
    /* mengembalikan jarak hantu terdekat; caught bila < 0.6 */
    float update(float dt){
        if(light){ battery=Math.max(0,battery-dt*.45f); }
        if(grace>0) grace-=dt;
        float nearest=999;
        for(Ghost g:ghosts){
            float d=(float)Math.hypot(g.x-px,g.y-py);
            float sight=light&&battery>0?6f:3f;
            if(hidden||grace>0){ g.chase=false; }
            else if(d<sight){ g.chase=true; g.lost=2.5f; }
            else if(g.chase){ g.lost-=dt; if(g.lost<=0) g.chase=false; }
            float speed=g.chase?2.5f+nomor*.08f:1.3f;
            if(Math.hypot(g.tx-g.x,g.ty-g.y)<.05f){
                g.x=g.tx; g.y=g.ty;
                int[] nx=g.chase?path((int)g.x,(int)g.y,(int)px,(int)py):null;
                if(nx==null) nx=wander((int)g.x,(int)g.y);
                g.tx=nx[0]+.5f; g.ty=nx[1]+.5f;
            }
            float ex=g.tx-g.x, ey=g.ty-g.y, len=(float)Math.hypot(ex,ey), st=speed*dt;
            if(len<=st){ g.x=g.tx; g.y=g.ty; } else { g.x+=ex/len*st; g.y+=ey/len*st; }
            if(!hidden&&grace<=0) nearest=Math.min(nearest,(float)Math.hypot(g.x-px,g.y-py));
        }
        return nearest;
    }
    private int[] wander(int x,int y){
        List<int[]> c=new ArrayList<int[]>();
        int[][] d={{1,0},{-1,0},{0,1},{0,-1}};
        for(int[] k:d) if(!solid(x+k[0],y+k[1])) c.add(new int[]{x+k[0],y+k[1]});
        return c.isEmpty()?new int[]{x,y}:c.get(rnd.nextInt(c.size()));
    }
    /* langkah pertama dari (sx,sy) menuju (gx,gy) */
    int[] path(int sx,int sy,int gx,int gy){
        if(sx==gx&&sy==gy) return null;
        int[] from=new int[w*h]; Arrays.fill(from,-1);
        ArrayDeque<Integer> q=new ArrayDeque<Integer>(); q.add(gy*w+gx); from[gy*w+gx]=gy*w+gx;
        int[] d={1,-1,w,-w};
        while(!q.isEmpty()){
            int c=q.poll();
            for(int k:d){
                int n=c+k; if(n<0||n>=w*h||from[n]!=-1||solid(n%w,n/w)) continue;
                from[n]=c; if(n==sy*w+sx) return new int[]{c%w,c/w};
                q.add(n);
            }
        }
        return null;
    }
    void respawn(){
        px=5.5f; py=4.5f; hidden=false; battery=Math.max(battery,70); grace=6;
        for(Ghost g:ghosts){ g.x=g.tx=g.sx; g.y=g.ty=g.sy; g.chase=false; }
    }
}
