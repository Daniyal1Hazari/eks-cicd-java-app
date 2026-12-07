# Application CI/CD – Screenshot Evidence

## 1. Purpose

This directory contains visual evidence of the application source code and automated CI/CD workflow for the AWS EKS Java Application project.

The screenshots demonstrate how application changes are validated, built, tested, containerized, published to Amazon ECR, and connected to the separate GitOps repository.

**Note:** EKS infrastructure, Kubernetes deployment, Argo CD, worker nodes, and load balancer evidence belong in the GitOps repository.

## 2. Application CI/CD Components

This repository demonstrates the following technologies:

- GitHub for source code management.
- Spring Boot and Java 21 for the application.
- Maven for application build and testing.
- Docker for container image creation.
- GitHub Actions for CI/CD automation.
- GitHub OIDC for AWS authentication.
- AWS IAM for access management.
- Amazon ECR for private Docker image storage.
- GitOps repository for deployment configuration updates.

## 3. Recommended Screenshot Evidence

Capture actual screenshots and save them in this directory using the suggested filenames.

### 3.1 GitHub Repository and Application Source

| Suggested filename | Evidence |
|---|---|
| `01-application-repository.png` | Application GitHub repository overview |
| `02-java-application-source.png` | Java homepage application source code |
| `03-maven-configuration.png` | Maven `pom.xml` configuration |
| `04-dockerfile.png` | Multi-stage application Dockerfile |
| `05-dockerignore.png` | Docker build context exclusions |
| `06-github-actions-workflow-file.png` | `.github/workflows/ci.yml` |

### 3.2 GitHub Actions Pipeline

| Suggested filename | Evidence |
|---|---|
| `07-github-actions-workflow-run.png` | GitHub Actions workflow execution |
| `08-source-validation-success.png` | Successful source validation job |
| `09-java-build-test-success.png` | Successful Java build and test job |
| `10-docker-ecr-job-success.png` | Successful Docker build and ECR publishing job |
| `11-gitops-update-job-success.png` | Successful GitOps update job |
| `12-complete-pipeline-success.png` | Overall successful workflow execution |

### 3.3 AWS IAM and OIDC Authentication

| Suggested filename | Evidence |
|---|---|
| `13-github-oidc-provider.png` | AWS GitHub OIDC identity provider |
| `14-github-actions-iam-role.png` | GitHub Actions IAM role |
| `15-iam-trust-policy.png` | IAM role trust policy showing GitHub OIDC restrictions |
| `16-iam-permissions-policy.png` | IAM permissions attached to the role |

Do not expose credentials, tokens, or sensitive configuration in these screenshots.

### 3.4 Amazon ECR

| Suggested filename | Evidence |
|---|---|
| `17-ecr-repository.png` | Private ECR repository overview |
| `18-ecr-published-image.png` | Successfully published application image |
| `19-ecr-commit-sha-tag.png` | Docker image tagged with Git commit SHA |

### 3.5 GitOps Integration

| Suggested filename | Evidence |
|---|---|
| `20-gitops-repository-overview.png` | Separate GitOps repository overview |
| `21-gitops-kustomization-update.png` | Updated image tag in `kubernetes/kustomization.yaml` |
| `22-gitops-update-commit.png` | GitOps repository commit created by the pipeline |

## 4. Verified Project Configuration

| Component | Verified configuration |
|---|---|
| Application repository | `Daniyal1Hazari/eks-cicd-java-app` |
| GitOps repository | `Daniyal1Hazari/eks-cicd-java-gitops` |
| Workflow file | `.github/workflows/ci.yml` |
| Workflow branch | `main` |
| Java version | `21` |
| Build tool | Maven |
| Maven verification command | `./mvnw -B clean verify` |
| Containerization | Docker |
| AWS Region | `ap-south-1` |
| AWS account | `769455123537` |
| IAM role | `GitHubActions-EKS-ECR-Role` |
| ECR repository | `eks-cicd-java-app` |
| Image tagging | Git commit SHA |
| GitOps manifest path | `kubernetes/kustomization.yaml` |

## 5. Pipeline Execution Evidence

The workflow is configured with two execution paths.

### Pull request targeting `main`

- Source validation runs.
- Java build and test run.
- Docker image publishing does not run.
- GitOps repository update does not run.

### Push to `main`

- Source validation runs.
- Java build and test run.
- Docker image is built and pushed to Amazon ECR.
- GitOps repository image reference is updated.

Argo CD monitors the GitOps repository and handles deployment synchronization. EKS deployment evidence is maintained separately in the GitOps repository.

## 6. Screenshot Capture Guidelines

Before uploading screenshots:

1. Capture the actual project implementation.
2. Keep relevant repository names, job names, and status information visible.
3. Use clear and readable screenshots.
4. Avoid duplicate or unrelated screenshots.
5. Follow the suggested filenames.
6. Do not edit screenshots in a way that misrepresents actual results.
7. Do not upload screenshots for steps that have not been completed or verified.

## 7. Security and Privacy

Never upload screenshots containing:

- AWS access keys or secret access keys.
- GitHub personal access tokens.
- Passwords or private credentials.
- GitHub Actions secret values.
- Private keys or certificates.
- Kubernetes tokens or kubeconfig credentials.
- Sensitive environment variables.

Review account identifiers, repository information, IAM policy details, and other configuration before publishing screenshots.

## 8. Uploading Screenshots to GitHub

To upload screenshots:

1. Open the `docs/screenshots/` directory in this repository.
2. Click **Add file → Upload files**.
3. Select the screenshots from your computer.
4. Verify the filenames.
5. Commit the changes to the `main` branch.

## 9. Final Note

This directory is dedicated to application source code and CI/CD implementation evidence.

Detailed evidence for Amazon EKS, Kubernetes resources, Argo CD synchronization, worker nodes, and Application Load Balancer configuration should be maintained in the separate GitOps repository.

The filenames above are a recommended evidence checklist. They do not indicate that every screenshot has already been captured.
