# Airline API

## Overview

Airline API is a Spring Boot REST API for managing flight information.

It supports CRUD operations, request validation, error handling, and PostgreSQL persistence.

I built this project to strengthen my skills in Java backend development, REST API design, and database integration.

## Features

- Create flight information
- Retrieve all flights or a flight by flight number
- Update existing flight information
- Delete flight information
- Validate incoming requests
- Handle validation and not-found errors
- Store flight data in PostgreSQL
- Return appropriate HTTP status codes

## Tech Stack

- **Language:** Java
- **Framework:** Spring Boot
- **ORM / Data Access:** Spring Data JPA, Hibernate
- **Database:** PostgreSQL
- **Validation:** Bean Validation
- **Testing:** JUnit, Mockito
- **Containerization:** Docker, Docker Compose
- **Build Tool:** Maven (Maven Wrapper included)
- **Version Control:** Git, GitHub
- **API:** REST API

## API Endpoints

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| GET | `/flights` | Retrieve all flights | `200 OK` |
| POST | `/flights` | Create a new flight | `201 Created` |
| GET | `/flights/{flightNum}` | Retrieve a flight by flight number | `200 OK` |
| PUT | `/flights/{flightNum}` | Update an existing flight | `200 OK` |
| DELETE | `/flights/{flightNum}` | Delete a flight | `204 No Content` |

## Validation & Error Handling

The API validates incoming requests and returns `400 Bad Request` when validation fails.

When a flight is not found, the API returns `404 Not Found` using a custom `FlightNotFoundException`.

## Database

PostgreSQL is used as the relational database for storing flight information.

Spring Data JPA and Hibernate are used for data persistence and object-relational mapping (ORM). The `Flight` entity is stored in the `aviation.flights` table and accessed through the repository layer.

## Testing

This project uses JUnit and Mockito for automated testing.

Mockito is used to mock the repository layer, allowing `FlightService` to be tested without connecting to a database.

### Unit Tests

`FlightServiceTest` includes three unit tests:

- `findFlightByNumber_success`: Verifies that an existing flight is returned.
- `findFlightByNumber_notFound`: Verifies that `FlightNotFoundException` is thrown when a flight does not exist.
- `addFlight_success`: Verifies that `addFlight` calls the repository's `save` method and returns the expected result.

### Run FlightService Unit Tests

```bash
./mvnw -Dtest=FlightServiceTest test
```

These tests use a mocked `FlightRepository` and do not require a running PostgreSQL database.

### Run All Tests

```bash
./mvnw test
```

This command also runs `AirlineApiApplicationTests`, which starts the Spring Boot application context and requires a working PostgreSQL connection with the current project configuration.

Make sure the database is running and `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` are configured appropriately before running all tests. See the setup options below.

## How to Run (Local PostgreSQL)

### Prerequisites

- Java 21 or later
- PostgreSQL installed and running locally

The Maven Wrapper is included in this repository, so Maven does not need to be installed separately.

### Setup

**1. Clone the repository.**

```bash
git clone https://github.com/Emi-k0608/airline-api.git
cd airline-api
```

**2. Create the PostgreSQL database.**

```bash
createdb airline_db
```

Alternatively, create it using `psql`.

**3. Run the database initialization script.**

```bash
psql -d airline_db -f database/init.sql
```

This creates the `aviation` schema and the `flights` table.

**4. Set the database credentials.**

```bash
export DB_USERNAME=your_postgresql_username
export DB_PASSWORD=your_postgresql_password
```

If your local PostgreSQL user does not require a password, use:

```bash
export DB_PASSWORD=''
```

By default, the application connects to:

```text
jdbc:postgresql://localhost:5432/airline_db
```

You can override the database URL if your database uses a different host or port:

```bash
export DB_URL=jdbc:postgresql://your-database-host:5432/airline_db
```

**5. Run the tests.**

```bash
./mvnw test
```

**6. Run the application.**

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080/flights`.

## Running with Docker (Standalone Application)

This option runs the Spring Boot application in a Docker container while PostgreSQL runs on your Mac (or another host accessible from Docker). Make sure the local database is running and your credentials are configured as described above.

Do not run this standalone container at the same time as the Docker Compose application if both use host port `8080`.

### Build the Application

```bash
./mvnw clean package
```

### Build the Docker Image

```bash
docker build -t airline-api:v0 .
```

### Run the Docker Container

The following example uses Docker Desktop's `host.docker.internal` hostname to connect from the application container to PostgreSQL on the host.

```bash
docker run --rm --name airline-api-test \
  -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/airline_db \
  -e DB_USERNAME \
  -e DB_PASSWORD \
  airline-api:v0
```

The `-e DB_USERNAME` and `-e DB_PASSWORD` options pass the variables already exported in your terminal to the container. Do not put actual credentials in this README.

The API will be available at `http://localhost:8080/flights`.

## Running with Docker Compose

**Prerequisites:** Docker Desktop with Docker Compose, Java 21 or later, and the included Maven Wrapper. A separate PostgreSQL installation is not required.

