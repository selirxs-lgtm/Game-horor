package com.jaga.sekolah;

/* Membangun semua benda dari balok. Format titik: x,y,z, nx,ny,nz, r,g,b,glow */
final class Scene {
    float[] v=new float[1<<16]; int n=0;
    private float ox,oz,cs=1,sn=0;
    void clear(){ n=0; poros(0,0,0); }
    /* putar benda berikutnya sebesar yaw di sekitar (x,z); koordinat lalu relatif */
    void poros(float x,float z,float yaw){ ox=x; oz=z; cs=(float)Math.cos(yaw); sn=(float)Math.sin(yaw); }
    private static final int[][] FACE={{1,3,7,5},{0,4,6,2},{2,6,7,3},{0,1,5,4},{4,5,7,6},{0,2,3,1}};
    private static final float[][] NOR={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    void box(float x0,float y0,float z0,float x1,float y1,float z1,int col){ box(x0,y0,z0,x1,y1,z1,col,0); }
    void box(float x0,float y0,float z0,float x1,float y1,float z1,int col,float glow){
        if(n+360>v.length) v=java.util.Arrays.copyOf(v,v.length*2);
        float r=((col>>16)&255)/255f, g=((col>>8)&255)/255f, b=(col&255)/255f;
        for(int f=0;f<6;f++){
            int[] q=FACE[f];
            int[] tri={q[0],q[1],q[2],q[0],q[2],q[3]};
            float nx=NOR[f][0], nz=NOR[f][2];
            for(int i:tri){
                float x=(i&1)!=0?x1:x0, y=(i&2)!=0?y1:y0, z=(i&4)!=0?z1:z0;
                v[n++]=ox+x*cs+z*sn; v[n++]=y; v[n++]=oz-x*sn+z*cs;
                v[n++]=nx*cs+nz*sn; v[n++]=NOR[f][1]; v[n++]=-nx*sn+nz*cs;
                v[n++]=r; v[n++]=g; v[n++]=b; v[n++]=glow;
            }
        }
    }

    void sekolah(Game gm){
        clear();
        int jml=gm.anomali.length; float ujung=jml*9f;
        for(int i=0;i<jml;i++){
            float b=Game.dasar(i);
            for(int k=0;k<9;k++) box(0,-.2f,b+k,3.4f,0,b+k+1,k%2==0?0x6d6a60:0x59564e);
            box(-8,-.2f,b,0,0,b+9,0x7a5c40);
            box(-8,3.2f,b,3.4f,3.4f,b+9,0x8d8a80);
            /* dinding koridor, pintu z b+6..b+7.7 */
            box(-.1f,0,b,.1f,3.2f,b+6,0x9aa58c);
            box(-.1f,0,b+7.7f,.1f,3.2f,b+9,0x9aa58c);
            box(-.1f,2.4f,b+6,.1f,3.2f,b+7.7f,0x9aa58c);
            box(.08f,0,b,.12f,1,b+6,0x4f6b55);
            box(3.4f,0,b,3.6f,3.2f,b+9,0x9aa58c);
            box(3.36f,1.1f,b+2,3.4f,2.4f,b+4.4f,0x0d1b33,.6f);
            box(3.33f,1.1f,b+3.17f,3.37f,2.4f,b+3.23f,0x6b4a30);
            box(-8.2f,0,b,-8,3.2f,b+9,0xc9c3a8);
            box(-8,0,b-.08f,0,3.2f,b+.08f,0xc9c3a8);
            /* lampu penanda pintu: contoh biru, selesai hijau, belum kuning */
            int tanda=i==0?0x4aa8ff:gm.dinilai[i]?0x39e06a:0xe0a030;
            box(.1f,2.55f,b+6.55f,.16f,2.75f,b+7.15f,tanda,1);
            for(int k=0;k<i&&k<8;k++) box(.1f,2.85f,b+6.1f+k*.19f,.14f,3.05f,b+6.2f+k*.19f,0xffffff,.8f);
            box(1.4f,3.14f,b+4,2,3.2f,b+4.6f,0xfff2c0,.7f);
            kelas(b,gm.anomali[i]);
        }
        box(0,0,-.3f,3.4f,3.2f,0,0x8a8f7c);
        box(0,0,ujung,3.4f,3.2f,ujung+.2f,0x8a8f7c);
        box(-8,0,ujung-.08f,0,3.2f,ujung+.08f,0xc9c3a8);
    }

    private void meja(float x,float z,int a){
        box(x-.45f,.68f,z-.3f,x+.45f,.76f,z+.3f,0xa8743f);
        for(int i=-1;i<=1;i+=2) for(int j=-1;j<=1;j+=2) box(x+i*.38f-.03f,0,z+j*.23f-.03f,x+i*.38f+.03f,.68f,z+j*.23f+.03f,0x4a3a2a);
    }
    private void kursi(float x,float z,float yk,boolean atas){
        float y=atas?2.4f:0;
        box(x-.22f,y+.4f,z-.22f,x+.22f,y+.47f,z+.22f,0x8a5a30);
        for(int i=-1;i<=1;i+=2) for(int j=-1;j<=1;j+=2) box(x+i*.18f-.025f,y,z+j*.18f-.025f,x+i*.18f+.025f,y+.4f,z+j*.18f+.025f,0x3a2a1a);
        box(x-.22f,y+.47f,z+yk-.03f,x+.22f,y+.95f,z+yk+.03f,0x8a5a30);
    }

    void kelas(float b,int a){
        /* papan tulis */
        box(-5.9f,.9f,b+.08f,-2.1f,2.4f,b+.14f,0x6b4a30);
        box(-5.8f,1,b+.12f,-2.2f,2.3f,b+.17f,0x1f4a36);
        for(int i=0;i<4;i++) box(-5.4f+i*.7f,1.85f,b+.17f,-4.95f+i*.7f,1.93f,b+.18f,0xe8e8e0);
        if(a==3) for(int i=0;i<5;i++){ box(-5.6f+i*.68f,1.1f,b+.17f,-5.45f+i*.68f,1.7f,b+.19f,0xd01818,.6f); box(-5.6f+i*.68f,1.35f,b+.17f,-5.1f+i*.68f,1.45f,b+.19f,0xd01818,.6f); }
        if(a!=15) for(int i=0;i<3;i++) box(-3f+i*.22f,1.0f,b+.17f,-2.85f+i*.22f,1.05f,b+.27f,0xffffff,.3f);
        /* jam */
        box(-1.55f,2.2f,b+.08f,-.95f,2.8f,b+.13f,0xf2f2ea,.25f);
        box(-1.27f,2.5f,b+.13f,-1.23f,2.75f,b+.15f,0x101010);
        if(a==11) box(-1.5f,2.48f,b+.13f,-1.25f,2.52f,b+.15f,0x101010);
        else box(-1.25f,2.48f,b+.13f,-1.04f,2.52f,b+.15f,0x101010);
        /* bendera */
        box(-7.35f,0,b+.35f,-7.29f,2.6f,b+.41f,0xb0b0b0);
        box(-7.29f,2.25f,b+.36f,-6.55f,2.55f,b+.4f,a==6?0xf4f4f4:0xd42a2a);
        box(-7.29f,1.95f,b+.36f,-6.55f,2.25f,b+.4f,a==6?0xd42a2a:0xf4f4f4);
        /* lukisan di dinding belakang */
        float g=a==13?.9f:0;
        box(-7.99f,1.4f,b+3+g,-7.93f,2.5f,b+3.9f+g,0x8a6a20);
        box(-7.93f,1.5f,b+3.1f+g,-7.9f,2.4f,b+3.8f+g,0xcbb89a);
        int mata=a==7?0xff1010:0x202020;
        box(-7.9f,2.05f,b+3.24f+g,-7.87f,2.15f,b+3.36f+g,mata,a==7?1:0);
        box(-7.9f,2.05f,b+3.54f+g,-7.87f,2.15f,b+3.66f+g,mata,a==7?1:0);
        box(-7.9f,1.68f,b+3.28f+g,-7.87f,1.74f,b+3.62f+g,0x7a3030);
        /* lemari */
        box(-7.95f,0,b+6,-7.3f,2.1f,b+7.6f,0x5a3d26);
        if(a==9){ box(-7.3f,.05f,b+6.05f,-7.28f,2.05f,b+6.8f,0x050505); box(-7.3f,.05f,b+6.8f,-6.55f,2.05f,b+6.86f,0x6e4b30); box(-7.28f,1.2f,b+6.3f,-7.1f,1.3f,b+6.45f,0xd8d0c8,.3f); }
        else box(-7.3f,.1f,b+6.78f,-7.27f,2,b+6.82f,0x20140c);
        /* rak buku */
        box(-5.5f,1.3f,b+8.6f,-3.5f,1.38f,b+8.95f,0x6b4a30);
        int[] warna={0xb03030,0x2f6fb0,0x2f9050,0xd0a020,0x8040a0,0xc06020,0x3080a0};
        for(int i=0;i<7;i++) if(!(a==14&&i==3)) box(-5.35f+i*.25f,1.38f,b+8.65f,-5.17f+i*.25f,1.85f,b+8.9f,warna[i]);
        /* pot tanaman */
        box(-.75f,0,b+.35f,-.3f,.45f,b+.8f,a==12?0x3050c0:0xb05a30);
        box(-.8f,.45f,b+.3f,-.25f,1.05f,b+.85f,0x2e7a35);
        /* meja guru dan bola dunia */
        box(-3.1f,.75f,b+1,-1.5f,.85f,b+1.7f,0x7a4a28);
        box(-3.0f,0,b+1.05f,-1.6f,.75f,b+1.15f,0x6a3e20);
        box(-2.0f,.85f,b+1.2f,-1.7f,1.15f,b+1.5f,a==17?0xc03030:0x2a70c0);
        if(a!=10) kursi(-2.3f,b+.65f,-.19f,false);
        /* lampu kelas */
        for(int i=0;i<2;i++) box(-6+i*3.6f,3.14f,b+4.2f,-5+i*3.6f,3.2f,b+4.8f,a==8&&i==0?0x303030:0xfff2c0,a==8&&i==0?0:.8f);
        /* bangku murid */
        for(int c=0;c<3;c++) for(int r=0;r<3;r++){
            float x=-6.3f+c*2.1f, z=b+2.9f+r*1.6f;
            if(a==0&&c==1&&r==1) continue;
            meja(x,z,a);
            if(a==1&&c==0&&r==2) kursi(x,z+.6f,.19f,true);
            else if(a==5&&c==2&&r==1) kursi(x,z-.6f,-.19f,false);
            else kursi(x+(a==16&&c==1&&r==2?.4f:0),z+.6f,.19f,false);
        }
        if(a==2){ float x=-4.2f, z=b+5.1f;
            box(x-.2f,.47f,z-.1f,x+.2f,1.1f,z+.12f,0xe8e8e8,.25f); box(x-.17f,1.1f,z-.14f,x+.17f,1.45f,z+.16f,0x0c0a0a); }
        if(a==4){ poros(-6.9f,b+8.2f,2.4f); hantu(1); poros(0,0,0); }
    }

    /* hantu menghadap +z lokal */
    void hantu(float s){
        box(-.32f*s,0,-.18f*s,.32f*s,1.3f*s,.18f*s,0xd9d6cc,.3f);
        box(-.46f*s,.6f*s,-.08f*s,-.34f*s,1.3f*s,.08f*s,0xbdb8ae,.25f);
        box(.34f*s,.6f*s,-.08f*s,.46f*s,1.3f*s,.08f*s,0xbdb8ae,.25f);
        box(-.22f*s,1.3f*s,-.18f*s,.22f*s,1.75f*s,.18f*s,0xcfc8bd,.35f);
        box(-.28f*s,1.7f*s,-.24f*s,.28f*s,1.86f*s,.22f*s,0x080606);
        box(-.3f*s,.9f*s,-.26f*s,.3f*s,1.8f*s,-.16f*s,0x080606);
        box(-.28f*s,1.0f*s,-.16f*s,-.18f*s,1.75f*s,.22f*s,0x080606);
        box(.18f*s,1.0f*s,-.16f*s,.28f*s,1.75f*s,.22f*s,0x080606);
        box(-.13f*s,1.55f*s,.18f*s,-.04f*s,1.63f*s,.2f*s,0xff1515,1);
        box(.04f*s,1.55f*s,.18f*s,.13f*s,1.63f*s,.2f*s,0xff1515,1);
        box(-.08f*s,1.36f*s,.18f*s,.08f*s,1.48f*s,.2f*s,0x300000,.2f);
    }

    private void penjaga(Game g){
        float a=g.bergerak?(float)Math.sin(g.jalan)*.18f:0;
        poros(g.px,g.pz,g.yaw);
        box(-.2f,0,-.1f+a,-.03f,.75f,.1f+a,0x1c2438);
        box(.03f,0,-.1f-a,.2f,.75f,.1f-a,0x1c2438);
        box(-.26f,.75f,-.15f,.26f,1.35f,.15f,0x2f4f7f);
        box(-.38f,.8f,-.08f,-.27f,1.3f,.08f,0x2a466f);
        box(.27f,.8f,-.08f,.38f,1.3f,.08f,0x2a466f);
        box(.27f,.82f,.05f,.37f,.92f,.34f,0x777777);
        box(.28f,.83f,.34f,.36f,.91f,.36f,0xfff6b0,1);
        box(-.16f,1.36f,-.15f,.16f,1.68f,.15f,0xd9a878);
        box(-.18f,1.62f,-.17f,.18f,1.76f,.17f,0x151c2e);
        box(-.16f,1.62f,.15f,.16f,1.66f,.27f,0x151c2e);
        poros(0,0,0);
    }

    void gerak(Game g){
        clear();
        float s=(float)Math.sin(g.yaw), c=(float)Math.cos(g.yaw);
        if(!(g.state==Game.KAGET&&g.kaget>=1.1f)) penjaga(g);
        if(g.state==Game.KAGET){
            if(g.kaget<1.1f){
                /* muncul di belakang pemain, di antara pemain dan kamera */
                float naik=Math.min(1,g.kaget*2);
                poros(g.px-s*.35f-c*.75f,g.pz-c*.35f+s*.75f,g.yaw);
                hantu(.45f+.65f*naik);
            } else {
                float dekat=Math.max(.05f,.9f-(g.kaget-1.1f)*1.6f);
                poros(g.px-s*dekat,g.pz-c*dekat,g.yaw);
                hantu(1.12f);
            }
            poros(0,0,0);
        }
    }
}
