<!-- SPDX-License-Identifier: Apache-2.0 -->
# The declaration to ANSSI (France)

**Status (2026-12-08): not filed.** A draft for the owner, who files it; it is a legal step and the owner's. The iPhone app is left out of France on the App Store until it is done (`docs/IOS-RUNBOOK.md` Step 4, `memory/todo.md`).

## What the decree says, for this app

Read on 2026-12-08 from Légifrance, decree no. 2007-663 of 2 May 2007 as in force on that day (last amended in 2019, that change in force from 1 January 2020; the owner saved the page as PDF, not kept in the repository). It applies articles 30, 31 and 36 of law no. 2004-575 (LCEN). **This is a reading of the decree alone:** the law itself and the orders (*arrêtés*) that set the dossier's content were not read. It is not legal advice; confirm with ANSSI before relying on it.

- **Art. 3, 1°:** supplying a means of cryptology in France, or transferring one into France from another EU member state, needs a **prior declaration** when the means does *not only* provide authentication or integrity, unless Annexe 1 exempts it.
- **The app is not only authentication.** The Join and the Leave are sealed to the leader for confidentiality (X25519 and XSalsa20-Poly1305, libsodium's sealed box, ble-protocol 8.4), besides Ed25519 signatures. So art. 3, 1° appears to apply.
- **No Annexe 1 category appears to fit** (all 15 read one by one). Its 15 categories are smart cards, broadcast receivers, banking equipment, mobile and cordless phones whose only encryption is the network's, copy protection, media players, equipment carried by a person for their own use (8), base stations, **radio equipment whose only cryptography is that of IEEE 802.15.1, 802.15.3, 802.15.4 or 802.11a/b/g (10)** (10 is for equipment, not an application; its list may not even include Bluetooth Low Energy; and the app adds its own cryptography on top of the radio's), system administration, import by a person for their own use or for development (12), weak algorithms (13, for transfer out of France and export only), ultra-wideband codes, and services for categories 1 to 5. Category 12 covers a French user's own import, not the supplier's supply.
- **Art. 4:** the dossier reaches ANSSI **at least one month before** the supply; ANSSI returns a receipt with the dossier's registration number. The dossier has a technical part and an administrative part; its form is set by an order (*arrêté*) of the Prime Minister. The decree still says registered post or deposit; today ANSSI takes it through the online procedure below.
- **Art. 5:** an incomplete dossier gets a letter asking for the rest, and the month runs again from its arrival. Within that month ANSSI may instead write that the means falls under the authorisation regime (chapter III), with its own procedure. **After one month without an answer the declarant may go ahead.** ANSSI may send an attestation that the declaration was made before the month is over.
- **Art. 6:** the supplier's declaration also covers the intermediaries who distribute the means; in the owner's reading these are Apple, Google Play and F-Droid. Apple still asks for its own documentation step (below).
- **Art. 7:** within a year ANSSI may ask for the technical characteristics and the **source code** (within two months) and two copies of the means (for at most six months). The code is public under Apache 2.0.
- **Annexe 2** (the conditions for *grand public* means, its category 3) is about transfer out of France and export from France. It does not apply to supply in France.

**Both apps.** The decree makes no difference between platforms. The Android app (Play, F-Droid, the GitHub APK) seals and opens the same payloads with the same library (lazysodium, architecture A-09), and it is available in France today (not checked store by store). The same reasoning applies to it. The choices are to name both apps in one declaration, or to leave France out for Android as well; that is the owner's decision, with ANSSI or someone who knows French law if unsure.

## Steps (the owner's)

