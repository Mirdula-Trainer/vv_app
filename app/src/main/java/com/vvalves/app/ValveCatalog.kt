package com.vvalves.app

import androidx.annotation.DrawableRes

internal enum class ValveCategory(val label: String, val description: String) {
    PIPING("Piping", "Valves for piping and water systems"),
    INDUSTRIAL("Industrial", "Valves for industrial process systems")
}

internal data class Valve(
    val id: String,
    val category: ValveCategory,
    val type: String,
    val pressureClass: String,
    val material: String,
    val connection: String,
    val photos: List<ValvePhoto> = emptyList()
)

internal data class ValvePhoto(@DrawableRes val resource: Int, val description: String)

internal val sampleValves = listOf(
    Valve("P-01", ValveCategory.PIPING, "Ball", "PN 16", "Brass", "Threaded"),
    Valve("P-02", ValveCategory.PIPING, "Gate", "PN 16", "Ductile iron", "Flanged"),
    Valve("P-03", ValveCategory.PIPING, "Check", "PN 10", "Brass", "Threaded"),
    Valve("I-01", ValveCategory.INDUSTRIAL, "Ball", "Class 150", "Stainless steel", "Flanged"),
    Valve("I-02", ValveCategory.INDUSTRIAL, "Globe", "Class 300", "Carbon steel", "Flanged"),
    Valve("I-03", ValveCategory.INDUSTRIAL, "Check", "Class 150", "Carbon steel", "Wafer")
)
