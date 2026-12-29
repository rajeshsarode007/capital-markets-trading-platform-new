# Capital Markets Trading Platform — Trading Service

A portfolio-grade Spring Boot microservice demonstrating a realistic DevOps delivery workflow:
GitHub → Jenkins → Maven/tests → SonarQube → Docker/Trivy → Amazon ECR → GitOps/ArgoCD → Amazon EKS.

> Learning project only. It is not an exchange, broker, financial advice system, or production-ready trading engine. It uses a simple order API and PostgreSQL persistence. Do not use real customer or financial data.

## Architecture

- `trading-service`: Spring Boot REST API for creating and retrieving buy/sell orders.
- PostgreSQL: persistent order storage.
- Docker: application container.
- Helm: Kubernetes deployment, service, probes and configuration.
- Jenkins: CI and image publishing.
- Argo CD: continuous delivery from a separate GitOps repository.
- Prometheus: optional metrics scraping through Spring Boot Actuator.

## Repository layout

```text
capital-markets-trading-platform/
├── trading-service/           # Java/Spring Boot application
├── helm/trading-service/      # Helm chart
├── jenkins/Jenkinsfile        # CI and ECR publishing
├── argocd/application.yaml    # Argo CD Application example
├── docker-compose.yml         # Local PostgreSQL + service
├── .dockerignore
└── .gitignore
```

## 1. Run locally

Requirements: Java 17+, Maven 3.9+, Docker Compose.

```bash
docker compose up --build
```

API: `http://localhost:8080`; health: `http://localhost:8080/actuator/health`.

Create an order:

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"CUST-1001","symbol":"INFY","side":"BUY","quantity":10,"limitPrice":1450.50}'
```

List orders:

```bash
curl http://localhost:8080/api/v1/orders
curl http://localhost:8080/api/v1/orders/<order-id>
```

## 2. Push to GitHub

Create an empty GitHub repository, then from this directory:

```bash
git init
git add .
git commit -m "Initial Capital Markets Trading Service"
git branch -M main
git remote add origin https://github.com/<YOUR_ORG>/capital-markets-trading-platform.git
git push -u origin main
```

Never commit AWS keys, passwords, `.env` files, kubeconfig files, Terraform state or real customer data.

## 3. AWS prerequisites

This project assumes you already have an EKS cluster, an ECR repository and a working `kubectl` context. Verify:

```bash
aws sts get-caller-identity
aws eks update-kubeconfig --region ap-south-1 --name <YOUR_EKS_CLUSTER>
kubectl get nodes
aws ecr describe-repositories --region ap-south-1
```

Create an ECR repository if needed:

```bash
aws ecr create-repository \
  --repository-name trading-service \
  --image-tag-mutability IMMUTABLE \
  --image-scanning-configuration scanOnPush=true \
  --region ap-south-1
```

The EKS worker-node role (or the configured image-pull identity) must be allowed to pull from ECR. Do not put AWS access keys in Kubernetes manifests.

## 4. Build and push manually (first deployment)

```bash
export AWS_REGION=ap-south-1
export AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
export ECR_REPO=trading-service
export IMAGE_TAG=$(git rev-parse --short HEAD)
export ECR_URI=${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO}

aws ecr get-login-password --region "$AWS_REGION" | \
  docker login --username AWS --password-stdin \
  "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

docker build -t "${ECR_URI}:${IMAGE_TAG}" ./trading-service
docker push "${ECR_URI}:${IMAGE_TAG}"
```

Deploy with Helm:

```bash
helm upgrade --install trading-service ./helm/trading-service \
  --namespace capital-markets --create-namespace \
  --set image.repository="$ECR_URI" \
  --set image.tag="$IMAGE_TAG" \
  --set database.host="<YOUR_RDS_ENDPOINT>" \
  --set database.name="capitalmarkets"
```

Before using RDS, create the database and a least-privilege application user, store credentials in AWS Secrets Manager, and expose them to the pod using an approved secrets integration (for example, External Secrets Operator or Secrets Store CSI Driver). This chart expects a Kubernetes Secret named `trading-service-db` with keys `username` and `password`. Do not put database passwords in Helm values or Git.

For a quick isolated lab only, you can run PostgreSQL locally using Docker Compose. Do not expose PostgreSQL publicly.

## 5. Verify the deployment

```bash
kubectl get pods -n capital-markets
kubectl get svc -n capital-markets
kubectl rollout status deployment/trading-service -n capital-markets
kubectl logs deployment/trading-service -n capital-markets --tail=100
kubectl port-forward svc/trading-service 8080:80 -n capital-markets
curl http://localhost:8080/actuator/health
```

In another terminal, create a test order using the curl example above.

## 6. Jenkins setup

Create a Jenkins Pipeline job pointing to this repository and configure:
- `AWS_REGION` (e.g. `ap-south-1`)
- `AWS_ACCOUNT_ID`
- `ECR_REPOSITORY` (`trading-service`)
- `ECR_REGISTRY` (`<account-id>.dkr.ecr.<region>.amazonaws.com`)
- `SONARQUBE_ENV` (Jenkins SonarQube server configuration name)
- AWS authentication through an instance profile, workload identity or Jenkins credentials integration.

The Jenkins agent needs Git, Java 17, Maven, Docker, AWS CLI and Trivy. Configure SonarQube in Jenkins. The sample Jenkinsfile publishes an immutable Git-SHA image to ECR. Adapt the GitOps update stage to your separate GitOps repository and credentials; the sample deliberately does not store credentials.

## 7. GitOps / Argo CD

Recommended industry pattern: keep application source and deployment configuration in separate repositories. Copy `helm/trading-service` into your GitOps repository and update the `repoURL` and `targetRevision` in `argocd/application.yaml`. Apply it:

```bash
kubectl apply -f argocd/application.yaml
argocd app get trading-service
argocd app sync trading-service
```

For subsequent releases, CI should update the image tag in the GitOps repository; Argo CD reconciles that desired state into EKS. Avoid having Jenkins and Argo CD both mutate the same Kubernetes Deployment.

## 8. Production-hardening checklist

- Use HTTPS with ACM and an AWS Load Balancer Controller-managed Ingress.
- Use private EKS nodes and private RDS subnets; restrict security groups to required sources and ports.
- Use IAM roles for service accounts / EKS Pod Identity where appropriate; no static AWS keys.
- Store DB credentials in Secrets Manager and rotate them.
- Add authentication/authorization (OIDC/OAuth2), request validation, rate limiting and audit logging.
- Add idempotency keys, order lifecycle/state-machine rules, concurrency controls and durable event processing before modelling real order workflows.
- Use multiple replicas, PodDisruptionBudget, autoscaling, resource requests/limits and topology spread constraints.
- Add integration tests, quality gates, dependency scanning, image signing/provenance and approval gates.
- Configure backups, restore tests, alarms, SLOs, dashboards and incident runbooks.
- Use a multi-AZ database configuration and test recovery/failover for production workloads.

## 9. Interview explanation

"This is a learning implementation of a Capital Markets Trading Service. Developers push Java changes to GitHub. Jenkins checks out the code, runs Maven tests and SonarQube analysis, builds and scans a Docker image, then publishes an immutable image tag to ECR. The deployment repository is updated with that tag, and Argo CD reconciles the Helm release into EKS. The service persists orders in PostgreSQL. I verify rollout health, pod readiness, application logs and metrics after deployment."

Be clear about which parts you personally implemented and which are planned extensions.
