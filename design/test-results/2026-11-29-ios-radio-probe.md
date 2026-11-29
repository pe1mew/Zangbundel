# iOS radio probe: first measurements – 2026-11-29

`design/proposals/2026-11-29-ios-specification.md` section 3, assessment SP-46 and SP-47 (v0.39). The probe is the debug-only screen `ios/Zangbundel/RadioProbe.swift`, started from the Mac with a launch argument. Phones: the owner's iPhone XR (iOS 18.7.7, named "iPhone", the factory name) with the debug build of the branch `ios-specification`; a Samsung S9 (SM-G960F, Android 10) with Zangbundel 0.5.2 from Google Play, driven over adb. Both lay on one desk, a hand's width apart, indoors. One run of each; nothing here is a field result.

## Listening: the S9 leads, the iPhone counts

The S9 led an open campfire with four legacy advertisers (the beacon and three data sets, each at Android's 100 ms interval) and no extended set; one song was pushed during the run. The iPhone scanned in the foreground with duplicates allowed for 60 s and decoded what it got with the shared core.

| Question (proposal section 3) | Result |
|---|---|
| 1. Does the beacon arrive whole? | **Yes.** Decoded as encoding A, with the campfire's name and flags. 490 beacons in 53 s. |
| 2. What share of the legacy frames reaches the app? | **About nine in ten.** Between the 11th and the 53rd second: 1 111 frames, 26.5 a second, against the roughly 28.6 a second three sets at 100 ms send; the beacon alike, 8.8 a second against 9.5. Every one of them decoded as a well-formed frame (0 other payloads). 300 distinct frames by the end. For comparison, Android singers heard 17 to 40 % (FRD Q14). On a desk, at a hand's width; not at ten metres and not among fifty phones. |
| 3. Do extended frames arrive? | **Not measurable here, and the iPhone XR says it cannot:** `CBCentralManager.supports(.extendedScanAndConnect)` is false on the XR with iOS 18.7.7. The S9 sent no extended set either. An iPhone XR is a legacy-carrier singer. Newer iPhones are not tested. |
| 4. Can it connect, and what MTU? | **Yes.** Connected in the foreground, found the Zangbundel service. iOS reported a largest write of 512 bytes, so the MTU is at least 515, not the 185 the protocol expected. The leader counted no singer for it, as it never registered. |
| 5. What does the leader's Device Name read as? | **The S9's Bluetooth name**, 9 characters, which on this phone is the factory name "Galaxy S9" (checked on the phone: its Bluetooth name and device name are both that). So an Android leader shows its Bluetooth name to any phone that connects; a phone its owner renamed would show that name. Assessment SP-47. |

## Sending: the iPhone advertises, the S9 watches

The iPhone advertised the Zangbundel service and a local name in encoding B, 29 bytes, for the test campfire `Testvuur` (name bytes `Testvu`).

| Question | Result |
|---|---|
| 6. How much of the local name arrives? Does encoding B fit? | **The fields fit, the name does not.** The home screen of Zangbundel 0.5.2 on the S9 listed the iPhone as a campfire within ten seconds: name **`Tes`**, the two words `spreeuw-mast`, *Dichtbij*. So the 12 field bytes arrived (the words are derived from them) and 3 of the 6 name bytes: 26 of the 29 bytes. The count rests on what the Android app displayed, not on the raw advertisement. Android's own Bluetooth settings did not list the iPhone at all, so a ruler pattern could not be read there. |
| 7. What does the iPhone's Device Name return to a connected Android phone? | **Not measured.** The XR is named "iPhone", so the real name and a generic one cannot be told apart, and no Android tool at hand reads it. Needs the phone renamed for the test and a way to read it on Android. |
| 8. How long until a changed name is seen? | **Not measured.** The probe changed `seq` after 30 s and restarted advertising; the campfire stayed listed, but nothing on the Android side showed the moment of change. |
| 9. What happens when the iPhone locks? | **Not measured.** |

After the probe stopped, the S9's home screen was back to *Zoeken naar kampvuren…* within twelve seconds.

## Second session, the same day: the phones' own names

For the owner's choice on SP-47 ("do F then A": measure, then decide). The iPhone was renamed `TestXR` by the owner for this, so that its real name can be told from a generic one. The probe was extended: as a leader it looks up a phone that connects to it and reads that phone's name.

| Question | Result |
|---|---|
| Does an Android leader's phone learn the name of an iPhone that connects as a singer would? | **Not shown, and not excluded.** The iPhone connected once to the S9's campfire (MTU 515, service found, the S9's name read as before). Afterwards neither the S9's log (`logcat`) nor `dumpsys bluetooth_manager` contained `TestXR`. That Android did not log the name does not show that a tool on the leader's phone could not read it. |
| Can an iPhone leader read the name of an Android phone that connects? | **Not measured.** With the iPhone advertising as the test leader, Zangbundel 0.5.2 on the S9 listed the campfire and, when tapped, went to the singer page (*verbinden…*, *Wachten op het eerste lied…*), but opened no connection to the iPhone in 45 s: the iPhone saw no read and no subscription, and Android's log shows no connection attempt. So no phone was connected whose name could be looked up. |
| What does an iPhone serve as its own name? | **Not measured**, for the same reason: nothing at hand on the Android side connects to the iPhone. |

A side finding for the protocol: an Android singer that joins a leader without the broadcast flags (an iOS leader in degraded mode, ble-protocol 7.8) did not connect to it in this run. Whether that is the app waiting for something the probe does not send, or degraded-mode joining not working in 0.5.2, was not investigated.

**What is needed to finish these:** a Bluetooth scanner app on an Android phone (to connect to the iPhone and read its Device Name), or the Android debug build extended to do the same.

## What this means for the proposal

- **An iPhone singer on the legacy carrier looks feasible**, and better than expected at close range. The pass criterion for the proposed requirement can be set after a run at distance.
- **Encoding B (ble-protocol 6.3) needs a change before an iPhone can lead:** the gathering name it carries must be 3 bytes at most, or the name moves elsewhere. The two words still identify the campfire.
- **ble-protocol 15.2** is wrong on two points for this phone: the MTU, and extended scanning.
- **The Device Name is a real channel on Android** (SP-47) and still unknown on iOS (SP-46, point 2).

## Not done

A Mac cannot be the observer: macOS refuses Bluetooth to a command-line tool started from this session, and that was left alone. Raw advertisement bytes on Android need a scanner app or the debug build's two-phone test, neither of which is on the S9. Distance, several singers, a locked screen, iOS 17 and newer iPhones are all untested.
