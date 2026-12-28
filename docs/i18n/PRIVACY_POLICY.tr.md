# Gizlilik Politikası — HydroLoop (`com.northfield.hydroloop`)

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Çevrimdışı Öncelikli Mimari
HydroLoop varsayılan olarak %100 çevrimdışı çalışır. Tüm yerden ısıtma hesaplamaları, PEX devre düzenleri, kollektör bölgeleri ve dengeleme çizelgeleri, Android Room ve Preferences DataStore kullanılarak cihazınızda yerel olarak depolanır. HydroLoop **sıfır hassas çalışma zamanı izni** ister (konum, kişiler, mikrofon veya geniş depolama erişimi yoktur).

## 2. İsteğe Bağlı Bulut Senkronizasyonu &amp; Kimlik Doğrulama (Pro)
Çoklu cihaz yedeğini etkinleştirmek için Ayarlar'da isteğe bağlı olarak Google ile oturum açarsanız:
- Kimlik doğrulama, Google Credential Manager ve Firebase Authentication (`hydroloop-kpk3z` Identity Platform kiracısı) aracılığıyla gerçekleştirilir.
- Hidronik iş yedeklemeleriniz ve tercihleriniz, Cloud Firestore'daki (`hydroloop` veritabanı) özel kullanıcı yolunuz altında kesinlikle depolanır ve asla üçüncü taraflarla paylaşılmaz veya reklam amacıyla kullanılmaz.
- İstediğiniz zaman Ayarlar'dan oturumu kapatabilir veya senkronize edilen verilerinizi silebilirsiniz.

## 3. İsteğe Bağlı Yapay Zeka Fotoğraf-Dengeleme Asistanı (Pro)
Yapay zeka bölge çıkarımı için Android Fotoğraf Seçici'yi kullanarak açıkça bir kollektör veya kat planı fotoğrafı seçtiğinizde, seçilen görüntü ve komut istemi bağlamı, yalnızca radyant bölge önerilerinizi oluşturmak amacıyla TLS üzerinden Firebase AI Logic'e (`gemini-2.5-flash`) iletilir.

## 4. Abonelikler &amp; Ödemeler
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri, Google Play Billing tarafından güvenli bir şekilde işlenir. Northfield Software LTD kredi kartı veya banka hesabı bilgileri toplamaz veya saklamaz.

## 5. İletişim
Sorular veya veri silme talepleri için: **support@northfieldsoftware.co.uk**
