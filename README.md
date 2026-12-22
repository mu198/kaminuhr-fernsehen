# Fernsehen

Große Senderkacheln für Seniorinnen und Senioren. Gedacht für Android-Tablets und große Touchbildschirme in Pflegeheimen, passend zum [Kaminuhr Launcher](https://github.com/mu198/kaminuhr-launcher).

- Ein Tipp auf die Kachel öffnet das **offizielle Live-Angebot** des Senders: in der kostenlosen App ARD Mediathek oder ZDF, nie im Browser. Fehlt die App, führt ein Knopf zu ihrer Seite im Play Store
- Das Erste, ZDF, 3sat, arte, phoenix und die Dritten; dazu Themenkanäle des ZDF wie „Schönheit der Natur“ oder „Bergwelten“
- Knöpfe für Lauter und Leiser
- „Personal“ (mit der PIN des Tablets, falls eine Bildschirmsperre eingerichtet ist): Sender ein- und ausblenden, jeden Sender testen
- Keine Werbung, keine Datensammlung, keine einzige Android-Berechtigung

## Rechtliches

Die App spielt selbst nichts ab, enthält keine Videostream-Adressen und bettet keine fremden Player ein. Sie öffnet nur die offiziellen Apps der Sender. Sie steht in keiner Verbindung zu ARD, ZDF, arte oder anderen Sendern. Die Sendernamen dienen nur dazu, die Kacheln zu beschriften; Logos werden nicht verwendet.

## Selbst bauen

```sh
export ANDROID_SDK=~/Android/Sdk     # build-tools 36.0.0, platforms;android-36, cmdline-tools
./build.sh                           # -> out/kaminuhr-fernsehen-<version>.apk
```

Mindestens Android 7.1 (API 25). Lizenz: [MIT](LICENSE)
