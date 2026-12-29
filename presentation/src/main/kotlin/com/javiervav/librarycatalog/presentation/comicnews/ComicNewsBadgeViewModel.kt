package com.javiervav.librarycatalog.presentation.comicnews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.usecase.CheckComicNewsUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveComicNewsStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Dot of the bottom bar (ADR-061, ADR-063). It belongs to no screen: it is created outside the
 * navigation entries, so it lives as long as the activity and rotating does not repeat the
 * daily check.
 */
@HiltViewModel
class ComicNewsBadgeViewModel @Inject constructor(
    checkComicNews: CheckComicNewsUseCase,
    observeStatus: ObserveComicNewsStatusUseCase,
) : ViewModel() {
    private val _hasUnseen = MutableStateFlow(false)
    val hasUnseen: StateFlow<Boolean> = _hasUnseen.asStateFlow()

    init {
        viewModelScope.launch {
            observeStatus().collect { _hasUnseen.value = it.hasUnseen }
        }
        // The result is ignored on purpose: a failed check is not shown.
        viewModelScope.launch { checkComicNews() }
    }
}
