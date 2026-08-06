# Installation & Administrator Guide

## 1. Prerequisites
Ensure the system has the following core binaries:
- Docker and Docker Compose (v2.0+)
- Java JDK 21 (if building manually)
- Python 3.12 (if executing stand-alone)

## 2. Docker Compose Deployment
To quickly deploy the complete production-ready stack (Spring Boot core-backend and FastAPI AI microservice):
```bash
# Clone the repository
git clone <repo-url> && cd <repo-name>

# Fire up containers
docker compose up -d --build
```
Once initialized, access the main platform directly at `http://localhost:8080`.

## 3. Configuration & Parameter Matrices
The system behaviors can be customized by editing the following keys:
- **Database Connection:** Configure inside `core-backend/src/main/resources/application.properties`
- **Tesseract OCR Binary Path:** Update in your environment path or config parameters.
- **RAG Model Name:** Configurable inside `ai-rag-service/app/services/vector_store.py`.
