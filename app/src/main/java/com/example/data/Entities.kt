package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val dangerLevel: String, // "FAIBLE", "MOYEN", "ÉLEVÉ"
    val isEncrypted: Boolean = false,
    val noteSecologique: String? = null // confidential psychological note
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val roleType: String, // "PERSONNEL", "ORGANISATION", "HOTLINE"
    val relationship: String = ""
)

@Entity(tableName = "secure_settings")
data class SecureSetting(
    @PrimaryKey val key: String,
    val value: String
)
