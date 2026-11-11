import type { ReactNode } from "react";
import { SiteFooter } from "./SiteFooter";
import { SiteHeader } from "./SiteHeader";

export function SiteShell({
  children,
  hero = false,
}: {
  children: ReactNode;
  /** Landing: header floats over the hero atmosphere. */
  hero?: boolean;
}) {
  return (
    <div className="flex min-h-[100svh] flex-col">
      <div className={hero ? "hero-atmosphere" : "hero-atmosphere flex flex-1 flex-col"}>
        <SiteHeader overHero={hero} />
        <div className={hero ? "" : "flex-1"}>{children}</div>
      </div>
      <SiteFooter />
    </div>
  );
}
