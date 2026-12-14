# Birikio

Banka hareketlerinden gelecek ayın harcamasını tahmin eden bir Java masaüstü uygulaması. Harcamaları kategorilere ayırır, gelecek ayı enflasyonu hesaba katarak aralık olarak tahmin eder, bütçe aşılacaksa nereden kısılacağını TL olarak söyler.

Nesne Tabanlı Programlama dersi projesi · Mert Tunç Pervane, Rızkullah Yasin Balkış, Yavuz Buğra Sorguç

![Pano](ekran/pano.png)

## Özellikler
- **Gelecek ay tahmini:** Geçmiş harcamalar seçilen enflasyon endeksiyle (TÜFE veya İTO) arındırılır; trend ve mevsimsellikle bir sonraki ayın gideri **aralık** olarak tahmin edilir.
- **Model doğrulama:** Model geçmiş ayları "bilmiyormuş gibi" tahmin eder ve gerçekleşenle karşılaştırır.
- **Birikim planı:** Tahmin bütçeyi aşarsa, açığı kapatacak somut kısıntılar önerilir.
- **Birikim hedefleri:** "Yaz tatili – 30.000 TL" gibi hedeflere şu gidişle ve birikim planıyla kaç ayda ulaşılacağı gösterilir.
- **Gelir-gider raporu:** Hesaba giren ve çıkan para, ay ay kalan, birikim oranı ve gelir kaynakları.
- **Fırsat maliyeti:** Bir alışkanlığa harcanan para her ay altın, dolar, hisse (BIST 100) ya da mevduata yatırılsaydı bugün ne ederdi ve 1/3/5/10 yıl sonra ne olurdu? (Gelecek kısmı açıkça belirtilen yıllık getiri varsayımlarıyla, enflasyon düşülmüş "bugünün parasıyla" değeriyle birlikte gösterilir.)
- **Elle işlem ekleme:** Nakit harcama veya para girişi formdan eklenir; bankadan gelen veriyle aynı kontrolden geçer.
- **Otomatik kategorileme:** Kullanıcı düzelttiğinde sistem yeni kuralı öğrenir.
- **Abonelik tespiti, anomali uyarıları, canlı banka akışı.**
- **Otomatik bütçe:** Son 3 ayda gelen paranın %80'i; gelirin en az %20'si birikime kalır. İstenirse elle belirlenir.
- **Güvenli giriş:** SHA-256 + salt ile hash'lenmiş şifre, 3 hatalı denemede kilit.

## İndirme
[Releases](https://github.com/henwaffles/birikio/releases/latest) sayfasından sistemine uygun dosyayı indir:

| Sistem | Dosya | Nasıl açılır |
|---|---|---|
| **Windows** | `Birikio-1.0-windows.zip` | Zip'i aç, `Birikio` klasöründeki `Birikio.exe`'yi çalıştır. Java gerekmez. |
| **macOS (M1/M2/M3)** | `Birikio-1.0-mac.dmg` | Uygulamayı Applications klasörüne sürükle. Java gerekmez. |
| **Diğer** | `birikio.jar` | Java 17 veya üstü gerekir: `java -jar birikio.jar` |

Uygulama imzalı olmadığı için ilk açılışta uyarı çıkabilir. Windows'ta "Ek bilgi → Yine de çalıştır", macOS'ta uygulamaya sağ tık → "Aç".

## Ekranlar
| Tahmin ve birikim planı | Hedefler |
|---|---|
| ![Tahmin](ekran/tahmin.png) | ![Hedefler](ekran/hedef.png) |

![Fırsat maliyeti](ekran/firsat.png)

## Kaynak koddan çalıştırma (IntelliJ IDEA)
1. IntelliJ'de **File → Open** ile bu klasörü (`pom.xml`'in olduğu yer) aç. "Maven projesi olarak aç" sorusuna **Evet** de.
2. Sağ alttaki indirme çubuğunun bitmesini bekle (FlatLaf tema kütüphanesi otomatik iner).
3. **File → Project Structure → SDK**: Java 17 veya üstü seçili olmalı.
4. `src/main/java/com/birikio/Main.java` dosyasını aç, yeşil ▶ butonuna bas.

Jar'ı kendin üretmek istersen: `mvn package` → `target/birikio-1.0.jar`

Windows sürümü GitHub Actions ile üretilir: Actions → "Windows sürümü" → Run workflow.

