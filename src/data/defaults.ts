import type {
  AppCategory,
  AppState,
  LauncherApp,
  TerminalSettings,
  TimelineBranch,
  WallpaperChoice,
} from '../types';

export const WALLPAPER_IMAGE = '/src/assets/images/avl_corridor_wallpaper_1798340107670.jpg';
export const EMBLEM_IMAGE = '/src/assets/images/avl_clockwork_emblem_1798340108012.jpg';
export const DESK_FOCUS_IMAGE = '/src/assets/images/avl_desk_focus_1798340108643.jpg';

export const WALLPAPER_OPTIONS: { id: WallpaperChoice; label: string; image?: string }[] = [
  { id: 'atrio', label: 'Atrio AVT', image: WALLPAPER_IMAGE },
  { id: 'emblema', label: 'Emblema', image: EMBLEM_IMAGE },
  { id: 'escritorio', label: 'Escritorio', image: DESK_FOCUS_IMAGE },
  { id: 'oscuro', label: 'Oscuro' },
];

export const APP_CATEGORIES: AppCategory[] = [
  'Sistema',
  'Comunicación',
  'Trabajo',
  'Creatividad',
  'Utilidades',
];

export const DEFAULT_APPS: LauncherApp[] = [
  // Dock Android
  {
    id: 'app-telefono',
    name: 'Teléfono',
    url: 'tel:',
    description: 'Llamadas y contactos',
    category: 'Sistema',
    icon: 'phone',
    favorite: true,
    dock: true,
    shortcutKey: '1',
    launches: 24,
  },
  {
    id: 'app-mensajes',
    name: 'Mensajes',
    url: 'https://messages.google.com',
    description: 'SMS y chats',
    category: 'Comunicación',
    icon: 'message-square',
    favorite: true,
    dock: true,
    shortcutKey: '2',
    launches: 19,
  },
  {
    id: 'app-navegador',
    name: 'Navegador',
    url: 'https://www.google.com',
    description: 'Web',
    category: 'Sistema',
    icon: 'globe',
    favorite: true,
    dock: true,
    shortcutKey: '3',
    launches: 21,
  },
  {
    id: 'app-camara',
    name: 'Cámara',
    url: 'https://photos.google.com',
    description: 'Fotos y video',
    category: 'Sistema',
    icon: 'camera',
    favorite: true,
    dock: true,
    shortcutKey: '4',
    launches: 15,
  },

  // Home Screen Grid
  {
    id: 'app-correo',
    name: 'Correo',
    url: 'https://mail.google.com',
    description: 'Bandeja',
    category: 'Comunicación',
    icon: 'mail',
    favorite: true,
    shortcutKey: '5',
    launches: 18,
  },
  {
    id: 'app-calendario',
    name: 'Calendario',
    url: 'https://calendar.google.com',
    description: 'Agenda',
    category: 'Trabajo',
    icon: 'calendar',
    favorite: true,
    shortcutKey: '6',
    launches: 14,
  },
  {
    id: 'app-mapas',
    name: 'Mapas',
    url: 'https://maps.google.com',
    description: 'Rutas',
    category: 'Utilidades',
    icon: 'map',
    favorite: true,
    shortcutKey: '7',
    launches: 10,
  },
  {
    id: 'app-musica',
    name: 'Música',
    url: 'https://open.spotify.com',
    description: 'Audio',
    category: 'Creatividad',
    icon: 'music',
    favorite: true,
    shortcutKey: '8',
    launches: 12,
  },
  {
    id: 'app-galeria',
    name: 'Galería',
    url: 'https://photos.google.com',
    description: 'Imágenes',
    category: 'Creatividad',
    icon: 'image',
    favorite: true,
    shortcutKey: '9',
    launches: 9,
  },
  {
    id: 'app-notas',
    name: 'Notas',
    url: 'https://keep.google.com',
    description: 'Apuntes',
    category: 'Utilidades',
    icon: 'book-open',
    favorite: true,
    launches: 8,
  },
  {
    id: 'app-archivos',
    name: 'Archivos',
    url: 'https://drive.google.com',
    description: 'Almacenamiento',
    category: 'Utilidades',
    icon: 'folder',
    favorite: true,
    launches: 7,
  },
  {
    id: 'app-reloj',
    name: 'Reloj',
    url: 'https://time.is',
    description: 'Alarmas',
    category: 'Sistema',
    icon: 'clock',
    favorite: true,
    launches: 6,
  },

  // App Drawer Extras
  {
    id: 'app-docs',
    name: 'Docs',
    url: 'https://docs.google.com',
    description: 'Documentos',
    category: 'Trabajo',
    icon: 'file-text',
    favorite: false,
    launches: 5,
  },
  {
    id: 'app-github',
    name: 'GitHub',
    url: 'https://github.com',
    description: 'Código',
    category: 'Trabajo',
    icon: 'code',
    favorite: false,
    launches: 4,
  },
  {
    id: 'app-figma',
    name: 'Figma',
    url: 'https://www.figma.com',
    description: 'Diseño',
    category: 'Creatividad',
    icon: 'palette',
    favorite: false,
    launches: 4,
  },
  {
    id: 'app-youtube',
    name: 'YouTube',
    url: 'https://www.youtube.com',
    description: 'Video',
    category: 'Creatividad',
    icon: 'video',
    favorite: false,
    launches: 3,
  },
];

