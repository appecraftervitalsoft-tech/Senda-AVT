import { useMemo, useState, type FormEvent } from 'react';
import { Bell, Check, Plus, RotateCcw, Trash2 } from 'lucide-react';
import { sortBranchesByTime } from '../data/defaults';
import type { BranchPriority, TimelineBranch } from '../types';

interface SacredTimelineCanvasProps {
  branches: TimelineBranch[];
  onToggleBranch: (id: string) => void;
  onAddBranch: (branch: Omit<TimelineBranch, 'id' | 'completed' | 'position' | 'offset'>) => void;
  onDeleteBranch: (id: string) => void;
}

export function SacredTimelineCanvas({
  branches,
  onToggleBranch,
  onAddBranch,
  onDeleteBranch,
}: SacredTimelineCanvasProps) {
  const [selectedId, setSelectedId] = useState<string | null>(branches[1]?.id ?? branches[0]?.id ?? null);
  const [title, setTitle] = useState('');
  const [time, setTime] = useState('15:00');
  const [priority, setPriority] = useState<BranchPriority>('normal');
  const [notifyBefore15, setNotifyBefore15] = useState(false);

  const sortedBranches = useMemo(() => sortBranchesByTime(branches), [branches]);
  const selectedBranch = sortedBranches.find((b) => b.id === selectedId) ?? sortedBranches[0] ?? null;
  const completedCount = sortedBranches.filter((b) => b.completed).length;
  const pendingCount = sortedBranches.length - completedCount;

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    const cleanTitle = title.trim();
    if (!cleanTitle) return;
    onAddBranch({
      title: cleanTitle,
      time: time || '12:00',
      note: '',
      priority,
      notifyBefore15,
    });
    setTitle('');
    setPriority('normal');
    setNotifyBefore15(false);
  };

  return (
    <section aria-label="Divergencias Temporales" className="space-y-6">
      {/* Compact Header Metrics */}
      <div className="flex flex-wrap items-baseline justify-between gap-4 border-b border-[#DAAF72]/15 pb-3">
        <h1 className="font-display text-3xl font-semibold tracking-wide text-[#F5DFBC]">
          Divergencias Temporales
        </h1>
        <div className="flex items-center gap-5 font-mono text-xs sm:text-sm">
          <span className="text-[#F4A340]">{pendingCount} activas</span>
          <span className="text-[#BFA075]">{completedCount} listas</span>
        </div>
      </div>

      {/* TemPad Oscilloscope Monitor */}
      <div className="overflow-hidden rounded-sm border border-[#E88528]/35 bg-[#120C07]">
        <div className="avl-grid-lines relative px-3 py-4 sm:px-6 sm:py-6">
          <svg
            viewBox="0 0 960 250"
            className="h-auto w-full select-none"
            role="img"
            aria-label="Divergencias Temporales"
          >
            <defs>
              <filter id="amberGlow" x="-20%" y="-40%" width="140%" height="180%">
                <feGaussianBlur stdDeviation="4" result="blur" />
                <feMerge>
                  <feMergeNode in="blur" />
                  <feMergeNode in="SourceGraphic" />
                </feMerge>
              </filter>
              <linearGradient id="timelineCore" x1="0%" y1="0%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="#A9581A" stopOpacity="0.2" />
                <stop offset="15%" stopColor="#E88528" stopOpacity="0.95" />
                <stop offset="50%" stopColor="#FFD28A" stopOpacity="1" />
                <stop offset="85%" stopColor="#E88528" stopOpacity="0.95" />
                <stop offset="100%" stopColor="#A9581A" stopOpacity="0.2" />
              </linearGradient>
            </defs>

            <line x1="20" y1="54" x2="940" y2="54" stroke="#DAAF72" strokeOpacity="0.1" strokeDasharray="4 6" />
            <line x1="20" y1="196" x2="940" y2="196" stroke="#DAAF72" strokeOpacity="0.1" strokeDasharray="4 6" />

            {['06:00', '09:00', '12:00', '15:00', '18:00', '21:00'].map((label, idx) => {
              const x = 80 + idx * 160;
              return (
                <g key={label}>
                  <line x1={x} y1="214" x2={x} y2="222" stroke="#C9A25E" strokeOpacity="0.45" />
                  <text
                    x={x}
                    y="238"
                    textAnchor="middle"
                    fill="#A6875D"
                    fontSize="11"
                    fontFamily="IBM Plex Mono, monospace"
                  >
                    {label}
                  </text>
                </g>
              );
            })}

            <path
              d="M 10 125 C 180 112, 320 138, 480 125 C 640 112, 780 138, 950 125"
              fill="none"
              stroke="#C97423"
              strokeWidth="2"
              strokeOpacity="0.48"
              className="animate-timeline-flow"
            />

            <line
              x1="10"
              y1="125"
              x2="950"
              y2="125"
              stroke="url(#timelineCore)"
              strokeWidth="5"
              filter="url(#amberGlow)"
            />

            {sortedBranches.map((branch) => {
              const startX = (branch.position / 100) * 860 + 40;
              const endX = startX + 86;
              const branchY = branch.completed ? 125 : 125 - branch.offset * 68;
              const isSelected = selectedBranch?.id === branch.id;
              const strokeColor = branch.completed
                ? '#E8B872'
                : branch.priority === 'alta'
                ? '#D95335'
                : '#F4A340';

              return (
                <g
                  key={branch.id}
                  onClick={() => setSelectedId(branch.id)}
                  className="cursor-pointer"
                  role="button"
                  tabIndex={0}
                  aria-label={branch.title}
                >
                  {!branch.completed && (
                    <path
                      d={`M ${startX} 125 C ${startX + 30} 125, ${startX + 38} ${branchY}, ${endX} ${branchY}`}
                      fill="none"
                      stroke={strokeColor}
                      strokeWidth={isSelected ? '3.5' : '2.2'}
                      strokeOpacity={isSelected ? 1 : 0.8}
                      filter={isSelected ? 'url(#amberGlow)' : undefined}
                    />
                  )}

                  <circle
                    cx={branch.completed ? startX + 42 : startX}
                    cy={125}
                    r={isSelected ? 7.5 : 5}
                    fill={branch.completed ? '#F5DFBC' : strokeColor}
                    stroke="#120D08"
                    strokeWidth="2"
                  />

                  {!branch.completed && (
                    <>
                      <circle
                        cx={endX}
                        cy={branchY}
                        r={isSelected ? 8.5 : 6}
                        fill={strokeColor}
                        stroke="#120D08"
                        strokeWidth="2"
                      />
                      <text
                        x={endX + 12}
                        y={branchY + 4}
                        fill={isSelected ? '#FFF3DC' : '#D9B98A'}
                        fontSize="12"
                        fontFamily="IBM Plex Mono, monospace"
                      >
                        {branch.time}
                      </text>
                    </>
                  )}
                </g>
              );
            })}
          </svg>
        </div>

        {selectedBranch && (
          <div className="flex items-center justify-between gap-4 border-t border-[#DAAF72]/15 bg-[#1B140C]/95 px-4 py-3 sm:px-6">
            <div className="flex min-w-0 items-center gap-3">
              <span className="font-mono text-xs text-[#F4A340] shrink-0">
                {selectedBranch.time}
              </span>
              <span className="truncate font-display text-lg font-semibold text-[#F5DFBC]">
                {selectedBranch.title}
              </span>
            </div>

            <div className="flex items-center gap-2 shrink-0">
              <button
                type="button"
                onClick={() => onToggleBranch(selectedBranch.id)}
                className={`inline-flex items-center gap-1.5 rounded-sm px-3 py-1.5 text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                  selectedBranch.completed
                    ? 'border border-[#DAAF72]/30 text-[#F5DFBC] hover:bg-[#2A1F14]'
                    : 'bg-[#E88528] text-[#120D08] hover:bg-[#F4A340]'
                }`}
              >
                {selectedBranch.completed ? (
                  <>
                    <RotateCcw className="h-3.5 w-3.5" />
                    Reabrir
                  </>
                ) : (
                  <>
                    <Check className="h-3.5 w-3.5" />
                    Hecho
                  </>
                )}
              </button>
              <button
                type="button"
                onClick={() => onDeleteBranch(selectedBranch.id)}
                aria-label="Eliminar"
                className="flex h-8 w-8 items-center justify-center rounded-sm border border-[#DAAF72]/20 text-[#BFA075] hover:bg-[#D95335]/15 hover:text-[#FF9E88]"
              >
                <Trash2 className="h-3.5 w-3.5" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Quick Inline Add Bar */}
      <form
        onSubmit={handleSubmit}
        className="space-y-2"
      >
        <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Nueva tarea..."
            aria-label="Nueva tarea"
            className="h-10 flex-1 rounded-sm border border-[#DAAF72]/25 bg-[#18120B] px-3 text-sm text-[#F5DFBC] placeholder:text-[#8A704E] focus:border-[#E88528] focus:outline-none"
          />
          <div className="flex items-center gap-2">
            <input
              type="time"
              value={time}
              onChange={(e) => setTime(e.target.value)}
              aria-label="Hora"
              className="h-10 rounded-sm border border-[#DAAF72]/25 bg-[#18120B] px-2.5 font-mono text-xs text-[#F5DFBC] focus:border-[#E88528] focus:outline-none"
            />
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value as BranchPriority)}
              aria-label="Prioridad"
              className="h-10 rounded-sm border border-[#DAAF72]/25 bg-[#18120B] px-2.5 text-xs text-[#F5DFBC] focus:border-[#E88528] focus:outline-none"
            >
              <option value="normal">Normal</option>
              <option value="alta">Alta</option>
            </select>
            <button
              type="submit"
              className="inline-flex h-10 items-center gap-1 rounded-sm bg-[#E88528] px-4 text-xs font-semibold text-[#120D08] hover:bg-[#F4A340] whitespace-nowrap shrink-0"
            >
              <Plus className="h-4 w-4" />
              Añadir
            </button>
          </div>
        </div>
        <label className="inline-flex cursor-pointer items-center gap-2 px-1 text-xs text-[#BFA075] hover:text-[#F5DFBC]">
          <input
            type="checkbox"
            checked={notifyBefore15}
            onChange={(e) => setNotifyBefore15(e.target.checked)}
            className="h-4 w-4 accent-[#E88528]"
          />
          <Bell className="h-3.5 w-3.5 text-[#F4A340]" aria-hidden="true" />
          Notificar 15 min antes
        </label>
      </form>

      {/* Clean Task Rows */}
      <div className="divide-y divide-[#DAAF72]/12 rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92">
        {sortedBranches.map((branch) => {
          const isSelected = selectedBranch?.id === branch.id;
          return (
            <div
              key={branch.id}
              className={`flex items-center justify-between gap-3 px-4 py-3 transition-colors ${
                isSelected ? 'bg-[#241A10]' : 'hover:bg-[#1E160E]'
              }`}
            >
              <button
                type="button"
                onClick={() => setSelectedId(branch.id)}
                className="flex min-w-0 flex-1 items-center gap-3 text-left"
              >
                <span
                  className={`font-mono text-xs shrink-0 ${
                    branch.completed
                      ? 'text-[#8E7350]'
                      : branch.priority === 'alta'
                      ? 'text-[#FF9E88]'
                      : 'text-[#F4A340]'
                  }`}
                >
                  {branch.time}
                </span>
                {branch.notifyBefore15 && !branch.completed && (
                  <Bell className="h-3 w-3 shrink-0 text-[#C9A25E]" aria-label="Aviso 15 min antes" />
                )}
                <span
                  className={`truncate text-sm ${
                    branch.completed ? 'text-[#9B805E] line-through' : 'text-[#F5DFBC]'
                  }`}
                >
                  {branch.title}
                </span>
              </button>

              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  onClick={() => onToggleBranch(branch.id)}
                  aria-label="Cambiar estado"
                  className="flex h-8 w-8 items-center justify-center rounded-sm"
                >
                  <span
                    className={`flex h-5 w-5 items-center justify-center rounded-[4px] border transition-colors ${
                      branch.completed
                        ? 'border-[#E88528] bg-[#E88528] text-[#120D08]'
                        : branch.priority === 'alta'
                        ? 'border-[#D95335] hover:bg-[#D95335]/15'
                        : 'border-[#C9A25E]/80 hover:border-[#F4A340] hover:bg-[#E88528]/15'
                    }`}
                  >
                    {branch.completed && <Check className="h-3.5 w-3.5" />}
                  </span>
                </button>
                <button
                  type="button"
                  onClick={() => onDeleteBranch(branch.id)}
                  aria-label="Eliminar"
                  className="flex h-8 w-8 items-center justify-center rounded-sm text-[#8C7250] hover:bg-[#D95335]/15 hover:text-[#FF9E88]"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}
