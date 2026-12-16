package id.ac.umko.jadwalolahraga;

/** Data statis: program siap pakai dan perpustakaan gerakan. */
public final class ProgramData {
    private ProgramData() {}

    public static final String[] NAMA_PROGRAM = {
            "Pemula • Full Body 3x/minggu",
            "Pemula • Jalan-Lari 5K (3x)",
            "Menengah • Upper/Lower 4x",
            "Menengah • HIIT & Core 4x",
            "Mahir • Push/Pull/Legs 6x",
            "Mahir • Strength + Lari 5x"
    };

    // {nama sesi, hari, jam, durasi menit}
    public static final String[][][] SESI = {
            {
                    {"Full Body A (Squat, Push-up, Row)", "Senin", "06:30", "40"},
                    {"Jalan Cepat + Core", "Rabu", "06:30", "30"},
                    {"Full Body B (Deadlift ringan, Press, Pulldown)", "Jumat", "06:30", "40"}
            },
            {
                    {"Lari-Jalan 1:2", "Selasa", "06:00", "30"},
                    {"Lari-Jalan 2:1", "Kamis", "06:00", "30"},
                    {"Lari Santai 20 menit", "Sabtu", "06:00", "35"}
            },
            {
                    {"Upper A (Bench, Row, Press)", "Senin", "18:00", "60"},
                    {"Lower A (Squat, RDL, Lunge)", "Selasa", "18:00", "60"},
                    {"Upper B (Incline, Pulldown, Curl/Triceps)", "Kamis", "18:00", "60"},
                    {"Lower B (Deadlift, Leg Press, Calf)", "Jumat", "18:00", "60"}
            },
            {
                    {"HIIT 20 menit", "Senin", "06:00", "25"},
                    {"Core & Mobilitas", "Rabu", "06:00", "30"},
                    {"HIIT Tabata", "Jumat", "06:00", "25"},
                    {"Lari Interval", "Sabtu", "06:00", "40"}
            },
            {
                    {"Push (Dada, Bahu, Triceps)", "Senin", "17:30", "75"},
                    {"Pull (Punggung, Biceps)", "Selasa", "17:30", "75"},
                    {"Legs (Squat, Hamstring, Betis)", "Rabu", "17:30", "75"},
                    {"Push (Volume)", "Kamis", "17:30", "75"},
                    {"Pull (Volume)", "Jumat", "17:30", "75"},
                    {"Legs (Volume)", "Sabtu", "17:30", "75"}
            },
            {
                    {"Strength Lower", "Senin", "17:30", "60"},
                    {"Lari Tempo", "Selasa", "06:00", "45"},
                    {"Strength Upper", "Kamis", "17:30", "60"},
                    {"Lari Interval", "Jumat", "06:00", "45"},
                    {"Long Run", "Minggu", "06:00", "70"}
            }
    };

