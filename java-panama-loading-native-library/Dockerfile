FROM eclipse-temurin:25-jdk-jammy
ENV PROJECT_NAME="java-panama-loading-native-library"

RUN apt-get update && apt-get install -y \
     curl xz-utils


RUN curl -L "https://ziglang.org/download/0.13.0/zig-linux-$(uname -m)-0.13.0.tar.xz" | tar -xJ -C /usr/local/bin --strip-components=1

RUN mkdir /app
WORKDIR /app

COPY . .

RUN mkdir -p lib/dist
RUN zig cc -target x86_64-linux-gnu -shared -o lib/dist/hello_panama.so lib/hello_panama.c

RUN chmod a+x ./gradlew 
RUN ./gradlew clean build
RUN ./gradlew installDist
ENTRYPOINT ["/app/run.sh"]
