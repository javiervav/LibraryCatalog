package com.javiervav.librarycatalog.presentation.newmembercard

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.usecase.AddMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveMemberCardsUseCase
import com.javiervav.librarycatalog.domain.usecase.PrepareMemberCardImageUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * State holder of the "Nueva tarjeta" screen (ADR-041, ADR-043, ui-models 5e.5). It prepares
 * the image picked by the user ([sourceUri], a navigation argument given by assisted
 * injection, ADR-015) and saves the card.
 *
 * Preparing an image empties the repository's pending directory, and any repository write
 * cleans up files that no card references, pending images included (ADR-041). So while a
 * prepared image has not been saved, no other repository operation (rename, replace, delete)
 * may run; the navigation keeps the other screens from acting at the same time.
 *
 * There is no field with the prepared image: it is rebuilt from the path in the state.
 */
@HiltViewModel(assistedFactory = NewMemberCardViewModel.Factory::class)
class NewMemberCardViewModel @AssistedInject constructor(
    @Assisted sourceUri: String,
    observeMemberCards: ObserveMemberCardsUseCase,
    private val prepareMemberCardImage: PrepareMemberCardImageUseCase,
    private val addMemberCard: AddMemberCardUseCase,
) : MviViewModel<NewMemberCardUIState, NewMemberCardUIEvent, NewMemberCardMutation>(
    NewMemberCardUIState(),
    ::reduce,
) {

    /** The only job of the current preparation. */
    private var prepareJob: Job? = null

    init {
        viewModelScope.launch {
            observeMemberCards().collect { mutate(NewMemberCardMutation.CardsLoaded(it)) }
        }
        prepare(sourceUri)
    }

    override fun onEvent(event: NewMemberCardUIEvent) {
        when (event) {
            is NewMemberCardUIEvent.ChangeImage -> {
                val current = state.value
                if (!current.isSaving && !current.isSaved) prepare(event.sourceUri)
            }
            is NewMemberCardUIEvent.Save -> save(event.name)
            NewMemberCardUIEvent.NoSpaceDialogDismissed -> mutate(NewMemberCardMutation.NoSpaceDialogDismissed)
        }
    }

    private fun prepare(sourceUri: String) {
        prepareJob?.cancel()
        mutate(NewMemberCardMutation.ImagePreparing)
        prepareJob = viewModelScope.launch {
            val result = prepareMemberCardImage(sourceUri)
            // A cancelled preparation never reaches the state, even if it finished anyway.
            coroutineContext.ensureActive()
            mutate(NewMemberCardMutation.ImagePrepared(result))
        }
    }

    private fun save(name: String) {
        val current = state.value
        val ready = current.image as? NewMemberCardImageUIModel.Ready ?: return
        if (current.isSaving || current.isSaved) return
        mutate(NewMemberCardMutation.SaveStarted)
        viewModelScope.launch {
            // NonCancellable: leaving the screen right after the tap must not cut the write,
            // and SaveFinished must always be sent so that isSaving is never left on.
            withContext(NonCancellable) {
                val result = addMemberCard(name, PreparedImageModel(ready.path))
                mutate(NewMemberCardMutation.SaveFinished(result))
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(sourceUri: String): NewMemberCardViewModel
    }
}
