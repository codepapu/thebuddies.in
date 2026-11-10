const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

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
