package com.droid.wolfv.network

import android.bluetooth.BluetoothAdapter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.droid.wolfv.nrf.NrfScannerViewModel
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.FileReader

private enum class Risk { HIGH, MEDIUM, INFO }

private data class Finding(
    val key: String,
    val title: String,
    val detail: String,
    val risk: Risk,
    val source: String
)

private fun riskColor(r: Risk): Color = when (r) {
    Risk.HIGH -> Color(0xFFE5484D)
    Risk.MEDIUM -> Color(0xFFF5A524)
    Risk.INFO -> Color(0xFF639DF0)
}

/** Reads /proc/net/arp for (ip, mac). Returns empty if unreadable (Android 10+/no root). */
private fun readArp(): List<Pair<String, String>> = runCatching {
    val out = mutableListOf<Pair<String, String>>()
    BufferedReader(FileReader("/proc/net/arp")).use { r ->
        r.readLine() // header
        var line = r.readLine()
        while (line != null) {
            val cols = line.trim().split(Regex("\\s+"))
            if (cols.size >= 4) {
                val ip = cols[0]
                val mac = cols[3]
                if (mac.count { it == ':' } == 5 && mac != "00:00:00:00:00:00") {
                    out.add(ip to mac)
                }
            }
            line = r.readLine()
        }
    }
    out
}.getOrDefault(emptyList())

@Composable
fun HiddenCameraDetectorScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bleVm: NrfScannerViewModel = viewModel()
    val bleDevices by bleVm.devices.collectAsState()

    val netFindings = remember { mutableStateListOf<Finding>() }
    var scanning by remember { mutableStateOf(false) }
    var stage by remember { mutableStateOf("") }
    var scanned by remember { mutableStateOf(false) }

    // Start a Bluetooth sweep while the screen is open (permissions are requested app-wide).
    DisposableEffect(Unit) {
        runCatching {
            bleVm.initialize(context, BluetoothAdapter.getDefaultAdapter())
            bleVm.startScanning()
        }
        onDispose { runCatching { bleVm.stopScanning() } }
    }

    fun runScan() {
        if (scanning) return
        scanning = true
        scanned = true
        netFindings.clear()
        stage = "Preparing…"
        scope.launch {
            runCatching {
                val seenMac = HashSet<String>()
                val cams = CameraNetworkScanner.scan(
                    context = context,
                    onProgress = { p -> stage = p.stage },
                    onCamera = { }
                )
                for (c in cams) {
                    c.mac?.let { seenMac.add(it.uppercase()) }
                    val vendor = CameraVendors.lookup(c.mac)
                    val brand = c.brand.ifBlank { vendor?.name ?: "Unknown" }
                    val ports = if (c.openPorts.isNotEmpty()) " · ports ${c.openPorts.sorted().joinToString()}" else ""
                    netFindings.add(
                        Finding(
                            key = "net-${c.ip}",
                            title = "$brand camera",
                            detail = "${c.ip}$ports",
                            risk = Risk.HIGH,
                            source = "Network"
                        )
                    )
                }
                // Devices on the network whose MAC vendor makes cameras (ports closed/filtered)
                for ((ip, mac) in readArp()) {
                    if (seenMac.contains(mac.uppercase())) continue
                    val v = CameraVendors.lookup(mac) ?: continue
                    netFindings.add(
                        Finding(
                            key = "arp-$mac",
                            title = "${v.name} device",
                            detail = "$ip · $mac",
                            risk = if (v.category == CameraVendors.Category.SURVEILLANCE) Risk.HIGH else Risk.MEDIUM,
                            source = "Network"
                        )
                    )
                }
            }.onFailure { stage = "Scan error: ${it.message ?: "unknown"} — are you connected to Wi-Fi?" }
            scanning = false
        }
    }

    // Bluetooth findings, derived live from the sweep.
    val bleFindings: List<Finding> = remember(bleDevices) {
        bleDevices.mapNotNull { d ->
            val name = d.name ?: ""
            val v = CameraVendors.lookup(d.address)
            val looksCam = name.contains("cam", true) || name.contains("ipc", true) ||
                name.contains("spy", true) || name.contains("dvr", true)
            when {
                v != null -> Finding(
                    "ble-${d.address}", "${v.name} (Bluetooth)",
                    "${d.address} · signal ${d.rssi} dBm",
                    if (v.category == CameraVendors.Category.SURVEILLANCE) Risk.HIGH else Risk.MEDIUM, "Bluetooth"
                )
                looksCam -> Finding(
                    "ble-${d.address}", "$name (Bluetooth)",
                    "${d.address} · signal ${d.rssi} dBm", Risk.MEDIUM, "Bluetooth"
                )
                else -> null
            }
        }
    }

    val all = netFindings + bleFindings
    val high = all.count { it.risk == Risk.HIGH }
    val med = all.count { it.risk == Risk.MEDIUM }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Hidden Camera Detector",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { runScan() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Rescan")
            }
        }

        // Verdict banner
        val (vText, vColor) = when {
            scanning -> "Scanning…" to MaterialTheme.colorScheme.surfaceVariant
            !scanned -> "Tap Scan to check this Wi-Fi and nearby Bluetooth." to MaterialTheme.colorScheme.surfaceVariant
            high > 0 -> "⚠ $high likely camera${if (high > 1) "s" else ""} found" to Color(0xFF4A1115)
            med > 0 -> "⚠ $med possible camera/IoT device${if (med > 1) "s" else ""}" to Color(0xFF3A2A08)
            else -> "✓ No cameras detected on this network or nearby" to Color(0xFF0C2A14)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(vColor, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (scanning) {
                    CircularProgressIndicator(modifier = Modifier.height(18.dp).padding(end = 10.dp))
                }
                Text(vText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        if (scanning && stage.isNotBlank()) {
            Text(stage, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp))
        }

        Spacer(Modifier.height(10.dp))
        Button(onClick = { runScan() }, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
            Text(if (scanned) "Scan again" else "Scan")
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(all, key = { it.key }) { f ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(4.dp)
                                .background(riskColor(f.risk), RoundedCornerShape(2.dp))
                        )
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(f.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("${f.source} · ${f.detail}", style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    "A phone can only find cameras that are on this Wi-Fi or broadcasting Bluetooth. " +
                        "An offline camera that only records to an SD card, with no network or Bluetooth, " +
                        "cannot be detected by any app — check physically for lenses or tiny holes in vents, " +
                        "smoke detectors and mirrors, in both bright and fully dark rooms (a lens often glints).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}
