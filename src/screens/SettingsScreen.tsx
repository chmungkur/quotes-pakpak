import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Bell,
  Database,
  Info,
  Moon,
  ShieldCheck,
  Sun,
  Monitor,
  X,
} from 'lucide-react';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { useApp } from '../context/AppContext';
import type { ThemeMode } from '../types/pakpak';

export const SettingsScreen: React.FC = () => {
  const {
    quotes,
    dedupReport,
    preferences,
    setThemeMode,
    setDailyNotificationEnabled,
    setDailyNotificationTime,
    showMessage,
    goBack,
  } = useApp();

  const [showPrivacyModal, setShowPrivacyModal] = useState(false);
  const [showAboutModal, setShowAboutModal] = useState(false);

  const stats = useMemo(() => {
    let q = 0;
    let u = 0;
    let p = 0;
    for (const item of quotes) {
      if (item.mainCategory === 'QUOTES_PAKPAK') q++;
      else if (item.mainCategory === 'UMPAMA_PAKPAK') u++;
      else if (item.mainCategory === 'PANTUN_PAKPAK') p++;
    }
    return { total: quotes.length, q, u, p };
  }, [quotes]);

  const timeValue = `${String(preferences.dailyNotificationHour).padStart(2, '0')}:${String(
    preferences.dailyNotificationMinute,
  ).padStart(2, '0')}`;

  const handleToggleReminder = async (next: boolean) => {
    if (next && typeof Notification !== 'undefined' && Notification.permission === 'default') {
      try {
        await Notification.requestPermission();
      } catch {
        // ignore browser permission dialog issues
      }
    }
    setDailyNotificationEnabled(next);
  };

  return (
    <div className="max-w-2xl mx-auto space-y-5 pb-10">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={goBack}
          aria-label="Kembali"
          className="min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E]"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        <div>
          <h1 className="text-xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">Pengaturan</h1>
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
            Tampilan, pengingat harian, statistik database luring &amp; privasi.
          </p>
        </div>
      </div>

      {/* Theme Mode Card */}
      <section className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 sm:p-5 space-y-3">
        <h2 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">Tema Tampilan</h2>
        <div className="grid grid-cols-3 gap-2">
          {(
            [
              { id: 'SYSTEM' as ThemeMode, label: 'Sistem', icon: Monitor },
              { id: 'LIGHT' as ThemeMode, label: 'Terang', icon: Sun },
              { id: 'DARK' as ThemeMode, label: 'Gelap', icon: Moon },
            ] as const
          ).map((item) => {
            const Icon = item.icon;
            const active = preferences.themeMode === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setThemeMode(item.id)}
                className={`min-h-[44px] inline-flex items-center justify-center gap-2 rounded-xl border text-xs font-bold transition ${
                  active
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                <Icon className="w-4 h-4" />
                {item.label}
              </button>
            );
          })}
        </div>
      </section>

      {/* Daily Reminder Card */}
      <section className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 sm:p-5 space-y-4">
        <div className="flex items-start justify-between gap-4">
          <div className="flex items-start gap-3">
            <Bell className="w-5 h-5 text-[#9E1B1E] dark:text-[#E3BE4B] mt-0.5 shrink-0" />
            <div>
              <h2 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Pengingat Quotes Harian
              </h2>
              <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-0.5">
                Simpan preferensi jadwal pengingat harian Anda secara lokal di peramban.
              </p>
            </div>
          </div>
          <label className="relative inline-flex items-center cursor-pointer shrink-0">
            <input
              type="checkbox"
              checked={preferences.dailyNotificationEnabled}
              onChange={(e) => void handleToggleReminder(e.target.checked)}
              className="sr-only peer"
            />
            <div className="w-11 h-6 bg-[#DCD1C2] dark:bg-[#3F352E] rounded-full peer peer-checked:bg-[#9E1B1E] dark:peer-checked:bg-[#D3383B] after:content-[''] after:absolute after:top-0.5 after:left-0.5 after:bg-white after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:after:translate-x-5" />
          </label>
        </div>

        <div className="flex items-center justify-between gap-3 pt-2 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60">
          <span className="text-xs font-semibold text-[#1C1714] dark:text-[#F7F2EA]">
            Waktu Pengingat
          </span>
          <input
            type="time"
            value={timeValue}
            onChange={(e) => {
              const [hhStr, mmStr] = e.target.value.split(':');
              const hh = Number(hhStr);
              const mm = Number(mmStr);
              if (Number.isFinite(hh) && Number.isFinite(mm)) {
                setDailyNotificationTime(hh, mm);
              }
            }}
            className="rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-1.5 text-sm font-semibold tabular-nums"
          />
        </div>
      </section>

      {/* Offline Corpus Statistics */}
      <section className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden">
        <PakpakOlesBorder height={5} />
        <div className="p-4 sm:p-5 space-y-3">
          <div className="flex items-center gap-2">
            <Database className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            <h2 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Statistik Database Luring &amp; Deduplikasi
            </h2>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
            {[
              { label: 'Total Aktif', val: stats.total },
              { label: 'Quotes', val: stats.q },
              { label: 'Umpama', val: stats.u },
              { label: 'Pantun', val: stats.p },
            ].map((s) => (
              <div
                key={s.label}
                className="rounded-xl bg-[#FAF6EE] dark:bg-[#14110F] border border-[#DCD1C2]/70 dark:border-[#3F352E] p-3"
              >
                <div className="text-lg font-bold text-[#9E1B1E] dark:text-[#E3BE4B] tabular-nums">
                  {s.val}
                </div>
                <div className="text-[11px] text-[#685B52] dark:text-[#B8ACA2]">{s.label}</div>
              </div>
            ))}
          </div>

          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] tabular-nums">
            Audit korpus: {dedupReport.acceptedCount} entri unik lolos dari {dedupReport.totalInput}{' '}
            data mentah ({dedupReport.rejectedExactCount + dedupReport.rejectedNearTextCount}{' '}
            duplikat disaring otomatis).
          </p>
        </div>
      </section>

      {/* Privacy & About Buttons */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <button
          type="button"
          onClick={() => setShowPrivacyModal(true)}
          className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 text-left hover:border-[#9E1B1E]/50 flex items-center gap-3"
        >
          <ShieldCheck className="w-5 h-5 text-[#1E6B43] dark:text-[#6BD69B] shrink-0" />
          <div>
            <div className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Kebijakan Privasi
            </div>
            <div className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              100% luring &amp; tanpa akun
            </div>
          </div>
        </button>

        <button
          type="button"
          onClick={() => setShowAboutModal(true)}
          className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 text-left hover:border-[#9E1B1E]/50 flex items-center gap-3"
        >
          <Info className="w-5 h-5 text-[#9E1B1E] dark:text-[#E3BE4B] shrink-0" />
          <div>
            <div className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Tentang Aplikasi
            </div>
            <div className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              QUOTES PAKPAK v1.1.0
            </div>
          </div>
        </button>
      </div>

      {/* Privacy Modal */}
      {showPrivacyModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowPrivacyModal(false)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-3 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Kebijakan Privasi (Luring)
              </h3>
              <button type="button" onClick={() => setShowPrivacyModal(false)} className="p-1">
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="text-xs sm:text-sm text-[#685B52] dark:text-[#B8ACA2] space-y-2 leading-relaxed">
              <p>
                <strong>QUOTES PAKPAK</strong> berjalan sepenuhnya secara luring di peramban Anda tanpa
                pendaftaran akun maupun pengiriman data ke server eksternal.
              </p>
              <p>
                Favorit, folder koleksi, foto yang Anda impor ke Studio Karya, serta draft desain
                disimpan hanya di penyimpanan lokal perangkat (localStorage &amp; IndexedDB) dan dapat
                dihapus kapan saja oleh pengguna.
              </p>
            </div>
            <button
              type="button"
              onClick={() => {
                setShowPrivacyModal(false);
                showMessage('Seluruh data karya tersimpan lokal di perangkat Anda.');
              }}
              className="w-full rounded-xl bg-[#9E1B1E] text-white py-2.5 text-xs font-bold"
            >
              Mengerti
            </button>
          </div>
        </div>
      )}

      {/* About Modal */}
      {showAboutModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowAboutModal(false)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl text-center"
            onClick={(e) => e.stopPropagation()}
          >
            <img
              src="/assets/ic_pakpak_emblem.jpg"
              alt="Lambang Quotes Pakpak"
              className="w-16 h-16 rounded-2xl mx-auto object-cover border-2 border-[#E3BE4B]"
            />
            <div>
              <h3 className="font-pakpak-display text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                QUOTES PAKPAK
              </h3>
              <p className="text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B]">
                Versi Web 1.1.0 • Studio Budaya Pakpak
              </p>
            </div>
            <p className="text-xs sm:text-sm text-[#685B52] dark:text-[#B8ACA2] leading-relaxed">
              Aplikasi pelestarian literasi lisan Pakpak Dairi: menghimpun Quotes, Umpama, dan
              Pantun beserta terjemahan bahasa Indonesia, dilengkapi Studio Poster &amp; Editor
              Karya Multi-Layer luring.
            </p>
            <button
              type="button"
              onClick={() => setShowAboutModal(false)}
              className="w-full rounded-xl bg-[#9E1B1E] text-white py-2.5 text-xs font-bold"
            >
              Tutup
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
