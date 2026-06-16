# 🛠️ DevForge: Microservices-Based Collaboration Platform

DevForge is a modern, enterprise-grade open-source collaboration platform designed to connect software developers, project creators, and technical mentors. It enables team formation, role application, task/milestone tracking, automated developer reputation calculation, and mentor review management. 

Built using a **Spring Boot microservices architecture** and an **Angular 18 frontend**, the platform leverages **Apache Kafka** for event-driven synchronization, **Keycloak** for OAuth2/OIDC security, and the **Grafana Stack** (Loki, Prometheus, Tempo, Grafana) for full-lifecycle observability.

---

## 🏗️ Architecture & Component Overview

DevForge is split into independent microservices, each owning its database and communicating asynchronously via Kafka or synchronously via REST.

```mermaid
graph TD
    Client[Angular 18 Frontend] -->|REST / HTTP| Gateway[API Gateway :9000]
    
    %% Gateway Routing
    Gateway -->|Forward| UserService[User Service :8080]
    Gateway -->|Forward| ProjectService[Project Service :8081]
    Gateway -->|Forward| MatchingService[Matching Service :8082]
    Gateway -->|Forward| ContributionService[Contribution Service :8083]
    Gateway -->|Forward| MentorshipService[Mentorship Service :8084]

    %% Databases
    UserService -->|JPA / JDBC| MySQL[(MySQL - user_service)]
    ContributionService -->|JPA / JDBC| MySQL
    MentorshipService -->|JPA / JDBC| MySQL
    ProjectService -->|MongoDB Driver| MongoDB[(MongoDB)]
    MatchingService -->|MongoDB Driver| MongoDB

    %% Event Broker
    UserService -.->|Publish user-profile-events| Kafka[(Apache Kafka)]
    ProjectService -.->|Publish project-events & project-application-events| Kafka
    ContributionService -.->|Publish reputation-events| Kafka
    
    Kafka -.->|Consume reputation-events| UserService
    Kafka -.->|Consume user-profile-events| MatchingService
    Kafka -.->|Consume project-events| MatchingService
    Kafka -.->|Consume user-profile-events & project-application-events| NotificationService[Notification Service :8085]

    %% Notifications & Identity
    NotificationService -->|SMTP| Mailtrap[Mailtrap SMTP]
    Gateway -.->|OAuth2 / JWT| Keycloak[Keycloak Identity Provider :8181]
```

### Core Microservices

| Service Name | Port | Database | Primary Responsibility / Tech Details |
| :--- | :---: | :--- | :--- |
| **API Gateway** | `9000` | — | Entry point for clients. Uses **Spring Cloud Gateway MVC**, **Resilience4J** (circuit breakers, rate limiting, retries), and integrates with Keycloak to validate JWTs. Extracts user credentials and passes them to downstream services via `X-User-Id`, `X-User-Name`, and `X-User-Email` headers. |
| **User Service** | `8080` | MySQL | Manages user profiles, developer skills, availability, and reputation scores. Listens to Kafka topic `reputation-events` to reward/penalize user karma based on task contributions. |
| **Project Service** | `8081` | MongoDB | Manages projects, required developer roles, and application statuses. Publishes `project-events` and `project-application-events` to Kafka. |
| **Matching Service** | `8082` | MongoDB | Analyzes skills and availability to recommend projects to developers or developers to open roles. Uses MongoDB read-models synchronized via Kafka. |
| **Contribution Service** | `8083` | MySQL | Manages project delivery via Milestones and Tasks. Once tasks are marked completed and approved, it publishes `reputation-events` to Kafka to increase the assigned developer's reputation points. |
| **Mentorship Service** | `8084` | MySQL | Handles registration for mentors, client request matches, and formal project reviews. |
| **Notification Service** | `8085` | — | Background processor. Consumes Kafka notifications to trigger automated notification emails via SMTP (configured for Mailtrap). |

---

## 🛠️ Technology Stack

* **Core Framework:** Spring Boot 3.2.4, Spring Cloud (Gateway, Config)
* **Frontend:** Angular 18, TailwindCSS / Custom CSS, `angular-auth-oidc-client`
* **Databases:** MySQL 8.x, MongoDB 7.x
* **Event Streaming:** Apache Kafka (Confluent Schema Registry, Kafka UI)
* **Security & IAM:** Keycloak (OAuth2, OpenID Connect)
* **Observability:** Prometheus (Metrics), Grafana Loki (Logs), Grafana Tempo (Distributed Tracing), Grafana (Dashboard panels)
* **CI/CD & Deploy:** Docker Compose, Kubernetes (Kind, Helm)

---

## ⚡ Quick Start: Running via Docker Compose

To run the entire ecosystem locally using Docker Compose, follow these steps.

### Prerequisites
* **Java 21 JDK**
* **Node.js (v18+)** and **npm**
* **Docker Desktop**

---

