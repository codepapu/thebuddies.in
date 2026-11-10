# The Buddies Postman collections

Importable Postman **Collection v2.1** + **Environment** for phase/flow API smoke against Spring Boot:

`http://localhost:8080/api/v1`

Auth: **Email OTP → JWT Bearer** (Google / Telegram when enabled). **No SMS.**

Author: **code.papu**

Related rule: [`.cursor/rules/thebuddies-postman-api.mdc`](../.cursor/rules/thebuddies-postman-api.mdc)  
Phase push gate: [`.cursor/rules/thebuddies-phase-gate.mdc`](../.cursor/rules/thebuddies-phase-gate.mdc)

---

## Import

1. Import `environments/TheBuddies-Local.postman_environment.json` → select **The Buddies Local**
2. Import `collections/TheBuddies-REST-Flows.postman_collection.json`
3. Start API (`local` profile): OTP codes appear in API logs
4. Run **P01 — Auth → Request email OTP**, paste code into `otpCode`, then **Verify**

Demo admin: `admin@thebuddies.in` (bootstrap role ADMIN).

---

## Regenerate after API changes

```bash
python3 postman/scripts/generate-thebuddies-collection.py
```

Flow index: [`flows/README.md`](flows/README.md)

---

## Phase exit requirement

Before `git push` of a completed phase:

1. Functionally test **all** Must APIs for that phase  
2. Ensure this collection’s phase folder covers them  
3. Mark Check 2 on `docs/checklist/P0x-*.md`  
4. Owner Check 3 → then push  

Swagger (`/swagger-ui.html`) is complementary — **not** a substitute for Postman flows.
