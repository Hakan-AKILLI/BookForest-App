# BookForest

**BookForest**, kitap okuma alışkanlığını Pomodoro odaklanma seansları ve oyunlaştırılmış bir sanal orman deneyimiyle birleştiren modern bir Android uygulamasıdır.

Kullanıcı okuduğu kitabı seçer, odaklanma sayacını başlatır ve süre ilerledikçe ekrandaki ağacın **Tohum → Filiz → Fidan → Yetişkin Ağaç** aşamalarından geçerek büyümesini izler. Seans tamamlandığında okuduğu sayfa sayısını girerek hem kitabın ilerleme yüzdesini günceller hem de izometrik ormanına yeni bir ağaç diker.

---

## Temel Özellikler

- **Kitaplığım (`Okuduklarım / Okuyacaklarım / Bitirdiklerim`):**
  - Open Library Search API üzerinden çevrimiçi kitap arama ve tek dokunuşla ekleme.
  - Kapak rengi, tür ve başlangıç rafı seçimiyle çevrimdışı manuel kitap ekleme.
  - Kitap detay penceresi üzerinden sayfa güncelleme, raf/tür düzenleme, silme ve doğrudan odaklanma başlatma.
- **Odaklan (Pomodoro):**
  - `25 dk`, `45 dk`, `60 dk` odak süreleri ve canlı sunumlar için **`15 sn · Demo`** modu.
  - Süre ilerledikçe Jetpack Compose `Canvas` üzerinde büyüyen vektörel ağaç animasyonu.
  - Erken çıkışta onay penceresi ve ormana "kurumuş ağaç" olarak kaydedilen odak motivasyonu.
- **Ormanım (İzometrik Arazi & Oyunlaştırma):**
  - Kitap türüne göre farklı ağaç türleri: **Roman → Meşe**, **Bilim Kurgu → Çam**, **Şiir → Kiraz Çiçeği**, **Biyografi → Akçaağaç**, **Seyahatname → Palmiye**, **Akademik → Selvi**.
  - Ağaç sayısı arttıkça genişleyen izometrik arazi: **Seviye 1 (`3×3`) → Seviye 2 (`5×5`) → Seviye 3 (`7×7`)**.
  - Ormandaki herhangi bir ağaca dokunulduğunda o seansın kitap, süre, sayfa ve tarih detayını gösteren alt pencere.
- **İstatistikler:**
  - Toplam okunan sayfa, toplam odak süresi, büyütülen ağaç sayısı ve günlük seri (streak).
  - Pazartesi–Pazar haftalık odaklanma bar grafiği.

---

## Kullanılan Teknolojiler ve Mimari

Uygulama **MVVM (Model–View–ViewModel)** mimarisi ve **Unidirectional Data Flow (Tek Yönlü Veri Akışı)** prensibiyle geliştirilmiştir:

- **Dil & UI:** Kotlin, Jetpack Compose, Material 3, Compose `Canvas`
- **Navigasyon:** Navigation Compose (`NavHost`, 4 sekmeli alt menü)
- **Durum Yönetimi:** `ViewModel`, `StateFlow`, `Kotlin Coroutines` (`combine`, `stateIn`)
- **Yerel Veritabanı:** Room (`@Entity`, `@Dao`, `@Database`, KSP kod üreteci)
- **Ağ Katmanı:** Retrofit 2 + Gson (`Open Library Search API`)

### Proje Klasör Yapısı

```text
app/src/main/java/com/example/bookforest/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   └── BookModels.kt              # BookGenre, ReadingStatus, ForestLevel enum'ları
│   ├── local/
│   │   ├── BookEntity.kt              # books tablosu
│   │   ├── ReadingSessionEntity.kt    # reading_sessions (ağaç) tablosu
│   │   ├── BookDao.kt                 # Kitap CRUD sorguları
│   │   ├── ReadingSessionDao.kt       # Seans ekleme/listeleme sorguları
│   │   └── BookForestDatabase.kt      # Singleton Room DB + başlangıç verisi
│   ├── remote/
│   │   ├── OpenLibraryDto.kt          # API JSON modelleri ve tür eşleştirme
│   │   ├── OpenLibraryApi.kt          # Retrofit search.json arayüzü
│   │   └── RetrofitClient.kt          # Retrofit + Gson istemcisi
│   └── repository/
│       └── BookForestRepository.kt    # Room ve API arası tek veri kaynağı
└── ui/
    ├── theme/                         # Color.kt, Type.kt, Theme.kt
    ├── viewmodel/                     # BookForestUiState, ViewModel, Factory
    ├── components/                    # BookCoverCard, TreeIllustrations, IsometricForestCanvas
    ├── screens/                       # LibraryScreen, FocusScreen, ForestScreen, StatsScreen
    └── navigation/                    # BookForestApp (NavHost + BottomBar)
```

---

## Kurulum ve Çalıştırma

1. Depoyu klonlayın veya ZIP olarak indirip çıkarın:
   ```bash
   git clone <REPO_URL>
   ```
2. **Android Studio** ile `BookForest` klasörünü açın.
3. Gradle senkronizasyonunun (**Sync Project with Gradle Files**) tamamlanmasını bekleyin.
4. Minimum **API 24 (Android 7.0)** emülatör veya fiziksel Android cihaz seçip **Run (`▶`)** butonuna basın.

### Güvenlik ve API Notu
- Kitap arama özelliği ücretsiz ve anahtarsız **Open Library Search API** (`https://openlibrary.org/search.json`) kullanır; projede herhangi bir API anahtarı veya gizli kimlik bilgisi saklanmaz.
- Uygulama ilk açılışta örnek kitaplar ve seanslarla başlar; internet bağlantısı olmadan da Room veritabanı üzerinden tüm temel özellikler çalışır.
