# Ticket Service — Local dev & deployment guide

This README explains how to build, run and troubleshoot the ticket-service locally (Docker Compose) and how to apply the provided Kubernetes manifests for future migration.

Primary files to reference:
- `src/main/java/com/ticketing/` — application code (controllers, services, repositories, models)
- `src/main/resources/application.properties` — development config (H2)
- `src/main/resources/application-prod.properties` — production config (MySQL/Redis)
- `data.sql` — sample data loaded in dev
- `Dockerfile`, `.dockerignore` — container build
- `docker-compose.yml` — local environment (app, nginx, redis)
- `docker/nginx.conf` — nginx caching rules
- `k8s/*` — Kubernetes manifests (namespace, configmap, deployments, services)

## Prerequisites
- Java 17 and Maven
- Docker (Desktop) and docker-compose (v2+), or `docker compose` command
- kubectl and a local Kubernetes cluster (minikube, kind) if you plan to apply `k8s/` manifests

## Quick local run (recommended)
1. Build the executable jar (optional — the Dockerfile also builds the jar):

```bash
mvn clean package
```

2. Build the Docker image locally:

```bash
# From repo root
docker build -t ticket-service:local .
```

3. Start the local environment (nginx reverse-proxy + app + redis):

```bash
docker compose up --build
```

4. Access the service through nginx (public port 8080):

```bash
curl http://localhost:8080/api/events
curl http://localhost:8080/api/events/1
curl http://localhost:8080/api/tickets/event/1
```

Notes:
- The compose setup maps the app container's 8080 to host 8081. Nginx listens on host 8080 and proxies to the app internally.
- The project defaults to an in-memory H2 database for development. Production settings are in `application-prod.properties` and are activated with `--spring.profiles.active=prod`.

## Build and push image to a registry
If deploying to Kubernetes or a remote environment you need a registry.

```bash
# Tag the local image for Docker Hub (example)
docker tag ticket-service:local your-dockerhub-username/ticket-service:1.0.0
docker push your-dockerhub-username/ticket-service:1.0.0
```

If using a private registry, replace the image name and login accordingly. Update `k8s/*` manifests to reference the pushed image.

## Kubernetes (minikube / kind / cluster)
1. Build and push the image to a registry reachable by the cluster, or load it into minikube/kind.

minikube example (load local image):

```bash
# build locally
docker build -t ticket-service:local .
# load into minikube
minikube image load ticket-service:local
```

2. Apply manifests:

```bash
kubectl apply -k k8s/
```

3. Get the external endpoint for `ticket-service-nginx` (if `LoadBalancer` type):

```bash
kubectl get svc -n ticketing
# for minikube:
minikube service ticket-service-nginx -n ticketing --url
```

## Helm (optional, alternative)

A Helm chart is included under `helm/`. Using Helm is optional — it provides a templated, parameterized alternative to applying the raw manifests in `k8s/` (both approaches produce equivalent resources by default).

Common Helm commands:

```bash
# Install (creates namespace if missing). Override image repository/tag when deploying to a registry:
helm upgrade --install ticket-service helm/ --namespace ticketing --create-namespace

# Upgrade (same as install with --install)
helm upgrade ticket-service helm/ --namespace ticketing --set image.tag=1.0.1

# Uninstall
helm uninstall ticket-service --namespace ticketing
```

Edit `helm/values.yaml` to adjust replicas, service types, or other chart values before installing. If you prefer not to use Helm, simply use `kubectl apply -k k8s/` as shown above — both workflows are supported and documented here.

## Terraform (optional, alternative)

This repo includes a small Terraform configuration under `terraform/` that uses the Helm provider to install the chart in `helm/` as a `helm_release`. Using Terraform is optional and provides an infra-as-code way to manage releases.

Notes and local-cluster caveats:

- Terraform's Helm provider will wait for resources to become "ready". On local clusters (minikube/kind) this often times out because:
  - Services of type `LoadBalancer` never receive an external IP locally.
  - Images tagged `local` must be loaded into the cluster (or pushed to a registry) or pods will fail with ImagePullBackOff.
- Recommended for local testing: set `nginx.serviceType` to `NodePort` (or `ClusterIP`) and load the local image into your cluster.

Quick example (make sure your `.kube/config` is in shape pointing to minikube):

```bash
# Build and load image into minikube
docker build -t ticket-service:local .
minikube image load ticket-service:local

# Run terraform from the terraform/ folder
cd terraform
terraform init
terraform workspace new local-minikube
terraform apply
```


## Nginx caching rules (important)
- `/api/events` is cached 5 minutes (300s)
- `/api/events/{id}` is cached 2 minutes (120s)
- `/api/tickets/*` endpoints are not cached

The nginx config is at `docker/nginx.conf` and mounted in the container (or provided via `k8s/nginx-configmap.yaml`). The nginx proxy adds `X-Cache-Status` header for debugging.

## Troubleshooting — common issues and fixes

- Application fails to start with MySQL communications errors:
  - Cause: default `application.properties` pointed to a prod MySQL host.
  - Fix: run without the `prod` profile (the project defaults to H2). To run with prod config you must set environment variables `DB_USERNAME`, `DB_PASSWORD` and ensure the DB is reachable. See `application-prod.properties`.

- `Table "EVENTS" not found` when H2 runs `data.sql`:
  - Cause: Spring ran `data.sql` before Hibernate created the schema.
  - Fix: we set `spring.jpa.defer-datasource-initialization=true` in `application.properties` so JPA can create/update schema before `data.sql` runs. If you prefer explicit DDL, add `k8s/schema.sql` or `src/main/resources/schema.sql` with CREATE TABLE statements.

- Infinite recursion / StackOverflowError when returning entities as JSON:
  - Cause: bi-directional JPA relationships (Event -> Ticket -> Event) were being serialized by Jackson.
  - Fix: the entities now use `@JsonManagedReference` (on `Event.tickets`) and `@JsonBackReference` (on `Ticket.event`). For production APIs consider creating DTOs to avoid exposing entity internals.

- Race condition: same ticket reserved multiple times under concurrency:
  - Cause: service used `findAvailableByEventId()` and picked the first element without locking.
  - Fix: `TicketService.reserveTicket` is now `@Transactional` and uses a pessimistic lock via `TicketRepository.findFirstByEvent_IdAndStatusOrderByIdAsc(... )` annotated with `@Lock(PESSIMISTIC_WRITE)`. This prevents two concurrent transactions from claiming the same ticket.
  - Further hardening: consider a single native `UPDATE ... WHERE status='AVAILABLE' LIMIT 1` that returns the claimed id; this avoids two DB round-trips.

- Nginx caching not appearing / cache misses:
  - Check `X-Cache-Status` response header (`HIT` / `MISS`). Ensure responses are 200 and have cacheable headers. If responses include `Cache-Control: no-store` the cache will not store them.

## Debugging & logs
- Docker Compose logs:

```bash
docker compose logs -f
# or per service
docker compose logs -f ticket-service-app
```

- Kubernetes logs:

```bash
kubectl logs -n ticketing deployment/ticket-service-app
kubectl logs -n ticketing deployment/ticket-service-nginx
```

- Exec into a running container / pod:

```bash
# docker
docker exec -it ticket-service-app /bin/sh
# kubernetes
kubectl exec -n ticketing -it deploy/ticket-service-app -- /bin/sh
```

## Tests / validation
- Use the curl commands in the `README.orig.md` or at the top of this repo to verify endpoints.
- To validate the race-condition fix, run multiple concurrent reserve requests (the README includes an example that uses background curl calls). No two successful responses should return the same ticket id.

