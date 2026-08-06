@echo off
echo Executing testing suites...
cd core-backend
call gradlew.bat test
cd ..
cd ai-rag-service
python -m unittest discover -s tests -p "*.py"
cd ..
echo All tests executed!
