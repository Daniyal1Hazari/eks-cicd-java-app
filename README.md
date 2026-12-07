# AWS EKS Java Application – Source Code & CI/CD

A Java Spring Boot homepage application built and delivered through an automated CI/CD pipeline using **GitHub Actions, Docker, Amazon ECR, AWS IAM OIDC, and Argo CD GitOps integration**.

This repository contains the Java application source code, Maven build configuration, Dockerfile, GitHub Actions workflow, AWS OIDC and ECR reference policies, and application CI/CD documentation.

The application image is automatically built and published to private Amazon ECR. After publishing, GitHub Actions updates the image tag in the separate GitOps repository, allowing Argo CD to synchronize the desired application version with Amazon EKS.

## Project Architecture

```text
Developer
    |
    | Push code / Create Pull Request
    v
GitHub Application Repository
    |
    v
GitHub Actions CI/CD Workflow
    |
    v
Source Code Validation
    |
    v
Java 21 Build & Test
    |
    v
   Event Type
    |
    +-----------------------------+
    |                             |
    v                             v
Pull Request                  Push to main
    |                             |
    v                             v
CI Validation Complete       GitHub OIDC Authentication
                                  |
                                  v
                              AWS IAM Role
                                  |
                                  v
                              Amazon ECR
                                  |
                                  v
                           Docker Image Build
                                  |
                                  v
                           Publish Docker Image
                                  |
                                  v
                        Update GitOps Repository
                                  |
                                  v
                         Argo CD Synchronization
                                  |
                                  v
                             Amazon EKS
```

The separate GitOps repository manages Kubernetes manifests, Argo CD configuration, and application deployment on Amazon EKS.

## Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Application Framework | Spring Boot |
| Build Tool | Apache Maven |
| Containerization | Docker |
| CI/CD Automation | GitHub Actions |
| Container Registry | Amazon ECR |
| AWS Authentication | GitHub Actions OIDC |
| Temporary Credentials | AWS Security Token Service |
| Cloud Provider | Amazon Web Services |
| Version Control | Git and GitHub |
| GitOps Deployment | Argo CD |

## Application Overview

The application is a simple Java Spring Boot homepage.

It demonstrates:

- Java application development.
- Maven-based build and testing.
- Docker image creation.
- Automated CI/CD using GitHub Actions.
- Secure AWS authentication through OIDC.
- Publishing container images to private Amazon ECR.
- Automated integration with a separate GitOps repository.

## Repository Structure

```text
eks-cicd-java-app/
|
+-- .github/
|   +-- workflows/
|       +-- ci.yml
|
+-- .mvn/
|   +-- wrapper/
|       +-- maven-wrapper.properties
|
+-- src/
|   +-- main/
|   |   +-- java/
|   |   |   +-- com/
|   |   |       +-- daniyal/
|   |   |           +-- eksapp/
|   |   |               +-- EksCicdJavaAppApplication.java
|   |   |
|   |   +-- resources/
|   |       +-- application.properties
|   |       +-- static/
|   |           +-- index.html
|   |
|   +-- test/
|       +-- java/
|           +-- com/
|               +-- daniyal/
|                   +-- eksapp/
|                       +-- EksCicdJavaAppApplicationTests.java
|
+-- docs/
|   +-- architecture/
|   |   +-- application-ci-cd-architecture.md
|   |
|   +-- ci-cd/
|   |   +-- github-actions-workflow.md
|   |   +-- pipeline-explanation.md
|   |
|   +-- aws-iam/
|   |   +-- github-actions-oidc-trust-policy.json
|   |   +-- github-actions-ecr-permissions-policy.json
|   |
|   +-- screenshots/
|   |   +-- README.md
|   |
|   +-- EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx
|
+-- .dockerignore
+-- .gitignore
+-- Dockerfile
+-- mvnw
+-- mvnw.cmd
+-- pom.xml
+-- README.md
```

