import { CompanionDetail } from "@/features/booking/CompanionDetail";

export default async function CompanionDeepLink({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <main className="min-h-screen px-6 py-12">
      <CompanionDetail companionId={id} />
    </main>
  );
}
