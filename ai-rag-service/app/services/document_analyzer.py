import re
import math
from typing import Dict, Any, List

class DocumentAnalyzer:
    @staticmethod
    def analyze(text: str, filename: str, existing_docs: List[Dict[str, Any]] = None) -> Dict[str, Any]:
        if existing_docs is None:
            existing_docs = []
        summary = DocumentAnalyzer._generate_summary(text, filename)
        missing_sections = DocumentAnalyzer._detect_missing_sections(text)
        compliance_score, risk_assessment = DocumentAnalyzer._assess_compliance_and_risk(text)
        suggested_improvements = DocumentAnalyzer._suggest_improvements(text, missing_sections, compliance_score)
        quality_score = DocumentAnalyzer._calculate_quality_score(text, compliance_score, len(missing_sections))
        duplicate_detected, duplicate_doc_id = DocumentAnalyzer._detect_duplicates(text, existing_docs)
        similar_docs = DocumentAnalyzer._find_similar_documents(text, existing_docs)
        return {
            "summary": summary,
            "missing_sections": missing_sections,
            "compliance_score": compliance_score,
            "suggested_improvements": suggested_improvements,
            "similar_documents": similar_docs,
            "risk_assessment": risk_assessment,
            "quality_score": quality_score,
            "duplicate_detected": duplicate_detected,
            "duplicate_of_document_id": duplicate_doc_id
        }

    @staticmethod
    def _generate_summary(text: str, filename: str) -> str:
        if not text or len(text.strip()) < 10:
            return f"The document '{filename}' is empty or contains no readable text."
        paragraphs = [p.strip() for p in text.split("\n") if len(p.strip()) > 30]
        if not paragraphs:
            paragraphs = [text[:300]]
        intro = f"This document, titled '{filename}', covers key corporate frameworks and operational directives. "
        highlights = "\n".join([f"- {p[:120]}..." for p in paragraphs[:3]])
        return f"{intro}\n\nKey Highlights and Core Focus Areas:\n{highlights}"

    @staticmethod
    def _detect_missing_sections(text: str) -> List[str]:
        standard_sections = {
            "Introduction & Objective": ["introduction", "objective", "purpose", "scope"],
            "Roles & Responsibilities": ["roles", "responsibilities", "ownership", "duties"],
            "Compliance & Governance": ["compliance", "governance", "legal", "regulatory"],
            "Information Security & Privacy": ["security", "privacy", "confidentiality", "gdpr", "data protection"],
            "Terms & Definitions": ["definitions", "terminology", "glossary"],
            "Revision History & Approvals": ["revision history", "version control", "amendment", "approvals"]
        }
        text_lower = text.lower()
        missing = []
        for section, keywords in standard_sections.items():
            found = False
            for kw in keywords:
                if kw in text_lower:
                    found = True
                    break
            if not found:
                missing.append(section)
        return missing

    @staticmethod
    def _assess_compliance_and_risk(text: str) -> tuple:
        text_lower = text.lower()
        mandatory_terms = ["shall", "must", "required", "will comply", "standards"]
        violations_terms = ["penalty", "breach", "violation", "non-compliance", "risk"]
        mandatory_count = sum(len(re.findall(r'\b' + re.escape(term) + r'\b', text_lower)) for term in mandatory_terms)
        violations_count = sum(len(re.findall(r'\b' + re.escape(term) + r'\b', text_lower)) for term in violations_terms)
        base_score = 75.0
        base_score += min(mandatory_count * 2.5, 25.0)
        base_score -= min(violations_count * 3.0, 35.0)
        compliance_score = max(min(round(base_score, 1), 100.0), 10.0)
        if compliance_score >= 85:
            risk_level = "LOW"
            risk_desc = "The document exhibits exceptional compliance governance. Mandatory clauses are explicitly detailed, with highly minimized liability exposure."
        elif compliance_score >= 60:
            risk_level = "MEDIUM"
            risk_desc = "Moderate risk exposure identified. Certain critical elements (such as privacy guidelines or security duties) may be loosely defined."
        else:
            risk_level = "HIGH"
            risk_desc = "Significant compliance risk. Critical governing sections are missing or ambiguous. Review and adjustment are urgently recommended."
        return compliance_score, {"risk_level": risk_level, "risk_description": risk_desc}

    @staticmethod
    def _suggest_improvements(text: str, missing_sections: List[str], compliance_score: float) -> List[str]:
        suggestions = []
        if missing_sections:
            suggestions.append(f"Incorporate missing foundational sections: {', '.join(missing_sections)} to establish full document integrity.")
        if compliance_score < 80:
            suggestions.append("Clarify legal and operational bindings by swapping loose words (e.g., 'should', 'can') with absolute directives ('must', 'shall').")
        if len(text.split()) < 200:
            suggestions.append("Expand section details to provide enough context for operators, auditors, and workflow reviewers.")
        suggestions.append("Maintain an active revision history log near the end of the document to ensure compliance auditing readiness.")
        return suggestions

    @staticmethod
    def _calculate_quality_score(text: str, compliance_score: float, missing_count: int) -> float:
        words = len(text.split())
        if words == 0:
            return 0.0
        structure_penalty = missing_count * 10.0
        length_factor = min(words / 1000.0 * 20.0, 20.0)
        quality = compliance_score - structure_penalty + length_factor
        return max(min(round(quality, 1), 100.0), 0.0)

    @staticmethod
    def _detect_duplicates(text: str, existing_docs: List[Dict[str, Any]]) -> tuple:
        if not text or not existing_docs:
            return False, None
        text_sig = DocumentAnalyzer._shingle_fingerprint(text)
        for doc in existing_docs:
            doc_text = doc.get("text", "")
            if not doc_text:
                continue
            doc_sig = DocumentAnalyzer._shingle_fingerprint(doc_text)
            intersection = len(text_sig.intersection(doc_sig))
            union = len(text_sig.union(doc_sig))
            if union > 0:
                jaccard = intersection / union
                if jaccard > 0.85:
                    return True, doc.get("id")
        return False, None

    @staticmethod
    def _find_similar_documents(text: str, existing_docs: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
        if not text or not existing_docs:
            return []
        text_sig = DocumentAnalyzer._shingle_fingerprint(text)
        similar = []
        for doc in existing_docs:
            doc_text = doc.get("text", "")
            if not doc_text:
                continue
            doc_sig = DocumentAnalyzer._shingle_fingerprint(doc_text)
            intersection = len(text_sig.intersection(doc_sig))
            union = len(text_sig.union(doc_sig))
            jaccard = (intersection / union) if union > 0 else 0.0
            if jaccard > 0.1:
                similar.append({
                    "document_id": doc.get("id"),
                    "title": doc.get("title"),
                    "similarity_score": round(jaccard, 3)
                })
        return sorted(similar, key=lambda x: x["similarity_score"], reverse=True)[:5]

    @staticmethod
    def _shingle_fingerprint(text: str, k: int = 4) -> set:
        clean = re.sub(r'\s+', ' ', text.lower()).strip()
        words = clean.split()
        shingles = set()
        for i in range(len(words) - k + 1):
            shingles.add(" ".join(words[i : i + k]))
        return shingles

    @staticmethod
    def compare_versions(v1_text: str, v2_text: str) -> Dict[str, Any]:
        v1_words = v1_text.split()
        v2_words = v2_text.split()
        s1 = set(v1_words)
        s2 = set(v2_words)
        added_words = list(s2 - s1)[:30]
        deleted_words = list(s1 - s2)[:30]
        return {
            "total_words_original": len(v1_words),
            "total_words_new": len(v2_words),
            "net_difference": len(v2_words) - len(v1_words),
            "similarity_index": round(len(s1.intersection(s2)) / max(len(s1.union(s2)), 1), 3),
            "sample_added_vocabulary": added_words,
            "sample_removed_vocabulary": deleted_words
        }
