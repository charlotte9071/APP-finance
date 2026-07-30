package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Double.toCurrencyBrl(): String {
    val ptBr = Locale("pt", "BR")
    val formatter = NumberFormat.getCurrencyInstance(ptBr)
    return formatter.format(this)
}

fun Long.toDateBrl(): String {
    val sdf = SimpleDateFormat("dd 'de' MMM, yyyy", Locale("pt", "BR"))
    return sdf.format(Date(this))
}

fun Long.toShortDateBrl(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    return sdf.format(Date(this))
}
