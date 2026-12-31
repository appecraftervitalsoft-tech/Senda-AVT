import { useMemo, useRef, useState } from 'react';
import {
  ArrowUpRight,
  Check,
  Layers,
  LayoutGrid,
  List,
  Pencil,
  Plus,
  Search,
  Star,
  Trash2,
} from 'lucide-react';
import { APP_CATEGORIES } from '../data/defaults';
import type { AppCard, AppCategory, LauncherApp } from '../types';
import { AppIcon } from './AppIcon';

type FilterOption = 'Todas' | 'Favoritas' | AppCategory;

interface LauncherGridProps {
  apps: LauncherApp[];
  cards: AppCard[];
  viewMode: 'grid' | 'list' | 'cards';
  searchQuery: string;
  onSearchChange: (q: string) => void;
  onViewModeChange: (mode: 'grid' | 'list' | 'cards') => void;
  onLaunch: (app: LauncherApp) => void;
  onToggleFavorite: (id: string) => void;
  onEdit: (app: LauncherApp) => void;
  onDelete: (id: string) => void;
  onAddNew: () => void;
  onUpdateCards: (cards: AppCard[]) => void;
  onOpenOptions?: (app: LauncherApp) => void;
}

const FILTER_OPTIONS: FilterOption[] = ['Todas', 'Favoritas', ...APP_CATEGORIES];

