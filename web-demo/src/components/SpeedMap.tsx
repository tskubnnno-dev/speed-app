import { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
import { Layers, LocateFixed } from 'lucide-react';
import { CALL_STATUS_META, CATEGORY_META } from '../data/speedDemoData';
import type { EmergencyCallRecord, RescueTeam } from '../types/speed';

interface SpeedMapProps {
  heightClass?: string;
  focusLatitude?: number;
  focusLongitude?: number;
  accuracyMeters?: number;
  calls?: EmergencyCallRecord[];
  teams?: RescueTeam[];
  routeFromTeam?: RescueTeam | null;
  routeToCall?: EmergencyCallRecord | null;
  selectedCallId?: string | null;
  titleOverlay?: string;
  onCallSelect?: (call: EmergencyCallRecord) => void;
}

export function SpeedMap({
  heightClass = 'h-64',
  focusLatitude = 47.9188,
  focusLongitude = 106.9177,
  accuracyMeters = 15,
  calls = [],
  teams = [],
  routeFromTeam = null,
  routeToCall = null,
  selectedCallId = null,
  titleOverlay = 'Улаанбаатар · Монгол Улс',
  onCallSelect,
}: SpeedMapProps) {
  const [mode, setMode] = useState<'leaflet' | 'radar'>('leaflet');
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const layerGroupRef = useRef<L.LayerGroup | null>(null);
  const onCallSelectRef = useRef(onCallSelect);
  onCallSelectRef.current = onCallSelect;

  useEffect(() => {
    if (mode !== 'leaflet' || !containerRef.current) return;

    const map = L.map(containerRef.current, {
      center: [focusLatitude, focusLongitude],
      zoom: calls.length > 1 ? 11 : 13,
      zoomControl: true,
      attributionControl: true,
    });

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap',
    }).addTo(map);

    const group = L.layerGroup().addTo(map);
    mapRef.current = map;
    layerGroupRef.current = group;

    return () => {
      map.remove();
      mapRef.current = null;
      layerGroupRef.current = null;
    };
  }, [mode]);

  useEffect(() => {
    if (mode !== 'leaflet' || !mapRef.current || !layerGroupRef.current) return;
    const map = mapRef.current;
    const group = layerGroupRef.current;
    group.clearLayers();

    const boundsPoints: L.LatLngExpression[] = [];

    // Focus GPS ring when showing single citizen position
    if (calls.length === 0 && !routeToCall) {
      L.circle([focusLatitude, focusLongitude], {
        radius: Math.max(accuracyMeters, 25),
        color: '#2778D4',
        fillColor: '#2778D4',
        fillOpacity: 0.16,
        weight: 1.5,
      }).addTo(group);

      L.circleMarker([focusLatitude, focusLongitude], {
        radius: 8,
        color: '#FFFFFF',
        weight: 3,
        fillColor: '#2778D4',
        fillOpacity: 1,
      })
        .bindPopup(`<div style="font-family:Inter,sans-serif;font-size:12px;"><strong>Миний GPS байршил</strong><br/>±${Math.round(accuracyMeters)} м</div>`)
        .addTo(group);

      boundsPoints.push([focusLatitude, focusLongitude]);
    }

    // Active route line (team -> call)
    if (routeFromTeam && routeToCall) {
      L.polyline(
        [
          [routeFromTeam.latitude, routeFromTeam.longitude],
          [routeToCall.latitude, routeToCall.longitude],
        ],
        {
          color: '#2778D4',
          weight: 4,
          dashArray: '8 8',
          opacity: 0.9,
        },
      ).addTo(group);
      boundsPoints.push([routeFromTeam.latitude, routeFromTeam.longitude]);
      boundsPoints.push([routeToCall.latitude, routeToCall.longitude]);
    }

    // Rescue teams
    for (const team of teams) {
      const color = team.available ? '#24966D' : '#10243A';
      const marker = L.circleMarker([team.latitude, team.longitude], {
        radius: 7,
        color: '#FFFFFF',
        weight: 2.5,
        fillColor: color,
        fillOpacity: 1,
      });
      marker.bindPopup(
        `<div style="font-family:Inter,sans-serif;font-size:12px;"><strong>${escapeHtml(team.nameMn)}</strong><br/>${escapeHtml(team.leaderNameMn)}<br/><span style="color:${color};font-weight:600;">${team.available ? 'Боломжит' : 'Ажиллагаанд'}</span></div>`,
      );
      marker.addTo(group);
      boundsPoints.push([team.latitude, team.longitude]);
    }

    // SOS calls
    for (const call of calls) {
      const cat = CATEGORY_META[call.category];
      const statusMeta = CALL_STATUS_META[call.status];
      const isResolved = call.status === 'RESOLVED';
      const pinColor = isResolved ? '#24966D' : cat.color;
      const isSelected = selectedCallId === call.id;

      if (isSelected || call.isEscalated) {
        L.circleMarker([call.latitude, call.longitude], {
          radius: 16,
          color: call.isEscalated && call.status === 'SENT' ? '#E53935' : pinColor,
          weight: 2,
          fillColor: call.isEscalated && call.status === 'SENT' ? '#E53935' : pinColor,
          fillOpacity: 0.2,
        }).addTo(group);
      }

      const marker = L.circleMarker([call.latitude, call.longitude], {
        radius: isSelected ? 10 : 8,
        color: '#FFFFFF',
        weight: 3,
        fillColor: pinColor,
        fillOpacity: 1,
      });
      marker.bindPopup(
        `<div style="font-family:Inter,sans-serif;font-size:12px;min-width:160px;"><strong>${escapeHtml(call.id)}</strong> · ${escapeHtml(cat.shortLabelMn)}<br/><span>${escapeHtml(call.callerName)}</span><br/><span style="color:${statusMeta.color};font-weight:600;">${escapeHtml(statusMeta.labelMn)}</span></div>`,
      );
      marker.on('click', () => {
        onCallSelectRef.current?.(call);
      });
      marker.addTo(group);
      boundsPoints.push([call.latitude, call.longitude]);
    }

    if (boundsPoints.length === 1) {
      map.setView(boundsPoints[0], 14, { animate: false });
    } else if (boundsPoints.length > 1) {
      map.fitBounds(L.latLngBounds(boundsPoints), { padding: [32, 32], maxZoom: 14 });
    }
  }, [mode, focusLatitude, focusLongitude, accuracyMeters, calls, teams, routeFromTeam, routeToCall, selectedCallId]);

  return (
    <div className={`relative w-full overflow-hidden rounded-2xl border border-[#DCE2E9] bg-[#EAF1F8] ${heightClass}`}>
      {mode === 'leaflet' ? (
        <div ref={containerRef} className="h-full w-full" />
      ) : (
        <RadarFallbackSvg
          focusLatitude={focusLatitude}
          focusLongitude={focusLongitude}
          accuracyMeters={accuracyMeters}
          calls={calls}
          teams={teams}
          routeFromTeam={routeFromTeam}
          routeToCall={routeToCall}
          onCallSelect={onCallSelect}
        />
      )}

      {/* Top-left overlay label */}
      <div className="pointer-events-none absolute left-3 top-3 z-[450] flex items-center gap-1.5 rounded-lg bg-[#10243A]/90 px-2.5 py-1 text-[11px] font-semibold text-white shadow-sm backdrop-blur-xs">
        <LocateFixed className="h-3.5 w-3.5 text-[#F87117]" />
        <span>{titleOverlay}</span>
      </div>

      {/* Top-right map layer toggle */}
      <button
        type="button"
        onClick={() => setMode((m) => (m === 'leaflet' ? 'radar' : 'leaflet'))}
        className="absolute right-3 top-3 z-[450] flex items-center gap-1.5 rounded-lg border border-[#DCE2E9] bg-white/95 px-2.5 py-1 text-[11px] font-semibold text-[#10243A] shadow-sm transition hover:bg-white"
        title="Газрын зургийн горим солих"
      >
        <Layers className="h-3.5 w-3.5 text-[#2778D4]" />
        {mode === 'leaflet' ? 'Тактик' : 'OSM'}
      </button>

      {/* Bottom-left legend */}
      {(calls.length > 0 || teams.length > 0) && (
        <div className="pointer-events-none absolute bottom-3 left-3 z-[450] flex items-center gap-3 rounded-lg border border-[#DCE2E9] bg-white/95 px-2.5 py-1 text-[11px] font-medium text-[#4D6073] shadow-sm">
          <span className="flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-full bg-[#E53935]" />
            SOS ({calls.length})
          </span>
          <span className="flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-full bg-[#24966D]" />
            Баг ({teams.length})
          </span>
        </div>
      )}

      {/* Bottom-right coordinate pill */}
      <div className="font-mono-code pointer-events-none absolute bottom-3 right-3 z-[450] rounded-lg border border-[#DCE2E9] bg-white/95 px-2 py-1 text-[10px] font-medium text-[#4D6073] shadow-sm">
        {focusLatitude.toFixed(4)}°N, {focusLongitude.toFixed(4)}°E
      </div>
    </div>
  );
}

