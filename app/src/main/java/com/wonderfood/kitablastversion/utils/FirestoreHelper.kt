package com.wonderfood.kitablastversion.utils

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Helper class for Firestore operations
 * Provides easy-to-use methods for CRUD operations
 */
object FirestoreHelper {
    private val db = FirebaseFirestore.getInstance()
    
    /**
     * Add a document to a collection
     * @param collection The collection name
     * @param data The data to add (Map or data class)
     * @return Document ID on success, null on failure
     */
    suspend fun <T> addDocument(collection: String, data: T): String? {
        return try {
            val docRef = db.collection(collection).add(data as Any).await()
            docRef.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Get a document by ID
     * @param collection The collection name
     * @param documentId The document ID
     * @param clazz The class to deserialize to
     * @return The document data or null if not found
     */
    suspend fun <T> getDocument(collection: String, documentId: String, clazz: Class<T>): T? {
        return try {
            val snapshot = db.collection(collection).document(documentId).get().await()
            snapshot.toObject(clazz)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Get all documents from a collection
     * @param collection The collection name
     * @param clazz The class to deserialize to
     * @return List of documents
     */
    suspend fun <T> getAllDocuments(collection: String, clazz: Class<T>): List<T> {
        return try {
            val snapshot = db.collection(collection).get().await()
            snapshot.documents.mapNotNull { it.toObject(clazz) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Update a document
     * @param collection The collection name
     * @param documentId The document ID
     * @param updates Map of field names to new values
     * @return true on success, false on failure
     */
    suspend fun updateDocument(collection: String, documentId: String, updates: Map<String, Any>): Boolean {
        return try {
            db.collection(collection).document(documentId).update(updates).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Delete a document
     * @param collection The collection name
     * @param documentId The document ID
     * @return true on success, false on failure
     */
    suspend fun deleteDocument(collection: String, documentId: String): Boolean {
        return try {
            db.collection(collection).document(documentId).delete().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Query documents with a where clause
     * @param collection The collection name
     * @param field The field to query
     * @param value The value to match
     * @param clazz The class to deserialize to
     * @return List of matching documents
     */
    suspend fun <T> queryDocuments(
        collection: String, 
        field: String, 
        value: Any, 
        clazz: Class<T>
    ): List<T> {
        return try {
            val snapshot = db.collection(collection)
                .whereEqualTo(field, value)
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(clazz) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