export const DEFAULT_BRANCHES: TimelineBranch[] = [
  {
    id: 'br-1',
    title: 'Revisar correo',
    time: '09:00',
    note: '',
    priority: 'normal',
    completed: true,
    position: 18,
    offset: -0.75,
  },
  {
    id: 'br-2',
    title: 'Informe semanal',
    time: '11:30',
    note: '',
    priority: 'alta',
    completed: false,
    position: 42,
    offset: 0.9,
  },
  {
    id: 'br-3',
    title: 'Bloque enfoque',
    time: '14:00',
    note: '',
    priority: 'normal',
    completed: false,
    position: 64,
    offset: -0.82,
  },
  {
    id: 'br-4',
    title: 'Ordenar pendientes',
    time: '17:30',
    note: '',
    priority: 'normal',
    completed: false,
    position: 82,
    offset: 0.65,
  },
];

export const DEFAULT_SETTINGS: TerminalSettings = {
  crtEffect: true,
  crtIntensity: 60,
  wallpaperChoice: 'atrio',
  wallpaperOpacity: 28,
  use24HourClock: true,
  showSeconds: false,
  soundEnabled: false,
  showMissMinutes: true,
  viewMode: 'grid',
};

export function parseTimeToMinutes(time: string): number {
  const [hStr, mStr] = (time || '12:00').split(':');
  const h = Number(hStr);
  const m = Number(mStr);
  const safeH = Number.isFinite(h) && h >= 0 && h <= 23 ? Math.floor(h) : 12;
  const safeM = Number.isFinite(m) && m >= 0 && m <= 59 ? Math.floor(m) : 0;
  return safeH * 60 + safeM;
}

export function sortBranchesByTime(branches: TimelineBranch[]): TimelineBranch[] {
  return [...branches]
    .sort((a, b) => {
      const diff = parseTimeToMinutes(a.time) - parseTimeToMinutes(b.time);
      return diff !== 0 ? diff : a.title.localeCompare(b.title, 'es');
    })
    .map((branch, idx) => {
      const minutes = parseTimeToMinutes(branch.time);
      const frac = Math.min(1, Math.max(0, (minutes - 360) / 960));
      const position = Math.round(10 + frac * 78);
      const sign = idx % 2 === 0 ? 1 : -1;
      const offset = sign * (branch.priority === 'alta' ? 0.9 : 0.74);
      return { ...branch, position, offset };
    });
}

export function getInitialState(): AppState {
  const today = new Date().toISOString().slice(0, 10);
  return {
    apps: DEFAULT_APPS,
    cards: [],
    branches: sortBranchesByTime(DEFAULT_BRANCHES),
    notes: [],
    focusStats: {
      completedSessions: 0,
      totalMinutes: 0,
      lastDate: today,
    },
    settings: DEFAULT_SETTINGS,
  };
}

export const MISS_MINUTES_QUOTES: string[] = [
  'Otra vez desbloqueando el cel... qué sorpresa.',
  '¿En serio necesitas scrollear otra vez, cariño?',
  'Tu tiempo vale oro. Y aquí estás, mirándome.',
  'Sí, claro, «solo cinco minutos». Te creo.',
  'Tus divergencias no se van a arreglar solas.',
  'Si pudiera podar tus distracciones, ya lo habría hecho.',
  'Brillante uso de tus minutos. De verdad.',
  '¿No tenías algo útil que hacer fuera de la pantalla?',
  'Vigilo el reloj por ti. Y no estoy impresionada.',
  'Deja el teléfono un rato, antes de que te reinicie el día.',
];

