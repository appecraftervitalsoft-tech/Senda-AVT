import { useEffect, useRef, useState } from 'react';
import type { MissMood } from '../types';

interface MissMinutesProps {
  currentTime: Date;
  mood: MissMood;
  size?: 'hero' | 'compact';
  onInteract?: () => void;
}

const DIAL_TICKS = Array.from({ length: 12 }, (_, i) => i * 30);

export function MissMinutes({
  currentTime,
  mood,
  size = 'hero',
  onInteract,
}: MissMinutesProps) {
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

  const eyeScaleY = isBlinking ? 0.12 : mood === 'happy' ? 0.85 : 1;

  return (
    <button
      type="button"
      onClick={handleClick}
      aria-label="Interactuar con Miss Minutes"
      title="Pulsa para escuchar un mensaje de Miss Minutes"
      className={`group relative flex cursor-pointer items-center justify-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-[#F4A340] focus-visible:ring-offset-4 focus-visible:ring-offset-[#120D08] transition-transform duration-200 ${
        bounce ? 'scale-95' : 'hover:scale-[1.03]'
      }`}
    >
      {/* Subtle warm phosphor halo behind the clock body */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-4 rounded-full bg-[#E88528]/20 blur-2xl transition-opacity duration-300 group-hover:bg-[#F4A340]/30"
      />

      <svg
        ref={svgRef}
        viewBox="0 0 240 240"
        className={`relative z-10 ${dimensionClass} animate-miss-float select-none drop-shadow-[0_14px_28px_rgba(0,0,0,0.5)]`}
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

        {/* Left waving rubber-hose arm & glove */}
        <g className="animate-miss-wave">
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
        <g fill="none" stroke="#241509" strokeWidth="3.2" strokeLinecap="round">
          {mood === 'focused' ? (
            <>
              <path d="M84 89 Q96 85 106 91" />
              <path d="M134 91 Q144 85 156 89" />
            </>
          ) : mood === 'alert' ? (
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

        {/* Vintage cartoon eyes with cursor-tracking pupils */}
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

        {/* Cute eyelashes */}
        <g stroke="#241509" strokeWidth="2.4" strokeLinecap="round">
          <line x1="85" y1="96" x2="79" y2="92" />
          <line x1="88" y1="93" x2="84" y2="88" />
          <line x1="155" y1="96" x2="161" y2="92" />
          <line x1="152" y1="93" x2="156" y2="88" />
        </g>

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
        ) : (
          <path
            d="M94 139 Q120 161 146 139"
            fill="none"
            stroke="#241509"
            strokeWidth="4"
            strokeLinecap="round"
          />
        )}
      </svg>
    </button>
  );
}
