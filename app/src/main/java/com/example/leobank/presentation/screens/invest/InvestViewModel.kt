package com.example.leobank.presentation.screens.invest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.model.InstrumentCategory
import com.example.leobank.domain.usecase.invest.GetHomeSuggestionsUseCase
import com.example.leobank.domain.usecase.invest.GetInstrumentsPageUseCase
import com.example.leobank.domain.usecase.invest.GetLogoUrlUseCase
import com.example.leobank.presentation.util.InvestUiStateWrapper
import com.example.leobank.presentation.util.userMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class InvestViewModel @Inject constructor(
    private val getPage: GetInstrumentsPageUseCase,
    private val getHomeSuggestions: GetHomeSuggestionsUseCase,
    private val getLogoUrl: GetLogoUrlUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(InvestUiState())
    val state: StateFlow<InvestUiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var nextPage = 0
    private var pageJob: Job? = null

    private val requestedLogos = mutableSetOf<String>()
    private val logoGate = Semaphore(LOGO_PARALLELISM)

    init {
        loadHome()
        viewModelScope.launch {
            queryFlow.drop(1).debounce(SEARCH_DEBOUNCE_MS.milliseconds).distinctUntilChanged().collect {
                if (_state.value.tab != InvestTab.PORTFOLIO) loadFirstPage()
            }
        }
    }

    fun onTabSelected(tab: InvestTab) {
        if (tab == _state.value.tab) return
        _state.update { it.copy(tab = tab) }
        if (tab == InvestTab.PORTFOLIO) {
            pageJob?.cancel()
            if (_state.value.home is InvestUiStateWrapper.Error) loadHome()
        } else {
            loadFirstPage()
        }
    }

    fun onSearchToggle() {
        val s = _state.value
        if (s.searchActive) {
            _state.update { it.copy(searchActive = false, query = "") }
            queryFlow.value = ""
        } else {
            _state.update { it.copy(searchActive = true) }
            if (s.tab == InvestTab.PORTFOLIO) onTabSelected(InvestTab.STOCKS)
        }
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun loadNextPage() {
        val s = _state.value
        val category = s.tab.toCategory() ?: return
        if (s.listStatus != ListStatus.Content || s.endReached || s.isLoadingMore) return
        _state.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        requestPage(category)
    }

    fun retry() {
        _state.update { it.copy(errorMessageResId = null) }
        if (_state.value.tab == InvestTab.PORTFOLIO) loadHome() else loadFirstPage()
    }

    fun dismissError() {
        _state.update { it.copy(errorMessageResId = null) }
    }

    fun onItemShown(item: Instrument) {
        if (!requestedLogos.add(item.apiSymbol)) return
        viewModelScope.launch {
            val url = logoGate.withPermit { getLogoUrl(item) }
            if (url == null) {
                requestedLogos.remove(item.apiSymbol)
            } else {
                _state.update { it.copy(logos = it.logos + (item.apiSymbol to url)) }
            }
        }
    }

    private fun loadHome() {
        _state.update { it.copy(home = InvestUiStateWrapper.Loading, errorMessageResId = null) }
        viewModelScope.launch {
            getHomeSuggestions()
                .onSuccess { home -> _state.update { it.copy(home = InvestUiStateWrapper.Success(home)) } }
                .onFailure { e ->
                    val resId = e.userMessageRes()
                    _state.update { it.copy(home = InvestUiStateWrapper.Error(""), errorMessageResId = resId) }
                }
        }
    }

    private fun loadFirstPage() {
        val category = _state.value.tab.toCategory() ?: return
        pageJob?.cancel()
        nextPage = 0
        _state.update {
            it.copy(
                items = emptyList(),
                listStatus = ListStatus.Loading,
                isLoadingMore = false,
                loadMoreError = null,
                errorMessageResId = null,
                endReached = false
            )
        }
        requestPage(category)
    }

    private fun requestPage(category: InstrumentCategory) {
        val page = nextPage
        val query = _state.value.query
        pageJob = viewModelScope.launch {
            getPage(category, query, page, PAGE_SIZE)
                .onSuccess { result ->
                    nextPage = page + 1
                    _state.update {
                        it.copy(
                            items = (it.items + result.items).distinctBy { i -> i.apiSymbol },
                            listStatus = ListStatus.Content,
                            isLoadingMore = false,
                            endReached = result.endReached
                        )
                    }
                    if (result.items.isEmpty() && !result.endReached) requestPage(category)
                }
                .onFailure { e ->
                    val resId = e.userMessageRes()
                    _state.update {
                        if (page == 0) it.copy(listStatus = ListStatus.Error(""), errorMessageResId = resId)
                        else it.copy(isLoadingMore = false, loadMoreError = "", errorMessageResId = resId)
                    }
                }
        }
    }

    private fun InvestTab.toCategory(): InstrumentCategory? = when (this) {
        InvestTab.PORTFOLIO -> null
        InvestTab.STOCKS -> InstrumentCategory.STOCKS
        InvestTab.CRYPTO -> InstrumentCategory.CRYPTO
        InvestTab.FUNDS -> InstrumentCategory.FUNDS
    }

    companion object {
        const val PAGE_SIZE = 20
        const val SEARCH_DEBOUNCE_MS = 400L
        const val LOGO_PARALLELISM = 2
        const val ENABLE_STOCK_LOGOS = true
    }
}
