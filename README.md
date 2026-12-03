# Michael vs Lalapan: Roro Jonggrang Guardians
<p align="justify"> Roro Jonggrang diserang oleh pasukan jin yang menjadi zombie. Bandung Bondowoso ingin menyelamatkan istri tercintanya. Ia memiliki beberapa benih tanaman yang memiliki kemampuan khusus. Akan tetapi, dia kebingungan untuk mencari strategi yang tepat. Bantulah Bandung Bondowoso untuk mensimulasikan serangan zombie dan strategi pertahanan yang akan digunakan.
<p align="justify"> Michael vs Lalapan adalah sebuah simulasi permainan bertahan yang mengharuskan player menanam berbagai macam tanaman di halaman depan untuk melindungi rumah dari serangan zombie. Setiap tanaman memiliki kemampuan unik, seperti menembak, menahan, atau meledak. Player memerlukan sejumlah sun sebagai mata uang untuk dapat menanam tanaman. Pada akhir permainan, pemain akan dinyatakan menang jika semua zombie berhasil dikalahkan dan kalah jika ada zombie yang berhasil mencapai rumah.

## Main Online
Game bisa dimainkan langsung di browser: https://sfrans21.github.io/Michael-vs-Lalapan/

Setiap push ke `main` otomatis di-build dan di-deploy ke GitHub Pages lewat `.github/workflows/pages.yml` (jar dijalankan di browser dengan [CheerpJ](https://cheerpj.com)).

## Cara Kompilasi Program
1.  Buka terminal pada folder download
```sh
cd Downloads
```

2.  Clone repository github Michael vs Lalapan
```sh
git clone https://github.com/aninditaws/IF2212_Tugas-Besar-OOP
```

3. Ketikkan ./build.bat dan klik tombol enter
```sh
./build.bat
```

## Struktur Program
```
│ README.md
│ .gitignore
│ build.bat
│ MANIFEST.MF
│
├─── doc
│       ├─── m1
│       │       │ K3_02_PembagianTugas.pdf
│       │       │ K3_02_ArsitekturSistem.pdf
│       ├─── m2
│       │       │ K3_02_Buklet.pdf
│       │       │ K3_02_LogAct.pdf
│       
├─── ImagePvZ
│       ├─── GameFrame
│       ├─── Inventory
│       ├─── Plants
│       ├─── Welcome
│       └─── Zombies
│       
├─── src
│       ├─── Character
│       ├─── Exception
│       ├─── Game
│       ├─── Inventory
│       ├─── Picture
│       ├─── Plant
│       ├─── PlantFactory
│       ├─── Subscriber
│       ├─── Sun
│       ├─── UI
│       ├─── Zombie
└───    └─── ZombieFactory       
```

## Anggota Kelompok
|NIM            | Nama                    |
|---------------|-------------------------|
| 18222108 | Muhammad Daffa Kusuma Atmaja |
| 18222115 | Gabriel Marcellino Joestiawan|
| 18222128 | Anindita Widya Santoso       |
| 18222131 | Samuel Franciscus Togar H    |
| 18222132 | Chairul Nur Wahid            |