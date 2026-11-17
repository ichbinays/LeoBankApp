package com.example.leobank.presentation.screens.menu

import com.example.leobank.R
import com.example.leobank.data.model.CardEntity
import com.example.leobank.presentation.base.BaseViewModel
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : BaseViewModel<MenuUiState, Unit>(MenuUiState()) {

    init {
        fetchMenuData()
    }

    fun fetchMenuData() {
        executeSafe(
            call = {
                val cardsSnapshot = firestore.collection("cards").get().await()
                cardsSnapshot.documents.mapNotNull { it.toObject(CardEntity::class.java) }
            },
            onLoading = {
                updateState { it.copy(isLoading = true, errorResId = null) }
            },
            onSuccess = { cards ->
                val currentCard = cards.firstOrNull() ?: CardEntity()
                updateState {
                    it.copy(
                        isLoading = false,
                        card = currentCard,
                        errorResId = null
                    )
                }
            },
            onError = { _, resId ->
                updateState {
                    it.copy(
                        isLoading = false,
                        errorResId = resId ?: R.string.error_data_load
                    )
                }
            }
        )
    }
}
