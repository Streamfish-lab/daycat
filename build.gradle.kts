// 根工程：只声明插件版本，不写具体配置（配置都在 app/build.gradle.kts）
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
