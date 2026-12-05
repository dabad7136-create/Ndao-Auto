package com.example.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.RecoveryRequestEntity
import com.example.ui.components.NdaoMonogramBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalNdaoBrandColors
import com.example.util.formatDateTime

enum class AuthMode { LOGIN, REGISTER, RECOVERY }

@Composable
fun AuthFlowHost(
    authError: String?,
    authSuccess: String?,
    recoveryRequestsForPhone: List<RecoveryRequestEntity>,
    onClearFeedback: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String, String, Boolean, () -> Unit) -> Unit,
    onSubmitRecovery: (String, String, String) -> Unit,
    onWatchRecoveryPhone: (String) -> Unit,
    onCompleteReset: (Long, String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    val brandColors = LocalNdaoBrandColors.current

    if (mode != AuthMode.LOGIN) {
        BackHandler {
            onClearFeedback()
            mode = AuthMode.LOGIN
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(brandColors.headerContainer)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Deep Navy Brand Hero matching Screen 1
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NdaoMonogramBadge(
                size = 64.dp,
                containerColor = brandColors.onHeaderContainer.copy(alpha = 0.12f),
                contentColor = brandColors.onHeaderContainer,
                borderColor = brandColors.onHeaderContainer.copy(alpha = 0.25f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "NDAO' AUTO",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = brandColors.onHeaderContainer
            )
            Text(
                text = "Des véhicules pour un avenir plus propre",
                style = MaterialTheme.typography.bodyMedium,
                color = brandColors.onHeaderContainer.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }

        // Overlapping Rounded Sheet
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (authError != null) {
                    Surface(
                        color = CrimsonError.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, CrimsonError),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_error_banner")
                    ) {
                        Text(
                            text = authError,
                            color = CrimsonError,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                if (authSuccess != null) {
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, EmeraldSuccess),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_success_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = authSuccess,
                                color = EmeraldSuccess,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                when (mode) {
                    AuthMode.LOGIN -> LoginCard(
                        onLogin = onLogin,
                        onForgotPassword = {
                            onClearFeedback()
                            mode = AuthMode.RECOVERY
                        },
                        onCreateAccount = {
                            onClearFeedback()
                            mode = AuthMode.REGISTER
                        }
                    )

                    AuthMode.REGISTER -> RegisterCard(
                        onBack = {
                            onClearFeedback()
                            mode = AuthMode.LOGIN
                        },
                        onSubmit = { last, first, phone, user, pass, confirm, terms ->
                            onRegister(last, first, phone, user, pass, confirm, terms) {
                                mode = AuthMode.LOGIN
                            }
                        }
                    )

                    AuthMode.RECOVERY -> RecoveryCard(
                        requests = recoveryRequestsForPhone,
                        onBack = {
                            onClearFeedback()
                            mode = AuthMode.LOGIN
                        },
                        onWatchPhone = onWatchRecoveryPhone,
                        onSubmitRecovery = onSubmitRecovery,
                        onCompleteReset = { reqId, newP, confP ->
                            onCompleteReset(reqId, newP, confP) {
                                mode = AuthMode.LOGIN
                            }
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LoginCard(
    onLogin: (String, String) -> Unit,
    onForgotPassword: () -> Unit,
    onCreateAccount: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Connexion", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Accédez à votre espace NDAO' AUTO : véhicules, motos électriques & tricycles.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = identifier,
            onValueChange = { identifier = it },
            label = { Text("Téléphone ou identifiant") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_identifier_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(
                        if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Afficher le mot de passe"
                    )
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Button(
            onClick = { onLogin(identifier, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Se connecter", fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.testTag("forgot_password_link")
            ) {
                Text("Mot de passe oublié ?")
            }
            TextButton(
                onClick = onCreateAccount,
                modifier = Modifier.testTag("create_account_link")
            ) {
                Text("Créer un compte", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Sécurité BCrypt active • Récupération contrôlée par le propriétaire.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RegisterCard(
    onBack: () -> Unit,
    onSubmit: (String, String, String, String, String, String, Boolean) -> Unit
) {
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(true) }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Créer un compte", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Rejoignez NDAO' AUTO et trouvez votre véhicule idéal.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Nom") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_lastname_input")
        )
        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("Prénom") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_firstname_input")
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Téléphone") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_phone_input")
        )
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Identifiant") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_username_input")
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(
                        if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Afficher"
                    )
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_password_input")
        )
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirmation du mot de passe") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_confirm_password_input")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = acceptedTerms,
                onCheckedChange = { acceptedTerms = it },
                modifier = Modifier.testTag("register_terms_checkbox")
            )
            Text(
                "J'accepte les conditions d'utilisation et la politique de confidentialité de NDAO' AUTO.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                onSubmit(lastName, firstName, phone, username, password, confirmPassword, acceptedTerms)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("register_submit_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("S'inscrire", fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Vous avez déjà un compte ?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onBack) {
                Text("Se connecter", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RecoveryCard(
    requests: List<RecoveryRequestEntity>,
    onBack: () -> Unit,
    onWatchPhone: (String) -> Unit,
    onSubmitRecovery: (String, String, String) -> Unit,
    onCompleteReset: (Long, String, String) -> Unit
) {
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val activeAuthorizedRequest = requests.firstOrNull {
        it.status == RecoveryRequestEntity.STATUS_AUTHORIZED &&
            System.currentTimeMillis() <= it.expiresAt
    }
    val latestRequest = requests.firstOrNull()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Text("Récupération de compte", style = MaterialTheme.typography.headlineMedium)
            }

            Text(
                "Aucun code SMS requis. Votre demande est examinée directement par le propriétaire de NDAO'AUTO.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Nom") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_lastname_input")
            )
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Prénom") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_firstname_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    onWatchPhone(it)
                },
                label = { Text("Numéro de téléphone associé au compte") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_phone_input")
            )

            Button(
                onClick = { onSubmitRecovery(lastName, firstName, phone) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("recovery_submit_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Envoyer au propriétaire", fontWeight = FontWeight.Bold)
            }

            if (latestRequest != null) {
                val (statusLabel, statusColor) = when (latestRequest.status) {
                    RecoveryRequestEntity.STATUS_AUTHORIZED -> "Autorisée — Définissez votre nouveau mot de passe" to EmeraldSuccess
                    RecoveryRequestEntity.STATUS_REJECTED -> "Refusée par le propriétaire" to CrimsonError
                    RecoveryRequestEntity.STATUS_USED -> "Déjà utilisée" to MaterialTheme.colorScheme.onSurfaceVariant
                    else -> "En attente de la décision du propriétaire" to AmberWarning
                }
                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recovery_status_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Statut : $statusLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = statusColor
                        )
                        Text(
                            "Demande du ${formatDateTime(latestRequest.createdAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (activeAuthorizedRequest != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Définir un nouveau mot de passe",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldSuccess
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Nouveau mot de passe") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_new_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirmer le nouveau mot de passe") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_confirm_password_input")
                )
                Button(
                    onClick = {
                        onCompleteReset(activeAuthorizedRequest.id, newPassword, confirmPassword)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_password_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) {
                    Text("Enregistrer le nouveau mot de passe", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
