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
include(":core:logger")

include(":core:agenda-store")

include(":feature:agenda-ui")
include(":feature:draft")
include(":feature:draft-data")
include(":feature:feed")
include(":feature:calendar")
include(":feature:parser")
include(":feature:analytics")
include(":feature:synccalendar")
include(":feature:syncdevices")
include(":feature:habits")
include(":feature:recurrence")
include(":feature:more")
include(":feature:entryDetails")
include(":feature:notification")
include(":feature:schedule")
include(":feature:humanize")
include(":feature:backup")

include(":project:main")
