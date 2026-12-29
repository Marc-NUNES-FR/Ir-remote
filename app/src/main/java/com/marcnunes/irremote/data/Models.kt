package com.marcnunes.irremote.data

data class IrCode(
    val name: String,
    val type: String,
    val protocol: String? = null,
    val address: String? = null,
    val command: String? = null,
    val frequency: Int? = null,
    val dutyCycle: Double? = null,
    val data: List<Int>? = null,
)

data class IrRemote(
    val key: String,
    val file: String,
    val codes: List<IrCode>,
) {
    private val byName: Map<String, IrCode> =
        codes.associateBy { it.name.lowercase().filter { c -> c.isLetterOrDigit() } }

    fun findCode(vararg candidates: String): IrCode? =
        candidates.firstNotNullOfOrNull { candidate ->
            byName[candidate.lowercase().filter { c -> c.isLetterOrDigit() }]
        }

    fun findDigit(digit: Char): IrCode? = findCode(digit.toString(), "KEY_$digit", "Digit_$digit", "NUM_$digit")
}

data class SavedRemote(
    val label: String,
    val deviceType: String,
    val file: String,
    val remoteKey: String,
)

data class BrandEntry(
    val deviceType: String,
    val brand: String,
    val file: String,
)
