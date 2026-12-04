FROM gradle:8.7-jdk21 as builder
WORKDIR /build

# 🔥 더 세밀한 의존성 캐싱 (서브프로젝트별)
COPY build.gradle settings.gradle /build/
COPY common-core/build.gradle /build/common-core/
COPY common-logstash/build.gradle /build/common-logstash/
COPY server-bus/build.gradle /build/server-bus/
RUN gradle :server-bus:dependencies --no-daemon

# 🎯 필요한 소스만 복사 (전체 대신)
COPY common-core/ /build/common-core/
COPY common-logstash/ /build/common-logstash/
COPY server-bus/ /build/server-bus/

# 빌드 (기존과 동일)
RUN set -eu; \
    gradle :server-bus:clean :server-bus:build --no-daemon --parallel; \
    artifact="$(find /build/server-bus/build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -print)"; \
    test -f "$artifact"; \
    cp "$artifact" /build/server-bus.jar

FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

RUN apt-get update

RUN apt-get install -y curl

COPY --from=builder /build/server-bus.jar ./app.jar
ENV USE_PROFILE dev

ENTRYPOINT ["java", "-Dspring.profiles.active=${USE_PROFILE}", "-jar", "/app/app.jar"]
