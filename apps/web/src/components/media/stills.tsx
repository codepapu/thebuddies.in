import Image from "next/image";

export type StillKey = "hangout" | "gym" | "cafe" | "walk" | "study";

export const STILLS: Record<
  StillKey,
  { src: string; alt: string; width: number; height: number }
> = {
  hangout: {
    src: "/images/hero-hangout.jpg",
    alt: "Two friends at a sunny public café terrace, seen from behind",
    width: 864,
    height: 1152,
  },
  gym: {
    src: "/images/activity-gym.jpg",
    alt: "Two people training separately in a neighbourhood gym",
    width: 1152,
    height: 864,
  },
  cafe: {
    src: "/images/activity-cafe.jpg",
    alt: "Two cups and a shared plate on a café table by a window",
    width: 1152,
    height: 864,
  },
  walk: {
    src: "/images/activity-walk.jpg",
    alt: "Two people walking a tree-lined park path, seen from behind",
    width: 864,
    height: 1152,
  },
  study: {
    src: "/images/activity-study.jpg",
    alt: "A quiet study table with books, a laptop, and two chairs",
    width: 1152,
    height: 864,
  },
};

export const ACTIVITIES: {
  code: string;
  label: string;
  blurb: string;
  still: StillKey;
}[] = [
  {
    code: "GYM",
    label: "Gym",
    blurb: "Show up, train, leave. A public gym.",
    still: "gym",
  },
  {
    code: "CAFE",
    label: "Café",
    blurb: "Coffee in a busy place.",
    still: "cafe",
  },
  {
    code: "WALK",
    label: "Walk",
    blurb: "A park path, in daylight.",
    still: "walk",
  },
  {
    code: "STUDY",
    label: "Study",
    blurb: "Books open. A quiet hour.",
    still: "study",
  },
];

export function stillKeyFor(activity?: string): StillKey {
  const raw = (activity ?? "").toUpperCase();
  if (raw.includes("GYM") || raw.includes("FITNESS") || raw.includes("WORKOUT")) {
    return "gym";
  }
  if (raw.includes("WALK") || raw.includes("PARK") || raw.includes("RUN")) {
    return "walk";
  }
  if (raw.includes("STUDY") || raw.includes("READ") || raw.includes("LIBRARY")) {
    return "study";
  }
  if (
    raw.includes("CAFE") ||
    raw.includes("CAFÉ") ||
    raw.includes("COFFEE") ||
    raw.includes("DINNER") ||
    raw.includes("CHAI")
  ) {
    return "cafe";
  }
  return "cafe";
}

export function ActivityStill({
  activity,
  still,
  alt,
  className = "h-44 w-full object-cover",
  priority = false,
}: {
  activity?: string;
  still?: StillKey;
  alt?: string;
  className?: string;
  priority?: boolean;
}) {
  const shot = STILLS[still ?? stillKeyFor(activity)];
  return (
    <Image
      src={shot.src}
      alt={alt ?? shot.alt}
      width={shot.width}
      height={shot.height}
      priority={priority}
      className={className}
    />
  );
}
