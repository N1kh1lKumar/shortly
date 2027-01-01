# Shortly

A simple and lightweight URL shortener built with **Java, Spring Boot, Spring Data JPA, PostgreSQL, and vanilla JavaScript**.

Shortly converts long URLs into short, shareable links and redirects users to their original destinations.

**Live Demo:** [Shortly](https://shortly-production-49404ba6.up.railway.app/)

## Screenshot

<p align="center">
  <img src="images/Screen.png" alt="Shortly Application Screenshot" width="850">
</p>

## Features

- Shorten long URLs into unique 6-character codes.
- Redirect short links to their original URLs.
- Store URL mappings in PostgreSQL.
- Track link clicks.
- Validate URLs and support HTTP/HTTPS destinations.
- Reuse existing short links for previously shortened URLs.
- Responsive frontend with HTML, CSS, and JavaScript.
- Dockerized backend and PostgreSQL database.
- Multi-platform Docker image support (`linux/amd64` and `linux/arm64`).

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Data Access | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Image Registry | Docker Hub |
| Deployment | Railway |

## Project Structure

```text
shortly/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/shortly/
│   │       │   ├── controller/
│   │       │   ├── dto/
│   │       │   ├── entity/
│   │       │   ├── exception/
│   │       │   ├── repository/
│   │       │   └── service/
│   │       └── resources/
│   │           ├── application.yaml
│   │           └── static/
│   ├── mvnw
│   └── pom.xml
├── frontend/
│   ├── index.html
│   ├── script.js
│   └── style.css
├── Infras/
│   ├── docker-compose.yml
│   └── push-backend-image.sh
├── scripts/
│   └── sync-frontend.sh
├── Dockerfile
├── .dockerignore
├── .gitignore
├── LICENSE
└── README.md
```

## Prerequisites

Make sure you have installed:

- Java 21 or newer
- PostgreSQL (for local development)
- Git
- Docker Engine
- Docker Compose
- Docker Buildx (for building multi-platform images)

## Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/N1kh1lKumar/shortly.git
cd shortly
```

### 2. Create the PostgreSQL database

Open PostgreSQL and execute:

```sql
CREATE DATABASE shortly_db;
```

### 3. Configure environment variables

From the project root, configure your database credentials:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/shortly_db
export DB_USERNAME=postgres
export DB_PASSWORD='your-postgres-password'
export SHORT_URL_BASE=http://localhost:8080
```

For the provided Docker Compose database, use:

```bash
export DB_URL=jdbc:postgresql://localhost:15433/shortly_db
export DB_USERNAME=shortly
export DB_PASSWORD=shortly
```

Replace `your-postgres-password` with your actual PostgreSQL password.

### 4. Run the application

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

### 5. Open Shortly

Visit:

```text
http://localhost:8080
```

The Spring Boot application serves the frontend and backend from the same origin.

## Run with Docker

Shortly uses Docker Compose to run the Spring Boot backend and PostgreSQL database as separate containers.

### 1. Navigate to the infrastructure directory

```bash
cd Infras
```

### 2. Start the containers

```bash
docker compose up -d
```

Docker Compose starts:

- **shortly-backend:** Spring Boot application.
- **shortly-postgres:** PostgreSQL database.

### 3. Verify running containers

```bash
docker compose ps
```

### 4. View application logs

```bash
docker compose logs -f api
```

To view PostgreSQL logs:

```bash
docker compose logs -f postgres
```

### 5. Access Shortly

Open:

```text
http://localhost:8080
```

### 6. Stop the containers

```bash
docker compose down
```

The PostgreSQL data is stored in a Docker named volume and persists when containers are stopped or recreated.

**Note:** The Compose configuration uses development database credentials. Change them before using this setup in a public or production environment.

## Docker Image

The backend Docker image is published on Docker Hub:

**[n1kh1lkumar/shortly](https://hub.docker.com/r/n1kh1lkumar/shortly)**

The image supports:

- `linux/amd64`
- `linux/arm64`

### Build and Push

Authenticate with Docker Hub:

```bash
docker login
```

From the project root, execute:

```bash
./Infras/push-backend-image.sh
```

The script uses Docker Buildx to build and push multi-platform images under the `latest` tag.

### Pull the Latest Image

```bash
docker pull n1kh1lkumar/shortly:latest
```

### Update the Running Application

From the `Infras` directory:

```bash
docker compose pull api
docker compose up -d api
```

## API Endpoints

### Shorten a URL

**Endpoint**

```http
POST /api/v1/url/shorten
```

**Request Body**

```json
{
  "longUrl": "https://www.example.com"
}
```

**Successful Response**

```http
HTTP/1.1 201 Created
```

```json
{
  "shortUrl": "http://localhost:8080/Ab12Cd"
}
```

### Redirect to Original URL

**Endpoint**

```http
GET /{shortCode}
```

Example:

```http
GET /Ab12Cd
```

The application redirects the visitor to the original URL.

## Frontend Development

The frontend source files are maintained in the `frontend/` directory.

Spring Boot serves the frontend from:

```text
backend/src/main/resources/static/
```

Whenever you modify the frontend, synchronize the files before committing:

```bash
./scripts/sync-frontend.sh
```

To verify that both directories match:

```bash
diff -r frontend backend/src/main/resources/static
```

No output means the files are synchronized.

## Deployment

Shortly is deployed using Railway.

The deployment uses:

- Railway for hosting the Spring Boot application.
- Railway PostgreSQL for persistent database storage.
- Railway environment variables for database and application configuration.

Configure the following variables in the backend service:

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `SHORT_URL_BASE` | Public URL of the deployed application |
| `RATE_LIMIT_REQUESTS_PER_MINUTE` | Maximum URL shortening requests per IP per minute |
| `PORT` | Application port provided by Railway |

Set `SHORT_URL_BASE` to your Railway public domain so generated short links point to the deployed application rather than localhost.

## Future Improvements

- Automated test coverage

## Author

**Nikhil Kumar**

- GitHub: [@N1kh1lKumar](https://github.com/N1kh1lKumar)
- If you find this useful, consider giving it a star.

## License

This project is licensed under the [MIT License](LICENSE).
