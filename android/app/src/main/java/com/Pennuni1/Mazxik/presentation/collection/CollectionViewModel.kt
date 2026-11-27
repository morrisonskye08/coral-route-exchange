package com.Pennuni1.Mazxik.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Pennuni1.Mazxik.core.config.GameConfig
import com.Pennuni1.Mazxik.data.sample.SampleData
import com.Pennuni1.Mazxik.domain.model.StageTheme
import com.Pennuni1.Mazxik.domain.model.StampCondition
import com.Pennuni1.Mazxik.domain.model.StampId
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StampCard(
    val id: StampId,
    val theme: StageTheme,
    val condition: StampCondition,
    val unlocked: Boolean,
    val stageLabel: Int
)

data class CollectionUiState(
    val cards: List<StampCard> = emptyList(),
    val unlocked: Int = 0,
    val total: Int = GameConfig.STAMP_COUNT
)

class CollectionViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val state = MutableStateFlow(CollectionUiState())

    val uiState: StateFlow<CollectionUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            progress.progress.collect { saved ->
                val cards = SampleData.stamps.mapIndexed { position, definition ->
                    StampCard(
                        id = definition.id,
                        theme = definition.theme,
                        condition = definition.condition,
                        unlocked = saved.stamps.contains(definition.id),
                        stageLabel = position + 1
                    )
                }
                state.value = CollectionUiState(
                    cards = cards,
                    unlocked = cards.count { it.unlocked },
                    total = cards.size
                )
            }
        }
    }
}
