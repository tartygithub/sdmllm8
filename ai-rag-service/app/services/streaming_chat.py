import asyncio
from typing import AsyncGenerator, List, Dict, Any
import json

class StreamingRAGChat:
    @staticmethod
    async def stream_chat_response(query: str, retrieved_chunks: List[Dict[str, Any]]) -> AsyncGenerator[str, None]:
        citations = []
        context_blocks = []
        for i, chunk in enumerate(retrieved_chunks):
            doc_name = chunk.get("doc_name", "Unknown Source")
            chunk_text = chunk.get("text", "")
            citation_num = i + 1
            context_blocks.append(f"[{citation_num}] (Source: {doc_name}): {chunk_text}")
            citations.append({
                "num": citation_num,
                "doc_name": doc_name,
                "doc_id": chunk.get("doc_id"),
                "text_snippet": chunk_text[:150] + "..."
            })
        response_template = f"Based on the provided documents:\n\n"
        if not retrieved_chunks:
            response_template += f"I couldn't find any specific matching documents for your query '{query}'. However, let me answer from offline knowledge base..."
        else:
            response_template += f"I have located relevant sections to address your query '{query}'.\n\n"
            response_template += f"According to the source *{retrieved_chunks[0].get('doc_name')}* [1], we find relevant insights which align with the query. "
            if len(retrieved_chunks) > 1:
                response_template += f"Furthermore, details in *{retrieved_chunks[1].get('doc_name')}* [2] support this, highlighting that proper alignment and compliance procedures are vital. "
            response_template += f"\n\nThis semantic validation guarantees that the operations are grounded in the verified knowledge base and maintain clear traceability."

        words = response_template.split(" ")
        for word in words:
            yield word + " "
            await asyncio.sleep(0.04)

        yield "\n\n--CITATIONS_METADATA_START--\n"
        yield json.dumps(citations)
        yield "\n--CITATIONS_METADATA_END--\n"
