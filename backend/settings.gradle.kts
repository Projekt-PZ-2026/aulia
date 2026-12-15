rootProject.name = "aulia"

include("core:shared")
include("core:identity")
include("core:organizations")
include("core:listings")
include("core:enrollment")
include("core:reviews")
include("core:moderation")
include("core:notifications")
include("core:promotion")
include("core:analytics")
include("app")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
