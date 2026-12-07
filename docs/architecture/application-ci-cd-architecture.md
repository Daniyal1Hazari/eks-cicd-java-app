# AWS EKS Java Application – CI/CD Architecture

## 1. Project Overview

This project demonstrates an automated CI/CD workflow for a Spring Boot Java homepage application.

The application source repository uses GitHub Actions to validate, build and test the Java application, create a Docker image, publish it to private Amazon ECR, and update the separate GitOps repository.

Argo CD monitors the GitOps repository and synchronizes the desired Kubernetes configuration with Amazon EKS.

This document focuses on the application source repository and its CI/CD responsibilities. Detailed Kubernetes and infrastructure architecture is maintained in the separate GitOps repository.

## 2. Repository Architecture

The project uses two separate GitHub repositories.

### 2.1 Application Source Repository

**Repository:** `eks-cicd-java-app`

**URL:**

https://github.com/Daniyal1Hazari/eks-cicd-java-app

Responsibilities:

- Maintain Spring Boot Java source code.
- Manage Maven dependencies and build configuration.
- Execute application validation and tests.
- Maintain the Dockerfile.
- Configure GitHub Actions workflows.
- Authenticate with AWS through GitHub OIDC.
- Build and publish Docker images to Amazon ECR.
- Update the image reference in the GitOps repository.

### 2.2 GitOps Repository

**Repository:** `eks-cicd-java-gitops`

**URL:**

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

Responsibilities:

- Maintain Kubernetes manifests.
- Manage Kustomize configuration.
- Maintain Argo CD application configuration.
- Define the desired Kubernetes deployment state.
- Track application image versions.

## 3. Application CI/CD Components

| Component | Technology | Responsibility |
|---|---|---|
| Source Code Management | GitHub | Stores application source code |
| CI/CD Automation | GitHub Actions | Automates source validation, build, tests and image publishing |
| Application Framework | Spring Boot | Provides the Java homepage application |
| Programming Language | Java 21 | Application runtime and development |
| Build Tool | Maven | Compiles, tests and packages the application |
| Containerization | Docker | Builds the application container image |
| Authentication | GitHub OIDC | Provides identity for AWS role assumption |
| Access Management | AWS IAM | Controls AWS permissions |
| Container Registry | Amazon ECR | Stores private Docker images |
| GitOps Configuration | GitHub | Stores desired Kubernetes configuration |
| Deployment Synchronization | Argo CD | Synchronizes GitOps changes to EKS |
| Container Orchestration | Amazon EKS | Runs the deployed Kubernetes application |

## 4. Application CI/CD Architecture

The following architecture represents the actual GitHub Actions job dependencies and execution conditions.

```mermaid
flowchart TD
    A[Developer] --> B[GitHub Application Repository]
    B --> C[GitHub Actions Workflow]

    C --> D[Source Validation]
    D --> E[Java 21 Setup]
    E --> F[Maven Build and Test]

    F --> G{Event Type}

    G -->|Pull Request| H[CI Validation Complete]
    G -->|Push to main| I[GitHub OIDC Authentication]

    I --> J[AWS IAM Role]
    J --> K[Amazon ECR Login]
    K --> L[Docker Image Build]
    L --> M[Push Docker Image to ECR]

    M --> N[Update Image Tag]
    N --> O[GitOps Repository]

    O --> P[Argo CD]
    P --> Q[Amazon EKS]
```

**Note:** The Docker publishing and GitOps update jobs run only for push events. Pull requests targeting `main` run source validation and Java build/test. The Docker/ECR job authenticates with AWS and logs in to ECR before building and publishing the image.

## 5. GitHub Actions Workflow

The workflow is maintained at:

`.github/workflows/ci.yml`

The workflow contains four jobs.

### Stage 1 – Source Validation

**Job ID:** `source-validation`

The workflow checks out the source repository and validates the presence of required application files.

### Stage 2 – Java Build and Test

**Job ID:** `java-build-test`

The workflow:

- Configures Eclipse Temurin Java 21.
- Enables Maven dependency caching.
- Grants executable permission to the Maven wrapper.
- Runs the Maven verification lifecycle.

Build command:

```bash
chmod +x mvnw
./mvnw -B clean verify
```

### Stage 3 – Docker Build and Amazon ECR Push

**Job ID:** `docker-ecr`

This job runs only for push events after the Java build and test job succeeds.

The workflow:

1. Authenticates to AWS using GitHub OIDC.
2. Assumes the configured AWS IAM role.
3. Logs in to Amazon ECR.
4. Builds the application Docker image.
5. Tags the image using the Git commit SHA.
6. Pushes the image to the private ECR repository.

### Stage 4 – GitOps Manifest Update

