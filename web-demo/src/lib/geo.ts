import { MONGOLIA_PRESETS } from '../data/speedDemoData';

export function haversineMeters(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6_371_000;
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLon = toRad(lon2 - lon1);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c;
}

export function findNearestPresetAddress(lat: number, lon: number): string {
  let best = MONGOLIA_PRESETS[0];
  let bestDist = Infinity;
  for (const preset of MONGOLIA_PRESETS) {
    const d = haversineMeters(lat, lon, preset.latitude, preset.longitude);
    if (d < bestDist) {
      bestDist = d;
      best = preset;
    }
  }
  if (bestDist < 25_000) {
    return `${best.regionMn}, ${best.nameMn} орчим`;
  }
  return `Монгол Улс (${lat.toFixed(4)}, ${lon.toFixed(4)})`;
}

export function formatTimeAgo(millis: number): string {
  const diffSec = Math.max(0, Math.floor((Date.now() - millis) / 1000));
  if (diffSec < 60) return 'Саяхан';
  if (diffSec < 3600) return `${Math.floor(diffSec / 60)} мин өмнө`;
  if (diffSec < 86400) return `${Math.floor(diffSec / 3600)} цаг өмнө`;
  const d = new Date(millis);
  return `${String(d.getMonth() + 1).padStart(2, '0')}/${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
}

export function formatClock(millis: number): string {
  const d = new Date(millis);
  return [d.getHours(), d.getMinutes(), d.getSeconds()].map((n) => String(n).padStart(2, '0')).join(':');
}
