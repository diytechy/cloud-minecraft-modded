import org.gradle.plugins.signing.Sign
import org.incendo.cloudbuildlogic.city
import org.incendo.cloudbuildlogic.jmp

plugins {
    id("org.incendo.cloud-build-logic.publishing")
}

indra {
    github("Incendo", "cloud-minecraft-modded") {
        ci(true)
    }
    mitLicense()

    configurePublications {
        pom {
            developers {
                jmp()
                city()
            }
        }
    }
}

publishing {
    repositories {
        maven("https://repo.repsy.io/mvn/diytechy/cloud-minecraft-modded") {
            name = "Repsy"
            credentials {
                username = providers.gradleProperty("repsyUsername").getOrElse("")
                password = providers.gradleProperty("repsyPassword").getOrElse("")
            }
        }
    }
}

// Repsy doesn't require signed artifacts, and CI has no GPG key configured,
// so disable the Sonatype/Central-Portal signing tasks indra wires in.
tasks.withType<Sign>().configureEach {
    enabled = false
}

// indra wires requireTagged into every publish-to-repository task, since
// Sonatype/Central Portal releases are tag-driven. We publish to Repsy on
// every push to master, not just tagged commits, so that check doesn't apply.
tasks.matching { it.name == "requireTagged" }.configureEach {
    enabled = false
}

javadocLinks {
    override(libs.fabricLoader, "https://maven.fabricmc.net/docs/fabric-loader-{version}")
    excludes.add("net.fabricmc.fabric-api:")
    defaultJavadocProvider = "https://www.javadocs.dev/{group}/{name}/{version}"
}
