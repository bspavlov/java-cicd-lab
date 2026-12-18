# Step-by-step interview exercises

Work in order and make a Git commit after each exercise.

## A — Maven and unit/integration tests

1. Run `mvn clean test` and identify the Surefire reports.
2. Run `mvn clean verify` with Docker running. Identify the Failsafe reports.
3. Explain why `TaskRepositoryIT` requires Testcontainers but `TaskServiceTest` does not.
4. Change the validation rule from 200 to 100 characters and adapt the test.
5. Break an assertion deliberately; explain which Maven goal fails. Revert.

## B — GitHub Actions

1. Push `main` and observe `.github/workflows/ci.yml` in the Actions tab.
2. Compare the checkout, JDK setup, Maven cache, and artifact upload steps.
3. Commit a `feature/validation` branch and open a PR; verify PR builds.
4. Change the workflow to split `build` and `package` into separate jobs.
   Use `needs: build` and `upload-artifact` / `download-artifact` to transfer
   the built JAR, rather than expecting the jobs to share a filesystem.
5. Add a `workflow_dispatch` input and observe how to trigger manually.
6. Configure a required status check in branch protection (if allowed by your plan).

## C — Jenkins

1. Configure a Pipeline-from-SCM job using `Jenkinsfile`.
2. Run the pipeline, inspect each stage, JUnit report, and archived JAR.
3. Switch to a Multibranch Pipeline; compare behavior on `main` and a branch.
4. Add a small `parallel` block with two independent checks.
5. Configure a *dummy* Jenkins Secret Text credential and use it with
   `withCredentials` to pass an environment variable to a harmless script.
   Never print the secret. Never expose a real credential in a PR pipeline.
6. Cause a test failure and observe `post { always { junit ... } }`.

## D — SonarQube + JaCoCo

1. Inspect `target/site/jacoco/index.html` and the XML report.
2. Configure a SonarQube server/project and CI secrets.
3. Run optional `sonar.yml`. Cause a Quality Gate failure deliberately.
4. Explain the difference between Maven test success and Quality Gate success.

## E — Liquibase

1. Inspect `db.changelog-master.sql` and the PostgreSQL `DATABASECHANGELOG` table.
2. Add a new changeset that adds a nullable `description` column.
3. Restart the app and confirm the new changeset ran exactly once.
4. Explain why you shouldn't edit an already applied changeset.

## F — Docker and image registry

1. Run `mvn clean verify && docker build -t task-api:0.1.0 .`.
2. Run `docker compose up --build -d` and test the API.
3. Inspect image layers, base image, environment variables, and logs.
4. Run manual `publish-image.yml` and inspect the GHCR package.
5. Compare using a mutable tag with using an immutable image digest.

## G — Helm and Kubernetes

1. Run `helm lint helm/task-api` and `helm template task-api helm/task-api`.
2. Override image tag using `--set image.tag=0.1.1`.
3. Run `helm diff` only if you have the plugin and a local cluster.
4. Prepare a PostgreSQL service, a Kubernetes Secret, and an accessible image.
5. Run `helm upgrade --install`, then `kubectl rollout status`.
6. Change the image to a bad tag; examine failed rollouts and rollback.

In a real delivery pipeline, promote an already-built, immutable image instead
of rebuilding different images for staging and production. Keep live
credentials in protected secret stores, not source-controlled values files.
