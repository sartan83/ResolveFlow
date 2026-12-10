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
- **Backend:** Java 21, Servlets (Java EE 8 / `javax.servlet`), MongoDB Java Driver (`mongodb-driver-sync` 5.2.1)
- **Frontend:** JSP, HTML, CSS, JavaScript
- **Database:** MongoDB Atlas (`resolveflow` database: `users`, `tickets`, `ticket_comments`, `counters`)
- **Server:** Apache Tomcat 9 (running on Java 21 JDK)
- **IDE:** Eclipse WST

## Architecture
JSP pages → Servlets → Service layer → DAO layer → MongoDB Atlas

## Setup
1. Clone this repository and import into Eclipse (or build from the command line with JDK 21).
2. Configure Apache Tomcat 9 running on a Java 21 JDK.
3. Configure MongoDB Atlas (database `resolveflow`) via environment variable `MONGODB_URI` (and optionally `MONGODB_DATABASE`, defaulting to `resolveflow`), or copy `db.properties.example` to `db.properties` (ignored by Git).
4. Verify connectivity with `com.resolveflow.util.TestConnection`.
5. Seed initial employee/technician accounts and counters with `com.resolveflow.util.SeedDatabase`.
6. Deploy to Apache Tomcat 9 and open `http://localhost:8080/ResolveFlow/`.

**Note:** Database credentials must be configured locally via `MONGODB_URI` or `db.properties` and must never be committed to GitHub.
