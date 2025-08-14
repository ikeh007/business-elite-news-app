// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    // Include the Android application plugin alias, but don't apply here
    alias(libs.plugins.androidApplication) apply false
}

buildscript {
    dependencies {
        // Google Services plugin for Firebase
        classpath("com.google.gms:google-services:4.3.15")

        // Optional but useful: Firebase Crashlytics or Performance Monitoring plugin (if you use them)
        // classpath("com.google.firebase:firebase-crashlytics-gradle:2.9.9")
    }
}


