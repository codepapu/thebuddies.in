"use client";

import { MapContainer, Marker, TileLayer, Popup, Circle } from "react-leaflet";
import L from "leaflet";
import "leaflet/dist/leaflet.css";

const BENGALURU: [number, number] = [12.9716, 77.5946];

const pin = L.divIcon({
  className: "",
  html: `<span style="display:block;width:14px;height:14px;border-radius:999px;background:#e8a54b;border:2px solid #f3f0e8;box-shadow:0 0 0 4px rgba(232,165,75,.25)"></span>`,
  iconSize: [14, 14],
  iconAnchor: [7, 7],
});

export type NearbyPin = {
  id: string;
  displayName: string;
  approxLat: number;
  approxLng: number;
  distanceKm?: number;
  activities?: string;
};

type Props = {
  center?: [number, number];
  radiusKm?: number;
  pins?: NearbyPin[];
  seekerPin?: [number, number] | null;
};

/**
 * OSM + Leaflet Nearby — approx pins only (no Google Maps).
 */
export function NearbyMap({
  center = BENGALURU,
  radiusKm = 5,
  pins = [],
  seekerPin = null,
}: Props) {
  return (
    <MapContainer
      center={center}
      zoom={13}
      scrollWheelZoom={false}
      className="h-[min(62vh,560px)] w-full rounded-none"
      style={{ background: "#0c1f1a" }}
    >
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {seekerPin ? (
        <Circle
          center={seekerPin}
          radius={radiusKm * 1000}
          pathOptions={{ color: "#e8a54b", fillOpacity: 0.05, weight: 1 }}
        />
      ) : null}
      {(pins.length ? pins : [{ id: "sample", displayName: "Sample pin", approxLat: center[0], approxLng: center[1] }]).map(
        (p) => (
          <Marker key={p.id} position={[p.approxLat, p.approxLng]} icon={pin}>
            <Popup>
              {p.displayName}
              {p.distanceKm != null ? ` · ${p.distanceKm} km` : ""}
              {p.activities ? ` · ${p.activities}` : ""}
              <br />
              Approx area only — never home GPS
            </Popup>
          </Marker>
        ),
      )}
    </MapContainer>
  );
}
