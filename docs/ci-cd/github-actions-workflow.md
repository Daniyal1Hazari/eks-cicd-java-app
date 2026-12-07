
# GitHub Actions CI/CD Workflow

## 1. Overview

This document explains the GitHub Actions workflow implemented in the AWS EKS Java CI/CD and GitOps project.

GitHub Actions automates the application delivery process, from source code validation to publishing a Docker image and updating the GitOps repository.

The workflow connects the application repository with AWS services and the separate GitOps repository.

## 2. Workflow Responsibilities

The workflow performs the following operations:

1. Validates the application source repository.
2. Builds the Java application.
3. Executes configured Maven tests.
4. Builds the Docker image.
5. Authenticates with AWS using GitHub OIDC.
6. Pushes the Docker image to private Amazon ECR.
7. Updates the Kubernetes image reference in the GitOps repository.

## 3. Workflow Location

The workflow is maintained in the application repository.

File:

.github/workflows/ci-cd.yml

Repository:

https://github.com/Daniyal1Hazari/eks-cicd-java-app

## 4. Workflow Architecture

```mermaid
flowchart TD
    A[Developer Push] --> B[GitHub Actions Trigger]
    B --> C[Source Validation]
    C --> D[Java Build and Test]
    D --> E[Docker Build]
    E --> F[AWS OIDC Authentication]
    F --> G[Amazon ECR Login]
    G --> H[Push Docker Image]
    H --> I[Update GitOps Manifest]
    I --> J[Commit and Push GitOps Change]
    J --> K[Argo CD Detects Change]
```

## 5. Workflow Jobs

The pipeline contains four main jobs.

### Job 1 - Source Validation

Purpose:

Validate the application source repository and required configuration before proceeding with the build.

Expected activities:

- Check out application source code.
- Validate required project files.
- Prepare the source for subsequent build stages.

### Job 2 - Java Build and Test

Purpose:

Compile and test the Java application.

Expected activities:

- Set up the required Java environment.
- Configure Maven.
- Build the Java application.
- Execute the configured automated tests.

Expected result:

A successful Java build and test execution.

### Job 3 - Docker Build and Amazon ECR Push

Purpose:

Build the application container image and publish it to private Amazon ECR.

Expected activities:

- Authenticate with AWS through GitHub OIDC.
- Assume the configured AWS IAM role.
- Authenticate Docker with Amazon ECR.
- Build the Docker image.
- Tag the image using the source commit SHA.
- Push the image to the ECR repository.

AWS Region:

ap-south-1

ECR Repository:

769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app

### Job 4 - GitOps Manifest Update

Purpose:

Update the Kubernetes deployment image reference in the separate GitOps repository.

Expected activities:

- Access the GitOps repository using the configured authentication method.
- Update the application image reference.
- Commit the manifest change.
- Push the change to the GitOps repository.

The updated GitOps repository becomes the source of truth for the desired Kubernetes deployment state.

## 6. AWS Authentication

The workflow uses GitHub OpenID Connect (OIDC) to authenticate with AWS.

IAM Role:

GitHubActions-EKS-ECR-Role

OIDC Provider:

token.actions.githubusercontent.com

Audience:

sts.amazonaws.com

Benefits:

- No permanent AWS access keys in GitHub Actions.
- Temporary AWS credentials.
- IAM-controlled access.
- Repository-scoped trust conditions.

## 7. Container Image Management

The application is packaged as a Docker image.

The image is pushed to the private Amazon ECR repository.

ECR Repository:

eks-cicd-java-app

AWS Account:

769455123537

AWS Region:

ap-south-1

Image tag strategy:

Git commit SHA.

Example deployed image:

769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app:8e204c302e655ce7382fba23194ce2621ef9a9ea

Using the commit SHA provides traceability between the source code and deployed container image.

## 8. GitOps Integration

After publishing the image, GitHub Actions updates the image reference in the GitOps repository.

GitOps Repository:

https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

Manifest directory:

kubernetes/

Argo CD monitors the configured GitOps repository and detects the updated image reference.

The configured automated synchronization process deploys the new version to Amazon EKS.

## 9. Workflow Execution Sequence

The complete sequence is:

1. Developer pushes code to the source repository.
2. GitHub Actions starts the workflow.
3. Source validation runs.
4. Java application is built and tested.
5. Docker image is created.
6. GitHub OIDC authenticates with AWS.
7. Image is pushed to Amazon ECR.
8. GitOps manifest is updated.
9. GitOps change is committed and pushed.
10. Argo CD detects the new revision.
11. Argo CD synchronizes the application.
12. Amazon EKS rolls out the updated application.

## 10. Verification

The completed pipeline was verified through:

- Successful GitHub Actions workflow execution.
- Successful Java build and test job.
- Successful Docker image build and ECR push.
- Updated GitOps manifest.
- Successful Argo CD synchronization.
- Argo CD application status: Synced and Healthy.
- Successful Kubernetes deployment rollout.
- Updated application version visible through the browser.

## 11. Security Considerations

- Use GitHub OIDC rather than long-lived AWS access keys.
- Restrict IAM permissions to required ECR operations.
- Restrict OIDC trust to the intended GitHub repository.
- Protect GitOps repository write access.
- Never commit credentials, passwords, or private keys.
- Use immutable commit-SHA image tags for deployment traceability.

## 12. Conclusion

GitHub Actions provides the continuous integration and image publishing stages of the project.

The workflow connects the application repository to private Amazon ECR and the GitOps repository.

Together with Argo CD and Amazon EKS, it provides automated application delivery without requiring a manual Kubernetes synchronization after each successful GitOps update.
