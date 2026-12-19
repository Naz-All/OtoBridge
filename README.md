<p align="center">
  <img src="docs/logo.svg" alt="OtoBridge" width="420" />
</p>

<p align="center">
  <b>Android Auto on car screens that only have CarbitLink or QDLink.</b><br />
  Free and open source. By cable or over your phone's hotspot.
</p>

<p align="center">English · <a href="README.id.md">Bahasa Indonesia</a></p>

Many head units only offer CarbitLink (also called EasyConnection) or QDLink phone mirroring. OtoBridge runs on your phone, starts a local Android Auto session and sends it to the car. Touches on the car screen go back to Android Auto.

<p align="center">
  <img src="docs/screenshots/home.png" alt="OtoBridge home screen" height="420" />
</p>

## Status

OtoBridge 2.0.0 has not been tested in a car yet. Its unit tests pass, and the app finds the phone's hotspot on a real phone. The first APK will be published after a test drive. Until then, [build it yourself](#building).

## Will it work in my car?

These results were reported for AA Bridge, the app OtoBridge is based on:

- **Tested by its author:** 2026 Geely Emgrand, with CarbitLink over cable and wireless, and with QDLink over cable.
- **Reported by owners:** Geely Atlas Pro 2023 (CarbitLink, cable), Livan X3 Pro (CarbitLink), Chery Tiggo 8 (QDLink), BAIC BJ30 and Changan CS35 Plus.

Other cars with CarbitLink, EasyConnection or a "phone link" app may work too. If you try one, open an [issue](../../issues) with the car model and year, the name of the phone-link app on the car screen, cable or hotspot, and whether it worked.

## What you need

- An Android 10 or newer phone with Android Auto
- A car whose screen has CarbitLink, EasyConnection or QDLink
- A USB data cable, or your phone's hotspot

## Setup

The app walks you through this the first time:

1. Allow notifications, location and the microphone.
2. Turn on Android Auto developer mode: open Android Auto settings and tap Version 10 times.
3. Start Android Auto's server: tap ⋮, then Start head unit server.
4. Connect to your car:
   - **Cable:** plug the phone into the car's own USB port, then choose OtoBridge and Always.
   - **Hotspot:** turn on the phone's hotspot, join it from the car, and keep the car screen on the phone-link page. Then tap Connect without a cable.

If you have AA Bridge installed, uninstall it first. Both apps answer the same car connection.

## If something goes wrong

- **"Android Auto needs a tap":** Android Auto's server stops when the phone restarts. Tap the notification, then ⋮ and Start head unit server.
- **Stuck on "Starting…":** go to Settings → Apps → Android Auto → Force stop, then start the server again.
- **"Charging only":** the cable or the USB port carries no data. Try a data cable in the car's own USB port.
- **The QDLink app opens instead:** go to Settings → Apps → QDLink → Open by default, clear it, then plug in again and choose OtoBridge.

## Known limits

- Android Auto's developer mode is not an official feature, so an Android Auto update can break it.
- QDLink cars work over cable only.
- The car-screen keyboard follows the phone's GPS speed, since CarbitLink does not report the car's speed. It stays locked without a GPS fix, for example in a tunnel or an underground car park.

## Building

Needs JDK 17 and the Android SDK.

```bash
./gradlew assembleDebug
```

Release builds are signed only when `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword) is in the project root. It is gitignored.

## Credits

OtoBridge is a modified version of other people's work, and their commits are kept in this repository's history:

- [AA Bridge](https://github.com/alimorgaan/AA-Bridge) by Ali Morgan (alimorgaan), the app this one was forked from
- [CarAALink](https://github.com/JObersi10/CarAALink) by JObersi10, which AA Bridge is based on
- [aasdk](https://github.com/opencardev/aasdk), the source of the Android Auto head unit certificate, see [PROVENANCE.md](app/src/main/assets/aa/PROVENANCE.md)

Changes since AA Bridge 1.3.0, made by Naz-All in December 2026:

- Connecting over the phone's hotspot, ported from the AA Bridge 1.4.5 APK
- Reassembly of interleaved video fragments, which caused overlapping map pictures
- Detection of cables and ports that only charge
- New name, app ID and update source; donation prompts removed
- Android Auto's keyboard on the car screen while the car is stopped, judged from the phone's GPS
- A new logo, a warm light and dark theme, and the app translated into Indonesian

## License

GPL-3.0, see [LICENSE](LICENSE). It comes with no warranty.

Android Auto is a trademark of Google LLC. OtoBridge is not affiliated with Google or the makers of CarbitLink or QDLink.
