# Store listing

Draft text for Google Play and the App Store. The app's name is MonoWater (chosen 2026-12-04; "Mono" is the family prefix for later apps). The store title adds a descriptor; the name under the icon is `MonoWater`. Character limits are the stores' own.

## English

- **Name** (30): Mono: Water Tracker
- **Short description / subtitle** (Play 80, App Store 30): One tap to log a glass of water.
  - App Store subtitle: One-tap water log
- **Keywords** (App Store, 100): water,hydration,drink,tracker,reminder,glass,bottle,daily,habit,log

**Full description**

MonoWater is a water log with one control.

Tap to add a glass. Swipe to change the amount. Hold to pour.

The bottle on screen starts each day out of focus and sharpens as you drink. At two litres it is clear. That is the whole chart.

- One tap logs a glass, from a cold start, with nothing in the way
- Undo right after any entry
- A day counter for the days you logged
- One gentle reminder a day at the time you usually start, and it backs off if you ignore it
- Light and dark themes that follow your phone
- English and Turkish

No account. No ads. Your entries stay on your phone.

## Türkçe

- **Ad** (30): Mono: Su Takibi
- **Kısa açıklama** (80): Tek dokunuşla bir bardak su kaydet.
  - App Store alt başlığı: Tek dokunuşla su kaydı
- **Anahtar kelimeler** (100): su,su takibi,su içme,hatırlatıcı,bardak,şişe,günlük,alışkanlık,sağlık

**Tam açıklama**

MonoWater, tek kontrolü olan bir su günlüğü.

Eklemek için dokun. Miktarı değiştirmek için kaydır. Doldurmak için basılı tut.

Ekrandaki şişe her güne bulanık başlar ve sen su içtikçe netleşir. İki litrede berraktır. Bütün grafik bu.

- Tek dokunuş bir bardak kaydeder; uygulama açılır açılmaz, araya hiçbir şey girmeden
- Her kayıttan hemen sonra geri al
- Kayıt yaptığın günleri sayan bir sayaç
- Günde tek ve nazik bir hatırlatma, genelde başladığın saatte; yok sayarsan seyrekleşir
- Telefonunu izleyen açık ve koyu tema
- Türkçe ve İngilizce

Hesap yok. Reklam yok. Kayıtların telefonunda kalır.

## App Store screenshots

- Per language in `appstore/screenshots/en-GB` and `appstore/screenshots/tr-TR`, in the same order as on Play: light with the scale, light blurred, dark with the scale, dark blurred. Taken on simulators from a Release build of 0.1.1 after five 250 ml glasses, status bar overridden to 9:41 with full signal and battery.
- `iphone-6.9/`: 1320 × 2868, iPhone 6.9-inch slot, portrait.
- `ipad-13/`: 2752 × 2064, iPad 13-inch slot, landscape. Portrait leaves a large empty band between the bottle and the orb, so landscape was used. The simulator ran with Full Screen Apps (no window resize grip). The iPad status bar shows the date in English on the Turkish shots too.
- Uploaded to App Store Connect on 2026-12-06 (app "Mono: Water Tracker", bundle ID `com.bksd.mono.water`, SKU `monowater`, iOS 1.0, en-GB primary plus Turkish) for both languages: the iPhone 6.9-inch set in the large-display slot, the iPad set in the iPad 13-inch slot, and copies scaled to 1206 × 2622 in the required iPhone 6.3-inch (medium display) slot. The scaled copies are not kept in the repo.

## Play graphics

- Icon: `play/icon-512.png`, scaled from the iOS 1024 px icon.
- Feature graphic: `play/feature-graphic-en-GB.png` and `play/feature-graphic-tr-TR.png`, 1024 × 500, no alpha. Made by `play/make_feature_graphic.py` (bottle from `docs/app-icon/make_icon.py`, Outfit font embedded), rendered with `qlmanage` on a 1024 square and cropped with `sips -c 500 1024`.
- Phone screenshots, 1080 × 1920, per language in `play/screenshots/en-GB` and `play/screenshots/tr-TR`: light with the scale, light blurred, dark with the scale, dark blurred. Taken on the Medium_Phone emulator (debug build, display resized to 9:16, status bar in demo mode) after five 250 ml glasses.
- Tablet and foldable screenshots in the same folders, taken the same way with the display resized: `tablet7-*` 1080 × 1920 at 288 dpi (600 dp wide), `tablet10-*` 2560 × 1440 at 320 dpi, `fold-1` unfolded 1:1 (1800 × 1800), `fold-2` unfolded 4:3 (2400 × 1800), `fold-3` outer screen 10:16 (1080 × 1728), `fold-4` unfolded 1:1 dark. The tablet and foldable status-bar clock was not set by demo mode.
- Uploaded to the Play listing draft on 2026-12-05 for en-GB and tr-TR: icon, phone, 7-inch, 10-inch and foldable slots.

## Play store settings and app content

Saved in Play Console on 2026-12-05, not yet sent for review:

- Category Health & fitness, tag Health & fitness.
- Contact email: the publisher Gmail from the privacy policy; website: the privacy policy site; no phone.
- Health apps: Nutrition and weight management. Target audience: 13–15, 16–17, 18+.
- Data safety: collects or shares no data.
- Content rating (IARC, all other app types, every answer No): ESRB Everyone, PEGI 3, USK all ages, ClassInd all ages.

## App Store Connect settings

Saved in App Store Connect on 2026-12-06 for iOS 1.0 and submitted for review the same day with build 0.1.1 (1):

- App Information: subtitle "One-tap water log" / "Tek dokunuşla su kaydı", Turkish name "Mono: Su Takibi"; category Health & Fitness; content rights: no third-party content; age rating 4+ (every questionnaire answer No or None, including Health or Wellness Topics, since the app gives no advice).
- Version page, both languages: description and keywords from this file; support URL the privacy policy site (`/tr/` for Turkish); copyright "2026 bksd"; no sign-in required; App Review notes explain the controls and that data stays on the device. Release: automatically after approval (Apple's default).
- App Privacy: privacy policy URL per language; Data Not Collected; published.
- Pricing: free (USD base); available in 174 countries or regions: all except China mainland, removed because it needs an ICP filing, a security assessment and an AIGC declaration.
- App Review contact filled in by the publisher (Apple requires a phone number with the country code).
- App Compliance: EU Digital Services Act non-trader; regulated medical device declared by the publisher.
- Build: 0.1.1 (1), archived and uploaded from Xcode by the publisher, team 453KQ39ZDL, `ITSAppUsesNonExemptEncryption` NO.
