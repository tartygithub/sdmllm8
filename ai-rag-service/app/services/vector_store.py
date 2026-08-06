import os
import json
import numpy as np
from typing import List, Dict, Any, Tuple
from sentence_transformers import SentenceTransformer
import faiss

class RAGVectorStore:
    def __init__(self, index_dir: str = "data/faiss_indexes", model_name: str = "all-MiniLM-L6-v2"):
        self.index_dir = index_dir
        self.model_name = model_name
        os.makedirs(index_dir, exist_ok=True)
        os.environ["HF_HUB_DISABLE_SYMLINKS_WARNING"] = "1"
        self.model = SentenceTransformer(model_name)
        self.dimension = self.model.get_sentence_embedding_dimension()
        self.index_path = os.path.join(index_dir, "faiss_index.bin")
        self.meta_path = os.path.join(index_dir, "meta.json")
        self.index = None
        self.metadata_store: List[Dict[str, Any]] = []
        self._load_index()

    def _load_index(self):
        if os.path.exists(self.index_path) and os.path.exists(self.meta_path):
            try:
                self.index = faiss.read_index(self.index_path)
                with open(self.meta_path, "r", encoding="utf-8") as f:
                    self.metadata_store = json.load(f)
            except Exception as e:
                self._create_empty_index()
        else:
            self._create_empty_index()

    def _create_empty_index(self):
        self.index = faiss.IndexFlatIP(self.dimension)
        self.metadata_store = []
        self.save()

    def save(self):
        faiss.write_index(self.index, self.index_path)
        with open(self.meta_path, "w", encoding="utf-8") as f:
            json.dump(self.metadata_store, f, indent=2)

    def add_documents(self, doc_id: str, doc_name: str, chunks: List[Dict[str, Any]]):
        if not chunks:
            return
        texts = [chunk["text"] for chunk in chunks]
        embeddings = self.model.encode(texts, convert_to_numpy=True, show_progress_bar=False)
        faiss.normalize_L2(embeddings)
        self.index.add(embeddings)
        start_idx = len(self.metadata_store)
        for i, chunk in enumerate(chunks):
            self.metadata_store.append({
                "doc_id": doc_id,
                "doc_name": doc_name,
                "chunk_id": chunk["chunk_id"],
                "text": chunk["text"],
                "global_idx": start_idx + i
            })
        self.save()

    def search(self, query: str, top_k: int = 5) -> List[Dict[str, Any]]:
        if self.index.ntotal == 0:
            return []
        query_vector = self.model.encode([query], convert_to_numpy=True, show_progress_bar=False)
        faiss.normalize_L2(query_vector)
        scores, indices = self.index.search(query_vector, min(top_k, self.index.ntotal))
        results = []
        for score, idx in zip(scores[0], indices[0]):
            if idx == -1 or idx >= len(self.metadata_store):
                continue
            meta = self.metadata_store[idx].copy()
            meta["score"] = float(score)
            results.append(meta)
        return results

    def delete_document(self, doc_id: str):
        remaining_meta = [m for m in self.metadata_store if m["doc_id"] != doc_id]
        self.index = faiss.IndexFlatIP(self.dimension)
        self.metadata_store = []
        if remaining_meta:
            texts = [m["text"] for m in remaining_meta]
            embeddings = self.model.encode(texts, convert_to_numpy=True, show_progress_bar=False)
            faiss.normalize_L2(embeddings)
            self.index.add(embeddings)
            for i, meta in enumerate(remaining_meta):
                meta["global_idx"] = i
                self.metadata_store.append(meta)
        self.save()
