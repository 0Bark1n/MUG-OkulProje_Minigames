# Mobil Uygulama Geliştirme - Dönem Projesi Raporu

## 1. Projenin Amacı
Bu projeyi, "Mobil Uygulama Geliştirme" dersinde öğrendiğimiz konuları pratiğe dökmek ve tek bir uygulama içinde birden fazla mekaniği nasıl yöneteceğimi görmek amacıyla hazırladım. Uygulamanın temel amacı, kullanıcıların can sıkıntısını giderecek 4 farklı mini oyunu basit, hızlı ve eğlenceli bir arayüzle sunmak. Farklı oyunlar seçerek hem zamana karşı yarış (Köstebek), hem şans (Taş-Kağıt-Makas), hem zeka (XOX) hem de kelime bulmaca (Wordle) türünde geliştirmeler yapmayı denedim.

## 2. Kullandığım Teknolojiler
Projeyi geliştirirken klasik XML yapıları yerine daha güncel ve yazması daha keyifli olan araçları tercih ettim:
*   **Kotlin & Jetpack Compose:** Arayüzleri tamamen Jetpack Compose ile kodlayarak oluşturdum. Bu sayede ekran geçişlerini ve UI güncellemelerini çok daha hızlı yapabildim.
*   **State Management (Durum Yönetimi):** Compose'un `remember` ve `mutableStateOf` yapılarını kullanarak oyun içindeki skorları, sıraları ve butonların durumlarını anlık olarak ekrana yansıttım.
*   **SharedPreferences:** Oyun kapansa bile verilerin silinmemesi için Köstebek oyunundaki "En İyi Skor" ve Taş-Kağıt-Makas'taki "En İyi Seri" verilerini cihaz hafızasına kaydettim.
*   **Coroutines:** Bot gecikmeleri ve zamanlayıcılar (30 saniyeden geriye sayma) için Kotlin Coroutines altyapısındaki `LaunchedEffect` ve `delay` fonksiyonlarını kullandım.

## 3. Geliştirdiğim Oyunlar ve Mekanikleri

### 3.1. Ana Menü
Uygulama açılışında kısa bir animasyon sonrası ana menüye geliyoruz. Menüyü klasik alt alta bir liste yapmak yerine, daha göze hitap etmesi için 2 sütunlu kartlar (Grid) şeklinde tasarladım. Buradaki butonlarla state (durum) değiştirerek ilgili oyunun ekranına geçiş yapıyoruz.

### 3.2. Taş-Kağıt-Makas Oyunu
*   Kullanıcı Taş, Kağıt veya Makas butonlarından birine bastığında bot da arkada list.random() ile rastgele bir seçim yapıyor.
*   Mantıksal if-else kontrolleriyle kazananı belirliyorum.
*   Oyuncunun üst üste kazanma serisini (streak) tutuyorum. Eğer kaybederse seri sıfırlanıyor ama "En İyi Seri" cihazda kayıtlı kalıyor.
*   Geçişler çok keskin olmasın diye kazandın/kaybettin yazılarına hafif bir `AnimatedContent` (fade) efekti ekledim.

### 3.3. XOX (Tic-Tac-Toe)
*   9 kutuluk bir `List<String>` oluşturup 3x3'lük bir Grid içine yerleştirdim.
*   Sıra oyuncudayken (X) tıkladığı kutu doluyor, ardından `delay(600)` ile bota geçiyor. Bot rastgele boş bir kutuyu (O) dolduruyor.
*   Her hamle sonrasında yazdığım kazanma fonksiyonu (yatay, dikey ve çapraz eşleşme kontrolü) çalışıyor. Kazanan olursa veya yer kalmazsa oyun kilitleniyor.

### 3.4. Köstebek Vurma
*   Zamana karşı yarışılan bir refleks oyunu yapmaya çalıştım. 
*   `Launched Effect` ile 30 saniyelik bir geri sayım sayacı çalışıyor.
*   Başka bir döngüde de yaklaşık yarım saniyede bir (rastgele bir süre) 9 delikten birinde köstebek emojisi çıkıyor.
*   Oyuncu bu köstebeğe tıklarsa skoru artıyor. Süre bittiğinde ekrana "Oyun Bitti" uyarısı geliyor.

