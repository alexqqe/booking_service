plugins {
	java
	id("org.springframework.boot") version "3.4.5"
	id("io.spring.dependency-management") version "1.1.7"
	id("com.google.protobuf") version "0.9.4"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	compileOnly("org.projectlombok:lombok")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	implementation("jakarta.validation:jakarta.validation-api:3.0.2")
	implementation("org.hibernate.validator:hibernate-validator:8.0.1.Final")
	implementation("com.google.protobuf:protobuf-java:4.28.2")
	implementation("io.grpc:grpc-netty-shaded:1.51.0")
	implementation("io.grpc:grpc-protobuf:1.51.0")
	implementation("io.grpc:grpc-stub:1.51.0")
	compileOnly("org.apache.tomcat:annotations-api:6.0.53")
	implementation("org.postgresql:postgresql")
	implementation ( "org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0") // http://localhost:8080/swagger-ui.html
}

protobuf {
	protoc {
		artifact = "com.google.protobuf:protoc:3.23.0"
	}
	plugins {
		create("grpc") {
			artifact = "io.grpc:protoc-gen-grpc-java:1.51.0"
		}
	}
	generateProtoTasks {
		ofSourceSet("main").forEach { task ->
			task.plugins {
				create("grpc") {
				}
			}
		}
	}
}

//sourceSets{
//	main{
//		proto{
//			srcDir("src/main/proto")
////			srcDir("../auth/api")
//		}
//	}
//}

tasks.withType<Test> {
	useJUnitPlatform()
}