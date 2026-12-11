# Store listing – German (de-DE)

Limits: app name ≤ 30, short description ≤ 80, full description ≤ 4000 characters. Plain text; Play ignores Markdown. Describes phase 1 only. Translated from `en-US.md` on 2026-11-06 with the German terms of guiDesign D-79 and the app's gender star (*Leiter\*in*, *Sänger\*innen*); like the app's German texts it is checked by the German reviewer (the owner's decision 2026-11-06). F-Droid reads a copy in `fastlane/metadata/android/de-DE/`: edit here, then run `bash scripts/store-metadata.sh`; each release note is headed `### <versionName> (<versionCode>)`.

## App name (≤ 30)

Zangbundel

## Short description (≤ 80)

Gemeinsam am Lagerfeuer singen. Liedtexte über Bluetooth, ohne Internet.

## Full description (≤ 4000)

Zangbundel (niederländisch für „Liederbuch“) ist die Liederbuch-App für das Lagerfeuer, zum Beispiel bei Pfadfinderlagern.

Ein Telefon gehört der Leitung. Die*der Leiter*in startet ein Lagerfeuer und wählt die Lieder; die App schickt die Liedtexte über Bluetooth an jedes Telefon rund ums Feuer, im selben Moment und ohne Internet, WLAN oder Hotspot. Alle sehen dieselben Worte, wenn das Lied beginnt.

So funktioniert es
• Die*der Leiter*in startet ein Lagerfeuer und zeigt einen QR-Code, oder die Sänger*innen wählen das Lagerfeuer aus einer Liste.
• Die Sänger*innen scannen den Code und machen mit. Kein Konto, keine Anmeldung.
• Die*der Leiter*in wählt ein Lied; der Liedtext erscheint auf allen Telefonen.
• Sänger*innen scrollen Zeile für Zeile mit, groß und deutlich: schwarz auf weiß am Tag, weiß auf schwarz in der Nacht; oder sie lassen die Leitung scrollen.
• Die*der Leiter*in sieht, wie viele Sänger*innen mitmachen und ob die Verbindung gut ist.
• Alle können jederzeit gehen. Die*der Leiter*in beendet das Lagerfeuer; die Liedtexte verschwinden wieder von den Telefonen, und die Liste der gesungenen Lieder bleibt als Erinnerung.

Liederbibliotheken
Die App enthält selbst keine Liedtexte. Die Lieder kommen aus Bibliotheken, die eine Gruppe oder ein Verband pflegt, mit ihren Lizenzangaben. Eine Bibliothek lädst du herunter, wenn du Internet hast, zum Beispiel zu Hause vor dem Lager; danach ist kein Internet mehr nötig. Sänger*innen ohne die Bibliothek bekommen die Texte von der Leitung über Bluetooth.

Datenschutz
Zangbundel erhebt nichts und schickt nichts an den Entwickler. Kein Konto, keine Werbung, keine Analyse. Dein Anzeigename wird verschlüsselt an das Telefon der Leitung geschickt; Liedtexte werden unverschlüsselt gesendet, weil sie nichts Persönliches enthalten. Alles, was du während eines Lagerfeuers bekommst, wird gelöscht, wenn es endet.

Berechtigungen
• Bluetooth: um Lagerfeuer zu finden und mitzumachen, und um als Leiter*in zu senden.
• Unter Android 11 und älter verlangt Android die Standortberechtigung, um nach Bluetooth-Geräten zu suchen. Zangbundel liest nie deinen Standort.
• Internet: nur um Liederbibliotheken und Setlists herunterzuladen, wenn du es bestätigst, oder, wenn du es einschaltest, um im WLAN nach einer neuen Version einer Bibliothek zu suchen; und wenn du unter „Über“ auf „Nach einer neuen Version suchen“ tippst, um GitHub nach der neuesten Version der App zu fragen.
• Benachrichtigungen: nur die Leitung wird gefragt, für eine Benachrichtigung, solange das Lagerfeuer läuft.

Die App lässt sich auch ohne Internet weitergeben: ein Android-Telefon in der Nähe bekommt sie über Quick Share oder Bluetooth.

Sprachen: Niederländisch, Englisch und Deutsch; Liederbibliotheken können in jeder Sprache sein.

Zangbundel ist Open Source: https://github.com/pe1mew/Zangbundel

## Release notes (≤ 500)

### 0.7.0 (2026121101)

Der Name eines Lagerfeuers hat jetzt höchstens 15 Buchstaben, damit die Sänger*innen den ganzen Namen sehen. Die meisten Bildschirme haben jetzt eine Zurück-Taste ‹, und in den Erklärungen sind die Namen von Tasten fett. Ohne Lieder steht unter Lagerfeuer leiten, warum du noch nicht starten kannst. Nach dem Ende sagt die Benachrichtigung, dass das Lagerfeuer vorbei ist. Über sagt, dass die App ohne Gewährleistung kommt.

### 0.6.0 (2026120701)

Das Schloss neben einem Lagerfeuer, das nach einem Code fragt, ist jetzt in der eigenen Farbe der App gezeichnet, sodass es auf jedem Telefon gleich aussieht.

### 0.5.9 (2026120502)

In der Android-App ändert sich nichts. Diese Version gibt der Android- und der iPhone-App dieselbe Versionsnummer.

### 0.5.8 (2026120501)

Die Zeile über den Liedtexten, mit dem Namen des Lagerfeuers, den zwei Wörtern und der Verbindung, steht jetzt in der Mitte. Die Datenschutzerklärung sagt jetzt klar, was die App schon tat: Die Liedtexte bleiben lesbar, nachdem die*der Leiter*in ein Lagerfeuer beendet hat, bis du es verlässt.

### 0.5.7 (2026120401)

Eine klarere Meldung, wenn ein Lagerfeuer nicht starten kann. Auf manchen Telefonen wird das Bluetooth-Senden schon von einer anderen App oder vom Telefon selbst genutzt; die App sagt das jetzt in einfachen Worten, mit dem, was du tun kannst: später noch einmal versuchen oder das Lagerfeuer auf einem anderen Telefon starten. Teilnehmen kann so ein Telefon weiterhin. Die Meldung erscheint in einem Fenster, damit deine Auswahl sichtbar bleibt.

### 0.5.6 (2026120301)

Drei Verbesserungen. Schaltet die*der Leiter*in Bluetooth aus und wieder ein, sendet das Lagerfeuer jetzt von selbst wieder. Ein beendetes Lagerfeuer verschwindet innerhalb einer Sekunde aus der Liste der Lagerfeuer. Und ein Lagerfeuer endet für die Sänger*innen nur noch durch die signierte Nachricht der Leitung, nicht mehr durch ein unsigniertes Signal, das jemand anderes nachahmen könnte.

### 0.5.5 (2026120101)

Verbesserungen für Sänger*innen. Nach einem falsch eingetippten Teilnahmecode wurde der richtige Code manchmal nicht gesendet, oder die Seite blieb bis zum nächsten Lied leer; beides ist behoben. Wird Bluetooth während eines Lagerfeuers aus- und wieder eingeschaltet, findet die App das Lagerfeuer jetzt von selbst wieder. Ein Telefon, das die*den Leiter*in nicht erreicht, versucht es nach einer Weile auch seltener. (Inhalt von 0.5.4; diese Version hat die Tester*innen nicht erreicht.)

### 0.5.4 (2026113001)

Verbesserungen für Sänger*innen. Nach einem falsch eingetippten Teilnahmecode wurde der richtige Code manchmal nicht gesendet, oder die Seite blieb bis zum nächsten Lied leer; beides ist behoben. Wird Bluetooth während eines Lagerfeuers aus- und wieder eingeschaltet, findet die App das Lagerfeuer jetzt von selbst wieder. Ein Telefon, das die*den Leiter*in nicht erreicht, versucht es nach einer Weile auch seltener.

### 0.5.3 (2026112901)

Behoben: Ein Lagerfeuer, das innerhalb einer Minute nach dem vorigen gestartet wurde, verlor seine Bluetooth-Übertragung, sodass Sänger*innen keine Lieder sahen und nicht teilnehmen konnten. Das neue Lagerfeuer funktioniert jetzt weiter. Unter der Haube wurde der Kern der App umgebaut, damit auch eine iPhone-App ihn nutzen kann; du solltest keinen Unterschied merken. Funktioniert etwas anders als in 0.5.2, sag uns Bescheid.

### 0.5.2 (2026112801)

Behoben: Wer einen falschen Teilnahmecode eingab, sah die Liedtexte trotzdem. Jetzt erscheint erst etwas, wenn die Leitung den Code angenommen hat. Verbessert: Wenn du ein Lagerfeuer verlässt, erfährt das Telefon der Leitung das öfter, sodass die Zahl der Sänger*innen öfter stimmt. Auf manchen Telefonen ging diese Nachricht manchmal verloren.

### 0.5.1 (2026111201)

Behoben: Ein Lied, das seinen Refrain innerhalb seines eigenen Refrains wiederholt, konnte den Speicher des Telefons füllen und die App schließen, beim Hinzufügen einer Bibliothek oder wenn die Leitung dieses Lied an einem Lagerfeuer schickte. Ein solches Lied wird jetzt übersprungen; beim Hinzufügen einer Bibliothek sagt die App, warum. Alle anderen Lieder bleiben, wie sie waren. Auch eine beschädigte Bibliotheksdatei schließt die App nicht mehr; sie wird abgelehnt.

### 0.5.0 (2026111101)

Neu: Die Schlagwörter im Liederbuch zeigen die Namen, die eine Bibliothek ihnen gibt, in deiner Sprache, etwa „Lagerfeuer“ statt „kampvuur“. Bibliotheken aus dem Bibliotheksmanager werden nach denselben Regeln geprüft wie im Manager, sodass App und Manager sich einig sind, was an einer Bibliothek falsch ist.

### 0.4.0 (2026110601)

Neu: Bibliotheken aus dem Bibliotheksmanager, die signiert sein können. Die Liste zeigt, von wem eine Bibliothek signiert ist, oder dass sie nicht signiert ist. Eine Bibliothek in WhatsApp bekommen oder heruntergeladen? Wähle Teilen → Zangbundel. Unter „Über“ kannst du jetzt nach einer neuen Version der App suchen. In den Einstellungen schließt ein Häkchen die Eingabe deines Namens ab.

### 0.3.0 (2026110301)

Neu: Zangbundel spricht Deutsch. Wähle Deutsch unter Einstellungen → Sprache, oder lass die App der Sprache des Telefons folgen. Klarere Worte: Der Knopf der Leitung auf dem Startbildschirm heißt jetzt „Lagerfeuer leiten“, und das Namensfeld in den Einstellungen heißt „Dein Name“.
