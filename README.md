# Java CI/CD interview lab: Task API

A deliberately small Spring Boot 4.1.3 / Maven / Java 21 app for studying
Jenkins, GitHub Actions, Git, SonarQube, Liquibase, Docker, Testcontainers,
and Helm. Java 25 also works as the JDK when compiling this Java 21 project.

## Application

- `GET /tasks`: list tasks
- `POST /tasks`: create a task, JSON `{"title":"Learn Jenkins"}`
- `PATCH /tasks/{id}/complete`: mark an existing task as completed
- `GET /actuator/health`: health endpoint
- PostgreSQL database schema created by a Liquibase formatted SQL changelog
- `TaskServiceTest`: unit tests (no Docker required)
- `TaskRepositoryIT`: integration test against PostgreSQL via Testcontainers

## Prerequisites

- JDK 21 or newer
- Maven 3.9+
- Docker Engine with working `docker compose` and permission to use Docker
- Git

## Exercise 1: run locally

From the project directory:

```bash
java -version
mvn -version
docker version
docker compose up -d db
mvn -B -ntp clean test        # fast unit tests; no Docker container started by tests
mvn -B -ntp verify           # unit + Testcontainers integration test + runnable JAR
mvn spring-boot:run          # leaves the app running on port 8080
```

In a separate terminal:

```bash
curl -s http://localhost:8080/actuator/health
curl -s http://localhost:8080/tasks
curl -i -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn Jenkins and GitHub Actions"}'
curl -s http://localhost:8080/tasks
curl -s -X PATCH http://localhost:8080/tasks/1/complete
```

Inspect results:

```bash
ls target/surefire-reports/
ls target/failsafe-reports/
ls target/site/jacoco/
ls target/task-api-0.1.0.jar
```

The PostgreSQL Docker Compose service is for local development. The
Testcontainers integration test starts its **own** temporary PostgreSQL
container and does not use this Compose database.

Stop the app with Ctrl+C and stop the database using `docker compose down`.
Avoid `down -v` unless you intentionally want to erase the local database.

To run the packaged app:

```bash
java -jar target/task-api-0.1.0.jar
```

To run the Dockerized app, first create the JAR with `mvn package` or
`mvn verify`, then:

```bash
docker compose up --build -d
curl -s http://localhost:8080/actuator/health
```

## Exercise 2: Git + GitHub Actions

```bash
git init
git add .
git commit -m 'Initial Task API with CI pipeline'
git branch -M main
# Create a NEW empty repository on GitHub (no generated README)
git remote add origin https://github.com/YOUR_USER/java-cicd-lab.git
git push -u origin main
```

The `.github/workflows/ci.yml` workflow runs on pushes, pull requests, and
manual invocation. Review the **Actions** tab after pushing. It sets up a JDK,
caches dependencies, runs tests, and archives reports/JARs.

Try a feature branch, make a small change, open a PR, and deliberately break a
unit test to learn about failed workflow runs and branch protection.

## Exercise 3: Jenkins

Read `Jenkinsfile` and `docs/jenkins-agent.md`. Jenkins runs the same Maven
lifecycle on an explicitly configured Linux agent. Observe the difference
between Jenkins `stages` and GitHub Actions `jobs`/`steps`.

## Exercise 4: quality and security

- Examine `target/site/jacoco/jacoco.xml` after `mvn verify`.
- Try the optional manual `.github/workflows/sonar.yml` after configuring your
  own SonarQube instance and secrets; see `docs/sonar-and-helm.md`.
- Study why credentials are stored outside source control and why PR workflows
  must not receive production deployment credentials.

## Exercise 5: Docker publishing

- `docker build -t task-api:0.1.0 .`
- `docker run --rm ...` requires DB connection; easiest is `docker compose up`.
- The manual `publish-image.yml` workflow pushes an image to GitHub Container
  Registry (GHCR). Check repository/package permissions and registry visibility.

## Exercise 6: Helm / Kubernetes

- `helm lint helm/task-api`
- `helm template task-api helm/task-api`
- Study `values.yaml` and the Deployment/Service templates.
- Set up a local Kubernetes cluster and database before deploying; see
  `docs/sonar-and-helm.md`.

More guided tasks: `docs/exercises.md`.

## Discussion points for interview

1. What is the difference between Maven `test`, `package`, and `verify`?
2. Why should integration tests execute with a real PostgreSQL database?
3. What differs between Jenkins agents and GitHub runners?
4. Why does caching `.m2` differ from uploading the JAR artifact?
5. How does a failed Quality Gate block deployment?
6. Why should a Docker image be built once and promoted by immutable digest?
7. How do you handle environment secrets without putting them into Git?

## Limitations

This lab is not a production-ready deployment. In particular, its Compose DB
credentials are intentionally trivial for LOCAL USE ONLY. Jenkins and Helm
require extra infrastructure, and the optional SonarQube workflow requires a
configured server. See the accompanying docs before enabling publishing.
