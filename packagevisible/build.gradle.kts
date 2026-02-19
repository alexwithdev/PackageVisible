plugins {
  alias(libs.plugins.android.library)
  `maven-publish`
}

android {
  namespace = "io.github.alexwithdev.packagevisible"
  compileSdk = 36

  defaultConfig {
    minSdk = 24
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }

  publishing {
    singleVariant("release") {
      withSourcesJar()
    }
  }
}

dependencies {
  implementation(libs.kotlinx.coroutines.android)
}

afterEvaluate {
  publishing {
    publications {
      create<MavenPublication>("release") {
        from(components["release"])
        groupId = "io.github.alexwithdev"
        artifactId = "packagevisible"
        version = project.findProperty("LIB_VERSION") as String? ?: "1.0.0"
      }
    }
    repositories {
      maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/alexwithdev/TestPackageVisible")
        credentials {
          username = System.getenv("GITHUB_ACTOR")
            ?: project.findProperty("gpr.user") as String?
          password = System.getenv("GITHUB_TOKEN")
            ?: project.findProperty("gpr.key") as String?
        }
      }
    }
  }
}
