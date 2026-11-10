const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export function apiBase() {
  return API_URL;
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

export async function requestEmailOtp(email: string) {
  const res = await fetch(`${API_URL}/api/v1/auth/email/request-otp`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email }),
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail ?? "Failed to send OTP");
  }
  return data as { message: string; email: string; channel: string };
}

export async function verifyEmailOtp(email: string, code: string) {
  const res = await fetch(`${API_URL}/api/v1/auth/email/verify-otp`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, code }),
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail ?? "Invalid OTP");
  }
  return data as {
    accessToken: string;
    user: {
      id: string;
      email: string;
      role: string;
      status: string;
      deleteAfter: string;
    };
  };
}

export async function fetchMe(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail ?? "Unauthorized");
  }
  return data as {
    id: string;
    email: string;
    displayName: string;
    role: string;
    status: string;
    deleteAfter: string;
  };
}

export async function updateDisplayName(token: string, displayName: string) {
  const res = await fetch(`${API_URL}/api/v1/me`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ displayName }),
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail ?? "Update failed");
  }
  return data;
}

export async function submitVerification(token: string) {
  const res = await fetch(`${API_URL}/api/v1/me/submit-verification`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail ?? "Submit failed");
  }
  return data;
}
