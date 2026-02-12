package com.example.elddriver.bluetooth

data class ObdSnapshot(
    val speedKmh: Float?,
    val engineOn: Boolean,
    val odometerMiles: Double? = null,
    val engineHours: Double? = null,
    val engineLoad: Float? = null,
    val coolantTemp: Float? = null,
    val faultCodes: List<String> = emptyList()
)

object ObdDataParser {

    fun parse(raw: String): ObdSnapshot {
        // Example: SPEED:45;RPM:1800;IGN:1;ODO:12345.6;EH:100.5;LOAD:45.5;TEMP:90;DTC:P0300,P0171
        val parts = raw.split(";")
        var speed: Float? = null
        var engineOn = false
        var odo: Double? = null
        var eh: Double? = null
        var load: Float? = null
        var temp: Float? = null
        var dtcs: List<String> = emptyList()

        for (p in parts) {
            when {
                p.startsWith("SPEED:") ->
                    speed = p.removePrefix("SPEED:").toFloatOrNull()
                p.startsWith("IGN:") ->
                    engineOn = p.removePrefix("IGN:") == "1"
                p.startsWith("ODO:") ->
                    odo = p.removePrefix("ODO:").toDoubleOrNull()
                p.startsWith("EH:") ->
                    eh = p.removePrefix("EH:").toDoubleOrNull()
                p.startsWith("LOAD:") ->
                    load = p.removePrefix("LOAD:").toFloatOrNull()
                p.startsWith("TEMP:") ->
                    temp = p.removePrefix("TEMP:").toFloatOrNull()
                p.startsWith("DTC:") ->
                    dtcs = p.removePrefix("DTC:").split(",").filter { it.isNotBlank() }
            }
        }

        return ObdSnapshot(
            speedKmh = speed,
            engineOn = engineOn,
            odometerMiles = odo,
            engineHours = eh,
            engineLoad = load,
            coolantTemp = temp,
            faultCodes = dtcs
        )
    }
}
