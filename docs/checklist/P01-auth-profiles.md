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
- [ ] Google OAuth **tested** with real Google Cloud client
- [ ] Telegram login (bot start + link account) — optional but planned
- [ ] Logout / token clear on web
- [ ] Rate-limit OTP requests (Redis when docker; in-memory OK local)
- [ ] Captcha / bot check after N failed OTP (or stub hook)

## Must — account & age

- [ ] DOB / 18+ gate before first booking (hard block under 18)
- [ ] Dual role on one account: **Seeker** + **Companion** flags
- [x] User entity: email, role (USER/ADMIN), auth provider, status
- [x] Bootstrap admin email (`APP_BOOTSTRAP_ADMIN_EMAIL`)
- [ ] Hindi + English UI strings for auth screens (at least login)

## Must — profile

- [x] Display name update (`PUT /api/v1/me`)
- [ ] Profile photo upload → MinIO
- [ ] ID document upload for manual review (MinIO private)
- [ ] Profile completeness % / required fields before submit
- [ ] Intro text / bio (short, moderated)
- [ ] Activity interests tags (whitelist only)
- [ ] Gender (optional self-describe) — **equality**: all may seek & earn
- [ ] City + service localities (not home address)
- [ ] Display name privacy default (first + last initial)
- [ ] Photo gallery limit (e.g. max 6)
- [ ] 24h countdown UI (“Verify within Xh or deleted”)

## Must — verification & 24h delete

- [x] Status: DRAFT → PENDING_REVIEW → VERIFIED / REJECTED / DELETED
- [x] Submit for verification API
- [x] Admin list pending
- [x] Admin verify / reject
- [x] On signup set `deleteAfter` = now + 24h
- [x] On verify clear `deleteAfter`
- [x] Scheduled cleanup job marks expired unverified DELETED
- [ ] Cleanup **physically** removes or anonymizes PII after DELETED
- [ ] Unverified **never** returned from search / Nearby APIs
- [ ] Admin sees countdown + ID images
- [ ] Rejection reason emailed / shown to user

## Must — web screens

- [x] `/login` email OTP flow
- [x] `/me` profile panel
- [x] `/auth/callback` for Google redirect
- [ ] `/admin` verify queue UI (not only API)
- [ ] Auth error / empty / loading states

## Must — security

- [x] AuthZ on API for `/me` and `/admin` (JWT + ROLE_ADMIN)
- [ ] No UI-only admin gates
- [ ] Do not log OTP / tokens in docker/prod logs
- [ ] Semgrep clean after this phase

## OUT this phase

- [ ] ~~Chat / booking~~ → P02  
- [ ] ~~LiveKit~~ → P03  
- [ ] ~~Paid UPI / SMS OTP~~ → P07  
- [ ] ~~AI companion~~ → P08  

## Added from coverage audit

- [ ] Soft vibe / intent onboarding questions (DPDP-honest; not clinical therapy)
- [ ] Companion **go-live training quiz** (platonic rules) before Companion role active
- [ ] Verification reminders at ~6h and ~20h (email/Telegram/in-app)
- [ ] Admin **extend 24h once** (optional grace)
- [ ] Preference: modes offered — chat / voice / video / all (stored on profile)
- [ ] Avatar option (face optional / privacy)
- [ ] Intro **voice note or 15–30s video** (moderated)
- [ ] Portfolio link (optional; no off-platform payment asks)
- [ ] Terms version accept on signup + re-accept on major policy change
- [ ] Seeker vs Companion role toggles on one account (clear UX)
- [ ] Woman-safety **optional prefer filter** (not a ban on male earners)

## Second-pass (line-level — do not skip)

- [ ] Liveness selfie / face-match spot check (manual v1; DigiLocker later)
- [ ] Background **self-declaration** on Companion go-live (police-verify = v2 cities only)
- [ ] Re-take vibe quiz every **90 days** (or after major preference change)
- [ ] Soft copy: “We personalize matches from your answers” + Privacy Policy link
- [ ] Safety hold: high risk score → ID required before any chat
- [ ] Companion fitness gate: low boundary score → cannot enable Companion role
- [ ] No clinical labels ever (“depression score” never shown)
- [ ] Romance-intent → stricter platonic interstitial + limited rental unlock
- [ ] Aggression / boundary-reject answers → slower unlock / manual review
- [ ] Hide / **ghost mode** (appear offline; only favorites can see — optional)
- [ ] Photo visibility controls: public / members-only / after-match
- [ ] Session security: list active sessions + **logout all devices**
- [ ] Consent logs stored (18+, marketing, vibe personalization)
- [ ] Verification badge taxonomy: Email ✓ · Google ✓ · ID ✓ · Training ✓ · Face match ✓ (later)
- [ ] Skills / interest tags (chess, photography, cricket — **not** caste/religion)
- [ ] Avatar “real verified person” concept without forcing face on all calls

## DONE so far (re-verify)

Local email OTP + JWT + submit/verify APIs + 24h `deleteAfter` + web login/me — confirm on your machine with `admin@thebuddies.in`.
