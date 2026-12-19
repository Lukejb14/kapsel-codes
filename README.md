# Pod Deckel

Android-App zum Drucken von Ersatz-Deckeln für die Kapseln einer Cocktailmaschine. Jeder Deckel trägt den passenden Barcode, den Drinknamen und die Glasart, in Originalgröße zum Ausschneiden.

> **Inoffizielles Hobbyprojekt.** Nicht mit dem Hersteller der Maschine (Bartesian) verbunden und nicht von ihm unterstützt. Alle Marken- und Produktnamen gehören ihren Inhabern.

*English: Unofficial hobby app that prints replacement capsule lids (barcode, drink name, glass) as a PDF. German UI. Not affiliated with the machine's manufacturer.*

## Was die App kann

- **Mix-Set:** die passenden Drinks für das 20er Mix-Set, nach Sorte filterbar
- **Alle Drinks:** über 80 Drinks zum Auswählen
- **Eigene Rezepte:** Glas, Spirituosen und Wasser einstellen, der Barcode entsteht automatisch
- **Druck:** A4-PDF speichern oder direkt drucken, mit Testbogen für die Barcode-Breite
- **Teilen:** eigene Rezepte per WhatsApp, Signal oder Mail an Freunde schicken
- Helles und dunkles Design
- Update-Hinweis in der App: Gibt es eine neue Version, zeigt die App das beim Öffnen an. Ein Tipp auf **Jetzt aktualisieren** lädt und installiert sie.

## Installieren

1. Auf dem Handy [**die neueste Version**](https://github.com/mirkopp40/kapsel-codes/releases/latest) öffnen und `Pod-Deckel.apk` laden.
2. Die Datei öffnen und erlauben, dass der Browser Apps installieren darf.
3. Fragt Google Play Protect nach, **„Zur Prüfung senden“** oder **„Trotzdem installieren“** wählen (Erklärung unten).
4. Gibt es eine neue Version, erscheint beim Öffnen der App oben ein Hinweis. Auf **Jetzt aktualisieren** tippen. Ohne diesen Tipp wird nichts geladen oder installiert.

Ab Android 10.

## Warum warnt Play Protect?

Die App steht nicht im Play Store und installiert ihre Updates selbst: Tippst du auf **Jetzt aktualisieren**, lädt sie die neue Version von dieser GitHub-Seite und installiert sie über die alte. Dieses Verhalten prüft Google bei unbekannten Apps besonders streng, darum kommt die Warnung. Die App selbst tut nichts Verstecktes, und du kannst das hier nachprüfen:

- **Der ganze Code ist offen** in diesem Repository. Die Oberfläche steckt in [`index.html`](app/src/main/assets/index.html), der Android-Teil in [`MainActivity.java`](app/src/main/java/io/github/mirkopp40/poddeckel/MainActivity.java).
- **Jede APK baut GitHub automatisch aus diesem Code** ([Bau-Ablauf](.github/workflows/build.yml), [alle Läufe](https://github.com/mirkopp40/kapsel-codes/actions)). Niemand lädt sie von Hand hoch.
- **Herkunftsnachweis:** Jede APK trägt einen von GitHub signierten Nachweis, aus welchem Code und welchem Bau sie stammt. Prüfen mit der [GitHub CLI](https://cli.github.com):
  ```
  gh attestation verify Pod-Deckel.apk -R mirkopp40/kapsel-codes
  ```
- **Prüfsumme (SHA-256)** steht bei jedem Release. Damit lässt sich die Datei zum Beispiel bei [VirusTotal](https://www.virustotal.com) nachschlagen.

## Berechtigungen und Daten

| Berechtigung | Wofür |
|---|---|
| Internet | nur um bei GitHub nach einer neuen Version zu schauen und sie zu laden |
| Apps installieren, Updates ohne Nachfrage | um nach deinem Tipp auf „Jetzt aktualisieren“ die neue Version zu installieren, ohne dass Android zusätzlich nachfragt. Keine anderen Apps. |
| Mitteilungen | Hinweis „Pod Deckel ist aktualisiert“, falls das Handy den Neustart blockiert |

Keine Werbung, kein Tracking, kein Konto. Rezepte und Auswahl bleiben nur auf deinem Handy.

## Selbst bauen

Android-Projekt mit Gradle (AGP 8.11, compileSdk 36, Java 17). Ein Push auf `main` baut die Release-APK und legt ein GitHub-Release an. Am PC lässt sich die Oberfläche testen, indem man `app/src/main/assets/index.html` im Browser öffnet. PDF-Speichern und Direktdruck gibt es nur in der App.
