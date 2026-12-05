package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state

    private var hasStarted = false
    private var isRequestInFlight = false

    fun start() {
        if (hasStarted || isRequestInFlight) return
        if (_state.value !is PassScreenState.InitialLoading) return
        hasStarted = true
        launchInitialLoad()
    }

    fun refresh() {
        if (isRequestInFlight) return
        val current = _state.value as? PassScreenState.Content ?: return
        launchRefresh(current)
    }

    fun retry() {
        if (isRequestInFlight) return
        if (_state.value !is PassScreenState.InitialError) return
        _state.value = PassScreenState.InitialLoading
        launchInitialLoad()
    }

    private fun launchInitialLoad() {
        isRequestInFlight = true
        scope.launch {
            try {
                repository.load().fold(
                    onSuccess = { data ->
                        _state.value = PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = { error ->
                        val message = error.message?.takeIf { it.isNotBlank() }
                            ?: "Не удалось загрузить пропуск"
                        _state.value = PassScreenState.InitialError(message)
                    },
                )
            } finally {
                isRequestInFlight = false
            }
        }
    }

    private fun launchRefresh(current: PassScreenState.Content) {
        isRequestInFlight = true
        _state.value = current.copy(isRefreshing = true)
        scope.launch {
            try {
                repository.load().fold(
                    onSuccess = { data ->
                        _state.value = PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = {
                        _state.value = PassScreenState.Content(
                            data = current.data,
                            isRefreshing = false,
                            isOffline = true,
                        )
                    },
                )
            } finally {
                isRequestInFlight = false
            }
        }
    }
}