Docker Compose starts the Spring Boot application and a PostgreSQL database in separate containers. The application connects to the database using the Docker service hostname `db`.

### 1. Create the Environment File

```bash
cp .env.example .env
```

Edit `.env` and set a secure value for `POSTGRES_PASSWORD`. **Do not commit `.env` to Git.**

### 2. Build the Application

Build the JAR file used by the Docker image:

```bash
./mvnw clean package -DskipTests
```

`-DskipTests` is used here because running the full test suite also requires database access. Run the tests separately once PostgreSQL is available, as described below.

### 3. Start the Containers

```bash
docker compose up -d --build
```

Docker Compose starts PostgreSQL and waits for its health check before starting Spring Boot.

### 4. Check the Containers

```bash
docker compose ps
```

Both services should be running, and the PostgreSQL service should report a healthy status.

### 5. Check the API

```bash
curl -i http://localhost:8080/flights
```

Expected status: `200 OK`. An empty list (`[]`) is valid if no flights have been added.

### 6. View Logs

```bash
docker compose logs --tail=50 app
```

To inspect database logs, use:

```bash
docker compose logs --tail=50 db
```

### Run Maven Tests Using Docker PostgreSQL

In `compose.yaml`, the PostgreSQL container's port `5432` is published as port `5433` on the host's loopback interface:

```yaml
services:
  db:
    ports:
      - "127.0.0.1:5433:5432"
```

This is an excerpt showing the port configuration; keep the other `db` settings in `compose.yaml` unchanged.

- **Inside Docker Compose**, the application connects to `db:5432`.
- **From your Mac**, Maven connects to `127.0.0.1:5433`.

Make sure the database container is running. Then, in the same terminal where you will run Maven, set the connection variables:

```bash
export DB_URL=jdbc:postgresql://127.0.0.1:5433/airline_db
export DB_USERNAME=airline_user
```

The value of `DB_PASSWORD` must match `POSTGRES_PASSWORD` in your `.env` file. If `.env` is a trusted, shell-compatible local file, you can load it with:

```bash
set -a
source .env
set +a
export DB_PASSWORD="$POSTGRES_PASSWORD"
```

Do not share or commit the actual password. The commands above are intended for a macOS shell such as zsh.

Now run all tests:

```bash
./mvnw test
```

Expected result: `BUILD SUCCESS` when all tests pass.

### Smoke Test

After starting the containers, use `curl` to verify the API's primary operations. These commands create and then delete a test flight with number `AC123`. Use a different flight number if `AC123` already exists.

**1. Retrieve all flights**

```bash
curl -i http://localhost:8080/flights
```

Expected status: `200 OK`.

**2. Create a flight**

```bash
curl -i -X POST http://localhost:8080/flights \
  -H "Content-Type: application/json" \
  -d '{"flightNum":"AC123","origin":"YVR","destination":"YYZ","status":"ON_TIME"}'
```

Expected status: `201 Created`.

**3. Retrieve the created flight**

```bash
curl -i http://localhost:8080/flights/AC123
```

Expected status: `200 OK`.

**4. Update the flight**

```bash
curl -i -X PUT http://localhost:8080/flights/AC123 \
  -H "Content-Type: application/json" \
  -d '{"flightNum":"AC123","origin":"YVR","destination":"YYC","status":"DELAYED"}'
```

Expected status: `200 OK`.

**5. Delete the flight**

```bash
curl -i -X DELETE http://localhost:8080/flights/AC123
```

Expected status: `204 No Content`.

**6. Verify deletion**

```bash
curl -i http://localhost:8080/flights/AC123
```

Expected status: `404 Not Found`.

### 7. Stop the Containers

When you have finished testing, stop the containers:

```bash
docker compose down
```

The PostgreSQL named volume is preserved by default. Avoid using `docker compose down -v` unless you intentionally want to delete the database data.

## AWS Deployment (EC2 + Amazon RDS)

This project was successfully deployed as an executable Spring Boot JAR on an Amazon EC2 instance running Amazon Linux 2023 with Amazon Corretto 21. PostgreSQL runs on **Amazon RDS** in the same VPC. The application was tested using an SSH tunnel rather than exposing its HTTP port to the public internet.

### Architecture

```text
Mac (curl http://127.0.0.1:18080/flights)
    |
    | SSH local port forwarding (TCP 22)
    v
Amazon EC2 (Spring Boot on 127.0.0.1:8080)
    |
    | Private VPC connection (TCP 5432)
    v
Amazon RDS for PostgreSQL (airline_db / aviation.flights)
```

**AWS services:** Amazon EC2, Amazon RDS for PostgreSQL, Amazon VPC, and security groups. For this deployment, the app runs directly with `java -jar`; Docker is used only for the local development setup described earlier.

### Prerequisites

- An EC2 instance with Java 21 installed and SSH access configured using a key pair.
- A running, **non-public** RDS PostgreSQL instance reachable from EC2 on port `5432` through appropriately scoped security groups.
- An `airline_db` database containing the `aviation.flights` table, initialized using `database/init.sql` against the RDS database.
- The RDS endpoint, an authorized database username, and its password.

