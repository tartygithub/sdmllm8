# User Guide: SDM AI RAG Document Platform

## 1. Getting Started
To begin, navigate to `http://localhost:8080` in your web browser. This loads the beautiful Material Design workspace supporting both light and dark themes.

## 2. Uploading a Document
1. Provide a clear, descriptive **Document Title** inside the upload card.
2. Drag and drop your file (PDF, DOCX, PPTX, TXT) or click the upload area to select one.
3. Click the **Upload & Run AI Analytics** button.
4. The system automatically scans the file for threats, processes structure, inserts segments into the FAISS index, compiles the 9 core AI metrics, and publishes a new approval workflow task.

## 3. Reviewing AI Analytics & Approvals
- Select any card inside the **Document Registry** to review its summarized text, missing standard clauses, compliance metrics, quality ratings, and suggested improvements.
- If you are a reviewer, approve or reject pending tasks within the **Approval Tasks Board** to transition statuses and create secure audit trails.

## 4. Querying the Streaming AI Assistant
Type a domain question in the chat bar (e.g., "What are information security guidelines?") and submit. The streaming chat utilizes your document corpus context with trace-grounded citations.
