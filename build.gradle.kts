import com.github.gradle.node.npm.task.NpxTask

plugins {
    id("org.jetbrains.kotlin.jvm") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.allopen") version "2.3.21"
    id("com.google.devtools.ksp") version "2.3.8"
    id("io.micronaut.application") version "5.0.0"
    id("com.gradleup.shadow") version "9.4.1"
    id("com.github.node-gradle.node") version "7.0.2"
    id("com.google.cloud.tools.jib") version "3.5.3"
    id("io.micronaut.aot") version "5.0.0"
}

version = "1.0.1"
group = "dev.jotxee"


val kotlinVersion: String by project

repositories {
    mavenCentral()
}

configurations.all {
    resolutionStrategy {
        eachDependency {
            if (requested.group.startsWith("org.graalvm") && requested.name != "icu4j" && requested.name != "xz") {
                useVersion("25.0.2")
            }
        }
    }
}

dependencies {
    ksp("io.micronaut:micronaut-http-validation")
    ksp("io.micronaut.serde:micronaut-serde-processor")
    implementation("io.micronaut:micronaut-management")
    implementation("io.micronaut.email:micronaut-email-template")
    implementation("io.micronaut.kotlin:micronaut-kotlin-runtime")
    implementation("io.micronaut.rss:micronaut-rss")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("io.micronaut.views:micronaut-views-react")
    implementation("org.jetbrains.kotlin:kotlin-reflect:${kotlinVersion}")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:${kotlinVersion}")
    compileOnly("io.micronaut:micronaut-http-client")
    runtimeOnly("ch.qos.logback:logback-classic")
    runtimeOnly("com.fasterxml.jackson.module:jackson-module-kotlin") {
      exclude(group = "org.jetbrains.kotlin", module = "kotlin-reflect")
    }
    runtimeOnly("org.graalvm.polyglot:js-community:25.0.2")
    runtimeOnly("org.yaml:snakeyaml")
    testImplementation("io.micronaut:micronaut-http-client")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}



application {
    mainClass = "dev.jotxee.ApplicationKt"
}

java {
    sourceCompatibility = JavaVersion.toVersion("25")
    targetCompatibility = JavaVersion.toVersion("25")
    toolchain {
        vendor = JvmVendorSpec.GRAAL_VM
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    jvmToolchain(25)
}

graalvmNative.toolchainDetection = false

graalvmNative {
    binaries {
        all {
            buildArgs.add("-H:-SharedArenaSupport")
            buildArgs.add("-H:IncludeResources=io/micronaut/views/react/.*")
            buildArgs.add("-H:IncludeResources=views/.*")

        }
    }
}

tasks {
    jib {
        to {
            image = "gcr.io/jotxee/micronaut-react-ssr"
        }
    }
}

// region JavaScript compilation
node {
    download = true
    version = "21.7.2"
    nodeProjectDir = layout.projectDirectory.dir("src/main/js")
}

val builtJSDir = layout.buildDirectory.dir("js")

val buildClientJS = tasks.register<NpxTask>("buildClientJS") {
    dependsOn("npmInstall")
    command = "webpack"
    args = listOf("--mode", "production", "--config", "webpack.client.js")
    inputs.dir(fileTree("src/main/js/").exclude(".cache"))

    val outPath = builtJSDir.get().file("views/static/client.js")
    environment = mapOf("BUILD_DIR" to outPath.asFile.absoluteFile.parent)
    outputs.file(outPath)
}

val buildServerJS = tasks.register<NpxTask>("buildServerJS") {
    dependsOn("npmInstall")
    command = "webpack"
    args = listOf("--mode", "production", "--config", "webpack.server.js")
    inputs.dir(fileTree("src/main/js/").exclude(".cache"))

    val outPath = builtJSDir.get().file("views/ssr-components.mjs")
    environment = mapOf("BUILD_DIR" to outPath.asFile.absoluteFile.parent)
    outputs.file(outPath)
}

val buildJS = tasks.register("buildJS") {
    dependsOn(buildClientJS, buildServerJS)
}

sourceSets {
    main {
        resources {
            srcDir(files(builtJSDir).builtBy(buildJS))
        }
    }
}

tasks.shadowJar {
    mergeServiceFiles()
    dependencies {
        exclude(dependency("org.graalvm.polyglot:js-community"))
    }
}
// endregion


micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("dev.jotxee.*")
    }
    aot {
        // Please review carefully the optimizations enabled below
        // Check https://micronaut-projects.github.io/micronaut-aot/latest/guide/ for more details
        optimizeServiceLoading = false
        convertYamlToJava = false
        precomputeOperations = true
        cacheEnvironment = true
        optimizeClassLoading = true
        deduceEnvironment = true
        optimizeNetty = true
        replaceLogbackXml = true
    }

}


tasks.named<io.micronaut.gradle.docker.NativeImageDockerfile>("dockerfileNative") {
    jdkVersion = "25"
}







