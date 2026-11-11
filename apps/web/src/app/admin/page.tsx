import { AdminQueue } from "@/features/admin/AdminQueue";
import { SiteShell } from "@/components/site/SiteShell";

export default function AdminPage() {
  return (
    <SiteShell>
      <main className="px-[var(--gutter)] py-10 md:py-14">
        <AdminQueue />
      </main>
    </SiteShell>
  );
}
