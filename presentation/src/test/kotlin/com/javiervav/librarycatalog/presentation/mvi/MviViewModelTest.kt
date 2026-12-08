package com.javiervav.librarycatalog.presentation.mvi

import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

class MviViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private data class CounterState(val count: Int)

    private sealed interface CounterEvent {
        data object Increment : CounterEvent

        data class Add(val amount: Int) : CounterEvent
    }

    private sealed interface CounterMutation {
        data class Added(val amount: Int) : CounterMutation
    }

    private fun reduce(state: CounterState, mutation: CounterMutation): CounterState =
        when (mutation) {
            is CounterMutation.Added -> state.copy(count = state.count + mutation.amount)
        }

    private inner class CounterViewModel :
        MviViewModel<CounterState, CounterEvent, CounterMutation>(CounterState(0), ::reduce) {
        override fun onEvent(event: CounterEvent) {
            when (event) {
                CounterEvent.Increment -> mutate(CounterMutation.Added(1))
                is CounterEvent.Add -> mutate(CounterMutation.Added(event.amount))
            }
        }
    }

    @Test
    fun `initial state is the one given to the constructor`() {
        assertEquals(CounterState(0), CounterViewModel().state.value)
    }

    @Test
    fun `mutate applies the reducer to the current state`() {
        val viewModel = CounterViewModel()

        viewModel.onEvent(CounterEvent.Increment)
        viewModel.onEvent(CounterEvent.Add(5))

        assertEquals(CounterState(6), viewModel.state.value)
    }
}
