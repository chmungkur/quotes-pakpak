import React, { useId } from 'react';

export const PakpakOlesBorder: React.FC<{ className?: string; height?: number }> = ({
  className = '',
  height = 8,
}) => {
  const rawId = useId();
  const patternId = `oles_pat_${rawId.replace(/[^a-zA-Z0-9_]/g, '')}`;
  return (
    <div
      className={`w-full overflow-hidden bg-[#14110F] shrink-0 ${className}`}
      style={{ height }}
      aria-hidden="true"
    >
      <svg className="w-full h-full block" preserveAspectRatio="none">
        <defs>
          <pattern id={patternId} width="24" height={height} patternUnits="userSpaceOnUse">
            <rect width="24" height={height} fill="#14110F" />
            <polygon
              points={`6,${height * 0.14} 10.5,${height * 0.5} 6,${height * 0.86} 1.5,${height * 0.5}`}
              fill="#9E1B1E"
              stroke="#FAF6EE"
              strokeWidth="0.6"
            />
            <circle cx="6" cy={height * 0.5} r={Math.max(1, height * 0.11)} fill="#FAF6EE" />
            <polygon
              points={`18,${height * 0.14} 22.5,${height * 0.5} 18,${height * 0.86} 13.5,${height * 0.5}`}
              fill="#E3BE4B"
              stroke="#FAF6EE"
              strokeWidth="0.6"
            />
            <circle cx="18" cy={height * 0.5} r={Math.max(1, height * 0.11)} fill="#FAF6EE" />
          </pattern>
        </defs>
        <rect width="100%" height="100%" fill={`url(#${patternId})`} />
      </svg>
    </div>
  );
};

export const PakpakSapoCrest: React.FC<{
  className?: string;
  size?: number;
  roofColor?: string;
  goldAccent?: string;
}> = ({ className = '', size = 48, roofColor = '#9E1B1E', goldAccent = '#E3BE4B' }) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      className={className}
      aria-hidden="true"
    >
      <path d="M32 6L56 30L48 33L16 33L8 30Z" fill={roofColor} />
      <path d="M32 14L44 29H20Z" fill={goldAccent} opacity="0.92" />
      <rect x="19" y="33" width="26" height="16" rx="2" fill="#1C1714" stroke={goldAccent} strokeWidth="1.5" />
      <rect x="28" y="38" width="8" height="11" fill={goldAccent} />
      <line x1="22" y1="49" x2="22" y2="57" stroke={goldAccent} strokeWidth="2" />
      <line x1="32" y1="49" x2="32" y2="57" stroke={goldAccent} strokeWidth="2" />
      <line x1="42" y1="49" x2="42" y2="57" stroke={goldAccent} strokeWidth="2" />
      <line x1="15" y1="57" x2="49" y2="57" stroke={goldAccent} strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
};
