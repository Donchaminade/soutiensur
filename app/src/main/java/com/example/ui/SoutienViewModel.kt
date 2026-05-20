package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.gemini.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val message: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class SoutienViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = SoutienRepository(database.soutienDao())

    // --- State Observables ---
    val allJournalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEmergencyContacts: StateFlow<List<EmergencyContact>> = repository.allEmergencyContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _customSosText = MutableStateFlow("")
    val customSosText: StateFlow<String> = _customSosText.asStateFlow()

    private val _journalPin = MutableStateFlow<String?>(null)
    val journalPin: StateFlow<String?> = _journalPin.asStateFlow()

    // --- Chat State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                message = "Bonjour, je suis votre assistant d'écoute confidentiel SoutienSûr. Je suis là pour vous écouter, vous informer sur vos droits et vous conseiller en toute sécurité. Comment puis-je vous aider aujourd'hui ?",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // --- Security states ---
    private val _isDisguiseModeActive = MutableStateFlow(false)
    val isDisguiseModeActive: StateFlow<Boolean> = _isDisguiseModeActive.asStateFlow()

    private val _pinRequestedToOpenJournal = MutableStateFlow(false)
    val pinRequestedToOpenJournal: StateFlow<Boolean> = _pinRequestedToOpenJournal.asStateFlow()

    private val _journalUnlocked = MutableStateFlow(false)
    val journalUnlocked: StateFlow<Boolean> = _journalUnlocked.asStateFlow()

    init {
        viewModelScope.launch {
            // Hotlines pre-population
            repository.initializeDefaultContactsIfEmpty()
            // Fetch configuration settings
            _customSosText.value = repository.getCustomSosText()
            _journalPin.value = repository.getJournalPin()
        }
    }

    // --- Actions ---

    fun toggleDisguiseMode() {
        _isDisguiseModeActive.value = !_isDisguiseModeActive.value
        // If we exit disguise mode, relock the journal for security
        if (!_isDisguiseModeActive.value) {
            _journalUnlocked.value = false
        }
    }

    fun setSosText(text: String) {
        viewModelScope.launch {
            repository.setCustomSosText(text)
            _customSosText.value = text
        }
    }

    fun saveJournalPin(pin: String) {
        viewModelScope.launch {
            repository.setJournalPin(pin)
            _journalPin.value = pin
            _journalUnlocked.value = true // automatically unlocked when newly saved
        }
    }

    fun checkJournalPin(pin: String): Boolean {
        val currentPin = _journalPin.value
        return if (currentPin == null || currentPin == pin) {
            _journalUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockJournal() {
        _journalUnlocked.value = false
    }

    fun clearPin() {
        viewModelScope.launch {
            repository.setJournalPin("")
            _journalPin.value = null
            _journalUnlocked.value = true
        }
    }

    fun addJournalEntry(title: String, content: String, dangerLevel: String, noteSecologique: String? = null) {
        viewModelScope.launch {
            val entry = JournalEntry(
                title = title,
                content = content,
                dangerLevel = dangerLevel,
                noteSecologique = noteSecologique
            )
            repository.insertJournalEntry(entry)
        }
    }

    fun deleteJournalEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteJournalEntryById(entry.id)
        }
    }

    fun addEmergencyContact(name: String, phoneNumber: String, roleType: String, relationship: String = "") {
        viewModelScope.launch {
            val contact = EmergencyContact(
                name = name,
                phoneNumber = phoneNumber,
                roleType = roleType,
                relationship = relationship
            )
            repository.insertEmergencyContact(contact)
        }
    }

    fun deleteEmergencyContact(contact: EmergencyContact) {
        viewModelScope.launch {
            repository.deleteEmergencyContactById(contact.id)
        }
    }

    // --- Chat logic with Gemini API ---
    fun sendMessageToAI(text: String) {
        if (text.isBlank()) return

        val userMsg = ChatMessage(message = text, isUser = true)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            // Build chat history for conversational flow context
            val apiHistory = _chatMessages.value.filter { it.timestamp != userMsg.timestamp }.map {
                Content(
                    parts = listOf(Part(it.message)),
                    role = if (it.isUser) "user" else "model"
                )
            }

            val responseText = GeminiApiClient.chatWithGemini(text, apiHistory)
            
            _chatMessages.value = _chatMessages.value + ChatMessage(message = responseText, isUser = false)
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                message = "Discussion réinitialisée. Est-ce qu'il y a un autre sujet dont vous souhaitez parler en toute confidentialité ?",
                isUser = false
            )
        )
    }
}
