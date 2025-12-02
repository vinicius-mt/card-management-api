# Card Manager API 

## About the project 
This project is an API built with**Java 21** that manages cards linked to clients. 
It uses **Spring Boot**, **MySQL**, **Flyway** for database migrations, and 
**Kafka** for asynchronous message processing. 

## Prerequisites 
- **Java 21**
- **Docker**
- **Docker Compose** 
- **Maven** (for local build) 

## Environment setup 
### 1. Start containers with Docker Compose 
From the project root, run:
```bash 
docker-compose up -d 
``` 
### 2. Run the application 
Compile and run with Maven:
```bash 
mvn clean install 
mvn spring-boot:run 
``` 

The application will be available at: http://localhost:8080 

## Registration and authentication 
To use the API, you must first register as a client. After registration, 
you need to log in to obtain a JWT token. 
- The token is short-lived and must be renewed every 5 minutes by calling the login endpoint. 
- All API requests require the token in the header:
```bash 
Authorization: Bearer <token> 
``` 

## Test resources 
In the project root there is a folder called testYourself, which contains: 
- Curl file exported from Postman with example requests. 
- Standard .txt to insert test data into the database. 
 

## Workflow summary 
1- Start the environment with docker-compose up -d. 

2- Run the application with mvn spring-boot:run. 

3- Register a client via POST /api/clients/new-client. 

4- Log in via POST /api/client/login to obtain a JWT token. 

5- Use the token to access the other endpoints.
- Remember: the token expires in 2 minute, so you must log in again to continue using the API.

6- Use the examples in the testYourself folder to test endpoints with Postman or curl.
