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
