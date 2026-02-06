# ビルドステージ
FROM gradle:8.5-jdk17 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle jar --no-daemon

# 実行ステージ
# 修正前
# FROM openjdk:17-slim

# 修正後 (軽量な Alpine 版または Ubuntu ベースの slim 版)
FROM eclipse-temurin:17-jre-alpine
# または
# FROM eclipse-temurin:17-jdk

WORKDIR /app
COPY --from=build /home/gradle/src/build/libs/*.jar pdf-app.jar
# ホスト側のPDFフォルダをマウントする場所
VOLUME /pdfs
ENTRYPOINT ["java", "-jar", "pdf-app.jar", "/pdfs"]