1. **Read ANSSI's current procedure.** It is the online form *Déclaration relative à un moyen de cryptologie* on demarche.numerique.gouv.fr. Sign in with FranceConnect or an account. The form is reported to take about 28 minutes. Its notice, `260331_Notice_V3.pdf`, was not read for this draft.
2. **The administrative part.** The form asks for a document presenting the declarant, an extract from the trade register less than three months old (*K-bis*) or a foreign equivalent, a commercial brochure, a technical brochure, and a user manual or administration guide if there is one. A private developer has no K-bis; what ANSSI accepts instead is the owner's question to ANSSI. The KvK extract applies if PE1MEW is registered. Candidates for the brochures: the store listing (`docs/store-listing/app-store.md`), the wiki's Manual, and the draft below.
3. **The technical part:** the draft below, completed from the form's own fields.
4. **Keep ANSSI's receipt and any attestation.** The registration number is on the receipt.
5. **One month after a complete dossier** (or on the attestation), upload the receipt or attestation in App Store Connect: App Information → *App Encryption Documentation*. Apple returns a code.
6. **The next iPhone build:** `ITSAppUsesNonExemptEncryption` true and `ITSEncryptionExportComplianceCode` set to Apple's code in `ios/Info.plist`. Export compliance is then answered from the plist rather than per build (G-19).
7. **Tick France** in Pricing and Availability. Record each step in `docs/IOS-RUNBOOK.md`, then remove the entry from `memory/todo.md`.

## Draft technical description (in French)

To be adapted to the form's fields; the facts are those of `docs/IOS-RUNBOOK.md` Step 4 and ble-protocol section 8.4.

> **Désignation du moyen :** Zangbundel, application de recueil de chants pour feux de camp (Android : `nl.pe1mew.zangbundel.app` ; iPhone : `nl.pe1mew.zangbundel.app`, App Store id 6843350688). Version 0.6.0. Logiciel libre sous licence Apache 2.0, code source public : https://github.com/pe1mew/Zangbundel.
>
> **Fonction :** un téléphone « meneur » diffuse par Bluetooth Low Energy les paroles du chant en cours vers les téléphones des « chanteurs » autour du feu, sans internet. Les paroles ne sont pas chiffrées.
>
> **Fonctions cryptographiques :**
> *Séance* désigne ici un rassemblement autour du feu, du début à la fin.
>
> 1. *Authentification et intégrité :* le meneur (application Android) signe l'état de la séance et les documents diffusés avec Ed25519 ; les chanteurs vérifient ces signatures. Sur Android, les paquets de bibliothèque de chants peuvent porter une signature Ed25519 facultative ; sinon leur intégrité repose sur SHA-256 et HTTPS.
> 2. *Confidentialité :* la demande d'inscription d'un chanteur (code d'accès, nom choisi, identifiant aléatoire, clé publique temporaire X25519, version du protocole et capacités radio), et sa commande de départ sont chiffrées vers la clé publique X25519 du meneur par une « sealed box » (boîte scellée) de libsodium (`crypto_box_seal` : X25519, XSalsa20-Poly1305, nonce BLAKE2b) ; la réponse du meneur, qui contient le jeton de session, est chiffrée de même vers la clé temporaire du chanteur. Le protocole prévoit le même chiffrement pour des fonctions futures (demandes de chant, commandes d'un délégué), non actives dans la version 0.6.0. Ce chiffrement protège les données personnelles de mineurs transmises par radio.
> 3. *Hachage :* SHA-256 (contrôle d'intégrité des fichiers).
>
> **Rôles :** l'application Android peut mener ou chanter. L'application iPhone ne fait que chanter : elle vérifie les signatures, chiffre sa demande d'inscription et sa commande de départ et déchiffre la réponse ; elle ne signe pas et ne gère pas de bibliothèques (le code de signature de libsodium y est seulement présent).
>
> **Algorithmes et tailles de clé :** Ed25519 (courbe de 255 bits) ; X25519 (courbe de 255 bits) ; XSalsa20 (clé de 256 bits) avec Poly1305 ; BLAKE2b (dérivation du nonce) ; SHA-256. Tous publiés et normalisés ; aucun algorithme propriétaire.
>
> **Mise en œuvre :** bibliothèque libsodium (licence ISC), via lazysodium sur Android et via une liaison Kotlin Multiplatform sur iPhone. Les clés sont générées sur le téléphone ; les paires X25519, et la clé de signature du meneur, valent pour une séance, sont gardées pendant la séance dans le stockage privé de l'application (pour reprendre après une interruption) et sont effacées à sa fin ; les clés privées ne quittent pas le téléphone ; il n'y a ni serveur, ni séquestre de clés, ni chiffrement de fichiers ou de communications au choix de l'utilisateur. La fonction cryptographique ne peut pas être modifiée par l'utilisateur.
>
> **Distribution :** gratuite, au grand public (scouts et leurs encadrants), par l'App Store d'Apple, Google Play, F-Droid et GitHub.
