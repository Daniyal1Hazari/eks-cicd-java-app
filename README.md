# AWS EKS Java Application – CI/CD & GitOps Project

**End-to-End Automated Deployment Using GitHub Actions, Docker, Amazon ECR, Amazon EKS and Argo CD**

| Project Detail | Configuration |
|---|---|
| Source Repository | [eks-cicd-java-app](https://github.com/Daniyal1Hazari/eks-cicd-java-app) |
| GitOps Repository | [eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops) |
| Default Branch | `main` |
| AWS Region | `ap-south-1` |
| Runtime | Java 21 |
| Application Framework | Spring Boot |
| Container Platform | Docker |
| Container Registry | Amazon ECR |
| Kubernetes Platform | Amazon EKS |
| GitOps Controller | Argo CD |

---

## 1. Project Overview

This project demonstrates an end-to-end automated CI/CD and GitOps deployment of a Java Spring Boot homepage application on Amazon Elastic Kubernetes Service (EKS).

The solution integrates GitHub Actions, Docker, Amazon Elastic Container Registry (ECR), Kubernetes and Argo CD to automate the application delivery process.

Whenever a developer pushes application changes to the `main` branch of the source repository, GitHub Actions automatically validates the project, builds and tests the Java application, creates a Docker image, and publishes it to a private Amazon ECR repository.

After successfully publishing the image, the pipeline updates the image tag in a separate GitOps repository. Argo CD continuously monitors that repository, detects the updated Kubernetes configuration and synchronizes the desired application state with the EKS cluster.

This establishes an automated source-code-to-deployment workflow without requiring manual image building, image publishing, Kubernetes manifest updates or routine deployment commands.

The application runs with two Kubernetes replicas and is exposed externally through an AWS Application Load Balancer.

## 2. Project Objectives

- Build and deploy a Java 21 Spring Boot application on Amazon EKS.
- Automate application validation, compilation and testing using GitHub Actions.
- Build Docker images and publish them to a private Amazon ECR repository.
- Authenticate GitHub Actions to AWS securely using OpenID Connect (OIDC).
- Separate application source code from Kubernetes deployment configuration.
- Automate GitOps repository updates with every successful application image push.
- Use Argo CD for continuous monitoring and synchronization of Kubernetes manifests.
- Deploy two application replicas across separate EKS worker nodes.
- Expose the application externally using AWS Application Load Balancer.
- Demonstrate automated application updates through a source-code push.

## 3. Architecture Overview

The project follows a two-repository architecture:

**Application Source Repository**
- Contains Java application source code, Maven configuration, Dockerfile and GitHub Actions workflow.
- Responsible for application validation, build, testing, Docker image creation and publishing.
- Automatically updates the GitOps repository with the newly generated image tag.

**GitOps Repository**
- Contains Kubernetes Deployment, Service, Ingress and Kustomize configuration.
- Maintains the desired deployment configuration.
- Monitored by Argo CD for automatic synchronization with Amazon EKS.

### End-to-End Architecture

```text
                 DEVELOPER
                     |
                     | Push Code to main
                     v
       +-----------------------------+
       | GitHub Source Repository    |
       | eks-cicd-java-app           |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | GitHub Actions CI/CD        |
       |                             |
       | 1. Source Validation        |
       | 2. Java 21 Build & Tests    |
       | 3. AWS OIDC Authentication |
       | 4. ECR Authentication       |
       | 5. Docker Image Build       |
       | 6. Push Image to ECR        |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | Amazon ECR                  |
       | Private Docker Image        |
       | Tag: Git Commit SHA         |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | GitOps Repository           |
       | eks-cicd-java-gitops        |
       | Update Kubernetes Image Tag |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | Argo CD                     |
       | Detect Git Changes          |
       | Automatic Sync              |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | Amazon EKS Cluster          |
       | eks-project-cluster         |
       |                             |
       | Kubernetes Deployment       |
       | 2 Java Application Pods     |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | Kubernetes Service          |
       | ClusterIP                   |
       +-----------------------------+
                     |
                     v
       +-----------------------------+
       | AWS Application Load        |
       | Balancer (ALB)              |
       +-----------------------------+
                     |
                     v
               END USERS
```

## 4. Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Application Framework | Spring Boot |
| Build Automation | Apache Maven |
| Version Control | Git and GitHub |
| CI/CD Automation | GitHub Actions |
| Containerization | Docker |
| Container Registry | Amazon ECR |
| Cloud Platform | AWS |
| Kubernetes | Amazon EKS |
| GitOps | Argo CD |
| Kubernetes Configuration | YAML and Kustomize |
| AWS Authentication | GitHub OIDC and IAM |
| External Access | AWS Application Load Balancer |

## 5. CI/CD Pipeline Workflow

The GitHub Actions workflow is maintained in:

`.github/workflows/ci.yml`

The pipeline consists of four jobs.

### Stage 1 – Source Code Validation

- Checks out the application repository.
- Validates the presence of essential project files.
- Confirms that the Maven project, Dockerfile, Maven wrapper and homepage are available.

### Stage 2 – Java Build and Testing

- Configures Java 21 using Eclipse Temurin.
- Enables Maven dependency caching.
- Executes the Maven wrapper.
- Builds the application and runs automated tests.

Command:

```bash
./mvnw -B clean verify
```

### Stage 3 – Docker Build and Amazon ECR Push

This stage runs only for pushes to the `main` branch after successful validation and testing.

- Authenticates to AWS using GitHub OIDC.
- Assumes the configured AWS IAM role.
- Authenticates Docker to Amazon ECR.
- Builds the application Docker image.
- Tags the image using the Git commit SHA.
- Pushes the image to the private ECR repository.

### Stage 4 – GitOps Repository Update

- Checks out the separate GitOps repository.
- Updates the Kubernetes image tag in `kubernetes/kustomization.yaml`.
- Commits and pushes the updated configuration.
- Provides the change that Argo CD detects and deploys.

**Pull request behavior:** Pull requests targeting `main` execute source validation and Java build/test jobs. Docker image publishing and GitOps updates are restricted to pushes.

## 6. GitOps Continuous Deployment

Argo CD manages the continuous deployment portion of the project.

It monitors the GitOps repository:

`Daniyal1Hazari/eks-cicd-java-gitops`

Configuration:
- Branch: `main`
- Manifest path: `kubernetes`
- Application: `java-homepage`
- Namespace: `default`
- Automated synchronization: Enabled
- Pruning: Enabled
- Self-healing: Enabled

When GitHub Actions updates the image tag in the GitOps repository, Argo CD detects the change and synchronizes the Kubernetes resources with the EKS cluster.

GitHub Actions does not directly deploy the application using `kubectl`. Argo CD performs the GitOps synchronization.

## 7. AWS Infrastructure and Deployment Configuration

| Component | Deployed Configuration |
|---|---|
| AWS Account | `769455123537` |
| AWS Region | `ap-south-1` |
| EKS Cluster | `eks-project-cluster` |
| Kubernetes Version | `1.37` |
| Managed Node Group | `eks-project-nodegroup` |
| Worker Node Instance Type | `t3.medium` |
| Worker Nodes | 2 On-Demand nodes |
| Availability Zones | `ap-south-1a`, `ap-south-1b` |
| Application Deployment | `java-homepage` |
| Kubernetes Namespace | `default` |
| Application Replicas | 2 |
| Kubernetes Service | `java-homepage-service` |
| Service Type | ClusterIP |
| Application Container Port | `8080` |
| Service Port | `80` |
| Ingress | AWS ALB |
| Argo CD Namespace | `argocd` |
| Argo CD Version | `3.6.4` |

### Amazon ECR

Private repository:

`769455123537.dkr.ecr.ap-south-1.amazonaws.com/eks-cicd-java-app`

Each published image uses the corresponding Git commit SHA as its image tag, providing traceability between application source changes and deployed container versions.

### Application Load Balancer

The application is exposed through an internet-facing AWS Application Load Balancer using Kubernetes Ingress.

**Application URL:**

[Open Java Spring Boot Application](http://k8s-default-javahome-5e86e27f96-416661353.ap-south-1.elb.amazonaws.com)

## 8. Security and Access Management

The project uses AWS IAM and GitHub OIDC to avoid storing long-lived AWS access keys in GitHub Actions.

### GitHub Actions OIDC

- GitHub Actions obtains an OIDC identity token.
- AWS STS validates the token against the configured IAM OIDC provider and role trust relationship.
- The workflow assumes the `GitHubActions-EKS-ECR-Role`.
- The role's permissions allow the workflow to authenticate and publish images to the designated ECR repository.

**IAM Role:**

`arn:aws:iam::769455123537:role/GitHubActions-EKS-ECR-Role`

### GitHub Repository Access

The source workflow uses a GitHub Actions secret named `GITOPS_TOKEN` to access and update the GitOps repository.

The token should be restricted to the GitOps repository with the minimum required Contents read/write permissions.

### Other AWS Security Components

The following are separate from the GitHub Actions IAM role:

- EKS cluster IAM role.
- EKS managed worker-node IAM role.
- AWS Load Balancer Controller IAM role and permissions.

Their live IAM configurations should be verified independently in AWS.

## 9. Deployment Validation and Project Results

The completed deployment was verified through the following outcomes:

| Validation | Recorded Result |
|---|---|
| GitHub Actions pipeline | Four jobs completed |
| Java build and tests | Successful |
| Docker image publishing | Image pushed to private ECR |
| GitOps repository | Image tag updated |
| Argo CD synchronization | Synced |
| Argo CD health | Healthy |
| Kubernetes Deployment | Successful rollout |
| Application replicas | 2 running pods |
| Worker node placement | Separate worker nodes |
| Application homepage | Version 2.0 displayed |
| ALB HTTP response | HTTP 200 |
| Backend verification | Requests reached both pods |

The application includes backend identity response headers to help verify which pod, pod IP and worker node handled a request.

Repeated requests through the ALB returned HTTP 200 and demonstrated traffic reaching both application pods. This does not imply strict alternating round-robin behavior on every request.

## 10. Project Benefits

- Fully automated application delivery from source-code push to Kubernetes deployment.
- Separation of CI and CD responsibilities.
- Secure AWS authentication without long-lived AWS access keys.
- Private container image storage in Amazon ECR.
- Git-based deployment configuration and change tracking.
- Automated Kubernetes synchronization through Argo CD.
- Consistent and repeatable deployment process.
- Two-replica application deployment across separate worker nodes.
- Improved traceability through Git commit-based Docker image tags.
- Demonstrates practical AWS, Kubernetes, CI/CD and GitOps implementation skills.

## 11. Important Project Links

| Resource | Link |
|---|---|
| Application Source Repository | [GitHub – eks-cicd-java-app](https://github.com/Daniyal1Hazari/eks-cicd-java-app) |
| GitOps Repository | [GitHub – eks-cicd-java-gitops](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops) |
| GitHub Actions Workflow | [ci.yml](https://github.com/Daniyal1Hazari/eks-cicd-java-app/blob/main/.github/workflows/ci.yml) |
| Application README | [Source README](https://github.com/Daniyal1Hazari/eks-cicd-java-app/blob/main/README.md) |
| GitOps README | [GitOps README](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops/blob/main/README.md) |
| Kubernetes Deployment | [deployment.yaml](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops/blob/main/kubernetes/deployment.yaml) |
| Kubernetes Service | [service.yaml](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops/blob/main/kubernetes/service.yaml) |
| Kubernetes Ingress | [ingress.yaml](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops/blob/main/kubernetes/ingress.yaml) |
| Kustomize Configuration | [kustomization.yaml](https://github.com/Daniyal1Hazari/eks-cicd-java-gitops/blob/main/kubernetes/kustomization.yaml) |
| Live Application | [Open Application](http://k8s-default-javahome-5e86e27f96-416661353.ap-south-1.elb.amazonaws.com) |

## 12. Conclusion

This project successfully demonstrates an automated CI/CD and GitOps implementation for deploying a Java Spring Boot application on Amazon EKS.

By integrating GitHub Actions, Docker, Amazon ECR, AWS IAM OIDC, Kubernetes and Argo CD, the solution automates the complete application delivery process, from source-code changes to deployment in the Kubernetes cluster.

The two-repository design separates application development from deployment configuration, while Argo CD ensures that the EKS environment continuously reflects the desired state stored in Git.

The completed implementation demonstrates practical experience with AWS cloud infrastructure, containerization, Kubernetes orchestration, CI/CD automation, IAM security and GitOps-based continuous deployment.

**Final Outcome:** An operational Java application deployed on Amazon EKS through an automated GitHub Actions and Argo CD GitOps pipeline.
