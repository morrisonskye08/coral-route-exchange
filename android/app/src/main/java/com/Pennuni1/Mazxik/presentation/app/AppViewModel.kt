package com.Pennuni1.Mazxik.presentation.app

import androidx.lifecycle.ViewModel
import com.Pennuni1.Mazxik.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val stack = ArrayDeque<Screen>()

    private val current = MutableStateFlow<Screen>(Screen.Splash)
    private val backAvailable = MutableStateFlow(false)

    val screen: StateFlow<Screen> = current.asStateFlow()
    val canGoBack: StateFlow<Boolean> = backAvailable.asStateFlow()

    fun openMenu() {
        stack.clear()
        current.value = Screen.Menu
        backAvailable.value = false
    }

    fun navigate(target: Screen) {
        if (target == current.value) return
        if (current.value != Screen.Splash) {
            stack.addLast(current.value)
        }
        current.value = target
        backAvailable.value = stack.isNotEmpty()
    }

    fun openResults() {
        stack.clear()
        stack.addLast(Screen.Menu)
        current.value = Screen.Results
        backAvailable.value = true
    }

    fun openGame() {
        if (current.value == Screen.Results) {
            stack.clear()
            stack.addLast(Screen.Menu)
            current.value = Screen.Game
            backAvailable.value = true
            return
        }
        navigate(Screen.Game)
    }

    fun back(): Boolean {
        val previous = stack.removeLastOrNull() ?: return false
        current.value = previous
        backAvailable.value = stack.isNotEmpty()
        return true
    }

    fun backToMenu() {
        stack.clear()
        current.value = Screen.Menu
        backAvailable.value = false
    }
}
