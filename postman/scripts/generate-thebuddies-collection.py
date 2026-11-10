#!/usr/bin/env python3
"""
Generate The Buddies Postman Collection v2.1 (phase / flow-wise).

Run from repo root:
  python3 postman/scripts/generate-thebuddies-collection.py

Author: code.papu
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "collections" / "TheBuddies-REST-Flows.postman_collection.json"


def req(
    name: str,
    method: str,
    path: str,
    *,
    body: dict | None = None,
    description: str = "",
    bearer: bool = True,
    tests: str | None = None,
    formdata: list[dict] | None = None,
) -> dict:
    path_parts = [p for p in path.strip("/").split("/") if p]
    item: dict = {
        "name": name,
        "request": {
            "method": method.upper(),
            "header": [{"key": "Accept", "value": "application/json"}],
            "url": {
                "raw": "{{baseUrl}}" + path,
                "host": ["{{baseUrl}}"],
                "path": path_parts,
            },
            "description": description,
        },
    }
    if bearer:
        item["request"]["auth"] = {
            "type": "bearer",
            "bearer": [{"key": "token", "value": "{{accessToken}}", "type": "string"}],
        }
    else:
        item["request"]["auth"] = {"type": "noauth"}
    if body is not None:
        item["request"]["header"].append({"key": "Content-Type", "value": "application/json"})
        item["request"]["body"] = {
            "mode": "raw",
            "raw": json.dumps(body, indent=2),
            "options": {"raw": {"language": "json"}},
        }
    if formdata is not None:
        item["request"]["body"] = {"mode": "formdata", "formdata": formdata}
    if tests:
        item["event"] = [
            {
                "listen": "test",
                "script": {
                    "type": "text/javascript",
                    "exec": tests.strip().splitlines(),
                },
            }
        ]
    return item


def folder(name: str, items: list[dict], description: str = "") -> dict:
    return {"name": name, "description": description, "item": items}


SAVE_TOKEN = """
pm.test("status ok", function () { pm.expect(pm.response.code).to.be.oneOf([200, 202]); });
var j = pm.response.json();
if (j.accessToken) { pm.environment.set("accessToken", j.accessToken); }
if (j.user && j.user.id) { pm.environment.set("userId", j.user.id); }
"""

STATUS_OK = """
pm.test("status 2xx", function () { pm.expect(pm.response.code).to.be.within(200, 299); });
"""

STATUS_FORBIDDEN = """
pm.test("forbidden under-18 or AuthZ", function () { pm.expect(pm.response.code).to.eql(403); });
"""


def build() -> dict:
    p01_auth = [
        req(
            "Providers",
            "GET",
            "/api/v1/auth/providers",
            bearer=False,
            description="Lists email/Google/Telegram; sms always false",
            tests=STATUS_OK
            + '\npm.test("no sms", function () { pm.expect(pm.response.json().sms).to.eql(false); });',
        ),
        req(
            "Request email OTP",
            "POST",
            "/api/v1/auth/email/request-otp",
            bearer=False,
            body={"email": "{{adminEmail}}"},
            description="Rate-limited; OTP never in body — check API logs (local) or Mailpit",
            tests="""
