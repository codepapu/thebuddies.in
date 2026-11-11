import { AdminTrust } from "@/features/admin/AdminTrust";
import { SiteShell } from "@/components/site/SiteShell";

export default function AdminTrustPage() {
  return (
    <SiteShell>
      <main className="px-[var(--gutter)] py-10 md:py-14">
        <AdminTrust />
      </main>
    </SiteShell>
  );
}
