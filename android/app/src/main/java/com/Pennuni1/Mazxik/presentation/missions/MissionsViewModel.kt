package com.Pennuni1.Mazxik.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.Mission
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.usecase.EvaluateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MissionsUiState(
    val missions: List<Mission> = emptyList(),
    val claimed: Int = 0
)

class MissionsViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val state = MutableStateFlow(MissionsUiState())

    val uiState: StateFlow<MissionsUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            progress.progress.collect { saved ->
                state.value = MissionsUiState(
                    missions = EvaluateMissionsUseCase.activeMissions(saved, SampleData.missionPool),
                    claimed = saved.missionsClaimed
                )
            }
        }
    }

    fun claim(slot: Int) {
        progress.update { saved ->
            EvaluateMissionsUseCase.claim(saved, SampleData.missionPool, slot)
        }
    }
}
