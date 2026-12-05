package com.example.util

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.local.VehicleEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatPriceFcfa(price: Long): String {
    val nf = NumberFormat.getInstance(Locale.FRANCE)
    return "${nf.format(price)} FCFA"
}

fun formatMileage(km: Int): String {
    val nf = NumberFormat.getInstance(Locale.FRANCE)
    return "${nf.format(km)} km"
}

fun formatDateTime(millis: Long): String {
    return SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.FRANCE).format(Date(millis))
}

fun formatTimeShort(millis: Long): String {
    return SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(millis))
}

fun availabilityLabelFr(status: String): String = when (status) {
    VehicleEntity.AVAIL_AVAILABLE -> "Disponible"
    VehicleEntity.AVAIL_RESERVED -> "Réservée"
    VehicleEntity.AVAIL_SOLD -> "Vendue"
    VehicleEntity.AVAIL_ARCHIVED -> "Archivée"
    else -> status
}

fun vehicleTypeLabelFr(type: String): String = when (type) {
    VehicleEntity.TYPE_MOTO -> "Moto Électrique"
    VehicleEntity.TYPE_TRICYCLE -> "Tricycle"
    else -> "Véhicule"
}

fun vehicleTypeShortFr(type: String): String = when (type) {
    VehicleEntity.TYPE_MOTO -> "Moto Élec."
    VehicleEntity.TYPE_TRICYCLE -> "Tricycle"
    else -> "Auto"
}

fun buildWhatsAppUrgentUrl(phone: String = "777308383"): String {
    val digits = phone.trim().filter { it.isDigit() }
    return "https://wa.me/$digits"
}

@DrawableRes
fun drawableForVehicleName(name: String): Int = when (name) {
    "img_car_suv_gold" -> R.drawable.img_car_suv_gold
    "img_car_sedan_white" -> R.drawable.img_car_sedan_white
    "img_car_coupe_sport" -> R.drawable.img_car_coupe_sport
    "img_hero_showroom" -> R.drawable.img_hero_showroom
    "ic_ndao_emblem" -> R.drawable.ic_ndao_emblem
    else -> R.drawable.img_hero_showroom
}
