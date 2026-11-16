package app.lade.calendar.internal.strip

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import app.lade.calendar.api.config.StripConfig
import app.lade.calendar.internal.main.CalendarUiState
import app.lade.calendar.internal.strip.data.StripStateHolder
import app.lade.calendar.internal.strip.data.stripWeeks
import app.lade.calendar.internal.strip.layout.StripLayout
import app.lade.calendar.internal.strip.swipe.StripSwipeGesture
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.temporal.WeekFields

@Composable
internal fun rememberStripHostState(
    listState: LazyListState,
    uiState: StateFlow<CalendarUiState>,
    config: StripConfig,
): StripHostState {

    val locale = LocalLocale.current.platformLocale
    val weekFields = remember(locale) { WeekFields.of(locale) }

    val density = LocalDensity.current
    val fullScrollPx = with(density) {
        (config.rowHeight * config.scrollRows).toPx()
    }

    val initialDate = remember { uiState.value.visibleDate }
    val dateFlow = remember(uiState) {
        uiState.map { it?.visibleDate ?: it?.selectedDate }
            .distinctUntilChanged()
    }

    val holder = remember {
        StripStateHolder(initialDate = uiState.value.visibleDate)
    }

    LaunchedEffect(holder, uiState) {
        uiState
            .map { it.visibleDate }
            .distinctUntilChanged()
            .collect { holder.followCalendarDate(it) }
    }

    val gesture = remember(holder, config) { StripSwipeGesture(holder, config) }

    val connection = remember(holder, gesture, listState, fullScrollPx) {
        StripConnection(holder, gesture, listState, fullScrollPx)
    }

    val layout = remember {
        derivedStateOf {
            val stripDate = holder.stripDate.value
            val weeks = stripWeeks(stripDate, weekFields)
            val activeIndex = weeks.indexOfFirst { it.contains(stripDate) }.coerceAtLeast(0)
            StripLayout(
                activeWeekIndex = activeIndex,
                totalRows = weeks.size,
                rowHeight = config.rowHeight,
            )
        }
    }

    return remember(holder, gesture, connection) {
        StripHostState(
            holder = holder,
            gesture = gesture,
            connection = connection,
            swipeState = holder.swipeState,
            stripDate = holder.stripDate,
            dateSelected = holder.dateSelected,
            layout = layout,
            progress = holder.targetProgress,
        )
    }
}