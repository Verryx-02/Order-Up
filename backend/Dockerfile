# Builds the Docker image of the backend.
# From the root of the project: docker build backend

# Step 1: compile the program. Nothing of this step ends up in the final image,
# except the files that step 2 copies.
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /build
COPY . .
# --mount keeps the downloaded libraries for the next build. The id keeps them apart
# from those of the web app, because the two images are built at the same time.
# The tests are skipped here because the pipeline runs them on every pull request.
RUN --mount=type=cache,id=maven-backend,target=/root/.m2 ./mvnw --batch-mode package -DskipTests

# Step 2: the final image, with only Java and the program.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /build/target/backend-*.jar app.jar
# Run as a user without special rights instead of as the administrator.
USER nobody
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
