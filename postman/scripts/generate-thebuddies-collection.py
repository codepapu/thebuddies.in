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

    p02_discovery = [
        req(
            "Companions filtered",
            "GET",
            "/api/v1/companions?city=Bengaluru&activity=GYM&language=hi",
            tests=STATUS_OK
            + """
var arr = pm.response.json();
if (arr.length) { pm.environment.set("companionId", arr[0].id); }
""",
        ),
        req(
            "Companion detail",
            "GET",
            "/api/v1/companions/{{companionId}}",
            tests=STATUS_OK,
        ),
        req("Icebreakers", "GET", "/api/v1/icebreakers", tests=STATUS_OK),
        req(
            "Favorite companion",
            "POST",
            "/api/v1/favorites/{{companionId}}",
            tests=STATUS_OK,
        ),
    ]

    p02_booking = [
        req(
            "Create booking request",
            "POST",
            "/api/v1/bookings",
            body={
                "companionId": "{{companionId}}",
                "activity": "GYM",
                "startsAt": "{{bookingStartsAt}}",
                "durationHours": 1,
                "mode": "ONLINE",
                "platonicAck": True,
                "whoPays": "EACH_OWN",
                "notes": "Postman smoke",
            },
            description="Set bookingStartsAt ISO future time; platonicAck required",
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.environment.set("bookingId", j.id);
pm.test("pending", function () { pm.expect(j.status).to.eql("PENDING"); });
""",
        ),
        req("List bookings", "GET", "/api/v1/bookings", tests=STATUS_OK),
        req(
            "Get booking",
            "GET",
            "/api/v1/bookings/{{bookingId}}",
            tests=STATUS_OK,
        ),
        req(
            "Accept booking (as companion)",
            "POST",
            "/api/v1/bookings/{{bookingId}}/accept",
            description="Switch accessToken to companion JWT first",
            tests=STATUS_OK,
        ),
        req(
            "Decline booking (alt flow)",
            "POST",
            "/api/v1/bookings/{{bookingId}}/decline",
            description="Use on a separate PENDING booking; returns alternates",
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "Propose reschedule",
            "POST",
            "/api/v1/bookings/{{bookingId}}/reschedule",
            body={"startsAt": "{{bookingStartsAt}}", "rainCheck": False},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "Start session",
            "POST",
            "/api/v1/bookings/{{bookingId}}/start",
            tests=STATUS_OK,
        ),
        req(
            "Propose overtime",
            "POST",
            "/api/v1/bookings/{{bookingId}}/overtime",
            body={"minutes": 30},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "Complete session",
            "POST",
            "/api/v1/bookings/{{bookingId}}/complete",
            tests=STATUS_OK,
        ),
        req(
            "End early",
            "POST",
            "/api/v1/bookings/{{bookingId}}/end-early",
            body={"reason": "Safety — ending early"},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "Cancel with reason",
            "POST",
            "/api/v1/bookings/{{bookingId}}/cancel",
            body={"reason": "Changed plans", "safety": False},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "No-show",
            "POST",
            "/api/v1/bookings/{{bookingId}}/no-show",
            body={"against": "COMPANION"},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
    ]

    p02_chat = [
        req(
            "Send chat message",
            "POST",
            "/api/v1/bookings/{{bookingId}}/messages",
            body={"body": "Hi buddy — gym at 7?"},
            description="Only after ACCEPTED/IN_PROGRESS; stranger gets 403",
            tests=STATUS_OK,
        ),
        req(
            "Chat history",
            "GET",
            "/api/v1/bookings/{{bookingId}}/messages",
            tests=STATUS_OK,
        ),
        req(
            "Leak soft-warn",
            "POST",
            "/api/v1/bookings/{{bookingId}}/messages",
            body={"body": "Call me on 9876543210 via WhatsApp"},
            description="Phone masked; leakWarned true",
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("leak warned", function () { pm.expect(j.leakWarned).to.eql(true); });
""",
        ),
        req(
            "Block user",
            "POST",
            "/api/v1/blocks",
            body={"userId": "{{companionId}}"},
            tests=STATUS_OK,
        ),
        req(
            "Report from chat",
            "POST",
            "/api/v1/reports",
            body={
                "bookingId": "{{bookingId}}",
                "reason": "OTHER",
                "details": "Postman report smoke",
            },
            tests=STATUS_OK,
        ),
        req("Notifications", "GET", "/api/v1/notifications", tests=STATUS_OK),
        req(
            "Presence heartbeat",
            "POST",
            "/api/v1/me/presence",
            tests=STATUS_OK,
        ),
    ]

    p03_call = [
        req(
            "Issue VOICE token",
            "POST",
            "/api/v1/bookings/{{bookingId}}/call/token",
            body={"mode": "VOICE"},
            description="Participant only; ACCEPTED/IN_PROGRESS; LiveKit JWT",
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("livekit", function () {
  pm.expect(j.provider).to.eql("LIVEKIT");
  pm.expect(j.recordingEnabled).to.eql(false);
  pm.expect(j.token).to.be.a("string");
});
""",
        ),
        req(
            "Issue VIDEO token",
            "POST",
            "/api/v1/bookings/{{bookingId}}/call/token",
            body={"mode": "VIDEO"},
            tests=STATUS_OK,
        ),
        req(
            "Call JOIN event",
            "POST",
            "/api/v1/bookings/{{bookingId}}/call/events",
            body={"eventType": "JOIN", "mode": "VOICE"},
            tests=STATUS_OK,
        ),
        req(
            "Call audit trail",
            "GET",
            "/api/v1/bookings/{{bookingId}}/call/audit",
            tests=STATUS_OK,
        ),
        req(
            "Report mid-call ends call",
            "POST",
            "/api/v1/bookings/{{bookingId}}/call/report-end",
            body={
                "reason": "CALL_SAFETY",
                "details": "Postman mid-call report",
                "mode": "VOICE",
            },
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("endCall", function () { pm.expect(j.endCall).to.eql(true); });
""",
        ),
    ]

    p04_nearby = [
        req(
            "Nearby search",
            "GET",
            "/api/v1/nearby?lat=12.9716&lng=77.5946&activity=GYM",
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("radius", function () { pm.expect(j.radiusKm).to.be.a("number"); });
""",
        ),
        req("City BLR bands", "GET", "/api/v1/cities/BLR", tests=STATUS_OK),
        req(
            "Suggest rate",
            "GET",
            "/api/v1/cities/BLR/suggest-rate?activity=GYM&locality=Indiranagar&tier=GOLD",
            tests=STATUS_OK,
        ),
        req(
            "Set service area",
            "PUT",
            "/api/v1/me",
            body={
                "serviceAreaLat": 12.9784,
                "serviceAreaLng": 77.6408,
                "sBand": "S2",
                "hourlyRateInr": 499,
            },
            tests=STATUS_OK,
        ),
        req(
            "Create offline booking",
            "POST",
            "/api/v1/bookings",
            body={
                "companionId": "{{companionId}}",
                "activity": "GYM",
                "startsAt": "{{bookingStartsAt}}",
                "durationHours": 1,
                "mode": "OFFLINE",
                "platonicAck": True,
                "meetupVenueType": "GYM",
                "meetupName": "Cult Indiranagar",
                "meetupLat": 12.9784,
                "meetupLng": 77.6408,
            },
            tests=STATUS_OK,
        ),
        req(
            "Check-in",
            "POST",
            "/api/v1/bookings/{{bookingId}}/check-in",
            body={"lat": 12.9784, "lng": 77.6408},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400]); });",
        ),
        req(
            "SOS",
            "POST",
            "/api/v1/bookings/{{bookingId}}/sos",
            body={"message": "Postman SOS"},
            tests="pm.test('responded', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,403]); });",
        ),
        req(
            "QR profile link",
            "GET",
            "/api/v1/me/qr",
            tests=STATUS_OK,
        ),
        req(
            "Create Nearby availability watch",
            "POST",
            "/api/v1/me/nearby-watches",
            body={"lat": 12.9784, "lng": 77.6408, "activity": "GYM"},
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("watch id", function () { pm.expect(j.id).to.be.ok; });
pm.test("channels", function () { pm.expect(j.channels).to.include("email"); });
pm.collectionVariables.set("nearbyWatchId", j.id);
""",
        ),
        req(
            "List Nearby watches",
            "GET",
            "/api/v1/me/nearby-watches",
            tests=STATUS_OK,
        ),
        req(
            "Companion presence (triggers availability notify)",
            "POST",
            "/api/v1/me/presence",
            tests=STATUS_OK,
        ),
    ]

    p05_billing = [
        req("Plans catalog", "GET", "/api/v1/billing/plans", tests=STATUS_OK),
        req("My subscription", "GET", "/api/v1/billing/me", tests=STATUS_OK),
        req(
            "Upgrade to GOLD",
            "POST",
            "/api/v1/billing/me/change-plan",
            body={"tier": "GOLD"},
            tests=STATUS_OK
            + """
var j = pm.response.json();
pm.test("gold", function () { pm.expect(j.tier).to.eql("GOLD"); });
""",
        ),
        req("Wallet", "GET", "/api/v1/billing/me/wallet", tests=STATUS_OK),
        req(
            "Schedule downgrade to SILVER",
            "POST",
            "/api/v1/billing/me/change-plan",
            body={"tier": "SILVER"},
            tests=STATUS_OK,
        ),
        req(
            "Business lead",
            "POST",
            "/api/v1/billing/business-leads",
            body={
                "companyName": "Postman Co",
                "contactEmail": "biz@example.com",
                "cities": "Bengaluru",
                "monthlyHours": 20,
            },
            tests=STATUS_OK,
        ),
        req(
            "Earnings calculator",
            "POST",
            "/api/v1/billing/earnings-calculator",
            body={
                "sessionsPerWeek": 4,
                "hoursPerSession": 2,
                "hourlyRateInr": 499,
                "platformFeePercent": 18,
            },
            tests=STATUS_OK,
        ),
        req(
            "Admin grant coins",
            "POST",
            "/api/v1/admin/billing/users/{{userId}}/coins",
            body={"amount": 25, "note": "Postman promo"},
            tests="pm.test('admin', function () { pm.expect(pm.response.code).to.be.oneOf([200,403]); });",
        ),
    ]

    p06_trust = [
        req("Public help", "GET", "/api/v1/public/help", bearer=False, tests=STATUS_OK),
        req("Public status", "GET", "/api/v1/public/status", bearer=False, tests=STATUS_OK),
        req("Legal index", "GET", "/api/v1/public/legal-index", bearer=False, tests=STATUS_OK),
        req("Changelog", "GET", "/api/v1/public/changelog", bearer=False, tests=STATUS_OK),
        req(
            "City waitlist",
            "POST",
            "/api/v1/public/city-waitlist",
            bearer=False,
            body={"email": "waitlist@example.com", "city": "Bengaluru"},
            tests=STATUS_OK,
        ),
        req("DPDP export", "GET", "/api/v1/trust/me/export", tests=STATUS_OK),
        req(
            "Support ticket",
            "POST",
            "/api/v1/trust/support-tickets",
            body={
                "email": "user@example.com",
                "category": "SAFETY",
                "subject": "Postman support",
                "body": "Functional test ticket",
            },
            tests=STATUS_OK,
        ),
        req(
            "Feedback",
            "POST",
            "/api/v1/trust/feedback",
            body={"kind": "BUG", "body": "Postman feedback"},
            tests=STATUS_OK,
        ),
        req(
            "Rate booking (needs COMPLETED {{bookingId}})",
            "POST",
            "/api/v1/trust/ratings",
            body={
                "bookingId": "{{bookingId}}",
                "stars": 5,
                "reviewText": "Platonic gym session",
                "feltSafe": True,
            },
            tests="pm.test('rate', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,404]); });",
        ),
        req(
            "Open dispute",
            "POST",
            "/api/v1/trust/disputes",
            body={
                "bookingId": "{{bookingId}}",
                "reasonCode": "NO_SHOW",
                "details": "Postman dispute",
            },
            tests="pm.test('dispute', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,404,409]); });",
        ),
        req(
            "Admin report queue",
            "GET",
            "/api/v1/admin/trust/reports",
            tests="pm.test('admin', function () { pm.expect(pm.response.code).to.be.oneOf([200,403]); });",
        ),
        req(
            "Admin flags",
            "GET",
            "/api/v1/admin/trust/flags",
            tests="pm.test('admin', function () { pm.expect(pm.response.code).to.be.oneOf([200,403]); });",
        ),
        req(
            "Admin analytics",
            "GET",
            "/api/v1/admin/trust/analytics",
            tests="pm.test('admin', function () { pm.expect(pm.response.code).to.be.oneOf([200,403]); });",
        ),
        req(
            "Admin create promo",
            "POST",
            "/api/v1/admin/trust/promo-codes",
            body={"code": "CAMPUS10", "coinAmount": 10, "maxRedemptions": 100},
            tests="pm.test('admin', function () { pm.expect(pm.response.code).to.be.oneOf([200,403,409]); });",
        ),
    ]

    p07_money = [
        req(
            "Payment status (public)",
            "GET",
            "/api/v1/payments/status",
            bearer=False,
            tests=STATUS_OK
            + """
pm.test('inr', function () { pm.expect(pm.response.json().currency).to.eql('INR'); });
""",
        ),
        req(
            "Earnings preview (public)",
            "GET",
            "/api/v1/payments/earnings-preview?amountPaise=50000&whoPays=EACH_OWN",
            bearer=False,
            tests=STATUS_OK
            + """
pm.test('earn', function () { pm.expect(pm.response.json().youEarnPaise).to.be.a('number'); });
""",
        ),
        req("SMS status (public)", "GET", "/api/v1/payments/sms/status", bearer=False, tests=STATUS_OK),
        req("Payout me", "GET", "/api/v1/payouts/me", tests=STATUS_OK),
        req(
            "Payout KYC",
            "POST",
            "/api/v1/payouts/me/kyc",
            body={"pan": "ABCDE1234F", "upi": "buddy@upi", "schedule": "WEEKLY"},
            tests=STATUS_OK,
        ),
        req(
            "Create booking payment (needs {{bookingId}})",
            "POST",
            "/api/v1/payments/booking",
            body={
                "bookingId": "{{bookingId}}",
                "amountPaise": 50000,
                "idempotencyKey": "postman-{{bookingId}}",
            },
            tests="""
pm.test('pay', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,403,404]); });
if (pm.response.code === 200) {
  var j = pm.response.json();
  pm.collectionVariables.set('paymentIntentId', j.id);
}
""",
        ),
        req(
            "Confirm stub payment",
            "POST",
            "/api/v1/payments/intents/{{paymentIntentId}}/confirm",
            body={},
            tests="pm.test('confirm', function () { pm.expect(pm.response.code).to.be.oneOf([200,400,404]); });",
        ),
        req("List invoices", "GET", "/api/v1/payments/invoices", tests=STATUS_OK),
        req(
            "DigiLocker stub",
            "POST",
            "/api/v1/payments/me/digilocker",
            body={"ref": "postman-stub"},
            tests=STATUS_OK,
        ),
        req(
            "INR spend caps",
            "POST",
            "/api/v1/payments/me/inr-caps",
            body={"dailyInrCapPaise": 200000, "weeklyInrCapPaise": 1000000},
            tests=STATUS_OK,
        ),
        req("Payout statement", "GET", "/api/v1/payouts/me/statement", tests=STATUS_OK),
        req(
            "Razorpay webhook stub",
            "POST",
            "/api/v1/public/payments/razorpay/webhook",
            bearer=False,
            body={"event": "payment.failed", "payload": {"payment": {"entity": {"id": "pay_x", "order_id": "order_x"}}}},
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
            folder(
                "P02 — Discovery",
                p02_discovery,
                "Filtered companions, detail, icebreakers, favorites.",
            ),
            folder(
                "P02 — Booking",
                p02_booking,
                "Request → accept → start/complete/cancel. Credits stub, platonic ack.",
            ),
            folder(
                "P02 — Chat",
                p02_chat,
                "Participant-only messages, leak soft-warn, reports, notifications.",
            ),
            folder(
                "P03 — LiveKit call",
                p03_call,
                "VOICE/VIDEO tokens for ACCEPTED bookings; stranger 403; audit; report-end.",
            ),
            folder(
                "P04 — Nearby / offline",
                p04_nearby,
                "Nearby radius, City1 bands, offline meetup + SOS + live-location AuthZ.",
            ),
            folder(
                "P05 — Subscriptions / coins",
                p05_billing,
                "Plans matrix, upgrade/downgrade, wallet ledger, admin grant, Business lead.",
            ),
            folder(
                "P06 — Trust / legal / ops",
                p06_trust,
                "Public help/status/legal, DPDP export, ratings/disputes, admin moderation + flags.",
            ),
            folder(
                "P07 — Money / SMS / KYC",
                p07_money,
                "INR stub/live Razorpay, escrow, payout KYC, DigiLocker stub, optional SMS status.",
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
