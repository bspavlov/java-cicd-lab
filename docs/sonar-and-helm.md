# Optional next exercises: SonarQube and Helm

## SonarQube

- Set up a reachable SonarQube instance and create a project with key
  `java-cicd-lab`, or adjust the key in `sonar.yml`.
- Add `SONAR_HOST_URL` and `SONAR_TOKEN` as GitHub repository secrets.
- Run the manual `SonarQube analysis (optional)` workflow.
- Inspect the JaCoCo XML report `target/site/jacoco/jacoco.xml` and the Sonar
  Quality Gate. The workflow fails when the gate fails because
  `sonar.qualitygate.wait=true` is set.
- For a real private deployment, consider network reachability. A public
  GitHub-hosted runner cannot reach an internal-only SonarQube server unless
  your networking supports it. A trusted self-hosted runner is an option.

## Helm

A minimal chart is under `helm/task-api`. It deploys **only the application**.
A reachable PostgreSQL service and a Kubernetes Secret are prerequisites.

Lint/render without a Kubernetes cluster:

```bash
helm lint helm/task-api
helm template task-api helm/task-api \
  --set image.repository=task-api --set image.tag=0.1.0
```

In a local cluster, create a secret in the target namespace and ensure the
PostgreSQL hostname configured in `values.yaml` resolves to the actual database
Service. **Do not commit real passwords to Git.** Example for local-only lab:

```bash
kubectl create secret generic task-api-db --from-literal=password=tasks
helm upgrade --install task-api helm/task-api \
  --set image.repository=task-api \
  --set image.tag=0.1.0
```

The image must be available to the cluster (load it into kind/minikube or pull
it from an image registry). The `task-api` release does not install PostgreSQL.

For production, add protected environments, least-privilege Kubernetes auth,
rollback strategy, resource requests, and secure secret delivery.