    // {nama, kategori, tingkat, fokus, teknik}
    public static final String[][] LATIHAN = {
            {"Squat", "Gym", "Pemula", "Paha, pantat, core",
                    "1. Kaki selebar bahu, dada tegak.\n2. Tarik napas, turunkan pinggul ke belakang-bawah.\n3. Lutut searah ujung kaki, tumit tetap menapak.\n4. Turun hingga paha sejajar lantai, dorong naik."},
            {"Bench Press", "Gym", "Menengah", "Dada, bahu depan, triceps",
                    "1. Punggung rapat di bangku, tulang belikat ditarik ke belakang.\n2. Pegangan sedikit lebih lebar dari bahu.\n3. Turunkan bar ke tengah dada secara terkontrol.\n4. Dorong naik tanpa mengangkat pinggul."},
            {"Deadlift", "Gym", "Menengah", "Punggung bawah, hamstring, pantat",
                "1. Bar di atas tengah telapak kaki.\n2. Punggung netral, dada terangkat.\n3. Dorong lantai dengan kaki, bar tetap dekat tubuh.\n4. Kunci pinggul di atas, turunkan dengan engsel pinggul."},
            {"Overhead Press", "Gym", "Menengah", "Bahu, triceps",
                    "1. Bar di bahu depan, siku sedikit di depan bar.\n2. Kencangkan perut dan pantat.\n3. Dorong bar lurus ke atas, kepala maju sedikit.\n4. Turunkan perlahan ke bahu."},
            {"Barbell Row", "Gym", "Menengah", "Punggung atas, biceps",
                    "1. Badan condong ±45°, punggung lurus.\n2. Tarik bar ke perut bagian bawah.\n3. Jepit tulang belikat di puncak gerakan.\n4. Turunkan terkontrol."},
            {"Lat Pulldown", "Gym", "Pemula", "Latissimus, biceps",
                    "1. Duduk, paha terkunci bantalan.\n2. Tarik bar ke atas dada, siku mengarah ke lantai.\n3. Jangan mengayun badan.\n4. Kembalikan perlahan sampai lengan lurus."},
            {"Plank", "Gym", "Pemula", "Core, bahu",
                    "1. Siku tepat di bawah bahu.\n2. Tubuh lurus dari kepala ke tumit.\n3. Kencangkan perut dan pantat.\n4. Napas teratur, jangan menurunkan pinggul."},
            {"Downward Dog", "Yoga", "Pemula", "Hamstring, bahu, betis",
                    "1. Mulai merangkak, angkat pinggul ke atas.\n2. Tangan selebar bahu, tekan lantai.\n3. Panjangkan tulang belakang, tumit boleh tidak menapak.\n4. Tahan 5 napas dalam."},
            {"Warrior II", "Yoga", "Pemula", "Paha, pinggul, bahu",
                    "1. Buka kaki lebar, putar kaki depan 90°.\n2. Tekuk lutut depan di atas pergelangan kaki.\n3. Rentangkan lengan sejajar lantai.\n4. Pandangan ke ujung jari depan."},
            {"Child's Pose", "Yoga", "Pemula", "Punggung, pinggul (pemulihan)",
                    "1. Duduk di atas tumit, lutut selebar pinggul.\n2. Rebahkan badan ke depan, lengan memanjang.\n3. Dahi menyentuh lantai, rileks dan bernapas dalam."},
            {"Cat-Cow", "Yoga", "Pemula", "Mobilitas tulang belakang",
                    "1. Posisi merangkak.\n2. Tarik napas: lengkungkan punggung, dada terbuka (Cow).\n3. Buang napas: bulatkan punggung, dagu ke dada (Cat).\n4. Ulangi 8–10 kali perlahan."},
            {"Burpee", "HIIT", "Menengah", "Seluruh tubuh, kardio",
                    "1. Jongkok, letakkan tangan di lantai.\n2. Lompat kaki ke belakang (posisi push-up).\n3. Tarik kaki kembali, lalu lompat ke atas.\n4. Jaga punggung tetap lurus saat plank."},
            {"Mountain Climber", "HIIT", "Pemula", "Core, kardio",
                    "1. Posisi push-up, tangan di bawah bahu.\n2. Bawa lutut ke dada bergantian dengan cepat.\n3. Pinggul tetap rendah dan stabil."},
            {"Jumping Jack", "HIIT", "Pemula", "Kardio, pemanasan",
                    "1. Berdiri tegak, kaki rapat.\n2. Lompat sambil membuka kaki dan angkat lengan ke atas.\n3. Lompat kembali ke posisi awal. Mendarat dengan lutut sedikit ditekuk."},
            {"High Knees", "HIIT", "Pemula", "Kardio, hip flexor",
                    "1. Lari di tempat, angkat lutut setinggi pinggul.\n2. Ayunkan lengan berlawanan.\n3. Mendarat di bagian depan telapak kaki."},
            {"Jump Squat", "HIIT", "Menengah", "Paha, pantat, power",
                    "1. Mulai posisi squat.\n2. Lompat eksplosif ke atas.\n3. Mendarat lembut dan langsung kembali ke squat."},
            {"Easy Run", "Lari", "Pemula", "Daya tahan aerobik",
                    "Lari dengan tempo bisa berbicara (zona 2). Langkah pendek, kadens ±170–180 langkah/menit, badan condong sedikit dari pergelangan kaki."},
            {"Interval Run", "Lari", "Menengah", "VO2 max, kecepatan",
                    "Contoh: 6 x (2 menit cepat / 2 menit jalan atau jogging pelan). Mulai dan akhiri dengan pemanasan serta pendinginan 10 menit."},
            {"Tempo Run", "Lari", "Mahir", "Ambang laktat",
                    "20–30 menit pada tempo 'keras tapi terkendali' (sulit bicara lebih dari beberapa kata). Pemanasan dan pendinginan 10 menit."},
            {"Long Slow Run", "Lari", "Menengah", "Daya tahan",
                    "Lari panjang dengan tempo santai. Naikkan durasi maksimal 10% per minggu. Bawa minum untuk lebih dari 60 menit."},
            {"Strides", "Lari", "Menengah", "Teknik, kecepatan",
                    "4–6 x 20 detik lari cepat-rileks (bukan sprint penuh) dengan jeda jalan 60 detik, diselipkan setelah easy run."}
    };

    public static final String[] KATEGORI = {"Semua", "Gym", "Yoga", "HIIT", "Lari"};
}
