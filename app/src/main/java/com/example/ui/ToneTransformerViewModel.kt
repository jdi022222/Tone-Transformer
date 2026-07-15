package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.EmailConversion
import com.example.data.EmailRepository
import com.example.service.ProfanityFilter
import com.example.service.TextTransformer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(
        val subject: String,
        val body: String,
        val explanation: String,
        val profanityDetected: Boolean
    ) : UiState
    data class Error(val message: String) : UiState
}

data class ScreenState(
    val inputText: String = "",
    val relationship: String = "상사",
    val tone: String = "기본 (Standard)",
    val uiState: UiState = UiState.Idle,
    val detectedSlang: List<String> = emptyList()
)

class ToneTransformerViewModel(
    private val repository: EmailRepository,
    private val transformer: TextTransformer
) : ViewModel() {

    private val _screenState = MutableStateFlow(ScreenState())
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    // History Flow from Room database, updated reactively!
    val historyState: StateFlow<List<EmailConversion>> = repository.allConversions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onInputTextChange(newText: String) {
        val detected = ProfanityFilter.detectSlang(newText)
        _screenState.value = _screenState.value.copy(
            inputText = newText,
            detectedSlang = detected
        )
    }

    fun onRelationshipChange(newRelationship: String) {
        _screenState.value = _screenState.value.copy(relationship = newRelationship)
    }

    fun onToneChange(newTone: String) {
        _screenState.value = _screenState.value.copy(tone = newTone)
    }

    fun applyTemplate(templateText: String) {
        onInputTextChange(templateText)
    }

    fun clearInput() {
        onInputTextChange("")
        _screenState.value = _screenState.value.copy(uiState = UiState.Idle)
    }

    fun softenInputLocally() {
        val currentText = _screenState.value.inputText
        val softened = ProfanityFilter.softenText(currentText)
        onInputTextChange(softened)
    }

    fun transformEmail() {
        val state = _screenState.value
        if (state.inputText.isBlank()) {
            _screenState.value = state.copy(
                uiState = UiState.Error("이메일로 변환할 초안 내용을 입력해 주세요.")
            )
            return
        }

        _screenState.value = state.copy(uiState = UiState.Loading)

        viewModelScope.launch {
            val result = transformer.transform(
                text = state.inputText,
                relationship = state.relationship,
                tone = state.tone
            )

            if (result.isSuccess) {
                _screenState.value = _screenState.value.copy(
                    uiState = UiState.Success(
                        subject = result.subject,
                        body = result.body,
                        explanation = result.explanation,
                        profanityDetected = result.profanityDetected
                    )
                )

                // Save conversion to Room history
                repository.insert(
                    EmailConversion(
                        originalText = state.inputText,
                        convertedSubject = result.subject,
                        convertedBody = result.body,
                        relationship = state.relationship,
                        tone = state.tone,
                        profanityDetected = result.profanityDetected
                    )
                )
            } else {
                _screenState.value = _screenState.value.copy(
                    uiState = UiState.Error(result.errorMessage ?: "이메일 변환 중 오류가 발생했습니다.")
                )
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // Factory to construct the ViewModel with dependencies (Dependency Inversion / Injection)
    class Factory(
        private val repository: EmailRepository,
        private val transformer: TextTransformer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ToneTransformerViewModel::class.java)) {
                return ToneTransformerViewModel(repository, transformer) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
