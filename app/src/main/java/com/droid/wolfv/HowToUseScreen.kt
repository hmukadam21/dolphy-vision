package com.droid.wolfv

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

private val howToSections: List<Pair<String, String>> = listOf(
    "Responsible use" to
        "Many WolfV tools transmit signals or probe devices and networks. " +
        "Use them only on hardware and networks you own or have explicit " +
        "permission to test, and stay within your local laws.",
    "Getting started" to
        "On first launch, grant the permissions the tools you want to use " +
        "need (Bluetooth, location for Wi-Fi scanning, NFC). Some advanced " +
        "actions need Root or Shizuku — WolfV works without them, but " +
        "modules marked root/Shizuku unlock more when available. Set " +
        "Shizuku up from Settings.",
    "Hidden Camera Detector" to
        "Under OTHER. Tap Scan to check the Wi-Fi you're on and nearby " +
        "Bluetooth for cameras and rogue devices. It flags IP cameras by " +
        "their open RTSP/ONVIF ports and by the device maker (Hikvision, " +
        "Dahua, Wyze, Ring, etc.), and sweeps Bluetooth for wireless " +
        "cameras and trackers, then gives a plain verdict. Note: a phone " +
        "can only find cameras that are on the network or broadcasting " +
        "wirelessly — an offline SD-card camera with no radio can't be " +
        "found by any app, so also check physically (lenses glint in the " +
        "dark). Free, no paywall.",
    "Infrared (IR)" to
        "Universal Remotes: ready-made remotes for TVs, ACs, audio and " +
        "projectors. Flipper Remotes: browse the bundled IR database by " +
        "category and brand. IR Storm sends many power codes in sequence. " +
        "IR Jammer keeps a device from responding to its own remote while " +
        "you point the phone at it. Needs an IR blaster or a supported " +
        "USB-IR dongle.",
    "Bluetooth & BLE" to
        "BLE Spam broadcasts pairing-style adverts; Bond Spam floods " +
        "Classic pairing requests. NRF Scanner lists nearby BLE devices " +
        "and their services. HID turns the phone into a keyboard/mouse and " +
        "runs Ducky scripts (BAD-USB needs root). WolfV Chat is short-range " +
        "BLE chat with other WolfV users nearby (about 10-30 m).",
    "NFC / RFID" to
        "NFC Tools read, analyse, copy and emulate tags, and write NDEF " +
        "(URLs, contacts, text). Master Key (root) brute-forces keys for " +
        "intercom and NFC locks — hold the phone to the reader. Card info " +
        "reads EMV contactless details.",
    "Wi-Fi & Network" to
        "LAN Scanner finds devices and open ports on your network. The " +
        "Network Diagnostic Hub has connectivity and stress tools (some " +
        "modes are router/root only). Camera scan checks the local network " +
        "for IP cameras and default credentials — phone and cameras must be " +
        "on the same Wi-Fi with client isolation off. SmartTV Cast and " +
        "Wi-Fi Print target devices on the network.",
    "QR Tools" to
        "Generate QR codes, including a moving QR and a local page spoofer " +
        "reachable only by devices on the same local network. No internet " +
        "or external servers are used.",
    "Plugins" to
        "WolfV runs text .dolphyplugin files — small Python plugins that " +
        "add screens and modules. A plugin runs inside the WolfV process " +
        "and can use the app's permissions, Root and Shizuku, so only " +
        "install plugin code you have read or fully trust. Import from " +
        "Settings - Plugins.",
    "Hidden: device mode" to
        "WolfV has a hidden Flipper-style device mode. Open it from " +
        "Settings by tapping the version line at the bottom five times. " +
        "It is a compact launcher for features you already have — it adds " +
        "nothing new.",
    "About & license" to
        "WolfV is based on the open-source Dolphy app and some Flipper Zero " +
        "firmware resources, distributed under the GNU GPL. Credits and the " +
        "upstream project link are in Settings - About."
)

@Composable
fun HowToUseScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "How to use WolfV",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            howToSections.forEach { (title, body) ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
