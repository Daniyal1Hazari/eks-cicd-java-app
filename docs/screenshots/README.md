
# AWS EKS Java CI/CD and GitOps Project - Screenshots

## 1. Purpose

This directory contains visual evidence of the implementation, automation, deployment, and verification of the AWS EKS Java Homepage CI/CD and GitOps project.

The screenshots provide evidence of the working project and help reviewers understand the complete deployment workflow.

## 2. Project Overview

The project demonstrates an automated application delivery process using:

- GitHub Actions for CI/CD automation.
- Maven for Java build and testing.
- Docker for container image creation.
- Amazon ECR for private image storage.
- GitHub OIDC for secure AWS authentication.
- Amazon EKS for Kubernetes orchestration.
- Argo CD for GitOps-based continuous delivery.
- AWS Application Load Balancer for application access and traffic distribution.

## 3. Recommended Screenshot Evidence

Save screenshots in this directory using the suggested filenames below.

### 3.1 GitHub Repository and Source Code

| Suggested filename | Evidence |
|---|---|
| `01-github-source-repository.png` | Application repository overview |
| `02-java-application-source.png` | Java homepage application source |
| `03-dockerfile.png` | Application Dockerfile |
| `04-github-actions-workflow.png` | CI/CD workflow YAML |

### 3.2 GitHub Actions CI/CD Pipeline

| Suggested filename | Evidence |
|---|---|
| `05-github-actions-success.png` | Successful GitHub Actions workflow |
| `06-source-validation-job.png` | Source validation job |
| `07-java-build-test-job.png` | Java build and test job |
| `08-docker-ecr-push-job.png` | Docker build and ECR publishing job |
| `09-gitops-update-job.png` | GitOps repository update job |

### 3.3 AWS IAM and Amazon ECR

| Suggested filename | Evidence |
|---|---|
| `10-github-oidc-iam-role.png` | GitHub Actions IAM role |
| `11-ecr-image-repository.png` | Amazon ECR repository |
| `12-ecr-image-tag.png` | Published application image and commit-based tag |

### 3.4 Amazon EKS and Kubernetes

| Suggested filename | Evidence |
|---|---|
| `13-eks-cluster-overview.png` | EKS cluster overview |
| `14-eks-worker-nodes.png` | Worker nodes in the node group |
| `15-kubernetes-deployment.png` | Java homepage Deployment |
| `16-kubernetes-pods.png` | Two running application pods |
| `17-kubernetes-service.png` | ClusterIP Service |
| `18-kubernetes-ingress.png` | Ingress configuration and ALB integration |
| `19-kubernetes-rollout-success.png` | Successful Deployment rollout |

### 3.5 GitOps and Argo CD

| Suggested filename | Evidence |
|---|---|
| `20-gitops-repository.png` | GitOps repository overview |
| `21-kubernetes-manifests.png` | Kubernetes deployment manifests |
| `22-argocd-application.png` | Argo CD application overview |
| `23-argocd-synced-healthy.png` | Application showing Synced and Healthy |
| `24-argocd-git-revision.png` | Deployed Git revision |

### 3.6 Application and Load Balancing

| Suggested filename | Evidence |
|---|---|
| `25-application-homepage.png` | Application homepage in browser |
| `26-application-version-2.png` | Updated Version 2.0 homepage |
| `27-alb-endpoint.png` | Application accessed through ALB |
| `28-load-balancing-verification.png` | Requests demonstrating responses from both pods |

## 4. Final Deployment Evidence

The following details describe the completed project deployment.

| Component | Verified project configuration |
|---|---|
| AWS Region | `ap-south-1` |
| EKS Cluster | `eks-project-cluster` |
| Node Group | `eks-project-nodegroup` |
| Kubernetes Deployment | `java-homepage` |
| Namespace | `default` |
| Replicas | `2` |
| Kubernetes Service | `java-homepage-service` |
| Argo CD Application | `java-homepage` |
| Argo CD Version | `v3.6.4` |
| Application Version | `2.0` |
| Load Balancer | AWS Application Load Balancer |

### Argo CD verification

Final recorded synchronization status:

- Sync Status: `Synced`
- Health Status: `Healthy`
- Git revision: `c4bd4b0d9e991db32fc0edcbe498b12809780b87`

### Application image

Amazon ECR repository:

`769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app`

Verified application image tag:

`8e204c302e655ce7382fba23194ce2621ef9a9ea`

### Kubernetes rollout

The application Deployment successfully rolled out with two running replicas distributed across the two private worker nodes.

### Application verification

- Application accessible through the ALB endpoint.
- Browser displayed the updated Version 2.0 homepage.
- Repeated requests returned HTTP 200.
- Responses were observed from both application pods.

## 5. Screenshot Guidelines

Before uploading screenshots:

1. Capture the actual project implementation.
2. Keep relevant resource names and status information visible.
3. Use clear, readable screenshots.
4. Avoid duplicate or unrelated screenshots.
5. Use the suggested filenames for consistency.
6. Do not modify screenshots in a way that misrepresents actual results.

## 6. Security and Privacy

Never upload screenshots containing:

- AWS access keys or secret access keys.
- GitHub personal access tokens.
- Passwords or private credentials.
- Kubernetes tokens or kubeconfig credentials.
- Sensitive environment variables.
- Private application data.

Account identifiers, public repository information, and public application endpoints should be reviewed before publication.

## 7. Uploading Screenshots to GitHub

To upload screenshots:

1. Open this `docs/screenshots/` directory in GitHub.
2. Click **Add file → Upload files**.
3. Select the screenshots from your computer.
4. Check the uploaded filenames.
5. Commit the changes directly to the `main` branch.

GitHub will display the screenshots in this directory.

## 8. Final Note

These screenshots are intended to demonstrate the implementation and successful verification of the complete AWS EKS CI/CD and GitOps project.

Only upload evidence that has actually been captured and verified. The recommended filenames are an evidence checklist, not a claim that all screenshots are already present.
