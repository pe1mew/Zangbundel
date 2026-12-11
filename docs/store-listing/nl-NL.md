# Store listing – Nederlands (nl-NL, default language)

Limits: app name ≤ 30, short description ≤ 80, full description ≤ 4000 characters. Plain text; Play ignores Markdown. Describes phase 1 only (nothing about karaoke or chords until they ship). F-Droid reads a copy in `fastlane/metadata/android/nl-NL/`: edit here, then run `bash scripts/store-metadata.sh`; each release note is headed `### <versionName> (<versionCode>)`.

## App name (≤ 30)

Zangbundel

## Short description (≤ 80)

Samen zingen rond het kampvuur: liedteksten via Bluetooth, zonder internet.

## Full description (≤ 4000)

Zangbundel is de liedbundel-app voor rond het kampvuur, bijvoorbeeld bij scouting.

Eén telefoon is de leider. De leider start een kampvuur en kiest de liederen; de app stuurt de liedtekst via Bluetooth naar alle telefoons rond het vuur, tegelijk en zonder internet, wifi of hotspot. Iedereen ziet dezelfde tekst op het moment dat het lied begint.

Zo werkt het
• De leider start een kampvuur en laat een QR-code zien, of zangers kiezen het kampvuur uit de lijst.
• Zangers scannen de code en doen mee. Geen account, geen registratie.
• De leider kiest een lied; de tekst verschijnt bij iedereen.
• Zangers scrollen regel voor regel mee, groot en duidelijk, overdag zwart op wit en 's avonds wit op zwart; wie wil, laat de leider het scrollen doen.
• De leider ziet hoeveel zangers er meedoen en of de verbinding goed is.
• Wie wil, stapt uit. De leider sluit het kampvuur af; de liedteksten verdwijnen weer van de telefoons en de lijst met gezongen titels blijft als herinnering.

Liedbundels
De app bevat zelf geen liedteksten. Liederen komen uit bundels die een groep of vereniging beheert, met de bijbehorende licentie-informatie. Bundels download je als je internet hebt, bijvoorbeeld thuis voor het kamp; daarna heb je geen internet meer nodig. Wie de bundel niet heeft, krijgt de tekst van de leider via Bluetooth.

Privacy
Zangbundel verzamelt niets en stuurt niets naar de maker van de app. Geen account, geen advertenties, geen analytics. Je weergavenaam wordt versleuteld naar de telefoon van de leider gestuurd; liedteksten worden onversleuteld uitgezonden omdat ze niets persoonlijks bevatten. Alles wat je tijdens een kampvuur ontvangt wordt verwijderd als het kampvuur eindigt.

Machtigingen
• Bluetooth: om kampvuren te vinden, eraan deel te nemen en als leider uit te zenden.
• Op Android 11 en ouder vraagt Android de locatiemachtiging om naar Bluetooth-apparaten te kunnen zoeken. Zangbundel leest je locatie nooit.
• Internet: alleen om liedbundels en setlists te downloaden als je dat bevestigt, of, als je dat aanzet, om via wifi te controleren op een nieuwe versie van een bundel; en als je in Over op "Zoeken naar een nieuwe versie" tikt, om GitHub naar de nieuwste versie van de app te vragen.
• Meldingen: alleen de leider krijgt de vraag, voor een melding zolang het kampvuur loopt.

De app doorgeven kan ook zonder internet: een Android-telefoon in de buurt krijgt hem via Quick Share of Bluetooth.

Talen: Nederlands, Engels en Duits; liedbundels kunnen in elke taal zijn.

Zangbundel is open source: https://github.com/pe1mew/Zangbundel

## Release notes (≤ 500)

### 0.7.0 (2026121101)

De naam van een kampvuur is nu hoogstens 15 letters, zodat zangers de hele naam zien. De meeste schermen hebben nu een terugknop ‹, en in de uitleg staan namen van knoppen vet. Zonder liederen staat onder Kampvuur leiden waarom je nog niet kunt starten. Na het beëindigen zegt de melding dat het kampvuur voorbij is. Over zegt dat de app zonder garantie komt.

### 0.6.0 (2026120701)

Het slotje naast een kampvuur dat om een code vraagt, is nu getekend in de eigen kleur van de app, zodat het er op elke telefoon hetzelfde uitziet.

### 0.5.9 (2026120502)

Er verandert niets in de Android-app. Deze versie geeft de Android- en de iPhone-app hetzelfde versienummer.

### 0.5.8 (2026120501)

De regel boven de liedteksten, met de naam van het kampvuur, de twee woorden en de verbinding, staat nu in het midden. Het privacybeleid zegt nu duidelijk wat de app al deed: de liedteksten blijven leesbaar nadat de leider een kampvuur heeft beëindigd, tot je het verlaat.

### 0.5.7 (2026120401)

Een duidelijker melding als een kampvuur niet kan starten. Op sommige telefoons is de Bluetooth-uitzending al in gebruik door een andere app of door de telefoon zelf; de app zegt dat nu in gewone woorden, met wat je kunt doen: later opnieuw proberen of het kampvuur op een andere telefoon starten. Meezingen kan op zo'n telefoon wel. De melding staat in een venster, zodat je keuzes zichtbaar blijven.

