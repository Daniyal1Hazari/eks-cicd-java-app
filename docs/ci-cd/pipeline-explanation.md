
# AWS EKS Java Application - CI/CD Pipeline Explanation

## 1. Introduction

This document explains the end-to-end CI/CD pipeline implemented for the Java homepage application.

The project uses GitHub Actions for continuous integration and automated image publishing, Amazon ECR for private container image storage, and Argo CD for GitOps-based deployment to Amazon EKS.

The application and deployment configurations are maintained in separate GitHub repositories.

## 2. Project Repositories

### Application Repository

Name: eks-cicd-java-app

URL:
https://github.com/Daniyal1Hazari/eks-cicd-java-app

Purpose:
- Maintain Java application source code.
- Configure Maven build and tests.
- Build Docker images.
- Execute GitHub Actions workflows.
- Publish container images to Amazon ECR.
- Update the GitOps repository.

### GitOps Repository

Name: eks-cicd-java-gitops

URL:
https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

Purpose:
- Maintain Kubernetes manifests.
- Store desired deployment configuration.
- Track application image versions.
- Provide the configuration monitored by Argo CD.

## 3. Continuous Integration

Continuous Integration (CI) automatically validates application changes whenever the configured GitHub event triggers the workflow.

The CI process includes:

### 3.1 Source Checkout

GitHub Actions checks out the application repository.

### 3.2 Source Validation

The workflow validates the required application source and project configuration.

### 3.3 Java Build

Maven compiles the Java application and prepares the build artifact.

### 3.4 Automated Testing

The configured Maven tests are executed to validate application behavior.

Expected result:

A successful build and test execution before container publishing.

## 4. Continuous Delivery

Continuous Delivery automates the preparation of a new application image and its deployment configuration.

### 4.1 Docker Image Creation

Docker packages the Java homepage application and its runtime requirements into a container image.

### 4.2 Image Versioning

The pipeline uses the Git commit SHA as the image tag.

Example:

8e204c302e655ce7382fba23194ce2621ef9a9ea

Benefits:

- Identifies the source revision.
- Supports deployment traceability.
- Helps identify which application version is running.
- Avoids relying exclusively on a mutable latest tag.

### 4.3 Amazon ECR Publishing

The image is pushed to the private Amazon ECR repository.

Registry:

769455123537.dkr.ecr.ap-south-1.amazonaws.com

Repository:

eks-cicd-java-app

Region:

ap-south-1

## 5. AWS OIDC Authentication

GitHub Actions authenticates to AWS using OpenID Connect.

IAM Role:

GitHubActions-EKS-ECR-Role

OIDC Provider:

token.actions.githubusercontent.com

The configured trust policy controls which GitHub identity can assume the IAM role.

AWS provides temporary credentials after successful role assumption.

This approach avoids storing permanent AWS access keys in GitHub repository secrets.

## 6. GitOps Repository Update

After the image is published, the workflow updates the Kubernetes image reference in the GitOps repository.

The updated manifest identifies the new ECR image.

The GitOps repository acts as the source of truth for the desired application deployment state.

The GitOps update is committed and pushed to the configured branch.

## 7. Argo CD Deployment Process

Argo CD monitors the configured GitOps repository.

When a new Git commit changes the desired Kubernetes configuration, Argo CD detects the revision.

The configured automated synchronization settings apply the new configuration to Amazon EKS.

The application is reconciled according to the GitOps repository state.

Configured synchronization behavior:

- Automated synchronization.
- Pruning of removed managed resources.
- Self-healing of configuration drift.

## 8. Amazon EKS Deployment

The application is deployed to the Amazon EKS cluster.

Cluster:

eks-project-cluster

Region:

ap-south-1

Node Group:

eks-project-nodegroup

Application Deployment:

java-homepage

Namespace:

default

Replicas:

2

Kubernetes Service:

java-homepage-service

The Kubernetes Deployment maintains two application replicas.

The pods are scheduled across two private worker nodes in separate Availability Zones.

## 9. Application Load Balancing

The application is exposed through an AWS Application Load Balancer.

The Kubernetes Ingress configuration integrates the application with AWS load balancing.

The ALB target group distributes requests across healthy application backends.

Configured algorithm:

round_robin

Stickiness:

disabled

Traffic distribution can be verified by sending repeated requests and observing the backend pod identity.

Round-robin distribution does not guarantee that every browser refresh alternates strictly between the two pods.

## 10. End-to-End Deployment Sequence

```mermaid id="p9n7k2"
sequenceDiagram
    participant Dev as Developer
    participant GH as GitHub
    participant GA as GitHub Actions
    participant ECR as Amazon ECR
    participant GitOps as GitOps Repository
    participant Argo as Argo CD
    participant EKS as Amazon EKS
    participant User as Browser

    Dev->>GH: Push application code
    GH->>GA: Trigger CI/CD workflow
    GA->>GA: Validate source
    GA->>GA: Build and test Java
    GA->>GA: Build Docker image
    GA->>ECR: Authenticate and push image
    GA->>GitOps: Update Kubernetes image reference
    GitOps->>Argo: New Git revision
    Argo->>EKS: Synchronize deployment
    EKS->>EKS: Roll out application pods
    User->>EKS: Access application through ALB
    EKS-->>User: Return application response
```

## 11. Deployment Verification

The project was verified using the following checks.

### GitHub Actions

The workflow completed successfully, including:

- Source validation.
- Java build and tests.
- Docker image build and ECR push.
- GitOps manifest update.

### Amazon ECR

The expected application image was available in the private repository.

### Argo CD

The application status was verified as:

Sync Status: Synced

Health Status: Healthy

The deployed GitOps revision was:

c4bd4b0d9e991db32fc0edcbe498b12809780b87

### Kubernetes

The Deployment rollout completed successfully.

Both application pods reached Running status.

The pods were hosted on separate private worker nodes.

### Browser

The application was accessible through the AWS Application Load Balancer.

HTTP response:

200 OK

The updated Version 2.0 homepage was visible in the browser.

### Load Balancing

Repeated requests returned responses from both application pods, demonstrating traffic distribution.

## 12. Benefits of the Implementation

- Automated application build and testing.
- Automated Docker image publishing.
- Private container image storage.
- Secure AWS authentication through OIDC.
- GitOps-based deployment management.
- Automated Argo CD synchronization.
- Deployment traceability using Git commit SHA.
- Multiple application replicas.
- Traffic distribution across healthy backends.
- Reduced need for manual deployment operations.

## 13. Final Outcome

The project demonstrates an end-to-end automated CI/CD and GitOps workflow.

A developer pushes application code to GitHub.

GitHub Actions builds and tests the application, publishes a Docker image to private Amazon ECR, and updates the GitOps repository.

Argo CD detects the change and automatically deploys the updated application to Amazon EKS.

The deployed application is accessible through an AWS Application Load Balancer.
