package com.nicolas.microinternships.core.ui.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatea un monto en COP con separador de miles colombiano.
 * Ej: 50000L -> "COP $50.000"
 */
fun formatCop(amount: Long): String {
    val nf = NumberFormat.getInstance(Locale("es", "CO"))
    nf.maximumFractionDigits = 0
    return "COP $${nf.format(amount)}"
}
