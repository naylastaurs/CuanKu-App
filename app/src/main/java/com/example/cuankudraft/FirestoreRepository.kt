package com.example.cuankudraft

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class TransactionItem(
    val id: String = "",
    val title: String = "",
    val amount: Long = 0L,
    val type: String = "Pengeluaran", // "Pemasukan" atau "Pengeluaran"
    val mode: String = "PRIBADI",    // "PRIBADI" atau "USAHA"
    val category: String = "Makanan",
    val dateMillis: Long = System.currentTimeMillis(),
    val formattedDate: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CategoryItem(
    val id: String = "",
    val name: String = "",
    val isPribadi: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val username: String = "",
    val nickname: String = "",
    val email: String = "",
    val photoBase64: String = "",
    val chatUsageCount: Int = 0,
    val isPremium: Boolean = false
)

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    // 1. Snapshot Listener untuk real-time transactions di users/{uid}/transactions
    fun getTransactionsFlow(uid: String): Flow<List<TransactionItem>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = db.collection("users")
            .document(uid)
            .collection("transactions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val id = doc.id
                        val title = doc.getString("title") ?: doc.getString("note") ?: doc.getString("category") ?: ""
                        val amount = doc.getLong("amount") ?: 0L
                        val type = doc.getString("type") ?: "Pengeluaran"
                        val mode = doc.getString("mode") ?: "PRIBADI"
                        val category = doc.getString("category") ?: "Makanan"
                        val dateMillis = doc.getLong("dateMillis") ?: System.currentTimeMillis()
                        val formattedDate = doc.getString("formattedDate") ?: ""
                        val note = doc.getString("note") ?: ""
                        val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()

                        TransactionItem(
                            id = id,
                            title = title.ifBlank { category },
                            amount = amount,
                            type = type,
                            mode = mode,
                            category = category,
                            dateMillis = dateMillis,
                            formattedDate = formattedDate,
                            note = note,
                            createdAt = createdAt
                        )
                    }
                    trySend(list)
                }
            }

        awaitClose { listener.remove() }
    }

    // Simpan transaksi baru ke users/{uid}/transactions
    suspend fun addTransaction(uid: String, transaction: TransactionItem): Boolean {
        if (uid.isBlank()) return false
        return try {
            val docRef = db.collection("users")
                .document(uid)
                .collection("transactions")
                .document()

            val data = hashMapOf(
                "id" to docRef.id,
                "title" to transaction.title,
                "amount" to transaction.amount,
                "type" to transaction.type,
                "mode" to transaction.mode,
                "category" to transaction.category,
                "dateMillis" to transaction.dateMillis,
                "formattedDate" to transaction.formattedDate,
                "note" to transaction.note,
                "createdAt" to System.currentTimeMillis()
            )
            docRef.set(data).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // 2. Snapshot Listener untuk real-time categories di users/{uid}/categories
    fun getCategoriesFlow(uid: String): Flow<List<CategoryItem>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = db.collection("users")
            .document(uid)
            .collection("categories")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val id = doc.id
                        val name = doc.getString("name") ?: ""
                        val isPribadi = doc.getBoolean("isPribadi") ?: true
                        val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                        if (name.isNotBlank()) {
                            CategoryItem(id = id, name = name, isPribadi = isPribadi, createdAt = createdAt)
                        } else null
                    }
                    trySend(list)
                }
            }

        awaitClose { listener.remove() }
    }

    // Simpan kategori baru ke users/{uid}/categories
    suspend fun addCategory(uid: String, categoryName: String, isPribadi: Boolean): Boolean {
        if (uid.isBlank() || categoryName.isBlank()) return false
        return try {
            val docRef = db.collection("users")
                .document(uid)
                .collection("categories")
                .document()

            val data = hashMapOf(
                "id" to docRef.id,
                "name" to categoryName.trim(),
                "isPribadi" to isPribadi,
                "createdAt" to System.currentTimeMillis()
            )
            docRef.set(data).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // 3. Snapshot Listener untuk User Profile di users/{uid}
    fun getUserProfileFlow(uid: String): Flow<UserProfile?> = callbackFlow {
        if (uid.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = db.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val name = snapshot.getString("name") ?: ""
                    val username = snapshot.getString("username") ?: ""
                    val nickname = snapshot.getString("nickname") ?: name.substringBefore(" ")
                    val email = snapshot.getString("email") ?: ""
                    val photoBase64 = snapshot.getString("photoBase64") ?: ""
                    val chatUsageCount = snapshot.getLong("chatUsageCount")?.toInt() ?: 0
                    val isPremium = snapshot.getBoolean("isPremium") ?: false

                    trySend(
                        UserProfile(
                            uid = uid,
                            name = name,
                            username = username,
                            nickname = nickname.ifBlank { name },
                            email = email,
                            photoBase64 = photoBase64,
                            chatUsageCount = chatUsageCount,
                            isPremium = isPremium
                        )
                    )
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun updateUserProfile(uid: String, name: String, username: String, nickname: String, email: String): Boolean {
        if (uid.isBlank()) return false
        return try {
            val data = hashMapOf(
                "name" to name,
                "username" to username,
                "nickname" to nickname,
                "email" to email,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Simpan foto profil berformat Base64 ke Cloud Firestore users/{uid}
    suspend fun updateProfilePhoto(uid: String, photoBase64: String): Boolean {
        if (uid.isBlank()) return false
        return try {
            val data = hashMapOf(
                "photoBase64" to photoBase64,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Increments chatUsageCount by 1 in Cloud Firestore users/{uid}
    suspend fun incrementChatUsageCount(uid: String): Boolean {
        if (uid.isBlank()) return false
        return try {
            val data = hashMapOf<String, Any>(
                "chatUsageCount" to FieldValue.increment(1)
            )
            db.collection("users").document(uid).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Simpan transaksi pembayaran langganan ke subscription_transactions
    suspend fun saveSubscriptionTransaction(uid: String, invoiceId: String, amount: Long, packageTitle: String): Boolean {
        if (uid.isBlank()) return false
        return try {
            val docRef = db.collection("subscription_transactions").document()
            val data = hashMapOf(
                "id" to docRef.id,
                "userId" to uid,
                "invoiceId" to invoiceId,
                "amount" to amount,
                "packageTitle" to packageTitle,
                "method" to "QRIS",
                "status" to "PAID",
                "verifiedAt" to System.currentTimeMillis()
            )
            docRef.set(data).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Updates isPremium status in Cloud Firestore users/{uid} (restricted to internal call after payment validation)
    suspend fun updatePremiumStatus(uid: String, isPremium: Boolean): Boolean {
        if (uid.isBlank()) return false
        return try {
            val data = hashMapOf(
                "isPremium" to isPremium,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(data, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
