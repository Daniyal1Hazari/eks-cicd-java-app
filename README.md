# AWS EKS Java Application – Source Code & CI/CD

A Spring Boot Java homepage application with an automated CI/CD pipeline using **Apache Maven, Docker, GitHub Actions, Amazon ECR, and GitHub OIDC authentication**.

This repository contains the application source code and the continuous integration and delivery workflow. Whenever application code is pushed to the configured GitHub branch, GitHub Actions validates the source, builds and tests the Java application, creates a Docker image, publishes it to private Amazon ECR, and updates the separate GitOps repository with the new image version.

The Kubernetes deployment and Argo CD GitOps configuration are maintained independently in the [eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops) repository.

---

## Project Overview

The purpose of this project is to automate the application build and container image delivery lifecycle.

The application repository is responsible for:

- Maintaining Spring Boot Java application source code.
- Managing dependencies and builds through Apache Maven.
- Packaging the application into a Docker image.
- Validating source code and running automated tests.
- Authenticating securely with AWS using GitHub Actions OIDC.
- Publishing versioned Docker images to Amazon ECR.
- Updating the GitOps repository with the newly published image reference.

## Application CI/CD Architecture

```text
              Developer
                  |
                  | Push application code
                  v
        GitHub Application Repository
             eks-cicd-java-app
                  |
                  v
           GitHub Actions
                  |
        +---------+----------+
        |         |          |
        v         v          v
     Source     Maven      Docker
   Validation  Build/Test   Build
                             |
                             v
                  GitHub OIDC Authentication
                             |
                             v
                     AWS IAM Role
                             |
                             v
                     Amazon ECR
                  Private Repository
                             |
                             v
                    Publish Image
                             |
                             v
                  Update GitOps Repository
                             |
                             v
                 eks-cicd-java-gitops
```

The GitOps repository takes responsibility for Kubernetes deployment and Argo CD synchronization.

## Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java |
| Application Framework | Spring Boot |
| Build Tool | Apache Maven |
| Containerization | Docker |
| Container Registry | Amazon ECR |
| CI/CD Automation | GitHub Actions |
| AWS Authentication | GitHub Actions OIDC |
| Temporary Credentials | AWS Security Token Service |
| Cloud Provider | Amazon Web Services |
| Version Control | Git and GitHub |

## Repository Structure

```text
eks-cicd-java-app/
│
├── .github/
│   └── workflows/
│       └── ci-cd.yml
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│
├── docs/
│   ├── architecture/
│   │   └── application-ci-cd-architecture.md
│   │
│   ├── ci-cd/
│   │   ├── github-actions-workflow.md
│   │   └── pipeline-explanation.md
│   │
│   ├── aws-iam/
│   │   ├── github-actions-oidc-trust-policy.json
│   │   └── github-actions-ecr-permissions-policy.json
│   │
│   ├── screenshots/
│   │   └── README.md
│   │
│   └── EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx
│
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .dockerignore
├── .gitignore
└── README.md
```

*The structure above describes the intended documented repository layout. Refer to the actual repository for the current committed files.*

## Application Build

The Java application is built using Apache Maven.

### Build the application

```bash
./mvnw clean package
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

### Run the configured tests

```bash
./mvnw test
```

### Run the application locally

Use the application's configured Spring Boot entry point and properties. The application is intended to provide a simple Java homepage.

## Docker Image

Docker is used to package the Java application and its runtime dependencies into a portable container image.

The Dockerfile is maintained in the repository root:

```text
Dockerfile
```

### Build the Docker image locally

```bash
docker build -t eks-cicd-java-app:local .
```

### Run the container locally

```bash
docker run --rm -p 8080:8080 eks-cicd-java-app:local
```

The local application endpoint is:

```text
http://localhost:8080
```

These commands assume the Dockerfile exposes the application on port 8080.

## GitHub Actions CI/CD Pipeline

The CI/CD workflow is maintained at:

```text
.github/workflows/ci-cd.yml
```

The workflow automates four main stages.

### 1. Source Validation

- Checks out the application repository.
- Validates the source and project structure.
- Prepares the application for the build stage.

### 2. Java Build and Test

- Builds the Spring Boot application using Maven.
- Executes the configured automated tests.
- Verifies successful application packaging.

### 3. Docker Build and Amazon ECR Push

- Builds the Docker image.
- Authenticates to AWS using GitHub Actions OIDC.
- Pushes the image to the private Amazon ECR repository.
- Tags the image using the source Git commit SHA.

### 4. GitOps Repository Update

- Updates the image reference in the separate GitOps repository.
- Commits the updated deployment configuration.
- Provides a new desired image version for Argo CD to reconcile.

## AWS Configuration

The project uses the following AWS configuration for image publishing.

| Configuration | Value |
|---|---|
| AWS Account ID | `769455123537` |
| AWS Region | `ap-south-1` |
| ECR Repository | `eks-cicd-java-app` |
| IAM Role | `GitHubActions-EKS-ECR-Role` |
| OIDC Provider | `token.actions.githubusercontent.com` |

### Amazon ECR Repository

The private ECR image repository is:

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app
```

