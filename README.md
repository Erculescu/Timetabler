# Timetabler Application

A fullstack application for managing university timetabling requests.

## Project Structure

-   `server/`: Spring Boot Backend
-   `client/`: React + Vite Frontend

## Prerequisites

-   Java 17+
-   Maven
-   Node.js & npm

## Getting Started

### Backend

```bash
cd server
mvn spring-boot:run
```

The server will run on `http://localhost:8080`.
Default users are created on first run (see `DataLoader.java`):
- `admin`/`admin`
- `professor`/`professor`
- `secretary`/`secretary`

### Frontend

```bash
cd client
npm install
npm run dev
```

The frontend will run on `http://localhost:5173`.
