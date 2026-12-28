<div align="center">

[English 🇬🇧](README.md) · [<img src="docs/lion-and-sun-flag.svg" width="22" alt="Lion and sun flag"> پارسی](README.fa.md) · [简体中文 🇨🇳](README.zh-CN.md) · [Русский 🇷🇺](README.ru.md)

<img src="docs/icon.jpg" width="128" alt="SilanVPN icon">

# SilanVPN

**Seamless connection, one tap.**

A WARP entry over MASQUE, your proxy config chained behind it as the
exit. The exit is never dialed directly. Everything passes through
the entry first.

[![Version](https://img.shields.io/badge/version-v0.9.22--beta-0ea472?style=for-the-badge&labelColor=404040)](https://github.com/Ajalvip/SilanfastVPN/releases/tag/v0.9.22-beta)
[![License](https://img.shields.io/badge/license-AGPL--3.0-orange?style=for-the-badge&labelColor=404040)](LICENSE)

![Entry](https://img.shields.io/badge/ENTRY-WARP_MASQUE-00838F?style=for-the-badge&labelColor=404040)
![Exit](https://img.shields.io/badge/EXIT-CHAINED_CONFIGS-00C853?style=for-the-badge&labelColor=404040)
![Checked first](https://img.shields.io/badge/CHECKED--FIRST-THEN_SERVED-7B1FA2?style=for-the-badge&labelColor=404040)

![Android](https://img.shields.io/badge/Android-arm64--v8a_%2B_armeabi--v7a-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=404040)
![Languages](https://img.shields.io/badge/LANGUAGES-ENGLISH_%C2%B7_PARSI_%C2%B7_ZH_%C2%B7_RU-1E88E5?style=for-the-badge&labelColor=404040)
![Updates](https://img.shields.io/badge/UPDATES-VIA_GITHUB-FF9800?style=for-the-badge&labelColor=404040)

**[⬇️ Download](#download) · [✨ Features](#features) · [🔗 How it works](#how-it-works) · [⚠️ Good to know](#good-to-know) · [❤️ Support](#support) · [🙏 Built on](#built-on) · [🛠️ Build](#build-from-source) · [🌿 This fork](#this-fork)**

</div>

---

Press connect. SilanVPN brings the entry up, loads the config list
through the tunnel, checks configs in random order, and the first one
that answers serves. If you picked a country, the exit country is
proven before it serves. No config browsing, no picking by hand
unless you want to.

> [!IMPORTANT]
> This is a public beta, in daily testing on a real network in Iran.
> Reports with a shared log help the most.

## <a id="download"></a>⬇️ Download

<div align="center">

<a href="https://github.com/Ajalvip/SilanfastVPN/releases/download/v0.9.22-beta/SilanVPN-v0.9.22-beta-arm64-v8a.apk"><img alt="Download SilanVPN v0.9.22-beta arm64-v8a APK" src="https://img.shields.io/badge/DOWNLOAD-arm64--v8a_v0.9.22--beta-1F7A3D?style=for-the-badge&logo=android&logoColor=3DDC84&labelColor=404040"></a>
<a href="https://github.com/Ajalvip/SilanfastVPN/releases/download/v0.9.22-beta/SilanVPN-v0.9.22-beta-armeabi-v7a.apk"><img alt="Download SilanVPN v0.9.22-beta armeabi-v7a APK" src="https://img.shields.io/badge/DOWNLOAD-armeabi--v7a_v0.9.22--beta-1F7A3D?style=for-the-badge&logo=android&logoColor=3DDC84&labelColor=404040"></a>

</div>

Android 10 (API 29) and up, arm64 and armv7 phones and tablets.
Each release carries two APKs: `arm64-v8a` for almost every phone
since 2015, and `armeabi-v7a` for older 32-bit ARM phones. If you
are not sure, try arm64 first; it refuses to install on a phone
that cannot run it, and then the armv7 one is yours. Android 10 is
the floor for both: the bundled cores are built for it, so an older
Android cannot install SilanVPN at all, armv7 or not. Older versions
live on the
**[releases page](https://github.com/Ajalvip/SilanfastVPN/releases)**.
Updates install over the old version and keep your settings and saved
WARP identity.

The app checks the releases of this repository by itself (prereleases
included) and offers the exact APK for your phone's architecture.
Service notices come from `announcements.json` in this repository.

Verify your download: every release APK is signed with the same
certificate, SHA-256 fingerprint
`d3ca898349e5c652fafd459e4e43262541b23665dad62675f1448a8393f3d973`.
Check it with `apksigner verify --print-certs SilanVPN-*.apk` from
the Android SDK build-tools. A different fingerprint is not a
SilanVPN release.

> [!CAUTION]
> Do not clear the app data. That deletes the saved WARP identity,
> and a fresh registration can be cut by the network.

## <a id="features"></a>✨ Features

| | Feature | What it does |
|:---:|---|---|
| 🚪 | **Two entry roads** | MASQUE HTTP/2 and HTTP/3 with the STUN opener are tested equally, neither first by right. A road that greets then blackholes flips to the other carrier by itself: list download, config checking, network handover and exit switching included. |
| 👆 | **One tap connect** | Checked first, then served. Four spare exits stay ready, so a stall or the Next exit button switches at once. The power key answers in the press itself: disconnect reads off at once while teardown runs behind it, and repeated pushes always land on the last one. |
| 🌍 | **Exit choice** | Automatic, any country found in the list, your saved exits, or your own subscriptions and single configs. Star to save, pin to keep. |
| 📚 | **Subscriptions** | Add a subscription link or a single config by paste or QR scan. They join Automatic, or rotate inside themselves when selected. |
| 🛡️ | **VPN or proxy only** | Whole-phone VPN, or just a local SOCKS proxy with no VPN permission. |
| 🔒 | **Kill switch and always-on** | In VPN mode, traffic is held while searching, rotating or failed, instead of leaking direct. Always-on guidance opens Android VPN settings. Split-tunnel bypass apps stay direct by your choice. |
| 📶 | **Share on your network** | Other phones on the same Wi-Fi or hotspot join through a QR code. Port and username/password are yours to set. |
| 🧭 | **Routing, DNS and split tunneling** | Iranian and local sites can go direct, ads are blocked, you choose which apps use the tunnel. The Routing and DNS panel picks the remote resolver (Auto, Cloudflare, Google, Quad9, AdGuard, Verisign, Dyn or your own list) and the domestic one (System, Electro, Radar Game, Shecan, Yandex, AliDNS or your own), and a Test DNS button proves each road. Bypass LAN lives inside routing. |
| 💧 | **IP cleanness** | Every exit is scored. The full check list is one tap away: safety score, risk, country, city, organization and ASN. |
| 🚀 | **Speed test** | Delay, jitter, download and upload through the chain. Light by default, or pick 20, 50, 100 or 500 MB download with half that upload, exact caps, cost stated before Start. Changing the exit or disconnecting resets it, so old numbers never stand under a new exit. |
| 📈 | **Live traffic** | Speed and total counters with a graph, right on the main screen. |
| 🪜 | **Session steps and log** | Every stage of the connection in plain words, and a full log to share when something goes wrong. |
| 🦁 | **English, پارسی, 简体中文, Русский** | Full Persian translation with Vazirmatn and proper RTL layout, plus Simplified Chinese and Russian written naturally, not word-swapped. First launch follows the phone language. |
| 🎨 | **Themes** | Dark, light, AMOLED true black, system, seven color accents and Material You. |
| 📣 | **Announcements** | The maintainer can push a one-time message to installed apps from a public file in this repository. It appears once, in your language, after connecting. No new release needed to announce. |
| 🔄 | **Updates and tile** | Checks GitHub releases, prereleases included, and offers the new APK. A Quick Settings tile connects without opening the app, and long-press opens the main window. |

## <a id="how-it-works"></a>🔗 How it works

```mermaid
flowchart LR
    A["📱 Your phone"] --> B["🚪 WARP entry<br/>MASQUE HTTP/2 + HTTP/3 STUN"]
    B --> C["🌍 Exit config<br/>checked, country proven"]
    C --> D["🌐 Internet"]
```

1. **Entry.** Aether opens a WARP tunnel over MASQUE. HTTP/2 and
   HTTP/3 are tested equally on a fresh network, and the carriers
   alternate. The HTTP/3 road carries the STUN opener: before the
   QUIC handshake, two ICE-style STUN binding requests open the UDP
   flow, so a firewall that drops an unrecognised UDP flow after a
   dozen packets lets the whole flow through. If a road greets fine
   and then blackholes, SilanVPN flips to the other carrier by
   itself and retries, a bounded number of rounds. SNI, fingerprint
   and proven IPv4 or IPv6 gateways adapt per network. The saved
   WARP identity is kept, so reconnects are fast.
2. **Exit.** Configs from the built-in list, your subscriptions, or
   your saved exits are checked through the entry. The first that
   answers, and proves the chosen country when one is set, becomes
   the exit.
3. **Tunnel.** Zeptun carries the phone traffic into the Xray core,
   which routes it through the exit chained behind the entry. If the
   exit stalls, a ready spare takes over. A pinned exit is never
   switched. The DNS choices from the Routing and DNS panel shape
   the resolver road: FakeDNS and the port-53 hijack answer names
   inside the core, the picked remote resolver rides the chain, and
   domestic names resolve direct.

The config list is fetched through the tunnel and cached on the
phone, so a stale list still connects and refreshes in the
background. SilanVPN routes its own GitHub traffic (update checks,
announcements) through the tunnel while it is connected, and refuses
the check instead of leaking when no tunnel road is ready.

## <a id="good-to-know"></a>⚠️ Good to know

> [!WARNING]
> Local network sharing is off by default. Turn it on in Settings
> when other devices should use the connection; it then listens on
> port 11080 while connected, with no password until you set one.
> Anyone on the same Wi-Fi or hotspot who knows the address can use
> it. Blank username and password means open, so set a password on
> networks you do not trust.

<details>
<summary><b>Ports and routing, the fine print</b></summary>

<br>

- While connected, two SOCKS ports listen on the phone itself: 11079
  for the full connection and 10819 for the WARP entry alone, both
  with no password. They stay on the device, but another app that
  knows a port can dial it and skip your routing and split tunneling
  choices.
- With routing on, Iranian and local sites and addresses go direct,
  BitTorrent goes direct, ads and UDP to port 443 are blocked, and
  names for direct sites resolve by the domestic DNS choice — the
  phone's own resolver on System, or the picked domestic server.
  Everything else is resolved and carried through the chain, with
  the remote DNS choice riding it.
- A DNS leak test shows the resolver the remote DNS choice picks
  (the exit resolver on Auto, often Google or Cloudflare). The
  Routing and DNS panel's Test DNS button proves each chosen
  server before you rely on it.

</details>

## <a id="support"></a>❤️ Support Me

SilanVPN is free and independent, made by one developer. Keeping it
alive takes a lot of time and effort. If it helped you, please
consider a donation — the same addresses live inside the app
(About → Support us).

| Coin | Network | Address |
|---|---|---|
| Ton (Gram) 💎 | TON | `UQBYoH2jHbLQMeDHdlvaCOSK-RLcO7ISQ-1clNUgumebZuah` |
| Tron (TRX) 🔥 | Tron | `TCHSSg5uB7yxJr5fZW5QDNtoZPXRTpCjjM` |
| ETH (Ethereum) ⭐ | Ethereum | `0x86837B715a824c986Fbf7b4935CA401088D5ECf9` |

Check the network before sending. Crypto sent on the wrong network
can be lost for good.

## <a id="built-on"></a>🙏 Built on

SilanVPN stands on proven work by others, copied and adapted with
credit:

| Project | What SilanVPN takes from it |
|---|---|
| [PattNG](https://github.com/patterniha/PattNG) by patterniha | Tunnel methods, config checking, routing and DNS system |
| [Aether](https://github.com/CluvexStudio/Aether) by CluvexStudio, in patterniha's fork | The WARP MASQUE entry |
| [AndroidLibXrayLite](https://github.com/patterniha/AndroidLibXrayLite) with the Xray core | The proxy engine |
| [Zeptun](https://github.com/Noisemux/Zeptun) by Noisemux | The TUN layer, hev-socks5-tunnel as fallback |
| [Bettbox](https://github.com/appshubcc/Bettbox) | IP cleanness and the speed test design |
| Mullvad's TunnelMonitor | The stall watcher |
| Windscribe | The haptics, kill switch and always-on model |

Bundled components are fetched at build time at pinned versions:
AndroidLibXrayLite v26.12.20, Aether v2.5.4, Zeptun v1.1.3 and
hev-socks5-tunnel 2.20.0 (hev-r6). The QR scanner uses AndroidX
CameraX and ZXing, and the fonts are Vazirmatn and Rajdhani. Their
license texts are in the [`licenses/`](licenses/) folder.

SilanVPN is a fork of
[WayOut](https://github.com/justVisiting992/WayOut) by
[justVisiting992](https://github.com/justVisiting992), under
AGPL-3.0-only, and keeps the upstream attribution in `NOTICE`,
[`docs/provenance.md`](docs/provenance.md) and the app About screen.

## <a id="build-from-source"></a>🔨 Build from source

You need JDK 17 and the Android SDK (platform 35, build-tools
35.0.0). The Gradle wrapper is committed, so no Gradle install is
needed.

```sh
git clone https://github.com/Ajalvip/SilanfastVPN.git
cd SilanfastVPN
./scripts/fetch-cores.sh
./gradlew :app:assembleRelease
```

`scripts/fetch-cores.sh` downloads the pinned native cores listed
in [`scripts/pins.env`](scripts/pins.env), checks each one against
its sha256 pin, and places them where the build expects them:
`app/libs/libv2ray.aar` for AndroidLibXrayLite, and
`libaether.so`, `libzeptun.so`, `libzeptun-jni.so` and
`libhev-socks5-tunnel.so` under
`app/src/main/jniLibs/arm64-v8a/` and
`app/src/main/jniLibs/armeabi-v7a/`. It also downloads the current
Collector exit list into `app/src/main/assets/mixed_seed.txt`, the
built-in seed list a fresh install falls back to when its first
list download fails. Those files are gitignored and never committed.

The launcher icons, fonts and flag assets decode from `app/icon/`,
`app/font/` and `app/flags/` at configuration time — no manual step.
`scripts/check-version.sh` and `scripts/verify-apk.sh` gate versions
and verify a built APK. Sign release builds with your own keystore
(see `signingConfigs` in [`app/build.gradle.kts`](app/build.gradle.kts));
the release signing key is private and never lives in this
repository.

## <a id="this-fork"></a>🌿 This fork

SilanVPN changes only identity and distribution relative to upstream
WayOut — the engine, its cores and its settings are untouched:

- The SilanVPN brand and a new launcher icon (the shield logo),
  across all densities, round and adaptive layers.
- Update, announcement and About links point to this repository, so
  the app serves itself from here.
- The Telegram channel row and its translations are removed.
- The support wallet addresses above.

Everything else follows upstream. Fork rules this repository follows
live in [`FORKING.md`](FORKING.md) and
[`docs/provenance.md`](docs/provenance.md).

## 📄 License

SilanVPN is free software under the GNU Affero General Public License
version 3, like upstream WayOut. The full text is in the
[`LICENSE`](LICENSE) file. If you run a modified version, the license
requires you to offer its source too.

<div align="center">

**SilanVPN** · seamless connection, one tap · [⬆️ Back to top](#silanvpn)

</div>
