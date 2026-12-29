export type NavView = 'inicio' | 'aplicaciones' | 'linea' | 'enfoque' | 'ajustes';

export type AppCategory =
  | 'Sistema'
  | 'Comunicación'
  | 'Trabajo'
  | 'Creatividad'
  | 'Utilidades';

export type AppIconKey =
  | 'phone'
  | 'message-square'
  | 'globe'
  | 'camera'
  | 'mail'
  | 'calendar'
  | 'map'
  | 'music'
  | 'image'
  | 'book-open'
  | 'folder'
  | 'clock'
  | 'code'
  | 'palette'
  | 'video'
  | 'file-text'
  | 'terminal'
  | 'bookmark'
  | 'cloud'
  | 'compass'
  | 'check-square'
  | 'cpu'
  | 'settings';

export type WallpaperChoice = 'atrio' | 'emblema' | 'escritorio' | 'oscuro';

export interface LauncherApp {
  id: string;
  name: string;
  url: string;
  description: string;
  category: AppCategory;
  icon: AppIconKey;
  favorite: boolean;
  dock?: boolean;
  shortcutKey?: string;
  launches: number;
  lastLaunchedAt?: string;
}

export type BranchPriority = 'normal' | 'alta';

export interface TimelineBranch {
  id: string;
  title: string;
  time: string;
  note: string;
  priority: BranchPriority;
  completed: boolean;
  notifyBefore15?: boolean;
  position: number;
  offset: number;
}

export interface QuickNote {
  id: string;
  text: string;
  updatedAt: string;
}

export interface FocusStats {
  completedSessions: number;
  totalMinutes: number;
  lastDate: string;
}

export interface AppCard {
  id: string;
  title: string;
  appIds: string[];
}

export interface TerminalSettings {
  crtEffect: boolean;
  crtIntensity: number;
  wallpaperChoice: WallpaperChoice;
  wallpaperOpacity: number;
  use24HourClock: boolean;
  showSeconds: boolean;
  soundEnabled: boolean;
  showMissMinutes: boolean;
  viewMode: 'grid' | 'list' | 'cards';
}

export type MissMood = 'idle' | 'happy' | 'speaking' | 'focused' | 'alert';

export type MissTimeState = 'morning' | 'afternoon' | 'evening' | 'sleepy' | 'asleep';

export interface AppState {
  apps: LauncherApp[];
  cards: AppCard[];
  branches: TimelineBranch[];
  notes: QuickNote[];
  focusStats: FocusStats;
  settings: TerminalSettings;
}