**Job ID:** `gitops-update`

This job:

1. Checks out the separate GitOps repository.
2. Updates the image tag in `kubernetes/kustomization.yaml`.
3. Commits the updated configuration.
4. Pushes the change to the GitOps repository.

Argo CD detects the updated Git revision and handles the deployment synchronization.

## 6. AWS Authentication Architecture

The project uses GitHub OpenID Connect to authenticate GitHub Actions with AWS.

**IAM role:**

`GitHubActions-EKS-ECR-Role`

**Role ARN:**

```text
arn:aws:iam::769455123537:role/GitHubActions-EKS-ECR-Role
```

**AWS account:** `769455123537`

**AWS region:** `ap-south-1`

**OIDC provider:** `token.actions.githubusercontent.com`

**Audience:** `sts.amazonaws.com`

The IAM trust policy restricts role assumption to the intended GitHub repository and branch.

This approach uses temporary AWS credentials instead of long-lived AWS access keys stored in GitHub Actions.

## 7. Amazon ECR Image Management

The application image is stored in a private Amazon ECR repository.

| Configuration | Value |
|---|---|
| AWS account | `769455123537` |
| Region | `ap-south-1` |
| ECR repository | `eks-cicd-java-app` |
| Image tagging | Git commit SHA |

**ECR image URI:**

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app
```

Example version:

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app:8e204c302e655ce7382fba23194ce2621ef9a9ea
```

Commit-SHA tagging provides traceability between the source code revision and the published container image.

## 8. GitOps Integration

After publishing the image, GitHub Actions updates the application image reference in the GitOps repository.

**GitOps repository:**

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

**Updated configuration:**

`kubernetes/kustomization.yaml`

The GitOps repository defines the desired Kubernetes deployment state.

Argo CD monitors the repository and synchronizes changes with the Amazon EKS cluster according to its configured synchronization settings.

The application repository does not directly execute Kubernetes deployment commands. Argo CD is responsible for reconciling the desired state from the GitOps repository with the live Kubernetes cluster.

## 9. End-to-End Application Delivery Flow

The following sequence illustrates the successful push-to-deployment path.

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant App as Application Repository
    participant GA as GitHub Actions
    participant AWS as AWS IAM
    participant ECR as Amazon ECR
    participant GitOps as GitOps Repository
    participant Argo as Argo CD
    participant EKS as Amazon EKS

    Dev->>App: Push source code to main
    App->>GA: Trigger workflow
    GA->>GA: Validate source
    GA->>GA: Build and test Java
    GA->>AWS: Request OIDC role assumption
    AWS-->>GA: Temporary credentials
    GA->>ECR: Authenticate to ECR
    GA->>GA: Build Docker image
    GA->>ECR: Push Docker image
    GA->>GitOps: Update image tag
    GitOps->>Argo: New Git revision
    Argo->>EKS: Synchronize desired state
    EKS-->>Argo: Deployment status
```

## 10. Workflow Execution Conditions

| Workflow stage | Push to `main` | Pull request to `main` |
|---|---|---|
| Source validation | Yes | Yes |
| Java build and test | Yes | Yes |
| Docker image build | Yes | No |
| ECR image push | Yes | No |
| GitOps update | Yes | No |
| New Argo CD synchronization from this workflow | After GitOps update | No |

## 11. Security Considerations

The project incorporates the following security practices:

- GitHub OIDC authentication for AWS.
- Temporary AWS credentials through IAM role assumption.
- Repository and branch restrictions in the OIDC trust policy.
- IAM permissions scoped to the required AWS operations.
- Private Amazon ECR image storage.
- GitHub Actions secret for GitOps repository access.
- No permanent AWS access keys in the workflow.
- Commit-SHA image tagging for deployment traceability.
- Separate application and GitOps repositories.

## 12. Implementation Verification

The completed implementation was verified through the following results:

- GitHub Actions workflow completed successfully.
- Source validation succeeded.
- Java build and test job completed.
- Docker image was published to Amazon ECR.
- GitOps image reference was updated.
- Argo CD reported `Synced` and `Healthy`.
- Kubernetes deployment rollout completed successfully.
- Two application replicas reached Running status.
- Application endpoint returned HTTP 200.
- Updated Version 2.0 homepage was visible.

## 13. Final Outcome

The application repository provides an automated source-to-image delivery workflow.

A developer pushes code to GitHub. GitHub Actions validates and builds the Java application, publishes a versioned Docker image to Amazon ECR, and updates the GitOps repository.

Argo CD detects the GitOps change and synchronizes the desired application configuration with Amazon EKS.

This architecture separates application development and CI/CD responsibilities from Kubernetes deployment management while maintaining a fully automated delivery flow.
