package com.jaga.sekolah;

import java.util.*;

/* Aturan permainan, tanpa kode Android. */
final class Game {
    static final int MENU=0, CERITA=1, MAIN=2, KAGET=3, JEDA=4, TAMAT=5;
    static final int[] KELAS={3,4,4,5,5,6,7};
    static final int JUMLAH_ANOMALI=18;
    /* tingkat: 1 jelas, 2 sedang, 3 halus */
    static final int[] TINGKAT={1,1,1,1,1, 2,2,2,2,2,2, 3,3,3,3,3,3,3};
    static final String[] NAMA={"Meja hilang","Kursi di langit-langit","Ada murid duduk","Coretan merah di papan","Sosok di belakang kelas",
        "Meja terbalik arah","Bendera terbalik","Mata lukisan merah","Satu lampu mati","Lemari terbuka","Kursi guru hilang",
        "Jarum jam berubah","Pot berubah warna","Lukisan bergeser","Satu buku hilang","Kapur hilang","Kursi bergeser","Bola dunia berubah warna"};

    static final String[] CERITA_MALAM={
        "Kamu penjaga malam baru di SD Harapan.#Penjaga lama, Pak Darmo, pergi tanpa pamit. Ia hanya meninggalkan catatan.#\"Kelas CONTOH selalu benar. Hafalkan. Kelas lain kadang berbohong.\"#Masuk tiap kelas, bandingkan, lalu tekan AMAN atau ANOMALI.",
        "Catatan Pak Darmo: \"Yang berubah itu bukan hantu jahat. Itu ingatan.\"#Malam ini kelasnya bertambah.",
        "Di buku absen ada nama yang ditulis ulang berkali-kali: LARAS.#Ia murid yang dulu selalu pulang paling akhir, karena menunggu ayahnya.",
        "Pak Darmo ternyata ayah Laras. Ia menjaga sekolah ini agar anaknya tidak sendirian.#Perubahannya makin halus. Perhatikan benda kecil.",
        "Catatan: \"Suatu malam aku terlambat menjemputnya. Ia sakit setelah kehujanan, dan tidak sembuh.\"#Lampu sekolah mulai redup.",
        "Pak Darmo tidak sanggup kembali. Laras mengubah kelas-kelas supaya ada yang mau memperhatikannya.#Malam ini perhatikan benar-benar.",
        "Malam terakhir. Di buku jaga ada tulisan anak kecil:#\"Kalau Kakak bisa lihat semuanya, berarti aku tidak sendirian.\""};
    static final String AKHIR="Fajar. Semua kelas kembali seperti semula.#Di kelas CONTOH, Pak Darmo duduk di bangku kecil. Ia akhirnya kembali.#\"Bapak sudah datang,\" kata Laras. \"Terlambat, tapi datang.\"#Mereka berpegangan tangan, lalu kursi itu kosong. Pak Darmo tersenyum sambil menangis.#TAMAT";

    final Random rnd;
    int state=MENU, malam=0, page=0, versi=0;
    String[] pages; boolean keTamat=false;
    int[] anomali; boolean[] dinilai;
    float px=1.7f,pz=1.2f,yaw=0,waktu,kaget,jalan,msgT;
    boolean bergerak;
    String msg="", sebab="";
    Game(long seed){ rnd=new Random(seed); siapkan(); }

    /* ruang 0 = kelas contoh; nilai -1 = normal */
    void siapkan(){
        int n=KELAS[malam];
        anomali=new int[n+1]; dinilai=new boolean[n+1];
        Arrays.fill(anomali,-1);
        int maks=malam==0?1:malam<3?2:3, min=malam<3?1:malam<5?2:3;
        List<Integer> pool=new ArrayList<Integer>();
        for(int i=0;i<JUMLAH_ANOMALI;i++) if(TINGKAT[i]>=min&&TINGKAT[i]<=maks) pool.add(i);
        Collections.shuffle(pool,rnd);
        int ada; boolean[] a=new boolean[n+1];
        do{ ada=0; for(int i=1;i<=n;i++){ a[i]=rnd.nextBoolean(); if(a[i]) ada++; } }while(ada==0||ada==n||ada>pool.size());
        int k=0; for(int i=1;i<=n;i++) if(a[i]) anomali[i]=pool.get(k++);
        px=1.7f; pz=1.2f; yaw=0; kaget=0; msgT=0;
        waktu=n*(60-malam*4);
        versi++;
    }
    void cerita(String s,boolean tamat){ pages=s.split("#"); page=0; keTamat=tamat; state=CERITA; }
    void mulai(int m){ malam=m; siapkan(); cerita(CERITA_MALAM[m],false); }
    void lanjut(){
        if(++page>=pages.length){ page=pages.length-1; state=keTamat?TAMAT:MAIN; }
    }
    static float dasar(int ruang){ return ruang*9f; }
    int ruang(){
        if(px>-.1f) return -1;
        int r=(int)(pz/9f); return r>=0&&r<anomali.length?r:-1;
    }
    int selesai(){ int n=0; for(int i=1;i<dinilai.length;i++) if(dinilai[i]) n++; return n; }
    void pesan(String s){ msg=s; msgT=3; }