### 3.5. Mini Wordle
*   Projedeki kodlaması en uğraştırıcı kısımdı. 
*   XML veya strings dosyasında yaklaşık 70 kelimelik geçerli 5 harfli Türkçe kelimelerden oluşan bir havuz tanımladım. Oyun her başladığında rastgele bir hedef kelime seçiliyor.
*   Alt kısma Q klavye harflerini butonlar halinde döşedim. Kullanıcı harf girdikçe `tahminler` listesi güncelleniyor.
*   Kullanıcı Enter'a bastığında kelimenin havuzda olup olmadığı kontrol ediliyor. Yoksa "Geçersiz kelime" hatası (Toast) çıkıyor.
*   Geçerliyse renk kontrolü yapılıyor: Harf kelimede var ve yeri doğruysa **Yeşil**, harf var ama yeri yanlışsa **Sarı**, kelimede hiç yoksa **Gri** renk atanıyor.

## 4. Tasarım ve Kullanıcı Deneyimi Detayları
*   **Karanlık Tema:** Uygulamanın oyun havasını daha iyi vermesi ve renklerin (özellikle Wordle ve XOX'teki renklerin) daha iyi patlaması için Material Design renk paletini tamamen karanlık tema (Dark Mode) olarak sabitledim.
*   **Titreşim:** Butonlara, harflere veya köstebeğe tıklandığında ekrana dokunma hissini arttırmak için `Haptic Feedback` ile titreşim ekledim.

## 5. Sonuç
Bu projeyle birlikte sadece arayüz çizmeyi değil, aynı zamanda state yönetimini, ekranlar arası veri alışverişini, kalıcı hafızaya veri yazmayı ve zaman uyumsuz (asenkron) işlemleri Kotlin ve Jetpack Compose üzerinde nasıl kullanacağımı deneyimleyip pekiştirmiş oldum. Ortaya da vakit geçirmelik güzel bir mobil uygulama çıkmış oldu.


---

## 6. Projeyi Çalıştırma (Build & Run) Rehberi
Projeyi kendi bilgisayarınızda veya emülatörde çalıştırmak için aşağıdaki adımları izleyebilirsiniz:

### Gereksinimler:
*   **Android Studio:** Projeyi açmak için Android Studio'nun güncel bir sürümü (Örn: Ladybug veya daha yenisi) tavsiye edilir.
*   **Android SDK:** Minimum API 24 (Android 7.0), hedef API 34+ yüklü olmalıdır.

### Adım Adım Çalıştırma:
1.  **Projeyi Açma:** 
    *   Klasörü zip'ten çıkarın (veya Git üzerinden klonlayın).
    *   Android Studio'yu açıp `File > Open` menüsünden **MUG-OkulProje-Minigames** klasörünü seçin.
2.  **Gradle Senkronizasyonu:**
    *   Proje ilk açıldığında Android Studio sağ alt köşede veya üst barda `Sync Project with Gradle Files` işlemini başlatacaktır. (İnternet bağlantısı gerekli).
    *   Bu işlem projenin çalışması için gereken Kotlin ve Compose kütüphanelerini indirecektir. İşlemin bitmesini (alt bardaki yükleme çubuğunun dolmasını) bekleyin.
3.  **Cihaz Seçimi:**
    *   Üst menü çubuğundaki cihaz seçme ekranından (Device Manager) daha önceden kurduğunuz bir **Sanal Cihazı (Emulator)** seçin.
    *   Eğer gerçek bir telefonla test edecekseniz, telefonunuzdan "Geliştirici Seçenekleri"ni ve "USB Hata Ayıklama"yı aktif edip kabloyla bilgisayara bağlayın.
4.  **Projeyi Derleme ve Çalıştırma (Build):**
    *   Üst menüdeki yeşil **Run (▶) Play butonuna** (veya klavyeden `Shift + F10`) basın.
    *   Proje derlenecek ve seçtiğiniz emülatörde veya telefonunuzda açılış animasyonu (Splash Screen) ile birlikte başlayacaktır.
