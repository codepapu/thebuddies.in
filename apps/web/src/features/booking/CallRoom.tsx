"use client";

import { useEffect, useRef, useState } from "react";
import {
  ConnectionState,
  Room,
  RoomEvent,
  Track,
  createLocalAudioTrack,
  createLocalVideoTrack,
  type LocalTrack,
} from "livekit-client";
import { Button } from "@/components/ui/Button";
import { Notice } from "@/components/ui/Notice";
import {
  CallToken,
  blockUser,
  fetchCallToken,
  postCallEvent,
  reportAndEndCall,
} from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

type Props = {
  bookingId: string;
  otherUserId: string;
  initialMode: "VOICE" | "VIDEO";
  onClose: () => void;
};

export function CallRoom({ bookingId, otherUserId, initialMode, onClose }: Props) {
  const [mode, setMode] = useState<"VOICE" | "VIDEO">(initialMode);
  const [meta, setMeta] = useState<CallToken | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [muted, setMuted] = useState(false);
  const [cameraOff, setCameraOff] = useState(initialMode === "VOICE");
  const [connected, setConnected] = useState(false);
  const roomRef = useRef<Room | null>(null);
  const localTracks = useRef<LocalTrack[]>([]);
  const remoteVideoRef = useRef<HTMLVideoElement>(null);
  const localVideoRef = useRef<HTMLVideoElement>(null);

  useEffect(() => {
    let cancelled = false;
    const token = getAccessToken();
    if (!token) return;

    async function start() {
      try {
        const call = await fetchCallToken(token!, bookingId, mode);
        if (cancelled) return;
        setMeta(call);

        const room = new Room({
          adaptiveStream: true,
          dynacast: true,
        });
        roomRef.current = room;

        room.on(RoomEvent.ConnectionStateChanged, (state) => {
          setConnected(state === ConnectionState.Connected);
          if (state === ConnectionState.Reconnecting) {
            void postCallEvent(token!, bookingId, { eventType: "RECONNECT", mode });
          }
        });
        room.on(RoomEvent.Reconnecting, () => {
          void postCallEvent(token!, bookingId, { eventType: "RECONNECT", mode });
        });
        room.on(RoomEvent.TrackSubscribed, (track) => {
          if (track.kind === Track.Kind.Video && remoteVideoRef.current) {
            track.attach(remoteVideoRef.current);
          }
          if (track.kind === Track.Kind.Audio) {
            const el = track.attach();
            el.play().catch(() => undefined);
          }
        });

        await room.connect(call.url, call.token);
        await postCallEvent(token!, bookingId, { eventType: "JOIN", mode });

        const audio = await createLocalAudioTrack();
        localTracks.current.push(audio);
        await room.localParticipant.publishTrack(audio);

        if (mode === "VIDEO") {
          const video = await createLocalVideoTrack();
          localTracks.current.push(video);
          await room.localParticipant.publishTrack(video);
          if (localVideoRef.current) {
            video.attach(localVideoRef.current);
          }
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : "Call failed");
      }
    }

    void start();
    return () => {
      cancelled = true;
      const tokenNow = getAccessToken();
      if (tokenNow) {
        void postCallEvent(tokenNow, bookingId, { eventType: "LEAVE", mode });
      }
      localTracks.current.forEach((t) => t.stop());
      localTracks.current = [];
      roomRef.current?.disconnect();
      roomRef.current = null;
    };
  }, [bookingId, mode]);

  async function toggleMute() {
    const next = !muted;
    setMuted(next);
    for (const t of localTracks.current) {
      if (t.kind === Track.Kind.Audio) {
        await (next ? t.mute() : t.unmute());
      }
    }
    const token = getAccessToken();
    if (token && next) {
      void postCallEvent(token, bookingId, { eventType: "MUTE", mode });
    }
  }

  async function toggleCamera() {
    if (mode !== "VIDEO") return;
    const next = !cameraOff;
    setCameraOff(next);
    for (const t of localTracks.current) {
      if (t.kind === Track.Kind.Video) {
        await (next ? t.mute() : t.unmute());
      }
    }
    const token = getAccessToken();
    if (token && next) {
      void postCallEvent(token, bookingId, { eventType: "CAMERA_OFF", mode });
    }
  }

  async function onReportEnd(reason = "CALL_SAFETY") {
    const token = getAccessToken();
    if (!token) return;
    await reportAndEndCall(token, bookingId, {
      reason,
      details: "Reported mid-call",
      mode,
    });
    roomRef.current?.disconnect();
    onClose();
  }

  async function onBlock() {
    const token = getAccessToken();
    if (!token) return;
    await blockUser(token, otherUserId);
    roomRef.current?.disconnect();
    onClose();
  }

  return (
    <div className="space-y-4 border border-[var(--line)] bg-[var(--panel-solid)] p-4">
      <div className="space-y-2 text-sm leading-relaxed text-[var(--muted)]">
        <p>
          {meta?.platonicBanner ??
            "Platonic only — gym, study, café hangouts. Not dating-for-hire."}
        </p>
        <p>
          {(meta?.contactShareBanner as string) ??
            "Don’t share phone, email, WhatsApp, Telegram, or UPI on the call. Stay in the app."}
        </p>
        <p>
          {(meta?.nsfwBanner as string) ??
            "No nude or sexual video. Clothes on. Report ends the call."}
        </p>
      </div>
      <p className="text-xs text-[var(--muted)]">
        Recording stays off unless you both agree. LiveKit
        {connected ? " · connected" : " · connecting…"}
        {meta?.roomClosesAt ? ` · room closes ${meta.roomClosesAt}` : ""}
      </p>
      {error ? <Notice>{error}</Notice> : null}
      <div className="grid gap-2 bg-[var(--foreground)] p-2 sm:grid-cols-2">
        <video
          ref={remoteVideoRef}
          className="aspect-video w-full bg-[#0e1c16]"
          autoPlay
          playsInline
        />
        {mode === "VIDEO" ? (
          <video
            ref={localVideoRef}
            className="aspect-video w-full bg-[#0e1c16]"
            autoPlay
            muted
            playsInline
          />
        ) : (
          <div className="flex aspect-video items-center justify-center bg-[#0e1c16] text-sm text-[#d7e3dc]">
            Voice only — camera stays off
          </div>
        )}
      </div>
      <div className="flex flex-wrap gap-2">
        <Button type="button" variant="secondary" compact onClick={() => void toggleMute()}>
          {muted ? "Unmute" : "Mute"}
        </Button>
        {mode === "VIDEO" ? (
          <Button type="button" variant="secondary" compact onClick={() => void toggleCamera()}>
            {cameraOff ? "Camera on" : "Camera off"}
          </Button>
        ) : null}
        {mode === "VIDEO" ? (
          <Button
            type="button"
            variant="secondary"
            compact
            onClick={() => {
              roomRef.current?.disconnect();
              setMode("VOICE");
              setCameraOff(true);
            }}
          >
            Switch to voice
          </Button>
        ) : (
          <Button
            type="button"
            variant="secondary"
            compact
            onClick={() => {
              roomRef.current?.disconnect();
              setMode("VIDEO");
              setCameraOff(false);
            }}
          >
            Switch to video
          </Button>
        )}
        <Button type="button" variant="danger" compact onClick={() => void onReportEnd("CALL_SAFETY")}>
          Report and end
        </Button>
        <Button type="button" variant="danger" compact onClick={() => void onReportEnd("NSFW_NUDITY")}>
          Report nude or sexual
        </Button>
        <Button type="button" variant="danger" compact onClick={() => void onReportEnd("CONTACT_SHARE")}>
          Report a number or email
        </Button>
        <Button type="button" variant="ghost" compact onClick={() => void onBlock()}>
          Block
        </Button>
        <Button type="button" variant="ghost" compact onClick={onClose}>
          Leave
        </Button>
      </div>
      {meta?.crisisLinks?.length ? (
        <p className="text-xs leading-relaxed text-[var(--muted)]">
          Need support?{" "}
          {meta.crisisLinks.map((l) => (
            <a key={l.name} href={l.url} className="mr-3 underline" target="_blank" rel="noreferrer">
              {l.name} ({l.phone})
            </a>
          ))}
        </p>
      ) : null}
    </div>
  );
}
