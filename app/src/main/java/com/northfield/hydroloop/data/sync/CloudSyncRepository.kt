package com.northfield.hydroloop.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.hydroloop.BuildConfig
import com.northfield.hydroloop.domain.GlycolMix
import com.northfield.hydroloop.domain.ZoneInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isAvailable: Boolean = false,
    val signedInEmail: String? = null,
    val uid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

data class SyncProjectPayload(
    val projectId: String,
    val projectName: String,
    val glycolMix: GlycolMix,
    val maxLoopCapFt: Double,
    val zones: List<ZoneInput>,
    val backupJson: String,
)

class CloudSyncRepository(private val context: Context) {

    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    init {
        refreshAuthState()
    }

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun refreshAuthState() {
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.value = CloudSyncState(
            isAvailable = auth != null,
            signedInEmail = user?.email,
            uid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Cloud services unavailable offline"))

        val clientId = resolveWebClientId()
        if (clientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Google OAuth client ID not configured"))
        }

        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email ?: "Signed-in Installer"
            refreshAuthState()
            email
        }.onFailure { err ->
            _state.value = _state.value.copy(statusMessage = err.localizedMessage)
        }
    }

    suspend fun syncProject(payload: SyncProjectPayload): Result<Long> = withContext(Dispatchers.IO) {
        val projectId = payload.projectId
        val projectName = payload.projectName
        val glycolMix = payload.glycolMix
        val maxLoopCapFt = payload.maxLoopCapFt
        val zones = payload.zones
        val backupJson = payload.backupJson
        val auth = getTenantAuth()
        val firestore = getNamedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || firestore == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to sync projects"))
        }

        _state.value = _state.value.copy(isSyncing = true, statusMessage = null)
        return@withContext runCatching {
            val now = System.currentTimeMillis()
            val userRoot = firestore.collection("users").document(uid)

            val jobDoc = mapOf(
                "projectId" to projectId,
                "projectName" to projectName,
                "glycolMix" to glycolMix.name,
                "maxLoopCapFt" to maxLoopCapFt,
                "zoneCount" to zones.size,
                "updatedAtMs" to now,
            )
            userRoot.collection("records").document("hydronic_jobs")
                .collection("items").document(projectId)
                .set(jobDoc, SetOptions.merge())
                .await()

            for (zone in zones) {
                val zoneDoc = mapOf(
                    "projectId" to projectId,
                    "name" to zone.name,
                    "lengthFt" to zone.lengthFt,
                    "widthFt" to zone.widthFt,
                    "tubingSpacing" to zone.tubingSpacing.name,
                    "pexSize" to zone.pexSize.name,
                    "updatedAtMs" to now,
                )
                userRoot.collection("records").document("manifold_zones")
                    .collection("items").document(zone.id)
                    .set(zoneDoc, SetOptions.merge())
                    .await()
            }

            userRoot.collection("backups").document(projectId)
                .set(mapOf("payload" to backupJson, "updatedAtMs" to now), SetOptions.merge())
                .await()

            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = "Synced $projectName",
            )
            now
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Cloud sync failed",
            )
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthState()
    }

    private fun resolveWebClientId(): String {
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()) {
            return BuildConfig.GOOGLE_WEB_CLIENT_ID
        }
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (resId != 0) context.getString(resId) else ""
    }
}