pm.test("accepted", function () { pm.expect(pm.response.code).to.eql(202); });
pm.test("no otp field", function () {
  var j = pm.response.json();
  pm.expect(j.code).to.be.undefined;
  pm.expect(j.otp).to.be.undefined;
});
""",
        ),
        req(
            "Verify email OTP → JWT",
            "POST",
            "/api/v1/auth/email/verify-otp",
            bearer=False,
            body={
                "email": "{{adminEmail}}",
                "code": "{{otpCode}}",
                "captchaStub": "pass",
            },
            description="Set otpCode from local API logs before run",
            tests=SAVE_TOKEN,
        ),
        req(
            "Health",
            "GET",
            "/api/v1/health",
            bearer=False,
            tests=STATUS_OK,
        ),
    ]

    p01_profile = [
        req("GET /me", "GET", "/api/v1/me", tests=STATUS_OK),
        req(
            "PUT /me profile (18+)",
            "PUT",
            "/api/v1/me",
            body={
                "displayName": "Admin Buddy",
                "dateOfBirth": "2000-01-15",
                "bio": "Platonic gym and study buddy.",
                "city": "Bengaluru",
                "serviceLocalities": "Indiranagar,Koramangala",
                "activities": "GYM,STUDY",
                "skillsTags": "chess,photography",
                "modesOffered": "ALL",
                "seekerEnabled": True,
                "displayNamePrivacy": True,
                "preferWomenCompanions": False,
                "photoVisibility": "PUBLIC",
                "termsAccepted": True,
                "consentVibe": True,
                "consentMarketing": False,
            },
            tests=STATUS_OK
            + '\npm.test("completeness", function () { pm.expect(pm.response.json().completenessPercent).to.be.a("number"); });',
        ),
        req(
            "PUT /me under-18 (expect 403)",
            "PUT",
            "/api/v1/me",
            body={"dateOfBirth": "2015-01-01"},
            description="Age gate — must fail closed",
            tests=STATUS_FORBIDDEN,
        ),
        req(
            "Upload ID document (multipart)",
            "POST",
            "/api/v1/me/media",
            formdata=[
                {"key": "kind", "value": "id", "type": "text"},
                {
                    "key": "file",
                    "type": "file",
                    "src": "",
                    "description": "Select a small PNG/JPG in Postman before send",
                },
            ],
            description="kind=id|avatar|liveness|intro|gallery",
            tests=STATUS_OK,
        ),
        req(
            "Pass training quiz",
            "POST",
            "/api/v1/me/training-quiz/pass",
            tests=STATUS_OK,
        ),
        req(
            "Background self-declaration",
            "POST",
            "/api/v1/me/background-declaration",
            tests=STATUS_OK,
        ),
        req(
            "Soft vibe answers",
            "POST",
            "/api/v1/me/vibe",
            body={
                "answersJson": '{"energy":"balanced","intent":"friends"}',
                "consentVibe": True,
                "romanceIntent": False,
                "companionFitnessOk": True,
                "safetyHold": False,
            },
            tests=STATUS_OK,
        ),
        req(
            "Submit verification",
            "POST",
            "/api/v1/me/submit-verification",
            tests=STATUS_OK
            + '\npm.test("pending", function () { pm.expect(pm.response.json().status).to.eql("PENDING_REVIEW"); });',
        ),
        req(
            "List sessions",
            "GET",
            "/api/v1/me/sessions",
            tests=STATUS_OK,
        ),
    ]

    p01_admin = [
        req(
            "Admin pending queue",
            "GET",
            "/api/v1/admin/profiles/pending",
            description="ROLE_ADMIN only",
            tests=STATUS_OK
            + """
var arr = pm.response.json();
if (arr.length) { pm.environment.set("pendingUserId", arr[0].id); }
""",
        ),
        req(
            "Admin verify",
            "POST",
            "/api/v1/admin/profiles/{{pendingUserId}}/verify",
            tests=STATUS_OK
            + '\npm.test("verified", function () { pm.expect(pm.response.json().status).to.eql("VERIFIED"); });',
        ),
        req(
            "Admin reject (sample)",
            "POST",
            "/api/v1/admin/profiles/{{pendingUserId}}/reject",
            body={"reason": "Please reupload clearer ID"},
            description="Use on a separate pending user; skip if already verified",
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,404]); });",
        ),
        req(
            "Admin extend 24h",
            "POST",
            "/api/v1/admin/profiles/{{pendingUserId}}/extend-24h",
            description="Once per account; may 400 if already extended",
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,404]); });",
        ),
    ]

    p01_discovery = [
        req(
            "Companions list (VERIFIED only)",
            "GET",
            "/api/v1/companions",
            description="Unverified must never appear",
            tests=STATUS_OK,
        ),
        req(
            "Companions by city",
            "GET",
            "/api/v1/companions?city=Bengaluru",
            tests=STATUS_OK,
        ),
    ]

    return {
        "info": {
            "name": "The Buddies REST Flows",
            "description": (
                "Phase/flow-wise API smoke for thebuddies.in. "
                "Auth: email OTP + JWT Bearer. No SMS. "
                "Regenerate: python3 postman/scripts/generate-thebuddies-collection.py"
            ),
            "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
            "_postman_id": "thebuddies-rest-flows",
        },
        "item": [
            folder(
                "P01 — Auth",
                p01_auth,
                "Email OTP, providers, health. Set otpCode from API logs after request-otp.",
            ),
            folder(
                "P01 — Profile",
                p01_profile,
                "DOB 18+, completeness, media, vibe, submit verification, sessions.",
            ),
            folder(
                "P01 — Admin verify",
                p01_admin,
                "Pending queue, verify, reject reason, extend 24h. Requires ROLE_ADMIN.",
            ),
            folder(
                "P01 — Discovery",
                p01_discovery,
                "Verified companions only (prep for Nearby).",
            ),
        ],
        "variable": [
            {"key": "baseUrl", "value": "http://localhost:8080"},
        ],
    }


def main() -> None:
    OUT.parent.mkdir(parents=True, exist_ok=True)
    data = build()
    OUT.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {OUT}")


if __name__ == "__main__":
    main()