### Image Versioning

The pipeline uses the Git commit SHA as the Docker image tag.

This provides:

- Traceability between source code and container images.
- Unique image versions for individual commits.
- Easier release identification.
- More reliable rollback references.

The recorded deployed image tag was:

```text
8e204c302e655ce7382fba23194ce2621ef9a9ea
```

## Secure AWS Authentication Using GitHub OIDC

GitHub Actions authenticates to AWS using OpenID Connect rather than storing long-lived AWS access keys.

The workflow assumes the IAM role:

```text
GitHubActions-EKS-ECR-Role
```

AWS STS provides temporary credentials after validating the GitHub OIDC identity token against the IAM role trust policy.

### Security Benefits

- No long-lived AWS access keys required in GitHub repository secrets.
- Trust policy can restrict access to the intended repository and branch.
- ECR publishing permissions can be limited to the application repository.
- Temporary credentials reduce the risk associated with static credentials.
- CI image publishing is separated from Kubernetes deployment reconciliation.

### IAM Documentation

Reference policy files are maintained in:

```text
docs/aws-iam/
├── github-actions-oidc-trust-policy.json
└── github-actions-ecr-permissions-policy.json
```

These files document the intended GitHub OIDC trust relationship and ECR image-publishing permissions. Compare them with the live AWS IAM policies before treating them as exact deployed policy exports.

## Connection to the GitOps Repository

After successfully publishing a new image to Amazon ECR, GitHub Actions updates the separate GitOps repository.

**GitOps repository:**

[eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops)

The GitOps repository is responsible for:

- Kubernetes Deployment configuration.
- Kubernetes Service and Ingress resources.
- Kustomize configuration.
- Argo CD application configuration.
- Automated synchronization with Amazon EKS.
- Deployment verification and operational documentation.

The application repository does not directly manage Kubernetes manifests. It publishes the image and updates the GitOps repository so that Argo CD can deploy the desired version.

## End-to-End Delivery Flow

```text
Developer Code Push
        |
        v
GitHub Actions Trigger
        |
        v
Source Validation
        |
        v
Maven Build and Test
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

## Documentation

### Application CI/CD Documentation

| Document | Description |
|---|---|
| [Application CI/CD Architecture](docs/architecture/application-ci-cd-architecture.md) | Application build and delivery architecture |
| [GitHub Actions Workflow](docs/ci-cd/github-actions-workflow.md) | Workflow configuration and stages |
| [Pipeline Explanation](docs/ci-cd/pipeline-explanation.md) | CI/CD process and job responsibilities |
| [OIDC Trust Policy](docs/aws-iam/github-actions-oidc-trust-policy.json) | GitHub-to-AWS trust relationship reference |
| [ECR Permissions Policy](docs/aws-iam/github-actions-ecr-permissions-policy.json) | ECR publishing permissions reference |
| [Screenshot Evidence Guide](docs/screenshots/README.md) | Project evidence and screenshot references |

### Complete Project Documentation

[Open the complete AWS EKS Java CI/CD and GitOps Word document](docs/EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx)

The consolidated document provides a project-level reference. The actual Kubernetes deployment implementation remains in the separate GitOps repository.

## Key DevOps Concepts Demonstrated

- Java application build automation.
- Maven dependency and build management.
- Docker image creation.
- GitHub Actions CI/CD pipelines.
- Secure AWS authentication using OIDC.
- AWS IAM trust and permission policies.
- Private Amazon ECR image publishing.
- Git commit-based image versioning.
- Cross-repository CI/CD automation.
- Separation of application source and deployment configuration.

## Project Outcome

The application CI/CD pipeline successfully demonstrates the automated process of validating, building, testing, containerizing, and publishing the Java application.

The recorded end-to-end deployment was completed through the separate GitOps repository and Argo CD, with the application running successfully on Amazon EKS.

For Kubernetes deployment architecture, infrastructure configuration, Argo CD synchronization, and live application verification, refer to:

**[eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops)**

---

## Author

**Daniyal Hazari**

- GitHub: [Daniyal1Hazari](https://github.com/Daniyal1Hazari)
- LinkedIn: [Daniyal Hazari](https://www.linkedin.com/in/daniyal-hazari-634433360/)

*Hands-on AWS, Java, Docker, CI/CD, and GitOps portfolio project.*
