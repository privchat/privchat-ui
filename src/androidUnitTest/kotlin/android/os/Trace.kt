package android.os

// Compose brackets recomposition with platform trace sections. Only local JVM
// tests lack this Android runtime service. Keep other framework stubs strict.
object Trace {
    @JvmStatic
    fun beginSection(@Suppress("UNUSED_PARAMETER") sectionName: String) = Unit

    @JvmStatic
    fun endSection() = Unit
}
