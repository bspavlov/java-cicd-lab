# Jenkins agent requirements

`Jenkinsfile` uses a label `java21-docker`. You must register an agent with that
label, or change the label in the Jenkinsfile to an existing agent you trust.

The agent needs:

- JDK 21+ capable of compiling `--release 21`
- Maven 3.9+
- Docker Engine/compatible runtime accessible to the agent process
- network access to Maven repositories and Docker Hub for first build
- Jenkins Pipeline and JUnit plugins; Git integration for SCM checkout

Testcontainers starts PostgreSQL through Docker during the `mvn verify` stage.
The Docker daemon must be accessible **from the agent where Maven runs**.

For personal study, you can run a Jenkins agent on your Ubuntu workstation.
For production, isolate build workloads and do **not** casually mount the host
Docker socket into arbitrary untrusted build containers: access to the Docker
socket typically implies powerful control of the host.

Jenkins setup overview:

1. Create a Jenkins Pipeline job using **Pipeline script from SCM**.
2. Select Git and point it to your GitHub repository.
3. Set Script Path to `Jenkinsfile`.
4. Configure Git credentials if the repository is private.
5. Ensure your `java21-docker` agent is online.
6. Run **Build Now**; inspect stage logs and test reports.
7. Optional: create a Multibranch Pipeline to automatically discover branches.

The Docker-image stage only runs on `main` in a Multibranch Pipeline (where
`BRANCH_NAME` is set). The pipeline does not publish to a registry.
