plugins {
    java
    application
}

group = "br.com.dgb"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass.set("br.com.dgb.Main")
}

dependencies {
    implementation("org.liquibase:liquibase-core:5.0.1")
    implementation("com.mysql:mysql-connector-j:9.6.0")
    implementation("org.projectlombok:lombok:1.18.42")

    annotationProcessor("org.projectlombok:lombok:1.18.42")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

tasks.run {
    standardInput = System.`in`
}