## Demo senaryosu
Simüle veri: İstanbul'da ailesiyle yaşayan, yarı zamanlı çalışan bir üniversite öğrencisinin son 24 ayı (24 ayda yaklaşık 1.600 hareket; maaş, KYK bursu, harçlık, market, yemekhane, kafe, sipariş, abonelikler...).

1. Giriş ekranında yeni kullanıcı oluştur, **Kayıt Ol**. Bütçe sorulmaz: hesaba gelen paranın %80'i olarak otomatik hesaplanır (demo verisinde ~20.600 TL). İstenirse Ayarlar'dan elle belirlenir.
2. **Pano:** Bu ay gelen/harcanan, bütçe aşımı, ay sonu projeksiyonu, olağandışı harcama (MEDIAMARKT) uyarıları.
3. **Canlı Akışı Başlat:** Her 2,5 saniyede yeni harcama gelir, grafikler güncellenir. Her 5 hareketten biri bilerek bozuk gönderilir; sistem günlüğünde yakalandığı görülür, program çökmez.
4. **İşlemler → İşlem Ekle:** Tutara "abc" yaz → form kapanmadan hata gösterilir. Doğru girince işlem eklenir, tüm ekranlar güncellenir. Bir satır seç → "Kategoriyi Düzelt". Elle eklenen bir işlem seçilip "Sil" ile silinebilir.
5. **Tahmin & Birikim:** Gelecek ay aralığı, birikim planı (açığı kapatıyor), model doğrulama, abonelikler.
6. **Hedefler:** "Yaz tatili – 30000" yaz (nokta otomatik gelir: 30.000) → şu gidişle 7 ay, birikim planıyla 6 ay.
7. **Fırsat Maliyeti:** "Alışveriş", "Son 24 ay", "10 yıl sonra" seçerek altın/dolar/hisse/mevduat karşılaştırması.
8. **Rapor:** Son 12 ayın gelen/giden parası, birikim oranı, gelir kaynakları.
9. **Ayarlar:** Enflasyon endeksini TÜFE ↔ İTO değiştir, tahminin güncellendiğini göster. "Gerçek Bankaya Bağlan" açık bankacılık mimarisinin hazır olduğunu gösterir.

## Proje yapısı
```
model/   Islem (soyut) ← GiderIslemi, GelirIslemi · Kategori · Kullanici · Tahmin · FirsatSonucu · YatirimSecenegi · Hedef
veri/    VeriKaynagi (interface) ← SimuleBankaKaynagi, AcikBankacilikKaynagi · PiyasaVerisi
servis/  IslemAyristirici · GecersizIslemException · KategoriMotoru · Analizci · KullaniciServisi · HedefServisi · ParaBicimi
ui/      GirisEkrani · AnaPencere · PanoPaneli · IslemlerPaneli · TahminPaneli · HedefPaneli · FirsatPaneli
         RaporPaneli · AyarlarPaneli · Diyalog ← HarcamaEkleDiyalogu
         Tema · Kart · Rozet · MenuButonu · MaddeListesi · HalkaGrafik · CubukGrafik · GelirGiderGrafik (elle çizilen bileşenler)
```

## Notlar
- Banka verisi demo amaçlı **simüle** edilir; gerçek kullanıcı verisi kullanılmaz ve hiçbir veri cihazdan çıkmaz.
- `PiyasaVerisi` içindeki enflasyon (TÜFE, İTO), altın, dolar, BIST 100 ve mevduat tabloları **yaklaşık** değerlerdir; TÜİK ve TCMB verileriyle güncellenebilir. Gelecek yıllar için getiri oranları senaryo varsayımıdır.
- Kullanıcı kayıtları `~/.birikio/kullanicilar.txt`, birikim hedefleri `~/.birikio/hedefler.txt` dosyasında tutulur. Elle eklenen işlemler şimdilik sadece oturum boyunca saklanır.

## Gelecek geliştirmeler
- BKM GEÇİT üzerinden gerçek açık bankacılık entegrasyonu
- Bayram ve özel gün takvimiyle zenginleştirilmiş tahmin
- e-Arşiv fatura ile ürün düzeyinde market analizi
- Daha fazla enflasyon endeksi (ENAG, harcama sepetine göre kişisel enflasyon)
- Banka SMS'lerinden anlık veri, mobil uygulama
