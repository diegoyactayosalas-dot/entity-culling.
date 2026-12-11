name: Compilar mod

on:
  push:
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: 9.2.1
      - name: Compilar
        run: gradle build
      - uses: actions/upload-artifact@v4
        with:
          name: entity-culling-mod
          path: build/libs/entity-culling-1.0.0.jar
