import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// 版本号单一来源：根目录 gradle.properties 的 DAYCAT_VERSION_NAME / DAYCAT_VERSION_CODE
val appVersionName: String = providers.gradleProperty("DAYCAT_VERSION_NAME").get()
val appVersionCode: String = providers.gradleProperty("DAYCAT_VERSION_CODE").get()

android {
    namespace = "com.liu.dailycat"
    compileSdk = 33
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.liu.dailycat"
        minSdk = 21
        targetSdk = 33
        versionCode = appVersionCode.toInt()
        versionName = appVersionName
    }

    signingConfigs {
        create("release") {
            // 和 scripts/build_apk.sh 同一套环境变量：KS / KS_PASS / KS_ALIAS
            // 默认找 ~/.daycat/release.jks；密钥文件与密码不要进仓库
            val ks = System.getenv("KS") ?: "${System.getProperty("user.home")}/.daycat/release.jks"
            storeFile = file(ks)
            storePassword = System.getenv("KS_PASS") ?: ""
            keyAlias = System.getenv("KS_ALIAS") ?: "dailycat"
            keyPassword = System.getenv("KS_PASS") ?: ""
        }
    }

    buildTypes {
        release {
            // 阶段 0：不混淆、不裁资源，保证和旧 APK 行为一致
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    androidResources {
        // 字体和猫图别被二次压缩，首屏跟现在一样快
        noCompress += listOf("woff2", "webp")
    }

    lint {
        abortOnError = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_1_8)
    }
}

// 等价于 scripts/build_apk.sh 的「0.0 同步版本进 index.html」；顺带把 docs/index.html 同步成同一份
val syncWebVersion by tasks.registering {
    val vn = appVersionName
    val vc = appVersionCode
    val idx = layout.projectDirectory.file("src/main/assets/www/index.html")
    doLast {
        val f = idx.asFile
        val t = f.readText(Charsets.UTF_8)
        val out = Regex("var BUILD='[^']*'; var VCODE=[0-9]*;").replace(t, "var BUILD='$vn'; var VCODE=$vc;")
        if (out != t) f.writeText(out, Charsets.UTF_8)
        val docs = rootProject.layout.projectDirectory.dir("docs").asFile
        if (docs.isDirectory) File(docs, "index.html").writeText(out, Charsets.UTF_8)
    }
}

tasks.named("preBuild") { dependsOn(syncWebVersion) }
