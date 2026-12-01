FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY src ./src
COPY web ./web
COPY accidents.txt contacts.txt ./

RUN mkdir -p out && javac -d out src/*.java

EXPOSE 8080

CMD ["java", "-cp", "out", "ApiServer"]