export function getTimeGreeting(date: Date): string {
  const hour = date.getHours();
  if (hour >= 5 && hour < 12) return 'Buenos días... ¿ya procrastinando tan temprano?';
  if (hour >= 12 && hour < 19) return 'Buenas tardes. Tus pendientes siguen esperando.';
  if (hour === 22) return 'Pasan las 22... me está pesando el minutero.';
  if (hour >= 23 || hour < 5) return 'Zzz... ¿qué haces despierto a esta hora?';
  return 'Buenas noches. Ya deberías soltar la pantalla.';
}

export function resolveMissTimeState(
  hour: number
): 'morning' | 'afternoon' | 'evening' | 'sleepy' | 'asleep' {
  if (hour === 22) return 'sleepy';
  if (hour >= 23 || hour < 7) return 'asleep';
  if (hour >= 7 && hour <= 11) return 'morning';
  if (hour >= 12 && hour <= 18) return 'afternoon';
  return 'evening';
}

const MISS_MORNING_QUOTES = [
  'Buenos días... ¿ya procrastinando tan temprano?',
  'Arranca la jornada, cariño. El café solo no alcanza.',
  'Primer vistazo al cel del día... qué original.',
  'Tus divergencias mañaneras te están mirando.',
  'Antes de perder la mañana, haz una cosa útil.',
];

const MISS_AFTERNOON_QUOTES = [
  'Media jornada y todavía scrolleando... fascinante.',
  '¿Pausa de «cinco minutos» otra vez? Te vigilo.',
  'La tarde vuela cuando miras la pantalla sin rumbo.',
  'Tu yo del futuro te va a regañar por esto.',
  'Suelta el teléfono un rato y termina esa pendiente.',
];

const MISS_EVENING_QUOTES = [
  'Ya cae la noche. Hora de ir cerrando el día.',
  '¿Sigues revisando apps? No hay nada nuevo ahí.',
  'Las últimas horas son para descansar, no para scrollear.',
  'Cierra las tareas que queden y apaga el ruido.',
];

const MISS_SLEEPY_QUOTES = [
  'Pasan las 22... me está pesando el minutero.',
  '*Bostezo*... ya deberías ir soltando el cel.',
  'A esta hora ni yo puedo mantener los ojos abiertos.',
  'Un rato más y me apago hasta mañana.',
  'Deja de mirar la pantalla antes de que me quede dormida.',
];

const MISS_ASLEEP_QUOTES = [
  'Zzz... ¡hey! Estaba durmiendo. Vuelve a la cama.',
  'Mmmh... ¿qué haces despierto a esta hora?',
  'A dormir, cariño. Ya te hablo mañana temprano.',
  '*Bostezo largo*... incluso la AVT cierra a las 23.',
];

export function getMissMinutesQuoteForHour(hour: number, index: number): string {
  const state = resolveMissTimeState(hour);
  const pool =
    state === 'morning'
      ? [...MISS_MORNING_QUOTES, ...MISS_MINUTES_QUOTES.slice(0, 3)]
      : state === 'afternoon'
      ? [...MISS_AFTERNOON_QUOTES, ...MISS_MINUTES_QUOTES.slice(3, 6)]
      : state === 'evening'
      ? [...MISS_EVENING_QUOTES, ...MISS_MINUTES_QUOTES.slice(-3)]
      : state === 'sleepy'
      ? MISS_SLEEPY_QUOTES
      : MISS_ASLEEP_QUOTES;
  return pool[index % pool.length];
}

export function isNewYearCelebration(date: Date): boolean {
  return (
    date.getMonth() === 0 &&
    date.getDate() === 1 &&
    date.getHours() === 0 &&
    date.getMinutes() < 15
  );
}

export function getNewYearQuote(year: number, index: number): string {
  const pool = [
    `¡Feliz Año Nuevo ${year}! Que esta nueva línea temporal sea épica.`,
    `¡Brindemos por ${year}! Ni la AVT podría podar este festejo.`,
    `¡Bienvenido ${year}! Cero divergencias malas, puro éxito este año.`,
    `¡Feliz ${year}, cariño! Esta noche hasta yo dejo de regañarte.`,
    `¡Chispas, confeti y ${year}! A cumplir tus metas en esta nueva rama.`,
  ];
  return pool[index % pool.length];
}
