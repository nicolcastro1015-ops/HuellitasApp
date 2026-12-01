plugins {
    id("com.android.application")
    id("com.google.gms.google-services")   // lee app/google-services.json
}

android {
    namespace = "com.example.huellitasapp"
    compileSdk = 35

    defaultConfig {
        // Debe ser EXACTAMENTE el mismo package que registres en Firebase Console
        applicationId = "com.example.huellitasapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.9.3")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Listado con RecyclerView + CardView (requisito de la evaluacion)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // Firebase: el BoM controla las versiones, por eso firestore va sin numero
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-firestore")
}
