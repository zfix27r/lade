package app.lade.calendar.internal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lade.calendar.api.config.CalendarConfig
import app.lade.calendar.internal.data.MarkedDatesStore
import app.lade.calendar.internal.data.shiftCalendarDate
import app.lade.calendar.internal.data.timelineWindow
import app.lade.calendar.internal.dates.grid.buildCalendarDatesWeeks
import app.lade.calendar.internal.main.CalendarDateMode
import app.lade.calendar.api.config.main.CalendarMode
import app.lade.calendar.internal.main.CalendarUiEvent
import app.lade.calendar.internal.main.CalendarUiState
import app.lade.calendardata.api.FinishTimerUseCase
import app.lade.calendardata.api.ObserveCalendarUseCase
import app.lade.calendardata.api.SetGoalAmountUseCase
import app.lade.calendardata.api.SkipAllGoalsUseCase
import app.lade.calendardata.api.StartTimerUseCase
import app.lade.calendardata.api.ToggleAllGoalsUseCase
import app.lade.calendardata.api.ToggleGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
internal class CalendarViewModel @Inject constructor(
    private val observeCalendar: ObserveCalendarUseCase,
    private val toggleGoal: ToggleGoalUseCase,
    private val toggleAllGoals: ToggleAllGoalsUseCase,
    private val skipAllGoals: SkipAllGoalsUseCase,
    private val setGoalAmount: SetGoalAmountUseCase,
    private val startTimer: StartTimerUseCase,
    private val finishTimer: FinishTimerUseCase,
    internal val markedDatesStore: MarkedDatesStore,
    private val savedStateHandle: SavedStateHandle,
    private val config: CalendarConfig,
) : ViewModel() {
    private var loadJob: Job? = null

    private val _uiState: MutableStateFlow<CalendarUiState?> = MutableStateFlow(null)
    val uiState: StateFlow<CalendarUiState?> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CalendarUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<CalendarUiEvent> = _events.asSharedFlow()

    init {
        loadDefault()
    }

    fun setSelectedDate(selectedDate: LocalDate) {
        val current = _uiState.value
        val mode = current?.mode ?: config.main.mode

        savedStateHandle[KEY_SELECTED_DATE] = selectedDate.toString()
        savedStateHandle[KEY_VISIBLE_DATE] = selectedDate.toString()

        updateRange(mode, selectedDate, selectedDate)
    }

    fun setVisibleDate(visibleDate: LocalDate) {
        val current = _uiState.value
        val selectedDate = current?.selectedDate ?: config.main.today
        val mode = current?.mode ?: config.main.mode

        savedStateHandle[KEY_VISIBLE_DATE] = visibleDate.toString()

        updateRange(mode, selectedDate, visibleDate)
    }

    fun setMode(mode: CalendarMode) {
        val current = _uiState.value
        val selectedDate = current?.selectedDate ?: config.main.today
        val visibleDate = current?.visibleDate ?: config.main.today

        savedStateHandle[KEY_MODE] = mode.name

        updateRange(mode, selectedDate, visibleDate)
    }

    private fun loadDefault() {
        val mode = savedStateHandle.get<String>(KEY_MODE)
            ?.let { runCatching { CalendarMode.valueOf(it) }.getOrNull() }
            ?: config.main.mode

        val selectedDate = savedStateHandle.get<String>(KEY_SELECTED_DATE)
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: config.main.today

        val visibleDate = savedStateHandle.get<String>(KEY_VISIBLE_DATE)
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: config.main.today

        updateRange(mode, selectedDate, visibleDate)
    }

    private fun updateRange(mode: CalendarMode, selectedDate: LocalDate, visibleDate: LocalDate) {
        val current = _uiState.value
        val range = current?.range

        val buffer =
            if (mode == CalendarMode.YEAR) config.main.bufferYear else config.main.bufferMonth
        val newRange = visibleDate.minusMonths(buffer)..visibleDate.plusMonths(buffer)

        if (range != newRange) {
            loadJob?.cancel()
            loadJob = viewModelScope.launch {
                observeCalendar(newRange.start, newRange.endInclusive)
                    .collect { days ->
                        _uiState.value = CalendarUiState(
                            mode = mode,
                            selectedDate = selectedDate,
                            visibleDate = visibleDate,
                            range = newRange,
                            days = days,
                        )
                    }
            }
        } else {
            _uiState.value = current.copy(
                mode = mode,
                selectedDate = selectedDate,
                visibleDate = visibleDate,
            )
        }
    }

    fun onSwipe(direction: CalendarDateMode) {
        val current = _uiState.value ?: return
        if (current.mode == CalendarMode.LIST) return
        val delta = when (direction) {
            CalendarDateMode.FORWARD -> 1L
            CalendarDateMode.BACKWARD -> -1L
        }
        setVisibleDate(shiftCalendarDate(current.visibleDate, current.mode, delta))
    }

    fun onTimelineScroll(firstVisibleDate: LocalDate) {
        if (_mode.value != CalendarMode.TIMELINE) return
        _visibleDate.value = firstVisibleDate
        val window = timelineWindow
        var next = window
        if (window.isNearStart(firstVisibleDate, timelineConfig.loadThresholdDays)) {
            next = next.growsStart(timelineConfig.pageDays)
        }
        if (window.isNearEnd(firstVisibleDate, timelineConfig.loadThresholdDays)) {
            next = next.growsEnd(timelineConfig.pageDays)
        }
        if (next != window) {
            timelineWindow = next
            observeTimeline()
        }
    }

    fun toggleDone(entryId: Long, date: LocalDate) {
        viewModelScope.launch {
            runCatching { toggleAllGoals(entryId, date) }
                .onFailure { _events.tryEmit(CalendarUiEvent.Error("Failed to toggle")) }
        }
    }

    fun toggleGoal(entryId: Long, date: LocalDate, goalId: Long) {
        viewModelScope.launch {
            runCatching { toggleGoal(entryId, date, goalId) }
                .onFailure { _events.tryEmit(CalendarUiEvent.Error("Failed to toggle goal")) }
        }
    }

    fun markSkip(entryId: Long, date: LocalDate) {
        viewModelScope.launch {
            runCatching { skipAllGoals(entryId, date) }
                .onFailure { _events.tryEmit(CalendarUiEvent.Error("Failed to skip")) }
        }
    }

    fun archiveEntry(entryId: Long) {
        _events.tryEmit(CalendarUiEvent.Error("Not implemented"))
    }

    fun setGoalAmount(entryId: Long, date: LocalDate, goalId: Long, amount: Int) {
        viewModelScope.launch {
            runCatching { setGoalAmount(entryId, date, goalId, amount) }
                .onFailure {
                    _events.tryEmit(CalendarUiEvent.Error("Failed to set goal amount"))
                }
        }
    }

    fun startTimer(entryId: Long, date: LocalDate) {
        viewModelScope.launch {
            runCatching {
                startTimer(entryId, date, System.currentTimeMillis())
            }.onFailure {
                _events.tryEmit(CalendarUiEvent.Error("Failed to start timer"))
            }
        }
    }

    fun finishTimer(entryId: Long, date: LocalDate, actualMinutes: Int) {
        viewModelScope.launch {
            runCatching {
                finishTimer(
                    entryId = entryId,
                    date = date,
                    endedAtMs = System.currentTimeMillis(),
                    actualMinutes = actualMinutes,
                )
            }.onFailure {
                _events.tryEmit(CalendarUiEvent.Error("Failed to finish timer"))
            }
        }
    }

    companion object {
        private const val KEY_MODE = "calendar.mode"
        private const val KEY_SELECTED_DATE = "calendar.selectedDate"
        private const val KEY_VISIBLE_DATE = "calendar.visibleDate"
    }
}