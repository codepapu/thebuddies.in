import { BookingsList } from "@/features/booking/BookingsList";
import { PageMain } from "@/components/site/PageMain";
import { SiteShell } from "@/components/site/SiteShell";

export default function BookingsPage() {
  return (
    <SiteShell>
      <PageMain width="6xl">
        <BookingsList />
      </PageMain>
    </SiteShell>
  );
}
