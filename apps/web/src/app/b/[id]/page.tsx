import { BookingChat } from "@/features/booking/BookingChat";

export default async function BookingDeepLink({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <main className="min-h-screen px-6 py-12">
      <BookingChat bookingId={id} />
    </main>
  );
}
