import { useEffect, useState, type FormEvent } from 'react';
import { X } from 'lucide-react';
import { APP_CATEGORIES } from '../data/defaults';
import type { AppCategory, AppIconKey, LauncherApp } from '../types';
import { APP_ICON_OPTIONS, AppIcon } from './AppIcon';

interface AppModalProps {
  isOpen: boolean;
  editingApp: LauncherApp | null;
  onClose: () => void;
  onSave: (app: Omit<LauncherApp, 'id' | 'launches' | 'lastLaunchedAt'>, existingId?: string) => void;
}

function normalizeUrl(input: string): string {
  const trimmed = input.trim();
  if (!trimmed) return '';
  if (/^(https?:\/\/|tel:|mailto:)/i.test(trimmed)) return trimmed;
  return `https://${trimmed}`;
}

export function AppModal({ isOpen, editingApp, onClose, onSave }: AppModalProps) {
  const [name, setName] = useState('');
  const [url, setUrl] = useState('');
  const [category, setCategory] = useState<AppCategory>('Utilidades');
  const [icon, setIcon] = useState<AppIconKey>('globe');
  const [shortcutKey, setShortcutKey] = useState('');
  const [favorite, setFavorite] = useState(true);
  const [dock, setDock] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isOpen) return;
    if (editingApp) {
      setName(editingApp.name);
      setUrl(editingApp.url);
      setCategory(editingApp.category);
      setIcon(editingApp.icon);
      setShortcutKey(editingApp.shortcutKey ?? '');
      setFavorite(editingApp.favorite);
      setDock(Boolean(editingApp.dock));
    } else {
      setName('');
      setUrl('');
      setCategory('Utilidades');
      setIcon('globe');
      setShortcutKey('');
      setFavorite(true);
      setDock(false);
    }
    setError('');
  }, [isOpen, editingApp]);

  useEffect(() => {
    if (!isOpen) return;
    const handleKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handleKey);
    return () => window.removeEventListener('keydown', handleKey);
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    const cleanName = name.trim();
    const cleanUrl = normalizeUrl(url);

    if (!cleanName || !cleanUrl) {
      setError('Nombre y URL requeridos.');
      return;
    }

    if (!/^(tel:|mailto:)/i.test(cleanUrl)) {
      try {
        new URL(cleanUrl);
      } catch {
        setError('URL inválida.');
        return;
      }
    }

    const cleanKey = shortcutKey.trim().slice(0, 1);

    onSave(
      {
        name: cleanName,
        url: cleanUrl,
        description: category,
        category,
        icon,
        favorite: favorite || dock,
        dock,
        shortcutKey: /^[1-9]$/.test(cleanKey) ? cleanKey : undefined,
      },
      editingApp?.id
    );
    onClose();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
      aria-labelledby="app-modal-title"
      onClick={onClose}
    >
      <div
        className="animate-panel-reveal w-full max-w-md rounded-md border border-[#E88528]/40 bg-[#18120B] p-5 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-center justify-between border-b border-[#DAAF72]/15 pb-3">
          <h2 id="app-modal-title" className="font-display text-2xl font-semibold tracking-wide text-[#F5DFBC]">
            {editingApp ? 'Editar app' : 'Nueva app'}
          </h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Cerrar"
            className="flex h-9 w-9 items-center justify-center rounded-sm text-[#BFA075] transition-colors hover:bg-[#2A1F14] hover:text-[#F5DFBC]"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          {error && (
            <p
              role="alert"
              className="rounded-sm border border-[#D95335]/50 bg-[#D95335]/12 px-3 py-2 text-xs text-[#FFC4B5]"
            >
              {error}
            </p>
          )}

          <div className="grid grid-cols-2 gap-3">
            <label className="block space-y-1">
              <span className="text-xs font-medium text-[#C9A25E]">Nombre</span>
              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="WhatsApp"
                className="w-full rounded-sm border border-[#DAAF72]/25 bg-[#120D08] px-3 py-2 text-sm text-[#F5DFBC] placeholder:text-[#7E6647] focus:border-[#E88528] focus:outline-none"
                autoFocus
              />
            </label>

            <label className="block space-y-1">
              <span className="text-xs font-medium text-[#C9A25E]">Categoría</span>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value as AppCategory)}
                className="w-full rounded-sm border border-[#DAAF72]/25 bg-[#120D08] px-3 py-2 text-sm text-[#F5DFBC] focus:border-[#E88528] focus:outline-none"
              >
                {APP_CATEGORIES.map((cat) => (
                  <option key={cat} value={cat}>
                    {cat}
                  </option>
                ))}
              </select>
            </label>
          </div>

          <label className="block space-y-1">
            <span className="text-xs font-medium text-[#C9A25E]">URL</span>
            <input
              type="text"
              value={url}
              onChange={(e) => setUrl(e.target.value)}
              placeholder="ejemplo.com"
              className="w-full rounded-sm border border-[#DAAF72]/25 bg-[#120D08] px-3 py-2 font-mono text-sm text-[#F5DFBC] placeholder:text-[#7E6647] focus:border-[#E88528] focus:outline-none"
            />
          </label>

          <div className="space-y-1.5">
            <span className="text-xs font-medium text-[#C9A25E]">Icono</span>
            <div className="grid grid-cols-6 gap-1.5 sm:grid-cols-8">
              {APP_ICON_OPTIONS.map((item) => {
                const active = icon === item.key;
                return (
                  <button
                    key={item.key}
                    type="button"
                    onClick={() => setIcon(item.key)}
                    title={item.label}
                    aria-label={item.label}
                    className={`flex h-9 w-full items-center justify-center rounded-sm border transition-colors ${
                      active
                        ? 'border-[#E88528] bg-[#E88528]/20 text-[#F4A340]'
                        : 'border-[#DAAF72]/15 bg-[#120D08] text-[#BFA075] hover:border-[#DAAF72]/40 hover:text-[#F5DFBC]'
                    }`}
                  >
                    <AppIcon icon={item.key} className="h-4 w-4" />
                  </button>
                );
              })}
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 border-t border-[#DAAF72]/15 pt-3">
            <div className="flex items-center gap-4">
              <label className="flex cursor-pointer items-center gap-2 text-xs text-[#F5DFBC]">
                <input
                  type="checkbox"
                  checked={favorite}
                  onChange={(e) => setFavorite(e.target.checked)}
                  className="h-4 w-4 accent-[#E88528]"
                />
                Inicio
              </label>
              <label className="flex cursor-pointer items-center gap-2 text-xs text-[#F5DFBC]">
                <input
                  type="checkbox"
                  checked={dock}
                  onChange={(e) => setDock(e.target.checked)}
                  className="h-4 w-4 accent-[#E88528]"
                />
                Dock
              </label>
            </div>

            <label className="flex items-center gap-2 text-xs text-[#BFA075]">
              <span>Tecla</span>
              <input
                type="text"
                maxLength={1}
                value={shortcutKey}
                onChange={(e) => setShortcutKey(e.target.value.replace(/[^1-9]/g, ''))}
                placeholder="-"
                className="h-8 w-9 rounded-sm border border-[#DAAF72]/25 bg-[#120D08] text-center font-mono text-xs text-[#F5DFBC] focus:border-[#E88528] focus:outline-none"
              />
            </label>
          </div>

          <div className="flex items-center justify-end gap-2 pt-1">
            <button
              type="button"
              onClick={onClose}
              className="rounded-sm border border-[#DAAF72]/25 px-4 py-2 text-sm font-medium text-[#F5DFBC] transition-colors hover:bg-[#2A1F14] whitespace-nowrap shrink-0"
            >
              Cancelar
            </button>
            <button
              type="submit"
              className="rounded-sm bg-[#E88528] px-5 py-2 text-sm font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340] whitespace-nowrap shrink-0"
            >
              Guardar
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
