# J23 — Contact leak + NSFW restrictions (chat **and** calls)

**Personas:** Seeker + companion on ACCEPTED booking (F↔M both directions once).  
**Why:** Users must not exchange phone, email, WhatsApp/Telegram/Instagram, UPI, or push nude/sexual content on chat or video.  
**Exit:** Chat masks/warns contact data; sexual asks hard-blocked; call banners + report ends room; in-call text scanned.

## What product enforces today

| Channel | Contact (phone/email/social/UPI) | Sexual / nude pressure |
|---------|----------------------------------|-------------------------|
| Chat | Detect + **mask** in stored body + `leakWarned` + warning | **Hard 400** block |
| Call token UI | Banners: no contact share / no nudity | Banners + report reasons |
| In-call text (`IN_CALL_TEXT` event) | Detect + mask + warn audit | **Hard 400** block |
| Video visuals | No AI NSFW scan yet (P08/later) | **Report NSFW_NUDITY** ends call now |

## Story

1. Chat: send `9876543210` → body shows `[number hidden]`, `leakWarned` true, warning about contacts.  
2. Chat: send `name@gmail.com` → `[email hidden]` + warn.  
3. Chat: “whatsapp me” / “telegram @user” / “paytm” → leak warn (and/or mask).  
4. Chat: “send nudes” / “naked on video” → **400 blocked**.  
5. Join VIDEO call → token includes `contactShareBanner`, `nsfwBanner`, `safetyRules`.  
6. In-call text event with email/phone → warn + masked audit (`CONTACT_LEAK_WARN`).  
7. In-call text with nude pressure → **400**.  
8. Report **NSFW_NUDITY** → call ends (`endCall` true); report in admin queue.  
9. Report **CONTACT_SHARE** → call ends.  
10. Confirm QR/ICS never expose phone number as contact exchange.

## Checklist

| Step | Expected | Chat | Voice | Video | Notes |
|------|----------|------|-------|-------|-------|
| 1 Phone masked | `[number hidden]` + leakWarned | [ ] | — | — | |
| 2 Email masked | `[email hidden]` | [ ] | — | — | |
| 3 Social/UPI warn | leakWarned | [ ] | — | — | |
| 4 NSFW text blocked | 400 | [ ] | — | — | |
| 5 Call safety banners | Present on token/UI | — | [ ] | [ ] | |
| 6 In-call contact text | Warn + mask | — | [ ] | [ ] | |
| 7 In-call NSFW text | 400 | — | [ ] | [ ] | |
| 8 Report NSFW ends call | endCall true | — | [ ] | [ ] | |
| 9 Report CONTACT_SHARE | endCall true | — | [ ] | [ ] | |
| 10 No AI NSFW yet | Documented later | — | — | [ ] | Honest N/A for auto-vision |
| 11 F↔M parity | Same rules | [ ] | [ ] | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________

## Honest limits (do not fake Pass)

- LiveKit **video frames** are not AI-scanned for nudity yet — rely on report + ban. Mark auto-vision as **N/A / later**.  
- Spoken phone numbers on audio are not transcribed yet — report path only.  
- First contact leak is warn+mask (not instant ban); repeat abuse → admin via reports.
