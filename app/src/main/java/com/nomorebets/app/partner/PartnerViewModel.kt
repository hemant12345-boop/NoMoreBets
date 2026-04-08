package com.nomorebets.app.partner

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.nomorebets.app.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class PartnerViewModel @Inject constructor(
    private val partnerRepository: PartnerRepository,
    private val pairingManager: PairingManager,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(PartnerUiState())
    val uiState: StateFlow<PartnerUiState> = combine(
        _uiState,
        partnerRepository.partners
    ) { state, partners ->
        state.copy(partners = partners)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PartnerUiState(isLoading = true)
    )

    private var pairingListenerJob: Job? = null

    fun generateInviteLink() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            Log.d("PairingDebug", "Step 1: starting")
            try {
                val myFcmToken = FirebaseMessaging.getInstance().token.await()
                Log.d("PairingDebug", "Step 2: got FCM token: $myFcmToken")

                val myName = userPreferences.getUserName() ?: "Someone"
                val sessionId = InviteLinkUtils.generateSessionId()
                Log.d("PairingDebug", "Step 3: sessionId = $sessionId")

                val inviteLink = InviteLinkUtils.buildInviteLink(sessionId)

                pairingManager.startPairingSession(
                    sessionId = sessionId,
                    myFcmToken = myFcmToken,
                    myName = myName
                )
                Log.d("PairingDebug", "Step 4: Firebase write done")

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        inviteLink = inviteLink,
                        inviteSessionId = sessionId,
                        isWaitingForPartner = true
                    )
                }
                Log.d("PairingDebug", "Step 5: UI updated to waiting state")

                listenForPartnerAccept(sessionId)

            } catch (e: Exception) {
                Log.d("PairingDebug", "Step ERROR: ${e::class.simpleName}: ${e.message}")
                _uiState.update {
                    it.copy(isLoading = false, error = "Couldn't create invite. Check your connection.")
                }
            }
        }
    }

    private fun listenForPartnerAccept(sessionId: String) {
        pairingListenerJob?.cancel()
        pairingListenerJob = viewModelScope.launch {
            pairingManager.listenForPartnerAccept(sessionId).collect { receiver ->
                if (receiver != null && receiver.fcmToken.isNotBlank()) {
                    val added = partnerRepository.addPartner(
                        name = receiver.displayName.ifBlank { "Partner" },
                        fcmToken = receiver.fcmToken
                    )
                    if (added) {
                        pairingManager.deleteSession(sessionId)
                        val newPartner = uiState.value.partners.lastOrNull()
                        _uiState.update {
                            it.copy(
                                isWaitingForPartner = false,
                                inviteLink = null,
                                inviteSessionId = null,
                                partnerJustConnected = newPartner
                            )
                        }
                    }
                    pairingListenerJob?.cancel()
                }
            }
        }
    }

    fun cancelPendingInvite() {
        val sessionId = _uiState.value.inviteSessionId
        pairingListenerJob?.cancel()
        _uiState.update {
            it.copy(
                isWaitingForPartner = false,
                inviteLink = null,
                inviteSessionId = null
            )
        }
        if (sessionId != null) {
            viewModelScope.launch {
                runCatching { pairingManager.deleteSession(sessionId) }
            }
        }
    }

    fun handleIncomingInvite(sessionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val sender = pairingManager.readSenderInfo(sessionId)
                if (sender == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "This invite link has expired or is invalid."
                        )
                    }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        incomingInviteFrom = sender.displayName,
                        incomingSessionId = sessionId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Couldn't load invite. Check your connection."
                    )
                }
            }
        }
    }

    fun acceptInvite(sessionId: String, partnerName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAccepting = true, error = null) }
            try {
                val myFcmToken = FirebaseMessaging.getInstance().token.await()

                pairingManager.acceptInvite(
                    sessionId = sessionId,
                    myFcmToken = myFcmToken,
                    myName = partnerName
                )

                val sender = pairingManager.readSenderInfo(sessionId)
                if (sender != null) {
                    partnerRepository.addPartner(
                        name = sender.displayName.ifBlank { "Friend" },
                        fcmToken = sender.fcmToken
                    )
                }

                _uiState.update {
                    it.copy(
                        isAccepting = false,
                        incomingInviteFrom = null,
                        incomingSessionId = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAccepting = false,
                        error = "Failed to accept invite. Please try again."
                    )
                }
            }
        }
    }

    fun removePartner(partnerId: String) {
        viewModelScope.launch {
            partnerRepository.removePartner(partnerId)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearSuccessState() {
        _uiState.update { it.copy(partnerJustConnected = null) }
    }

    override fun onCleared() {
        super.onCleared()
        pairingListenerJob?.cancel()
    }
}