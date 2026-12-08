package com.javiervav.librarycatalog.presentation.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Base class for screen ViewModels. The UI sends [Event]s through [onEvent]; every state
 * change goes through [mutate], which applies the pure [reducer] to the current state.
 */
abstract class MviViewModel<State : Any, Event : Any, Mutation : Any>(
    initialState: State,
    private val reducer: (State, Mutation) -> State,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    abstract fun onEvent(event: Event)

    protected fun mutate(mutation: Mutation) {
        _state.update { reducer(it, mutation) }
    }
}