### 0.5.6 (2026120301)

Drie verbeteringen. Zet de leider Bluetooth uit en weer aan, dan zendt het kampvuur nu vanzelf weer uit. Een kampvuur dat is afgelopen, verdwijnt binnen een seconde uit de lijst met kampvuren. En een kampvuur eindigt bij de zangers alleen nog door het ondertekende bericht van de leider, niet meer door een signaal zonder ondertekening dat iemand anders zou kunnen nadoen.

### 0.5.5 (2026120101)

Verbeteringen voor zangers. Na een verkeerd getypte deelnamecode werd de goede code soms niet verstuurd, of bleef de pagina leeg tot het volgende lied; allebei opgelost. Zet je Bluetooth tijdens een kampvuur uit en weer aan, dan vindt de app het kampvuur nu vanzelf terug. Een telefoon van een zanger die de leider niet kan bereiken, probeert het na een tijdje ook minder vaak. (Dit zat in 0.5.4; die versie heeft de testers niet bereikt.)

### 0.5.4 (2026113001)

Verbeteringen voor zangers. Na een verkeerd getypte deelnamecode werd de goede code soms niet verstuurd, of bleef de pagina leeg tot het volgende lied; allebei opgelost. Zet je Bluetooth tijdens een kampvuur uit en weer aan, dan vindt de app het kampvuur nu vanzelf terug. Een telefoon van een zanger die de leider niet kan bereiken, probeert het na een tijdje ook minder vaak.

### 0.5.3 (2026112901)

Opgelost: een kampvuur dat binnen een minuut na het vorige werd gestart, verloor zijn Bluetooth-uitzending, zodat zangers geen liederen zagen en niet konden meedoen. Het nieuwe kampvuur blijft nu werken. Onder de motorkap is de kern van de app omgebouwd, zodat ook een iPhone-app hem kan gebruiken; je zou geen verschil moeten merken. Werkt iets anders dan in 0.5.2, laat het ons weten.

### 0.5.2 (2026112801)

Opgelost: wie een verkeerde deelnamecode intikte, zag de liedteksten toch. Nu verschijnt er pas iets als de leider de code heeft aangenomen. Verbeterd: als je een kampvuur verlaat, hoort de telefoon van de leider dat vaker, zodat het aantal zangers vaker klopt. Op sommige telefoons ging dat bericht soms verloren.

### 0.5.1 (2026111201)

Opgelost: een lied dat zijn refrein binnen zijn eigen refrein herhaalt, kon het geheugen van de telefoon vullen en de app laten sluiten, bij het toevoegen van een bibliotheek of als de leider dat lied bij een kampvuur stuurde. Zo'n lied wordt nu overgeslagen; bij het toevoegen van een bibliotheek zegt de app waarom. Alle andere liederen blijven zoals ze waren. Ook een beschadigd bibliotheekbestand laat de app niet meer sluiten; het wordt geweigerd.

### 0.5.0 (2026111101)

Nieuw: de labels in de Zangbundel tonen de namen die een bibliotheek ze geeft, in jouw taal, zoals Kampvuur in plaats van kampvuur. Bibliotheken uit de bibliotheekmanager worden gecontroleerd met dezelfde regels als in de manager, zodat de app en de manager het eens zijn over wat er mis is met een bibliotheek.

### 0.4.0 (2026110601)

Nieuw: bibliotheken uit de bibliotheekmanager, die ondertekend kunnen zijn. De lijst laat zien wie een bibliotheek ondertekende, of dat hij niet ondertekend is. Kreeg je een bibliotheek in WhatsApp, of download je er een? Kies Delen → Zangbundel. In Over kun je nu zoeken naar een nieuwe versie van de app. In Instellingen sluit een vinkje het invullen van je naam af.

### 0.3.0 (2026110301)

Nieuw: Zangbundel spreekt Duits. Kies Deutsch onder Instellingen → Taal, of laat de app de telefoon volgen. Duidelijkere woorden: de knop voor de leider op het startscherm heet nu Kampvuur leiden, en het naamveld in Instellingen heet Je naam.

### 0.2.0 (2026102801)

Nieuw: kies de taal van de app onder Instellingen → Taal, of laat hem de telefoon volgen. De twee woorden van een kampvuur staan in de taal van je telefoon. In de zangbundel veeg je naar het volgende of vorige lied, of gebruik je de ronde knoppen onderaan; de middelste toont de liedinfo. Instellingen is overzichtelijker.

### 0.1.1 (2026102701)

Verbeterd: na het beëindigen van een kampvuur vindt het startscherm weer andere kampvuren. Nieuw: tik op de twee woorden van een kampvuur om te lezen wat ze betekenen. Over heeft een link naar de broncode en een knop naar de handleiding. De QR-code van de leider opent de app nu direct vanuit de camera.

### 0.1.0 (2026102201)

Eerste versie: kampvuur starten of meedoen via QR-code, liedteksten via Bluetooth, dag- en nachtweergave, liedbundels importeren, de app doorgeven zonder internet.
