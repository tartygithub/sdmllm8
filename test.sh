#!/bin/bash
echo "Executing testing suites..."
cd core-backend && ./gradlew test && cd ..
cd ai-rag-service && PYTHONPATH=. python3 -m unittest discover -s tests -p "*.py" && cd ..
echo "All tests executed!"