function escapeHtml(text: string): string {
  return text
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function RadarFallbackSvg({
  focusLatitude,
  focusLongitude,
  accuracyMeters,
  calls,
  teams,
  routeFromTeam,
  routeToCall,
  onCallSelect,
}: {
  focusLatitude: number;
  focusLongitude: number;
  accuracyMeters: number;
  calls: EmergencyCallRecord[];
  teams: RescueTeam[];
  routeFromTeam: RescueTeam | null;
  routeToCall: EmergencyCallRecord | null;
  onCallSelect?: (call: EmergencyCallRecord) => void;
}) {
  const lats = [focusLatitude, ...calls.map((c) => c.latitude), ...teams.map((t) => t.latitude)];
  const lons = [focusLongitude, ...calls.map((c) => c.longitude), ...teams.map((t) => t.longitude)];
  const latMinRaw = Math.min(...lats);
  const latMaxRaw = Math.max(...lats);
  const lonMinRaw = Math.min(...lons);
  const lonMaxRaw = Math.max(...lons);
  const latSpan = Math.max(latMaxRaw - latMinRaw, 0.08);
  const lonSpan = Math.max(lonMaxRaw - lonMinRaw, 0.12);
  const minLat = latMinRaw - latSpan * 0.18;
  const maxLat = latMaxRaw + latSpan * 0.18;
  const minLon = lonMinRaw - lonSpan * 0.18;
  const maxLon = lonMaxRaw + lonSpan * 0.18;

  const project = (lat: number, lon: number) => ({
    x: Math.min(94, Math.max(6, ((lon - minLon) / (maxLon - minLon)) * 100)),
    y: Math.min(90, Math.max(10, (1 - (lat - minLat) / (maxLat - minLat)) * 100)),
  });

  const fp = project(focusLatitude, focusLongitude);
  const radius = Math.min(18, Math.max(6, (accuracyMeters / 120) * 14 + 5));

  return (
    <svg viewBox="0 0 100 100" preserveAspectRatio="none" className="h-full w-full bg-gradient-to-br from-[#EAF1F8] to-[#DCE7F2]">
      {/* Grid */}
      {[20, 40, 60, 80].map((v) => (
        <g key={v}>
          <line x1={v} y1={0} x2={v} y2={100} stroke="#BACADF" strokeOpacity={0.45} strokeWidth={0.3} />
          <line x1={0} y1={v} x2={100} y2={v} stroke="#BACADF" strokeOpacity={0.45} strokeWidth={0.3} />
        </g>
      ))}
      {/* River & Avenue */}
      <path d="M 0 72 C 30 58, 65 80, 100 62" fill="none" stroke="#2778D4" strokeOpacity={0.2} strokeWidth={2.5} />
      <path d="M 0 44 C 35 48, 65 38, 100 42" fill="none" stroke="#FFFFFF" strokeOpacity={0.85} strokeWidth={1.6} />

      {/* Route line */}
      {routeFromTeam && routeToCall && (
        <line
          x1={project(routeFromTeam.latitude, routeFromTeam.longitude).x}
          y1={project(routeFromTeam.latitude, routeFromTeam.longitude).y}
          x2={project(routeToCall.latitude, routeToCall.longitude).x}
          y2={project(routeToCall.latitude, routeToCall.longitude).y}
          stroke="#2778D4"
          strokeWidth={1.1}
          strokeDasharray="2.5 2"
        />
      )}

      {/* Citizen focus ring */}
      {calls.length === 0 && !routeToCall && (
        <g>
          <circle cx={fp.x} cy={fp.y} r={radius} fill="#2778D4" fillOpacity={0.16} stroke="#2778D4" strokeOpacity={0.45} strokeWidth={0.5} />
          <circle cx={fp.x} cy={fp.y} r={2.8} fill="#FFFFFF" />
          <circle cx={fp.x} cy={fp.y} r={1.8} fill="#2778D4" />
        </g>
      )}

      {/* Teams */}
      {teams.map((team) => {
        const p = project(team.latitude, team.longitude);
        return (
          <g key={team.id}>
            <circle cx={p.x} cy={p.y} r={2.2} fill="#FFFFFF" />
            <circle cx={p.x} cy={p.y} r={1.4} fill={team.available ? '#24966D' : '#10243A'} />
          </g>
        );
      })}

      {/* Calls */}
      {calls.map((call) => {
        const p = project(call.latitude, call.longitude);
        const color = call.status === 'RESOLVED' ? '#24966D' : CATEGORY_META[call.category].color;
        return (
          <g
            key={call.id}
            style={{ cursor: onCallSelect ? 'pointer' : 'default' }}
            onClick={() => onCallSelect?.(call)}
          >
            <circle cx={p.x} cy={p.y} r={4.2} fill={color} fillOpacity={0.22} />
            <circle cx={p.x} cy={p.y} r={2.4} fill="#FFFFFF" />
            <circle cx={p.x} cy={p.y} r={1.6} fill={color} />
          </g>
        );
      })}
    </svg>
  );
}
