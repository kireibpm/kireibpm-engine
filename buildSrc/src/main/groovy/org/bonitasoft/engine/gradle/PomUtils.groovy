package org.kireibpm.engine.gradle


import org.gradle.api.publish.maven.MavenPom

/**
 * Utility class to generate Community information necessary to publish to
 * Maven Central.
 *
 * @author Emmanuel Duchastenier
 */
class PomUtils {

    static void pomCommunityPublication(MavenPom pom) {
        pom.with {
            url = 'https://kireibpm.org/'
            organization {
                name = 'KireiBPM'
                url = 'https://kireibpm.org/'
            }
            developers {
                developer {
                    id = "kireibpm"
                    name = "KireiBPM"
                    organization = "KireiBPM"
                    organizationUrl = "https://kireibpm.org/"
                }
            }
            scm {
                connection = "scm:git:https://github.com/kireibpm/kireibpm-engine.git"
                developerConnection = "scm:git:ssh://git@github.com/kireibpm/kireibpm-engine.git"
                url = "https://github.com/kireibpm/kireibpm-engine"
            }
            licenses {
                license {
                    name = 'GNU Lesser General Public License Version 2.1'
                    url = 'http://www.gnu.org/licenses/lgpl-2.1.html'
                    distribution = 'repo'
                }
            }
        }
    }
}
