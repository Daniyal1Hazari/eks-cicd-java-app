# GitHub Actions CI/CD Workflow

## 1. Overview

This document explains the GitHub Actions workflow implemented in the AWS EKS Java Application project.

GitHub Actions automates the continuous integration and container image delivery process. After a developer pushes code to the `main` branch, the workflow validates the source code, builds and tests the Java application, builds a Docker image, publishes it to private Amazon ECR, and updates the image tag in the separate GitOps repository.

Argo CD monitors the GitOps repository and handles the Kubernetes deployment synchronization.

## 2. Workflow Location

The workflow is maintained in the application source repository.

**Workflow file:**

`.github/workflows/ci.yml`

**Source repository:**

https://github.com/Daniyal1Hazari/eks-cicd-java-app

## 3. Workflow Triggers

The workflow supports two GitHub events:

| Event | Branch | Purpose |
|---|---|---|
| Push | `main` | Runs the complete CI/CD and GitOps image-update pipeline |
| Pull request | Targeting `main` | Runs source validation and Java build/test checks |

### Important execution behavior

The `docker-ecr` job has the condition:

`if: github.event_name == 'push'`

Therefore:

- A push to `main` can execute all four jobs.
- A pull request targeting `main` executes source validation and Java build/test.
- Docker image publishing and the GitOps update are skipped for pull requests.

This ensures that pull requests are validated without publishing container images or changing the GitOps repository.

## 4. Workflow Architecture

```mermaid
flowchart TD
    A[Developer] --> B[Push to main]
    A --> C[Pull Request to main]

    B --> D[GitHub Actions]
    C --> D

    D --> E[01 - Source Validation]
    E --> F[02 - Java Build and Test]

    F --> G{Event Type}

    G -->|Pull Request| H[Validation Complete]
    G -->|Push to main| I[03 - Docker Build and ECR Push]

    I --> J[AWS Authentication using OIDC]
    J --> K[Amazon ECR]
    K --> L[04 - GitOps Manifest Update]
    L --> M[GitOps Repository]
    M --> N[Argo CD]
    N --> O[Amazon EKS Deployment]
```

## 5. Pipeline Jobs

The workflow contains four jobs connected through job dependencies.

### Job 1 - Source Code Validation

**Job ID:** `source-validation`

**Display name:** `01 - Source Code Validation`

**Purpose:**

Verify that the essential application files and project structure exist before starting the Java build.

**Operations:**

1. Check out the application source repository.
2. Verify `pom.xml`.
3. Verify `Dockerfile`.
4. Verify Maven wrapper file `mvnw`.
5. Verify the application homepage at `src/main/resources/static/index.html`.
6. Verify the workflow file itself.

The job uses Ubuntu GitHub-hosted runners.

**Expected result:**

The required project files are present and source validation succeeds.

### Job 2 - Java Build and Test

**Job ID:** `java-build-test`

**Display name:** `02 - Java Build and Test`

**Dependency:** `source-validation`

**Purpose:**

Build the Spring Boot application and execute its configured verification and test lifecycle.

**Operations:**

1. Check out the application source repository.
2. Set up Eclipse Temurin Java 21.
3. Enable Maven dependency caching.
4. Grant executable permission to the Maven wrapper.
5. Execute the Maven verification command.

**Build command:**

```bash
chmod +x mvnw
./mvnw -B clean verify
```

The Maven `verify` lifecycle executes the configured build and test phases.

**Expected result:**

The Java application builds successfully and the configured tests pass.

### Job 3 - Docker Build and Amazon ECR Push

**Job ID:** `docker-ecr`

**Display name:** `03 - Docker Build and Amazon ECR Push`

**Dependency:** `java-build-test`

**Execution condition:**

This job runs only when the GitHub event is a push.

**Purpose:**

Build the application Docker image and publish it to the private Amazon ECR repository.

**Operations:**

1. Check out the application source repository.
2. Authenticate with AWS using GitHub OpenID Connect.
3. Assume the configured AWS IAM role.
4. Log in to Amazon ECR.
5. Build the Docker image.
6. Tag the image with the GitHub commit SHA.
7. Push the image to Amazon ECR.

**AWS authentication:**

- Authentication method: GitHub OIDC
- IAM role: `GitHubActions-EKS-ECR-Role`
- AWS account: `769455123537`
- AWS region: `ap-south-1`
- OIDC audience: `sts.amazonaws.com`

**ECR repository:**

`eks-cicd-java-app`

