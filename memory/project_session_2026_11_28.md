# Session record 2026-11-28

Dated record, not a status board. Current state is in `memory/MEMORY.md`. Test record: `design/test-results/2026-11-28-join-code.md`.

## The asks and their threads

| Ask (the owner's words) | Thread |
|---|---|
| "I have received word that the share kampfire using pin does not work. I have 2 phones connected for you I want you to investigate and verify if it works" (then: "joining with the code") | Closed. On the S9 (leader) and the Huawei (singer), 0.5.1 from Play: the right code joins, a wrong code is refused and asked again. Two bugs found: a refused singer still saw the lyrics (bug 1, raised by the owner during the test), and a lost leave keeps a ghost singer (bug 2). |
| "yes, fix bug 1" | Closed in `f12594e`: `Admission` holds what a singer receives until the leader accepts the code; assessment v0.34 SP-43, GUI design v0.70 D-26; checked on the phones (wrong code shows nothing, right code shows the held song in 3 s, cancel leaves no memory). |
| "check bug 2" | Closed: in 3 of 15 rounds the leave was never written; the Huawei's stack tags MTU and discovery answers with another (often the previous) leader address, `BluetoothGatt` drops them, and the 5 s waits ate the 10 s budget. |
| "yes, implement option 1" | Partial, in `38912b2`: MTU wait 2 s, discovery 2.5 s. 4 of 15 leaves got through on a retry that would have been lost; 3 were still lost, each retrying the same stale address. The next step, a fresh leader address before each retry (`SingerEngine.leave`), was offered and is unanswered. |

## The owner's decisions

- Fix bug 1 in the app, the protocol unchanged (2026-11-28).
- Bug 2: option 1, shorter waits, of three (shorter waits, longer leave budget, an expiry on the leader).

## Left open

- Bug 2's remaining cause: a fresh leader address before each leave retry; the home screen's own scan starts at the same moment (`Gathering.leave`).
- Neither fix is in a release: 0.5.1 on Play has both bugs.
- The phones: the Huawei has the debug build of `38912b2`'s tree (over its earlier 0.3.0 debug build); the S9 was left leading *mus-koffer* with ghost singers.
