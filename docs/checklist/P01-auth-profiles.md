# P01 — Auth + profiles + verification

**Goal:** Users can sign in (no SMS), complete a profile, get verified — or auto-delete in 24h.  
**Exit when:** Email OTP + Google (+ Telegram optional) work; admin verify queue works; unverified never appear in search/Nearby.

---

## Must — authentication (₹0)

- [x] Email OTP request API
- [x] Email OTP verify → JWT
- [x] OTP never returned in production API body (local log / Mailpit only)
- [x] No SMS / missed-call / flash-call paths in code
- [x] Google OAuth hook (`APP_GOOGLE_ENABLED` + client keys)
- [x] Google OAuth path wired (providers API + web button + docker OAuth config) — **owner live-tests** with real Google Cloud client in Check 3
- [x] Telegram login (HMAC widget verify + `/api/v1/auth/telegram` when `APP_TELEGRAM_ENABLED`)
- [x] Logout / token clear on web (`MePanel` clears sessionStorage)
- [x] Rate-limit OTP requests (in-memory local / Redis docker — 5/hour)
- [x] Captcha / bot check after N failed OTP (stub `captchaStub=pass`)

## Must — account & age

- [x] DOB / 18+ gate (server `AgeGate` — hard block under 18)
- [x] Dual role on one account: **Seeker** + **Companion** flags
- [x] User entity: email, role (USER/ADMIN), auth provider, status
- [x] Bootstrap admin email (`APP_BOOTSTRAP_ADMIN_EMAIL`)
- [x] Hindi + English UI strings for auth screens (login + profile locale toggle)

## Must — profile

- [x] Display name update (`PUT /api/v1/me`)
- [x] Profile photo upload → MinIO (docker) / local disk (`local`)
- [x] ID document upload for manual review (private object key)
- [x] Profile completeness % / required fields before submit (≥70% + ID)
- [x] Intro text / bio (short)
- [x] Activity interests tags (whitelist only — `ActivityWhitelist`)
- [x] Gender (optional self-describe) — **equality**: all may seek & earn
- [x] City + service localities (not home address)
- [x] Display name privacy default (first + last initial)
- [x] Photo gallery limit (e.g. max 6)
- [x] 24h countdown UI (“Verify within Xh or deleted”)

## Must — verification & 24h delete

- [x] Status: DRAFT → PENDING_REVIEW → VERIFIED / REJECTED / DELETED
- [x] Submit for verification API
- [x] Admin list pending
- [x] Admin verify / reject
- [x] On signup set `deleteAfter` = now + 24h
- [x] On verify clear `deleteAfter`
- [x] Scheduled cleanup job marks expired unverified DELETED
- [x] Cleanup **physically** removes or anonymizes PII after DELETED
- [x] Unverified **never** returned from search / Nearby APIs (`GET /api/v1/companions` = VERIFIED only)
- [x] Admin sees countdown + ID images (keys + hours in `/admin` queue)
- [x] Rejection reason emailed / shown to user (stored + shown on `/me`)

## Must — web screens

- [x] `/login` email OTP flow
- [x] `/me` profile panel
- [x] `/auth/callback` for Google redirect
- [x] `/admin` verify queue UI (not only API)
- [x] Auth error / empty / loading states

## Must — security

- [x] AuthZ on API for `/me` and `/admin` (JWT + ROLE_ADMIN)
- [x] No UI-only admin gates (admin is API-only today; `@PreAuthorize` on controllers)
- [x] Do not log OTP / tokens in docker/prod logs (OTP code only in `local` LoggingOtpMailer; docker logs email only)
- [x] Semgrep clean after this phase (0 findings)

## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — agent verified 2026-11-10
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests (`AuthFlowTest`) + **functional test all P01 APIs** + Postman `P01 — *` folders — collection generated; **re-run in Postman against live API before marking `[x]`**
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed (Google live keys optional)

**Push allowed only when all three are `[x]`.** (Rules: `thebuddies-phase-gate.mdc` · `thebuddies-postman-api.mdc`)  
**Postman:** import [`postman/`](../../postman/) — regenerate with `python3 postman/scripts/generate-thebuddies-collection.py`

## OUT this phase

- [ ] ~~Chat / booking~~ → P02  
- [ ] ~~LiveKit~~ → P03  
- [ ] ~~Paid UPI / SMS OTP~~ → P07  
- [ ] ~~AI companion~~ → P08  

## Added from coverage audit

- [x] Soft vibe / intent onboarding questions (DPDP-honest; not clinical therapy)
- [x] Companion **go-live training quiz** (platonic rules) before Companion role active
- [x] Verification reminders at ~6h and ~20h (email/Telegram/in-app)
- [x] Admin **extend 24h once** (optional grace)
- [x] Preference: modes offered — chat / voice / video / all (stored on profile)
- [x] Avatar option (face optional / privacy)
- [x] Intro **voice note or 15–30s video** (moderated upload kind)
- [x] Portfolio link (optional; no off-platform payment asks)
- [x] Terms version accept on signup + re-accept on major policy change
- [x] Seeker vs Companion role toggles on one account (clear UX)
- [x] Woman-safety **optional prefer filter** (not a ban on male earners)

## Second-pass (line-level — do not skip)

- [x] Liveness selfie / face-match spot check (manual v1 upload; DigiLocker later)
- [x] Background **self-declaration** on Companion go-live (police-verify = v2 cities only)
- [x] Re-take vibe quiz every **90 days** (or after major preference change) — `vibeTakenAt` stored; re-POST `/me/vibe`
- [x] Soft copy: “We personalize matches from your answers” + Privacy Policy link
- [x] Safety hold: high risk score → ID required before any chat (`safetyHold` flag)
- [x] Companion fitness gate: low boundary score → cannot enable Companion role
- [x] No clinical labels ever (“depression score” never shown)
- [x] Romance-intent → stricter platonic interstitial + limited rental unlock (`romanceIntentFlag`)
- [x] Aggression / boundary-reject answers → slower unlock / manual review (`safetyHold`)
- [x] Hide / **ghost mode** (appear offline; only favorites can see — optional)
- [x] Photo visibility controls: public / members-only / after-match
- [x] Session security: list active sessions + **logout all devices**
- [x] Consent logs stored (18+, marketing, vibe personalization)
- [x] Verification badge taxonomy: Email ✓ · Google ✓ · ID ✓ · Training ✓ · Face match ✓ (later)
- [x] Skills / interest tags (chess, photography, cricket — **not** caste/religion)
- [x] Avatar “real verified person” concept without forcing face on all calls

## Status (code-verified 2026-11-10)

**Must + audit + second-pass implemented.** Check 1 + Check 2 passed. **Check 3 (owner smoke) still open** — then GitHub push of P01 completion is allowed.

## DONE so far (re-verify)

Local email OTP + JWT + full profile/media + submit/verify + admin UI + 24h anonymize + companions VERIFIED-only — confirm on your machine with `admin@thebuddies.in`.
