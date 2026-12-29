import { useRef, useState, type ChangeEvent } from 'react';
import { Download, RotateCcw, Upload, Volume2 } from 'lucide-react';
import { EMBLEM_IMAGE, WALLPAPER_OPTIONS } from '../data/defaults';
import type { AppState, TerminalSettings, WallpaperChoice } from '../types';
import { playMissChime } from '../utils/audio';
import { PWAInstallButton } from './PWAInstallButton';

interface SettingsPanelProps {
  settings: TerminalSettings;
  fullState: AppState;
  onUpdateSettings: (patch: Partial<TerminalSettings>) => void;
  onImportState: (state: AppState) => void;
  onResetAll: () => void;
}

interface SwitchRowProps {
  label: string;
  checked: boolean;
  onChange: (value: boolean) => void;
}

function SwitchRow({ label, checked, onChange }: SwitchRowProps) {
  return (
    <div className="flex items-center justify-between gap-4 py-3.5">
      <span className="text-sm font-medium text-[#F5DFBC]">{label}</span>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={label}
        onClick={() => onChange(!checked)}
        className={`relative h-7 w-12 shrink-0 rounded-full border transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-[#F4A340] ${
          checked
            ? 'border-[#E88528] bg-[#E88528]'
            : 'border-[#DAAF72]/30 bg-[#120D08]'
        }`}
      >
        <span
          className={`absolute top-1 h-5 w-5 rounded-full transition-transform ${
            checked
              ? 'translate-x-5.5 bg-[#120D08]'
              : 'translate-x-1 bg-[#C9A25E]'
          }`}
        />
      </button>
    </div>
  );
}

