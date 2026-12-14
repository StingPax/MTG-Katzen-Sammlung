# Android APK

Die Android-App bündelt die Web-App aus dem Repository. Sie nutzt einen lokalen WebView-Origin, Android-Dateiauswahl für JSON-Import und -Export sowie die vorhandene lokale Datenbank. Internet ist für Scryfall-Abfragen erforderlich, nicht für das Starten der App oder das Bearbeiten bereits geladener Karten. Der Browserbestand kann per JSON-Backup importiert werden.

Build: JDK 17, Android SDK 35, Gradle 8.9; im android-Ordner gradle :app:assembleDebug ausführen. Die Debug-APK ist zum Testen und privaten Sideloading geeignet. Für dauerhafte Updates einen privaten stabilen Signaturschlüssel verwenden. Ein Debug-Schlüssel von flüchtigen CI-Runnern kann sich zwischen Builds ändern; dann sind Updates ohne vorherigen Export/Neuinstallation nicht möglich.
