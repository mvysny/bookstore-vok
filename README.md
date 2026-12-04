[![Powered By Vaadin on Kotlin](http://vaadinonkotlin.eu/iconography/vok_badge.svg)](http://vaadinonkotlin.eu)
[![Gitter](https://badges.gitter.im/Join%20Chat.svg)](https://gitter.im/vaadin-flow/Lobby#?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge)

# Bookstore App Starter for Vaadin

This is a [Vaadin-on-Kotlin](http://vaadinonkotlin.eu) example application,
used to demonstrate features of the Vaadin Flow Java framework.
A full-stack app: uses the H2 database instead of a dummy service. Requires Java 21+.

The easiest way of using it is simply to git-clone this repository:

```bash
git clone https://github.com/mvysny/bookstore-vok
cd bookstore-vok
./gradlew clean run
```

The Bookstore Example will be running on http://localhost:8080

## Live Demo

[Live Demo](https://bookstore-vok.v-herd.app/).

## Prerequisites

The project can be imported into the IDE of your choice, with Java 21 installed, as a Gradle/Kotlin project.

# Documentation

Please see the [Vaadin Boot](https://github.com/mvysny/vaadin-boot#preparing-environment) documentation
on how you run, develop and package this Vaadin-Boot-based app.

## Hosting on v-herd.app

The app is ready to be hosted on [v-herd.app](https://mvysny.github.io/shepherd-traefik/user/),
which builds it with the Heroku Gradle buildpack (it ignores the `Dockerfile`):

* the buildpack runs `./gradlew stage`, which builds the app in production mode into `build/install/bookstore-vok/`;
* [Procfile](Procfile) starts it on `$PORT` with a 128 MB heap;
* [system.properties](system.properties) pins Java 21.

Give the project 320 MB of memory. On v-herd's single CPU the JVM takes about 140 MB besides
the heap, so the `-Xmx` in the `Procfile` must stay about 190 MB below the project's memory:
past that, the kernel kills the app without a log line.

## Links

The project uses the following libraries:

* Based on the [Vaadin-on-Kotlin](http://vaadinonkotlin.eu) framework, with [ktorm](https://www.ktorm.org/) and [ktorm-vaadin](https://github.com/mvysny/ktorm-vaadin) for the database.
* [Karibu-Testing](https://github.com/mvysny/karibu-testing) for testing
* [vaadin-simple-security](https://github.com/mvysny/vaadin-simple-security) for enforcing user security
* [Vaadin](https://vaadin.com/docs) for the UI
