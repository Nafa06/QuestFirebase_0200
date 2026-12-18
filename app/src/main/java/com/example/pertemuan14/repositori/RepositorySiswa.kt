package com.example.pertemuan14.repositori

import com.example.pertemuan14.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun deleteSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> {
        return try {
            collection.get().await().documents.map { doc ->
                Siswa(
                    id = doc.getLong("id") ?: 0,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val newId = if (siswa.id == 0L) System.currentTimeMillis() else siswa.id
        val docRef = collection.document(newId.toString())
        val data = hashMapOf(
            "id" to newId,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        docRef.set(data).await()
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? {
        return try {
            val doc = collection.document(id.toString()).get().await()
            if (doc.exists()) {
                Siswa(
                    id = doc.getLong("id") ?: 0,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            } else {
                val query = collection.whereEqualTo("id", id).get().await()
                query.documents.firstOrNull()?.let { d ->
                    Siswa(
                        id = d.getLong("id") ?: 0,
                        nama = d.getString("nama") ?: "",
                        alamat = d.getString("alamat") ?: "",
                        telpon = d.getString("telpon") ?: ""
                    )
                }
            }
        } catch (e: Exception) {
            println("Gagal baca data siswa : ${e.message}")
            null
        }
    }

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val docSnapshot = collection.document(id.toString()).get().await()
        val docId = if (docSnapshot.exists()) {
            id.toString()
        } else {
            val docQuery = collection.whereEqualTo("id", id).get().await()
            docQuery.documents.firstOrNull()?.id ?: return
        }
        collection.document(docId).set(
            mapOf(
                "id" to id,
                "nama" to siswa.nama,
                "alamat" to siswa.alamat,
                "telpon" to siswa.telpon
            )
        ).await()
    }

    override suspend fun deleteSatuSiswa(id: Long) {
        val docSnapshot = collection.document(id.toString()).get().await()
        val docId = if (docSnapshot.exists()) {
            id.toString()
        } else {
            val docQuery = collection.whereEqualTo("id", id).get().await()
            docQuery.documents.firstOrNull()?.id ?: return
        }
        collection.document(docId).delete().await()
    }
}
