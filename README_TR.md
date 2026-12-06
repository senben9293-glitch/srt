# SMS Webhook - Bulut APK derleme projesi

Bu proje Android Studio kurmadan GitHub Actions ile APK üretir.

## Önemli çalışma şekli
Uygulama gelen SMS kutusunu **okumaz**, SMS izni istemez ve mesajları arka planda toplamaz.
Yalnızca uygulamada sizin elle girdiğiniz/yapıştırdığınız metni, Gönder düğmesine bastığınızda HTTPS webhook adresine yollar.

## APK oluşturma
1. ZIP dosyasını açın.
2. GitHub'da yeni, tercihen Private bir repository oluşturun.
3. ZIP içindeki dosyaları ve `.github` klasörünü repository'nin kök dizinine yükleyin.
4. GitHub'da **Actions** sekmesine girin.
5. **Android APK Build** iş akışını seçip **Run workflow** düğmesine basın. `main` dalına yükleme yaptıysanız otomatik de başlar.
6. İşlem tamamlanınca ilgili çalıştırmayı açın.
7. **Artifacts** bölümünden `SMS-Webhook-debug` dosyasını indirin.
8. ZIP içindeki `app-debug.apk` dosyasını Android telefonunuza gönderip kurun. Android, bilinmeyen kaynaklardan yükleme izni isteyebilir.

## Webhook
Sunucunuzda `receive_sms.php` dosyasını HTTPS destekleyen bir adrese yükleyin. Örnek:
`https://alanadiniz.com/receive_sms.php`

Uygulamayı açıp URL alanına bu adresi girin. Gönderen ve metin alanlarını doldurup **Mesajı sunucuya gönder** düğmesine basın.

Sunucu `sms_log.jsonl` dosyasına her isteği bir satır JSON olarak yazar. Bu dosyanın web üzerinden doğrudan indirilmesini engelleyin; mümkünse web kökü dışında saklayın ve erişimi kimlik doğrulamayla koruyun.

## Notlar
- Bu, imzasız debug APK'dır; Google Play yayını için uygun release imzası ayrıca gerekir.
- Sunucuya yalnızca izinli, size ait veya paylaşmaya yetkili olduğunuz içerikleri gönderin.
- Üretimde webhook'a API anahtarı/kimlik doğrulama ekleyin; log dosyasını herkese açık bırakmayın.
