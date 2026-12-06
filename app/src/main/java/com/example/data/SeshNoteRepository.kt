package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class SeshNoteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isCurrentAuthMaker(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && isAppMakerEmail(user.email)
    }

    fun observeSessions(userId: String): Flow<List<SessionEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId).collection("sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SessionEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeStash(userId: String): Flow<List<StashStrain>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/stash"
        emitAll(
            db.collection("users").document(userId).collection("stash")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StashStrain::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeSpots(userId: String): Flow<List<SmokeSpot>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/spots"
        emitAll(
            db.collection("users").document(userId).collection("spots")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SmokeSpot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeCards(userId: String): Flow<List<CollectibleCard>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/cards"
        emitAll(
            db.collection("users").document(userId).collection("cards")
                .orderBy("unlockedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CollectibleCard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeCardTrades(): Flow<List<CardTrade>> = flow {
        val path = "cardTrades"
        emitAll(
            db.collection("cardTrades")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(80)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CardTrade::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        logFirestoreFlowError(error, uid, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeWonderTrades(): Flow<List<WonderTradeCapsule>> = flow {
        val path = "wonderTrades"
        emitAll(
            db.collection("wonderTrades")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WonderTradeCapsule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        logFirestoreFlowError(error, uid, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observePackProgress(userId: String): Flow<PackProgress> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/settings/packProgress"
        emitAll(
            db.collection("users").document(userId).collection("settings").document("packProgress")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PackProgress::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: PackProgress(userId = userId)
                    } else {
                        PackProgress(userId = userId)
                    }
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val path = "communityPosts"
        emitAll(
            db.collection("communityPosts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        logFirestoreFlowError(error, uid, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeWellnessSettings(userId: String): Flow<WellnessSettings> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/settings/wellness"
        emitAll(
            db.collection("users").document(userId).collection("settings").document("wellness")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            WellnessSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: WellnessSettings(userId = userId)
                    } else {
                        WellnessSettings(userId = userId)
                    }
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeNewsPreferences(userId: String): Flow<NewsPreferences> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/settings/news"
        emitAll(
            db.collection("users").document(userId).collection("settings").document("news")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            NewsPreferences::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: NewsPreferences(userId = userId)
                    } else {
                        NewsPreferences(userId = userId)
                    }
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeFollowing(userId: String): Flow<Set<String>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.map { it.id }.toSet()
                }
                .catch { error ->
                    logFirestoreFlowError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAllProfiles(): Flow<Map<String, UserProfile>> = flow {
        val path = "userProfiles"
        emitAll(
            db.collection("userProfiles")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { profile ->
                        profile.userId.ifBlank { profile.id }
                    }.filterKeys { it.isNotBlank() }
                }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        logFirestoreFlowError(error, uid, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }.flowOn(Dispatchers.Default)

    suspend fun fetchLikedPostIds(userId: String, postIds: List<String>): Set<String> =
        withContext(Dispatchers.IO) {
            if (postIds.isEmpty()) return@withContext emptySet()
            try {
                coroutineScope {
                    postIds.take(50).map { postId ->
                        async {
                            val snap = db.collection("communityPosts")
                                .document(postId)
                                .collection("likes")
                                .document(userId)
                                .get()
                                .await()
                            if (snap.exists()) postId else null
                        }
                    }.awaitAll().filterNotNull().toSet()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptySet()
            }
        }

    suspend fun addSession(entry: SessionEntry): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions"
        return try {
            val uid = requireUserId()
            val trimmedName = entry.strainName.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Strain name is required." }

            val docRef = db.collection("users").document(uid).collection("sessions").document()
            docPath = docRef.path

            val sanitizedMoments = entry.moments.take(20).map { m ->
                mapOf(
                    "timestampSeconds" to m.timestampSeconds.coerceIn(0L, 86400L),
                    "note" to m.note.trim().take(160)
                )
            }

            val payload = mapOf(
                "userId" to uid,
                "strainName" to trimmedName,
                "strainType" to StrainType.fromRaw(entry.strainType).label,
                "method" to ConsumptionMethod.fromRaw(entry.method).label,
                "thcPercent" to entry.thcPercent.coerceIn(0.0, 100.0),
                "cbdPercent" to entry.cbdPercent.coerceIn(0.0, 100.0),
                "dosage" to entry.dosage.trim().take(40),
                "intention" to entry.intention.trim().take(40),
                "setting" to entry.setting.trim().take(40),
                "moodBefore" to entry.moodBefore.coerceIn(0L, 5L),
                "moodAfter" to entry.moodAfter.coerceIn(0L, 5L),
                "feelingRating" to entry.feelingRating.coerceIn(0L, 10L),
                "timeOfDay" to entry.timeOfDay.trim().take(24),
                "sessionTimestampMillis" to entry.sessionTimestampMillis.coerceIn(0L, 4_102_444_800_000L),
                "hitCount" to entry.hitCount.coerceIn(0L, 500L),
                "moments" to sanitizedMoments,
                "spotId" to entry.spotId.trim().take(128),
                "spotName" to entry.spotName.trim().take(80),
                "terpenes" to entry.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "aromas" to entry.aromas.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "effects" to entry.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10),
                "sideEffects" to entry.sideEffects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                "rating" to entry.rating.coerceIn(1L, 5L),
                "durationSeconds" to entry.durationSeconds.coerceIn(0L, 86400L),
                "notes" to entry.notes.trim().take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSession(entry: SessionEntry): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/${entry.id}"
        return try {
            val uid = requireUserId()
            require(entry.id.isNotBlank()) { "Session ID must not be blank for update." }
            val trimmedName = entry.strainName.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Strain name is required." }

            val docRef = db.collection("users").document(uid).collection("sessions").document(entry.id)
            docPath = docRef.path

            val sanitizedMoments = entry.moments.take(20).map { m ->
                mapOf(
                    "timestampSeconds" to m.timestampSeconds.coerceIn(0L, 86400L),
                    "note" to m.note.trim().take(160)
                )
            }

            val updates = mapOf(
                "strainName" to trimmedName,
                "strainType" to StrainType.fromRaw(entry.strainType).label,
                "method" to ConsumptionMethod.fromRaw(entry.method).label,
                "thcPercent" to entry.thcPercent.coerceIn(0.0, 100.0),
                "cbdPercent" to entry.cbdPercent.coerceIn(0.0, 100.0),
                "dosage" to entry.dosage.trim().take(40),
                "intention" to entry.intention.trim().take(40),
                "setting" to entry.setting.trim().take(40),
                "moodBefore" to entry.moodBefore.coerceIn(0L, 5L),
                "moodAfter" to entry.moodAfter.coerceIn(0L, 5L),
                "feelingRating" to entry.feelingRating.coerceIn(0L, 10L),
                "timeOfDay" to entry.timeOfDay.trim().take(24),
                "sessionTimestampMillis" to entry.sessionTimestampMillis.coerceIn(0L, 4_102_444_800_000L),
                "hitCount" to entry.hitCount.coerceIn(0L, 500L),
                "moments" to sanitizedMoments,
                "spotId" to entry.spotId.trim().take(128),
                "spotName" to entry.spotName.trim().take(80),
                "terpenes" to entry.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "aromas" to entry.aromas.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "effects" to entry.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10),
                "sideEffects" to entry.sideEffects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                "rating" to entry.rating.coerceIn(1L, 5L),
                "durationSeconds" to entry.durationSeconds.coerceIn(0L, 86400L),
                "notes" to entry.notes.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "Session ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStashStrain(strain: StashStrain): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stash"
        return try {
            val uid = requireUserId()
            val trimmedName = strain.name.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Strain name is required." }

            val docRef = db.collection("users").document(uid).collection("stash").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "name" to trimmedName,
                "strainType" to StrainType.fromRaw(strain.strainType).label,
                "thcPercent" to strain.thcPercent.coerceIn(0.0, 100.0),
                "cbdPercent" to strain.cbdPercent.coerceIn(0.0, 100.0),
                "terpenes" to strain.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "aromas" to strain.aromas.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "favorite" to strain.favorite,
                "inStock" to strain.inStock,
                "notes" to strain.notes.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStashStrain(strain: StashStrain): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stash/${strain.id}"
        return try {
            val uid = requireUserId()
            require(strain.id.isNotBlank()) { "Strain ID must not be blank." }
            val trimmedName = strain.name.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Strain name is required." }

            val docRef = db.collection("users").document(uid).collection("stash").document(strain.id)
            docPath = docRef.path

            val updates = mapOf(
                "name" to trimmedName,
                "strainType" to StrainType.fromRaw(strain.strainType).label,
                "thcPercent" to strain.thcPercent.coerceIn(0.0, 100.0),
                "cbdPercent" to strain.cbdPercent.coerceIn(0.0, 100.0),
                "terpenes" to strain.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "aromas" to strain.aromas.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(7),
                "favorite" to strain.favorite,
                "inStock" to strain.inStock,
                "notes" to strain.notes.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleStashFlags(strainId: String, favorite: Boolean? = null, inStock: Boolean? = null): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stash/$strainId"
        return try {
            val uid = requireUserId()
            require(strainId.isNotBlank()) { "Strain ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("stash").document(strainId)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (favorite != null) updates["favorite"] = favorite
            if (inStock != null) updates["inStock"] = inStock
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStashStrain(strainId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stash/$strainId"
        return try {
            val uid = requireUserId()
            require(strainId.isNotBlank()) { "Strain ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("stash").document(strainId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSpot(spot: SmokeSpot): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/spots"
        return try {
            val uid = requireUserId()
            val trimmedName = spot.name.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Spot name is required." }

            val docRef = db.collection("users").document(uid).collection("spots").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "name" to trimmedName,
                "latitude" to spot.latitude.coerceIn(-90.0, 90.0),
                "longitude" to spot.longitude.coerceIn(-180.0, 180.0),
                "notes" to spot.notes.trim().take(400),
                "favorite" to spot.favorite,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSpot(spotId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/spots/$spotId"
        return try {
            val uid = requireUserId()
            require(spotId.isNotBlank()) { "Spot ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("spots").document(spotId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlockCard(card: CollectibleCard): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cards"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cards").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "catalogId" to card.catalogId.trim().take(60),
                "strainName" to card.strainName.trim().take(80),
                "strainType" to StrainType.fromRaw(card.strainType).label,
                "effects" to card.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                "terpenes" to card.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
                "thcLabel" to card.thcLabel.trim().take(24),
                "rarityTier" to CardRarity.fromRaw(card.rarityTier).label,
                "cardSeed" to card.cardSeed.coerceIn(0L, 1_000_000L),
                "unlockedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCard(cardId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cards/$cardId"
        return try {
            val uid = requireUserId()
            if (cardId.isBlank() || cardId.startsWith("vault_") || cardId.startsWith("trade_")) {
                return Result.success(Unit)
            }
            val docRef = db.collection("users").document(uid).collection("cards").document(cardId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun buildCardPayload(uid: String, card: CollectibleCard): Map<String, Any> = mapOf(
        "userId" to uid,
        "catalogId" to card.catalogId.trim().take(60),
        "strainName" to card.strainName.trim().take(80),
        "strainType" to StrainType.fromRaw(card.strainType).label,
        "effects" to card.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
        "terpenes" to card.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
        "thcLabel" to card.thcLabel.trim().take(24),
        "rarityTier" to CardRarity.fromRaw(card.rarityTier).label,
        "cardSeed" to card.cardSeed.coerceIn(0L, 1_000_000L),
        "unlockedAt" to FieldValue.serverTimestamp()
    )

    private fun isDeletableUserCardId(cardId: String): Boolean =
        cardId.isNotBlank() && !cardId.startsWith("vault_") && !cardId.startsWith("trade_")

    suspend fun savePackProgress(progress: PackProgress): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/packProgress"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("settings").document("packProgress")
            docPath = docRef.path

            val sanitizedDays = progress.checkInDays
                .map { it.trim().take(16) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(CardPackType.DAYS_PER_PACK)
            val sanitizedPacks = progress.unopenedPacks
                .map { CardPackType.fromRaw(it).raw }
                .take(CardPackType.MAX_UNOPENED_PACKS)

            val payload = mapOf(
                "userId" to uid,
                "checkInDays" to sanitizedDays,
                "lastCheckInDay" to progress.lastCheckInDay.trim().take(16),
                "weeksCompleted" to progress.weeksCompleted.coerceIn(0L, 10_000L),
                "unopenedPacks" to sanitizedPacks,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun openCardPack(
        remainingPacks: List<String>,
        rolledCards: List<CollectibleCard>,
        currentProgress: PackProgress
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/packProgress"
        return try {
            val uid = requireUserId()
            val progressRef = db.collection("users").document(uid).collection("settings").document("packProgress")
            docPath = progressRef.path

            val batch = db.batch()
            val sanitizedDays = currentProgress.checkInDays
                .map { it.trim().take(16) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(CardPackType.DAYS_PER_PACK)
            val sanitizedPacks = remainingPacks
                .map { CardPackType.fromRaw(it).raw }
                .take(CardPackType.MAX_UNOPENED_PACKS)

            batch.set(
                progressRef,
                mapOf(
                    "userId" to uid,
                    "checkInDays" to sanitizedDays,
                    "lastCheckInDay" to currentProgress.lastCheckInDay.trim().take(16),
                    "weeksCompleted" to currentProgress.weeksCompleted.coerceIn(0L, 10_000L),
                    "unopenedPacks" to sanitizedPacks,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val cardsCol = db.collection("users").document(uid).collection("cards")
            rolledCards.forEach { card ->
                batch.set(cardsCol.document(), buildCardPayload(uid, card))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWonderTrade(
        card: CollectibleCard,
        senderName: String,
        candidateWaitingCapsule: WonderTradeCapsule?
    ): Result<CollectibleCard?> {
        var docPath = "wonderTrades"
        return try {
            val uid = requireUserId()
            val safeName = senderName.trim()
                .ifBlank { auth.currentUser?.displayName?.trim().orEmpty() }
                .ifBlank { "Member" }
                .take(60)
            val myItem = card.toTradeCardItem()

            if (candidateWaitingCapsule != null &&
                candidateWaitingCapsule.id.isNotBlank() &&
                candidateWaitingCapsule.senderId != uid &&
                candidateWaitingCapsule.status == "WAITING"
            ) {
                val capRef = db.collection("wonderTrades").document(candidateWaitingCapsule.id)
                docPath = capRef.path
                val incomingCard = candidateWaitingCapsule.senderCard.toCollectibleCard(ownerId = uid)

                val batch = db.batch()
                batch.update(
                    capRef,
                    mapOf(
                        "status" to "MATCHED",
                        "matcherId" to uid,
                        "matcherName" to safeName,
                        "matcherIsMaker" to isCurrentAuthMaker(),
                        "matcherCard" to myItem.toFirestoreMap(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val newCardRef = db.collection("users").document(uid).collection("cards").document()
                batch.set(newCardRef, buildCardPayload(uid, incomingCard))
                if (isDeletableUserCardId(card.id)) {
                    batch.delete(db.collection("users").document(uid).collection("cards").document(card.id))
                }
                batch.commit().await()
                Result.success(incomingCard)
            } else {
                val capRef = db.collection("wonderTrades").document()
                docPath = capRef.path
                val payload = hashMapOf<String, Any?>(
                    "status" to "WAITING",
                    "senderId" to uid,
                    "senderName" to safeName,
                    "senderIsMaker" to isCurrentAuthMaker(),
                    "senderCard" to myItem.toFirestoreMap(),
                    "matcherId" to "",
                    "matcherName" to "",
                    "matcherIsMaker" to false,
                    "matcherCard" to null,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                capRef.set(payload).await()
                Result.success(null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimWonderTrade(capsule: WonderTradeCapsule): Result<CollectibleCard> {
        val docPath = "wonderTrades/${capsule.id}"
        return try {
            val uid = requireUserId()
            require(capsule.id.isNotBlank() && capsule.senderId == uid) {
                "Only the capsule sender can unbox this Wonder Trade."
            }
            val matchedItem = capsule.matcherCard
                ?: throw IllegalStateException("No matched card found in capsule.")
            val incomingCard = matchedItem.toCollectibleCard(ownerId = uid)

            val batch = db.batch()
            batch.update(
                db.collection("wonderTrades").document(capsule.id),
                mapOf(
                    "status" to "CLAIMED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val newCardRef = db.collection("users").document(uid).collection("cards").document()
            batch.set(newCardRef, buildCardPayload(uid, incomingCard))
            val sentId = capsule.senderCard.cardId
            if (isDeletableUserCardId(sentId)) {
                batch.delete(db.collection("users").document(uid).collection("cards").document(sentId))
            }
            batch.commit().await()
            Result.success(incomingCard)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelWonderTrade(capsuleId: String): Result<Unit> {
        val docPath = "wonderTrades/$capsuleId"
        return try {
            requireUserId()
            require(capsuleId.isNotBlank()) { "Capsule ID is required." }
            db.collection("wonderTrades").document(capsuleId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createCardTrade(
        offeredCards: List<CollectibleCard>,
        proposerName: String,
        wantedNote: String,
        targetUserId: String = "",
        targetUserName: String = ""
    ): Result<Unit> {
        var docPath = "cardTrades"
        return try {
            val uid = requireUserId()
            val bundle = offeredCards.take(TradeFairness.MAX_BUNDLE_SIZE)
            require(bundle.isNotEmpty()) { "Select at least one card to offer." }
            val safeTargetId = targetUserId.trim().take(128)
            require(safeTargetId != uid) { "You cannot start a direct trade with yourself." }

            val leadCard = bundle.maxBy { CardRarity.fromRaw(it.rarityTier).order }
            val docRef = db.collection("cardTrades").document()
            docPath = docRef.path

            val safeName = proposerName.trim()
                .ifBlank { auth.currentUser?.displayName?.trim().orEmpty() }
                .ifBlank { "Member" }
                .take(60)
            val safeCardId = leadCard.id.trim().ifBlank { "vault_${leadCard.catalogId}" }.take(128)
            val safeStrain = leadCard.strainName.trim().take(80)
            require(safeStrain.isNotEmpty()) { "Card strain name is required." }

            val payload = mapOf(
                "status" to "OPEN",
                "proposerId" to uid,
                "proposerName" to safeName,
                "proposerIsMaker" to isCurrentAuthMaker(),
                "targetUserId" to safeTargetId,
                "targetUserName" to targetUserName.trim().take(60),
                "offeredCardId" to safeCardId,
                "offeredCatalogId" to leadCard.catalogId.trim().take(60),
                "offeredStrainName" to safeStrain,
                "offeredStrainType" to StrainType.fromRaw(leadCard.strainType).label,
                "offeredRarity" to CardRarity.fromRaw(leadCard.rarityTier).label,
                "offeredThcLabel" to leadCard.thcLabel.trim().take(24),
                "offeredCardSeed" to leadCard.cardSeed.coerceIn(0L, 1_000_000L),
                "offeredEffects" to leadCard.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                "offeredTerpenes" to leadCard.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
                "offeredCards" to bundle.map { it.toTradeCardItem().toFirestoreMap() },
                "wantedNote" to wantedNote.trim().take(140),
                "responderId" to "",
                "responderName" to "",
                "responderIsMaker" to false,
                "responderCardId" to "",
                "responderCatalogId" to "",
                "responderStrainName" to "",
                "responderStrainType" to StrainType.HYBRID.label,
                "responderRarity" to "",
                "responderThcLabel" to "",
                "responderCardSeed" to 0L,
                "responderEffects" to emptyList<String>(),
                "responderTerpenes" to emptyList<String>(),
                "responderCards" to emptyList<Map<String, Any>>(),
                "lastActorId" to uid,
                "acceptedById" to "",
                "roundCount" to 0L,
                "negotiationNote" to "",
                "kudosByProposer" to false,
                "kudosByResponder" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun proposeTradeSwap(
        tradeId: String,
        responderCards: List<CollectibleCard>,
        responderName: String,
        note: String = ""
    ): Result<Unit> {
        val docPath = "cardTrades/$tradeId"
        return try {
            val uid = requireUserId()
            require(tradeId.isNotBlank()) { "Trade ID is required." }
            val bundle = responderCards.take(TradeFairness.MAX_BUNDLE_SIZE)
            require(bundle.isNotEmpty()) { "Select at least one card to offer." }
            val leadCard = bundle.maxBy { CardRarity.fromRaw(it.rarityTier).order }
            val safeName = responderName.trim()
                .ifBlank { auth.currentUser?.displayName?.trim().orEmpty() }
                .ifBlank { "Member" }
                .take(60)
            val safeCardId = leadCard.id.trim().ifBlank { "vault_${leadCard.catalogId}" }.take(128)

            val updates = mapOf(
                "status" to "PROPOSED",
                "responderId" to uid,
                "responderName" to safeName,
                "responderIsMaker" to isCurrentAuthMaker(),
                "responderCardId" to safeCardId,
                "responderCatalogId" to leadCard.catalogId.trim().take(60),
                "responderStrainName" to leadCard.strainName.trim().take(80),
                "responderStrainType" to StrainType.fromRaw(leadCard.strainType).label,
                "responderRarity" to CardRarity.fromRaw(leadCard.rarityTier).label,
                "responderThcLabel" to leadCard.thcLabel.trim().take(24),
                "responderCardSeed" to leadCard.cardSeed.coerceIn(0L, 1_000_000L),
                "responderEffects" to leadCard.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                "responderTerpenes" to leadCard.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
                "responderCards" to bundle.map { it.toTradeCardItem().toFirestoreMap() },
                "lastActorId" to uid,
                "roundCount" to 1L,
                "negotiationNote" to note.trim().take(140),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("cardTrades").document(tradeId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun counterCardTrade(
        trade: CardTrade,
        updatedMyCards: List<CollectibleCard>,
        myName: String,
        note: String = ""
    ): Result<Unit> {
        val docPath = "cardTrades/${trade.id}"
        return try {
            val uid = requireUserId()
            require(trade.id.isNotBlank()) { "Trade ID is required." }
            val bundle = updatedMyCards.take(TradeFairness.MAX_BUNDLE_SIZE)
            require(bundle.isNotEmpty()) { "Select at least one card for your counter-offer." }
            val nextRound = (if (trade.roundCount > 0L) trade.roundCount else 1L) + 1L
            require(nextRound <= TradeFairness.MAX_NEGOTIATION_ROUNDS) {
                "Maximum negotiation rounds reached."
            }
            val leadCard = bundle.maxBy { CardRarity.fromRaw(it.rarityTier).order }
            val safeCardId = leadCard.id.trim().ifBlank { "vault_${leadCard.catalogId}" }.take(128)
            val safeNote = note.trim().take(140)
            val bundleMaps = bundle.map { it.toTradeCardItem().toFirestoreMap() }

            val updates: Map<String, Any> = if (uid == trade.proposerId) {
                mapOf(
                    "status" to "COUNTERED",
                    "offeredCardId" to safeCardId,
                    "offeredCatalogId" to leadCard.catalogId.trim().take(60),
                    "offeredStrainName" to leadCard.strainName.trim().take(80),
                    "offeredStrainType" to StrainType.fromRaw(leadCard.strainType).label,
                    "offeredRarity" to CardRarity.fromRaw(leadCard.rarityTier).label,
                    "offeredThcLabel" to leadCard.thcLabel.trim().take(24),
                    "offeredCardSeed" to leadCard.cardSeed.coerceIn(0L, 1_000_000L),
                    "offeredEffects" to leadCard.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                    "offeredTerpenes" to leadCard.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
                    "offeredCards" to bundleMaps,
                    "lastActorId" to uid,
                    "roundCount" to nextRound,
                    "negotiationNote" to safeNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else if (uid == trade.responderId) {
                val safeName = myName.trim()
                    .ifBlank { auth.currentUser?.displayName?.trim().orEmpty() }
                    .ifBlank { "Member" }
                    .take(60)
                mapOf(
                    "status" to "COUNTERED",
                    "responderId" to uid,
                    "responderName" to safeName,
                    "responderIsMaker" to isCurrentAuthMaker(),
                    "responderCardId" to safeCardId,
                    "responderCatalogId" to leadCard.catalogId.trim().take(60),
                    "responderStrainName" to leadCard.strainName.trim().take(80),
                    "responderStrainType" to StrainType.fromRaw(leadCard.strainType).label,
                    "responderRarity" to CardRarity.fromRaw(leadCard.rarityTier).label,
                    "responderThcLabel" to leadCard.thcLabel.trim().take(24),
                    "responderCardSeed" to leadCard.cardSeed.coerceIn(0L, 1_000_000L),
                    "responderEffects" to leadCard.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
                    "responderTerpenes" to leadCard.terpenes.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5),
                    "responderCards" to bundleMaps,
                    "lastActorId" to uid,
                    "roundCount" to nextRound,
                    "negotiationNote" to safeNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                throw IllegalStateException("Only trade participants can counter-offer.")
            }

            db.collection("cardTrades").document(trade.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun acceptTradeProposal(trade: CardTrade): Result<Unit> {
        val docPath = "cardTrades/${trade.id}"
        return try {
            val uid = requireUserId()
            val isProposer = trade.proposerId == uid
            val isResponder = trade.responderId == uid
            require(trade.id.isNotBlank() && (isProposer || isResponder)) {
                "Only a trade participant can accept."
            }
            require(uid != trade.effectiveLastActorId()) {
                "Waiting for your trade partner to respond."
            }

            val incomingCards = if (isProposer) trade.resolvedResponderCards() else trade.resolvedOfferedCards()
            val outgoingCards = if (isProposer) trade.resolvedOfferedCards() else trade.resolvedResponderCards()
            if (incomingCards.isEmpty()) {
                throw IllegalStateException("No incoming cards attached to this trade.")
            }

            val batch = db.batch()
            val tradeRef = db.collection("cardTrades").document(trade.id)
            batch.update(
                tradeRef,
                mapOf(
                    "status" to "ACCEPTED",
                    "acceptedById" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val cardsCol = db.collection("users").document(uid).collection("cards")
            incomingCards.forEach { card ->
                batch.set(cardsCol.document(), buildCardPayload(uid, card))
            }
            outgoingCards.map { it.id }.distinct().forEach { cardId ->
                if (isDeletableUserCardId(cardId)) {
                    batch.delete(cardsCol.document(cardId))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun declineOrWithdrawTrade(tradeId: String): Result<Unit> {
        val docPath = "cardTrades/$tradeId"
        return try {
            requireUserId()
            require(tradeId.isNotBlank()) { "Trade ID is required." }
            val updates = mapOf(
                "status" to "OPEN",
                "responderId" to "",
                "responderName" to "",
                "responderIsMaker" to false,
                "responderCardId" to "",
                "responderCatalogId" to "",
                "responderStrainName" to "",
                "responderStrainType" to StrainType.HYBRID.label,
                "responderRarity" to "",
                "responderThcLabel" to "",
                "responderCardSeed" to 0L,
                "responderEffects" to emptyList<String>(),
                "responderTerpenes" to emptyList<String>(),
                "responderCards" to emptyList<Map<String, Any>>(),
                "lastActorId" to "",
                "roundCount" to 0L,
                "negotiationNote" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("cardTrades").document(tradeId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimAcceptedTrade(trade: CardTrade): Result<Unit> {
        val docPath = "cardTrades/${trade.id}"
        return try {
            val uid = requireUserId()
            val isProposer = trade.proposerId == uid
            val isResponder = trade.responderId == uid
            require(trade.id.isNotBlank() && (isProposer || isResponder)) {
                "Only a trade participant can claim this bundle."
            }
            require(uid != trade.effectiveAcceptedById()) {
                "You already received your cards when accepting this trade."
            }
            val incomingCards = if (isProposer) trade.resolvedResponderCards() else trade.resolvedOfferedCards()
            val outgoingCards = if (isProposer) trade.resolvedOfferedCards() else trade.resolvedResponderCards()
            if (incomingCards.isEmpty()) {
                throw IllegalStateException("No incoming cards to claim.")
            }

            val batch = db.batch()
            val tradeRef = db.collection("cardTrades").document(trade.id)
            batch.update(
                tradeRef,
                mapOf(
                    "status" to "COMPLETED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val cardsCol = db.collection("users").document(uid).collection("cards")
            incomingCards.forEach { card ->
                batch.set(cardsCol.document(), buildCardPayload(uid, card))
            }
            outgoingCards.map { it.id }.distinct().forEach { cardId ->
                if (isDeletableUserCardId(cardId)) {
                    batch.delete(cardsCol.document(cardId))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendTradeKudos(
        tradeId: String?,
        partnerId: String,
        isProposer: Boolean
    ): Result<Unit> {
        val docPath = if (!tradeId.isNullOrBlank()) "cardTrades/$tradeId" else "userProfiles/$partnerId"
        return try {
            val uid = requireUserId()
            require(partnerId.isNotBlank() && partnerId != uid) { "Invalid kudos recipient." }
            if (!tradeId.isNullOrBlank()) {
                val field = if (isProposer) "kudosByProposer" else "kudosByResponder"
                db.collection("cardTrades").document(tradeId).update(
                    mapOf(
                        field to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            runCatching {
                val partnerRef = db.collection("userProfiles").document(partnerId)
                val snap = partnerRef.get().await()
                if (snap.exists()) {
                    partnerRef.update(
                        mapOf(
                            "tradeKudos" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelCardTrade(tradeId: String): Result<Unit> {
        val docPath = "cardTrades/$tradeId"
        return try {
            requireUserId()
            require(tradeId.isNotBlank()) { "Trade ID is required." }
            db.collection("cardTrades").document(tradeId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createCommunityPost(post: CommunityPost): Result<Unit> {
        var docPath = "communityPosts"
        return try {
            val uid = requireUserId()
            val trimmedStrain = post.strainName.trim().take(80)
            require(trimmedStrain.isNotEmpty()) { "Strain name is required." }

            val docRef = db.collection("communityPosts").document()
            docPath = docRef.path

            val authorName = (
                post.authorName.trim().takeIf { it.isNotBlank() }
                    ?: auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
                    ?: "Member"
                ).trim().take(60)

            val payload = mapOf(
                "authorId" to uid,
                "authorName" to authorName,
                "strainName" to trimmedStrain,
                "strainType" to StrainType.fromRaw(post.strainType).label,
                "effects" to post.effects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(8),
                "hitCount" to post.hitCount.coerceIn(0L, 500L),
                "moodBefore" to post.moodBefore.coerceIn(0L, 5L),
                "moodAfter" to post.moodAfter.coerceIn(0L, 5L),
                "caption" to post.caption.trim().take(500),
                "spotName" to post.spotName.trim().take(80),
                "hasLocation" to post.hasLocation,
                "latitude" to post.latitude.coerceIn(-90.0, 90.0),
                "longitude" to post.longitude.coerceIn(-180.0, 180.0),
                "areaLabel" to post.areaLabel.trim().take(80),
                "mediaType" to CommunityMediaType.fromRaw(post.mediaType).raw,
                "thumbnailBase64" to post.thumbnailBase64.take(450_000),
                "localMediaUri" to post.localMediaUri.take(500),
                "likeCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFollowAuthor(targetUserId: String, targetName: String, currentlyFollowing: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/following/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid) { "Invalid follow target." }
            val docRef = db.collection("users").document(uid).collection("following").document(targetUserId)
            docPath = docRef.path
            if (currentlyFollowing) {
                docRef.delete().await()
            } else {
                val safeName = targetName.trim().ifBlank { "Member" }.take(60)
                docRef.set(
                    mapOf(
                        "targetUserId" to targetUserId,
                        "targetName" to safeName,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCommunityLike(postId: String, currentlyLiked: Boolean): Result<Unit> {
        val docPath = "communityPosts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(postId)
            val likeRef = postRef.collection("likes").document(uid)
            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.update(postRef, "likeCount", FieldValue.increment(-1L))
            } else {
                batch.set(likeRef, mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp()))
                batch.update(postRef, "likeCount", FieldValue.increment(1L))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val docPath = "communityPosts/$postId"
        return try {
            requireUserId()
            db.collection("communityPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reportCommunityPost(postId: String, reason: String): Result<Unit> {
        val docPath = "communityPosts/$postId/reports"
        return try {
            val uid = requireUserId()
            db.collection("communityPosts")
                .document(postId)
                .collection("reports")
                .document(uid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "reason" to reason.trim().ifBlank { "Inappropriate content" }.take(200),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveWellnessSettings(
        weeklySessionGoal: Long,
        tBreakActive: Boolean,
        tBreakGoalDays: Long,
        existingTBreakStartedAt: Timestamp?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/wellness"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("settings").document("wellness")
            docPath = docRef.path

            val payload = hashMapOf<String, Any?>(
                "userId" to uid,
                "weeklySessionGoal" to weeklySessionGoal.coerceIn(1L, 50L),
                "tBreakActive" to tBreakActive,
                "tBreakGoalDays" to tBreakGoalDays.coerceIn(1L, 365L),
                "updatedAt" to FieldValue.serverTimestamp(),
                "tBreakStartedAt" to if (tBreakActive) {
                    existingTBreakStartedAt ?: FieldValue.serverTimestamp()
                } else {
                    null
                }
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        var docPath = "userProfiles/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("userProfiles").document(uid)
            docPath = docRef.path

            val sanitizedHandle = profile.handle
                .trim()
                .removePrefix("@")
                .replace(Regex("[^A-Za-z0-9._-]"), "")
                .take(32)

            val sanitizedOrbiting = profile.orbitingEmojis
                .map { it.trim().take(16) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(6)

            val sanitizedVibes = profile.vibeTags
                .map { it.trim().take(32) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(6)

            val sanitizedWishlist = profile.wishlistKeys
                .map { it.trim().take(80) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(TradeFairness.MAX_WISHLIST_SIZE)

            val payload = mapOf(
                "userId" to uid,
                "displayName" to profile.displayName.trim().take(60),
                "handle" to sanitizedHandle,
                "bio" to profile.bio.trim().take(220),
                "statusText" to profile.statusText.trim().take(80),
                "avatarEmoji" to profile.avatarEmoji.trim().ifBlank { "🌿" }.take(16),
                "avatarPhotoBase64" to profile.avatarPhotoBase64.take(450_000),
                "orbitingEmojis" to sanitizedOrbiting,
                "bannerTheme" to ProfileBannerTheme.fromRaw(profile.bannerTheme).raw,
                "accentTheme" to ProfileAccentTheme.fromRaw(profile.accentTheme).raw,
                "avatarFrame" to AvatarFrameStyle.fromRaw(profile.avatarFrame).raw,
                "favoriteStrain" to profile.favoriteStrain.trim().take(80),
                "preferredMethod" to profile.preferredMethod.trim().take(40),
                "vibeTags" to sanitizedVibes,
                "isMaker" to isCurrentAuthMaker(),
                "wishlistKeys" to sanitizedWishlist,
                "completedTrades" to profile.completedTrades.coerceIn(0L, 100_000L),
                "tradeStreak" to profile.tradeStreak.coerceIn(0L, 10_000L),
                "lastTradeDay" to profile.lastTradeDay.trim().take(16),
                "tradeKudos" to profile.tradeKudos.coerceIn(0L, 100_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateWishlistKeys(profile: UserProfile, keys: List<String>): Result<Unit> =
        saveUserProfile(profile.copy(wishlistKeys = keys.distinct().take(TradeFairness.MAX_WISHLIST_SIZE)))

    suspend fun recordCompletedTradeStats(
        profile: UserProfile,
        todayKey: String,
        yesterdayKey: String
    ): Result<Unit> {
        val newStreak = when (profile.lastTradeDay) {
            todayKey -> profile.tradeStreak.coerceAtLeast(1L)
            yesterdayKey -> profile.tradeStreak + 1L
            else -> 1L
        }
        return saveUserProfile(
            profile.copy(
                completedTrades = profile.completedTrades + 1L,
                tradeStreak = newStreak,
                lastTradeDay = todayKey
            )
        )
    }

    suspend fun saveNewsPreferences(
        followedTopics: Set<NewsTopic>,
        followedSources: Set<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/news"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("settings").document("news")
            docPath = docRef.path

            val sanitizedTopics = NewsTopic.entries
                .filter { it in followedTopics }
                .map { it.name }
                .take(4)

            val sanitizedSources = followedSources
                .map { it.trim().take(60) }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .sorted()
                .take(25)

            val payload = mapOf(
                "userId" to uid,
                "followedTopics" to sanitizedTopics,
                "followedSources" to sanitizedSources,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun logFirestoreFlowError(
        error: Throwable,
        userId: String,
        operation: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
    }
}
