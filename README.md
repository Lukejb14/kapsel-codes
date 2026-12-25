# Cocktail Pods

Android app that prints replacement lids for the capsules of a cocktail machine. Every lid carries the matching barcode, the drink name and the glass type, in original size, ready to cut out.

> **Unofficial hobby project.** Not affiliated with, endorsed by or connected to the machine's manufacturer (Bartesian). All brand and product names belong to their owners.

<p align="center">
  <img src="docs/screenshots/all-drinks.png" width="250" alt="All drinks">
  <img src="docs/screenshots/mix-set.png" width="250" alt="Mix Set drinks">
  <img src="docs/screenshots/drink-detail.png" width="250" alt="Drink detail with the lid">
</p>

The app speaks **English and German**. It follows your phone's language, and you can switch it in the app under (i).

## Features

- **Mix Sets:** drinks made for the 12-pack ([Amazon.de](https://www.amazon.de/dp/B07QZTD3V6), [Amazon.com](https://www.amazon.com/dp/B07QZTD3V6)) and the 20-pack ([Amazon.de](https://www.amazon.de/dp/B07Z474WGS)) of cocktail mixers. If one is sold out, get the other: 11 drinks are in both
- **All drinks:** more than 80 capsule flavors to choose from
- **Favorites:** tap ☆ on a drink to keep it in your own list
- **My recipes:** set glass, spirits and water, the barcode is generated automatically
- **Print:** save a PDF or print directly, on A4 or US Letter, with an adjustable print size and a step-by-step print guide
- **Scan a lid:** point the camera at a lid. The app tells you whether the barcode is readable and which drink it is
- **Share:** send your own recipes to friends via WhatsApp, Signal or email
- Light and dark design
- Update notice: when a new version is out, the app shows it when you open it. Tapping **Update now** downloads and installs it. Nothing is downloaded or installed without that tap.

## iPhone, iPad and computer

No install needed: open **[mirkopp40.github.io/kapsel-codes](https://mirkopp40.github.io/kapsel-codes/)** in your browser. It's the same app as a web page and needs iOS 16.4 or newer.

- **Like an app:** in Safari, tap Share, then **Add to Home Screen**. It then also opens without internet.
- **Print on iPhone:** on the Print tab, tap **Print or save PDF**, then choose **Print**. Measure one lid afterwards. The round part must be 65 mm high; if it isn't, change **Adjust print size**.

## Install on Android

1. On your phone, open [**the latest release**](https://github.com/mirkopp40/kapsel-codes/releases/latest) and download `Cocktail-Pods.apk`.
2. Open the file and allow your browser to install apps.
3. If Google Play Protect asks, choose **"Send for scanning"** or **"Install anyway"** (see below why).
4. When a new version is available, a notice appears at the top of the app. Tap **Update now**.

Requires Android 10 or newer.

## Why does Play Protect warn?

The app is not on the Play Store and installs its own updates: when you tap **Update now**, it downloads the new version from this GitHub page and installs it over the old one. Google checks this kind of behavior very strictly for apps it doesn't know yet, which is why the warning appears. The app does nothing hidden, and you can check that yourself:

- **All the code is open** in this repository. The interface is in [`index.html`](app/src/main/assets/index.html), the Android part in [`MainActivity.java`](app/src/main/java/io/github/mirkopp40/poddeckel/MainActivity.java).
- **Every APK is built automatically by GitHub from this code** ([build workflow](.github/workflows/build.yml), [all runs](https://github.com/mirkopp40/kapsel-codes/actions)). Nobody uploads them by hand.
- **Build provenance:** every APK has a GitHub-signed attestation showing which commit and which build run it came from. Verify it with the [GitHub CLI](https://cli.github.com):
  ```
  gh attestation verify Cocktail-Pods.apk -R mirkopp40/kapsel-codes
  ```
- **Checksum (SHA-256)** is listed with every release, so you can look the file up on [VirusTotal](https://www.virustotal.com), for example.

## Permissions and data

| Permission | What for |
|---|---|
| Internet | only to check GitHub for a new version and download it |
| Install apps, update without asking | after you tap "Update now", to install the new version without an extra Android prompt. No other apps. |
| Notifications | the notice "Cocktail Pods has been updated", in case the phone blocks the automatic restart |
| Camera | only for "Scan a lid", and only after you allow it. Images are read on the phone and never saved or sent. |

No ads, no tracking, no account. Your recipes, selections and favorites stay on your phone.

## Feedback

Found a bug, a lid that isn't read, or a missing drink? [Open an issue](https://github.com/mirkopp40/kapsel-codes/issues/new/choose). There are short forms for both. English or German is fine.

## Made with AI

This app was built with the help of AI (Claude by Anthropic). Without AI, this app wouldn't exist. I looked for something like it and couldn't find anything. Every line of code is open here, so you can see exactly what it does.

## Build it yourself

Android project with Gradle (AGP 8.11, compileSdk 36, Java 17). A push to `main` builds the release APK and creates a GitHub release. To try the interface on a PC, open `app/src/main/assets/index.html` in a browser. Saving PDFs, direct printing and scanning work best in the app.
