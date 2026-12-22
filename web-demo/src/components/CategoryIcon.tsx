import {
  Flame,
  Hospital,
  LifeBuoy,
  MoreHorizontal,
  ShieldAlert,
  Waves,
} from 'lucide-react';
import type { EmergencyCategoryId } from '../types/speed';

interface CategoryIconProps {
  category: EmergencyCategoryId;
  className?: string;
}

export function CategoryIcon({ category, className = 'h-5 w-5' }: CategoryIconProps) {
  switch (category) {
    case 'MEDICAL':
      return <Hospital className={className} />;
    case 'POLICE':
      return <ShieldAlert className={className} />;
    case 'FIRE':
      return <Flame className={className} />;
    case 'RESCUE':
      return <LifeBuoy className={className} />;
    case 'DISASTER':
      return <Waves className={className} />;
    default:
      return <MoreHorizontal className={className} />;
  }
}
