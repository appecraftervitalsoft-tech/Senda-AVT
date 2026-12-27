import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  BatteryFull,
  Check,
  GitBranch,
  Home,
  LayoutGrid,
  Plus,
  Search,
  Settings,
  Signal,
  Timer,
  Wifi,
} from 'lucide-react';
import { AppIcon } from './components/AppIcon';
import { AppModal } from './components/AppModal';
import { FOCUS_PRESETS, FocusConsole, type FocusPreset } from './components/FocusConsole';
import { LauncherGrid } from './components/LauncherGrid';
import { MissMinutes } from './components/MissMinutes';
import { SacredTimelineCanvas } from './components/SacredTimelineCanvas';
import { SettingsPanel } from './components/SettingsPanel';
import {
  getInitialState,
  getTimeGreeting,
  MISS_MINUTES_QUOTES,
  sortBranchesByTime,
  WALLPAPER_OPTIONS,
} from './data/defaults';
import type {
  AppState,
  LauncherApp,
  MissMood,
  NavView,
  TerminalSettings,
  TimelineBranch,
} from './types';
import { playCompleteBell, playMissChime, playRelayClick } from './utils/audio';

const STORAGE_KEY = 'senda_avt_state_v2';

const NAV_ITEMS: { id: NavView; label: string }[] = [
  { id: 'inicio', label: 'Inicio' },
  { id: 'aplicaciones', label: 'Apps' },
  { id: 'linea', label: 'Línea' },
  { id: 'enfoque', label: 'Enfoque' },
  { id: 'ajustes', label: 'Ajustes' },
];

function loadSavedState(): AppState {
  if (typeof window === 'undefined') return getInitialState();
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return getInitialState();
    const parsed = JSON.parse(raw) as Partial<AppState>;
    const fallback = getInitialState();
    return {
      apps: Array.isArray(parsed.apps) ? parsed.apps : fallback.apps,
      cards: Array.isArray(parsed.cards) ? parsed.cards : fallback.cards,
      branches: Array.isArray(parsed.branches)
        ? sortBranchesByTime(parsed.branches)
        : fallback.branches,
      notes: Array.isArray(parsed.notes) ? parsed.notes : fallback.notes,
      focusStats: parsed.focusStats ?? fallback.focusStats,
      settings: { ...fallback.settings, ...(parsed.settings ?? {}) },
    };
  } catch {
    return getInitialState();
  }
}

function formatClock(
  date: Date,
  use24h: boolean,
  showSeconds: boolean
): { time: string; period: string } {
  const rawHours = date.getHours();
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');

  if (use24h) {
    const hours = String(rawHours).padStart(2, '0');
    return {
      time: showSeconds ? `${hours}:${minutes}:${seconds}` : `${hours}:${minutes}`,
      period: '',
    };
  }

  const period = rawHours >= 12 ? 'PM' : 'AM';
  const displayHour = rawHours % 12 === 0 ? 12 : rawHours % 12;
  const hours = String(displayHour).padStart(2, '0');
  return {
    time: showSeconds ? `${hours}:${minutes}:${seconds}` : `${hours}:${minutes}`,
    period,
  };
}

function formatSpanishDate(date: Date): string {
  const formatted = new Intl.DateTimeFormat('es-ES', {
    weekday: 'short',
    day: 'numeric',
    month: 'short',
  }).format(date);
  return formatted.charAt(0).toUpperCase() + formatted.slice(1);
}

