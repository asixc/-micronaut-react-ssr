# micronaut-react-ssr

![Kotlin](https://img.shields.io/badge/Kotlin-2.3-purple?logo=kotlin)
![Micronaut](https://img.shields.io/badge/Micronaut-5.0-cyan?logo=micronaut)
![GraalVM](https://img.shields.io/badge/GraalVM_25-orange?logo=graalvm)
![React](https://img.shields.io/badge/React_18-61DAFB?logo=react)
![Kubernetes](https://img.shields.io/badge/K8s-ready-326CE5?logo=kubernetes)
![License](https://img.shields.io/badge/License-MIT-green)

> Server-side rendered React application on the JVM with Micronaut, Kotlin, GraalVM native-image compilation, and Kubernetes deployment.

---

## Overview

A full-stack Kotlin application that demonstrates **React Server-Side Rendering (SSR)** on the JVM using **Micronaut Views** and **GraalJS** (GraalVM's JavaScript engine). React components are rendered to HTML on the server, sent to the browser, and then hydrated on the client for full interactivity—all without Node.js at runtime.

The project includes a complete authentication flow (login/token/dashboard), a live-clock API polling example, GraalVM native-image support for sub-10 MB static binaries, and production-ready Kubernetes manifests with health probes.

---

## Target Audience

This project is aimed at:

- **JVM-backend developers** exploring React SSR without leaving the JVM ecosystem
- **Teams evaluating Micronaut** for full-stack applications with modern frontend requirements
- **Developers interested in GraalVM native-image** with JavaScript interop (GraalJS)
- **Anyone building MVPs or internal tools** who want SSR for SEO but React for interactivity
- **Kotlin/Java developers** looking for a production-ready starter with K8s and Docker

---

## Use Cases

### Ideal for

| Scenario | Why |
|---|---|
| **Landing pages & corporate sites** | SSR gives you SEO-friendly HTML out of the box. React hydration adds interactivity without sacrificing indexability. |
| **Internal dashboards (B2B / admin panels)** | The project already ships a live dashboard with authentication. Extend it to show metrics, charts, or admin tables. |
| **Authentication portals** (login, signup, profile) | The login → token → protected dashboard flow is implemented. Easily extendable to OAuth2, JWT, or SSO. |
| **Startup MVPs** | One stack (Kotlin + React + GraalVM native). Deploy as a 10 MB binary or container. K8s manifests included. Ship fast. |
| **SaaS multi-tenant apps** | SSR for public pages (SEO), React for authenticated panels. One codebase, two rendering modes. |
| **Blogs, CMS, documentation sites** | Content is rendered server-side (great for SEO/crawlers), while search and navigation work without page reloads. |
| **Proof-of-concepts & prototypes** | Minimal setup, fast iteration, and native-image compilation for production-ready performance. |
| **API + SSR hybrid apps** | The same Micronaut server serves both REST endpoints (`/api/time`, `/api/login`) and SSR pages. No separate backend needed. |

### Not recommended for

| Scenario | Why |
|---|---|
| **Large-scale ecommerce** (catalog + cart + checkout) | Complex state management, caching, and CDN strategies are better served by purpose-built frameworks like Next.js or Remix. |
| **Real-time applications** (chat, gaming, live collaboration) | SSR + GraalJS adds latency. For WebSocket-heavy apps, a lighter frontend stack is more appropriate. |
| **Pure SPAs with no SEO requirements** | If you don't need SSR, this setup is overkill. Just use Vite + React directly. |
| **Mobile-first or RN projects** | This is a web SSR stack. For React Native, look elsewhere. |

---

## Architecture

```
                   ┌─────────────────────────────────────┐
                   │         Browser (Client)             │
                   │  ┌───────────────────────────────┐   │
                   │  │  HydrateRoot(App, container)   │   │
                   │  │  fetch(/api/time) every 5s     │   │
                   │  └───────────────────────────────┘   │
                   └──────────┬──────────────────────────┘
                              │ HTTP
                   ┌──────────▼──────────────────────────┐
                   │      Micronaut (Netty Server)        │
                   │                                      │
                   │  ┌────────────┐  ┌────────────────┐  │
                   │  │ Controllers│  │  Static Files   │  │
                   │  │ (Kotlin)   │  │  /static/*      │  │
                   │  └───┬───┬───┘  └────────────────┘  │
                   │      │   │                           │
                   │  ┌───▼───┴───────────────────────┐   │
                   │  │  Micronaut Views (React SSR)   │   │
                   │  │  ┌──────────────────────────┐  │   │
                   │  │  │  GraalJS Engine           │  │   │
                   │  │  │  renderToReadableStream() │  │   │
                   │  │  └──────────────────────────┘  │   │
                   │  └────────────────────────────────┘   │
                   └──────────────────────────────────────┘
```

**Request flow:**

1. Browser requests `/` → Micronaut routes to `AppController.index()`
2. `@View("App")` triggers the React SSR renderer
3. GraalJS loads `ssr-components.mjs` and calls `React.createElement(App, props)`
4. Server renders HTML via `renderToReadableStream`, injecting:
   - `<script>` with `var Micronaut = {rootProps: ..., rootComponent: "App"}`
   - `<script src="/static/client.js">` for hydration
5. Browser loads `client.js`, reads `Micronaut.rootComponent`, and calls `hydrateRoot()`

---

## Features

- **React 18 SSR** via Micronaut Views + GraalJS (no Node.js required at runtime)
- **Client-side hydration** — components are interactive after load
- **Authentication flow** — login form, token-based auth, protected dashboard
- **Live dashboard** — polls `/api/time` every 5 seconds for real-time updates
- **GraalVM native-image** — compiles to a ~10 MB static native binary
- **Docker support** — Chainguard wolfi-base multi-stage builds for minimal images
- **Jib container builds** — build OCI images without Docker daemon
- **Kubernetes manifests** — Deployment + LoadBalancer Service with health probes
- **Micronaut AOT** — precomputed operations, class loading optimization, Netty tuning
- **Management endpoints** — `/health/readiness` and `/health/liveness` for K8s
- **RSS feed support** — Micronaut RSS module included (extensible)
- **Email template support** — Micronaut Email module included (extensible)

---

## Routes

| Method | Route | Description | Auth |
|---|---|---|---|
| `GET` | `/` | Landing page (React SSR) | No |
| `GET` | `/login` | Login form (React SSR) | No |
| `POST` | `/api/login` | Authentication (`{username, password}` → token) | No |
| `GET` | `/dashboard?token=` | Dashboard (React SSR, token required) | Yes |
| `GET` | `/api/time` | Current server time (JSON) | No |
| `GET` | `/health/readiness` | Kubernetes readiness probe | No |
| `GET` | `/health/liveness` | Kubernetes liveness probe | No |

**Test credentials:** `admin / admin` or `demo / demo`

---

## Quick Start

```bash
# Build the project (includes Webpack for JS bundles)
./gradlew build

# Run in development (JVM)
./gradlew run

# Build native image (GraalVM required)
./gradlew nativeCompile

# Run native binary
./build/native/nativeCompile/micronaut-react-ssr

# Build Docker image (native)
docker build -t micronaut-react-ssr .
docker run -p 8080:8080 micronaut-react-ssr

# Build container image with Jib
./gradlew jibDockerBuild
```

Open [http://localhost:8080](http://localhost:8080) in your browser.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.3 (JVM 25) |
| **Framework** | Micronaut 5.0 |
| **Server runtime** | Netty |
| **Frontend** | React 18, Webpack 5, Babel |
| **SSR engine** | GraalJS (GraalVM JavaScript) |
| **Native compilation** | GraalVM 25 native-image |
| **Serialization** | Micronaut Serialization (Jackson) |
| **Infrastructure** | Kubernetes, Docker / Jib, Chainguard wolfi-base |
| **Build** | Gradle (Kotlin DSL), npm / Webpack |
| **Testing** | JUnit 5, Micronaut HTTP test |

---

## Project Structure

```
micronaut-react-ssr/
├── build.gradle.kts              # Build configuration
├── settings.gradle.kts           # Project name
├── Dockerfile                    # Native-image container
├── k8s.yml                       # Kubernetes manifests
├── micronaut-cli.yml             # Micronaut CLI metadata
├── src/
│   ├── main/
│   │   ├── kotlin/dev/jotxee/    # Kotlin controllers & app
│   │   │   ├── Application.kt
│   │   │   ├── AppController.kt
│   │   │   ├── AuthController.kt
│   │   │   └── DashboardController.kt
│   │   ├── js/                   # React frontend
│   │   │   ├── client.js         # Hydration entry
│   │   │   ├── server.js         # SSR entry
│   │   │   ├── components/       # React components
│   │   │   │   ├── App.js
│   │   │   │   ├── Login.js
│   │   │   │   └── Dashboard.js
│   │   │   ├── webpack.client.js
│   │   │   ├── webpack.server.js
│   │   │   └── package.json
│   │   └── resources/
│   │       ├── application.yml
│   │       └── logback.xml
│   └── test/
│       └── kotlin/dev/jotxee/    # Tests
│           ├── ReactTest.kt
│           └── RootViewTest.kt
└── io/micronaut/views/react/     # Micronaut React SSR bridge
    └── react.js
```

---

## License

MIT
