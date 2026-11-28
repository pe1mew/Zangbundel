# Session record 2026-11-28

Dated record, not a status board. Current state is in `memory/MEMORY.md`. Test record: `design/test-results/2026-11-28-join-code.md`.

## The asks and their threads

| Ask (the owner's words) | Thread |
|---|---|
| "I have received word that the share kampfire using pin does not work. I have 2 phones connected for you I want you to investigate and verify if it works" (then: "joining with the code") | Closed. On the S9 (leader) and the Huawei (singer), 0.5.1 from Play: the right code joins, a wrong code is refused and asked again. Two bugs found: a refused singer still saw the lyrics (bug 1, raised by the owner during the test), and a lost leave keeps a ghost singer (bug 2). |
| "yes, fix bug 1" | Closed in `f12594e`: `Admission` holds what a singer receives until the leader accepts the code; assessment v0.34 SP-43, GUI design v0.70 D-26; checked on the phones (wrong code shows nothing, right code shows the held song in 3 s, cancel leaves no memory). |
| "check bug 2" | Closed: in 3 of 15 rounds the leave was never written; the Huawei's stack tags MTU and discovery answers with another (often the previous) leader address, `BluetoothGatt` drops them, and the 5 s waits ate the 10 s budget. |
| "yes, implement option 1" | Partial, in `38912b2`: MTU wait 2 s, discovery 2.5 s. 4 of 15 leaves got through on a retry that would have been lost; 3 were still lost, each retrying the same stale address. The next step, a fresh leader address before each retry (`SingerEngine.leave`), was offered and is unanswered. |
| "update documents and changelog and create a new release to push to the testers" | Closed in `f2d1dd4`, `e89edc5`, `8852594`: 0.5.2 (2026112801), `libraryOpen` fuzzed an hour (0 findings), release checks, notes in three languages; the owner uploaded it to internal and closed testing. |
| "how can we prepare this repo for the creation of a ios app?", "the ios app will developed on apple scilicon M1 not here", "yes, write the proposal after 0.5.2 is staged" | Closed in `f2d1dd4`: `design/proposals/2026-11-28-ios-preparation.md`, five decisions for the owner. |
| "tag v0.5.2 is pushed, do G-07 and G-08" | Closed in `e89edc5`. The tag was not there at first (no command had been given; gotcha-log 2026-11-15 [x2]); after it was pushed, G-07 passed and the owner signed from Command Prompt after two shell mix-ups (gotcha-log 2026-11-28); GitHub release v0.5.2 published. |

## The owner's decisions

- Fix bug 1 in the app, the protocol unchanged (2026-11-28).
- Bug 2: option 1, shorter waits, of three (shorter waits, longer leave budget, an expiry on the leader).

## Left open

- Bug 2's remaining cause: a fresh leader address before each leave retry; the home screen's own scan starts at the same moment (`Gathering.leave`).
- 0.5.2: G-08 on a Play install and D-01 to D-08; G-04.
- The iOS proposal's five decisions.
- The phones: the Huawei has the debug build of `38912b2`'s tree (over its earlier 0.3.0 debug build); the S9 was left leading *mus-koffer* with ghost singers.
