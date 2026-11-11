const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export function apiBase() {
  return API_URL;
}

async function parseError(res: Response) {
  const data = await res.json().catch(() => ({}));
  throw new Error(
    (data as { detail?: string }).detail ?? `Request failed (${res.status})`,
  );
}

export async function fetchApiHealth(): Promise<{
  status: string;
  service: string;
  brand: string;
} | null> {
  try {
    const res = await fetch(`${API_URL}/api/v1/health`, {
      next: { revalidate: 10 },
    });
    if (!res.ok) {
      return null;
    }
    return res.json();
  } catch {
    return null;
  }
}

export async function fetchAuthProviders() {
  const res = await fetch(`${API_URL}/api/v1/auth/providers`);
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<{
    emailOtp: boolean;
    google: boolean;
    telegram: boolean;
    telegramBotUsername: string;
    googleAuthUrl: string;
    sms: boolean;
  }>;
}

export async function requestEmailOtp(email: string) {
  const res = await fetch(`${API_URL}/api/v1/auth/email/request-otp`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email }),
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<{ message: string; email: string; channel: string }>;
}

export async function verifyEmailOtp(
  email: string,
  code: string,
  captchaStub?: string,
) {
  const res = await fetch(`${API_URL}/api/v1/auth/email/verify-otp`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, code, captchaStub }),
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<{
    accessToken: string;
    user: {
      id: string;
      email: string;
      role: string;
      status: string;
      deleteAfter: string;
    };
  }>;
}

export type MeProfile = {
  id: string;
  email: string;
  displayName: string;
  publicDisplayName: string;
  role: string;
  status: string;
  deleteAfter: string;
  hoursUntilDelete: number;
  dateOfBirth: string;
  bio: string;
  genderSelf: string;
  city: string;
  serviceLocalities: string;
  activities: string;
  skillsTags: string;
  modesOffered: string;
  seekerEnabled: boolean;
  companionEnabled: boolean;
  ghostMode: boolean;
  displayNamePrivacy: boolean;
  preferWomenCompanions: boolean;
  photoVisibility: string;
  portfolioUrl: string;
  completenessPercent: number;
  rejectReason: string;
  idDocumentKey: string;
  avatarKey: string;
  trainingQuizPassed: boolean;
  backgroundSelfDeclared: boolean;
  termsVersionAccepted: string;
  allowedActivities: string[];
  badges: Record<string, boolean>;
};

