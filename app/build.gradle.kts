import selgis.GenerateSiteIcon
import selgis.SiteConfig

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val rootDirFiles = rootProject.layout.projectDirectory
val site = SiteConfig.parse(providers.fileContents(rootDirFiles.file("selgis.properties")).asText.get())
val offline = gradle.startParameter.isOffline

android {
    namespace = "com.example.selgis"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = site.applicationId()
        manifestPlaceholders["siteName"] = site.name()
        buildConfigField("String", "SITE_URL", "\"${site.url()}\"")
        buildConfigField("String", "ALLOWED_HOSTS", "\"${site.allowedHosts()}\"")
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents.onVariants { variant ->
    val icons = tasks.register<GenerateSiteIcon>("generate${variant.name.replaceFirstChar { it.uppercase() }}SiteIcon") {
        appName.set(site.name())
        host.set(site.host())
        fetchFavicon.set(site.icon() == "favicon" && !offline)
        if (site.icon() != "letter" && site.icon() != "favicon") {
            localIcon.set(rootDirFiles.file(site.icon()))
        }
    }
    variant.sources.res?.addGeneratedSourceDirectory(icons, GenerateSiteIcon::getResDir)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
