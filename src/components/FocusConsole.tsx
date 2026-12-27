import { useState, type FormEvent } from 'react';
import { Pause, Play, Plus, RotateCcw, Trash2 } from 'lucide-react';
import { DESK_FOCUS_IMAGE } from '../data/defaults';
import type { FocusStats, QuickNote } from '../types';

export interface FocusPreset {
  id: string;
  label: string;
  minutes: number;
}

export const FOCUS_PRESETS: FocusPreset[] = [
  { id: 'focus-25', label: '25m', minutes: 25 },
  { id: 'focus-50', label: '50m', minutes: 50 },
  { id: 'break-5', label: '5m', minutes: 5 },
  { id: 'break-15', label: '15m', minutes: 15 },
];

interface FocusConsoleProps {
  selectedPresetId: string;
  secondsLeft: number;
  totalSeconds: number;
  isRunning: boolean;
  focusStats: FocusStats;
  notes: QuickNote[];
  onSelectPreset: (preset: FocusPreset) => void;
  onToggleRun: () => void;
  onReset: () => void;
  onAddNote: (text: string) => void;
  onDeleteNote: (id: string) => void;
}

function formatCountdown(seconds: number): string {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export function FocusConsole({
  selectedPresetId,
  secondsLeft,
  totalSeconds,
  isRunning,
  focusStats,
  notes,
  onSelectPreset,
  onToggleRun,
  onReset,
  onAddNote,
  onDeleteNote,
}: FocusConsoleProps) {
  const [noteInput, setNoteInput] = useState('');

  const progress = totalSeconds > 0 ? 1 - secondsLeft / totalSeconds : 0;
  const radius = 104;
  const circumference = 2 * Math.PI * radius;
  const dashOffset = circumference * (1 - Math.min(Math.max(progress, 0), 1));

  const handleNoteSubmit = (event: FormEvent) => {
    event.preventDefault();
    const clean = noteInput.trim();
    if (!clean) return;
    onAddNote(clean);
    setNoteInput('');
  };

  return (
    <section aria-label="Enfoque" className="space-y-6">
      <div className="flex items-baseline justify-between gap-4 border-b border-[#DAAF72]/15 pb-3">
        <h1 className="font-display text-3xl font-semibold tracking-wide text-[#F5DFBC]">
          Enfoque
        </h1>
        <div className="flex items-center gap-5 font-mono text-xs sm:text-sm">
          <span className="text-[#F4A340]">{focusStats.completedSessions} sesiones</span>
          <span className="text-[#BFA075]">{focusStats.totalMinutes} min</span>
        </div>
      </div>

      <div className="grid grid-cols-1 items-stretch gap-5 lg:grid-cols-12">
        <div className="relative overflow-hidden rounded-sm border border-[#E88528]/35 bg-[#18120B] lg:col-span-7">
          <img
            src={DESK_FOCUS_IMAGE}
            alt="Cronómetro de latón AVT"
            referrerPolicy="no-referrer"
            className="h-full w-full object-cover opacity-28 lg:absolute lg:inset-0"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#120D08]/95 via-[#16100A]/80 to-[#16100A]/75"
          />

          <div className="relative z-10 flex h-full flex-col items-center justify-between gap-5 p-6">
            <div className="flex items-center gap-1 rounded-sm border border-[#DAAF72]/20 bg-[#120D08]/80 p-1">
              {FOCUS_PRESETS.map((preset) => {
                const active = preset.id === selectedPresetId;
                return (
                  <button
                    key={preset.id}
                    type="button"
                    onClick={() => onSelectPreset(preset)}
                    className={`rounded-sm px-3.5 py-1.5 font-mono text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                      active
                        ? 'bg-[#E88528] text-[#120D08] font-semibold'
                        : 'text-[#C9A25E] hover:text-[#F5DFBC]'
                    }`}
                  >
                    {preset.label}
                  </button>
                );
              })}
            </div>

            <div className="relative flex h-60 w-60 items-center justify-center">
              <svg viewBox="0 0 250 250" className="h-full w-full -rotate-90" aria-hidden="true">
                <circle
                  cx="125"
                  cy="125"
                  r={radius}
                  fill="none"
                  stroke="#DAAF72"
                  strokeOpacity="0.16"
                  strokeWidth="7"
                />
                <circle
                  cx="125"
                  cy="125"
                  r={radius}
                  fill="none"
                  stroke="#E88528"
                  strokeWidth="7"
                  strokeLinecap="round"
                  strokeDasharray={circumference}
                  strokeDashoffset={dashOffset}
                  style={{ transition: 'stroke-dashoffset 400ms linear' }}
                />
              </svg>

              <span className="absolute font-mono text-5xl font-medium tracking-tight text-[#F5DFBC] amber-phosphor">
                {formatCountdown(secondsLeft)}
              </span>
            </div>

            <div className="flex items-center gap-3">
              <button
                type="button"
                onClick={onToggleRun}
                className="inline-flex min-w-[124px] items-center justify-center gap-2 rounded-sm bg-[#E88528] px-5 py-2.5 text-sm font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340]"
              >
                {isRunning ? (
                  <>
                    <Pause className="h-4 w-4" />
                    Pausar
                  </>
                ) : (
                  <>
                    <Play className="h-4 w-4" />
                    Iniciar
                  </>
                )}
              </button>
              <button
                type="button"
                onClick={onReset}
                aria-label="Reiniciar"
                className="inline-flex h-10 w-10 items-center justify-center rounded-sm border border-[#DAAF72]/25 bg-[#120D08]/75 text-[#F5DFBC] hover:bg-[#2A1F14]"
              >
                <RotateCcw className="h-4 w-4" />
              </button>
            </div>
          </div>
        </div>

        {/* Notes */}
        <div className="flex flex-col rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92 p-5 lg:col-span-5">
          <div className="mb-3 flex items-center justify-between border-b border-[#DAAF72]/12 pb-2.5">
            <h2 className="font-display text-xl font-semibold tracking-wide text-[#F5DFBC]">
              Notas
            </h2>
            <span className="font-mono text-xs text-[#9E825E]">{notes.length}</span>
          </div>

          <form onSubmit={handleNoteSubmit} className="mb-3 flex gap-2">
            <input
              type="text"
              value={noteInput}
              onChange={(e) => setNoteInput(e.target.value)}
              placeholder="Añadir nota..."
              aria-label="Añadir nota"
              className="flex-1 rounded-sm border border-[#DAAF72]/25 bg-[#120D08] px-3 py-2 text-sm text-[#F5DFBC] placeholder:text-[#8A704E] focus:border-[#E88528] focus:outline-none"
            />
            <button
              type="submit"
              aria-label="Guardar nota"
              className="inline-flex items-center justify-center rounded-sm bg-[#E88528] px-3 text-[#120D08] hover:bg-[#F4A340]"
            >
              <Plus className="h-4 w-4" />
            </button>
          </form>

          <ul className="max-h-[280px] divide-y divide-[#DAAF72]/10 overflow-y-auto">
            {notes.map((note) => (
              <li key={note.id} className="flex items-start justify-between gap-2 py-2.5">
                <p className="text-sm text-[#F5DFBC]">{note.text}</p>
                <button
                  type="button"
                  onClick={() => onDeleteNote(note.id)}
                  aria-label="Eliminar nota"
                  className="flex h-7 w-7 shrink-0 items-center justify-center rounded-sm text-[#8C7250] hover:bg-[#D95335]/15 hover:text-[#FF9E88]"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                </button>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}
