package com.example.data.repository

import android.util.Log
import com.example.data.local.NdaoDatabase
import com.example.data.local.VehicleEntity
import com.example.util.vehicleTypeLabelFr
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "CarAiRepository"

sealed interface AiChatState {
    data object Idle : AiChatState
    data object Loading : AiChatState
    data class Streaming(val partialText: String) : AiChatState
    data class Success(val text: String) : AiChatState
    data class Error(val message: String) : AiChatState
}

class CarAiRepository(private val db: NdaoDatabase) {

    // Lazy initialization per Firebase AI Logic contract
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "Tu es le conseiller automobile officiel et exclusif de la maison de luxe NDAO'AUTO. " +
                        "Tu réponds en français (ou en anglais si l'utilisateur écrit en anglais) avec un ton raffiné, précis et commercial. " +
                        "RÈGLE ABSOLUE : Utilise EXCLUSIVEMENT les informations des véhicules validés par le propriétaire fournies dans le contexte de chaque question. " +
                        "Ne invente jamais de voiture, de prix, de kilométrage ou de remise qui ne figure pas dans la liste fournie. " +
                        "Si un client demande un modèle absent du catalogue NDAO'AUTO, indique poliment qu'il n'est pas en stock actuellement et recommande les alternatives les plus proches disponibles dans le catalogue."
                )
            }
        )
    }

    fun askAssistantStream(userQuestion: String): Flow<AiChatState> = flow {
        emit(AiChatState.Loading)
        val vehicles = db.vehicleDao().getActiveVehiclesOnce()
        val catalogContext = buildCatalogContext(vehicles)

        val fullPrompt = """
            CATALOGUE OFFICIEL VALIDÉ PAR LE PROPRIÉTAIRE NDAO'AUTO :
            $catalogContext

            QUESTION DU CLIENT :
            $userQuestion
        """.trimIndent()

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(fullPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(AiChatState.Streaming(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiChatState.Success(accumulated.toString()))
            } else {
                emit(AiChatState.Error("L'assistant n'a retourné aucune réponse. Veuillez réessayer."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini AI request timed out", e)
            emit(AiChatState.Error("La requête a expiré après 60 secondes. Vérifiez votre connexion et réessayez."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic error", e)
            emit(AiChatState.Error(e.localizedMessage ?: "Erreur lors de la communication avec l'assistant IA."))
        }
    }

    private fun buildCatalogContext(vehicles: List<VehicleEntity>): String {
        if (vehicles.isEmpty()) return "Aucun véhicule, moto électrique ou tricycle disponible actuellement."
        return vehicles.joinToString("\n") { v ->
            val avail = when (v.availability) {
                VehicleEntity.AVAIL_AVAILABLE -> "Disponible"
                VehicleEntity.AVAIL_RESERVED -> "Réservé"
                VehicleEntity.AVAIL_SOLD -> "Vendu"
                else -> v.availability
            }
            val typeLabel = vehicleTypeLabelFr(v.vehicleType)
            val extraSpecs = buildList {
                if (v.engineOrBatterySpec.isNotBlank()) add("Moteur/Batterie: ${v.engineOrBatterySpec}")
                if (v.batteryRangeKm > 0) add("Autonomie: ${v.batteryRangeKm} km")
                if (v.payloadKg > 0) add("Charge utile: ${v.payloadKg} kg")
            }.joinToString(" | ")
            "- [${v.reference}] [$typeLabel] ${v.brand} ${v.model} ${v.version} (${v.year}) | Catégorie: ${v.category} | " +
                "Prix: ${v.priceFcfa} FCFA | Km: ${v.mileageKm} km | Énergie: ${v.fuel} | " +
                "Boîte: ${v.transmission} | Couleur: ${v.color} | État: ${v.condition} | Statut: $avail" +
                (if (extraSpecs.isNotBlank()) " | $extraSpecs" else "") +
                " | Description: ${v.description}"
        }
    }
}