## Application Build

The project uses the Maven Wrapper to build and test the Java application.

### Prerequisites

- Java Development Kit 21
- Git
- Docker (for container image operations)

### Clone the repository

```bash
git clone https://github.com/Daniyal1Hazari/eks-cicd-java-app.git

cd eks-cicd-java-app
```

### Build the application

Linux:

```bash
chmod +x mvnw
./mvnw clean package
```

Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

### Run tests

Linux:

```bash
./mvnw test
```

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

### Run the Spring Boot application locally

```bash
./mvnw spring-boot:run
```

Application endpoint:

```text
http://localhost:8080
```

## Docker Image

The root-level Dockerfile uses a multi-stage build:

1. Builds the Java application using Maven and Java 21.
2. Packages the application into a JAR.
3. Copies the packaged JAR into a Java 21 runtime image.
4. Exposes application port 8080.

The Docker build performs its own Maven packaging step. The GitHub Actions workflow separately runs the Maven verification lifecycle before starting the Docker and ECR job.

### Build the Docker image

```bash
docker build -t eks-cicd-java-app:local .
```

### Run the container

```bash
docker run --rm -p 8080:8080 eks-cicd-java-app:local
```

Open:

```text
http://localhost:8080
```

## GitHub Actions CI/CD Pipeline

The workflow is maintained at:

```text
.github/workflows/ci.yml
```

It is triggered by:

- Push events targeting the `main` branch.
- Pull requests targeting the `main` branch.

The workflow contains four jobs.

### 1. Source Code Validation

Job ID: `source-validation`

- Checks out the application repository.
- Verifies required project files.
- Validates the homepage and workflow file.
- Stops the pipeline if required files are missing.

### 2. Java Build and Test

Job ID: `java-build-test`

- Runs after successful source validation.
- Configures Java 21 using Eclipse Temurin.
- Uses Maven dependency caching.
- Executes:

```bash
./mvnw -B clean verify
```

- Compiles, tests and verifies the application.

### 3. Docker Build and Amazon ECR Push

Job ID: `docker-ecr`

This job runs only for push events after the Java build and test job succeeds.

- Checks out the application source.
- Authenticates to AWS using GitHub OIDC.
- Assumes the configured AWS IAM role.
- Logs in to Amazon ECR.
- Builds the Docker image.
- Tags the image using the Git commit SHA.
- Pushes the image to the private ECR repository.

### 4. GitOps Manifest Update

Job ID: `gitops-update`

- Checks out the separate GitOps repository.
- Uses the `GITOPS_TOKEN` GitHub Actions secret for repository access.
- Updates the image tag in `kubernetes/kustomization.yaml`.
- Commits and pushes the updated manifest.
- Makes the new desired image version available to Argo CD.

## AWS Configuration

The application CI/CD pipeline uses the following AWS resources.

| Configuration | Value |
|---|---|
| AWS Account ID | `769455123537` |
| AWS Region | `ap-south-1` |
| ECR Repository | `eks-cicd-java-app` |
| IAM Role | `GitHubActions-EKS-ECR-Role` |
| OIDC Provider | `token.actions.githubusercontent.com` |

