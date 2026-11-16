pluginManagement {
	repositories {
		google()
		mavenCentral()
		gradlePluginPortal()
	}
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
	repositories {
		google()
		mavenCentral()
	}
}

rootProject.name = "lade"
include(":app")

include(":core:resources")
include(":core:database")
include(":core:domain")
include(":core:ui")

include(":db:agenda")
include(":db:agenda-store")

include(":feature:agenda-ui")
include(":feature:draft")
include(":feature:draft-data")
include(":feature:feed")
include(":feature:calendar")
include(":feature:calendar-data")
include(":feature:parser")
include(":feature:analytics")
include(":feature:synccalendar")
include(":feature:syncdevices")
include(":feature:habits")
include(":feature:recurrence")
include(":feature:planer")
include(":feature:settings")
include(":feature:more")
include(":feature:entryDetails")
include(":feature:notifications")
include(":feature:schedule")
include(":feature:humanize")
include(":feature:backup")

include(":project:main")
