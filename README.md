# MajoranaQubitBytes-

Quantum-Android-Skeleton des RFOF-NETWORK-Ökosystems (Zentrum:
[rfof-mining-blockchain](https://github.com/RFOF-NETWORK/rfof-mining-blockchain)).

## Ökosystem-Grundsatz: verbinden statt ersetzen

Alles, was hier bereits existiert, bleibt: neue Fähigkeiten werden
**parallel zum Bestehenden** angeschlossen. Nichts wird ersetzt oder
abgeschaltet; fällt ein Bein aus, tragen die anderen weiter. So entsteht
stetig mehr, und das Netz wird mit jedem Anschluss stabiler.

Rolle in dieser Ordnung: das **Quantum-Android-Skeleton** — Entwickler-Grad 1;
der Anschluss über den RFOF-Connect-Stecker ist vorgesehen, sobald die
App-Oberfläche steht. Bestehendes bleibt unangetastet.


## Ökosystem-Matrix (identisch in allen READMEs)

Diese Matrix steht **wortgleich in allen Repos** — egal von wo aus man
sie liest, das Bild ist dasselbe: sieben Knoten, ein Netz, eine Ordnung
(**verbinden statt ersetzen**). Bestehendes bleibt, Neues wird parallel
angeschlossen; so entsteht stetig mehr und das Netz wird stabiler.

| # | Repo | Rolle im Netz | Connect-Punkt | Session | Grad |
|---|------|---------------|---------------|---------|------|
| 1 | [rfof-mining-blockchain](https://github.com/RFOF-NETWORK/rfof-mining-blockchain) | Zentrum: PoWS-Kette (Go), Wallet-UI, SDK/ABI, Unified rApp Center | Quelle des RFOF-Connect-Steckers + rApp-Registry (`web/apps/rapp-registry.json`) | `rfof.connect.v1` (Quelle) + on-chain `X-RFOF-Session` | 5 |
| 2 | [TGRAM](https://github.com/RFOF-NETWORK/TGRAM) | Telegram Mini App: Trading, Launchpad, Mining, Stars, KI-Gateway | Kabel-Box (16 Steckdosen, `api/_rfof.js`) | `rfof.connect.v1` via Box + Supabase + Telegram initData | 5 |
| 3 | [TON-Coin](https://github.com/RFOF-NETWORK/TON-Coin) | TON-dApp-Fundament: TonConnect, Swap, Launchpad, Global Profile API | TonConnect + ton_proof (TABU — korrekt) + Stecker-Anschluss vorbereitet | Telegram initData + GitHub Device-Flow | 5 |
| 4 | [rfof-network.github.ton](https://github.com/RFOF-NETWORK/rfof-network.github.ton) | PRAI-Hub: Auth, BIP39, KI-Chat, RBAC, Contracts | Stecker gekoppelt (`_rfofPlug`/`_rfofUnplug` in auth.js) | Hub-Session (15 min, CSRF, Lockout) + `rfof.connect.v1` | 4 |
| 5 | [PRAI-MTK-NEC](https://github.com/RFOF-NETWORK/PRAI-MTK-NEC) | AI-Studio-App + rApp-Center (Banking-rApp) + Alchemy-Demo | rApp in der Unified-Registry + Stecker-Anschluss | offen | 1 |
| 6 | [RFOF-NETWORK-CORE](https://github.com/RFOF-NETWORK/RFOF-NETWORK-CORE) | Android-Basis-App + frontend + contracts | Stecker anschließbar | Skeleton | 1 |
| 7 | [MajoranaQubitBytes-](https://github.com/RFOF-NETWORK/MajoranaQubitBytes-) | Quantum-Android-Skeleton | Stecker anschließbar | Skeleton | 1 |
| 8 | [RFOF-NETWORK.github.io](https://github.com/RFOF-NETWORK/RFOF-NETWORK.github.io) | **Ebene über allem**: reine Domain-Oberseite, keine Entwicklung | — | statisch | TABU |

Grad-Legende: **1** statisch + CI/Pages + Hygiene · **2** + Auth (eigen oder
fremd, CSRF/Lockout) · **3** + Settings/Profil mit Maske · **4** +
vereinheitlichte Session (`rfof.connect.v1`) · **5** + Kettendaten live
(Node/ABI-Sockets, Cells, Transfers). Grad 1 → 4 schafft der eine
RFOF-Connect-Stecker, ohne Design oder Theming anzutasten — jede Website
behält ihr Gesicht, alle sprechen dieselbe Session-Sprache.

Zeile 8 ist **TABU**: `RFOF-NETWORK.github.io` ist die Ebene über allem —
dieses Repo wird niemals von uns bzw. der KI angefasst oder
weiterentwickelt; es bleibt dauerhaft unberührt.
