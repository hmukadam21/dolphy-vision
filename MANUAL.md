# WolfV — User Manual

WolfV is a wireless-research multi-tool for Android. It brings Infrared,
Bluetooth/BLE, NFC/RFID, Wi-Fi/network, USB-HID and a plugin system into
one app. This manual explains what each area does and how to use it.

> **Responsible use.** Many features here transmit signals or probe
> devices and networks. Use them only on hardware and networks you own
> or have explicit permission to test. You are responsible for staying
> within the laws of your country.

---

## Getting started

- **Permissions.** On first launch WolfV asks for the permissions its
  tools need (Bluetooth, location for Wi-Fi scanning, NFC, etc.). Grant
  the ones for the tools you plan to use.
- **Root / Shizuku (optional).** Some advanced actions need elevated
  access. WolfV works without them, but modules marked *root* or
  *Shizuku* unlock extra capability when those are available. Set
  Shizuku up from Settings.
- **Language & theme.** WolfV runs in English. Accent colour and theme
  are in **Settings** (the default is the WolfV midnight-blue).

---

## Infrared (IR)

- **Universal Remotes** — ready-made remotes for TVs, ACs, audio and
  projectors. Pick the device type, point the phone's IR blaster, tap.
- **Flipper Remotes** — browse the bundled Flipper IR database by
  category and brand.
- **IR Storm** — rapidly sends many power/off codes in sequence.
- **IR Jammer** — while you hold the phone toward a device, it keeps the
  device from responding to its own remote.

> IR features need a phone with an IR blaster (or a supported USB-IR
> dongle).

---

## Bluetooth & BLE

- **BLE Spam** — broadcasts pairing-style adverts (Apple, Android,
  Windows, Samsung).
- **Bond Spam** — floods Bluetooth Classic pairing requests.
- **Audio Scanner / WhisperPair** — scans for audio devices.
- **NRF Scanner** — lists nearby BLE devices with their services.
- **Scooter Hack** — tools for supported BLE scooters.
- **HID** — turn the phone into a Bluetooth/USB keyboard or mouse; run
  Ducky scripts (BAD-USB needs root).
- **WolfV Chat** — short-range BLE chat with other WolfV users nearby
  (about 10–30 m); needs Bluetooth on.
- **Bluetooth Jammer** — protocol stress tools against a chosen device.

---

## NFC / RFID

- **NFC Tools** — read, analyse, copy and emulate NFC tags; write NDEF
  (URLs, contacts, text).
- **Master Key** *(root)* — brute-forces keys for intercom and NFC locks
  (Mifare Classic and similar). Hold the phone to the reader.
- **Card info** — reads EMV contactless card details.

---

## Wi-Fi & Network

- **LAN Scanner** — finds devices on your network and their open ports.
- **Network Diagnostic Hub** — connectivity and stress-test tools (some
  modes are router/root only).
- **Camera scan** — checks the local network for IP cameras and common
  default credentials. Both phone and cameras must be on the same Wi-Fi
  with client isolation off.
- **SmartTV Cast** — cast to supported TVs on the network.
- **Wi-Fi Print** — send test pages to network printers.

---

## QR Tools

Generate QR codes, including a moving QR and a local page spoofer that is
only reachable by devices on the same local network (no internet or
external servers are used).

---

## Plugins

WolfV runs text `.dolphyplugin` files — small Python plugins that can add
screens and modules and reach the app's capabilities.

> A plugin runs inside the WolfV process and can use the app's
> permissions, Root and Shizuku. Only install plugin code you have read
> or fully trust. Import from **Settings → Plugins**.

---

## Hidden: device mode

WolfV includes a hidden Flipper-style "device mode". To open it, go to
**Settings** and tap the version line at the bottom five times. It is a
compact launcher for features you already have — it adds nothing new.

---

## Settings

- Accent colour and theme
- Language
- Shizuku setup
- Plugin manager
- About (version, license, credits)

WolfV is based on the open-source Dolphy app and some Flipper Zero
firmware resources; it is distributed under the GNU GPL. Credits and the
upstream project link are in **Settings → About**.
