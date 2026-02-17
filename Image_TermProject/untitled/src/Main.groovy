plugins {
  id 'java'
  id 'application'
}

group 'com.example'
version '1.0-SNAPSHOT'

repositories {
  mavenCentral()
}

dependencies {
  implementation 'org.openjfx:javafx-controls:20.0.1'
}

application {
  mainClassName = 'com.example.Main'
}
