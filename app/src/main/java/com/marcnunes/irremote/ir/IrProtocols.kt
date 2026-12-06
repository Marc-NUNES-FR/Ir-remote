package com.marcnunes.irremote.ir

import kotlin.math.roundToInt

object IrProtocols {

    class UnsupportedProtocolException(protocol: String) : Exception("Protocole non supporté : $protocol")

    data class Signal(val carrierHz: Int, val pattern: IntArray)

    fun encode(protocol: String, addressHex: String, commandHex: String): Signal {
        val addr = hexBytes(addressHex)
        val cmd = hexBytes(commandHex)
        return when (protocol.uppercase().replace("_", "").replace(" ", "")) {
            "NEC" -> nec(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0)
            "NECEXT" -> necExt(addr16(addr), cmd.getOrNull(0) ?: 0)
            "SAMSUNG32", "SAMSUNG" -> samsung32(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0)
            "SIRC" -> sirc(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0, 5)
            "SIRC15" -> sirc(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0, 8)
            "SIRC20" -> sirc(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0, 13)
            "RC5", "RC5X" -> rc5(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0)
            "RC6", "RC6MODE0" -> rc6(addr.getOrNull(0) ?: 0, cmd.getOrNull(0) ?: 0)
            else -> throw UnsupportedProtocolException(protocol)
        }
    }

    private fun hexBytes(hex: String): IntArray {
        val clean = hex.replace(" ", "").lowercase()
        val bytes = mutableListOf<Int>()
        var i = 0
        while (i + 1 < clean.length) {
            bytes.add(clean.substring(i, i + 2).toInt(16))
            i += 2
        }
        if (bytes.isEmpty() && clean.isNotEmpty()) {
            bytes.add(clean.toInt(16))
        }
        return bytes.toIntArray()
    }

    private fun addr16(bytes: IntArray): Int = (bytes.getOrNull(0) ?: 0) or ((bytes.getOrNull(1) ?: 0) shl 8)

    private fun nec(address: Int, command: Int): Signal {
        val pattern = mutableListOf(9000, 4500)
        val bits = mutableListOf<Int>()
        bits(bits, listOf(address and 0xFF, address.inv() and 0xFF, command and 0xFF, command.inv() and 0xFF))
        appendBits(pattern, bits)
        pattern.add(560)
        return Signal(38000, pattern.toIntArray())
    }

    private fun necExt(address: Int, command: Int): Signal {
        val pattern = mutableListOf(9000, 4500)
        val bits = mutableListOf<Int>()
        for (i in 0 until 16) bits.add((address shr i) and 1)
        bits(bits, listOf(command and 0xFF, command.inv() and 0xFF))
        appendBits(pattern, bits)
        pattern.add(560)
        return Signal(38000, pattern.toIntArray())
    }

    private fun samsung32(address: Int, command: Int): Signal {
        val pattern = mutableListOf(4500, 4500)
        val bits = mutableListOf<Int>()
        bits(bits, listOf(address and 0xFF, address.inv() and 0xFF, command and 0xFF, command.inv() and 0xFF))
        appendSamsungBits(pattern, bits)
        pattern.add(550)
        return Signal(38000, pattern.toIntArray())
    }

    private fun sirc(address: Int, command: Int, addressBits: Int): Signal {
        val pattern = mutableListOf<Int>()
        repeat(2) {
            pattern.add(2400)
            pattern.add(600)
            for (i in 0 until 7) sircBit(pattern, (command shr i) and 1)
            for (i in 0 until addressBits) sircBit(pattern, (address shr i) and 1)
            pattern.add(0)
            if (pattern.last() == 0) pattern.removeAt(pattern.size - 1)
            pattern.add(45000)
        }
        return Signal(40000, pattern.toIntArray())
    }

    private fun rc5(address: Int, command: Int): Signal {
        val half = 889
        val bits = mutableListOf(1, 1, 0)
        for (i in 4 downTo 0) bits.add((address shr i) and 1)
        for (i in 5 downTo 0) bits.add((command shr i) and 1)
        val pattern = mutableListOf<Int>()
        bits.forEachIndexed { index, bit ->
            val first = if (index == 0) bit == 1 else bit != bits[index - 1]
            if (first) {
                pattern.add(half)
                pattern.add(half)
            } else {
                pattern.add(0)
                pattern.add(half)
                pattern.add(half)
                pattern.add(0)
            }
        }
        if (pattern.firstOrNull() == 0) pattern.removeAt(0)
        if (pattern.last() == 0) pattern.removeAt(pattern.size - 1)
        return Signal(36000, pattern.toIntArray())
    }

    private fun rc6(address: Int, command: Int): Signal {
        val half = 444
        val pattern = mutableListOf(2666, 889)
        rc6Toggle(pattern)
        val bits = mutableListOf<Int>()
        for (i in 7 downTo 0) bits.add((address shr i) and 1)
        for (i in 7 downTo 0) bits.add((command shr i) and 1)
        bits.forEachIndexed { index, bit ->
            val first = if (index == 0) bit == 1 else bit != bits[index - 1]
            if (first) {
                pattern.add(half)
                pattern.add(half)
            } else {
                pattern.add(0)
                pattern.add(half)
                pattern.add(half)
                pattern.add(0)
            }
        }
        if (pattern.firstOrNull() == 0) pattern.removeAt(0)
        if (pattern.last() == 0) pattern.removeAt(pattern.size - 1)
        return Signal(36000, pattern.toIntArray())
    }

    private fun rc6Toggle(pattern: MutableList<Int>) {
        pattern.add(0)
        pattern.add(888)
        pattern.add(888)
        pattern.add(0)
    }

    private fun bits(out: MutableList<Int>, bytes: List<Int>) {
        bytes.forEach { byte ->
            for (i in 0 until 8) out.add((byte shr i) and 1)
        }
    }

    private fun appendBits(pattern: MutableList<Int>, bits: List<Int>) {
        bits.forEach { bit ->
            pattern.add(560)
            pattern.add(if (bit == 1) 1690 else 560)
        }
    }

    private fun appendSamsungBits(pattern: MutableList<Int>, bits: List<Int>) {
        bits.forEach { bit ->
            pattern.add(550)
            pattern.add(if (bit == 1) 1650 else 450)
        }
    }

    private fun sircBit(pattern: MutableList<Int>, bit: Int) {
        pattern.add(600)
        pattern.add(if (bit == 1) 1200 else 600)
    }
}
