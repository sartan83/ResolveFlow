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
- **Backend:** Java, Servlets, JDBC
- **Frontend:** JSP, HTML, CSS, JavaScript
- **Database:** Oracle Database
- **Server:** Apache Tomcat 9
- **IDE:** Eclipse

## Architecture
JSP pages → Servlets → Service layer → DAO layer → Oracle Database

## Setup
1. Clone or download this repository.
2. Import the project into Eclipse.
3. Configure Apache Tomcat 9.
4. Configure the Oracle JDBC connection in the database connection utility.
5. Create the required database tables.
6. Configure your local database credentials and run the application.

**Note:** Database credentials must be configured locally and should not be committed to GitHub.
