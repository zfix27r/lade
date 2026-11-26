package app.lade.domain.rrule.labels

import androidx.annotation.StringRes
import app.lade.domain.R
import app.lade.domain.rrule.RrulePreset

@StringRes
fun RrulePreset.labelRes(): Int = when (this) {
	RrulePreset.Daily -> R.string.rrule_preset_daily
	RrulePreset.Weekdays -> R.string.rrule_preset_weekdays
	RrulePreset.Weekly -> R.string.rrule_preset_weekly
	RrulePreset.EveryNDays -> R.string.rrule_preset_every_n_days
	RrulePreset.Monthly -> R.string.rrule_preset_monthly
	RrulePreset.Yearly -> R.string.rrule_preset_yearly
	RrulePreset.None -> R.string.rrule_preset_none
}