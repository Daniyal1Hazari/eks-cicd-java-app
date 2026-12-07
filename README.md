# AWS EKS Java Application – CI/CD & GitOps

A Spring Boot Java homepage application deployed on **Amazon Elastic Kubernetes Service (EKS)** using Docker, Amazon Elastic Container Registry (ECR), GitHub Actions, and Argo CD GitOps.

This project demonstrates an automated end-to-end CI/CD and GitOps workflow in which a developer's code push triggers application validation, Java build and testing, Docker image creation, publishing to private Amazon ECR, and an automated GitOps repository update. Argo CD then synchronizes the desired deployment state with Amazon EKS.

---

## Project Overview

The objective is to implement an automated, version-controlled deployment pipeline for a containerized Java application running on Kubernetes.

The application is maintained separately from the Kubernetes deployment configuration:

- **Application repository:** Java source code, Maven build, Dockerfile, and GitHub Actions CI/CD workflow.
- **GitOps repository:** Kubernetes manifests and Argo CD application configuration.

This separation keeps application development and deployment configuration independently version-controlled.

## Architecture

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
          +----------+-----------+
          |          |           |
          v          v           v
       Source      Maven       Docker
     Validation  Build/Test    Build
                                 |
                                 v
                       GitHub OIDC Authentication
                                 |
                                 v
                         Amazon ECR
                       Private Repository
                                 |
                                 v
                       Update Image Tag
                                 |
                                 v
                    GitOps GitHub Repository
                    eks-cicd-java-gitops
                                 |
                                 v
                              Argo CD
                                 |
                         Automated Sync
                                 |
                                 v
                         Amazon EKS
                                 |
                         Kubernetes
                                 |
                      Deployment (2 Replicas)
                                 |
                         ClusterIP Service
                                 |
                         Ingress / AWS ALB
                                 |
                                 v
                            End Users
