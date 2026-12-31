import { useEffect, useRef, useState } from 'react';
import type { MissMood, MissTimeState } from '../types';

export type WeatherVibe =
  | 'neutral'
  | 'sunny'
  | 'cloudy'
  | 'fog'
  | 'rain'
  | 'storm'
  | 'snow';

interface MissMinutesProps {
  currentTime: Date;
  mood: MissMood;
  size?: 'hero' | 'compact';
  weatherVibe?: WeatherVibe;
  timeState?: MissTimeState;
  celebrating?: boolean;
  onInteract?: () => void;
}

const DIAL_TICKS = Array.from({ length: 12 }, (_, i) => i * 30);

const RAIN_DROPS = [
  { x: 24, delay: '0s' },
  { x: 54, delay: '-0.5s' },
  { x: 84, delay: '-1.0s' },
  { x: 118, delay: '-0.25s' },
  { x: 152, delay: '-0.78s' },
  { x: 186, delay: '-0.38s' },
  { x: 212, delay: '-0.92s' },
  { x: 40, delay: '-1.18s' },
  { x: 200, delay: '-0.12s' },
];

const SNOW_FLAKES = [
  { x: 28, r: 3.2, delay: '0s' },
  { x: 58, r: 2.5, delay: '-1.4s' },
  { x: 92, r: 2.8, delay: '-2.7s' },
  { x: 128, r: 3.3, delay: '-0.9s' },
  { x: 166, r: 2.4, delay: '-2.2s' },
  { x: 198, r: 2.9, delay: '-0.5s' },
  { x: 214, r: 2.5, delay: '-1.9s' },
  { x: 44, r: 2.6, delay: '-3.1s' },
];

const HALO_BY_WEATHER: Record<WeatherVibe, string> = {
  neutral: 'bg-[#E88528]/20 group-hover:bg-[#F4A340]/30',
  sunny: 'bg-[#FFA938]/32 group-hover:bg-[#FFC45C]/42',
  cloudy: 'bg-[#9E8E76]/24 group-hover:bg-[#B8A68E]/32',
  fog: 'bg-[#C4B7A3]/24 group-hover:bg-[#D4C7B2]/32',
  rain: 'bg-[#5E88A8]/26 group-hover:bg-[#76A4C6]/35',
  storm: 'bg-[#4C6E8F]/30 group-hover:bg-[#6D93B8]/40',
  snow: 'bg-[#CBE6F7]/28 group-hover:bg-[#E1F2FC]/38',
};

