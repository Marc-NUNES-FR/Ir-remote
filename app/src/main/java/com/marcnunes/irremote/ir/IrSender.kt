package com.marcnunes.irremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import com.marcnunes.irremote.data.IrCode

class IrSender(context: Context) {

    private val manager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    val hasEmitter: Boolean get() = manager?.hasIrEmitter() == true

    fun send(code: IrCode) {
        val ir = manager ?: throw IllegalStateException("Aucun émetteur IR sur cet appareil")
        when (code.type.lowercase()) {
            "raw" -> {
                val frequency = code.frequency ?: 38000
                val pattern = code.data.orEmpty().map { it.coerceAtLeast(0) }.toIntArray()
                if (pattern.isEmpty()) throw IllegalStateException("Signal brut vide")
                ir.transmit(frequency, pattern)
            }
            "parsed" -> {
                val protocol = code.protocol.orEmpty()
                val signal = IrProtocols.encode(protocol, code.address.orEmpty(), code.command.orEmpty())
                ir.transmit(signal.carrierHz, signal.pattern)
            }
            else -> throw IllegalStateException("Type de code inconnu : " + code.type)
        }
    }
}
