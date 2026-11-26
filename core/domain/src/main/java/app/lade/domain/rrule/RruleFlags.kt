package app.lade.domain.rrule

object RruleFlags {
	const val MONDAY = 1 shl 0
	const val TUESDAY = 1 shl 1
	const val WEDNESDAY = 1 shl 2
	const val THURSDAY = 1 shl 3
	const val FRIDAY = 1 shl 4
	const val SATURDAY = 1 shl 5
	const val SUNDAY = 1 shl 6
	const val ALL = MONDAY or TUESDAY or WEDNESDAY or THURSDAY or FRIDAY or SATURDAY or SUNDAY
	const val WEEKDAYS = MONDAY or TUESDAY or WEDNESDAY or THURSDAY or FRIDAY

	val ALL_DAY_FLAGS = listOf(
		MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY,
	)

	fun has(flags: Int, day: Int): Boolean = flags and day != 0

	fun toggle(flags: Int, day: Int): Int =
		if (has(flags, day)) flags and day.inv() else flags or day
}