export default function App() {
  const [state, setState] = useState<AppState>(loadSavedState);
  const [activeView, setActiveView] = useState<NavView>('inicio');
  const [currentTime, setCurrentTime] = useState<Date>(() => new Date());
  const [searchQuery, setSearchQuery] = useState('');

  // Modal state
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingApp, setEditingApp] = useState<LauncherApp | null>(null);

  // Miss Minutes state (speech bubble appears briefly on interaction)
  const [quoteIndex, setQuoteIndex] = useState(0);
  const [missBubble, setMissBubble] = useState<string | null>(null);
  const [missMood, setMissMood] = useState<MissMood>('idle');
  const moodTimeoutRef = useRef<number | null>(null);

  // Focus Timer state
  const [selectedPreset, setSelectedPreset] = useState<FocusPreset>(FOCUS_PRESETS[0]);
  const [secondsLeft, setSecondsLeft] = useState(FOCUS_PRESETS[0].minutes * 60);
  const [isTimerRunning, setIsTimerRunning] = useState(false);

  // Toast feedback
  const [toast, setToast] = useState<string | null>(null);
  const toastTimeoutRef = useRef<number | null>(null);

  const showToast = useCallback((message: string) => {
    setToast(message);
    if (toastTimeoutRef.current) window.clearTimeout(toastTimeoutRef.current);
    toastTimeoutRef.current = window.setTimeout(() => setToast(null), 2200);
  }, []);

  const flashMissReaction = useCallback(
    (mood: MissMood, message?: string, duration = 3600) => {
      setMissMood(mood);
      if (message) setMissBubble(message);
      if (moodTimeoutRef.current) window.clearTimeout(moodTimeoutRef.current);
      moodTimeoutRef.current = window.setTimeout(() => {
        setMissMood(isTimerRunning ? 'focused' : 'idle');
        setMissBubble(null);
      }, duration);
    },
    [isTimerRunning]
  );

  // Persist to localStorage
  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore storage quota errors
    }
  }, [state]);

  // Real-time clock ticker
  useEffect(() => {
    const id = window.setInterval(() => setCurrentTime(new Date()), 1000);
    return () => window.clearInterval(id);
  }, []);

  // Focus Timer countdown
  useEffect(() => {
    if (!isTimerRunning) return;
    const id = window.setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          setIsTimerRunning(false);
          playCompleteBell(state.settings.soundEnabled);
          const isFocus = selectedPreset.id.startsWith('focus');
          if (isFocus) {
            const today = new Date().toISOString().slice(0, 10);
            setState((current) => ({
              ...current,
              focusStats: {
                completedSessions: current.focusStats.completedSessions + 1,
                totalMinutes: current.focusStats.totalMinutes + selectedPreset.minutes,
                lastDate: today,
              },
            }));
          }
          showToast(isFocus ? `+${selectedPreset.minutes} min` : 'Pausa lista');
          flashMissReaction(
            'happy',
            isFocus ? 'Por fin algo productivo. ¡Sigue así!' : 'Se acabó el descanso. Vuelve.',
            4200
          );
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [isTimerRunning, selectedPreset, state.settings.soundEnabled, showToast, flashMissReaction]);

  // Launch shortcut via anchor element
  const handleLaunchApp = useCallback(
    (app: LauncherApp) => {
      playRelayClick(state.settings.soundEnabled);
      setState((current) => ({
        ...current,
        apps: current.apps.map((item) =>
          item.id === app.id
            ? {
                ...item,
                launches: item.launches + 1,
                lastLaunchedAt: new Date().toISOString(),
              }
            : item
        ),
      }));

      const anchor = document.createElement('a');
      anchor.href = app.url;
      if (!app.url.startsWith('tel:') && !app.url.startsWith('mailto:')) {
        anchor.target = '_blank';
        anchor.rel = 'noopener noreferrer';
      }
      anchor.click();

      showToast(app.name);
    },
    [state.settings.soundEnabled, showToast]
  );

  // Global keyboard shortcuts 1–9
  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      if (isModalOpen) return;
      const target = event.target as HTMLElement | null;
      const tag = target?.tagName?.toLowerCase();
      if (tag === 'input' || tag === 'textarea' || tag === 'select' || target?.isContentEditable) {
        return;
      }
      if (event.metaKey || event.ctrlKey || event.altKey) return;
      if (/^[1-9]$/.test(event.key)) {
        const match = state.apps.find((a) => a.shortcutKey === event.key);
        if (match) {
          event.preventDefault();
          handleLaunchApp(match);
        }
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [state.apps, isModalOpen, handleLaunchApp]);

  const handleNavigate = (view: NavView) => {
    playRelayClick(state.settings.soundEnabled);
    setActiveView(view);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleMissInteract = () => {
    playMissChime(state.settings.soundEnabled);
    const nextQuote =
      quoteIndex === 0 ? getTimeGreeting(currentTime) : MISS_MINUTES_QUOTES[quoteIndex - 1];
    setQuoteIndex((i) => (i + 1) % (MISS_MINUTES_QUOTES.length + 1));
    flashMissReaction('speaking', nextQuote, 3800);
  };

  const handleSaveApp = (
    appData: Omit<LauncherApp, 'id' | 'launches' | 'lastLaunchedAt'>,
    existingId?: string
  ) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => {
      const sanitizedApps = appData.shortcutKey
        ? current.apps.map((a) =>
            a.shortcutKey === appData.shortcutKey && a.id !== existingId
              ? { ...a, shortcutKey: undefined }
              : a
          )
        : current.apps;

      if (existingId) {
        return {
          ...current,
          apps: sanitizedApps.map((a) =>
            a.id === existingId ? { ...a, ...appData } : a
          ),
        };
      }
      const newApp: LauncherApp = {
        ...appData,
        id: `app-${Date.now()}`,
        launches: 0,
      };
      return {
        ...current,
        apps: [newApp, ...sanitizedApps],
      };
    });
    showToast(existingId ? 'Guardado' : `${appData.name} añadida`);
  };

  const handleToggleFavorite = (id: string) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => ({
      ...current,
      apps: current.apps.map((a) => (a.id === id ? { ...a, favorite: !a.favorite } : a)),
    }));
  };

  const handleDeleteApp = (id: string) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => ({
      ...current,
      apps: current.apps.filter((a) => a.id !== id),
    }));
    showToast('Eliminada');
  };

  const handleToggleBranch = (id: string) => {
    const target = state.branches.find((b) => b.id === id);
    if (!target) return;
    if (!target.completed) {
      playCompleteBell(state.settings.soundEnabled);
      flashMissReaction('happy', '¡Alineada!', 2600);
    } else {
      playRelayClick(state.settings.soundEnabled);
    }
    setState((current) => ({
      ...current,
      branches: current.branches.map((b) =>
        b.id === id ? { ...b, completed: !b.completed } : b
      ),
    }));
  };

  const handleAddBranch = (
    data: Omit<TimelineBranch, 'id' | 'completed' | 'position' | 'offset'>
  ) => {
    playRelayClick(state.settings.soundEnabled);
    const newBranch: TimelineBranch = {
      ...data,
      id: `br-${Date.now()}`,
      completed: false,
      position: 50,
      offset: 0.8,
    };
    setState((current) => ({
      ...current,
      branches: sortBranchesByTime([...current.branches, newBranch]),
    }));
  };

  const handleDeleteBranch = (id: string) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => ({
      ...current,
      branches: current.branches.filter((b) => b.id !== id),
    }));
  };

  const handleAddNote = (text: string) => {
    playRelayClick(state.settings.soundEnabled);
    const today = new Date().toISOString().slice(0, 10);
    setState((current) => ({
      ...current,
      notes: [
        { id: `note-${Date.now()}`, text, updatedAt: today },
        ...current.notes,
      ],
    }));
  };

  const handleDeleteNote = (id: string) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => ({
      ...current,
      notes: current.notes.filter((n) => n.id !== id),
    }));
  };

  const handleUpdateSettings = (patch: Partial<TerminalSettings>) => {
    setState((current) => ({
      ...current,
      settings: { ...current.settings, ...patch },
    }));
  };

  const handleSelectPreset = (preset: FocusPreset) => {
    playRelayClick(state.settings.soundEnabled);
    setIsTimerRunning(false);
    setSelectedPreset(preset);
    setSecondsLeft(preset.minutes * 60);
  };

  const handleToggleTimer = () => {
    playRelayClick(state.settings.soundEnabled);
    if (secondsLeft === 0) {
      setSecondsLeft(selectedPreset.minutes * 60);
      setIsTimerRunning(true);
      setMissMood('focused');
      return;
    }
    const next = !isTimerRunning;
    setIsTimerRunning(next);
    setMissMood(next ? 'focused' : 'idle');
  };

  const handleResetTimer = () => {
    playRelayClick(state.settings.soundEnabled);
    setIsTimerRunning(false);
    setSecondsLeft(selectedPreset.minutes * 60);
    setMissMood('idle');
  };

  const dockApps = useMemo(
    () => state.apps.filter((a) => a.dock).slice(0, 4),
    [state.apps]
  );
  const homeGridApps = useMemo(
    () => state.apps.filter((a) => a.favorite && !a.dock).slice(0, 8),
    [state.apps]
  );
  const pendingBranches = useMemo(
    () => sortBranchesByTime(state.branches).filter((b) => !b.completed),
    [state.branches]
  );

  const wallpaperObj = WALLPAPER_OPTIONS.find((w) => w.id === state.settings.wallpaperChoice);
  const wallpaperUrl = wallpaperObj?.image;

  const clock = formatClock(
    currentTime,
    state.settings.use24HourClock,
    state.settings.showSeconds
  );
  const formattedDate = formatSpanishDate(currentTime);

  return (
    <div className="relative min-h-screen bg-[#120D08] text-[#F5DFBC]">
      {/* Selected AVT Wallpaper */}
      {wallpaperUrl ? (
        <div
          aria-hidden="true"
          className="pointer-events-none fixed inset-0 z-0 bg-cover bg-center bg-no-repeat transition-opacity duration-300"
          style={{
            backgroundImage: `url(${wallpaperUrl})`,
            opacity: state.settings.wallpaperOpacity / 100,
          }}
        />
      ) : (
        <div aria-hidden="true" className="avl-grid-lines pointer-events-none fixed inset-0 z-0" />
      )}

      {/* Subtle warm scrim */}
      <div
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 z-0 bg-gradient-to-b from-[#120D08]/78 via-[#120D08]/68 to-[#120D08]/92"
      />

      {/* Toggleable CRT Scanlines & Vignette */}
      {state.settings.crtEffect && (
        <>
          <div aria-hidden="true" className="crt-scanlines pointer-events-none fixed inset-0 z-30 opacity-32" />
          <div aria-hidden="true" className="crt-vignette pointer-events-none fixed inset-0 z-30" />
        </>
      )}

      {/* Android Status Bar (compact mobile) + 3-Zone Top Bar (desktop) */}
      <header className="sticky top-0 z-40 border-b border-[#DAAF72]/14 bg-[#140E09]/88 backdrop-blur-md">
        {/* Subtle Android status strip on small viewports */}
        <div className="flex h-6 items-center justify-between px-4 text-[11px] font-mono text-[#C9A25E] md:hidden">
          <span>{clock.time}</span>
          <div className="flex items-center gap-1.5">
            <Signal className="h-3 w-3" aria-hidden="true" />
            <Wifi className="h-3 w-3" aria-hidden="true" />
            <BatteryFull className="h-3.5 w-3.5" aria-hidden="true" />
          </div>
        </div>

        {/* Desktop 3-Zone Top Bar */}
        <div className="mx-auto hidden h-15 max-w-6xl items-center justify-between gap-8 px-6 md:flex lg:px-8">
          <button
            type="button"
            onClick={() => handleNavigate('inicio')}
            className="font-display text-2xl font-bold tracking-wider text-[#F4A340] transition-colors hover:text-[#FFD08A] whitespace-nowrap shrink-0"
          >
            Senda AVT
          </button>

          <nav aria-label="Navegación" className="flex items-center gap-6">
            {NAV_ITEMS.map((item) => {
              const active = activeView === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleNavigate(item.id)}
                  className={`relative py-2 text-sm font-medium transition-colors whitespace-nowrap shrink-0 ${
                    active ? 'text-[#F4A340]' : 'text-[#C9A25E] hover:text-[#F5DFBC]'
                  }`}
                >
                  {item.label}
                  {active && (
                    <span
                      aria-hidden="true"
                      className="absolute inset-x-0 -bottom-[11px] h-[2px] bg-[#E88528]"
                    />
                  )}
                </button>
              );
            })}
          </nav>

          <button
            type="button"
            onClick={() => {
              setEditingApp(null);
              setIsModalOpen(true);
            }}
            className="inline-flex items-center gap-1.5 rounded-sm bg-[#E88528] px-4 py-1.5 text-sm font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340] whitespace-nowrap shrink-0"
          >
            <Plus className="h-4 w-4" aria-hidden="true" />
            Nueva app
          </button>
        </div>
      </header>

      {/* Main Content */}
      <main className="relative z-10 mx-auto max-w-6xl px-4 pb-24 pt-5 sm:px-6 md:pb-12 lg:px-8 lg:pt-8">
        {activeView === 'inicio' && (
          <div className="animate-panel-reveal flex flex-col gap-6 lg:gap-8">
            {/* Android Home Screen Hero: Big Clock + Miss Minutes */}
            <section className="flex flex-col items-center justify-between gap-4 sm:flex-row sm:items-end lg:px-2">
              <div className="text-center sm:text-left">
                <p className="font-mono text-xs tracking-wide text-[#C9A25E] sm:text-sm">
                  {formattedDate}
                  {isTimerRunning && (
                    <button
                      type="button"
                      onClick={() => handleNavigate('enfoque')}
                      className="ml-2.5 text-[#F4A340] underline decoration-[#E88528]/50 underline-offset-4"
                    >
                      {String(Math.floor(secondsLeft / 60)).padStart(2, '0')}:
                      {String(secondsLeft % 60).padStart(2, '0')}
                    </button>
                  )}
                </p>
                <div className="mt-0.5 flex items-baseline justify-center gap-2 sm:justify-start">
                  <h1 className="font-mono text-6xl font-medium leading-none tracking-tight text-[#F5DFBC] amber-phosphor sm:text-7xl lg:text-8xl">
                    {clock.time}
                  </h1>
                  {clock.period && (
                    <span className="font-display text-2xl font-medium text-[#C9A25E]">
                      {clock.period}
                    </span>
                  )}
                </div>
              </div>

              {state.settings.showMissMinutes && (
                <div className="relative flex flex-col items-center">
                  {missBubble && (
                    <div
                      role="status"
                      className="animate-panel-reveal absolute -top-9 z-20 whitespace-nowrap rounded-sm border border-[#E88528]/50 bg-[#1B140C] px-3 py-1.5 text-xs font-medium text-[#F5DFBC] shadow-lg"
                    >
                      {missBubble}
                    </div>
                  )}
                  <MissMinutes
                    currentTime={currentTime}
                    mood={missMood}
                    size="hero"
                    onInteract={handleMissInteract}
                  />
                </div>
              )}
            </section>

            {/* Sleek Android Search Bar */}
            <form
              onSubmit={(e) => {
                e.preventDefault();
                handleNavigate('aplicaciones');
              }}
              className="relative mx-auto w-full max-w-2xl"
            >
              <Search
                className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-[#C9A25E]"
                aria-hidden="true"
              />
              <input
                type="search"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Buscar apps..."
                aria-label="Buscar apps"
                className="h-12 w-full rounded-full border border-[#DAAF72]/28 bg-[#18120B]/88 pl-11 pr-24 text-sm text-[#F5DFBC] placeholder:text-[#8E7350] backdrop-blur-md transition-colors focus:border-[#E88528] focus:outline-none"
              />
              <button
                type="button"
                onClick={() => handleNavigate('aplicaciones')}
                className="absolute right-2 top-1/2 -translate-y-1/2 rounded-full bg-[#2A1F14] px-3.5 py-1.5 text-xs font-medium text-[#F4A340] transition-colors hover:bg-[#E88528] hover:text-[#120D08]"
              >
                Cajón
              </button>
            </form>

            {/* Home Screen Android App Grid (4x2 mobile, 8x1 desktop) */}
            <section
              aria-label="Apps de inicio"
              className="grid grid-cols-4 gap-x-3 gap-y-6 pt-1 sm:gap-x-6 lg:grid-cols-8"
            >
              {homeGridApps.map((app) => (
                <button
                  key={app.id}
                  type="button"
                  onClick={() => handleLaunchApp(app)}
                  className="group flex flex-col items-center gap-2 focus:outline-none"
                >
                  <span className="avt-icon-tile relative flex h-14 w-14 items-center justify-center rounded-[18px] border border-[#E88528]/32 text-[#F4A340] transition-all duration-150 group-hover:border-[#F4A340]/80 group-hover:text-[#FFD694] sm:h-16 sm:w-16">
                    <AppIcon icon={app.icon} className="h-6 w-6 sm:h-7 sm:w-7" />
                    {app.shortcutKey && (
                      <span className="absolute -bottom-1 -right-1 flex h-4 w-4 items-center justify-center rounded-sm border border-[#E88528]/45 bg-[#120D08] font-mono text-[9px] text-[#F4A340]">
                        {app.shortcutKey}
                      </span>
                    )}
                  </span>
                  <span className="max-w-full truncate text-xs font-medium text-[#F5DFBC]">
                    {app.name}
                  </span>
                </button>
              ))}
            </section>

            {/* Compact Live Timeline Widget */}
            <section
              aria-label="Widget Divergencias Temporales"
              className="overflow-hidden rounded-md border border-[#E88528]/25 bg-[#18120B]/86 backdrop-blur-md"
            >
              <div className="flex items-center justify-between border-b border-[#DAAF72]/12 px-4 py-2.5 sm:px-5">
                <button
                  type="button"
                  onClick={() => handleNavigate('linea')}
                  className="inline-flex items-center gap-2 font-display text-lg font-semibold tracking-wide text-[#F4A340] hover:text-[#FFD08A]"
                >
                  <GitBranch className="h-4 w-4" aria-hidden="true" />
                  Divergencias Temporales
                </button>
                <button
                  type="button"
                  onClick={() => handleNavigate('linea')}
                  aria-label="Abrir línea temporal"
                  className="inline-flex items-center gap-1 font-mono text-xs text-[#C9A25E] hover:text-[#F5DFBC]"
                >
                  {pendingBranches.length}
                  <ArrowRight className="h-3.5 w-3.5" />
                </button>
              </div>

              {/* Mini Glowing Strand */}
              <div className="avl-grid-lines px-4 pt-3">
                <svg viewBox="0 0 600 44" className="h-9 w-full" aria-hidden="true">
                  <path
                    d="M 0 22 C 120 12, 240 32, 360 22 C 480 12, 540 28, 600 22"
                    fill="none"
                    stroke="#C97423"
                    strokeWidth="1.5"
                    strokeOpacity="0.5"
                    className="animate-timeline-flow"
                  />
                  <line x1="0" y1="22" x2="600" y2="22" stroke="#E88528" strokeWidth="2.5" />
                  {pendingBranches.map((b) => {
                    const x = (b.position / 100) * 560 + 20;
                    const y = b.offset > 0 ? 7 : 37;
                    return (
                      <g key={b.id}>
                        <path
                          d={`M ${x} 22 Q ${x + 12} 22 ${x + 28} ${y}`}
                          fill="none"
                          stroke={b.priority === 'alta' ? '#D95335' : '#F4A340'}
                          strokeWidth="2"
                        />
                        <circle
                          cx={x + 28}
                          cy={y}
                          r="4"
                          fill={b.priority === 'alta' ? '#D95335' : '#F4A340'}
                        />
                      </g>
                    );
                  })}
                </svg>
              </div>

              {pendingBranches.length > 0 && (
                <div className="divide-y divide-[#DAAF72]/10 px-4 pb-2 sm:px-5">
                  {pendingBranches.slice(0, 2).map((branch) => (
                    <div
                      key={branch.id}
                      className="flex items-center justify-between gap-3 py-2"
                    >
                      <div className="flex min-w-0 items-center gap-3">
                        <span className="font-mono text-xs text-[#F4A340] shrink-0">
                          {branch.time}
                        </span>
                        <span className="truncate text-sm text-[#F5DFBC]">{branch.title}</span>
                      </div>
                      <button
                        type="button"
                        onClick={() => handleToggleBranch(branch.id)}
                        aria-label={`Completar ${branch.title}`}
                        className="flex h-8 w-8 shrink-0 items-center justify-center rounded-sm text-[#C9A25E] hover:bg-[#2A1F14] hover:text-[#F4A340]"
                      >
                        <Check className="h-4 w-4" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </section>

            {/* Signature Android Bottom Dock */}
            <section aria-label="Dock" className="mx-auto w-full max-w-md pt-1">
              <div className="flex items-center justify-around rounded-[24px] border border-[#E88528]/30 bg-[#1B130B]/92 px-4 py-3 shadow-[0_14px_34px_rgba(0,0,0,0.55)] backdrop-blur-md">
                {dockApps.map((app) => (
                  <button
                    key={app.id}
                    type="button"
                    onClick={() => handleLaunchApp(app)}
                    aria-label={app.name}
                    title={app.name}
                    className="avt-icon-tile flex h-13 w-13 items-center justify-center rounded-[16px] border border-[#E88528]/35 text-[#F4A340] transition-all duration-150 hover:border-[#F4A340]/85 hover:text-[#FFD694] sm:h-14 sm:w-14"
                  >
                    <AppIcon icon={app.icon} className="h-6 w-6" />
                  </button>
                ))}
              </div>
            </section>
          </div>
        )}

        {activeView === 'aplicaciones' && (
          <div className="animate-panel-reveal">
            <LauncherGrid
              apps={state.apps}
              cards={state.cards}
              viewMode={state.settings.viewMode}
              searchQuery={searchQuery}
              onSearchChange={setSearchQuery}
              onViewModeChange={(viewMode) => handleUpdateSettings({ viewMode })}
              onLaunch={handleLaunchApp}
              onToggleFavorite={handleToggleFavorite}
              onEdit={(app) => {
                setEditingApp(app);
                setIsModalOpen(true);
              }}
              onDelete={handleDeleteApp}
              onAddNew={() => {
                setEditingApp(null);
                setIsModalOpen(true);
              }}
              onUpdateCards={(cards) =>
                setState((current) => ({ ...current, cards }))
              }
            />
          </div>
        )}

        {activeView === 'linea' && (
          <div className="animate-panel-reveal">
            <SacredTimelineCanvas
              branches={state.branches}
              onToggleBranch={handleToggleBranch}
              onAddBranch={handleAddBranch}
              onDeleteBranch={handleDeleteBranch}
            />
          </div>
        )}

        {activeView === 'enfoque' && (
          <div className="animate-panel-reveal space-y-5">
            <FocusConsole
              selectedPresetId={selectedPreset.id}
              secondsLeft={secondsLeft}
              totalSeconds={selectedPreset.minutes * 60}
              isRunning={isTimerRunning}
              focusStats={state.focusStats}
              notes={state.notes}
              onSelectPreset={handleSelectPreset}
              onToggleRun={handleToggleTimer}
              onReset={handleResetTimer}
              onAddNote={handleAddNote}
              onDeleteNote={handleDeleteNote}
            />
          </div>
        )}

        {activeView === 'ajustes' && (
          <div className="animate-panel-reveal">
            <SettingsPanel
              settings={state.settings}
              fullState={state}
              onUpdateSettings={handleUpdateSettings}
              onImportState={(imported) => {
                setState(imported);
                showToast('Importado');
              }}
              onResetAll={() => {
                setState(getInitialState());
                setIsTimerRunning(false);
                setSelectedPreset(FOCUS_PRESETS[0]);
                setSecondsLeft(FOCUS_PRESETS[0].minutes * 60);
              }}
            />
          </div>
        )}
      </main>

      {/* Compact Mobile Android Gesture/Tab Bar */}
      <nav
        aria-label="Navegación móvil"
        className="fixed bottom-0 left-0 right-0 z-40 grid h-14 grid-cols-5 border-t border-[#DAAF72]/20 bg-[#140E09]/96 backdrop-blur-md md:hidden"
      >
        {[
          { id: 'inicio' as NavView, label: 'Inicio', Icon: Home },
          { id: 'aplicaciones' as NavView, label: 'Apps', Icon: LayoutGrid },
          { id: 'linea' as NavView, label: 'Línea', Icon: GitBranch },
          { id: 'enfoque' as NavView, label: 'Enfoque', Icon: Timer },
          { id: 'ajustes' as NavView, label: 'Ajustes', Icon: Settings },
        ].map(({ id, label, Icon }) => {
          const active = activeView === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => handleNavigate(id)}
              className={`flex min-h-[44px] flex-col items-center justify-center gap-0.5 text-[10px] font-medium transition-colors ${
                active ? 'text-[#F4A340]' : 'text-[#A6875D]'
              }`}
            >
              <Icon className="h-4.5 w-4.5" aria-hidden="true" />
              <span>{label}</span>
            </button>
          );
        })}
      </nav>

      {/* Add / Edit App Modal */}
      <AppModal
        isOpen={isModalOpen}
        editingApp={editingApp}
        onClose={() => {
          setIsModalOpen(false);
          setEditingApp(null);
        }}
        onSave={handleSaveApp}
      />

      {/* Compact Toast */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="animate-panel-reveal fixed bottom-20 left-1/2 z-50 -translate-x-1/2 rounded-full border border-[#E88528]/50 bg-[#1E150C] px-4 py-1.5 text-xs font-medium text-[#F5DFBC] shadow-xl md:bottom-6"
        >
          {toast}
        </div>
      )}
    </div>
  );
}
