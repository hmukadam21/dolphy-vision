package com.droid.wolfv.plugin.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.droid.wolfv.MaterialBackground
import com.droid.wolfv.MaterialCard
import com.droid.wolfv.R
import com.droid.wolfv.SectionTopBar

@Composable
fun PluginAboutScreen(navController: NavController) {
    val accent = MaterialTheme.colorScheme.primary
    MaterialBackground(accentColor = accent) {
        Column(Modifier.fillMaxSize()) {
            SectionTopBar(
                title = stringResource(R.string.plugin_about_title),
                onBack = { navController.popBackStack() },
                accentColor = accent,
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
            ) {
                item {
                    GuideCard(
                        icon = Icons.Default.Code,
                        title = stringResource(R.string.plugin_about_guide_title),
                        body = stringResource(R.string.plugin_about_guide_body),
                        accent = accent,
                    )
                }
                item { SectionTitle("Minimal plugin") }
                item {
                    CodeBlock(
                        """
                        __id__ = "radio_lab"
                        __name__ = "Radio Lab"
                        __version__ = "1.0.0"
                        __author__ = "Developer"
                        __description__ = "Bluetooth and Wi-Fi toolkit"
                        __icon__ = "filled:bluetooth_searching"

                        class RadioLab(BasePlugin):
                            def on_plugin_load(self):
                                self.add_module(
                                    title="Radio Lab",
                                    description="Wireless diagnostics",
                                    icon="bluetooth",
                                    section="BLUETOOTH"
                                )

                            def screen_main(self, ui, api, state):
                                return ui.scaffold(
                                    title="Radio Lab",
                                    content=ui.column([
                                        ui.card([
                                            ui.text("Bluetooth", "titleLarge"),
                                            ui.button("Scan", self.scan, fill_max_width=True)
                                        ])
                                    ], padding=16, spacing=12, fill_max_size=True)
                                )

                            def scan(self):
                                self.toast("Starting scan")
                        """.trimIndent(),
                    )
                }
                item { SectionTitle("Full access") }
                item {
                    GuideCard(
                        icon = Icons.Default.Terminal,
                        title = "Android, Root and Shizuku",
                        body = "api.getContext(), api.getApplicationContext(), api.getClassLoader(), api.getAndroid() and api.getDevice() return real WolfV Java objects. Commands are available via api.shellExec(), api.rootExec(), api.shizukuExec() and api.smartExec().",
                        accent = accent,
                    )
                }
                item {
                    CodeBlock(
                        """
                        from java import jclass

                        BluetoothAdapter = jclass("android.bluetooth.BluetoothAdapter")
                        adapter = BluetoothAdapter.getDefaultAdapter()
                        result = self.root("id; getenforce; ls /sys/class/udc")
                        context = self.api.getContext()
                        app_class = self.api.getClassLoader().loadClass(
                            "com.droid.wolfv.MainActivity"
                        )
                        """.trimIndent(),
                    )
                }
                item { SectionTitle("Радиоинтерфейсы") }
                item {
                    GuideCard(
                        icon = Icons.Default.Bluetooth,
                        title = "Bluetooth and BLE",
                        body = "api.getAndroid() exposes advertising, GATT client/server, RFCOMM, bonding and adapter info. api.getDevice() provides BLE scan, hardware capabilities and system operations.",
                        accent = accent,
                    )
                }
                item {
                    GuideCard(
                        icon = Icons.Default.Wifi,
                        title = "Wi-Fi and network",
                        body = "Wi-Fi scan results, interfaces, DHCP, channels, NSD, sockets, HTTP and direct access to Android WifiManager are available. Root and Shizuku let you use the device's system network tools.",
                        accent = accent,
                    )
                }
                item { SectionTitle("App interference") }
                item {
                    GuideCard(
                        icon = Icons.Default.Code,
                        title = "Screens, actions and services",
                        body = "hook_screen() adds a layer, a FAB, or fully replaces the built-in screen. hook_action() intercepts named operations and can modify data, handle or cancel the action. provide_service() plugs in a new implementation of a system capability with priority and a built-in fallback.",
                        accent = accent,
                    )
                }
                item {
                    CodeBlock(
                        """
                        def on_plugin_load(self):
                            self.hook_screen("ir_*", "ir_tools", "fab", 50)
                            self.hook_action("infrared.transmit", 50)
                            self.provide_service("infrared.transmitter", 100)

                        def screen_ir_tools(self, ui, api, state):
                            return ui.icon_button("usb", self.open_usb)

                        def hook_infrared_transmit(self, payload):
                            payload["source"] = "plugin"
                            return {"payload": payload}

                        def service_infrared_transmitter_available(self, payload):
                            return {"available": self.usb_connected()}

                        def service_infrared_transmitter_transmit(self, payload):
                            if not self.usb_connected():
                                return {"handled": False}
                            ok = self.send_usb(
                                payload["frequency"],
                                payload["pattern"]
                            )
                            return {"handled": True, "ok": ok}
                        """.trimIndent(),
                    )
                }
                item {
                    GuideCard(
                        icon = Icons.Default.Security,
                        title = "Screen hook modes",
                        body = "replace swaps the screen, overlay draws a free layer on top, top and bottom add a Material 3 bar, fab adds a compact floating action. Route masks support *, for example ir_* or other/*.",
                        accent = accent,
                    )
                }
                item { SectionTitle("Status and settings") }
                item {
                    CodeBlock(
                        """
                        enabled = self.get_setting("enabled", True)
                        self.set_setting("enabled", not enabled)

                        self.api.registerSettings(
                            "Radio Lab",
                            '[{"type":"switch","key":"enabled","title":"Enabled","default":true}]'
                        )
                        """.trimIndent(),
                    )
                }
                item {
                    GuideCard(
                        icon = Icons.Default.Security,
                        title = "Trusted model",
                        body = "A Python plugin runs inside the WolfV process and can obtain the app's permissions, internal data, Root and Shizuku. Install only code you have read or fully trust.",
                        accent = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
    )
}

@Composable
private fun GuideCard(icon: ImageVector, title: String, body: String, accent: Color) {
    MaterialCard(Modifier.fillMaxWidth(), accentColor = accent, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = accent)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CodeBlock(code: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Text(
            text = code,
            modifier = Modifier.padding(16.dp).horizontalScroll(rememberScrollState()),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