export function MissMinutes({
  currentTime,
  mood,
  size = 'hero',
  weatherVibe = 'neutral',
  timeState = 'afternoon',
  celebrating = false,
  onInteract,
}: MissMinutesProps) {
  const isAsleep = !celebrating && timeState === 'asleep' && mood !== 'speaking';
  const isSleepy =
    !celebrating &&
    (timeState === 'sleepy' || (timeState === 'asleep' && mood === 'speaking'));
  const svgRef = useRef<SVGSVGElement | null>(null);
  const [pupilOffset, setPupilOffset] = useState({ x: 0, y: 0 });
  const [isBlinking, setIsBlinking] = useState(false);
  const [bounce, setBounce] = useState(false);

  // Subtle eye tracking across viewport
  useEffect(() => {
    const handleMouseMove = (event: MouseEvent) => {
      if (!svgRef.current) return;
      const rect = svgRef.current.getBoundingClientRect();
      const centerX = rect.left + rect.width / 2;
      const centerY = rect.top + rect.height / 2;
      const dx = event.clientX - centerX;
      const dy = event.clientY - centerY;
      const distance = Math.hypot(dx, dy) || 1;
      const maxOffset = 4.2;
      const scale = Math.min(distance / 260, 1) * maxOffset;
      setPupilOffset({
        x: (dx / distance) * scale,
        y: (dy / distance) * scale,
      });
    };

    window.addEventListener('mousemove', handleMouseMove, { passive: true });
    return () => window.removeEventListener('mousemove', handleMouseMove);
  }, []);

  // Natural blinking loop
  useEffect(() => {
    let timeoutId: number;
    const scheduleBlink = () => {
      const delay = 3200 + Math.random() * 2800;
      timeoutId = window.setTimeout(() => {
        setIsBlinking(true);
        window.setTimeout(() => {
          setIsBlinking(false);
          scheduleBlink();
        }, 145);
      }, delay);
    };
    scheduleBlink();
    return () => window.clearTimeout(timeoutId);
  }, []);

  const seconds = currentTime.getSeconds();
  const minutes = currentTime.getMinutes();
  const hours = currentTime.getHours() % 12;

  const secondAngle = seconds * 6;
  const minuteAngle = minutes * 6 + seconds * 0.1;
  const hourAngle = hours * 30 + minutes * 0.5;

  const handleClick = () => {
    setBounce(true);
    window.setTimeout(() => setBounce(false), 260);
    onInteract?.();
  };

  const dimensionClass =
    size === 'hero'
      ? 'h-56 w-56 sm:h-64 sm:w-64 lg:h-72 lg:w-72'
      : 'h-20 w-20 sm:h-24 sm:w-24';

  const eyeScaleY = isBlinking ? 0.12 : isSleepy ? 0.58 : mood === 'happy' ? 0.85 : 1;

  const haloClass = celebrating
    ? 'bg-[#FFD07A]/45 animate-pulse'
    : isAsleep
    ? 'bg-[#73634B]/20'
    : isSleepy
    ? 'bg-[#B07538]/24'
    : HALO_BY_WEATHER[weatherVibe];

  return (
    <button
      type="button"
      onClick={handleClick}
      aria-label="Interactuar con Miss Minutes"
      title={
        celebrating
          ? '¡Feliz Año Nuevo! Toca para otro deseo'
          : isAsleep
          ? 'Miss Minutes está durmiendo (toca para despertarla)'
          : 'Pulsa para escuchar un mensaje de Miss Minutes'
      }
      className={`group relative flex cursor-pointer items-center justify-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-[#F4A340] focus-visible:ring-offset-4 focus-visible:ring-offset-[#120D08] transition-transform duration-200 ${
        bounce ? 'scale-95' : 'hover:scale-[1.03]'
      }`}
    >
      {/* Weather & time-of-day reactive phosphor halo behind the clock body */}
      <div
        aria-hidden="true"
        className={`pointer-events-none absolute inset-4 rounded-full blur-2xl transition-colors duration-500 ${haloClass}`}
      />

      <svg
        ref={svgRef}
        viewBox="0 0 240 240"
        className={`relative z-10 ${dimensionClass} ${
          weatherVibe === 'snow' && !isAsleep ? 'animate-mm-shiver' : 'animate-miss-float'
        } select-none drop-shadow-[0_14px_28px_rgba(0,0,0,0.5)]`}
        role="img"
        aria-label="Reloj animado Miss Minutes mostrando la hora actual"
      >
        <defs>
          <radialGradient id="mmFaceGrad" cx="38%" cy="32%" r="70%">
            <stop offset="0%" stopColor="#FFB85C" />
            <stop offset="52%" stopColor="#F08B27" />
            <stop offset="100%" stopColor="#C95E12" />
          </radialGradient>
          <radialGradient id="mmInnerGlow" cx="50%" cy="46%" r="54%">
            <stop offset="0%" stopColor="#FFE1A3" stopOpacity="0.34" />
            <stop offset="100%" stopColor="#E88528" stopOpacity="0" />
          </radialGradient>
        </defs>

        {/* Background weather environment */}
        {weatherVibe === 'sunny' && (
          <g className="animate-mm-rays" aria-hidden="true">
            {DIAL_TICKS.map((angle) => (
              <line
                key={`sun-${angle}`}
                x1="120"
                y1="22"
                x2="120"
                y2="37"
                stroke="#FFD07A"
                strokeOpacity="0.45"
                strokeWidth="3.2"
                strokeLinecap="round"
                transform={`rotate(${angle} 120 118)`}
              />
            ))}
          </g>
        )}
        {weatherVibe === 'cloudy' && (
          <g className="animate-mm-cloud" fill="#D8C9B0" fillOpacity="0.28" aria-hidden="true">
            <ellipse cx="52" cy="44" rx="22" ry="12" />
            <ellipse cx="72" cy="40" rx="18" ry="10" />
            <ellipse cx="172" cy="52" rx="20" ry="11" />
            <ellipse cx="190" cy="48" rx="16" ry="9" />
          </g>
        )}
        {weatherVibe === 'fog' && (
          <g className="animate-mm-fog" fill="#D8CCB8" fillOpacity="0.22" aria-hidden="true">
            <ellipse cx="120" cy="64" rx="96" ry="9" />
            <ellipse cx="116" cy="182" rx="98" ry="9" />
            <ellipse cx="124" cy="204" rx="90" ry="8" />
          </g>
        )}

        {/* Left cartoon leg & shoe */}
        <g stroke="#241509" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round">
          <path d="M98 184 Q94 202 90 214" fill="none" />
          <path
            d="M78 214 C78 206 94 204 102 212 C104 218 82 222 78 214 Z"
            fill="#F7DFB3"
          />
          <path d="M84 211 C88 209 94 209 98 211" fill="none" strokeWidth="2.2" />
        </g>

        {/* Right cartoon leg & shoe */}
        <g stroke="#241509" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round">
          <path d="M142 184 Q146 202 150 214" fill="none" />
          <path
            d="M162 214 C162 206 146 204 138 212 C136 218 158 222 162 214 Z"
            fill="#F7DFB3"
          />
          <path d="M156 211 C152 209 146 209 142 211" fill="none" strokeWidth="2.2" />
        </g>

        {/* Left arm (resting calmly when asleep) */}
        <g
          className={isAsleep ? undefined : 'animate-miss-wave'}
          transform={isAsleep ? 'rotate(-18 52 128)' : undefined}
        >
          <path
            d="M52 128 Q30 122 24 94"
            fill="none"
            stroke="#241509"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <g transform="translate(22, 86)" stroke="#241509" strokeWidth="3" strokeLinejoin="round">
            <path
              d="M-8 6 C-12 0 -10 -11 -4 -11 C0 -11 0 -5 1 -4 C1 -10 5 -15 9 -13 C12 -11 9 -3 8 -1 C11 -5 15 -4 15 0 C15 5 11 9 7 11 C4 14 -6 14 -8 6 Z"
              fill="#FFF3DC"
            />
            <path d="M-4 4 L2 4" fill="none" strokeWidth="1.8" />
          </g>
        </g>

        {/* Right confident rubber-hose arm & glove */}
        <g>
          <path
            d="M188 128 Q208 134 212 156"
            fill="none"
            stroke="#241509"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <g transform="translate(212, 160)" stroke="#241509" strokeWidth="3" strokeLinejoin="round">
            <path
              d="M-8 -4 C-10 3 -6 12 1 12 C8 12 11 5 9 -1 C8 -6 4 -9 0 -9 C-4 -9 -7 -7 -8 -4 Z"
              fill="#FFF3DC"
            />
            <path d="M-3 1 L3 1" fill="none" strokeWidth="1.8" />
          </g>
        </g>

        {/* Clock outer shadow rim */}
        <circle cx="120" cy="122" r="76" fill="#592808" opacity="0.55" />

        {/* Main clock face circle */}
        <circle
          cx="120"
          cy="118"
          r="74"
          fill="url(#mmFaceGrad)"
          stroke="#241509"
          strokeWidth="5.5"
        />
        <circle cx="120" cy="118" r="66" fill="url(#mmInnerGlow)" />
        <circle
          cx="120"
          cy="118"
          r="66"
          fill="none"
          stroke="#FFE6B8"
          strokeOpacity="0.45"
          strokeWidth="1.6"
        />

        {/* 12 vintage clock hour tick marks */}
        {DIAL_TICKS.map((angle) => {
          const isQuarter = angle % 90 === 0;
          return (
            <line
              key={angle}
              x1="120"
              y1={isQuarter ? '54' : '58'}
              x2="120"
              y2={isQuarter ? '66' : '64'}
              stroke={isQuarter ? '#FFF3DC' : '#3C1E0B'}
              strokeWidth={isQuarter ? '3.4' : '2.2'}
              strokeLinecap="round"
              transform={`rotate(${angle} 120 118)`}
            />
          );
        })}

        {/* Subtle analog clock hands behind face expression */}
        <g opacity="0.88">
          {/* Hour hand */}
          <line
            x1="120"
            y1="118"
            x2="120"
            y2="82"
            stroke="#241509"
            strokeWidth="5.5"
            strokeLinecap="round"
            transform={`rotate(${hourAngle} 120 118)`}
          />
          {/* Minute hand */}
          <line
            x1="120"
            y1="118"
            x2="120"
            y2="68"
            stroke="#241509"
            strokeWidth="3.8"
            strokeLinecap="round"
            transform={`rotate(${minuteAngle} 120 118)`}
          />
          {/* Sweeping vintage second hand */}
          <line
            x1="120"
            y1="126"
            x2="120"
            y2="62"
            stroke="#FFF3DC"
            strokeWidth="1.8"
            strokeLinecap="round"
            transform={`rotate(${secondAngle} 120 118)`}
          />
        </g>

        {/* Expressive eyebrows */}
        <g
          fill="none"
          stroke="#241509"
          strokeWidth="3.2"
          strokeLinecap="round"
          transform={isAsleep ? 'translate(0, 5)' : isSleepy ? 'translate(0, 3.5)' : undefined}
        >
          {mood === 'focused' && !isAsleep && !isSleepy ? (
            <>
              <path d="M84 89 Q96 85 106 91" />
              <path d="M134 91 Q144 85 156 89" />
            </>
          ) : mood === 'alert' && !isAsleep ? (
            <>
              <path d="M84 83 Q95 76 106 83" />
              <path d="M134 83 Q145 76 156 83" />
            </>
          ) : (
            <>
              <path d="M85 88 Q96 79 107 85" />
              <path d="M133 85 Q144 79 155 88" />
            </>
          )}
        </g>

        {/* Eyes: closed peaceful arcs when asleep, drooping lids when sleepy, tracking when awake */}
        {isAsleep ? (
          <g fill="none" stroke="#241509" strokeWidth="3.6" strokeLinecap="round">
            <path d="M84 110 Q96 120 108 110" />
            <path d="M132 110 Q144 120 156 110" />
          </g>
        ) : (
          <>
            <g
              transform={`translate(96, 108) scale(1, ${eyeScaleY})`}
              style={{ transition: 'transform 90ms ease-out' }}
            >
              <ellipse
                cx="0"
                cy="0"
                rx="13.5"
                ry="17"
                fill="#FFF7E6"
                stroke="#241509"
                strokeWidth="3.4"
              />
              <g transform={`translate(${pupilOffset.x}, ${pupilOffset.y})`}>
                <ellipse cx="0" cy="1" rx="6.2" ry="8" fill="#241509" />
                <path d="M0 1 L5.8 -3 A6.2 8 0 0 1 5.2 2 Z" fill="#FFF7E6" />
              </g>
            </g>

            <g
              transform={`translate(144, 108) scale(1, ${eyeScaleY})`}
              style={{ transition: 'transform 90ms ease-out' }}
            >
              <ellipse
                cx="0"
                cy="0"
                rx="13.5"
                ry="17"
                fill="#FFF7E6"
                stroke="#241509"
                strokeWidth="3.4"
              />
              <g transform={`translate(${pupilOffset.x}, ${pupilOffset.y})`}>
                <ellipse cx="0" cy="1" rx="6.2" ry="8" fill="#241509" />
                <path d="M0 1 L5.8 -3 A6.2 8 0 0 1 5.2 2 Z" fill="#FFF7E6" />
              </g>
            </g>

            {isSleepy && (
              <g stroke="#241509" strokeWidth="3.2" strokeLinecap="round">
                <line x1="83" y1="102" x2="109" y2="102" />
                <line x1="131" y1="102" x2="157" y2="102" />
              </g>
            )}

            {/* Cute eyelashes */}
            <g stroke="#241509" strokeWidth="2.4" strokeLinecap="round">
              <line x1="85" y1="96" x2="79" y2="92" />
              <line x1="88" y1="93" x2="84" y2="88" />
              <line x1="155" y1="96" x2="161" y2="92" />
              <line x1="152" y1="93" x2="156" y2="88" />
            </g>
          </>
        )}

        {/* Center clock pin */}
        <circle cx="120" cy="118" r="4.8" fill="#241509" />
        <circle cx="118.8" cy="116.8" r="1.4" fill="#F7DFB3" />

        {/* Subtle warm cheek blushes */}
        <ellipse cx="78" cy="130" rx="8" ry="4.4" fill="#C94E18" opacity="0.32" />
        <ellipse cx="162" cy="130" rx="8" ry="4.4" fill="#C94E18" opacity="0.32" />

        {/* Expressive mouth */}
        {mood === 'speaking' ? (
          <g>
            <path
              d="M96 138 Q120 144 144 138 Q140 162 120 162 Q100 162 96 138 Z"
              fill="#3A160B"
              stroke="#241509"
              strokeWidth="3.2"
              strokeLinejoin="round"
            />
            <path d="M107 156 Q120 149 133 156 Q120 162 107 156 Z" fill="#E86E38" />
          </g>
        ) : isAsleep ? (
          <ellipse cx="120" cy="146" rx="5" ry="4" fill="#3A160B" />
        ) : isSleepy ? (
          <path
            d="M106 146 Q120 142 134 146"
            fill="none"
            stroke="#241509"
            strokeWidth="3.8"
            strokeLinecap="round"
          />
        ) : mood === 'happy' ? (
          <g>
            <path
              d="M91 136 Q120 166 149 136"
              fill="none"
              stroke="#241509"
              strokeWidth="4.2"
              strokeLinecap="round"
            />
            <path d="M90 135 Q88 139 92 141" fill="none" stroke="#241509" strokeWidth="2.6" strokeLinecap="round" />
            <path d="M150 135 Q152 139 148 141" fill="none" stroke="#241509" strokeWidth="2.6" strokeLinecap="round" />
          </g>
        ) : mood === 'focused' ? (
          <path
            d="M102 144 Q120 150 138 144"
            fill="none"
            stroke="#241509"
            strokeWidth="3.8"
            strokeLinecap="round"
          />
        ) : mood === 'alert' ? (
          <ellipse
            cx="120"
            cy="147"
            rx="10"
            ry="11"
            fill="#3A160B"
            stroke="#241509"
            strokeWidth="3.2"
          />
        ) : celebrating ? (
          <g>
            <path
              d="M90 135 Q120 168 150 135 Q144 162 120 162 Q96 162 90 135 Z"
              fill="#3A160B"
              stroke="#241509"
              strokeWidth="3.2"
              strokeLinejoin="round"
            />
            <path d="M105 155 Q120 148 135 155 Q120 162 105 155 Z" fill="#E86E38" />
          </g>
        ) : (
          <path
            d="M94 139 Q120 161 146 139"
            fill="none"
            stroke="#241509"
            strokeWidth="4"
            strokeLinecap="round"
          />
        )}

        {/* Festive New Year party hat & golden sparkles (Jan 1, 00:00-00:14:59) */}
        {celebrating && (
          <g aria-hidden="true">
            <g transform="rotate(-14 120 52)">
              <path
                d="M98 54 L120 6 L142 54 Z"
                fill="#D95335"
                stroke="#241509"
                strokeWidth="3.6"
                strokeLinejoin="round"
              />
              <path d="M104 42 L136 42" stroke="#FFD580" strokeWidth="4" />
              <path d="M111 26 L129 26" stroke="#FFF3DC" strokeWidth="3.2" />
              <circle cx="120" cy="6" r="6.5" fill="#FFD580" stroke="#241509" strokeWidth="2.8" />
            </g>
            <g fill="#FFD580">
              <circle cx="38" cy="54" r="3.4" className="animate-pulse" />
              <circle cx="204" cy="48" r="3.8" className="animate-pulse" />
              <circle cx="200" cy="96" r="2.6" fill="#FFF3DC" />
              <circle cx="42" cy="112" r="2.8" fill="#FF7043" />
              <path d="M188 26 L191 34 L199 37 L191 40 L188 48 L185 40 L177 37 L185 34 Z" />
              <path d="M52 28 L54 34 L60 36 L54 38 L52 44 L50 38 L44 36 L50 34 Z" fill="#FFF3DC" />
            </g>
          </g>
        )}

        {/* Floating Zzz when asleep (23:00 - 06:59) */}
        {isAsleep && (
          <g
            fill="none"
            stroke="#FFD694"
            strokeWidth="2.6"
            strokeLinecap="round"
            strokeLinejoin="round"
            aria-hidden="true"
          >
            <path d="M178 60 L189 60 L178 71 L189 71" className="animate-mm-zzz" style={{ animationDelay: '0s' }} />
            <path d="M194 44 L208 44 L194 58 L208 58" className="animate-mm-zzz" style={{ animationDelay: '-0.9s' }} />
            <path d="M210 26 L227 26 L210 43 L227 43" className="animate-mm-zzz" style={{ animationDelay: '-1.8s' }} />
          </g>
        )}
        {/* Foreground weather particles */}
        {(weatherVibe === 'rain' || weatherVibe === 'storm') && (
          <g aria-hidden="true">
            {RAIN_DROPS.map((drop) => (
              <line
                key={`rain-${drop.x}`}
                x1={drop.x}
                y1="12"
                x2={drop.x - 5}
                y2="25"
                stroke={weatherVibe === 'storm' ? '#9CC7EA' : '#A9D1EF'}
                strokeOpacity={weatherVibe === 'storm' ? '0.78' : '0.62'}
                strokeWidth="2.1"
                strokeLinecap="round"
                className="animate-mm-rain"
                style={{ animationDelay: drop.delay }}
              />
            ))}
            {weatherVibe === 'storm' && (
              <path
                d="M188 20 L176 44 L186 44 L170 72"
                fill="none"
                stroke="#FFE88C"
                strokeWidth="3.2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="animate-mm-lightning"
              />
            )}
          </g>
        )}
        {weatherVibe === 'snow' && (
          <g aria-hidden="true">
            {SNOW_FLAKES.map((flake) => (
              <circle
                key={`snow-${flake.x}`}
                cx={flake.x}
                cy="12"
                r={flake.r}
                fill="#EEF7FF"
                fillOpacity="0.88"
                className="animate-mm-snow"
                style={{ animationDelay: flake.delay }}
              />
            ))}
          </g>
        )}
      </svg>
    </button>
  );
}
