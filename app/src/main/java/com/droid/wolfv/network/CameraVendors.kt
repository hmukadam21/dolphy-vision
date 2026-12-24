package com.droid.wolfv.network

/**
 * Heuristic MAC-prefix (OUI) lookup for devices commonly used as cameras.
 *
 * A MAC match only tells you a device was *made by* a company that makes
 * cameras — not that it is one. The strong "this is a camera" signal comes
 * from open RTSP/ONVIF ports (see CameraNetworkScanner). This table adds a
 * softer hint for devices whose ports are closed or filtered.
 *
 * SURVEILLANCE vendors make cameras/NVRs almost exclusively -> stronger hint.
 * IOT vendors make cameras among many other products -> weaker hint.
 */
object CameraVendors {

    enum class Category { SURVEILLANCE, IOT }

    data class Vendor(val name: String, val category: Category)

    // OUI (first 3 bytes, uppercase, colon-separated) -> vendor.
    // Curated from well-known assignments; not exhaustive.
    private val OUI: Map<String, Vendor> = buildMap {
        fun s(name: String, vararg prefixes: String) =
            prefixes.forEach { put(it.uppercase(), Vendor(name, Category.SURVEILLANCE)) }
        fun i(name: String, vararg prefixes: String) =
            prefixes.forEach { put(it.uppercase(), Vendor(name, Category.IOT)) }

        // Dedicated surveillance / CCTV makers
        s("Hikvision", "44:19:B6", "4C:BD:8F", "28:57:BE", "C0:56:E3", "BC:AD:28", "54:C4:15", "A4:14:37", "C8:9E:43")
        s("Dahua", "3C:EF:8C", "90:02:A9", "14:A7:8B", "08:ED:ED", "24:52:6A", "E0:50:8B", "FC:5F:49")
        s("Axis Communications", "00:40:8C", "AC:CC:8E", "B8:A4:4F", "E8:27:25")
        s("Hanwha / Samsung Techwin", "00:09:18", "E4:30:22")
        s("Bosch Security", "00:07:5F", "00:1C:44")
        s("Vivotek", "00:02:D1")
        s("Reolink", "EC:71:DB")
        s("Amcrest", "9C:8E:CD", "3C:B3:52")
        s("Foscam", "00:62:6E", "E8:AB:FA")
        s("Uniview", "48:EA:63")

        // Smart-home / IoT makers (often, but not always, cameras)
        i("Wyze", "2C:AA:8E", "7C:78:B2", "D0:3F:27")
        i("Ring / Amazon", "00:FC:8B", "34:D2:70", "FC:A1:83", "74:C2:46", "68:37:E9")
        i("Google Nest", "64:16:66", "18:B4:30", "F4:F5:D8", "6C:AD:F8", "1C:F2:9A")
        i("Arlo / Netgear", "40:5D:82", "9C:3D:CF", "A0:40:A0")
        i("Tuya Smart", "10:D5:61", "68:57:2D", "D8:1F:12", "50:02:91", "A4:C1:38")
        i("TP-Link / Tapo", "50:C7:BF", "AC:84:C6", "5C:A6:E6", "98:DA:C4", "00:31:92")
        i("Xiaomi", "28:6C:07", "34:CE:00", "50:8F:4C", "64:09:80", "F0:B4:29", "78:11:DC")
        i("Ubiquiti", "24:5A:4C", "78:8A:20", "FC:EC:DA", "68:D7:9A", "E0:63:DA")
        i("Eufy / Anker", "E0:91:F5", "A0:93:47")
    }

    /** Returns the vendor if the MAC's OUI is in the table, else null. */
    fun lookup(mac: String?): Vendor? {
        if (mac.isNullOrBlank()) return null
        val norm = mac.replace("-", ":").uppercase()
        val parts = norm.split(":")
        if (parts.size < 3) return null
        val prefix = "${parts[0]}:${parts[1]}:${parts[2]}"
        return OUI[prefix]
    }
}
