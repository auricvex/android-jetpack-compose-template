plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}
dependencies {
    add("implementation", "com.google.dagger:hilt-android:2.61")
    add("ksp", "com.google.dagger:hilt-compiler:2.61")
}