**ECR image URI:**

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app
```

**Image tag strategy:**

The workflow uses:

```yaml
IMAGE_TAG: ${{ github.sha }}
```

Example:

```text
769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app:8e204c302e655ce7382fba23194ce2621ef9a9ea
```

Using the Git commit SHA provides traceability between the application source revision and its corresponding container image.

### Job 4 - GitOps Manifest Update

**Job ID:** `gitops-update`

**Display name:** `04 - GitOps Manifest Update`

**Dependency:** `docker-ecr`

**Purpose:**

Update the Kubernetes application image tag in the separate GitOps repository after the Docker image has been published successfully.

**GitOps repository:**

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

**Authentication:**

The workflow uses the GitHub Actions secret:

`GITOPS_TOKEN`

**Manifest updated:**

`kubernetes/kustomization.yaml`

**Operations:**

1. Check out the GitOps repository into the `gitops` directory.
2. Read the new image tag from the source commit SHA.
3. Update the `newTag` value in `kubernetes/kustomization.yaml`.
4. Configure the GitHub Actions bot Git identity.
5. Stage the updated manifest.
6. Commit and push the change when the file has a difference.

**Image tag update command:**

```bash
sed -i "s|newTag: .*|newTag: $IMAGE_TAG|" gitops/kubernetes/kustomization.yaml
```

**Commit message format:**

```text
Update Java homepage image to <commit-sha>
```

If the image tag is already up to date, the workflow does not create an unnecessary commit.

## 6. GitHub OIDC Authentication

The workflow uses GitHub OpenID Connect (OIDC) to obtain temporary AWS credentials.

It assumes the IAM role:

`GitHubActions-EKS-ECR-Role`

Role ARN:

```text
arn:aws:iam::769455123537:role/GitHubActions-EKS-ECR-Role
```

The workflow grants the `id-token: write` permission to the Docker/ECR job for OIDC token generation.

**Security benefits:**

- No long-lived AWS access keys are required in GitHub Actions.
- AWS credentials are obtained through role assumption.
- IAM policies control the permitted AWS operations.
- The IAM trust policy can restrict access to the intended repository and branch.

## 7. Container Image Versioning

The application image is stored in private Amazon ECR.

| Configuration | Value |
|---|---|
| AWS account | `769455123537` |
| AWS region | `ap-south-1` |
| ECR repository | `eks-cicd-java-app` |
| Image tag | Git commit SHA |

The commit-SHA tagging strategy helps identify the exact source revision associated with an image.

## 8. GitOps Integration

After a successful image push, GitHub Actions updates the image tag in the GitOps repository.

The GitOps repository contains the Kubernetes deployment configuration and acts as the source of truth for the desired application state.

Argo CD monitors the configured GitOps repository. When it detects the updated revision, its automated synchronization configuration applies the desired state to Amazon EKS.

The Kubernetes deployment and Argo CD configuration are documented separately in the GitOps repository.

## 9. Complete Execution Sequence

For a push to `main`:

1. Developer pushes application code.
2. GitHub Actions starts the workflow.
3. Source validation checks the required files.
4. Java 21 environment is configured.
5. Maven builds and tests the application.
6. GitHub Actions authenticates with AWS using OIDC.
7. Docker builds the application image.
8. The image is pushed to private Amazon ECR.
9. GitHub Actions checks out the GitOps repository.
10. The Kubernetes image tag is updated.
11. The updated GitOps manifest is committed and pushed.
12. Argo CD detects the GitOps repository change.
13. Argo CD synchronizes the desired application state with Amazon EKS.

For a pull request targeting `main`, only source validation and Java build/test are executed.

## 10. Pipeline Verification

The completed project was verified through the following results:

- GitHub Actions workflow execution.
- Source validation.
- Java build and test job.
- Docker image publishing to Amazon ECR.
- Updated image tag in the GitOps repository.
- Argo CD synchronization.
- Argo CD application status: `Synced` and `Healthy`.
- Successful Kubernetes deployment rollout.
- Updated application version visible through the application endpoint.

These are project completion results; they should not be interpreted as a claim that every future workflow execution will necessarily succeed.

## 11. Security Considerations

- Use GitHub OIDC instead of long-lived AWS access keys.
- Restrict the AWS IAM role trust policy to the intended repository and branch.
- Grant only the AWS permissions required by the workflow.
- Store the GitOps repository token as a GitHub Actions secret.
- Never commit credentials, passwords or private keys.
- Use commit-SHA image tags for version traceability.
- Keep application source and Kubernetes deployment configuration in separate repositories.

## 12. Conclusion

GitHub Actions automates source validation, Java build and testing, Docker image creation, Amazon ECR publishing and GitOps manifest updates.

The integration with Argo CD and Amazon EKS completes the automated delivery process.

A successful push to the `main` branch can therefore trigger the complete application delivery pipeline, from source code change to Kubernetes deployment, without manually updating the deployed image.
