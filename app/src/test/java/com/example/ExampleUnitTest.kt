package com.example

import com.example.data.local.AnnouncementEntity
import com.example.data.local.RecoveryRequestEntity
import com.example.data.local.UserEntity
import com.example.data.local.VehicleEntity
import com.example.security.BCrypt
import com.example.ui.theme.NdaoThemes
import com.example.util.availabilityLabelFr
import com.example.util.buildWhatsAppUrgentUrl
import com.example.util.formatMileage
import com.example.util.formatPriceFcfa
import com.example.util.vehicleTypeLabelFr
import com.example.util.vehicleTypeShortFr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun owner_bcrypt_password_hash_is_valid_and_never_plaintext() {
        val hash = BCrypt.hashpw("NdaoAuto8383", BCrypt.gensalt(10))
        assertTrue("Hash should use $2a$10$ prefix", hash.startsWith("$2a$10$"))
        assertFalse("Hash must never equal plaintext", hash == "NdaoAuto8383")
        assertTrue(BCrypt.checkpw("NdaoAuto8383", hash))
        assertFalse(BCrypt.checkpw("WrongPass123", hash))
    }

    @Test
    fun user_registration_passwords_hash_independently_with_unique_salts() {
        val hash1 = BCrypt.hashpw("ClientPass2026", BCrypt.gensalt(10))
        val hash2 = BCrypt.hashpw("ClientPass2026", BCrypt.gensalt(10))
        assertFalse("Each user gets a distinct salt", hash1 == hash2)
        assertTrue(BCrypt.checkpw("ClientPass2026", hash1))
        assertTrue(BCrypt.checkpw("ClientPass2026", hash2))
    }

    @Test
    fun recovery_request_status_constants_and_roles_are_well_formed() {
        assertEquals("OWNER", UserEntity.ROLE_OWNER)
        assertEquals("USER", UserEntity.ROLE_USER)
        assertEquals("BLACKLISTED", UserEntity.STATUS_BLACKLISTED)
        assertEquals("PENDING", RecoveryRequestEntity.STATUS_PENDING)
        assertEquals("AUTHORIZED", RecoveryRequestEntity.STATUS_AUTHORIZED)
        assertEquals("REJECTED", RecoveryRequestEntity.STATUS_REJECTED)
        assertEquals("USED", RecoveryRequestEntity.STATUS_USED)
    }

    @Test
    fun formatters_render_fcfa_mileage_and_availability() {
        assertTrue(formatPriceFcfa(98_500_000L).endsWith("FCFA"))
        assertTrue(formatMileage(4_200).endsWith("km"))
        assertEquals("Disponible", availabilityLabelFr(VehicleEntity.AVAIL_AVAILABLE))
        assertEquals("Réservée", availabilityLabelFr(VehicleEntity.AVAIL_RESERVED))
        assertEquals("Vendue", availabilityLabelFr(VehicleEntity.AVAIL_SOLD))
    }

    @Test
    fun app_exposes_12_distinct_themes_and_no_fake_default_media() {
        assertEquals(12, NdaoThemes.size)
        assertEquals(12, NdaoThemes.map { it.name }.distinct().size)
        val ann = AnnouncementEntity(vehicleId = 1L, title = "Test", description = "", priceFcfa = 1000L)
        assertEquals("", ann.thumbnailRes)
        assertEquals(0, ann.likesCount)
        assertEquals(0, ann.commentsCount)
        assertEquals(VehicleEntity.TYPE_VEHICLE, ann.vehicleType)
    }

    @Test
    fun vehicle_types_whatsapp_url_and_labels_are_correct() {
        assertEquals("VEHICULE", VehicleEntity.TYPE_VEHICLE)
        assertEquals("MOTO", VehicleEntity.TYPE_MOTO)
        assertEquals("TRICYCLE", VehicleEntity.TYPE_TRICYCLE)
        assertEquals("Véhicule", vehicleTypeLabelFr(VehicleEntity.TYPE_VEHICLE))
        assertEquals("Moto Électrique", vehicleTypeLabelFr(VehicleEntity.TYPE_MOTO))
        assertEquals("Tricycle", vehicleTypeLabelFr(VehicleEntity.TYPE_TRICYCLE))
        assertEquals("Moto Élec.", vehicleTypeShortFr(VehicleEntity.TYPE_MOTO))
        assertEquals("https://wa.me/777308383", buildWhatsAppUrgentUrl("777308383"))
    }
}
