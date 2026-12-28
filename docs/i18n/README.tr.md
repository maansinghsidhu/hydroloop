# HydroLoop — Yerden Isıtma Devre Bölücü &amp; Kollektör Dengeleyici

**HydroLoop** (`com.northfield.hydroloop`), hidronik HVAC teknisyenleri, yerden ısıtma tesisatçıları ve mekanik tahminciler için üretilmiş çevrimdışı öncelikli ticari bir Android mühendislik aracıdır.

## Temel Özellikler
- **İnteraktif Serpantin PEX Boru Tuvali**: Canlı `6"`, `9"` ve `12"` aralık kontrolleriyle, `1/2"` ve `5/8"` O2 bariyerli PEX için `250–300 ft` ile sınırlandırılmış otomatik renk bölmeli devreler.
- **Hidronik Döşeme &amp; Glikol Motoru**: Zemine oturan beton, ince döküm şap ve kiriş altı sistemlerde BTU/hr·ft² kapasitesini, zemin kaplama R-değerlerini, gerekli GPM'yi (`BTU / (500 × ΔT × glikolFaktörü)`), Hazen-Williams devre basınç kaybını ve kollektör debiölçer dengeleme vana turlarını hesaplar.
- **Kollektör Debiölçer Dengeleme Kadranları**: Çeyrek tur kalibrasyon hedefleriyle port bazlı görsel dengeleme kadran paneli.
- **Glance Ana Ekran Widget'ı**: Doğrudan Android ana ekranında canlı kazan dairesi dengeleme tablosu (`Port No → Hedef GPM → Vana Turu`).
- **Anında Kesim Listesi Dışa Aktarımı**: Çevrimdışı CSV (formül enjeksiyonuna karşı korumalı), düz metin kollektör kesim listesi paylaşımı ve Pro markalı PDF pompa &amp; devre çizelgesi dışa aktarımı.
- **HydroLoop Pro**: Çoklu bina proje kütüphanesi, glikol karışım ön ayarları, aralık maliyet karşılaştırma matrisi, Firebase AI Logic (`gemini-2.5-flash`) kollektör/kat planı fotoğraf analizi ve isteğe bağlı kiracı kapsamlı Firebase Auth + Firestore yedeği.

## Gizlilik Garantisi
| Veri Kategorisi | Ücretsiz Çevrimdışı Mod | İsteğe Bağlı Pro Bulut Senkronizasyonu / Yapay Zeka |
|---|---|---|
| Bölge &amp; Kollektör Projeleri | Room + DataStore'da yerel olarak depolanır | Oturum açıldığında şifreli kullanıcı kapsamlı Firestore (`hydroloop`) |
| Reklamlar &amp; İzleyiciler | Sıfır reklam, sıfır üçüncü taraf reklam SDK'sı | Sıfır reklam, sıfır üçüncü taraf reklam SDK'sı |
| İzinler | Sıfır hassas çalışma zamanı izni | Android Fotoğraf Seçici (depolama izni gerekmez) |

## Kaynaktan Derleme
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