### Step 1: Spin up the Infrastructure
From the `/microservices` directory, run Docker Compose to bootstrap databases, messaging, and telemetry containers:
```shell
docker compose up -d
```
Verify all helper services are up:
* **Keycloak:** http://localhost:8181 (Admin: `admin` / `admin`)
* **Kafka UI:** http://localhost:8086
* **Grafana:** http://localhost:3000 (No authentication needed for local read)
* **Prometheus:** http://localhost:9090
* **Mailtrap:** Ensure your Mailtrap dashboard credentials match those in `notification-service/src/main/resources/application.properties`

---

### Step 2: Build and Package Microservices
To build the backend services, execute the Maven wrapper lifecycle from the `/microservices` directory:
```shell
mvn clean package -DskipTests
```
*Optional: To build microservice images directly to Docker Hub, use:*
```shell
mvn spring-boot:build-image -DdockerPassword=<your-docker-password>
```

---

### Step 3: Run the Backend Services
Run each service in your favorite IDE or via command line using the Spring Boot Maven Plugin:
```shell
# Spin up the Gateway
mvn -pl api-gateway spring-boot:run

# Spin up core services
mvn -pl user-service spring-boot:run
mvn -pl project-service spring-boot:run
mvn -pl matching-service spring-boot:run
mvn -pl contribution-service spring-boot:run
mvn -pl mentorship-service spring-boot:run
mvn -pl notification-service spring-boot:run
```

---

### Step 4: Run the Frontend App
Navigate to the `frontend/` directory, install dependencies, and start the development server:
```shell
cd frontend
npm install
npm run start
```
The application will launch on **http://localhost:4200**.

When accessing the UI, you will be redirected to Keycloak (`http://localhost:8181`) for login. You can log in using credentials pre-configured in Keycloak or create a new user via the admin panel.

---

## ☸️ Production Deployment: Kubernetes (Kind Cluster)

If you prefer deploying the microservices structure inside a Kubernetes environment, configurations are ready under `/k8s`.

### 1. Spin up the Local Cluster
Create the Kind Kubernetes cluster and pre-load core Docker images:
```shell
./k8s/kind/create-kind-cluster.sh
```

### 2. Deploy Infrastructure Manifests
Apply the database, cache, identity, and broker deployments:
```shell
kubectl apply -f k8s/manifests/infrastructure.yaml
```
*(Ensure all pods are in `Running` or `Completed` state before proceeding)*

### 3. Deploy Application Manifests
Deploy DevForge microservices and the Angular frontend:
```shell
kubectl apply -f k8s/manifests/applications.yaml
```

### 4. Port Forwarding
To access the services locally from the cluster:
* **API Gateway:** `kubectl port-forward svc/gateway-service 9000:9000`
* **Keycloak Console:** `kubectl port-forward svc/keycloak 8181:8080`
* **Grafana Dashboard:** `kubectl port-forward svc/grafana 3000:3000`

---

## 📊 Observability & Monitoring

The platform provides complete observability. By navigating to **Grafana (http://localhost:3000)**, you can access logs, metrics, and traces:

1. **Grafana Loki (Centralized Logging):** Downstream microservices send structured application logs directly to Loki. You can query logs by service using the LogQL inspector.
2. **Prometheus (Metrics Collection):** Scrapes Spring Boot Actuator endpoints for runtime JVM status, HTTP request latency, Kafka lag, and circuit-breaker states.
3. **Grafana Tempo (Distributed Tracing):** Using Spring Observability (Micrometer Tracing), requests entering the API Gateway generate a `traceId` which is propagated across services. Tracing visualization is integrated into Grafana to pinpoint latency bottlenecks.

---

## 🔐 Gateway Authentication Flow
1. The client logs in via **Keycloak** OAuth2 Flow.
2. The Angular app includes the JWT in the `Authorization: Bearer <token>` header of every request directed at the API Gateway (`:9000`).
3. The API Gateway intercepts the request, validates the signature, and decodes the JWT claims.
4. The Gateway routes the request to downstream services after appending user context headers:
   * `X-User-Id`: The unique user identifier (`sub`).
   * `X-User-Name`: The registered profile username.
   * `X-User-Email`: User's primary email.
5. Downstream services read these headers (`@RequestHeader("X-User-Id")`) to execute authenticated operations, eliminating the need to parse token contexts individually.

---

## 🤝 Contribution Event Flow

```mermaid
sequenceDiagram
    autonumber
    Developer->>Gateway: Complete Task Request
    Gateway->>Contribution Service: PUT /api/contributions/tasks/{id}/status (COMPLETED)
    Contribution Service->>Contribution Service: Approve Task
    Contribution Service->>Kafka: Publish ReputationEvent (Reputation +50)
    Kafka->>User Service: Consume ReputationEvent
    User Service->>MySQL: Update Reputation Score for User
    User Service-->>Developer: Reputation Updated Alert
```

---

## 📜 License
This project is licensed under the Apache 2.0 License. See the LICENSE file for details.