export async function fetchMe(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function updateProfile(
  token: string,
  body: Record<string, unknown>,
) {
  const res = await fetch(`${API_URL}/api/v1/me`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function submitVerification(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me/submit-verification`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function uploadMedia(
  token: string,
  kind: string,
  file: File,
) {
  const form = new FormData();
  form.append("kind", kind);
  form.append("file", file);
  const res = await fetch(`${API_URL}/api/v1/me/media`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
    body: form,
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function passTrainingQuiz(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me/training-quiz/pass`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function declareBackground(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me/background-declaration`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function saveVibe(
  token: string,
  answersJson: string,
  opts: {
    romanceIntent?: boolean;
    companionFitnessOk?: boolean;
    safetyHold?: boolean;
  },
) {
  const res = await fetch(`${API_URL}/api/v1/me/vibe`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      answersJson,
      consentVibe: true,
      romanceIntent: opts.romanceIntent ?? false,
      companionFitnessOk: opts.companionFitnessOk ?? true,
      safetyHold: opts.safetyHold ?? false,
    }),
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function revokeAllSessions(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me/sessions/revoke-all`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
}

export async function fetchPendingProfiles(token: string) {
  const res = await fetch(`${API_URL}/api/v1/admin/profiles/pending`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile[]>;
}

export async function adminVerify(token: string, id: string) {
  const res = await fetch(`${API_URL}/api/v1/admin/profiles/${id}/verify`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function adminReject(token: string, id: string, reason: string) {
  const res = await fetch(`${API_URL}/api/v1/admin/profiles/${id}/reject`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ reason }),
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export async function adminExtend(token: string, id: string) {
  const res = await fetch(`${API_URL}/api/v1/admin/profiles/${id}/extend-24h`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    await parseError(res);
  }
  return res.json() as Promise<MeProfile>;
}

export type CompanionCard = {
  id: string;
  displayName: string;
  city: string;
  activities: string;
  bio?: string;
  languages?: string;
  onlineNow?: boolean;
  whyRecommended?: string;
  responseTimeBadge?: string;
  sameDayHonestCopy?: string;
};

export type Booking = {
  id: string;
  seekerId: string;
  companionId: string;
  activity: string;
  status: string;
  mode?: string;
  startsAt: string;
  endsAt: string;
  durationHours: number;
  sameDayHonest?: boolean;
  meetupName?: string;
  meetupVenueType?: string;
};

async function authJson(token: string, path: string, init?: RequestInit) {
  const res = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: {
      Authorization: `Bearer ${token}`,
      ...(init?.body instanceof FormData
        ? {}
        : { "Content-Type": "application/json" }),
      ...(init?.headers || {}),
    },
  });
  if (!res.ok) {
    await parseError(res);
  }
  if (res.status === 204) {
    return null;
  }
  return res.json();
}

export async function fetchCompanions(
  token: string,
  q: { city?: string; activity?: string; language?: string; onlineNow?: boolean },
) {
  const params = new URLSearchParams();
  if (q.city) params.set("city", q.city);
  if (q.activity) params.set("activity", q.activity);
  if (q.language) params.set("language", q.language);
  if (q.onlineNow) params.set("onlineNow", "true");
  const qs = params.toString();
  return authJson(token, `/api/v1/companions${qs ? `?${qs}` : ""}`) as Promise<
    CompanionCard[]
  >;
}

export async function fetchCompanion(token: string, id: string) {
  return authJson(token, `/api/v1/companions/${id}`) as Promise<CompanionCard>;
}

export async function createBooking(
  token: string,
  body: Record<string, unknown>,
) {
  return authJson(token, "/api/v1/bookings", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<Booking>;
}

export async function fetchBookings(token: string) {
  return authJson(token, "/api/v1/bookings") as Promise<Booking[]>;
}

export async function fetchBooking(token: string, id: string) {
  return authJson(token, `/api/v1/bookings/${id}`) as Promise<Booking>;
}

export async function bookingAction(
  token: string,
  id: string,
  action: string,
  body?: Record<string, unknown>,
) {
  return authJson(token, `/api/v1/bookings/${id}/${action}`, {
    method: "POST",
    body: body ? JSON.stringify(body) : undefined,
  }) as Promise<Booking & { alternates?: CompanionCard[] }>;
}

export async function fetchMessages(token: string, bookingId: string) {
  return authJson(token, `/api/v1/bookings/${bookingId}/messages`) as Promise<
    { id: string; body: string; senderId: string; leakWarned: boolean; warning?: string }[]
  >;
}

export async function sendMessage(
  token: string,
  bookingId: string,
  body: string,
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/messages`, {
    method: "POST",
    body: JSON.stringify({ body }),
  });
}

export async function fetchIcebreakers(token: string) {
  return authJson(token, "/api/v1/icebreakers") as Promise<string[]>;
}

export async function fetchNotifications(token: string) {
  return authJson(token, "/api/v1/notifications") as Promise<
    { id: string; title: string; body: string; read: boolean }[]
  >;
}

export async function blockUser(token: string, userId: string) {
  return authJson(token, "/api/v1/blocks", {
    method: "POST",
    body: JSON.stringify({ userId }),
  });
}

export async function reportUser(
  token: string,
  payload: Record<string, unknown>,
) {
  return authJson(token, "/api/v1/reports", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function favoriteCompanion(token: string, companionId: string) {
  return authJson(token, `/api/v1/favorites/${companionId}`, { method: "POST" });
}

export type CallToken = {
  token: string;
  url: string;
  roomName: string;
  mode: "VOICE" | "VIDEO";
  recordingEnabled: boolean;
  recordingConsentRequired: boolean;
  platonicBanner: string;
  contactShareBanner?: string;
  nsfwBanner?: string;
  safetyRules?: Record<string, unknown>;
  crisisLinks: { name: string; url: string; phone: string }[];
  roomClosesAt: string;
  audioOnlyFallback: boolean;
  provider: string;
};

export async function fetchCallToken(
  token: string,
  bookingId: string,
  mode: "VOICE" | "VIDEO",
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/call/token`, {
    method: "POST",
    body: JSON.stringify({ mode }),
  }) as Promise<CallToken>;
}

export async function postCallEvent(
  token: string,
  bookingId: string,
  body: { eventType: string; mode?: string; detail?: string },
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/call/events`, {
    method: "POST",
    body: JSON.stringify(body),
  });
}

export async function reportAndEndCall(
  token: string,
  bookingId: string,
  body: { reason: string; details?: string; mode?: string },
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/call/report-end`, {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<{ status: string; endCall: boolean; reportId: string }>;
}

export type NearbyResponse = {
  radiusKm: number;
  tier: string;
  count: number;
  pins: {
    id: string;
    displayName: string;
    approxLat: number;
    approxLng: number;
    distanceKm: number;
    activities: string;
  }[];
  empty?: boolean;
  emptyCopy?: string;
  suggestUpgrade?: string;
  expandRadiusKm?: number;
};

export async function fetchNearby(
  token: string,
  q: {
    lat: number;
    lng: number;
    activity?: string;
    nearMeNow?: boolean;
    radiusKm?: number;
  },
) {
  const params = new URLSearchParams({
    lat: String(q.lat),
    lng: String(q.lng),
  });
  if (q.activity) params.set("activity", q.activity);
  if (q.nearMeNow) params.set("nearMeNow", "true");
  if (q.radiusKm != null) params.set("radiusKm", String(q.radiusKm));
  return authJson(token, `/api/v1/nearby?${params}`) as Promise<NearbyResponse>;
}

export async function createNearbyWatch(
  token: string,
  body: { lat: number; lng: number; activity?: string },
) {
  return authJson(token, "/api/v1/me/nearby-watches", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<{ id: string; channels: string[] }>;
}

export async function listNearbyWatches(token: string) {
  return authJson(token, "/api/v1/me/nearby-watches") as Promise<
    { id: string; lat: number; lng: number; activity: string; enabled: boolean }[]
  >;
}

export async function deleteNearbyWatch(token: string, id: string) {
  return authJson(token, `/api/v1/me/nearby-watches/${id}`, { method: "DELETE" });
}

export async function fetchCity(token: string, code: string) {
  return authJson(token, `/api/v1/cities/${code}`);
}

export async function triggerSos(
  token: string,
  bookingId: string,
  body?: { message?: string; lat?: number; lng?: number },
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/sos`, {
    method: "POST",
    body: JSON.stringify(body || {}),
  });
}

export async function bookingCheckIn(
  token: string,
  bookingId: string,
  body?: { lat?: number; lng?: number },
) {
  return authJson(token, `/api/v1/bookings/${bookingId}/check-in`, {
    method: "POST",
    body: JSON.stringify(body || {}),
  });
}

export async function bookingCheckOut(token: string, bookingId: string) {
  return authJson(token, `/api/v1/bookings/${bookingId}/check-out`, {
    method: "POST",
  });
}

export async function fetchPlans(token: string) {
  return authJson(token, "/api/v1/billing/plans");
}

export async function fetchBillingMe(token: string) {
  return authJson(token, "/api/v1/billing/me");
}

export async function changePlan(token: string, tier: string) {
  return authJson(token, "/api/v1/billing/me/change-plan", {
    method: "POST",
    body: JSON.stringify({ tier }),
  });
}

export async function cancelSubscription(token: string) {
  return authJson(token, "/api/v1/billing/me/cancel", { method: "POST" });
}

export async function fetchWallet(token: string) {
  return authJson(token, "/api/v1/billing/me/wallet");
}

export async function postBusinessLead(
  token: string,
  body: {
    companyName: string;
    contactEmail: string;
    cities?: string;
    monthlyHours?: number;
    notes?: string;
  },
) {
  return authJson(token, "/api/v1/billing/business-leads", {
    method: "POST",
    body: JSON.stringify(body),
  });
}

export async function postEarningsCalc(
  token: string,
  body: {
    sessionsPerWeek: number;
    hoursPerSession: number;
    hourlyRateInr: number;
    platformFeePercent: number;
  },
) {
  return authJson(token, "/api/v1/billing/earnings-calculator", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<Record<string, unknown>>;
}

export async function fetchPaymentStatus() {
  const res = await fetch(`${API_URL}/api/v1/payments/status`);
  if (!res.ok) await parseError(res);
  return res.json() as Promise<Record<string, unknown>>;
}

export async function fetchEarningsPreview(
  amountPaise: number,
  whoPays?: string,
) {
  const q = new URLSearchParams({ amountPaise: String(amountPaise) });
  if (whoPays) q.set("whoPays", whoPays);
  const res = await fetch(
    `${API_URL}/api/v1/payments/earnings-preview?${q.toString()}`,
  );
  if (!res.ok) await parseError(res);
  return res.json() as Promise<Record<string, unknown>>;
}

export async function fetchPayoutMe(token: string) {
  return authJson(token, "/api/v1/payouts/me") as Promise<
    Record<string, unknown>
  >;
}

export async function submitPayoutKyc(
  token: string,
  body: { pan: string; upi: string; ifsc?: string; schedule?: string },
) {
  return authJson(token, "/api/v1/payouts/me/kyc", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<Record<string, unknown>>;
}

export async function requestPayout(token: string) {
  return authJson(token, "/api/v1/payouts/me/request", {
    method: "POST",
  }) as Promise<Record<string, unknown>>;
}

export async function fetchPayoutStatement(token: string) {
  return authJson(token, "/api/v1/payouts/me/statement") as Promise<
    Record<string, unknown>[]
  >;
}

export async function createBookingPayment(
  token: string,
  body: { bookingId: string; amountPaise: number; idempotencyKey?: string },
) {
  return authJson(token, "/api/v1/payments/booking", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<Record<string, unknown>>;
}

export async function confirmPayment(
  token: string,
  intentId: string,
  body?: { razorpayPaymentId?: string; razorpaySignature?: string },
) {
  return authJson(token, `/api/v1/payments/intents/${intentId}/confirm`, {
    method: "POST",
    body: JSON.stringify(body ?? {}),
  }) as Promise<Record<string, unknown>>;
}

export async function fetchInvoices(token: string) {
  return authJson(token, "/api/v1/payments/invoices") as Promise<
    Record<string, unknown>[]
  >;
}

export async function markDigilocker(token: string, ref?: string) {
  return authJson(token, "/api/v1/payments/me/digilocker", {
    method: "POST",
    body: JSON.stringify({ ref: ref ?? "stub" }),
  }) as Promise<Record<string, unknown>>;
}

export async function setInrCaps(
  token: string,
  body: { dailyInrCapPaise?: number | null; weeklyInrCapPaise?: number | null },
) {
  return authJson(token, "/api/v1/payments/me/inr-caps", {
    method: "POST",
    body: JSON.stringify(body),
  }) as Promise<Record<string, unknown>>;
}

export type HelpArticle = {
  slug: string;
  title: string;
  category: string;
  body: string;
};

export async function fetchPublicHelp() {
  const res = await fetch(`${API_URL}/api/v1/public/help`);
  if (!res.ok) await parseError(res);
  return res.json() as Promise<HelpArticle[]>;
}

export async function fetchPublicStatus() {
  const res = await fetch(`${API_URL}/api/v1/public/status`);
  if (!res.ok) await parseError(res);
  return res.json() as Promise<{
    status: string;
    brand: string;
    backupRetention?: string;
    flags?: { key: string; enabled: boolean; note: string }[];
  }>;
}

export async function joinCityWaitlist(email: string, city: string) {
  const res = await fetch(`${API_URL}/api/v1/public/city-waitlist`, {
    method: "POST",
    headers: { "Content-Type": "application/json", Accept: "application/json" },
    body: JSON.stringify({ email, city }),
  });
  if (!res.ok) await parseError(res);
  return res.json() as Promise<{ status: string; city: string }>;
}

export async function exportMyData(token: string) {
  return authJson(token, "/api/v1/trust/me/export") as Promise<Record<string, unknown>>;
}

export async function deleteMyAccount(token: string) {
  return authJson(token, "/api/v1/trust/me/delete", { method: "POST" });
}

export async function rateBooking(
  token: string,
  body: {
    bookingId: string;
    stars: number;
    reviewText?: string;
    feltSafe?: boolean;
  },
) {
  return authJson(token, "/api/v1/trust/ratings", {
    method: "POST",
    body: JSON.stringify(body),
  });
}

export async function openDispute(
  token: string,
  body: {
    bookingId: string;
    reasonCode: string;
    details?: string;
    evidenceKey?: string;
  },
) {
  return authJson(token, "/api/v1/trust/disputes", {
    method: "POST",
    body: JSON.stringify(body),
  });
}

export async function postSupportTicket(
  token: string,
  body: { email: string; category: string; subject: string; body: string },
) {
  return authJson(token, "/api/v1/trust/support-tickets", {
    method: "POST",
    body: JSON.stringify(body),
  });
}

export async function postBanAppeal(token: string, reason: string) {
  return authJson(token, "/api/v1/trust/ban-appeals", {
    method: "POST",
    body: JSON.stringify({ reason }),
  });
}

export async function redeemPromo(token: string, code: string) {
  return authJson(token, "/api/v1/trust/promo/redeem", {
    method: "POST",
    body: JSON.stringify({ code }),
  });
}

export async function postFeedback(token: string, kind: string, body: string) {
  return authJson(token, "/api/v1/trust/feedback", {
    method: "POST",
    body: JSON.stringify({ kind, body }),
  });
}

export async function adminListReports(token: string) {
  return authJson(token, "/api/v1/admin/trust/reports") as Promise<
    Record<string, unknown>[]
  >;
}

export async function adminListDisputes(token: string) {
  return authJson(token, "/api/v1/admin/trust/disputes") as Promise<
    Record<string, unknown>[]
  >;
}

export async function adminDecideDispute(
  token: string,
  id: string,
  decision: string,
  note?: string,
) {
  return authJson(token, `/api/v1/admin/trust/disputes/${id}/decide`, {
    method: "POST",
    body: JSON.stringify({ decision, note }),
  });
}

export async function adminListFlags(token: string) {
  return authJson(token, "/api/v1/admin/trust/flags") as Promise<
    { key: string; enabled: boolean; note: string }[]
  >;
}

export async function adminSetFlag(token: string, key: string, enabled: boolean) {
  return authJson(token, `/api/v1/admin/trust/flags/${key}`, {
    method: "POST",
    body: JSON.stringify({ enabled }),
  });
}

export async function adminWarnUser(token: string, userId: string, reason?: string) {
  return authJson(token, `/api/v1/admin/trust/users/${userId}/warn`, {
    method: "POST",
    body: JSON.stringify({ reason }),
  });
}

export async function adminSuspendUser(
  token: string,
  userId: string,
  reason?: string,
) {
  return authJson(token, `/api/v1/admin/trust/users/${userId}/suspend`, {
    method: "POST",
    body: JSON.stringify({ reason }),
  });
}
