package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class SoutienRepository(private val soutienDao: SoutienDao) {

    val allJournalEntries: Flow<List<JournalEntry>> = soutienDao.getAllJournalEntries()
    val allEmergencyContacts: Flow<List<EmergencyContact>> = soutienDao.getAllEmergencyContacts()

    suspend fun insertJournalEntry(entry: JournalEntry) = withContext(Dispatchers.IO) {
        soutienDao.insertJournalEntry(entry)
    }

    suspend fun deleteJournalEntryById(id: Int) = withContext(Dispatchers.IO) {
        soutienDao.deleteJournalEntryById(id)
    }

    suspend fun insertEmergencyContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        soutienDao.insertEmergencyContact(contact)
    }

    suspend fun deleteEmergencyContactById(id: Int) = withContext(Dispatchers.IO) {
        soutienDao.deleteEmergencyContactById(id)
    }

    suspend fun getJournalPin(): String? = withContext(Dispatchers.IO) {
        soutienDao.getSettingValue("journal_pin")
    }

    suspend fun setJournalPin(pin: String) = withContext(Dispatchers.IO) {
        soutienDao.insertSetting(SecureSetting("journal_pin", pin))
    }

    suspend fun getCustomSosText(): String = withContext(Dispatchers.IO) {
        soutienDao.getSettingValue("sos_text") ?: "SOS SoutienSûr : J'ai besoin d'aide d'urgence. S'il te plaît, contacte-moi ou appelle la police (17)."
    }

    suspend fun setCustomSosText(text: String) = withContext(Dispatchers.IO) {
        soutienDao.insertSetting(SecureSetting("sos_text", text))
    }

    suspend fun initializeDefaultContactsIfEmpty() = withContext(Dispatchers.IO) {
        val count = soutienDao.getEmergencyContactsCount()
        if (count == 0) {
            // Hotlines de référence nationales (France & International)
            val defaults = listOf(
                EmergencyContact(
                    name = "Violence Femmes Info (France)",
                    phoneNumber = "3919",
                    roleType = "HOTLINE",
                    relationship = "Écoute, conseil et orientation nationale"
                ),
                EmergencyContact(
                    name = "Police / Gendarmerie",
                    phoneNumber = "17",
                    roleType = "HOTLINE",
                    relationship = "Secours d'urgence immédiats"
                ),
                EmergencyContact(
                    name = "SMS Urgence Police/Secours",
                    phoneNumber = "114",
                    roleType = "HOTLINE",
                    relationship = "Envoi de SMS discret"
                ),
                EmergencyContact(
                    name = "Enfance en Danger",
                    phoneNumber = "119",
                    roleType = "HOTLINE",
                    relationship = "Jeunes victimes ou témoins"
                )
            )
            for (contact in defaults) {
                soutienDao.insertEmergencyContact(contact)
            }
        }
    }
}
