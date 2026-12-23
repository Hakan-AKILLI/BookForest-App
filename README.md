# BookForest

**BookForest**, kitap okuma alışkanlığını Pomodoro odaklanma seansları, oyunlaştırılmış bir sanal orman ve arkadaşlık serileriyle birleştiren modern bir Android uygulamasıdır.

Kullanıcı hesabıyla giriş yapar, kitabını ekler, odaklanma sayacını başlatır ve süre ilerledikçe ekrandaki ağacın **Tohum → Filiz → Fidan → Yetişkin Ağaç** aşamalarından geçerek büyümesini izler. Seans tamamlandığında okuduğu sayfa sayısını girerek hem kitabın ilerleme yüzdesini günceller hem de izometrik ormanına yeni bir ağaç diker. Arkadaşlarıyla ortak okuma serisi tutabilir ve bugün henüz okumayan arkadaşlarını anlık bildirimle dürtebilir.

---

## Temel Özellikler

- **Hesap Yönetimi ve Bulut Eşitleme (Firebase Auth + Firestore):**
  - E-posta ve şifre ile kayıt olma / giriş yapma.
  - Her kullanıcının kitaplığı, ormanı ve istatistikleri hem yerel **Room** veritabanında (`ownerUid` ile izole, çevrimdışı çalışmaya uygun) hem de **Cloud Firestore** (`users/{uid}/books` ve `sessions`) üzerinde senkronize tutulur; farklı bir cihazdan giriş yapıldığında veriler otomatik geri yüklenir.
- **Kitaplığım (`Okuduklarım / Okuyacaklarım / Bitirdiklerim`):**
  - Open Library Search API üzerinden çevrimiçi kitap arama ve form otomatik doldurma (tür seçimi zorunlu).
  - Kapak rengi, tür ve başlangıç rafı seçimiyle çevrimdışı manuel kitap ekleme.
  - Kitap detay penceresi üzerinden sayfa güncelleme, raf/tür düzenleme, silme ve doğrudan odaklanma başlatma.
- **Odaklan (Pomodoro):**
  - `25 dk`, `45 dk`, `60 dk` odak süreleri ve canlı sunumlar için **`15 sn · Demo`** modu.
  - Süre ilerledikçe Jetpack Compose `Canvas` üzerinde büyüyen vektörel ağaç animasyonu.
  - Erken çıkışta onay penceresi ve ormana "kurumuş ağaç" olarak kaydedilen odak motivasyonu.
- **Ormanım (İzometrik Arazi & Oyunlaştırma):**
  - Kitap türüne göre farklı ağaç türleri: **Roman → Meşe**, **Bilim Kurgu → Çam**, **Şiir → Kiraz Çiçeği**, **Biyografi → Akçaağaç**, **Seyahatname → Palmiye**, **Akademik → Selvi**.
  - Sabit **`13×13` (169 kare)** izometrik arazi üzerinde merkezden dışa doğru halka halka büyüyen orman yerleşimi, parmak hareketleriyle yakınlaştırma/gezinme (`pinch-to-zoom & pan`) ve büyütülen canlı ağaç sayısına göre **5 kademeli seviye sistemi** (**Tohum Bahçesi → Filiz Korusu → Genç Orman → Gür Orman → Kadim Orman**).
  - Ormandaki herhangi bir ağaca dokunulduğunda o seansın kitap, süre, sayfa ve tarih detayını gösteren alt pencere.
- **Arkadaşlar & Ortak Seri (Cloud Firestore):**
  - `BF-XXXX` arkadaş kodu veya e-posta ile arkadaş ekleme ve gelen istekleri yönetme.
  - Duolingo tarzı **ortak arkadaşlık serisi (`🔥 gün`)** ve arkadaşın bugünkü okuma durumunu canlı izleme.
  - Bugün henüz okumayan arkadaşı **`Dürt`** butonuyla dürtme ve karşı cihaza gerçek zamanlı Android bildirimi (`NotificationManager`) gönderme.
- **İstatistikler:**
  - Toplam okunan sayfa, toplam odak süresi, büyütülen ağaç sayısı ve günlük seri (streak).
  - Pazartesi–Pazar haftalık odaklanma bar grafiği.

---

## Kullanılan Teknolojiler ve Mimari

