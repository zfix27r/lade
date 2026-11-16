package app.lade.calendar.internal.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import app.lade.calendar.api.config.CalendarConfig
import app.lade.calendar.internal.main.CalendarActions
import app.lade.calendar.internal.main.CalendarUiState
import app.lade.calendar.internal.strip.CalendarStripView
import app.lade.calendar.internal.strip.rememberStripHostState
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun ListLayout(
    uiState: StateFlow<CalendarUiState>,
    uiActions: CalendarActions,
    config: CalendarConfig,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    val host = rememberStripHostState(
        listState = listState,
        uiState = uiState,
        config = config.strip,
    )

    val topOffsetProvider: () -> Dp = remember(host) {
        {
            val layout = host.layout.value
            val progress = host.progress.value
            layout.listTopOffsetY(progress)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CalendarStripView(
            host = host,
            currentDate = uiState,
            days = days,
            marks = marks,
            actions = uiActions,
            onDateSelected = uiActions.onSelectedDateChange,
            config = config.strip,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(host.connection),
        ) {
            ListContent(
                days = days,
                topOffsetProvider = topOffsetProvider,
                listState = listState,
                navToAgendaByEntryId = uiActions.navToAgenda,
                onEntryLongPress = uiActions.onEntryLongPress,
                onGoalToggle = uiActions.onGoalToggle,
                onGoalValueChange = uiActions.onGoalValueChange,
                config = config.list,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}