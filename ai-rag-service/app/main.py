import os
import shutil
from fastapi import FastAPI, UploadFile, File, Form, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse
from pydantic import BaseModel
from typing import List, Dict, Any, Optional
import json

from app.services.document_parser import DocumentParser, DocumentChunker
from app.services.vector_store import RAGVectorStore
from app.services.streaming_chat import StreamingRAGChat
from app.services.document_analyzer import DocumentAnalyzer

app = FastAPI(
    title="SDM Enterprise AI RAG Microservice",
    description="Python RAG Microservice supporting Docling/OCR, FAISS persistent vector storage, streaming chat with citation tracing, and deep document analytics.",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

UPLOAD_DIR = "data/uploads"
os.makedirs(UPLOAD_DIR, exist_ok=True)

DOCUMENT_REGISTRY: List[Dict[str, Any]] = []
vector_store = RAGVectorStore()

class ChatQuery(BaseModel):
    query: str
    top_k: Optional[int] = 5

class VersionComparisonRequest(BaseModel):
    original_text: str
    new_text: str

@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "service": "SDM-AI-RAG-Microservice",
        "vector_store_size": len(vector_store.metadata_store)
    }

@app.post("/api/ai/process")
def process_document(
    file: UploadFile = File(...),
    doc_id: str = Form(...),
    doc_title: str = Form(...)
):
    file_path = os.path.join(UPLOAD_DIR, f"{doc_id}_{file.filename}")
    try:
        with open(file_path, "wb") as buffer:
            shutil.copyfileobj(file.file, buffer)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to save file: {str(e)}")

    parsed = DocumentParser.extract_text(file_path, file.content_type)
    extracted_text = parsed["text"]
    metadata = parsed["metadata"]

    chunks = DocumentChunker.chunk_text(extracted_text)
    vector_store.add_documents(doc_id, doc_title, chunks)

    analytics = DocumentAnalyzer.analyze(extracted_text, doc_title, DOCUMENT_REGISTRY)

    registry_record = {
        "id": doc_id,
        "title": doc_title,
        "text": extracted_text,
        "filename": file.filename,
        "metadata": metadata
    }
    DOCUMENT_REGISTRY.append(registry_record)

    return {
        "doc_id": doc_id,
        "doc_title": doc_title,
        "extracted_text": extracted_text[:2000] + "..." if len(extracted_text) > 2000 else extracted_text,
        "metadata": metadata,
        "chunks_count": len(chunks),
        "analytics": analytics
    }

@app.post("/api/ai/chat")
async def chat_rag(payload: ChatQuery):
    retrieved = vector_store.search(payload.query, top_k=payload.top_k)
    generator = StreamingRAGChat.stream_chat_response(payload.query, retrieved)
    return StreamingResponse(generator, media_type="text/event-stream")

@app.post("/api/ai/compare-versions")
def compare_document_versions(payload: VersionComparisonRequest):
    comparison = DocumentAnalyzer.compare_versions(payload.original_text, payload.new_text)
    return comparison

@app.delete("/api/ai/documents/{doc_id}")
def delete_document_from_rag(doc_id: str):
    global DOCUMENT_REGISTRY
    vector_store.delete_document(doc_id)
    DOCUMENT_REGISTRY = [d for d in DOCUMENT_REGISTRY if d["id"] != doc_id]
    return {"status": "SUCCESS", "message": f"Document {doc_id} successfully purged from AI index."}
