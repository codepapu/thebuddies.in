import { CompanionsBrowse } from "@/features/booking/CompanionsBrowse";
import { PageMain } from "@/components/site/PageMain";
import { SiteShell } from "@/components/site/SiteShell";

export default async function CompanionsPage({
  searchParams,
}: {
  searchParams: Promise<{ activity?: string }>;
}) {
  const { activity } = await searchParams;
  const initial = typeof activity === "string" ? activity : "";

  return (
    <SiteShell>
      <PageMain width="6xl">
        <CompanionsBrowse initialActivity={initial} />
      </PageMain>
    </SiteShell>
  );
}
