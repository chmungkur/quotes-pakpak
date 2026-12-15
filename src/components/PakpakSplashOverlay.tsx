import React, { useEffect, useState } from 'react';

export const PakpakSplashOverlay: React.FC<{
  onFinish: () => void;
}> = ({ onFinish }) => {
  const [exiting, setExiting] = useState(false);

  useEffect(() => {
    const reduced =
      typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const holdMs = reduced ? 180 : 900;
    const exitMs = reduced ? 60 : 320;

    const t1 = setTimeout(() => setExiting(true), holdMs);
    const t2 = setTimeout(() => onFinish(), holdMs + exitMs);
    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
    };
  }, [onFinish]);

  return (
    <div
      onClick={() => onFinish()}
      role="presentation"
      className={`fixed inset-0 z-50 flex flex-col items-center justify-center bg-gradient-to-b from-[#14110F] via-[#1E1916] to-[#14110F] px-6 transition-all duration-300 ${
        exiting ? 'opacity-0 scale-105 pointer-events-none' : 'opacity-100 scale-100'
      }`}
    >
      {/* Ambient Radial Aura */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            'radial-gradient(circle at 50% 44%, rgba(211,56,59,0.22) 0%, rgba(227,190,75,0.10) 28%, transparent 64%)',
        }}
      />

      <div className="relative flex flex-col items-center text-center max-w-sm">
        {/* Orbital Ring + Emblem */}
        <div className="relative w-36 h-36 flex items-center justify-center">
          <div className="absolute inset-0 rounded-full border border-[#B88E1A]/30" />
          <div
            className="absolute inset-0 rounded-full border-2 border-transparent border-t-[#E3BE4B] border-r-[#D3383B]/70 animate-spin"
            style={{ animationDuration: '3.4s' }}
          />
          <div className="w-28 h-28 rounded-full overflow-hidden border-2 border-[#E3BE4B]/80 bg-[#1E1916] shadow-2xl">
            <img
              src="/assets/ic_pakpak_emblem.jpg"
              alt="QUOTES PAKPAK"
              className="w-full h-full object-cover"
              referrerPolicy="no-referrer"
            />
          </div>
        </div>

        <h1 className="mt-6 font-pakpak-display text-2xl sm:text-[26px] font-bold tracking-[0.14em] text-[#FAF6EE]">
          QUOTES PAKPAK
        </h1>

        <div className="my-3 h-px w-24 bg-gradient-to-r from-transparent via-[#E3BE4B] to-transparent" />

        <p className="text-sm text-[#FAF6EE]/85 tracking-wide">
          Koleksi Sastra Lisan &amp; Studio Karya Pakpak
        </p>

        <div className="mt-6 w-32 h-1 rounded-full bg-[#B88E1A]/25 overflow-hidden">
          <div className="h-full w-full bg-gradient-to-r from-[#D3383B] to-[#E3BE4B] animate-pulse" />
        </div>
      </div>
    </div>
  );
};