### Amazon ECR Repository

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app
```

### Docker Image Tagging

The workflow uses the Git commit SHA as the image tag:

```text
${{ github.sha }}
```

This provides traceability between the application source revision and its corresponding container image.

## Secure AWS Authentication Using GitHub OIDC

GitHub Actions uses OpenID Connect (OIDC) to authenticate with AWS.

The workflow assumes:

```text
GitHubActions-EKS-ECR-Role
```

AWS Security Token Service provides temporary credentials after validating the GitHub identity token against the IAM role trust policy.

Security benefits:

- No long-lived AWS access keys are required in GitHub repository secrets.
- IAM trust conditions restrict which repository and branch can assume the role.
- ECR publishing permissions can be scoped to the application repository.
- Temporary credentials reduce reliance on static credentials.

### IAM Reference Policies

The reference policies are maintained in:

```text
docs/aws-iam/
```

Files:

- `github-actions-oidc-trust-policy.json`
- `github-actions-ecr-permissions-policy.json`

These files document the intended OIDC trust relationship and ECR publishing permissions. They are reference configurations and should be compared with the actual AWS IAM policies before being treated as exact live policy exports.

## GitOps Integration

After successfully publishing a new Docker image, GitHub Actions updates the separate GitOps repository.

**GitOps Repository:**

[eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops)

The application repository is responsible for:

- Java application source code.
- Maven build and test configuration.
- Docker image creation.
- GitHub Actions CI/CD automation.
- AWS OIDC authentication.
- Amazon ECR image publishing.
- Automated GitOps repository image-tag updates.

The GitOps repository is responsible for:

- Kubernetes Deployment, Service and Ingress manifests.
- Kustomize configuration.
- Argo CD application configuration.
- Kubernetes deployment management.
- Automated synchronization with Amazon EKS.

Argo CD monitors the GitOps repository and reconciles the desired deployment configuration with the Kubernetes cluster.

## Workflow Execution Conditions

| Workflow stage | Push to `main` | Pull request to `main` |
|---|---|---|
| Source validation | Yes | Yes |
| Java build and test | Yes | Yes |
| Docker build and ECR push | Yes | No |
| GitOps manifest update | Yes | No |
| Deployment synchronization from this workflow | After GitOps update | No |

## End-to-End Delivery Flow

```text
Developer Push to main
        |
        v
GitHub Actions Trigger
        |
        v
Source Code Validation
        |
        v
Java Build and Test
        |
        v
Docker Image Build
        |
        v
GitHub OIDC Authentication
        |
        v
Amazon ECR Image Push
        |
        v
GitOps Repository Image Update
        |
        v
Argo CD Synchronization
        |
        v
Amazon EKS Deployment
```

Pull requests targeting `main` run source validation and Java build/test only. They do not publish an image or update the GitOps repository.

## Documentation

| Document | Description |
|---|---|
| [Application CI/CD Architecture](docs/architecture/application-ci-cd-architecture.md) | Application and CI/CD architecture |
| [GitHub Actions Workflow](docs/ci-cd/github-actions-workflow.md) | Actual workflow design and job responsibilities |
| [Pipeline Explanation](docs/ci-cd/pipeline-explanation.md) | CI/CD stages and execution flow |
| [OIDC Trust Policy](docs/aws-iam/github-actions-oidc-trust-policy.json) | GitHub-to-AWS trust policy reference |
| [ECR Permissions Policy](docs/aws-iam/github-actions-ecr-permissions-policy.json) | ECR image publishing permissions reference |
| [Screenshot Evidence Guide](docs/screenshots/README.md) | Application CI/CD evidence guide |

### Complete Project Documentation

[Open the complete AWS EKS Java CI/CD and GitOps documentation](docs/EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx)

For Kubernetes deployment configuration, EKS infrastructure, Argo CD setup and deployment verification, refer to the separate GitOps repository.

## Project Outcome

This project demonstrates an automated application delivery pipeline:

**Developer Push → GitHub Actions → Maven Build and Test → Docker Build → Amazon ECR → GitOps Repository Update → Argo CD → Amazon EKS**

The application CI/CD pipeline automates source validation, Java build and testing, container image publishing, and GitOps repository updates.

The complete deployment implementation is maintained separately in the GitOps repository.

---

## Author

**Daniyal Hazari**

- GitHub: [Daniyal1Hazari](https://github.com/Daniyal1Hazari)
- LinkedIn: [Daniyal Hazari](https://www.linkedin.com/in/daniyal-hazari-634433360/)

*Hands-on Java, AWS, Docker, CI/CD, and GitOps portfolio project.*
