# 🚀 Board --- CLI Jira Engine

A **CLI-based task board** inspired by Jira/Kanban workflows, built
with:

**Java 25 · Maven · MySQL · Liquibase · JDBC**

> No Spring. No ORM. Just **pure architecture, domain modeling, and
> explicit persistence**.

------------------------------------------------------------------------

## 🎯 What makes this project strong

-   🧠 **Rich domain model** (no anemic entities)
-   🔄 **Explicit transactions** (commit / rollback with JDBC)
-   🧱 **Layered architecture (MVC adapted to CLI)**
-   🔌 **Port & Adapter style repositories**
-   🗄️ **Database versioned with Liquibase**
-   ⚡ **Fast feedback loop (tests + formatting + hooks)**

------------------------------------------------------------------------

## 🧩 Core Features

-   Create boards with strict workflow rules:
  -   1️⃣ `INITIAL`
  -   🔄 `PENDING` (one or more)
  -   ✅ `FINAL`
  -   ❌ `CANCEL`
-   Create and manage cards
-   Move cards across columns
-   Block / unblock with reasons
-   Cancel cards
-   Persist everything in MySQL

------------------------------------------------------------------------

## 🏗️ Architecture Overview

### 🔹 Layers

    View → Controller → Service → Model → Repository → Infrastructure

------------------------------------------------------------------------

### 🔹 Architecture Flow

``` mermaid
flowchart TD
    CLI[CLI View]
    Controller
    Service
    Domain[Domain Model]
    Repo[Repository Interface]
    JDBC[JDBC Implementation]
    DB[(MySQL)]

    CLI --> Controller
    Controller --> Service
    Service --> Domain
    Service --> Repo
    Repo --> JDBC
    JDBC --> DB
```

------------------------------------------------------------------------

## 🧠 Domain-Driven Design (Non-Anemic)

Business rules live **inside the model**, not in services.

### Examples:

-   `Board`
  -   validates structure
-   `Card`
  -   owns behavior:
    -   moveToNext()
    -   cancel()
    -   block()
    -   unblock()

------------------------------------------------------------------------

## 🔄 Runtime Lifecycle

``` mermaid
sequenceDiagram
    participant Main
    participant Liquibase
    participant Repo
    participant Service
    participant Controller
    participant CLI

    Main->>Liquibase: Run migrations
    Main->>Repo: Instantiate JDBC repositories
    Main->>Service: Inject connection + repos
    Service->>Controller: Provide use cases
    Controller->>CLI: Expose actions
    CLI->>User: Interaction loop
```

------------------------------------------------------------------------

## ▶️ Running Locally

``` bash
docker compose up -d
mvn exec:java
```

------------------------------------------------------------------------

## 🧪 Quality Workflow

``` bash
mvn spotless:apply
mvn spotless:check
mvn test
```

------------------------------------------------------------------------

## 💡 TL;DR

This is a **backend architecture showcase disguised as a CLI app**.
