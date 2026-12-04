import tempfile, unittest
from pathlib import Path
from tools.verify_junit_results import summarize

class GateTests(unittest.TestCase):
    def test_counts_real_cases(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d)/"TEST-a.xml"
            p.write_text('<testsuite tests="2" failures="0" errors="0" skipped="0"><testcase name="a"/><testcase name="b"/></testsuite>')
            self.assertEqual(summarize(Path(d)),(1,[2,0,0,0]))
    def test_rejects_empty_report(self):
        with tempfile.TemporaryDirectory() as d:
            with self.assertRaises(ValueError): summarize(Path(d))
    def test_rejects_metadata_without_cases(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d)/"TEST-a.xml").write_text('<testsuite tests="16"/>')
            with self.assertRaises(ValueError): summarize(Path(d))

if __name__=="__main__": unittest.main()
