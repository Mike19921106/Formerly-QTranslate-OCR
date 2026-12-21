plugins {
    kotlin("jvm") version "1.9.22"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.qtranslate.plugin.ocrspace"
version = "1.2.30" 

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    
    // QTranslate 主程式提供的 API
    compileOnly(files("libs/QTranslate.jar")) 
}

// 🌟 補回你當初成功破關的關鍵：忽略版本檢查標籤 🌟
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs = listOf("-Xskip-metadata-version-check")
    }
}

tasks {
    // 🌟 修改這裡：限制只對 plugin.json 做變數擴展，放過圖片等二進位檔案
    processResources {
        filesMatching("plugin.json") {
            expand(mapOf("version" to project.version))
        }
    }

    shadowJar {
        archiveBaseName.set("OCR-Space-Plugin")
        archiveClassifier.set("") 
        archiveVersion.set(project.version.toString())
    }
}