# Configuration Excel Sheet Layout & Key parameters

| Section | Parameter | Default Value | Description |
|---|---|---|---|
| Database | spring.datasource.url | jdbc:h2:mem:sdmdb | Local connection url for database operations |
| Database | spring.datasource.username | sa | Database user profile |
| Security | security.jwt.secret | d8f2h83bfui2398fb932hf9 | JWT encryption key |
| AI RAG Service | python.ai.endpoint | http://localhost:8000 | Port destination for Python microservice communication |
| AI RAG Service | model.embeddings.name | all-MiniLM-L6-v2 | SentenceTransformer model used for vector embeddings |
| Storage | storage.provider | LOCAL | Abstraction strategy (LOCAL / MINIO_S3) |
| Antivirus | antivirus.scanner | CLAMAV_MOCK | Threat scanner option |
