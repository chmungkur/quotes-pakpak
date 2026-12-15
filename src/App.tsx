import React, { useState } from 'react';
import {
  Grid2x2,
  Heart,
  Home,
  Palette,
  Shuffle,
  X,
} from 'lucide-react';
import { PakpakSplashOverlay } from './components/PakpakSplashOverlay';
import { AppProvider, useApp, type AppRoute } from './context/AppContext';
import { CategoriesScreen } from './screens/CategoriesScreen';
import { CustomCreatorScreen } from './screens/CustomCreatorScreen';
import { HomeScreen } from './screens/HomeScreen';
import { MyCreationsGalleryScreen } from './screens/MyCreationsGalleryScreen';
import { PosterStudioScreen } from './screens/PosterStudioScreen';
import { QuoteDetailScreen } from './screens/QuoteDetailScreen';
import { FavoritesScreen, RandomQuoteScreen } from './screens/RandomAndFavoritesScreens';
import { MoodQuotesScreen, SearchScreen } from './screens/SearchAndMoodScreens';
import { SettingsScreen } from './screens/SettingsScreen';
import { StudioHubScreen } from './screens/StudioHubScreen';

const TOP_LEVEL_TABS: {
  id: 'beranda' | 'kategori' | 'acak' | 'favorit' | 'karya';
  label: string;
  icon: React.FC<{ className?: string }>;
}[] = [
  { id: 'beranda', label: 'Beranda', icon: Home },
  { id: 'kategori', label: 'Kategori', icon: Grid2x2 },
  { id: 'acak', label: 'Acak', icon: Shuffle },
  { id: 'favorit', label: 'Favorit', icon: Heart },
  { id: 'karya', label: 'Karya', icon: Palette },
];

const AppShell: React.FC = () => {
  const { route, navigate, toastMessage, dismissToast } = useApp();
  const [showSplash, setShowSplash] = useState(true);

  const isTopLevelRoute =
    route.name === 'beranda' ||
    route.name === 'kategori' ||
    route.name === 'acak' ||
    route.name === 'favorit' ||
    route.name === 'karya';

  const renderScreen = (current: AppRoute) => {
    switch (current.name) {
      case 'beranda':
        return <HomeScreen />;
      case 'kategori':
        return <CategoriesScreen initialMain={current.initialMain} />;
      case 'acak':
        return <RandomQuoteScreen />;
      case 'favorit':
        return <FavoritesScreen />;
      case 'karya':
        return <StudioHubScreen />;
      case 'pengaturan':
        return <SettingsScreen />;
      case 'pencarian':
        return <SearchScreen />;
      case 'mood':
        return <MoodQuotesScreen initialMoodCode={current.moodCode} />;
      case 'detail':
        return <QuoteDetailScreen quoteId={current.quoteId} />;
      case 'poster':
        return <PosterStudioScreen initialQuoteId={current.quoteId} />;
      case 'kreator':
        return <CustomCreatorScreen />;
      case 'galeri_karya':
        return <MyCreationsGalleryScreen />;
    }
  };

  return (
    <div className="min-h-screen bg-[#FAF6EE] dark:bg-[#14110F] text-[#1C1714] dark:text-[#F7F2EA] flex flex-col md:flex-row">
      {/* Desktop Left Navigation Rail (shown on top-level tabs) */}
      {isTopLevelRoute && (
        <aside className="hidden md:flex md:flex-col md:w-56 md:shrink-0 border-r border-[#DCD1C2] dark:border-[#3F352E] bg-white/80 dark:bg-[#1E1916]/90 sticky top-0 h-screen p-4 justify-between">
          <div className="space-y-6">
            <button
              type="button"
              onClick={() => navigate({ name: 'beranda' })}
              className="flex items-center gap-2.5 text-left w-full"
            >
              <img
                src="/assets/ic_pakpak_emblem.jpg"
                alt="Quotes Pakpak"
                className="w-10 h-10 rounded-xl object-cover border border-[#E3BE4B]"
              />
              <div className="min-w-0">
                <div className="font-pakpak-display text-sm font-bold tracking-wide truncate">
                  QUOTES PAKPAK
                </div>
                <div className="text-[10px] text-[#9E1B1E] dark:text-[#E3BE4B] font-semibold">
                  Njuah-njuah
                </div>
              </div>
            </button>

            <nav className="space-y-1.5">
              {TOP_LEVEL_TABS.map((tab) => {
                const Icon = tab.icon;
                const active = route.name === tab.id;
                return (
                  <button
                    key={tab.id}
                    type="button"
                    onClick={() => navigate({ name: tab.id })}
                    className={`w-full min-h-[44px] flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-semibold transition ${
                      active
                        ? 'bg-[#9E1B1E] dark:bg-[#D3383B] text-white shadow-xs'
                        : 'text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]'
                    }`}
                  >
                    <Icon className="w-4 h-4 shrink-0" />
                    <span>{tab.label}</span>
                  </button>
                );
              })}
            </nav>
          </div>

          <div className="text-[11px] text-[#685B52] dark:text-[#B8ACA2] px-1">
            Luring • Budaya Pakpak Dairi
          </div>
        </aside>
      )}

      {/* Main Content Container */}
      <main className={`flex-1 min-w-0 ${isTopLevelRoute ? 'pb-20 md:pb-6' : 'pb-6'}`}>
        <div className="max-w-5xl mx-auto px-4 sm:px-6 pt-4 sm:pt-6">
          {renderScreen(route)}
        </div>
      </main>

      {/* Mobile Bottom Navigation Bar */}
      {isTopLevelRoute && (
        <nav
          aria-label="Navigasi Utama"
          className="md:hidden fixed bottom-0 inset-x-0 z-40 bg-white/95 dark:bg-[#1E1916]/95 backdrop-blur border-t border-[#DCD1C2] dark:border-[#3F352E] grid grid-cols-5 px-1 py-1"
        >
          {TOP_LEVEL_TABS.map((tab) => {
            const Icon = tab.icon;
            const active = route.name === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => navigate({ name: tab.id })}
                className={`min-h-[52px] flex flex-col items-center justify-center gap-1 rounded-xl text-[11px] font-semibold transition ${
                  active
                    ? 'text-[#9E1B1E] dark:text-[#E3BE4B]'
                    : 'text-[#685B52] dark:text-[#B8ACA2]'
                }`}
              >
                <Icon className={`w-5 h-5 ${active ? 'stroke-[2.4]' : ''}`} />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>
      )}

      {/* Toast Notification Banner */}
      {toastMessage && (
        <div className="fixed bottom-20 md:bottom-6 left-1/2 -translate-x-1/2 z-50 max-w-sm w-[calc(100%-2rem)] rounded-2xl bg-[#1C1714] dark:bg-[#FAF6EE] text-[#FAF6EE] dark:text-[#14110F] px-4 py-3 shadow-xl flex items-center justify-between gap-3 border border-[#E3BE4B]/40">
          <span className="text-xs font-semibold">{toastMessage}</span>
          <button type="button" onClick={dismissToast} aria-label="Tutup pesan" className="p-1">
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
      )}

      {/* Branded Pakpak Splash Overlay */}
      {showSplash && <PakpakSplashOverlay onFinish={() => setShowSplash(false)} />}
    </div>
  );
};

export const App: React.FC = () => (
  <AppProvider>
    <AppShell />
  </AppProvider>
);

export default App;
