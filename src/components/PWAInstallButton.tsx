import { useState } from 'react';
import { Download, Smartphone, WifiOff, X } from 'lucide-react';
import { useOnlineStatus, usePWAInstall } from '../hooks/usePWAInstall';

export function PWAInstallButton() {
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showGuide, setShowGuide] = useState(false);

  if (isInstalled) {
    return null;
  }

  return (
    <>
      <div className="flex items-center justify-between gap-3 rounded-sm border border-[#E88528]/35 bg-[#1B140C]/92 px-4 py-3">
        <div className="flex items-center gap-3">
          <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-sm border border-[#E88528]/35 bg-[#2A1F14] text-[#F4A340]">
            <Smartphone className="h-4 w-4" aria-hidden="true" />
          </span>
          <div>
            <p className="text-sm font-medium text-[#F5DFBC]">Instalar como app</p>
            <p className="text-xs text-[#C9A25E]">Acceso directo en tu launcher</p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => {
            if (isInstallable) {
              void install();
            } else {
              setShowGuide(true);
            }
          }}
          className="inline-flex shrink-0 items-center gap-1.5 rounded-sm bg-[#E88528] px-3 py-1.5 text-xs font-semibold text-[#120D08] transition-colors hover:bg-[#F4A340]"
        >
          <Download className="h-3.5 w-3.5" aria-hidden="true" />
          {isInstallable ? 'Instalar' : 'Cómo'}
        </button>
      </div>

      {showGuide && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label="Instalar acceso directo"
        >
          <div className="w-full max-w-sm rounded-md border border-[#E88528]/40 bg-[#18120B] p-5 shadow-2xl">
            <div className="mb-3 flex items-center justify-between">
              <h3 className="font-display text-lg font-semibold text-[#F4A340]">
                {isIOS ? 'Instalar en iPhone / iPad' : 'Crear acceso directo'}
              </h3>
              <button
                type="button"
                onClick={() => setShowGuide(false)}
                aria-label="Cerrar"
                className="flex h-8 w-8 items-center justify-center rounded-sm text-[#C9A25E] hover:bg-[#2A1F14]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            {isIOS ? (
              <p className="text-sm leading-relaxed text-[#F5DFBC]">
                1. Toca el botón <strong>Compartir</strong> en Safari.<br />
                2. Elige <strong>Agregar a inicio</strong>.
              </p>
            ) : (
              <p className="text-sm leading-relaxed text-[#F5DFBC]">
                1. Abre el menú del navegador (<strong>⋮</strong>).<br />
                2. Toca <strong>Instalar app</strong> o <strong>Agregar a la pantalla principal</strong>.<br />
                3. Confirma y aparecerá como app en tu launcher.
              </p>
            )}
            <button
              type="button"
              onClick={() => setShowGuide(false)}
              className="mt-4 w-full rounded-sm border border-[#DAAF72]/25 bg-[#2A1F14] py-2 text-xs font-medium text-[#F5DFBC] hover:border-[#F4A340]"
            >
              Entendido
            </button>
          </div>
        </div>
      )}
    </>
  );
}

export function OfflineBanner() {
  const isOnline = useOnlineStatus();
  if (isOnline) return null;

  return (
    <div
      role="status"
      className="fixed bottom-20 left-1/2 z-50 inline-flex -translate-x-1/2 items-center gap-2 rounded-sm border border-[#E88528]/50 bg-[#1B140C]/95 px-3 py-1.5 text-xs font-medium text-[#F5DFBC] shadow-lg"
    >
      <WifiOff className="h-3.5 w-3.5 text-[#F4A340]" aria-hidden="true" />
      Sin conexión · datos guardados
    </div>
  );
}