```

## Technology Stack

| Category | Technology |
|---|---|
| Application | Java, Spring Boot |
| Build tool | Apache Maven |
| Containerization | Docker |
| Container registry | Amazon ECR |
| CI/CD | GitHub Actions |
| AWS authentication | GitHub Actions OIDC |
| Container orchestration | Kubernetes |
| Managed Kubernetes | Amazon EKS |
| GitOps | Argo CD |
| Deployment configuration | Kubernetes YAML, Kustomize |
| Cloud provider | Amazon Web Services |
| Load balancing | AWS Application Load Balancer |

## AWS Infrastructure

| Resource | Configuration |
|---|---|
| AWS Region | `ap-south-1` |
| EKS Cluster | `eks-project-cluster` |
| Kubernetes Version | `1.37` |
| VPC | `eks-project-vpc` |
| VPC CIDR | `10.0.0.0/16` |
| Node Group | `eks-project-nodegroup` |
| Worker Nodes | 2 × On-Demand `t3.medium` |
| Worker Node Storage | 20 GiB each |
| ECR Repository | `eks-cicd-java-app` |
| Kubernetes Namespace | `default` |
| Application Deployment | `java-homepage` |
| Application Replicas | 2 |
| Kubernetes Service | `java-homepage-service` |
| Argo CD Namespace | `argocd` |
| Argo CD Application | `java-homepage` |

## Repositories

### 1. Application Repository

**Current repository:** `eks-cicd-java-app`

[Open Application Repository](https://github.com/Daniyal1Hazari/eks-cicd-java-app)

Contains:

- Spring Boot Java application source code
- Maven build configuration
- Dockerfile and container build configuration
- GitHub Actions CI/CD workflow
- GitHub OIDC trust policy reference
- Amazon ECR permissions policy reference
- Application CI/CD documentation

### 2. GitOps Repository

**Repository:** `eks-cicd-java-gitops`

[Open GitOps Repository](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops)

Contains:

- Kubernetes Deployment manifest
- Kubernetes Service manifest
- Kubernetes Ingress manifest
- Kustomize configuration
- Argo CD application configuration
- GitOps deployment documentation

## CI/CD Pipeline

The GitHub Actions workflow is maintained at:

```text
.github/workflows/ci-cd.yml
```

The workflow consists of four main jobs:

### 1. Source Validation

- Checks out the application repository.
- Validates the source and project structure.
- Prepares the source for the build stage.

### 2. Java Build and Test

- Builds the Spring Boot application using Maven.
- Executes the configured tests.
- Verifies that the application can be packaged successfully.

### 3. Docker Build and Amazon ECR Push

- Builds the Docker image.
- Authenticates to AWS using GitHub Actions OIDC.
- Pushes the image to the private Amazon ECR repository.
- Uses the source commit SHA as the image tag.

### 4. GitOps Manifest Update

- Updates the application image reference in the GitOps repository.
- Commits the updated Kubernetes configuration.
- Enables Argo CD to detect the new desired state.

## Secure AWS Authentication Using GitHub OIDC

The GitHub Actions workflow uses OpenID Connect (OIDC) to assume the AWS IAM role:

```text
GitHubActions-EKS-ECR-Role
```

This approach provides temporary AWS credentials through AWS Security Token Service.

Security benefits:

- No long-lived AWS access keys stored in GitHub repository secrets.
- IAM trust policy restricts which GitHub repository and branch can assume the role.
- ECR permissions can be scoped to the application repository.
- CI image publishing is separated from Kubernetes deployment reconciliation.

## GitOps Deployment with Argo CD

Argo CD continuously monitors the configured GitOps repository and reconciles Kubernetes resources in Amazon EKS.

The Argo CD application is:

```text
java-homepage
```

Configured synchronization behavior:

- Automated synchronization
- Prune
- Self-heal

When GitHub Actions commits an updated image reference to the GitOps repository, Argo CD detects the change and deploys the desired application version to EKS.

## Application Deployment

| Configuration | Value |
|---|---|
| Deployment | `java-homepage` |
| Namespace | `default` |
| Replicas | 2 |
| Service | `java-homepage-service` |
| Service Type | ClusterIP |
| Service Port | 80 |
| Container Target Port | 8080 |
| External Access | AWS Application Load Balancer |

**Application URL:**

[Open the deployed Java Homepage](http://k8s-default-javahome-5e86e27f96-416661353.ap-south-1.elb.amazonaws.com)

## Deployment Verification

The following checks were completed during project validation:

| Verification | Recorded result |
|---|---|
| Kubernetes rollout | Successful |
| Application replicas | 2 running |
| Argo CD sync status | Synced |
| Argo CD health status | Healthy |
| Homepage version | Version 2.0 |
| ALB HTTP response | HTTP 200 |
| Requests tested | 10 successful requests |
| Pod distribution | Both application pods served requests |

### Argo CD Final Status

```text
c4bd4b0d9e991db32fc0edcbe498b12809780b87
|
Synced
|
Healthy
```

### Deployed Image Tag

```text
8e204c302e655ce7382fba23194ce2621ef9a9ea
```

### Useful Kubernetes Verification Commands

Check the deployment:

```bash
kubectl get deployment java-homepage -n default
```

Check application pods:

```bash
kubectl get pods -n default -o wide
```

Check the service:

```bash
kubectl get service java-homepage-service -n default
```

Check ingress:

```bash
kubectl get ingress -n default
```

Check rollout status:

```bash
kubectl rollout status deployment/java-homepage -n default
```

Check Argo CD application status:

```bash
kubectl get application java-homepage -n argocd
```

Display Argo CD revision and health:

```bash
kubectl get application java-homepage -n argocd -o jsonpath="{.status.sync.revision}{' | '}{.status.sync.status}{' | '}{.status.health.status}"
```

## Documentation

### Complete Project Documentation

[Download the Complete AWS EKS Java CI/CD & GitOps Documentation](docs/EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx)

The Word document provides a consolidated project reference covering:

- Architecture and component responsibilities
- CI/CD workflow explanation
- AWS IAM and GitHub OIDC concepts
- GitOps deployment process
- Kubernetes deployment and service configuration
- Verification and operational guidance

### Additional Documentation

```text
docs/
├── architecture/
│   └── application-ci-cd-architecture.md
├── ci-cd/
│   ├── github-actions-workflow.md
│   └── pipeline-explanation.md
├── aws-iam/
│   ├── github-actions-oidc-trust-policy.json
│   └── github-actions-ecr-permissions-policy.json
├── screenshots/
│   └── README.md
└── EKS-Java-CICD-GitOps-Complete-Code-and-IAM-Policies.docx
```

## Key DevOps Concepts Demonstrated

- End-to-end CI/CD automation
- GitOps-based Kubernetes deployment
- Container image versioning using Git commit SHA
- Private container image storage with Amazon ECR
- Secure AWS authentication using GitHub OIDC
- IAM least-privilege principles
- Kubernetes Deployments, Services, and Ingress
- Automated application reconciliation using Argo CD
- Application rollout and health verification
- Separation of application and deployment repositories

## Project Outcome

The project successfully demonstrates an automated delivery workflow:

**Developer Push → GitHub Actions → Maven Build and Test → Docker Build → Amazon ECR → GitOps Repository Update → Argo CD → Amazon EKS → AWS ALB → Java Homepage**

The final recorded deployment was successfully rolled out, with Argo CD reporting **Synced** and **Healthy**, and the application responding with HTTP 200 through the ALB.

---

## Author

**Daniyal Hazari**

- GitHub: [Daniyal1Hazari](https://github.com/Daniyal1Hazari)
- LinkedIn: [Daniyal Hazari](https://www.linkedin.com/in/daniyal-hazari-634433360/)

*This repository is maintained as a hands-on AWS, Kubernetes, CI/CD, and GitOps portfolio project.*
