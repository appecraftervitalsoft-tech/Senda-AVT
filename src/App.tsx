import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  BatteryFull,
  Bell,
  Check,
  GitBranch,
  LayoutGrid,
  Plus,
  Settings,
  Signal,
  Timer,
  Wifi,
  X,
} from 'lucide-react';
import { AppIcon } from './components/AppIcon';
import { AppModal } from './components/AppModal';
import { FOCUS_PRESETS, FocusConsole, type FocusPreset } from './components/FocusConsole';
import { LauncherGrid } from './components/LauncherGrid';
import { MissMinutes, type WeatherVibe } from './components/MissMinutes';
import { NewYearFireworks } from './components/NewYearFireworks';
import { OfflineBanner } from './components/PWAInstallButton';
import { SacredTimelineCanvas } from './components/SacredTimelineCanvas';
import { SettingsPanel } from './components/SettingsPanel';
import {
  getInitialState,
  getMissMinutesQuoteForHour,
  getNewYearQuote,
  isNewYearCelebration,
  parseTimeToMinutes,
  resolveMissTimeState,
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

interface LiveWeather {
  tempC: number;
  feelsLikeC: number;
  condition: string;
  vibe: WeatherVibe;
}

function mapWmoWeather(code: number): { condition: string; vibe: WeatherVibe } {
  if (code === 0) return { condition: 'Despejado', vibe: 'sunny' };
  if (code === 1 || code === 2) return { condition: 'Algo nublado', vibe: 'cloudy' };
  if (code === 3) return { condition: 'Nublado', vibe: 'cloudy' };
  if (code === 45 || code === 48) return { condition: 'Niebla', vibe: 'fog' };
  if ([51, 53, 55, 56, 57].includes(code)) return { condition: 'Llovizna', vibe: 'rain' };
  if ([61, 63, 65, 66, 67, 80, 81, 82].includes(code)) return { condition: 'Lluvia', vibe: 'rain' };
  if ([71, 73, 75, 77, 85, 86].includes(code)) return { condition: 'Nieve', vibe: 'snow' };
  if ([95, 96, 99].includes(code)) return { condition: 'Tormenta', vibe: 'storm' };
  return { condition: 'Templado', vibe: 'neutral' };
}

function formatMissWeather(weather: LiveWeather | null): string {
  if (!weather) {
    return 'Sin clima aún. Activa ubicación para verlo.';
  }
  const commentByVibe: Record<WeatherVibe, string> = {
    storm: '¡A cubierto! Ni se te ocurra salir.',
    rain: 'Saca paraguas, no seas valiente.',
    snow: 'Helado afuera. Quédate enfocando.',
    fog: 'No se ve nada. Igual que tus metas.',
    cloudy: 'Cielo gris, perfecto para trabajar.',
    sunny: 'Buen sol afuera, suelta un rato el cel.',
    neutral: 'Clima estable. Sin excusas.',
  };
  return `${weather.condition} · ${weather.tempC}°C (sensación ${weather.feelsLikeC}°C). ${commentByVibe[weather.vibe]}`;
}

export default function App() {
  const [state, setState] = useState<AppState>(loadSavedState);
  const [activeView, setActiveView] = useState<NavView>('inicio');
  const [currentTime, setCurrentTime] = useState<Date>(() => new Date());
  const [searchQuery, setSearchQuery] = useState('');

  // Modal state
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingApp, setEditingApp] = useState<LauncherApp | null>(null);
  const [isPinnedPickerOpen, setIsPinnedPickerOpen] = useState(false);
  const [dockPickerSlot, setDockPickerSlot] = useState<number | null>(null);
  const [appMenuTarget, setAppMenuTarget] = useState<{
    app: LauncherApp;
    dockSlotIndex: number | null;
  } | null>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const longPressTriggeredRef = useRef(false);

  const getAppPressHandlers = (app: LauncherApp, dockSlotIndex: number | null = null) => ({
    onContextMenu: (e: React.MouseEvent) => {
      e.preventDefault();
      setAppMenuTarget({ app, dockSlotIndex });
    },
    onPointerDown: () => {
      longPressTriggeredRef.current = false;
      if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = window.setTimeout(() => {
        longPressTriggeredRef.current = true;
        setAppMenuTarget({ app, dockSlotIndex });
      }, 500);
    },
    onPointerUp: () => {
      if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
    },
    onPointerLeave: () => {
      if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
    },
    onPointerCancel: () => {
      if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
    },
  });

  // Miss Minutes state (first tap shows live weather + feels-like, next taps cycle sarcastic quotes)
  const [quoteIndex, setQuoteIndex] = useState(0);
  const [missTapCount, setMissTapCount] = useState(0);
  const [missBubble, setMissBubble] = useState<string | null>(null);
  const [missMood, setMissMood] = useState<MissMood>('idle');
  const [liveWeather, setLiveWeather] = useState<LiveWeather | null>(null);
  const moodTimeoutRef = useRef<number | null>(null);
  const swipeStartYRef = useRef<number | null>(null);

  // Focus Timer state
  const [selectedPreset, setSelectedPreset] = useState<FocusPreset>(FOCUS_PRESETS[0]);
  const [secondsLeft, setSecondsLeft] = useState(FOCUS_PRESETS[0].minutes * 60);
  const [isTimerRunning, setIsTimerRunning] = useState(false);

  // Toast feedback & reminder tracking
  const [toast, setToast] = useState<string | null>(null);
  const toastTimeoutRef = useRef<number | null>(null);
  const notifiedRemindersRef = useRef<Set<string>>(new Set());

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

  // Fetch real weather via Open-Meteo using browser geolocation (no API key, no mock data)
  const fetchLiveWeather = useCallback(() => {
    if (typeof navigator === 'undefined' || !navigator.geolocation) return;
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        try {
          const { latitude, longitude } = pos.coords;
          const url = `https://api.open-meteo.com/v1/forecast?latitude=${latitude}&longitude=${longitude}&current=temperature_2m,apparent_temperature,weather_code&timezone=auto`;
          const res = await fetch(url);
          if (!res.ok) return;
          const data = (await res.json()) as {
            current?: {
              temperature_2m?: number;
              apparent_temperature?: number;
              weather_code?: number;
            };
          };
          const current = data.current;
          if (!current || typeof current.temperature_2m !== 'number') return;
          const mapped = mapWmoWeather(current.weather_code ?? -1);
          const tempC = Math.round(current.temperature_2m);
          const feelsLikeC =
            typeof current.apparent_temperature === 'number'
              ? Math.round(current.apparent_temperature)
              : tempC;
          setLiveWeather({
            tempC,
            feelsLikeC,
            condition: mapped.condition,
            vibe: mapped.vibe,
          });
        } catch {
          // Ignore network errors silently
        }
      },
      () => {
        // Permission denied or unavailable; leave null
      },
      { maximumAge: 600_000, timeout: 8000 }
    );
  }, []);

  useEffect(() => {
    fetchLiveWeather();
  }, [fetchLiveWeather]);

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

  // 15-minute task reminder checker (web preview notifications + Miss Minutes alert)
  useEffect(() => {
    const checkReminders = () => {
      const now = new Date();
      const nowMinutes = now.getHours() * 60 + now.getMinutes();
      const dateTag = `${now.getFullYear()}-${now.getMonth()}-${now.getDate()}`;
      for (const branch of state.branches) {
        if (branch.completed || !branch.notifyBefore15) continue;
        const targetMinutes = parseTimeToMinutes(branch.time);
        const reminderMinutes = (targetMinutes - 15 + 1440) % 1440;
        if (nowMinutes !== reminderMinutes) continue;
        const key = `${dateTag}:${branch.id}:${branch.time}`;
        if (notifiedRemindersRef.current.has(key)) continue;
        notifiedRemindersRef.current.add(key);

        playCompleteBell(state.settings.soundEnabled);
        showToast(`En 15 min: ${branch.title}`);
        flashMissReaction('alert', `En 15 min: ${branch.title} (${branch.time})`, 5200);
        if (typeof window !== 'undefined' && 'Notification' in window && Notification.permission === 'granted') {
          try {
            new Notification('Senda AVT · Recordatorio', {
              body: `${branch.title} (${branch.time}) — en 15 minutos`,
            });
          } catch {
            // Ignore notification errors inside sandboxed iframes
          }
        }
      }
    };
    checkReminders();
    const id = window.setInterval(checkReminders, 20_000);
    return () => window.clearInterval(id);
  }, [state.branches, state.settings.soundEnabled, showToast, flashMissReaction]);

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
    if (view === 'inicio') setMissTapCount(0);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleMissInteract = () => {
    playMissChime(state.settings.soundEnabled);
    if (isNewYearCelebration(currentTime)) {
      const nextWish = getNewYearQuote(currentTime.getFullYear(), quoteIndex);
      setQuoteIndex((i) => i + 1);
      flashMissReaction('speaking', nextWish, 6000);
      setMissTapCount((n) => n + 1);
      return;
    }
    const hour = currentTime.getHours();
    const timeState = resolveMissTimeState(hour);
    if (missTapCount === 0) {
      if (!liveWeather) fetchLiveWeather();
      const baseReport = formatMissWeather(liveWeather);
      const report = timeState === 'asleep' ? `Zzz... ${baseReport}` : baseReport;
      flashMissReaction('speaking', report, 5000);
    } else {
      const nextQuote = getMissMinutesQuoteForHour(hour, quoteIndex);
      setQuoteIndex((i) => i + 1);
      flashMissReaction('speaking', nextQuote, 4200);
    }
    setMissTapCount((n) => n + 1);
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

  const handleTogglePinnedSlot = (id: string) => {
    playRelayClick(state.settings.soundEnabled);
    const target = state.apps.find((a) => a.id === id);
    if (!target) return;
    const currentlyPinnedNonDock = state.apps.filter((a) => a.favorite && !a.dock);
    const isSelected = currentlyPinnedNonDock.some((a) => a.id === id);

    if (isSelected) {
      setState((current) => ({
        ...current,
        apps: current.apps.map((a) => (a.id === id ? { ...a, favorite: false } : a)),
      }));
      return;
    }

    if (currentlyPinnedNonDock.length >= 4) {
      showToast('Máximo 4 apps fijadas');
      return;
    }

    setState((current) => ({
      ...current,
      apps: current.apps.map((a) =>
        a.id === id ? { ...a, favorite: true, dock: false } : a
      ),
    }));
  };

  const handleSwapDockSlot = (slotIndex: number, newAppId: string) => {
    playRelayClick(state.settings.soundEnabled);
    setState((current) => {
      const currentDock = current.apps.filter((a) => a.dock).slice(0, 4);
      const oldApp = currentDock[slotIndex];
      const nextDockIds = currentDock.map((a) => a.id);
      if (slotIndex < nextDockIds.length) {
        if (nextDockIds.includes(newAppId)) {
          const otherIdx = nextDockIds.indexOf(newAppId);
          nextDockIds[otherIdx] = nextDockIds[slotIndex];
          nextDockIds[slotIndex] = newAppId;
        } else {
          nextDockIds[slotIndex] = newAppId;
        }
      } else if (!nextDockIds.includes(newAppId)) {
        nextDockIds.push(newAppId);
      }
      const nextDockSet = new Set(nextDockIds);
      const updated: LauncherApp[] = current.apps.map((a) => ({
        ...a,
        dock: nextDockSet.has(a.id),
      }));
      const dockOrdered = nextDockIds
        .map((id) => updated.find((a) => a.id === id))
        .filter((a): a is LauncherApp => a !== undefined);
      const rest = updated.filter((a) => !nextDockSet.has(a.id));
      if (oldApp && oldApp.id === newAppId) return current;
      return {
        ...current,
        apps: [...dockOrdered, ...rest],
      };
    });
    setDockPickerSlot(null);
    showToast('Dock actualizado');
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
    if (data.notifyBefore15) {
      if (typeof window !== 'undefined' && 'Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission().catch(() => {});
      }
      showToast('Aviso 15 min antes activado');
    }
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
  const pinnedRowApps = useMemo(
    () => state.apps.filter((a) => a.favorite && !a.dock).slice(0, 4),
    [state.apps]
  );
  const pinnedIdSet = useMemo(
    () => new Set(pinnedRowApps.map((a) => a.id)),
    [pinnedRowApps]
  );
  const dockIdSet = useMemo(
    () => new Set(dockApps.map((a) => a.id)),
    [dockApps]
  );
  const recentRowApps = useMemo(() => {
    const candidates = state.apps.filter(
      (a) => !pinnedIdSet.has(a.id) && !dockIdSet.has(a.id)
    );
    const sorted = [...candidates].sort((a, b) => {
      const timeA = a.lastLaunchedAt ? Date.parse(a.lastLaunchedAt) : 0;
      const timeB = b.lastLaunchedAt ? Date.parse(b.lastLaunchedAt) : 0;
      if (timeB !== timeA) return timeB - timeA;
      return b.launches - a.launches;
    });
    return sorted.slice(0, 4);
  }, [state.apps, pinnedIdSet, dockIdSet]);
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
  const isNewYear = isNewYearCelebration(currentTime);
  const newYearNumber = currentTime.getFullYear();
  const visibleMissBubble =
    missBubble ??
    (isNewYear
      ? `¡Feliz Año Nuevo ${newYearNumber}! Que esta nueva línea temporal sea épica.`
      : null);

  const crtRatio = state.settings.crtEffect
    ? Math.max(0.1, Math.min(1, (state.settings.crtIntensity ?? 60) / 100))
    : 0;

  return (
    <div
      className="relative min-h-screen bg-[#120D08] text-[#F5DFBC]"
      style={{ '--crt-glow': String(0.18 + crtRatio * 0.56) } as React.CSSProperties}
    >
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

      {/* Toggleable Amber CRT Monitor Overlay (scaled by crtIntensity) */}
      {state.settings.crtEffect && (
        <div
          aria-hidden="true"
          className="pointer-events-none fixed inset-0 z-30 overflow-hidden"
        >
          <div
            className="crt-scanlines absolute inset-0"
            style={{ opacity: 0.25 + crtRatio * 0.72 }}
          />
          <div
            className="crt-grille absolute inset-0"
            style={{ opacity: crtRatio * 0.65 }}
          />
          <div
            className="crt-sweep absolute inset-x-0 top-0 h-44"
            style={{ opacity: 0.18 + crtRatio * 0.62 }}
          />
          <div
            className="crt-vignette absolute inset-0"
            style={{ opacity: 0.28 + crtRatio * 0.72 }}
          />
        </div>
      )}

      {/* Minimal Android Status Strip + Top Bar */}
      <header className="sticky top-0 z-40">
        {/* Compact status strip on small viewports */}
        <div className="flex h-6 items-center justify-between bg-[#140E09]/70 px-4 text-[11px] font-mono text-[#C9A25E] backdrop-blur-sm md:hidden">
          <span>{clock.time}</span>
          <div className="flex items-center gap-1.5">
            <Signal className="h-3 w-3" aria-hidden="true" />
            <Wifi className="h-3 w-3" aria-hidden="true" />
            <BatteryFull className="h-3.5 w-3.5" aria-hidden="true" />
          </div>
        </div>

        {/* Minimal Inicio top control: small Gear icon (right) */}
        {activeView === 'inicio' ? (
          <div className="mx-auto flex h-12 max-w-5xl items-center justify-end px-4 sm:px-6">
            <button
              type="button"
              onClick={() => handleNavigate('ajustes')}
              aria-label="Configuración"
              title="Ajustes"
              className="flex h-9 w-9 items-center justify-center rounded-full border border-[#E88528]/25 bg-[#18120B]/70 text-[#C9A25E] backdrop-blur-md transition-colors hover:border-[#F4A340]/60 hover:text-[#F4A340]"
            >
              <Settings className="h-4 w-4" aria-hidden="true" />
            </button>
          </div>
        ) : (
          <div className="border-b border-[#DAAF72]/14 bg-[#140E09]/92 backdrop-blur-md">
            <div className="mx-auto flex h-13 max-w-6xl items-center justify-between gap-3 px-4 sm:px-6">
              <button
                type="button"
                onClick={() => handleNavigate('inicio')}
                className="inline-flex items-center gap-1.5 text-sm font-medium text-[#F4A340] transition-colors hover:text-[#FFD08A] whitespace-nowrap shrink-0"
              >
                <ArrowLeft className="h-4 w-4" aria-hidden="true" />
                Inicio
              </button>

              <nav aria-label="Navegación" className="flex items-center gap-1 sm:gap-2">
                {[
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
                      aria-label={label}
                      title={label}
                      className={`inline-flex h-9 items-center gap-1.5 rounded-sm px-2.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                        active
                          ? 'bg-[#2A1F14] text-[#F4A340] border border-[#E88528]/40'
                          : 'text-[#C9A25E] hover:bg-[#1E150C] hover:text-[#F5DFBC]'
                      }`}
                    >
                      <Icon className="h-4 w-4" aria-hidden="true" />
                      <span className="hidden sm:inline">{label}</span>
                    </button>
                  );
                })}
              </nav>

              {activeView === 'aplicaciones' ? (
                <button
                  type="button"
                  onClick={() => {
                    setEditingApp(null);
                    setIsModalOpen(true);
                  }}
                  className="inline-flex items-center gap-1 rounded-sm bg-[#E88528] px-3 py-1.5 text-xs font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340] whitespace-nowrap shrink-0"
                >
                  <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                  <span className="hidden sm:inline">Nueva app</span>
                </button>
              ) : (
                <span className="w-9 sm:w-20" aria-hidden="true" />
              )}
            </div>
          </div>
        )}
      </header>

      {/* Main Content */}
      <main
        className={`relative z-10 mx-auto max-w-5xl px-4 sm:px-6 ${
          activeView === 'inicio' ? 'pb-28 pt-1' : 'pb-12 pt-5 lg:pt-7'
        }`}
      >
        {activeView === 'inicio' && (
          <div
            onTouchStart={(e) => {
              swipeStartYRef.current = e.touches[0]?.clientY ?? null;
            }}
            onTouchEnd={(e) => {
              const startY = swipeStartYRef.current;
              const endY = e.changedTouches[0]?.clientY ?? null;
              swipeStartYRef.current = null;
              if (startY !== null && endY !== null && startY - endY > 75) {
                handleNavigate('aplicaciones');
              }
            }}
            className="animate-panel-reveal mx-auto flex max-w-xl flex-col gap-5"
          >
            {/* 1. Hora digital */}
            <section className="text-center">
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
              <div className="mt-0.5 flex items-baseline justify-center gap-2">
                <h1 className="font-mono text-6xl font-medium leading-none tracking-tight text-[#F5DFBC] amber-phosphor sm:text-7xl">
                  {clock.time}
                </h1>
                {clock.period && (
                  <span className="font-display text-2xl font-medium text-[#C9A25E]">
                    {clock.period}
                  </span>
                )}
              </div>
            </section>

            {/* New Year Fireworks overlay (Jan 1, 00:00-00:14:59) */}
            {isNewYear && <NewYearFireworks />}

            {/* 2. Miss Minutes */}
            {state.settings.showMissMinutes && (
              <section className="relative z-20 flex flex-col items-center py-1">
                {visibleMissBubble && (
                  <div
                    role="status"
                    className={`animate-panel-reveal mb-2 max-w-xs rounded-sm border px-3 py-1.5 text-center text-xs font-medium shadow-lg ${
                      isNewYear
                        ? 'border-[#FFD580]/75 bg-[#2A190C]/95 text-[#FFF3DC]'
                        : 'border-[#E88528]/50 bg-[#1B140C]/95 text-[#F5DFBC]'
                    }`}
                  >
                    {visibleMissBubble}
                  </div>
                )}
                <MissMinutes
                  currentTime={currentTime}
                  mood={isNewYear && missMood === 'idle' ? 'happy' : missMood}
                  size="hero"
                  weatherVibe={liveWeather?.vibe ?? 'neutral'}
                  timeState={resolveMissTimeState(currentTime.getHours())}
                  celebrating={isNewYear}
                  onInteract={handleMissInteract}
                />
              </section>
            )}

            {/* 3. 4 apps fijadas a elección */}
            <section aria-label="Apps fijadas" className="space-y-2.5">
              <div className="flex items-center justify-between px-1">
                <h2 className="font-mono text-[11px] font-medium uppercase tracking-widest text-[#C9A25E]">
                  Fijadas
                </h2>
                <button
                  type="button"
                  onClick={() => setIsPinnedPickerOpen(true)}
                  className="font-mono text-[11px] text-[#F4A340] transition-colors hover:text-[#FFD08A]"
                >
                  Editar
                </button>
              </div>
              <div className="grid grid-cols-4 gap-3 sm:gap-5">
                {[0, 1, 2, 3].map((idx) => {
                  const app = pinnedRowApps[idx];
                  if (!app) {
                    return (
                      <button
                        key={`pin-empty-${idx}`}
                        type="button"
                        onClick={() => setIsPinnedPickerOpen(true)}
                        aria-label="Fijar app"
                        className="group flex flex-col items-center gap-1.5 focus:outline-none"
                      >
                        <span className="flex h-14 w-14 items-center justify-center rounded-[18px] border border-dashed border-[#E88528]/30 bg-[#18120B]/50 text-[#C9A25E] transition-colors group-hover:border-[#F4A340] group-hover:text-[#F4A340] sm:h-15 sm:w-15">
                          <Plus className="h-5 w-5" aria-hidden="true" />
                        </span>
                        <span className="text-[11px] text-[#8E7350]">Fijar</span>
                      </button>
                    );
                  }
                  return (
                    <button
                      key={app.id}
                      type="button"
                      {...getAppPressHandlers(app, null)}
                      onClick={() => {
                        if (longPressTriggeredRef.current) {
                          longPressTriggeredRef.current = false;
                          return;
                        }
                        handleLaunchApp(app);
                      }}
                      className="group flex flex-col items-center gap-1.5 focus:outline-none"
                    >
                      <span className="avt-icon-tile relative flex h-14 w-14 items-center justify-center rounded-[18px] border border-[#E88528]/35 text-[#F4A340] transition-all duration-150 group-hover:border-[#F4A340]/80 group-hover:text-[#FFD694] sm:h-15 sm:w-15">
                        <AppIcon icon={app.icon} className="h-6 w-6 sm:h-7 sm:w-7" />
                      </span>
                      <span className="max-w-full truncate text-xs font-medium text-[#F5DFBC]">
                        {app.name}
                      </span>
                    </button>
                  );
                })}
              </div>
            </section>

            {/* 4. 4 apps últimas usadas (sin coincidir con las fijadas) */}
            <section aria-label="Últimas usadas" className="space-y-2.5">
              <div className="flex items-center justify-between px-1">
                <h2 className="font-mono text-[11px] font-medium uppercase tracking-widest text-[#C9A25E]">
                  Recientes
                </h2>
                <button
                  type="button"
                  onClick={() => handleNavigate('aplicaciones')}
                  className="font-mono text-[11px] text-[#C9A25E] transition-colors hover:text-[#F4A340]"
                >
                  Ver todas
                </button>
              </div>
              <div className="grid grid-cols-4 gap-3 sm:gap-5">
                {recentRowApps.map((app) => (
                  <button
                    key={app.id}
                    type="button"
                    {...getAppPressHandlers(app, null)}
                    onClick={() => {
                      if (longPressTriggeredRef.current) {
                        longPressTriggeredRef.current = false;
                        return;
                      }
                      handleLaunchApp(app);
                    }}
                    className="group flex flex-col items-center gap-1.5 focus:outline-none"
                  >
                    <span className="avt-icon-tile relative flex h-14 w-14 items-center justify-center rounded-[18px] border border-[#DAAF72]/22 text-[#E5B874] transition-all duration-150 group-hover:border-[#F4A340]/75 group-hover:text-[#FFD694] sm:h-15 sm:w-15">
                      <AppIcon icon={app.icon} className="h-6 w-6 sm:h-7 sm:w-7" />
                    </span>
                    <span className="max-w-full truncate text-xs font-medium text-[#E8CFA6]">
                      {app.name}
                    </span>
                  </button>
                ))}
              </div>
            </section>

            {/* 5. Divergencias Temporales */}
            <section
              aria-label="Divergencias Temporales"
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
                  aria-label="Abrir divergencias temporales"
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
                      <div className="flex min-w-0 items-center gap-2.5">
                        <span className="font-mono text-xs text-[#F4A340] shrink-0">
                          {branch.time}
                        </span>
                        {branch.notifyBefore15 && (
                          <Bell
                            className="h-3.5 w-3.5 shrink-0 text-[#C9A25E]"
                            aria-label="Recordatorio 15 min antes"
                          />
                        )}
                        <span className="truncate text-sm text-[#F5DFBC]">{branch.title}</span>
                      </div>
                      <button
                        type="button"
                        onClick={() => handleToggleBranch(branch.id)}
                        aria-label={`Completar ${branch.title}`}
                        className="group flex h-8 w-8 shrink-0 items-center justify-center rounded-sm hover:bg-[#2A1F14]"
                      >
                        <span
                          className={`block h-5 w-5 rounded-[4px] border-[1.5px] transition-colors ${
                            branch.priority === 'alta'
                              ? 'border-[#D95335] group-hover:bg-[#D95335]/15'
                              : 'border-[#C9A25E]/80 group-hover:border-[#F4A340] group-hover:bg-[#F4A340]/12'
                          }`}
                        />
                      </button>
                    </div>
                  ))}
                </div>
              )}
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
              onOpenOptions={(app) => setAppMenuTarget({ app, dockSlotIndex: null })}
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

      {/* 6. Fixed Customizable Dock (no bottom nav bar) */}
      {activeView === 'inicio' && (
        <section
          aria-label="Dock fijo personalizable"
          className="fixed bottom-3 left-1/2 z-40 w-[calc(100%-2rem)] max-w-md -translate-x-1/2"
        >
          <div className="flex items-center justify-around gap-1.5 rounded-[24px] border border-[#E88528]/32 bg-[#1B130B]/94 px-2.5 py-2.5 shadow-[0_14px_34px_rgba(0,0,0,0.6)] backdrop-blur-md">
            {[0, 1].map((slotIndex) => {
              const app = dockApps[slotIndex];
              if (!app) {
                return (
                  <button
                    key={`dock-empty-${slotIndex}`}
                    type="button"
                    onClick={() => setDockPickerSlot(slotIndex)}
                    aria-label={`Asignar app al dock ${slotIndex + 1}`}
                    className="flex h-12 w-12 items-center justify-center rounded-[16px] border border-dashed border-[#E88528]/35 text-[#C9A25E] transition-colors hover:border-[#F4A340] hover:text-[#F4A340] sm:h-13 sm:w-13"
                  >
                    <Plus className="h-5 w-5" aria-hidden="true" />
                  </button>
                );
              }
              return (
                <button
                  key={app.id}
                  type="button"
                  {...getAppPressHandlers(app, slotIndex)}
                  onClick={() => {
                    if (longPressTriggeredRef.current) {
                      longPressTriggeredRef.current = false;
                      return;
                    }
                    handleLaunchApp(app);
                  }}
                  aria-label={app.name}
                  title={`${app.name} (mantén o clic derecho para opciones)`}
                  className="avt-icon-tile flex h-12 w-12 items-center justify-center rounded-[16px] border border-[#E88528]/35 text-[#F4A340] transition-all duration-150 hover:border-[#F4A340]/85 hover:text-[#FFD694] sm:h-13 sm:w-13"
                >
                  <AppIcon icon={app.icon} className="h-5.5 w-5.5" />
                </button>
              );
            })}

            {/* Center All Applications button */}
            <button
              type="button"
              onClick={() => handleNavigate('aplicaciones')}
              aria-label="Todas las aplicaciones"
              title="Todas las aplicaciones"
              className="flex h-12 w-12 items-center justify-center rounded-[16px] border border-[#E88528] bg-[#281C11] text-[#F4A340] shadow-[0_0_16px_rgba(232,133,40,0.22)] transition-all duration-150 hover:bg-[#332315] hover:text-[#FFD694] sm:h-13 sm:w-13"
            >
              <LayoutGrid className="h-5 w-5" aria-hidden="true" />
            </button>

            {[2, 3].map((slotIndex) => {
              const app = dockApps[slotIndex];
              if (!app) {
                return (
                  <button
                    key={`dock-empty-${slotIndex}`}
                    type="button"
                    onClick={() => setDockPickerSlot(slotIndex)}
                    aria-label={`Asignar app al dock ${slotIndex + 1}`}
                    className="flex h-12 w-12 items-center justify-center rounded-[16px] border border-dashed border-[#E88528]/35 text-[#C9A25E] transition-colors hover:border-[#F4A340] hover:text-[#F4A340] sm:h-13 sm:w-13"
                  >
                    <Plus className="h-5 w-5" aria-hidden="true" />
                  </button>
                );
              }
              return (
                <button
                  key={app.id}
                  type="button"
                  {...getAppPressHandlers(app, slotIndex)}
                  onClick={() => {
                    if (longPressTriggeredRef.current) {
                      longPressTriggeredRef.current = false;
                      return;
                    }
                    handleLaunchApp(app);
                  }}
                  aria-label={app.name}
                  title={`${app.name} (mantén o clic derecho para opciones)`}
                  className="avt-icon-tile flex h-12 w-12 items-center justify-center rounded-[16px] border border-[#E88528]/35 text-[#F4A340] transition-all duration-150 hover:border-[#F4A340]/85 hover:text-[#FFD694] sm:h-13 sm:w-13"
                >
                  <AppIcon icon={app.icon} className="h-5.5 w-5.5" />
                </button>
              );
            })}
          </div>
        </section>
      )}

      {/* Pinned 4 Apps Picker Modal */}
      {isPinnedPickerOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Editar 4 apps fijadas"
        >
          <div className="w-full max-w-md rounded-md border border-[#E88528]/35 bg-[#18120B] p-4 shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#DAAF72]/15 pb-2.5">
              <div>
                <h3 className="font-display text-lg font-semibold text-[#F4A340]">
                  Apps fijadas ({pinnedRowApps.length}/4)
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setIsPinnedPickerOpen(false)}
                aria-label="Cerrar"
                className="flex h-8 w-8 items-center justify-center rounded-sm text-[#C9A25E] hover:bg-[#2A1F14] hover:text-[#F5DFBC]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="grid max-h-72 grid-cols-2 gap-2 overflow-y-auto pr-1">
              {state.apps.map((app) => {
                const isPinned = pinnedIdSet.has(app.id);
                return (
                  <button
                    key={app.id}
                    type="button"
                    onClick={() => handleTogglePinnedSlot(app.id)}
                    className={`flex items-center gap-2.5 rounded-sm border px-2.5 py-2 text-left text-xs transition-colors ${
                      isPinned
                        ? 'border-[#F4A340] bg-[#2D1F11] text-[#FFD08A]'
                        : 'border-[#DAAF72]/18 bg-[#120D08]/60 text-[#F5DFBC] hover:border-[#E88528]/50'
                    }`}
                  >
                    <AppIcon icon={app.icon} className="h-4 w-4 shrink-0 text-[#F4A340]" />
                    <span className="truncate font-medium">{app.name}</span>
                    {isPinned && <Check className="ml-auto h-3.5 w-3.5 shrink-0 text-[#F4A340]" />}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* Dock Slot Picker Modal */}
      {dockPickerSlot !== null && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Cambiar app del dock"
        >
          <div className="w-full max-w-md rounded-md border border-[#E88528]/35 bg-[#18120B] p-4 shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#DAAF72]/15 pb-2.5">
              <h3 className="font-display text-lg font-semibold text-[#F4A340]">
                Dock · Espacio {dockPickerSlot + 1}
              </h3>
              <button
                type="button"
                onClick={() => setDockPickerSlot(null)}
                aria-label="Cerrar"
                className="flex h-8 w-8 items-center justify-center rounded-sm text-[#C9A25E] hover:bg-[#2A1F14] hover:text-[#F5DFBC]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="grid max-h-72 grid-cols-2 gap-2 overflow-y-auto pr-1">
              {state.apps.map((app) => {
                const isCurrent = dockApps[dockPickerSlot]?.id === app.id;
                return (
                  <button
                    key={app.id}
                    type="button"
                    onClick={() => handleSwapDockSlot(dockPickerSlot, app.id)}
                    className={`flex items-center gap-2.5 rounded-sm border px-2.5 py-2 text-left text-xs transition-colors ${
                      isCurrent
                        ? 'border-[#F4A340] bg-[#2D1F11] text-[#FFD08A]'
                        : 'border-[#DAAF72]/18 bg-[#120D08]/60 text-[#F5DFBC] hover:border-[#E88528]/50'
                    }`}
                  >
                    <AppIcon icon={app.icon} className="h-4 w-4 shrink-0 text-[#F4A340]" />
                    <span className="truncate font-medium">{app.name}</span>
                    {isCurrent && <Check className="ml-auto h-3.5 w-3.5 shrink-0 text-[#F4A340]" />}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* App Options Menu Modal */}
      {appMenuTarget && (() => {
        const currentApp =
          state.apps.find((a) => a.id === appMenuTarget.app.id) ?? appMenuTarget.app;
        const isPinned = pinnedIdSet.has(currentApp.id);
        return (
          <div
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm"
            role="dialog"
            aria-modal="true"
            aria-label={`Opciones de ${currentApp.name}`}
            onClick={() => setAppMenuTarget(null)}
          >
            <div
              className="w-full max-w-xs space-y-2 rounded-md border border-[#E88528]/45 bg-[#1B130B] p-4 shadow-2xl"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="flex items-center gap-3 border-b border-[#DAAF72]/15 pb-3">
                <span className="avt-icon-tile flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px] border border-[#E88528]/35 text-[#F4A340]">
                  <AppIcon icon={currentApp.icon} className="h-5 w-5" />
                </span>
                <div className="min-w-0">
                  <p className="truncate font-display text-base font-semibold text-[#F5DFBC]">
                    {currentApp.name}
                  </p>
                  <p className="font-mono text-[11px] text-[#C9A25E]">{currentApp.category}</p>
                </div>
              </div>

              <button
                type="button"
                onClick={() => {
                  setAppMenuTarget(null);
                  handleLaunchApp(currentApp);
                }}
                className="flex w-full items-center justify-between rounded-sm border border-[#DAAF72]/15 bg-[#21180F] px-3.5 py-2.5 text-sm font-medium text-[#F4A340] hover:border-[#E88528]/60"
              >
                <span>Abrir</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </button>

              <button
                type="button"
                onClick={() => {
                  handleTogglePinnedSlot(currentApp.id);
                  setAppMenuTarget(null);
                }}
                className="flex w-full items-center justify-between rounded-sm border border-[#DAAF72]/15 bg-[#21180F] px-3.5 py-2.5 text-sm font-medium text-[#F5DFBC] hover:border-[#E88528]/60"
              >
                <span>{isPinned ? 'Quitar de fijadas' : 'Fijar en Inicio'}</span>
                <ArrowRight className="h-3.5 w-3.5 opacity-70" />
              </button>

              {appMenuTarget.dockSlotIndex !== null && (
                <button
                  type="button"
                  onClick={() => {
                    const slot = appMenuTarget.dockSlotIndex!;
                    setAppMenuTarget(null);
                    setDockPickerSlot(slot);
                  }}
                  className="flex w-full items-center justify-between rounded-sm border border-[#DAAF72]/15 bg-[#21180F] px-3.5 py-2.5 text-sm font-medium text-[#F5DFBC] hover:border-[#E88528]/60"
                >
                  <span>Cambiar espacio del dock</span>
                  <ArrowRight className="h-3.5 w-3.5 opacity-70" />
                </button>
              )}

              <button
                type="button"
                onClick={() => {
                  setAppMenuTarget(null);
                  setEditingApp(currentApp);
                  setIsModalOpen(true);
                }}
                className="flex w-full items-center justify-between rounded-sm border border-[#DAAF72]/15 bg-[#21180F] px-3.5 py-2.5 text-sm font-medium text-[#F5DFBC] hover:border-[#E88528]/60"
              >
                <span>Editar</span>
                <ArrowRight className="h-3.5 w-3.5 opacity-70" />
              </button>

              <button
                type="button"
                onClick={() => {
                  setAppMenuTarget(null);
                  handleDeleteApp(currentApp.id);
                }}
                className="flex w-full items-center justify-between rounded-sm border border-[#D95335]/25 bg-[#21180F] px-3.5 py-2.5 text-sm font-medium text-[#FF9E88] hover:border-[#D95335]/60"
              >
                <span>Eliminar</span>
                <ArrowRight className="h-3.5 w-3.5 opacity-70" />
              </button>

              <button
                type="button"
                onClick={() => setAppMenuTarget(null)}
                className="mt-1 w-full rounded-sm border border-[#DAAF72]/20 bg-[#2A1F14]/70 py-2 text-xs font-medium text-[#C9A25E] hover:text-[#F5DFBC]"
              >
                Cerrar
              </button>
            </div>
          </div>
        );
      })()}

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
          className="animate-panel-reveal fixed bottom-24 left-1/2 z-50 -translate-x-1/2 rounded-full border border-[#E88528]/50 bg-[#1E150C] px-4 py-1.5 text-xs font-medium text-[#F5DFBC] shadow-xl"
        >
          {toast}
        </div>
      )}

      <OfflineBanner />
    </div>
  );
}