export function LauncherGrid({
  apps,
  cards,
  viewMode,
  searchQuery,
  onSearchChange,
  onViewModeChange,
  onLaunch,
  onToggleFavorite,
  onEdit,
  onDelete,
  onAddNew,
  onUpdateCards,
  onOpenOptions,
}: LauncherGridProps) {
  const [activeFilter, setActiveFilter] = useState<FilterOption>('Todas');
  const [editingMode, setEditingMode] = useState(false);
  const [editingCardId, setEditingCardId] = useState<string | null>(null);
  const [cardTitleDraft, setCardTitleDraft] = useState('');
  const [cardAppIdsDraft, setCardAppIdsDraft] = useState<string[]>([]);
  const [cardPickerQuery, setCardPickerQuery] = useState('');
  const longPressTimerRef = useRef<number | null>(null);
  const longPressTriggeredRef = useRef(false);

  const clearLongPress = () => {
    if (longPressTimerRef.current) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const getPressHandlers = (app: LauncherApp) => ({
    onContextMenu: (e: React.MouseEvent) => {
      if (!onOpenOptions) return;
      e.preventDefault();
      onOpenOptions(app);
    },
    onPointerDown: () => {
      if (!onOpenOptions) return;
      longPressTriggeredRef.current = false;
      clearLongPress();
      longPressTimerRef.current = window.setTimeout(() => {
        longPressTriggeredRef.current = true;
        onOpenOptions(app);
      }, 500);
    },
    onPointerUp: clearLongPress,
    onPointerLeave: clearLongPress,
    onPointerCancel: clearLongPress,
  });

  const filteredApps = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return apps
      .filter((app) => {
        if (activeFilter === 'Favoritas' && !app.favorite) return false;
        if (
          activeFilter !== 'Todas' &&
          activeFilter !== 'Favoritas' &&
          app.category !== activeFilter
        ) {
          return false;
        }
        if (!query) return true;
        return (
          app.name.toLowerCase().includes(query) ||
          app.category.toLowerCase().includes(query)
        );
      })
      .sort((a, b) => a.name.localeCompare(b.name, 'es'));
  }, [apps, activeFilter, searchQuery]);

  const filteredCards = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return cards
      .map((card) => {
        const allCardApps = card.appIds
          .map((id) => apps.find((a) => a.id === id))
          .filter((a): a is LauncherApp => Boolean(a));
        if (!query) return { card, cardApps: allCardApps };
        const titleMatches = card.title.toLowerCase().includes(query);
        const matchingApps = allCardApps.filter(
          (a) =>
            a.name.toLowerCase().includes(query) ||
            a.category.toLowerCase().includes(query)
        );
        if (titleMatches) return { card, cardApps: allCardApps };
        if (matchingApps.length > 0) return { card, cardApps: matchingApps };
        return null;
      })
      .filter((entry): entry is { card: AppCard; cardApps: LauncherApp[] } => entry !== null);
  }, [cards, apps, searchQuery]);

  return (
    <section aria-label="Cajón de aplicaciones" className="space-y-5">
      {/* Toolbar */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="relative flex-1 sm:max-w-sm">
          <Search
            className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#C9A25E]"
            aria-hidden="true"
          />
          <input
            type="search"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder={viewMode === 'cards' ? 'Buscar tarjetas o apps...' : 'Buscar apps...'}
            aria-label="Buscar apps"
            className="h-10 w-full rounded-sm border border-[#DAAF72]/25 bg-[#18120B]/95 pl-9 pr-3 text-sm text-[#F5DFBC] placeholder:text-[#8E7350] focus:border-[#E88528] focus:outline-none"
          />
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setEditingMode((v) => !v)}
            className={`h-10 rounded-sm border px-3 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
              editingMode
                ? 'border-[#E88528] bg-[#E88528]/20 text-[#F4A340]'
                : 'border-[#DAAF72]/20 bg-[#18120B] text-[#C9A25E] hover:text-[#F5DFBC]'
            }`}
          >
            {editingMode ? 'Listo' : 'Organizar'}
          </button>

          <div className="flex items-center rounded-sm border border-[#DAAF72]/20 bg-[#18120B] p-0.5">
            <button
              type="button"
              onClick={() => onViewModeChange('grid')}
              aria-label="Cuadrícula"
              className={`flex h-9 w-9 items-center justify-center rounded-sm transition-colors ${
                viewMode === 'grid'
                  ? 'bg-[#E88528] text-[#120D08]'
                  : 'text-[#BFA075] hover:text-[#F5DFBC]'
              }`}
            >
              <LayoutGrid className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => onViewModeChange('list')}
              aria-label="Lista"
              className={`flex h-9 w-9 items-center justify-center rounded-sm transition-colors ${
                viewMode === 'list'
                  ? 'bg-[#E88528] text-[#120D08]'
                  : 'text-[#BFA075] hover:text-[#F5DFBC]'
              }`}
            >
              <List className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => onViewModeChange('cards')}
              aria-label="Tarjetas"
              title="Tarjetas"
              className={`flex h-9 items-center gap-1 rounded-sm px-2 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                viewMode === 'cards'
                  ? 'bg-[#E88528] text-[#120D08]'
                  : 'text-[#BFA075] hover:text-[#F5DFBC]'
              }`}
            >
              <Layers className="h-3.5 w-3.5" />
              <span>Tarjetas</span>
            </button>
          </div>

          {viewMode === 'cards' ? (
            <button
              type="button"
              onClick={() => {
                setEditingCardId('new');
                setCardTitleDraft('');
                setCardAppIdsDraft([]);
                setCardPickerQuery('');
              }}
              aria-label="Nueva tarjeta"
              className="inline-flex h-10 items-center gap-1.5 rounded-sm bg-[#E88528] px-3.5 text-xs font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340] whitespace-nowrap shrink-0"
            >
              <Plus className="h-4 w-4" />
              Tarjeta
            </button>
          ) : (
            <button
              type="button"
              onClick={onAddNew}
              aria-label="Nueva app"
              className="inline-flex h-10 items-center gap-1.5 rounded-sm bg-[#E88528] px-3.5 text-xs font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340] whitespace-nowrap shrink-0"
            >
              <Plus className="h-4 w-4" />
              Nueva
            </button>
          )}
        </div>
      </div>

      {viewMode !== 'cards' && (
        <div
          role="tablist"
          className="flex gap-1 overflow-x-auto border-b border-[#DAAF72]/15 pb-2"
        >
          {FILTER_OPTIONS.map((filter) => {
            const active = activeFilter === filter;
            return (
              <button
                key={filter}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setActiveFilter(filter)}
                className={`rounded-sm px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  active
                    ? 'bg-[#2A1F14] text-[#F4A340] border-b-2 border-[#E88528]'
                    : 'text-[#BFA075] hover:bg-[#1E160E] hover:text-[#F5DFBC]'
                }`}
              >
                {filter}
              </button>
            );
          })}
        </div>
      )}

      {/* App Drawer Content */}
      {viewMode === 'cards' ? (
        editingCardId !== null ? (
          <div className="space-y-4 rounded-md border border-[#E88528]/30 bg-[#18120B]/92 p-4">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-lg font-semibold text-[#F4A340]">
                {editingCardId === 'new' ? 'Nueva tarjeta' : 'Editar tarjeta'}
              </h2>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    setEditingCardId(null);
                    setCardPickerQuery('');
                  }}
                  className="rounded-sm border border-[#DAAF72]/25 px-3 py-1.5 text-xs text-[#BFA075] hover:text-[#F5DFBC]"
                >
                  Cancelar
                </button>
                <button
                  type="button"
                  onClick={() => {
                    const cleanTitle = cardTitleDraft.trim() || `Tarjeta ${cards.length + 1}`;
                    const nextCards =
                      editingCardId === 'new'
                        ? [
                            ...cards,
                            {
                              id: `card-${Date.now()}`,
                              title: cleanTitle,
                              appIds: cardAppIdsDraft,
                            },
                          ]
                        : cards.map((c) =>
                            c.id === editingCardId
                              ? { ...c, title: cleanTitle, appIds: cardAppIdsDraft }
                              : c
                          );
                    onUpdateCards(nextCards);
                    setEditingCardId(null);
                    setCardPickerQuery('');
                  }}
                  className="rounded-sm bg-[#E88528] px-3.5 py-1.5 text-xs font-semibold text-[#120D08] hover:bg-[#F4A340]"
                >
                  Guardar
                </button>
              </div>
            </div>

            <input
              type="text"
              value={cardTitleDraft}
              onChange={(e) => setCardTitleDraft(e.target.value)}
              placeholder="Nombre (ej. Trabajo, Banco, Viajes)"
              className="h-10 w-full rounded-sm border border-[#E88528]/35 bg-[#120D08] px-3 text-sm text-[#F5DFBC] placeholder:text-[#8E7350] focus:border-[#E88528] focus:outline-none"
            />

            {editingCardId === 'new' ? (
              <div className="flex flex-wrap gap-1.5">
                {['Trabajo', 'Finanzas', 'Día a día', 'Viajes'].map((preset) => (
                  <button
                    key={preset}
                    type="button"
                    onClick={() => setCardTitleDraft(preset)}
                    className={`rounded-sm border px-2.5 py-1 text-xs ${
                      cardTitleDraft === preset
                        ? 'border-[#E88528] bg-[#2A1F14] text-[#F4A340]'
                        : 'border-[#DAAF72]/20 text-[#BFA075]'
                    }`}
                  >
                    {preset}
                  </button>
                ))}
              </div>
            ) : (
              <div className="flex items-center justify-end">
                <button
                  type="button"
                  onClick={() => {
                    onUpdateCards(cards.filter((c) => c.id !== editingCardId));
                    setEditingCardId(null);
                    setCardPickerQuery('');
                  }}
                  className="inline-flex items-center gap-1 rounded-sm px-2 py-1 text-xs text-[#FF9E88] hover:bg-[#D95335]/15"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                  Eliminar
                </button>
              </div>
            )}

            <input
              type="search"
              value={cardPickerQuery}
              onChange={(e) => setCardPickerQuery(e.target.value)}
              placeholder="Buscar app para añadir..."
              className="h-9 w-full rounded-sm border border-[#DAAF72]/20 bg-[#120D08] px-3 text-xs text-[#F5DFBC] placeholder:text-[#8E7350] focus:border-[#E88528] focus:outline-none"
            />

            <div className="max-h-72 divide-y divide-[#DAAF72]/10 overflow-y-auto rounded-sm border border-[#DAAF72]/15">
              {apps
                .filter((a) => {
                  const q = cardPickerQuery.trim().toLowerCase();
                  return !q || a.name.toLowerCase().includes(q) || a.category.toLowerCase().includes(q);
                })
                .sort((a, b) => {
                  const sa = cardAppIdsDraft.includes(a.id) ? 1 : 0;
                  const sb = cardAppIdsDraft.includes(b.id) ? 1 : 0;
                  return sb - sa || a.name.localeCompare(b.name, 'es');
                })
                .map((app) => {
                  const selected = cardAppIdsDraft.includes(app.id);
                  return (
                    <button
                      key={app.id}
                      type="button"
                      onClick={() =>
                        setCardAppIdsDraft((prev) =>
                          selected ? prev.filter((id) => id !== app.id) : [...prev, app.id]
                        )
                      }
                      className={`flex w-full items-center justify-between gap-3 px-3 py-2 text-left transition-colors ${
                        selected ? 'bg-[#241A10]' : 'hover:bg-[#1E160E]'
                      }`}
                    >
                      <div className="flex min-w-0 items-center gap-2.5">
                        <span className="avt-icon-tile flex h-8 w-8 shrink-0 items-center justify-center rounded-[10px] border border-[#E88528]/30 text-[#F4A340]">
                          <AppIcon icon={app.icon} className="h-4 w-4" />
                        </span>
                        <span className="truncate text-sm text-[#F5DFBC]">{app.name}</span>
                      </div>
                      <span
                        className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-sm border ${
                          selected
                            ? 'border-[#E88528] bg-[#E88528] text-[#120D08]'
                            : 'border-[#DAAF72]/30'
                        }`}
                      >
                        {selected && <Check className="h-3.5 w-3.5" />}
                      </span>
                    </button>
                  );
                })}
            </div>
          </div>
        ) : cards.length === 0 ? (
          <div className="flex flex-col items-center justify-center gap-3 rounded-md border border-[#E88528]/25 bg-[#18120B]/80 px-6 py-12 text-center">
            <p className="font-display text-xl text-[#F5DFBC]">Sin tarjetas aún</p>
            <button
              type="button"
              onClick={() => {
                setEditingCardId('new');
                setCardTitleDraft('');
                setCardAppIdsDraft([]);
                setCardPickerQuery('');
              }}
              className="rounded-sm bg-[#E88528] px-4 py-2 text-xs font-semibold text-[#120D08] hover:bg-[#F4A340]"
            >
              Crear tarjeta
            </button>
          </div>
        ) : filteredCards.length === 0 ? (
          <div className="flex flex-col items-center justify-center gap-3 rounded-md border border-[#DAAF72]/15 bg-[#18120B]/70 px-6 py-12 text-center">
            <p className="font-display text-xl text-[#F5DFBC]">Sin resultados</p>
            <button
              type="button"
              onClick={() => onSearchChange('')}
              className="rounded-sm border border-[#DAAF72]/25 px-4 py-1.5 text-xs text-[#F5DFBC] hover:bg-[#2A1F14]"
            >
              Restablecer búsqueda
            </button>
          </div>
        ) : (
          <div className="space-y-4">
            {filteredCards.map(({ card, cardApps }) => {
              return (
                <div
                  key={card.id}
                  className="rounded-md border border-[#E88528]/28 bg-[#18120B]/88 p-4"
                >
                  <div className="mb-3 flex items-center justify-between gap-2 border-b border-[#DAAF72]/12 pb-2">
                    <div>
                      <h3 className="font-display text-lg font-semibold text-[#F4A340]">
                        {card.title}
                      </h3>
                      <p className="font-mono text-[11px] text-[#C9A25E]">
                        {cardApps.length} {cardApps.length === 1 ? 'app' : 'apps'}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => {
                        setEditingCardId(card.id);
                        setCardTitleDraft(card.title);
                        setCardAppIdsDraft(card.appIds);
                        setCardPickerQuery('');
                      }}
                      className="rounded-sm border border-[#DAAF72]/25 bg-[#2A1F14] px-2.5 py-1 text-xs text-[#F5DFBC] hover:border-[#E88528]"
                    >
                      Editar
                    </button>
                  </div>
                  {cardApps.length === 0 ? (
                    <p className="py-3 text-center text-xs text-[#A6875D]">Sin apps</p>
                  ) : (
                    <div className="grid grid-cols-4 gap-3 sm:grid-cols-6">
                      {cardApps.map((app) => (
                        <button
                          key={app.id}
                          type="button"
                          {...getPressHandlers(app)}
                          onClick={() => {
                            if (longPressTriggeredRef.current) {
                              longPressTriggeredRef.current = false;
                              return;
                            }
                            onLaunch(app);
                          }}
                          className="group flex flex-col items-center gap-1.5"
                        >
                          <span className="avt-icon-tile flex h-12 w-12 items-center justify-center rounded-[14px] border border-[#E88528]/30 text-[#F4A340] group-hover:border-[#F4A340]">
                            <AppIcon icon={app.icon} className="h-5 w-5" />
                          </span>
                          <span className="max-w-full truncate text-[11px] text-[#F5DFBC]">
                            {app.name}
                          </span>
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )
      ) : filteredApps.length === 0 ? (
        <div className="flex flex-col items-center justify-center rounded-sm border border-[#DAAF72]/15 bg-[#18120B]/70 px-6 py-12 text-center">
          <p className="font-display text-xl text-[#F5DFBC]">Sin resultados</p>
          <button
            type="button"
            onClick={() => {
              onSearchChange('');
              setActiveFilter('Todas');
            }}
            className="mt-4 rounded-sm border border-[#DAAF72]/25 px-4 py-1.5 text-xs text-[#F5DFBC] hover:bg-[#2A1F14]"
          >
            Restablecer filtro
          </button>
        </div>
      ) : viewMode === 'grid' ? (
        <div className="grid grid-cols-4 gap-x-3 gap-y-6 sm:grid-cols-5 md:grid-cols-6 lg:grid-cols-7">
          {filteredApps.map((app) => (
            <div key={app.id} className="group relative flex flex-col items-center">
              {editingMode && (
                <div className="absolute -top-2 right-1 z-20 flex items-center gap-1">
                  <button
                    type="button"
                    onClick={() => onEdit(app)}
                    aria-label={`Editar ${app.name}`}
                    className="flex h-6 w-6 items-center justify-center rounded-full border border-[#E88528]/60 bg-[#18120B] text-[#F4A340]"
                  >
                    <Pencil className="h-3 w-3" />
                  </button>
                  <button
                    type="button"
                    onClick={() => onDelete(app.id)}
                    aria-label={`Eliminar ${app.name}`}
                    className="flex h-6 w-6 items-center justify-center rounded-full border border-[#D95335]/70 bg-[#18120B] text-[#FF9E88]"
                  >
                    <Trash2 className="h-3 w-3" />
                  </button>
                </div>
              )}

              <button
                type="button"
                {...getPressHandlers(app)}
                onClick={() => {
                  if (longPressTriggeredRef.current) {
                    longPressTriggeredRef.current = false;
                    return;
                  }
                  if (editingMode) onEdit(app);
                  else onLaunch(app);
                }}
                className="flex w-full flex-col items-center gap-2 focus:outline-none"
              >
                <span className="avt-icon-tile relative flex h-14 w-14 items-center justify-center rounded-[16px] border border-[#E88528]/28 text-[#F4A340] transition-all duration-150 group-hover:border-[#F4A340]/75 group-hover:text-[#FFD592] sm:h-16 sm:w-16">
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
            </div>
          ))}
        </div>
      ) : (
        <div className="divide-y divide-[#DAAF72]/12 rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92">
          {filteredApps.map((app) => (
            <div
              key={app.id}
              className="flex items-center justify-between gap-3 px-4 py-2.5 transition-colors hover:bg-[#231910]"
            >
              <button
                type="button"
                {...getPressHandlers(app)}
                onClick={() => {
                  if (longPressTriggeredRef.current) {
                    longPressTriggeredRef.current = false;
                    return;
                  }
                  onLaunch(app);
                }}
                className="flex min-w-0 flex-1 items-center gap-3 text-left"
              >
                <span className="avt-icon-tile flex h-10 w-10 shrink-0 items-center justify-center rounded-[12px] border border-[#E88528]/28 text-[#F4A340]">
                  <AppIcon icon={app.icon} className="h-4.5 w-4.5" />
                </span>
                <div className="min-w-0">
                  <div className="truncate text-sm font-medium text-[#F5DFBC]">{app.name}</div>
                  <div className="text-xs text-[#9E825E]">
                    {app.category}
                    {app.shortcutKey ? ` · [${app.shortcutKey}]` : ''}
                  </div>
                </div>
              </button>

              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  onClick={() => onToggleFavorite(app.id)}
                  aria-label={`Favorito ${app.name}`}
                  className={`flex h-9 w-9 items-center justify-center rounded-sm ${
                    app.favorite ? 'text-[#F4A340]' : 'text-[#8C7250] hover:text-[#F5DFBC]'
                  }`}
                >
                  <Star className="h-4 w-4" fill={app.favorite ? 'currentColor' : 'none'} />
                </button>
                <button
                  type="button"
                  onClick={() => onEdit(app)}
                  aria-label={`Editar ${app.name}`}
                  className="flex h-9 w-9 items-center justify-center rounded-sm text-[#9C805B] hover:bg-[#2A1F14] hover:text-[#F5DFBC]"
                >
                  <Pencil className="h-3.5 w-3.5" />
                </button>
                <button
                  type="button"
                  onClick={() => onDelete(app.id)}
                  aria-label={`Eliminar ${app.name}`}
                  className="flex h-9 w-9 items-center justify-center rounded-sm text-[#9C805B] hover:bg-[#D95335]/15 hover:text-[#FF9E88]"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                </button>
                <button
                  type="button"
                  onClick={() => onLaunch(app)}
                  aria-label={`Abrir ${app.name}`}
                  className="flex h-9 w-9 items-center justify-center rounded-sm text-[#F4A340] hover:bg-[#E88528]/15"
                >
                  <ArrowUpRight className="h-4 w-4" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}
