import os
import re
from typing import List, Dict, Any
from pypdf import PdfReader
import docx
from pptx import Presentation

try:
    from PIL import Image
    import pytesseract
except ImportError:
    pytesseract = None

class DocumentParser:
    @staticmethod
    def extract_text(file_path: str, mime_type: str = None) -> Dict[str, Any]:
        ext = os.path.splitext(file_path)[1].lower()
        content = ""
        metadata = {}
        try:
            if ext == ".pdf" or mime_type == "application/pdf":
                content, metadata = DocumentParser._parse_pdf(file_path)
            elif ext == ".docx" or mime_type == "application/vnd.openxmlformats-officedocument.wordprocessingml.document":
                content, metadata = DocumentParser._parse_docx(file_path)
            elif ext == ".pptx" or mime_type == "application/vnd.openxmlformats-officedocument.presentationml.presentation":
                content, metadata = DocumentParser._parse_pptx(file_path)
            elif ext in [".txt", ".md", ".json", ".csv", ".xml"]:
                content, metadata = DocumentParser._parse_txt(file_path)
            elif ext in [".png", ".jpg", ".jpeg", ".tiff", ".bmp"]:
                content, metadata = DocumentParser._parse_image(file_path)
            else:
                content, metadata = DocumentParser._parse_txt(file_path)
        except Exception as e:
            content = f"Error reading file {os.path.basename(file_path)}: {str(e)}"
            metadata = {"error": str(e)}
        return {"text": content, "metadata": metadata}

    @staticmethod
    def _parse_pdf(file_path: str) -> tuple:
        text_content = []
        metadata = {"pages": 0}
        try:
            reader = PdfReader(file_path)
            metadata["pages"] = len(reader.pages)
            for page in reader.pages:
                page_text = page.extract_text()
                if page_text:
                    text_content.append(page_text)
            full_text = "\n\n".join(text_content).strip()
            return full_text, metadata
        except Exception as e:
            return "", {"error": f"PDF parse error: {str(e)}"}

    @staticmethod
    def _parse_docx(file_path: str) -> tuple:
        try:
            doc = docx.Document(file_path)
            full_text = []
            for para in doc.paragraphs:
                if para.text.strip():
                    full_text.append(para.text)
            return "\n".join(full_text), {"paragraphs": len(doc.paragraphs)}
        except Exception as e:
            return "", {"error": f"DOCX parse error: {str(e)}"}

    @staticmethod
    def _parse_pptx(file_path: str) -> tuple:
        try:
            prs = Presentation(file_path)
            full_text = []
            for slide in prs.slides:
                for shape in slide.shapes:
                    if hasattr(shape, "text") and shape.text.strip():
                        full_text.append(shape.text)
            return "\n".join(full_text), {"slides": len(prs.slides)}
        except Exception as e:
            return "", {"error": f"PPTX parse error: {str(e)}"}

    @staticmethod
    def _parse_txt(file_path: str) -> tuple:
        try:
            with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
                content = f.read()
            return content, {"size": os.path.getsize(file_path)}
        except Exception as e:
            return "", {"error": f"TXT parse error: {str(e)}"}

    @staticmethod
    def _parse_image(file_path: str) -> tuple:
        if pytesseract is None:
            return "[OCR Engine Tesseract not loaded/available]", {"ocr": "failed"}
        try:
            img = Image.open(file_path)
            text = pytesseract.image_to_string(img)
            return text, {"format": img.format, "size": img.size}
        except Exception as e:
            return f"[OCR execution failed: {str(e)}]", {"error": str(e)}


class DocumentChunker:
    @staticmethod
    def chunk_text(text: str, chunk_size: int = 500, chunk_overlap: int = 50) -> List[Dict[str, Any]]:
        if not text:
            return []
        words = text.split()
        chunks = []
        i = 0
        chunk_index = 0
        while i < len(words):
            chunk_words = words[i : i + chunk_size]
            chunk_text = " ".join(chunk_words)
            chunks.append({
                "chunk_id": chunk_index,
                "text": chunk_text,
                "start_word": i,
                "end_word": min(i + chunk_size, len(words))
            })
            chunk_index += 1
            i += (chunk_size - chunk_overlap)
            if i >= len(words) or (chunk_size - chunk_overlap) <= 0:
                break
        return chunks
