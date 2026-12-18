# Pod Deckel: App aufs Handy bringen und aktuell halten

Einmal einrichten, danach reichen drei Befehle für jedes Update.

## 1. Konto und Repository auf GitHub

1. Auf github.com anmelden (oder ein Konto anlegen).
2. Oben rechts **+** und **New repository** wählen.
3. Name: `pod-deckel`. Sichtbarkeit: **Public** (nötig, damit die App neue Versionen findet und dein Handy die APK ohne Anmeldung laden kann).
4. Nichts ankreuzen (kein README, keine .gitignore, keine Lizenz). **Create repository**.

## 2. Ordner hochladen (PowerShell)

Zuerst die neue Bau-Anleitung an ihren Platz legen. Ich darf in den versteckten Ordner `.github` nicht schreiben, darum liegt sie als `build-NEU.yml` im Hauptordner:

```powershell
cd $HOME\Downloads\Bartesian-Deckel-App
Move-Item -Force build-NEU.yml .github\workflows\build.yml
```

Dann hochladen:

Ersetze `DEINNAME` durch deinen GitHub-Namen.

```powershell
git init -b main
git add .
git commit -m "Erste Version"
git remote add origin https://github.com/DEINNAME/pod-deckel.git
git push -u origin main
```

- Fragt Git nach Name und E-Mail, gib vorher einmal ein:
  `git config --global user.name "Dein Name"` und `git config --global user.email "du@example.de"`.
- Beim ersten `git push` öffnet sich ein Browserfenster zur Anmeldung bei GitHub. Dort bestätigen.

## 3. APK bauen lassen

1. Im Repository oben auf **Actions** gehen. Der Lauf „APK bauen und veröffentlichen“ startet von selbst und dauert etwa 5 Minuten.
2. Ein grüner Haken heißt fertig. Bei einem roten Kreuz auf den Lauf klicken, den Fehlertext kopieren und an Claude schicken.
3. Auf der Startseite des Repositories rechts unter **Releases** steht jetzt „Version 1.1“ mit der Datei `Pod-Deckel.apk`.

## 4. Aufs Handy installieren

1. Öffne auf dem Handy `https://github.com/DEINNAME/pod-deckel/releases/latest` (Link dir selbst per Messenger schicken).
2. Tippe auf `Pod-Deckel.apk`, damit sie heruntergeladen wird.
3. Öffne die Datei. Android fragt, ob dieser Browser Apps installieren darf. Erlaube es („Aus dieser Quelle zulassen“).
4. Meldet Play Protect eine unbekannte App, wähle **Trotzdem installieren**. Das kommt bei Apps vor, die nicht aus dem Play Store stammen.
5. Die App heißt „Pod Deckel“. Dein Freund macht dieselben Schritte mit demselben Link.

## 5. Updates

Jede Änderung (von dir oder von Claude im Ordner) bringst du so ins Netz:

```powershell
cd $HOME\Downloads\Bartesian-Deckel-App
git add .
git commit -m "Update"
git push
```

Nach etwa 5 Minuten gibt es ein neues Release. Beim nächsten Öffnen der App erscheint oben **„Neue Version ist da“**. Tippe auf **Jetzt aktualisieren**. Die App lädt das Update im Hintergrund, ein Balken zeigt den Fortschritt, und du kannst die App währenddessen weiter benutzen. Ist der Download fertig, installiert die App das Update sofort und startet neu. Die neue Version ersetzt die alte, es gibt keine zweite App und keine alte Datei, die liegen bleibt. Deine Rezepte und die Auswahl bleiben erhalten.

Beim **ersten** Update aus der App heraus fragt Android noch zweimal nach: ob „Pod Deckel“ Apps installieren darf, und ob du aktualisieren willst. Beides erlauben. Ab dem zweiten Update läuft es ab Android 12 ohne Nachfrage durch. Startet die App nach der Installation nicht von selbst (manche Handys blockieren das), erscheint die Mitteilung „Pod Deckel ist aktualisiert“. Antippen öffnet die neue Version.

## 6. Am PC testen

`app\src\main\assets\index.html` per Doppelklick im Browser öffnen. PDF-Speichern und Direktdruck gibt es nur in der App. Am PC gehst du im Reiter Druck auf „Druckansicht öffnen“ und druckst mit Strg+P.

## 7. Signatur (einmal einrichten)

Die App wird mit deinem eigenen, privaten Schlüssel signiert. Er liegt in `Dokumente\Pod-Deckel-Signatur` und gehört **nicht** ins Repository.

1. Den Ordner `Dokumente\Pod-Deckel-Signatur` zusätzlich sichern (USB-Stick, Cloud). Geht der Schlüssel verloren, lassen sich keine Updates mehr installieren, nur noch eine Neuinstallation (dabei gehen die Rezepte verloren).
2. Auf GitHub im Repository: **Settings → Secrets and variables → Actions → New repository secret**.
   - Name `SIGNING_KEY`, Wert: der ganze Inhalt von `SIGNING_KEY.txt`
   - Name `SIGNING_PASSWORD`, Wert: der Inhalt von `SIGNING_PASSWORD.txt`
3. Fertig. Fehlen die Secrets, bricht der Bau mit einer Meldung ab.

### Umzug auf den neuen Paketnamen (einmalig, ab Version 1.9)

Der Paketname der App ist seit Version 1.9 `io.github.mirkopp40.poddeckel` (vorher stand ein Markenname drin). Für Android ist das eine neue App, sie installiert sich nicht über die alte. Einmal umziehen:

1. In der **alten** App: Reiter **Eigene** → „Sichern und mit Freunden teilen“ → **Exportieren**. Der Text wird kopiert.
2. Die **neue** App installieren: in der alten App auf **Jetzt aktualisieren** tippen oder `https://github.com/mirkopp40/kapsel-codes/releases/latest` öffnen. Sie erscheint als zweite App „Pod Deckel“.
3. In der **neuen** App: Reiter **Eigene** → Text einfügen → **Importieren**.
4. Die **alte** App deinstallieren (lange auf das Icon drücken → Deinstallieren).

Die eigenen Rezepte ziehen so mit um. Die Auswahl der Drinks zum Drucken muss man neu antippen.

### Play Protect

Fragt Android beim Installieren „App scannen lassen?“, tippe auf **Scannen** bzw. **App zur Sicherheitsprüfung senden**. Das kommt bei neuen Apps außerhalb des Play Stores vor. Blockiert Play Protect die App trotzdem, kann man sie hier zur Prüfung einreichen: https://support.google.com/googleplay/android-developer/contact/protectappeals

Ab 2027 verlangt Google auch für Apps außerhalb des Play Stores eine Registrierung des Entwicklers. Für wenige Geräte gibt es dafür ein kostenloses Konto („Limited distribution“, bis 50 Geräte): https://developer.android.com/developer-verification/guides/limited-distribution. Dort trägt man den Paketnamen `io.github.mirkopp40.poddeckel` und den Fingerabdruck des neuen Schlüssels ein.

## Hinweise

- Das Repository ist öffentlich. Wer den Link kennt, kann die App laden. Alle Rechte an Namen und Marken der Maschine und ihrer Hersteller liegen bei den Herstellern. Die App ist nicht mit ihnen verbunden.
- Wer das Repository nicht öffentlich haben will: Dann auf „Private“ stellen. Die automatische Update-Meldung und der Download am Handy funktionieren dann nicht mehr. Du verteilst die APK von Hand.
