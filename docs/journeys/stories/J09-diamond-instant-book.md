# J09 — Diamond Instant Book

**Personas:** Seeker Diamond + Companion Diamond (mixed genders OK; also same-gender pair once).  
**Exit:** Radius **25 km**; Instant Book create → **ACCEPTED** immediately; notify companion.

## Story

1. Admin or plan change → both users **DIAMOND**.  
2. Confirm entitlements.instantBook true; radiusKm 25.  
3. Seeker creates booking with `instantBook: true` → status ACCEPTED (not PENDING).  
4. Non-Diamond seeker or companion → Instant Book **403**.  
5. S5 rate only if rating/admin gate allows — otherwise blocked.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Both Diamond | instantBook true | [ ] | |
| 2 Instant create | ACCEPTED | [ ] | |
| 3 Companion notify | INSTANT notice | [ ] | |
| 4 Silver Instant Book | 403 | [ ] | |
| 5 Mixed gender pair | Works | [ ] | |
| 6 Same gender pair | Works | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