### 1. Build the JAR on the Mac

First, configure a working local PostgreSQL database and the `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` variables as explained in **Run Maven Tests Using Docker PostgreSQL** above. Then run:

```bash
./mvnw clean package
ls -lh target/*.jar
```

The build should finish with `BUILD SUCCESS`. The executable artifact is `target/airline-api-0.0.1-SNAPSHOT.jar`.

### 2. Copy the JAR to EC2

Run the following **on the Mac**, replacing the placeholder with the EC2 instance's current public IPv4 address:

```bash
EC2_PUBLIC_IP="YOUR_EC2_PUBLIC_IP"
scp -i ~/Downloads/flight-api-dev-key.pem \
  target/airline-api-0.0.1-SNAPSHOT.jar \
  "ec2-user@${EC2_PUBLIC_IP}:/home/ec2-user/"
```

The EC2 public IPv4 address may change after the instance has been stopped and started. The key path is an example from this deployment; use the location of your own SSH private key.

### 3. Configure the database connection on EC2

Connect to EC2 with SSH and set the following environment variables **in the EC2 shell**. Replace `YOUR_RDS_ENDPOINT` with the RDS endpoint shown in the AWS console.

```bash
export DB_URL="jdbc:postgresql://YOUR_RDS_ENDPOINT:5432/airline_db"
export DB_USERNAME="postgres"
read -rsp "RDS password: " DB_PASSWORD
echo
export DB_PASSWORD
```

This learning deployment used the RDS master username `postgres`. For production use, prefer a dedicated database user with only the permissions the application needs, and manage credentials using a suitable secret-management service. Never commit credentials or `.env` files to Git. These `export` commands apply only to the current shell session.

### 4. Run Spring Boot on EC2

```bash
java -jar /home/ec2-user/airline-api-0.0.1-SNAPSHOT.jar \
  --server.address=127.0.0.1
```

The `127.0.0.1` binding keeps the HTTP listener accessible only from the EC2 instance itself (including through a local SSH tunnel). Confirm that the application starts and its PostgreSQL connection pool initializes successfully.

### 5. Verify the API through an SSH tunnel

Keep the Spring Boot process running. In a **new Mac terminal**, open an SSH tunnel:

```bash
EC2_PUBLIC_IP="YOUR_EC2_PUBLIC_IP"
ssh -i ~/Downloads/flight-api-dev-key.pem \
  -N -L 18080:127.0.0.1:8080 \
  "ec2-user@${EC2_PUBLIC_IP}"
```

Then, in another Mac terminal, check the API:

```bash
curl -i http://127.0.0.1:18080/flights
```

**Verified result:** `HTTP 200 OK` for `GET /flights` through the SSH tunnel with the Spring Boot application connected to Amazon RDS. An empty JSON array (`[]`) is valid when no flight records exist.

### Security and Cleanup

- Restrict EC2 SSH access (port `22`) to the current client public IP (`/32`), not the entire internet.
- Allow PostgreSQL port `5432` on the RDS security group only from the appropriate EC2 security group; do not make RDS publicly accessible.
- Do **not** open inbound EC2 port `8080` to the internet. Use `--server.address=127.0.0.1` and SSH port forwarding for testing.
- After testing, stop the Spring Boot process (`Ctrl+C`), close the SSH tunnel (`Ctrl+C`), and stop EC2 and RDS when no longer needed.
- Stopped resources can still incur storage-related charges, and a stopped RDS database instance automatically restarts after up to seven days. Monitor billing and remove unused resources when appropriate.

## Serverless Mini Demo (AWS Lambda + API Gateway)

This is a separate mini-demo created to learn serverless architecture on AWS. It is not a deployment of the Spring Boot Airline API.

### Architecture

Mac (curl)
  → Amazon API Gateway (HTTP API)
  → AWS Lambda (Node.js 24.x)
  → JSON Response

### AWS Services

- **AWS Lambda:** Runs a JavaScript handler.
- **API Gateway:** Exposes the `GET /hello` endpoint.
- **CloudWatch Logs:** Records Lambda execution logs.
- **IAM:** Provides the Lambda execution role.

### Lambda Handler

```javascript
export const handler = async (event) => {
  console.log("Lambda function executed!");

  return {
    statusCode: 200,
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      message: "Hello from Lambda!"
    })
  };
};
```

### API Testing

The API was tested from a Mac terminal using curl.

```bash
curl -i https://YOUR_API_ID.execute-api.ca-west-1.amazonaws.com/hello
```

Verified response:

```http
HTTP/2 200
content-type: application/json

{"message":"Hello from Lambda!"}
```

### Results

- Successfully executed the Lambda function.
- Connected API Gateway to Lambda using `GET /hello`.
- Received `HTTP 200` and the expected JSON response.
- Verified execution logs in CloudWatch.

**Note:** This learning API uses a public HTTP endpoint without authentication and should not handle sensitive data.

## Future Improvements

- Expand unit tests for remaining `FlightService` methods and add controller tests
- Improve error responses with a consistent JSON format
- Add API documentation using Swagger / OpenAPI
- Add database migration management with Flyway
