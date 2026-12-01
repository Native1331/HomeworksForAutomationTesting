import org.gradle.internal.impldep.org.junit.experimental.categories.Categories.CategoryFilter.include

plugins {
    id("java")
    id("io.qameta.allure") version "2.12.0"
    kotlin("jvm") version "2.0.21"
}

kotlin {
    jvmToolchain(21)
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val testProps = listOf(
    "browser_name", "browser_size", "admin_login", "admin_password",
    "start_product_name", "start_product_price", "baseUrl"
)

tasks.withType<Test>().configureEach {
    testProps.forEach { key ->
        System.getProperty(key)?.let { systemProperty(key, it) }
    }
    finalizedBy("allureReport")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Test>("pageObjectTests") {
    useJUnitPlatform { includeTags("PageTests") }
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    maxParallelForks = 1
}

tasks.register<Test>("restAssuredTests") {
    useJUnitPlatform { includeTags("OldHomeWork.RestAssuredTests") }
}

tasks.register<Test>("assertJTest") {
    useJUnitPlatform { includeTags("AssertJTest") }
}

tasks.register<Test>("mainPageTest") {
    useJUnitPlatform { includeTags("MainPageTests") }
}

tasks.register<Test>("statusCodeTest") {
    useJUnitPlatform { includeTags("StatusCodeTest") }
}

tasks.register<Test>("seleniumTests") {
    useJUnitPlatform { includeTags("SeleniumTests") }
}
tasks.register<Test>(name="restAssuredWithBuilderTests"){
    useJUnitPlatform{ includeTags("RestAssuredWithBuilderTests") }
}


tasks.register<Test>("selenideTests") {
    useJUnitPlatform { includeTags("SelenideTests") }
}

tasks.register<Test>("drAndDrTests") {
    useJUnitPlatform { includeTags("DrAndDrTests") }
}

tasks.register<Test>("selenideWithPropertiesTests") {
    useJUnitPlatform { includeTags("SelenideWithPropertiesTests") }
}

tasks.register<Test>("smokeUITest") {
    useJUnitPlatform {
        includeTags("Smoke")
    }
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    include("PageObject/API/**")
    systemProperty("selenide.headless", "true")
}

tasks.register<Test>("smokeApiTest") {
    useJUnitPlatform {
        includeTags("Smoke")
    }
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    include("PageObject/API/**")
}

tasks.register("smoke") {
    group = "verification"
    description = "Smoke-прогон API- и UI-автотестов"
    dependsOn(tasks.named("smokeApiTest"), tasks.named("smokeUITest"))
    finalizedBy(tasks.named("allureReport"))
}

dependencies {
    // JUnit
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.junit.jupiter:junit-jupiter:5.13.4")
    runtimeOnly("org.junit.platform:junit-platform-launcher")

    // Allure — все артефакты одной версии
    testImplementation("io.qameta.allure:allure-selenide:2.29.1")
    testImplementation("io.qameta.allure:allure-junit5:2.29.1")
    testImplementation("io.qameta.allure:allure-rest-assured:2.29.1")
    implementation("io.qameta.allure:allure-selenide:2.29.1")
    implementation("io.qameta.allure:allure-junit5:2.29.1")
    implementation("io.qameta.allure:allure-rest-assured:2.29.1")

    // Ассерты и API-тесты
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("io.rest-assured:rest-assured:5.5.6")
    implementation("org.assertj:assertj-core:3.27.7")
    implementation("io.rest-assured:rest-assured:5.5.6")

    // Selenium / Selenide — по одной версии
    testImplementation("org.seleniumhq.selenium:selenium-java:4.51.0")
    testImplementation("org.seleniumhq.selenium:selenium-devtools-v155:4.51.0")
    testImplementation("com.codeborne:selenide:7.19.0")
    implementation("org.seleniumhq.selenium:selenium-java:4.51.0")
    implementation("org.seleniumhq.selenium:selenium-devtools-v155:4.51.0")
    implementation("com.codeborne:selenide:7.19.0")

    // Утилиты
    testImplementation("net.datafaker:datafaker:2.2.2")
    testImplementation("com.fasterxml.jackson.core:jackson-core:2.22.1")
    implementation("com.codeborne:selenide:7.5.1")
    implementation("org.assertj:assertj-core:3.26.0")
    implementation("io.qameta.allure:allure-selenide:2.29.0")
    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")
    testCompileOnly("org.projectlombok:lombok:1.18.46")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.46")
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    // Логирование и конфиги
    implementation("org.slf4j:slf4j-api:2.0.17")
    runtimeOnly("ch.qos.logback:logback-classic:1.4.14")

    implementation(kotlin("stdlib-jdk8"))
}

allure {
    autoconfigure = true
    aspectjweaver = true
    version = "2.35.0"
    tasks.named("allureReport") {
        doFirst {
            delete(layout.buildDirectory.dir("reports/allure-report/allureReport"))
        }
    }

}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