Uygulama **MVVM (Model–View–ViewModel)** mimarisi ve **Unidirectional Data Flow (Tek Yönlü Veri Akışı)** prensibiyle geliştirilmiştir:

- **Dil & UI:** Kotlin, Jetpack Compose, Material 3, Compose `Canvas`
- **Navigasyon:** Navigation Compose (`NavHost`, 5 sekmeli alt menü)
- **Durum Yönetimi:** `ViewModel`, `StateFlow`, `Kotlin Coroutines` (`combine`, `flatMapLatest`, `callbackFlow`)
- **Yerel Veritabanı:** Room (`@Entity`, `@Dao`, `@Database`, KSP kod üreteci)
- **Bulut & Kimlik Doğrulama:** Firebase Authentication + Cloud Firestore (`SnapshotListener` ile anlık bildirim ve cihazlar arası kitaplık/seans eşitlemesi)
- **Ağ Katmanı:** Retrofit 2 + Gson (`Open Library Search API`)

### Proje Klasör Yapısı

```text
app/src/main/java/com/example/bookforest/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   └── BookModels.kt              # BookGenre, ReadingStatus, ForestLevel enum'ları
│   ├── local/
│   │   ├── BookEntity.kt              # books tablosu (ownerUid ile izole)
│   │   ├── ReadingSessionEntity.kt    # reading_sessions (ağaç) tablosu
│   │   ├── BookDao.kt                 # Kullanıcı bazlı kitap CRUD sorguları
│   │   ├── ReadingSessionDao.kt       # Kullanıcı bazlı seans sorguları
│   │   └── BookForestDatabase.kt      # Singleton Room DB
│   ├── remote/
│   │   ├── OpenLibraryDto.kt          # API JSON modelleri ve tür eşleştirme
│   │   ├── OpenLibraryApi.kt          # Retrofit search.json arayüzü
│   │   └── RetrofitClient.kt          # Retrofit + Gson istemcisi
│   ├── social/
│   │   ├── SocialModels.kt            # Kullanıcı profili, arkadaş ve istek modelleri
│   │   ├── NudgeNotificationHelper.kt # Android yüksek öncelikli dürtme bildirimi
│   │   └── SocialRepository.kt        # Firebase Auth + Firestore bulut eşitleme, arkadaş/seri/dürtme servisi
│   └── repository/
│       └── BookForestRepository.kt    # Room, Firestore bulut yedeği ve Open Library API veri köprüsü
└── ui/
    ├── theme/                         # Color.kt, Type.kt, Theme.kt
    ├── viewmodel/                     # BookForestUiState, ViewModel, Factory
    ├── components/                    # BookCoverCard, TreeIllustrations, IsometricForestCanvas
    ├── screens/                       # LoginScreen, LibraryScreen, FocusScreen, ForestScreen, FriendsScreen, StatsScreen
    └── navigation/                    # BookForestApp (Giriş kontrolü + 5 sekmeli NavHost)
```

---

## Kurulum ve Çalıştırma

1. Depoyu klonlayın veya ZIP olarak indirip çıkarın:
   ```bash
   git clone https://github.com/Hakan-AKILLI/BookForest-App.git
   ```
2. Firebase Console üzerinde yeni bir proje oluşturup **Authentication (Email/Password)** ve **Cloud Firestore** servislerini etkinleştirin; `app/google-services.json.example` dosyasını örnek alarak kendi Firebase projenizden indirdiğiniz `google-services.json` dosyasını `app/` klasörüne yerleştirin *(paket adı: `com.example.bookforest`; gerçek `app/google-services.json` dosyası güvenlik nedeniyle `.gitignore` ile hariç tutulmuştur)*.
3. **Android Studio** ile `BookForest` klasörünü açın ve **Sync Project with Gradle Files** tamamlanmasını bekleyin.
4. Minimum **API 24 (Android 7.0)** emülatör veya fiziksel Android cihaz seçip **Run (`▶`)** butonuna basın.

### Güvenlik ve API Notu
- Kitap arama özelliği ücretsiz ve anahtarsız **Open Library Search API** (`https://openlibrary.org/search.json`) kullanır.
- Kullanıcı hesapları, cihazlar arası kitaplık/orman yedeği ve arkadaşlık verileri Firebase Authentication ve Cloud Firestore üzerinde yönetilir.
