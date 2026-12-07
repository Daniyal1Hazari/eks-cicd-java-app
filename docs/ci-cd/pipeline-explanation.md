# AWS EKS Java Application – CI/CD Pipeline Explanation

## 1. Introduction

This document explains the automated CI/CD pipeline implemented for the Spring Boot Java homepage application.

The project uses:

- **GitHub** for application source code management.
- **GitHub Actions** for continuous integration and image publishing.
- **Maven** for Java application build and testing.
- **Docker** for container image creation.
- **Amazon ECR** for private container image storage.
- **AWS IAM and GitHub OIDC** for secure AWS authentication.
- **GitOps repository** for Kubernetes deployment configuration.
- **Argo CD** for automated deployment synchronization to Amazon EKS.

The application source code and Kubernetes deployment configuration are maintained in separate repositories.

## 2. Repository Responsibilities

### 2.1 Application Source Repository

**Repository:** `eks-cicd-java-app`

**URL:**

https://github.com/Daniyal1Hazari/eks-cicd-java-app

Responsibilities:

- Maintain Spring Boot application source code.
- Maintain Maven configuration and dependencies.
- Execute application validation and testing.
- Maintain the Dockerfile.
- Configure GitHub Actions CI/CD workflow.
- Build and publish Docker images to Amazon ECR.
- Update the image reference in the GitOps repository.

### 2.2 GitOps Repository

**Repository:** `eks-cicd-java-gitops`

**URL:**

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

Responsibilities:

- Maintain Kubernetes deployment manifests.
- Maintain Kubernetes service and ingress configuration.
- Track the desired application image version.
- Provide the desired deployment state monitored by Argo CD.

The GitOps repository is the source of truth for the Kubernetes application configuration.

## 3. Continuous Integration (CI)

Continuous Integration validates application changes before they are published as container images.

The workflow is configured in:

`.github/workflows/ci.yml`

It supports:

- Push events targeting `main`.
- Pull requests targeting `main`.

### 3.1 Source Checkout

GitHub Actions checks out the application source repository using the GitHub Actions checkout action.

### 3.2 Source Validation

The `source-validation` job checks that the required project files exist.

The validation includes:

- `pom.xml`
- `Dockerfile`
- `mvnw`
- `src/main/resources/static/index.html`
- `.github/workflows/ci.yml`

This verifies the presence of essential project files before the build starts.

### 3.3 Java Build and Testing

The `java-build-test` job uses Eclipse Temurin Java 21.

Maven builds and verifies the application using:

```bash
chmod +x mvnw
./mvnw -B clean verify
```

The Maven verification lifecycle executes the configured build and test phases.

The Docker/ECR publishing job depends on successful completion of this job.

**Expected result:** The application builds successfully and the configured tests pass.

## 4. Continuous Delivery (CD)

The continuous delivery stage prepares the application image and updates the deployment configuration.

In this project, image publishing and the GitOps update are performed by separate GitHub Actions jobs.

### 4.1 Docker Image Creation

Docker packages the Spring Boot application into a container image.

The Dockerfile uses a multi-stage build:

- Maven and Java 21 are used in the build stage.
- Java 21 runtime is used in the final application image.

This separates the application build environment from the runtime image.

### 4.2 Image Versioning

The workflow uses the GitHub source commit SHA as the Docker image tag.

```yaml
IMAGE_TAG: ${{ github.sha }}
```

Example image tag:

```text
8e204c302e655ce7382fba23194ce2621ef9a9ea
```

Benefits:

- Identifies the source code revision.
- Provides image version traceability.
- Helps correlate deployed images with Git commits.
- Avoids relying exclusively on a mutable `latest` tag.

### 4.3 Amazon ECR Publishing

After successful Java build and testing, the workflow builds and pushes the Docker image to private Amazon ECR.

**AWS account:** `769455123537`

**AWS region:** `ap-south-1`

**ECR repository:** `eks-cicd-java-app`

**Registry URI:**

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com
```

**Complete image URI example:**

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app:8e204c302e655ce7382fba23194ce2621ef9a9ea
```

The image is stored privately in Amazon ECR and can be referenced by the Kubernetes deployment configuration.

## 5. Secure AWS Authentication Using OIDC

GitHub Actions authenticates with AWS using OpenID Connect.

**IAM role:**

`GitHubActions-EKS-ECR-Role`

**Role ARN:**

```text
arn:aws:iam::769455123537:role/GitHubActions-EKS-ECR-Role
```

**OIDC provider:**

`token.actions.githubusercontent.com`

**Audience:**

`sts.amazonaws.com`

The workflow uses the AWS credentials configuration action to assume the IAM role.