export function SettingsPanel({
  settings,
  fullState,
  onUpdateSettings,
  onImportState,
  onResetAll,
}: SettingsPanelProps) {
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [confirmReset, setConfirmReset] = useState(false);

  const handleExport = () => {
    const blob = new Blob([JSON.stringify(fullState, null, 2)], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'senda-avt-respaldo.json';
    link.click();
    URL.revokeObjectURL(url);
  };

  const handleImportFile = (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result)) as AppState;
        if (Array.isArray(parsed.apps) && parsed.settings) {
          onImportState(parsed);
        }
      } catch {
        // Ignore invalid files quietly
      }
    };
    reader.readAsText(file);
    event.target.value = '';
  };

  return (
    <section aria-label="Ajustes" className="space-y-6">
      <div className="border-b border-[#DAAF72]/15 pb-3">
        <h1 className="font-display text-3xl font-semibold tracking-wide text-[#F5DFBC]">
          Ajustes
        </h1>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        <div className="space-y-5 lg:col-span-8">
          <PWAInstallButton />
          {/* Wallpaper selector */}
          <div className="rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92 p-4 sm:p-5">
            <div className="mb-3 flex items-center justify-between">
              <span className="text-sm font-medium text-[#F5DFBC]">Fondo</span>
              <span className="font-mono text-xs text-[#C9A25E]">
                {settings.wallpaperOpacity}%
              </span>
            </div>
            <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
              {WALLPAPER_OPTIONS.map((option) => {
                const active = settings.wallpaperChoice === option.id;
                return (
                  <button
                    key={option.id}
                    type="button"
                    onClick={() =>
                      onUpdateSettings({ wallpaperChoice: option.id as WallpaperChoice })
                    }
                    className={`group overflow-hidden rounded-sm border transition-colors ${
                      active
                        ? 'border-[#E88528]'
                        : 'border-[#DAAF72]/20 hover:border-[#DAAF72]/50'
                    }`}
                  >
                    <div className="relative h-16 w-full bg-[#120D08]">
                      {option.image ? (
                        <img
                          src={option.image}
                          alt={option.label}
                          referrerPolicy="no-referrer"
                          className="h-full w-full object-cover opacity-80 group-hover:opacity-100"
                        />
                      ) : (
                        <div className="avl-grid-lines h-full w-full bg-[#140E08]" />
                      )}
                    </div>
                    <div
                      className={`py-1.5 text-center text-xs font-medium ${
                        active ? 'bg-[#E88528] text-[#120D08]' : 'text-[#C9A25E]'
                      }`}
                    >
                      {option.label}
                    </div>
                  </button>
                );
              })}
            </div>
            {settings.wallpaperChoice !== 'oscuro' && (
              <input
                type="range"
                min={10}
                max={65}
                value={settings.wallpaperOpacity}
                onChange={(e) =>
                  onUpdateSettings({ wallpaperOpacity: Number(e.target.value) })
                }
                aria-label="Opacidad del fondo"
                className="mt-4 w-full accent-[#E88528]"
              />
            )}
          </div>

          {/* Toggles */}
          <div className="divide-y divide-[#DAAF72]/12 rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92 px-5">
            <SwitchRow
              label="Efecto CRT"
              checked={settings.crtEffect}
              onChange={(crtEffect) => onUpdateSettings({ crtEffect })}
            />
            {settings.crtEffect && (
              <div className="py-3">
                <div className="mb-1.5 flex items-center justify-between text-xs">
                  <span className="text-[#C9A25E]">Intensidad CRT</span>
                  <span className="font-mono text-[#F4A340]">
                    {settings.crtIntensity ?? 60}%
                  </span>
                </div>
                <input
                  type="range"
                  min={10}
                  max={100}
                  step={5}
                  value={settings.crtIntensity ?? 60}
                  onChange={(e) =>
                    onUpdateSettings({ crtIntensity: Number(e.target.value) })
                  }
                  aria-label="Intensidad CRT"
                  className="w-full accent-[#E88528]"
                />
              </div>
            )}
            <SwitchRow
              label="Reloj 24 h"
              checked={settings.use24HourClock}
              onChange={(use24HourClock) => onUpdateSettings({ use24HourClock })}
            />
            <SwitchRow
              label="Segundos"
              checked={settings.showSeconds}
              onChange={(showSeconds) => onUpdateSettings({ showSeconds })}
            />
            <SwitchRow
              label="Miss Minutes"
              checked={settings.showMissMinutes}
              onChange={(showMissMinutes) => onUpdateSettings({ showMissMinutes })}
            />
            <div className="flex items-center justify-between gap-4 py-3.5">
              <span className="text-sm font-medium text-[#F5DFBC]">Sonidos</span>
              <div className="flex items-center gap-3">
                <button
                  type="button"
                  onClick={() => playMissChime(true)}
                  aria-label="Probar sonido"
                  className="inline-flex items-center gap-1 rounded-sm border border-[#DAAF72]/25 px-2.5 py-1 text-xs text-[#F5DFBC] hover:bg-[#2A1F14]"
                >
                  <Volume2 className="h-3.5 w-3.5" />
                  Probar
                </button>
                <button
                  type="button"
                  role="switch"
                  aria-checked={settings.soundEnabled}
                  aria-label="Sonidos"
                  onClick={() => onUpdateSettings({ soundEnabled: !settings.soundEnabled })}
                  className={`relative h-7 w-12 shrink-0 rounded-full border transition-colors ${
                    settings.soundEnabled
                      ? 'border-[#E88528] bg-[#E88528]'
                      : 'border-[#DAAF72]/30 bg-[#120D08]'
                  }`}
                >
                  <span
                    className={`absolute top-1 h-5 w-5 rounded-full transition-transform ${
                      settings.soundEnabled
                        ? 'translate-x-5.5 bg-[#120D08]'
                        : 'translate-x-1 bg-[#C9A25E]'
                    }`}
                  />
                </button>
              </div>
            </div>
          </div>

          {/* Backup Controls */}
          <div className="flex flex-wrap items-center gap-2.5">
            <button
              type="button"
              onClick={handleExport}
              className="inline-flex items-center gap-1.5 rounded-sm border border-[#DAAF72]/25 bg-[#18120B] px-4 py-2 text-xs font-medium text-[#F5DFBC] hover:bg-[#2A1F14]"
            >
              <Download className="h-3.5 w-3.5" />
              Exportar
            </button>
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="inline-flex items-center gap-1.5 rounded-sm border border-[#DAAF72]/25 bg-[#18120B] px-4 py-2 text-xs font-medium text-[#F5DFBC] hover:bg-[#2A1F14]"
            >
              <Upload className="h-3.5 w-3.5" />
              Importar
            </button>
            <input
              ref={fileInputRef}
              type="file"
              accept="application/json"
              onChange={handleImportFile}
              className="hidden"
            />
            {confirmReset ? (
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    onResetAll();
                    setConfirmReset(false);
                  }}
                  className="rounded-sm bg-[#D95335] px-3 py-2 text-xs font-semibold text-[#FFF7F5]"
                >
                  Confirmar
                </button>
                <button
                  type="button"
                  onClick={() => setConfirmReset(false)}
                  className="px-2 py-2 text-xs text-[#BFA075]"
                >
                  Cancelar
                </button>
              </div>
            ) : (
              <button
                type="button"
                onClick={() => setConfirmReset(true)}
                className="inline-flex items-center gap-1.5 rounded-sm px-3 py-2 text-xs font-medium text-[#FF9E88] hover:bg-[#D95335]/15"
              >
                <RotateCcw className="h-3.5 w-3.5" />
                Restablecer
              </button>
            )}
          </div>
        </div>

        {/* Emblem */}
        <div className="flex flex-col items-center justify-center rounded-sm border border-[#DAAF72]/18 bg-[#18120B]/92 p-6 lg:col-span-4">
          <div className="h-40 w-40 overflow-hidden rounded-full border border-[#E88528]/35 bg-[#120D08]">
            <img
              src={EMBLEM_IMAGE}
              alt="Emblema AVT"
              referrerPolicy="no-referrer"
              className="h-full w-full object-cover"
            />
          </div>
          <span className="mt-4 font-display text-2xl font-semibold tracking-wider text-[#F4A340]">
            Senda AVT
          </span>
        </div>
      </div>
    </section>
  );
}
