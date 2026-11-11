import { MePanel } from "@/features/profile/MePanel";
import { PageMain } from "@/components/site/PageMain";
import { SiteShell } from "@/components/site/SiteShell";

export default function MePage() {
  return (
    <SiteShell>
      <PageMain width="6xl">
        <MePanel />
      </PageMain>
    </SiteShell>
  );
}
