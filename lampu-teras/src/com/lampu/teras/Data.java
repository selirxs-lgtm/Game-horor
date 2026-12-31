package com.lampu.teras;

/* Seluruh cerita dan susunan tiap bab. */
final class Data {
    static final class Bab {
        String judul, buka, tutup, lock, seq = "";
        int cols, rows, lantai, dinding;
        String links;
        String[] benda;
    }
    static Bab bab(String judul,int cols,int rows,int lantai,int dinding,String links,String lock,String buka,String tutup,String... benda){
        Bab b=new Bab(); b.judul=judul; b.cols=cols; b.rows=rows; b.lantai=lantai; b.dinding=dinding;
        b.links=links; b.lock=lock; b.buka=buka; b.tutup=tutup; b.benda=benda; return b;
    }
    /* benda: jenis|ruang|x|y|arg|teks */
    static final Bab[] BAB = {
    bab("Bab 1: Pulang",3,2,0xff2b3326,0xff151a12,"0-1 1-2 0-3 3-4 4-5","4-5:K",
      "Sepuluh tahun aku tidak pulang.#Telepon dari tetangga singkat saja: \"Raka, ibumu sakit. Lampu terasnya masih menyala tiap malam.\"#Lampu itu dinyalakan Ibu sejak Sekar, adikku, tidak pernah kembali.#Sekarang aku berdiri di halaman. Pintu rumah terkunci.",
      "Pintu depan berderit terbuka.#Dari dalam terdengar suara anak kecil bersenandung.#\"Mas Raka... kok lama sekali?\"",
      "N|0|2|2||Surat tetangga: Ibumu menaruh kunci cadangan di tempat kalian dulu main petak umpet. Kandang ayam, di timur halaman. -Bu Lastri",
      "N|1|4|1||Pagar bambu ini kamu yang cat bersama Bapak. Bekas tangan kecil Sekar masih menempel, warnanya merah.",
      "K|2|6|2|kunci|Kunci rumah berkarat, digantungi pita merah milik Sekar.",
      "M|3|8|6||Kenangan 1: Sekar umur enam tahun menunggumu di teras sampai tertidur, hanya karena kamu janji pulang membawa es lilin.",
      "N|4|2|4||Tulisan kapur di lantai: JANGAN MATIKAN LAMPUNYA. NANTI DIA TIDAK TAHU JALAN PULANG.",
      "B|1|7|3||", "E|5|4|3||"),
    bab("Bab 2: Rumah yang Menunggu",3,3,0xff33261c,0xff18100b,"0-1 1-2 1-4 3-4 4-5 3-6 4-7 7-8","7-8:C",
      "Di dalam, semuanya sama persis seperti sepuluh tahun lalu.#Piring Sekar masih di meja. Nasinya baru.#Kamar Ibu dikunci dengan gembok angka. Dan ada sesuatu yang berjalan di rumah ini.#Kalau ia mendekat, masuklah ke LEMARI (tombol AKSI). Mematikan senter membuatmu lebih sulit dilihat.",
      "Ibu terbaring, matanya setengah terbuka.#\"Sekar sudah makan, Ka? Kamu jaga dia, kan?\"#Aku tidak sanggup menjawab. Pertanyaan itu sama dengan sore itu.",
      "N|1|2|2||Catatan Ibu: Gembok kamarku kuganti jadi hari lahir anak bungsuku. Tanggal dulu, baru bulan. Empat angka.",
      "N|2|6|4||Akta kelahiran: SEKAR AYU. Anak kedua. Lahir hari Selasa di rumah ini. Bagian tanggal robek.",
      "N|6|2|3||Kalender lama. Tanggal 17 dilingkari krayon: ULANG TAHUNKU! Halaman bulannya: MEI.",
      "N|3|6|2||Buku harian Ibu: Raka tidak mau bicara sejak kejadian. Malam ini ia pergi ke kota. Aku tidak sempat bilang itu bukan salahnya.",
      "C|7|6|3|1705|Gembok empat angka di pintu kamar Ibu.",
      "M|5|4|1||Kenangan 2: Ibu mengajari kalian melipat perahu kertas. Perahumu selalu tenggelam; Sekar memberikan miliknya untukmu.",
      "H|1|0|0||","H|3|8|6||","H|5|8|0||","B|6|7|3||","G|5|4|5||","E|8|4|3||"),
    bab("Bab 3: Kamar Sekar",3,3,0xff2d2233,0xff150f19,"0-1 1-2 0-3 3-4 4-5 3-6 6-7 7-8 5-8","7-8:S",
      "Kamar Sekar ternyata jauh lebih luas daripada yang kuingat. Seperti ingatan yang membengkak.#Empat kotak musik tersebar. Harus diputar dengan urutan yang benar.#Dulu Sekar punya lagu urutan warna sebelum tidur.",
      "Keempat kotak musik bernyanyi bersama.#Di balik dinding ada gambar: dua anak di tepi sungai. Anak yang besar menghadap ke arah lain.#Aku ingat. Sore itu aku sedang menonton layang-layang.",
      "N|1|4|1||Buku gambar, halaman 1: Sebelum tidur aku lihat BENDERA dulu. Yang di atas warnanya... (MERAH dan PUTIH, berurutan)",
      "N|5|2|2||Buku gambar, halaman 2: Sesudah bendera, aku hitung PADI yang sudah tua, lalu LANGIT waktu siang.",
      "S|2|6|2|0|MERAH","S|6|2|4|1|PUTIH","S|4|6|2|2|KUNING","S|0|2|5|3|BIRU",
      "M|8|8|6||Kenangan 3: Sekar takut gelap. Kamu bilang, selama lampu teras menyala, hantu tidak berani masuk. Ia percaya sepenuhnya padamu.",
      "H|0|0|0||","H|4|8|6||","H|7|0|6||","B|3|7|3||","G|8|3|3||","E|8|4|3||"),
    bab("Bab 4: Sekolah Lama",4,3,0xff262a30,0xff101216,"0-1 1-2 2-3 1-5 4-5 5-6 6-7 4-8 8-9 9-10 10-11 7-11","10-11:C",
      "Jalan di belakang kamar berujung di sekolah dasar kami.#Lonceng berbunyi sendiri. Di papan absen, nama Sekar belum dicoret.#Ruang guru dikunci. Kodenya tersebar di tiga kelas.",
      "Di laci guru ada karangan Sekar: \"Cita-citaku menjadi seperti Mas Raka.\"#Nilainya seratus. Ia tidak sempat membacakannya untukku.",
      "N|2|4|1||Papan tulis: Angka pertama = jumlah kaki meja belajarku.",
      "N|3|6|4||Buku absen: Angka kedua = nomor absen Sekar. Di daftar, namanya ada di baris ke-7.",
      "N|8|2|2||Coretan bangku: Angka terakhir = berapa kali Mas Raka janji mengantarku pulang lalu lupa. Aku hitung: 2.",
      "C|10|6|3|472|Gembok tiga angka di pintu ruang guru.",
      "I|3|2|2||Sepatu kecil sebelah kiri.","I|4|6|1||Pita rambut merah.","I|9|4|5||Kertas karangan yang basah.",
      "M|7|8|0||Kenangan 4: Kamu pernah berkelahi karena ada yang mengejek adikmu. Kamu pulang babak belur, Sekar menempelkan daun di lukamu sebagai obat.",
      "H|1|0|0||","H|5|8|6||","H|6|0|6||","H|9|8|0||","B|6|7|3||","B|8|7|3||","G|6|4|3||","G|9|2|3||","E|11|4|3||"),
    bab("Bab 5: Hutan Bambu",4,3,0xff17291c,0xff08110b,"0-1 1-2 2-3 0-4 4-5 5-6 6-7 4-8 8-9 9-10 10-11 3-7","",
      "Warga mencari Sekar tiga malam di hutan bambu ini.#Aku tidak ikut. Aku bersembunyi di kamar, menutup telinga.#Nyalakan kembali lima obor pencari. Kali ini aku ikut mencari.",
      "Obor kelima menyala. Hutan terbuka ke arah suara air.#Aku selama ini takut pada tempat ini. Ternyata yang kutakuti adalah mengakui aku terlambat.",
      "N|1|4|1||Pengumuman lusuh: DICARI, Sekar Ayu, 7 tahun. Terakhir terlihat bersama kakaknya.",
      "N|9|2|2||Puntung obor dan sandal Bapak. Bapak berjalan sampai kakinya berdarah. Ia tidak pernah menyalahkanmu, hanya diam.",
      "I|3|6|2||Obor pertama.","I|7|4|5||Obor kedua.","I|8|2|4||Obor ketiga.","I|11|6|2||Obor keempat.","I|6|2|1||Obor kelima.",
      "M|11|8|6||Kenangan 5: Bapak menggendong kalian berdua sekaligus pulang dari pasar malam. Sekar berbisik, 'Nanti kalau Bapak capek, gantian Mas gendong aku ya.'",
      "H|1|0|0||","H|2|8|6||","H|5|0|0||","H|8|8|0||","H|10|0|6||","B|2|7|3||","B|10|7|3||","G|6|5|3||","G|11|3|3||","E|10|4|3||"),
    bab("Bab 6: Tepi Sungai",4,3,0xff1b2633,0xff0a1018,"0-1 1-2 2-3 3-7 6-7 5-6 4-5 4-8 8-9 9-10 10-11 1-5","10-11:S",
      "Sungai ini lebih kecil dari yang kuingat. Saat itu rasanya seluas laut.#Empat tiang perahu harus diikat sesuai urutan kejadian sore itu.#Aku harus mengingatnya. Semuanya.",
      "Aku mengingat semuanya.#Aku menoleh ke langit hanya sebentar. Ketika menoleh kembali, perahu kertasnya hanyut, dan Sekar mengejarnya.#Aku anak sepuluh tahun. Aku berlari. Aku berteriak. Aku tidak cukup kuat.",
      "N|1|4|1||Ingatan: Mula-mula kami MELIPAT perahu di batu besar. Baru kemudian layang-layang putus MELINTAS di atas kami.",
      "N|6|2|2||Ingatan: Waktu aku menoleh kembali, perahu sudah HANYUT. Paling akhir, aku BERTERIAK minta tolong.",
      "S|3|6|2|0|MELIPAT","S|8|2|4|1|MELINTAS","S|2|4|5|2|HANYUT","S|7|6|4|3|BERTERIAK",
      "M|9|4|1||Kenangan 6: Kamu melompat ke air. Tiga kali. Orang dewasa harus menarikmu keluar. Kamu lupa bagian ini selama sepuluh tahun.",
      "H|0|0|0||","H|2|8|0||","H|5|8|6||","H|8|0|6||","H|10|8|0||","B|4|7|3||","B|9|7|3||","G|7|3|3||","G|9|5|3||","E|11|4|3||"),
    bab("Bab 7: Bayangan",4,4,0xff201414,0xff0d0606,"0-1 1-2 2-3 0-4 4-5 5-6 6-7 7-11 8-9 9-10 10-11 8-12 12-13 13-14 14-15 5-9 2-6","14-15:C",
      "Di dasar ingatan, rumah dan sungai menjadi satu.#Bayangan itu bukan Sekar. Ia memakai suaraku.#\"Kamu yang membunuhnya,\" katanya. Cari empat surat yang tidak pernah kubaca.",
      "Empat surat, empat orang, satu kalimat yang sama: itu kecelakaan.#Bayangan itu mengecil. Ternyata bentuknya seperti anak laki-laki sepuluh tahun yang ketakutan.#Itu aku.",
      "I|3|6|2||Surat Bapak: Seharusnya aku yang memasang pagar di sungai itu. Jangan kau pikul bagianku.",
      "I|8|2|2||Surat Ibu: Aku kehilangan satu anak. Jangan biarkan aku kehilangan dua.",
      "I|12|2|4||Surat Bu Lastri: Aku melihatmu melompat ke sungai, Nak. Tidak ada anak yang lebih berani.",
      "I|7|4|1||Surat Sekar, ejaan berantakan: MAS JANGAN SEDI KALO PERAHUKU ILANG. NANTI BIKIN LAGI.",
      "N|10|4|1||Pintu terakhir meminta: umur Sekar, lalu umurmu saat itu. Tiga angka.",
      "C|14|6|3|710|Pintu menuju teras.",
      "M|15|8|6||Kenangan 7: Pagi sebelum hari itu, Sekar bilang kamu kakak paling baik sedunia. Kamu pura-pura tidak dengar karena malu.",
      "H|1|0|0||","H|4|8|6||","H|6|0|6||","H|9|8|0||","H|11|0|0||","H|13|8|6||","B|5|7|3||","B|10|7|3||","B|13|2|3||","G|7|3|3||","G|10|2|3||","G|13|5|3||","E|15|4|3||"),
    bab("Bab 8: Lampu Teras",3,1,0xff3a2d1a,0xff1a130a,"0-1 1-2","",
      "Teras rumah. Fajar hampir datang.#Di kursi kecil duduk seorang anak dengan pita merah.#Ia menunggu, seperti dulu.",
      "",
      "N|1|2|2||Sekar: Mas, lampunya panas. Nyala terus dari dulu. Ibu capek. Mas juga capek.",
      "M|0|2|5||Kenangan 8: Janji terakhirmu: 'Kalau kamu tersesat, lihat lampu teras. Mas tunggu di situ.'",
      "E|2|4|3||")
    };
}
