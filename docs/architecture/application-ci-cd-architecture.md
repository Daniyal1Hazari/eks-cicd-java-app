
# AWS EKS Java Application - CI/CD Architecture

## 1. Project Overview

This project implements an automated Continuous Integration and Continuous Deployment (CI/CD) pipeline for a Java homepage application using GitHub Actions, Docker, Amazon ECR, Amazon EKS, and Argo CD.

The project follows the GitOps deployment model. Application source code and deployment configuration are maintained in separate GitHub repositories.

Whenever a developer pushes application changes, GitHub Actions builds and tests the application, creates a Docker image, pushes it to private Amazon ECR, and updates the GitOps repository.

Argo CD monitors the GitOps repository and automatically synchronizes the updated configuration with Amazon EKS.

## 2. Repository Architecture

### Application Repository

Repository: https://github.com/Daniyal1Hazari/eks-cicd-java-app

Responsibilities:

- Java application source code
- Maven build and test configuration
- Dockerfile and container image creation
- GitHub Actions CI/CD workflow
- AWS OIDC authentication
- Amazon ECR image publishing
- Automated GitOps repository update

### GitOps Repository

Repository: https://github.com/Daniyal1Hazari/eks-cicd-java-gitops

Responsibilities:

- Kubernetes Deployment manifests
- Kubernetes Service configuration
- Ingress configuration
- Kustomize configuration
- Argo CD deployment management

## 3. Architecture Components

| Component | Technology | Responsibility |
|---|---|---|
| Source Code Management | GitHub | Stores Java application source code |
| CI/CD Automation | GitHub Actions | Automates build, test and image publishing |
| Authentication | GitHub OIDC | Secure AWS authentication |
| Access Management | AWS IAM | Controls AWS permissions |
| Containerization | Docker | Packages the Java application |
| Image Registry | Amazon ECR | Stores private Docker images |
| GitOps | GitHub | Stores desired Kubernetes configuration |
| Deployment Automation | Argo CD | Synchronizes Git changes to EKS |
| Container Orchestration | Amazon EKS | Runs Kubernetes workloads |
| Compute | Amazon EC2 | Hosts private worker nodes |
| Load Balancing | AWS Application Load Balancer | Provides external application access |

## 4. End-to-End Architecture

```mermaid
flowchart TD
    A[Developer] --> B[GitHub Application Repository]
    B --> C[GitHub Actions Workflow]

    C --> D[Source Validation]
    D --> E[Java Build and Test]
    E --> F[Docker Image Build]

    F --> G[GitHub OIDC Authentication]
    G --> H[AWS IAM Role]
    H --> I[Private Amazon ECR]

    I --> J[Update Image Reference]
    J --> K[GitOps Repository]

    K --> L[Argo CD]
    L --> M[Amazon EKS Cluster]

    M --> N[Private Worker Node 1]
    M --> O[Private Worker Node 2]

    N --> P[Java Application Pod 1]
    O --> Q[Java Application Pod 2]

    P --> R[Kubernetes Service]
    Q --> R

    R --> S[AWS Application Load Balancer]
    S --> T[User Browser]
```

## 5. CI/CD Pipeline Workflow

### Stage 1 - Developer Push

The developer pushes application source code changes to the main branch of the GitHub application repository.

### Stage 2 - GitHub Actions Trigger

The configured GitHub Actions workflow starts automatically when the configured Git event occurs.

### Stage 3 - Source Validation

The workflow validates the source repository and required build configuration.

### Stage 4 - Java Build and Test

Maven compiles the Java application and executes the configured tests.

### Stage 5 - Docker Image Build

Docker packages the Java application into a container image.

### Stage 6 - AWS OIDC Authentication

GitHub Actions obtains an OIDC identity token and assumes the configured AWS IAM role.

No permanent AWS access keys are required in the workflow.

### Stage 7 - Amazon ECR Push

The workflow authenticates to Amazon ECR, tags the image, and pushes the image to the private repository.

### Stage 8 - GitOps Repository Update

The workflow updates the Kubernetes image reference in the GitOps repository.

### Stage 9 - Argo CD Synchronization

Argo CD detects the GitOps repository change and automatically synchronizes the desired deployment configuration.

### Stage 10 - EKS Application Deployment

Amazon EKS deploys the updated Java application through Kubernetes resources.

### Stage 11 - Application Access

The AWS Application Load Balancer provides browser access and distributes requests across healthy application backends.

## 6. AWS Infrastructure Configuration

| Resource | Configuration |
|---|---|
| AWS Region | ap-south-1 |
| EKS Cluster | eks-project-cluster |
| Kubernetes Version | 1.37 |
| VPC | eks-project-vpc |
| Node Group | eks-project-nodegroup |
| Worker Nodes | 2 |
| EC2 Instance Type | t3.medium |
| Application Deployment | java-homepage |
| Namespace | default |
| Application Replicas | 2 |
| Kubernetes Service | java-homepage-service |
| Argo CD Namespace | argocd |
| Argo CD Application | java-homepage |
| ECR Repository | eks-cicd-java-app |

## 7. Kubernetes Deployment Architecture

The Java homepage application runs inside Amazon EKS.

The Kubernetes Deployment maintains two application replicas.

The worker nodes are distributed across separate Availability Zones.

The Kubernetes Service provides internal connectivity to the application pods.

The AWS Load Balancer Controller manages the Kubernetes Ingress integration with the AWS Application Load Balancer.

## 8. GitOps Strategy

The project follows GitOps principles.

The GitOps repository represents the desired deployment state.

Argo CD continuously monitors the configured Git repository and reconciles the cluster state with the repository configuration.

The Argo CD application uses:

- Automated synchronization
- Pruning of removed managed resources
- Self-healing of configuration drift

Deployment changes are managed through Git rather than manually updating Kubernetes workloads.

## 9. Security Architecture

The project uses the following security practices:

- GitHub OIDC authentication with AWS IAM.
- No permanent AWS access keys in GitHub Actions.
- Private Amazon ECR image repository.
- IAM permissions for required operations.
- Private EKS worker nodes.
- Kubernetes resource-based deployment configuration.
- Separate application and GitOps repositories.

## 10. Load Balancing

The application is exposed through an AWS Application Load Balancer.

The Kubernetes Ingress provides the integration between Kubernetes and AWS load balancing.

The application runs with two replicas on separate private worker nodes.

The ALB target group uses the round-robin algorithm with stickiness disabled.

Requests can be distributed across healthy application backends. Round-robin does not guarantee strict alternation between pods on every browser refresh.

## 11. Deployment Verification

The completed project was verified through the following checks:

1. GitHub Actions workflow completed successfully.
2. Java application build and tests completed.
3. Docker image was pushed to private Amazon ECR.
4. GitOps repository image reference was updated.
5. Argo CD reported Synced and Healthy.
6. Kubernetes deployment rollout completed successfully.
7. Two application pods reached Running status.
8. Pods ran on separate private worker nodes.
9. Browser access returned HTTP 200.
10. Repeated requests demonstrated traffic distribution across application pods.

## 12. Expected Result

The project provides an automated GitOps-based application deployment process.

Developer Push
    -> GitHub Actions
    -> Java Build and Test
    -> Docker Image Build
    -> Amazon ECR
    -> GitOps Repository Update
    -> Argo CD Auto-Sync
    -> Amazon EKS Deployment
    -> Application Load Balancer
    -> User Browser

The implementation demonstrates an end-to-end automated CI/CD and GitOps deployment architecture using AWS, Docker, Kubernetes, GitHub Actions, and Argo CD.
