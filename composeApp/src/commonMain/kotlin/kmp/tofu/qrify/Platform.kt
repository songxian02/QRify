package kmp.tofu.qrify

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform