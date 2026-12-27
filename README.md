# 🗃️ Catalogify

Converts Gradle modules in the clipboard to the format used in `libs.versions.toml`.

Uses Kotlin/Native because I wanted fast startup times, and Kotlin scripting with `kotlinr` for some reason was taking 1s+ to startup.

It is quite simple, if you have this

```kotlin
    implementation("com.google.guava:guava:33.8.0-jre")
    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")
    implementation("com.github.ben-manes.caffeine:caffeine:3.3.1")
```

In your clipboard, it will be converted to

```toml
[versions]
guava = "33.8.0-jre"
kotlinx = "0.12.0"
caffeine = "3.3.1"

[libraries]
guava = { "module" = "com.google.guava:guava", version.ref = "guava" }
kotlinx-html-jvm = { "module" = "org.jetbrains.kotlinx:kotlinx-html-jvm", version.ref = "kotlinx" }
caffeine = { "module" = "com.github.ben-manes.caffeine:caffeine", version.ref = "caffeine" }
```

It ain't perfect (see the `kotlinx` version in the example) but works well enough. :)