import unittest
from app.main import app

class TestAIMicroservice(unittest.TestCase):
    def test_health_check(self):
        from app.main import health_check
        res = health_check()
        self.assertEqual(res["status"], "UP")
        self.assertEqual(res["service"], "SDM-AI-RAG-Microservice")

    def test_version_comparison(self):
        from app.main import compare_document_versions, VersionComparisonRequest
        payload = VersionComparisonRequest(
            original_text="This is the original introduction compliance code.",
            new_text="This is the newly structured introduction compliance code with additions."
        )
        res = compare_document_versions(payload)
        self.assertIn("similarity_index", res)
        self.assertIn("net_difference", res)

if __name__ == "__main__":
    unittest.main()
