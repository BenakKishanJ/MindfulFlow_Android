package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_categories")

class AppCategoryRepository(private val context: Context, private val firestore: FirebaseFirestore) {

    companion object {
        const val COLLECTION_PATH = "app_categories"
        
        // Categories
        const val CATEGORY_DISTRACTION = "DISTRACTION"
        const val CATEGORY_PRODUCTIVITY = "PRODUCTIVITY"
        const val CATEGORY_UTILITY = "UTILITY"
    }

    // Fetches category for a specific package from local cache (Flow for UI)
    fun getCategoryFlow(packageName: String): Flow<String> {
        val key = stringPreferencesKey(packageName)
        return context.dataStore.data.map { preferences ->
            preferences[key] ?: CATEGORY_UTILITY
        }
    }

    // Synchronous fetch for background service (Blocking)
    suspend fun getCategory(packageName: String): String {
        val key = stringPreferencesKey(packageName)
        return context.dataStore.data.map { preferences ->
            preferences[key] ?: CATEGORY_UTILITY
        }.first() // Collect the first value immediately
    }

    // Synchronize local cache with Firestore on startup
    suspend fun syncFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("users").document(userId).collection(COLLECTION_PATH).get().await()
            context.dataStore.edit { preferences ->
                // Clear existing cache to remove outdated entries
                // Note: In a real app, you might want to be more careful here to not wipe non-category prefs
                // For simplicity, we are clearing only category keys or just updating based on snapshot
                
                snapshot.documents.forEach { doc ->
                    val pkg = doc.id
                    val cat = doc.getString("category")
                    if (cat != null) {
                        preferences[stringPreferencesKey(pkg)] = cat
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("AppCategoryRepo", "Error syncing from Firestore", e)
        }
    }

    // Update category locally and in Firestore
    suspend fun updateCategory(userId: String, packageName: String, category: String) {
        // Update Local Cache
        context.dataStore.edit { preferences ->
            if (category == CATEGORY_UTILITY) {
                // If utility, remove from cache (default behavior)
                preferences.remove(stringPreferencesKey(packageName))
            } else {
                preferences[stringPreferencesKey(packageName)] = category
            }
        }

        // Update Firestore
        val docRef = firestore.collection("users").document(userId).collection(COLLECTION_PATH).document(packageName)
        if (category == CATEGORY_UTILITY) {
            docRef.delete() // Remove from Firestore if utility (defaults to it)
        } else {
            docRef.set(mapOf("category" to category, "timestamp" to System.currentTimeMillis()))
        }
    }

    // Get all categories as a map (for quick lookups in ViewModel)
    fun getAllCategories(): Flow<Map<String, String>> {
        return context.dataStore.data.map { prefs ->
            prefs.asMap().mapKeys { it.key.name }.mapValues { it.value as String }
        }
    }
}
