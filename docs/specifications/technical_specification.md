# Technical Specification: SDM Enterprise AI RAG Document Platform

## 1. System Architecture
The platform is designed following Clean Architecture, Domain-Driven Design (DDD), and SOLID design principles. It consists of two primary services:
- **Core Backend (`core-backend`):** Developed using Spring Boot 3.2+ (Java 21). Houses business logic, compliance approval boards, local storage, audit logs, and security infrastructure.
- **AI RAG Service (`ai-rag-service`):** Developed using FastAPI (Python 3.12). Manages persistent FAISS indexes, offline sentence embeddings, and analytical document evaluators.

## 2. Technology Stack & Integrations
- **Core Platform:** Spring Boot, Spring Security (JWT, XSS and CSRF guards), Spring Actuator.
- **RAG & NLP Engine:** FastAPI, SentenceTransformers (`all-MiniLM-L6-v2`), FAISS, PyPDF, Tesseract OCR.
- **Persistent Storage:** Local file system with MinIO/S3 abstractions.
- **Frontend Layer:** Material Design, Tailwind CSS, hosted natively within Spring Boot static resource endpoints.
- **Deployment Strategy:** Multi-container docker-compose environment.
