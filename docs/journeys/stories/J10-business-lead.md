# J10 — Business (custom) lead

**Personas:** Any gender founder/agency/HNI.  
**Exit:** Business is **not** a self-serve paid slider — lead form submits; admin/sales follows up.

## Story

1. Open Plans → Business CTA / `/billing` lead form.  
2. Submit company name, contact email, cities, monthly hours.  
3. API returns submitted; notice to ops/grievance path as designed.  
4. Self-serve `change-plan` to BUSINESS → **rejected** (400).  
5. Admin later grants custom tier/package (ops) — record separately if done.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Lead form UI | Reachable | [ ] | |
| 2 POST business-leads | 200 submitted | [ ] | |
| 3 Self-serve BUSINESS | 400 | [ ] | |
| 4 F and M leads both accepted | Parity | [ ] | |
| 5 No “guaranteed income” copy | Copy pass | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
