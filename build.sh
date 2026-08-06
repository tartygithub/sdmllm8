#!/bin/bash
echo "Building Enterprise AI RAG Document Platform..."
cd core-backend && ./gradlew build -x test && cd ..
cd ai-rag-service && pip install -r requirements.txt && cd ..
echo "Build completed successfully!"
