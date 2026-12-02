import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest


SCRIPT = Path(__file__).with_name("register-branch-job.sh")
SHA = "a" * 40
DIGEST = "sha256:" + "b" * 64
MOCK_AWS = """#!/usr/bin/env python3
import json
import os
import sys

args = sys.argv[1:]
if args[:2] == ["batch", "describe-job-definitions"]:
    print(json.dumps({"jobDefinitions": [
        {"revision": 1, "type": "container", "containerProperties": {"image": "old"}},
        {"revision": 2, "type": "container", "platformCapabilities": ["FARGATE"],
         "retryStrategy": {"attempts": 2},
         "containerProperties": {
             "image": "054614622558.dkr.ecr.eu-west-1.amazonaws.com/vol-qa/vft:latest",
             "jobRoleArn": "test-role", "environment": [{"name": "setting", "value": "value"}]}}
    ]}))
elif args[:2] == ["ecr", "describe-images"]:
    if os.environ.get("MISSING_IMAGE"):
        print("ImageNotFoundException", file=sys.stderr)
        sys.exit(1)
    assert "imageTag=sha-" + os.environ["IMAGE_SHA"] in args
    print(os.environ["DIGEST"])
elif args[:2] == ["batch", "register-job-definition"]:
    request = json.loads(args[args.index("--cli-input-json") + 1])
    with open(os.environ["REQUEST_FILE"], "w") as f:
        json.dump(request, f)
    print("arn:aws:batch:eu-west-1:123456789012:job-definition/vft-branch-1-1:1")
else:
    raise SystemExit("Unexpected AWS invocation: " + repr(args))
"""


class RegisterBranchJobTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.path = Path(self.tmp.name)
        aws = self.path / "aws"
        aws.write_text(MOCK_AWS)
        aws.chmod(0o755)
        self.env = {
            **os.environ,
            "PATH": f"{self.path}:{os.environ['PATH']}",
            "IMAGE_SHA": SHA,
            "DIGEST": DIGEST,
            "BATCH_JOB_DEFINITION": "existing",
            "DEFINITION_NAME": "vft-branch-1-1",
            "GITHUB_OUTPUT": str(self.path / "output"),
            "GITHUB_STEP_SUMMARY": str(self.path / "summary"),
            "REQUEST_FILE": str(self.path / "request.json"),
        }

    def run_script(self):
        return subprocess.run(["bash", str(SCRIPT)], env=self.env, capture_output=True, text=True)

    def test_registers_pinned_image_and_preserves_job_settings(self):
        result = self.run_script()
        self.assertEqual(result.returncode, 0, result.stderr)
        request = json.loads((self.path / "request.json").read_text())
        self.assertEqual(request["jobDefinitionName"], "vft-branch-1-1")
        self.assertEqual(
            request["containerProperties"]["image"],
            f"054614622558.dkr.ecr.eu-west-1.amazonaws.com/vol-qa/vft@{DIGEST}",
        )
        self.assertEqual(request["containerProperties"]["jobRoleArn"], "test-role")
        self.assertEqual(request["retryStrategy"], {"attempts": 2})
        self.assertIn("job_definition=arn:aws:batch:", (self.path / "output").read_text())

    def test_missing_image_fails_without_registering(self):
        self.env["MISSING_IMAGE"] = "1"
        result = self.run_script()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Build and push this commit", result.stderr)
        self.assertFalse((self.path / "request.json").exists())

    def test_invalid_sha_fails_without_registering(self):
        self.env["IMAGE_SHA"] = "main"
        result = self.run_script()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Expected a full 40-character commit SHA", result.stderr)
        self.assertFalse((self.path / "request.json").exists())


if __name__ == "__main__":
    unittest.main()
