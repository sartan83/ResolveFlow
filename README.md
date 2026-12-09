# ResolveFlow — Smart IT Service Desk

## Overview
ResolveFlow is a role-based IT service desk web application that helps employees raise support tickets and technicians manage and resolve them.

## Features
- User login and role-based access for employees and technicians
- Create and view IT support tickets
- Assign tickets to technicians
- Update ticket status: Open, In Progress, Resolved, and Closed
- Add comments to support tickets
- Search and filter tickets by keyword, status, and priority
- Dashboard with ticket status counts

## Technology Stack
- **Backend:** Java 21, Servlets (`javax.servlet` 4.0), MongoDB Java Sync Driver
- **Frontend:** JSP, HTML, CSS, JavaScript
- **Database:** MongoDB Atlas (`resolveflow` database: `users`, `tickets`, `ticket_comments`, `counters`)
- **Build:** Apache Maven (`war` packaging)
- **Server:** Apache Tomcat 9 (running on Java 21)

## Architecture
JSP pages → Servlets → Service layer → DAO layer → MongoDB Atlas

## Setup

### 1. Provision MongoDB Atlas (or local MongoDB 8.0)
Create a MongoDB Atlas M0 cluster (or run a local MongoDB 8.0 instance) with database `resolveflow` and collections `users`, `tickets`, `ticket_comments`, and `counters`.

### 2. Configure the Connection URI
Export `MONGODB_URI` in the environment where Tomcat runs (takes precedence over `web.xml`):

```bash
export MONGODB_URI="mongodb+srv://<user>:<password>@<cluster>.mongodb.net/resolveflow?retryWrites=true&w=majority"
export MONGODB_DATABASE="resolveflow" # optional; defaults to resolveflow
```

Alternatively, for local-only development you may set the `mongodb.uri` context-param in `src/main/webapp/WEB-INF/web.xml` without committing it.

**Note:** Database credentials must be configured locally and must never be committed to GitHub.

### 3. Migrate Data from Oracle (or Seed Sample Data)
To migrate existing Oracle tables (`USERS`, `TICKETS`, `TICKET_COMMENTS`) and seed `counters` with the maximum IDs:

```bash
mkdir -p oracle-export
sql system/<password>@//127.0.0.1:1521/free @scripts/export-oracle.sql
EXPORT_DIR=./oracle-export mongosh "$MONGODB_URI" --file scripts/import-to-mongodb.js
```

To bootstrap a fresh database with sample employee and technician accounts instead:

```bash
mongosh "$MONGODB_URI" --file scripts/seed-sample-data.js
```

### 4. Build the WAR with Maven (Java 21)
```bash
mvn clean package
```

This produces `target/ResolveFlow.war`.

### 5. Deploy to Apache Tomcat 9
Copy `target/ResolveFlow.war` into `$CATALINA_HOME/webapps/` and start Tomcat 9 with Java 21 (`JAVA_HOME` pointing to JDK 21) and `MONGODB_URI` set in the environment:

```bash
cp target/ResolveFlow.war "$CATALINA_HOME/webapps/ResolveFlow.war"
MONGODB_URI="$MONGODB_URI" "$CATALINA_HOME/bin/catalina.sh" run
```

Then open `http://localhost:8080/ResolveFlow/`.

## Demo Video
End-to-end verification of the migrated application on Apache Tomcat 9 (Java 21) backed by MongoDB 8.0 (employee login, ticket creation, technician login, assignment, Open → In Progress → Resolved → Closed transitions, comments, filters, dashboard counts, and live MongoDB collection inspection):

- [Migration Demo Video](docs/migration-demo.mp4)