    void nilai(boolean lapor){
        int r=ruang();
        if(state!=MAIN||r<1||dinilai[r]) return;
        if(lapor!=(anomali[r]>=0)){
            sebab=anomali[r]>=0?"Terlewat di kelas "+r+": "+NAMA[anomali[r]]:"Kelas "+r+" sebenarnya normal.";
            scare(); return;
        }
        dinilai[r]=true; versi++;
        pesan("Benar. Kelas "+r+" selesai.");
        if(selesai()==KELAS[malam]){
            if(malam==KELAS.length-1) cerita(AKHIR,true);
            else mulai(malam+1);
        }
    }
    void scare(){ state=KAGET; kaget=0; }

    /* kotak penghalang: x0,z0,x1,z1 */
    List<float[]> dinding(){
        List<float[]> d=new ArrayList<float[]>();
        int n=anomali.length;
        float ujung=n*9f;
        d.add(new float[]{3.4f,-.3f,3.6f,ujung+.3f});
        d.add(new float[]{-.1f,-.3f,3.6f,0});
        d.add(new float[]{-.1f,ujung,3.6f,ujung+.3f});
        for(int i=0;i<n;i++){
            float b=dasar(i);
            d.add(new float[]{-.15f,b,.1f,b+6});
            d.add(new float[]{-.15f,b+7.7f,.1f,b+9});
            d.add(new float[]{-8.2f,b,-8,b+9});
            d.add(new float[]{-8,b-.1f,0,b+.1f});
        }
        d.add(new float[]{-8,ujung-.1f,0,ujung+.1f});
        return d;
    }
    private static boolean kena(List<float[]> d,float x,float z,float r){
        for(float[] w:d) if(x>w[0]-r&&x<w[2]+r&&z>w[1]-r&&z<w[3]+r) return true;
        return false;
    }
    private List<float[]> penghalang(){
        List<float[]> d=dinding();
        for(int i=0;i<anomali.length;i++){
            float b=dasar(i);
            for(int c=0;c<3;c++) for(int r=0;r<3;r++){ float x=-6.3f+c*2.1f, z=b+2.9f+r*1.6f; d.add(new float[]{x-.45f,z-.3f,x+.45f,z+.3f}); }
            d.add(new float[]{-3.1f,b+1.0f,-1.5f,b+1.7f});
        }
        return d;
    }
    /* joyX kanan, joyY maju */
    void update(float dt,float joyX,float joyY){
        if(msgT>0) msgT-=dt;
        if(state==KAGET){ kaget+=dt; return; }
        if(state!=MAIN) return;
        waktu-=dt;
        if(waktu<=0){ sebab="Waktu jaga habis."; scare(); return; }
        float s=(float)Math.sin(yaw), c=(float)Math.cos(yaw), v=3.2f*dt;
        float mx=(s*joyY-c*joyX)*v, mz=(c*joyY+s*joyX)*v;
        bergerak=Math.abs(joyX)+Math.abs(joyY)>.15f;
        if(bergerak){
            jalan+=dt*9;
            List<float[]> d=penghalang();
            if(!kena(d,px+mx,pz,.22f)) px+=mx;
            if(!kena(d,px,pz+mz,.22f)) pz+=mz;
        }
    }
    /* mata x,y,z lalu sasaran x,y,z */
    float[] kamera(){
        float s=(float)Math.sin(yaw), c=(float)Math.cos(yaw);
        List<float[]> d=dinding();
        float jarak=0;
        while(jarak<2.6f&&!kena(d,px-s*(jarak+.1f),pz-c*(jarak+.1f),.12f)) jarak+=.1f;
        float[] k={px-s*jarak,2.35f,pz-c*jarak, px+s*1.6f,1.0f,pz+c*1.6f};
        if(state==KAGET&&kaget>1.1f){
            float g=Math.min(1,(kaget-1.1f)*4);
            float sh=(float)Math.sin(kaget*70)*.05f;
            float[] h={px+s*.9f,1.75f,pz+c*.9f, px-s*1f,1.75f,pz-c*1f};
            for(int i=0;i<6;i++) k[i]+=(h[i]-k[i])*g;
            k[3]+=sh; k[4]+=sh;
        }
        return k;
    }
}
