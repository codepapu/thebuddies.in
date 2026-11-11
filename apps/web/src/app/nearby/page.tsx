import { NearbyExplorer } from "@/features/nearby/NearbyExplorer";
import { SiteShell } from "@/components/site/SiteShell";

export default function NearbyPage() {
  return (
    <SiteShell>
      <main>
        <NearbyExplorer />
      </main>
    </SiteShell>
  );
}
