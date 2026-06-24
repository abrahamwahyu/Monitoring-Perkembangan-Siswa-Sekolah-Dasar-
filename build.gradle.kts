// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false

    id("com.google.gms.google-services") version "4.4.2" apply false
}
buildscript {
    repositories {
        google()  // pastikan repositori google ada di sini
    }
    dependencies {
        classpath ("com.google.gms:google-services:4.4.2")  // sesuaikan dengan versi terbaru
    }
}