This provides temporary AWS credentials rather than requiring permanent AWS access keys to be stored in GitHub Actions.

The IAM trust policy restricts which GitHub repository and branch can assume the role.

## 6. GitOps Repository Update

After successfully publishing the Docker image, the `gitops-update` job updates the application image tag in the separate GitOps repository.

**GitOps repository:**

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

**GitOps authentication secret:**

`GITOPS_TOKEN`

**Updated manifest:**

`kubernetes/kustomization.yaml`

The workflow:

1. Checks out the GitOps repository.
2. Reads the new image tag from the source commit SHA.
3. Updates the `newTag` value in the Kustomize configuration.
4. Configures the GitHub Actions bot identity.
5. Commits the manifest change.
6. Pushes the change to the GitOps repository.

If the image tag is already up to date, the workflow avoids creating an unnecessary commit.

The updated GitOps repository now declares the desired application image version.

## 7. Argo CD and Kubernetes Deployment

Argo CD is responsible for the GitOps deployment stage.

It monitors the configured GitOps repository and detects changes to the desired Kubernetes configuration.

When GitHub Actions pushes a new image tag:

1. Argo CD detects the updated Git revision.
2. Argo CD compares the desired configuration with the current cluster state.
3. Its automated synchronization configuration applies the updated configuration.
4. Kubernetes performs the application deployment rollout.

The GitHub Actions workflow does not directly execute Kubernetes deployment commands or manually update the EKS cluster.

Argo CD handles deployment synchronization using the GitOps configuration.

Detailed Kubernetes manifests, Argo CD configuration, EKS architecture and deployment settings are documented in the separate GitOps repository.

## 8. End-to-End Pipeline Architecture

```mermaid
flowchart TD
    A[Developer] --> B[Application Source Repository]
    B --> C[GitHub Actions Workflow]

    C --> D[Source Validation]
    D --> E[Java Build and Test]

    E --> F{Push or Pull Request?}

    F -->|Pull Request| G[Validation Complete]
    F -->|Push to main| H[Docker Image Build]

    H --> I[AWS OIDC Authentication]
    I --> J[Amazon ECR]
    J --> K[GitOps Manifest Update]

    K --> L[GitOps Repository]
    L --> M[Argo CD]
    M --> N[Amazon EKS]
    N --> O[Application Deployment]
```

## 9. Workflow Execution Conditions

| Workflow stage | Push to `main` | Pull request to `main` |
|---|---|---|
| Source validation | Yes | Yes |
| Java build and test | Yes | Yes |
| Docker image build | Yes | No |
| Amazon ECR push | Yes | No |
| GitOps manifest update | Yes | No |
| Argo CD synchronization | After GitOps change | No new update from this workflow |

The Docker/ECR job is explicitly restricted to push events. The GitOps update job depends on successful Docker/ECR completion.

## 10. Project Verification Results

The completed project was verified through the following results.

### GitHub Actions

- Source validation completed.
- Java build and test completed.
- Docker image was built and published.
- GitOps image reference was updated.

### Amazon ECR

The application image was available in the private ECR repository.

### GitOps Repository

The application image tag was updated in:

`kubernetes/kustomization.yaml`

### Argo CD

The application reached:

- Sync status: `Synced`
- Health status: `Healthy`

Verified GitOps revision:

```text
c4bd4b0d9e991db32fc0edcbe498b12809780b87
```

### Amazon EKS

- Application deployment rollout succeeded.
- Two application replicas reached Running status.
- The replicas were scheduled across two private worker nodes.

### Application Endpoint

The application was accessible through the AWS Application Load Balancer.

- HTTP response: `200 OK`
- Visible homepage version: `Version 2.0`
- Repeated requests reached both application pods.

## 11. Benefits of the Implementation

- Automated source validation.
- Automated Java build and testing.
- Docker image creation through CI/CD.
- Private container image storage in Amazon ECR.
- Secure AWS authentication using GitHub OIDC.
- Commit-SHA-based image versioning.
- Automated GitOps manifest updates.
- Separation of application source and deployment configuration.
- Argo CD-based deployment synchronization.
- Reduced manual deployment operations.
- Improved traceability between source commits and deployed images.

## 12. Final Outcome

The project demonstrates an automated application delivery workflow using GitHub Actions, Docker, Amazon ECR, GitHub OIDC, Argo CD and Amazon EKS.

A developer pushes application code to the `main` branch.

GitHub Actions validates, builds and tests the Java application, publishes a Docker image to private Amazon ECR, and updates the image reference in the GitOps repository.

Argo CD detects the GitOps change and synchronizes the updated application configuration with Amazon EKS.

This establishes an automated source-to-deployment workflow while keeping application source code and Kubernetes deployment configuration in separate repositories.
