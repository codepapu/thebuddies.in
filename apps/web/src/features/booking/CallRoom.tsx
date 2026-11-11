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
    <div className="space-y-3 border border-[var(--line)] p-4">
      <p className="rounded border border-[var(--line)] px-3 py-2 text-xs text-[var(--muted)]">
        {meta?.platonicBanner ??
          "Platonic only — gym, study, café hangouts. Not dating-for-hire."}
      </p>
      <p className="rounded border border-[var(--line)] px-3 py-2 text-xs text-[var(--muted)]">
        {(meta?.contactShareBanner as string) ??
          "Don’t share phone, email, WhatsApp, Telegram, or UPI on the call — stay in the app."}
      </p>
      <p className="rounded border border-[var(--line)] px-3 py-2 text-xs text-[var(--muted)]">
        {(meta?.nsfwBanner as string) ??
          "No nude or sexual video. Clothes on. Use Report if someone crosses the line — that ends the call."}
      </p>
      <p className="text-xs text-[var(--muted)]">
        Recording is off by default — never silent capture. Provider: LiveKit
        {connected ? " · connected" : " · connecting…"}
        {meta?.roomClosesAt ? ` · closes ${meta.roomClosesAt}` : ""}
      </p>
      {error ? <p className="text-sm text-red-300">{error}</p> : null}
      <div className="grid gap-2 sm:grid-cols-2">
        <video
          ref={remoteVideoRef}
          className="aspect-video w-full bg-black/40"
          autoPlay
          playsInline
        />
        {mode === "VIDEO" ? (
          <video
            ref={localVideoRef}
            className="aspect-video w-full bg-black/20"
            autoPlay
            muted
            playsInline
          />
        ) : (
          <div className="flex aspect-video items-center justify-center bg-black/20 text-sm text-[var(--muted)]">
            Audio-only
          </div>
        )}
      </div>
      <div className="flex flex-wrap gap-2 text-sm">
        <button type="button" className="border px-3 py-1" onClick={() => void toggleMute()}>
          {muted ? "Unmute" : "Mute"}
        </button>
        {mode === "VIDEO" ? (
          <button type="button" className="border px-3 py-1" onClick={() => void toggleCamera()}>
            {cameraOff ? "Camera on" : "Camera off"}
          </button>
        ) : null}
        {mode === "VIDEO" ? (
          <button
            type="button"
            className="border px-3 py-1"
            onClick={() => {
              roomRef.current?.disconnect();
              setMode("VOICE");
              setCameraOff(true);
            }}
          >
            Audio-only fallback
          </button>
        ) : (
          <button
            type="button"
            className="border px-3 py-1"
            onClick={() => {
              roomRef.current?.disconnect();
              setMode("VIDEO");
              setCameraOff(false);
            }}
          >
            Switch to video
          </button>
        )}
        <button type="button" className="border px-3 py-1" onClick={() => void onReportEnd("CALL_SAFETY")}>
          Report & end
        </button>
        <button
          type="button"
          className="border px-3 py-1"
          onClick={() => void onReportEnd("NSFW_NUDITY")}
        >
          Report nude / sexual
        </button>
        <button
          type="button"
          className="border px-3 py-1"
          onClick={() => void onReportEnd("CONTACT_SHARE")}
        >
          Report number/email share
        </button>
        <button type="button" className="border px-3 py-1" onClick={() => void onBlock()}>
          Block
        </button>
        <button type="button" className="border px-3 py-1" onClick={onClose}>
          Leave
        </button>
      </div>
      {meta?.crisisLinks?.length ? (
        <p className="text-xs text-[var(--muted)]">
          Need support?{" "}
          {meta.crisisLinks.map((l) => (
            <a key={l.name} href={l.url} className="mr-2 underline" target="_blank" rel="noreferrer">
              {l.name} ({l.phone})
            </a>
          ))}
        </p>
      ) : null}
    </div>
  );
}
