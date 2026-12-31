import { useEffect, useRef } from 'react';

interface Spark {
  x: number;
  y: number;
  vx: number;
  vy: number;
  alpha: number;
  decay: number;
  size: number;
  color: string;
  trail: { x: number; y: number }[];
}

interface Rocket {
  x: number;
  y: number;
  vy: number;
  targetY: number;
  color: string;
  exploded: boolean;
}

const PALETTE = [
  '#FFD580', // warm gold
  '#F4A340', // AVT amber bright
  '#FF7043', // festive coral
  '#FFF3DC', // phosphor cream
  '#E88528', // deep amber
  '#FFAE6B', // soft peach gold
];

export function NewYearFireworks() {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let rafId = 0;
    let width = window.innerWidth;
    let height = window.innerHeight;
    let rockets: Rocket[] = [];
    let sparks: Spark[] = [];
    let spawnTimer = 0;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    resize();
    window.addEventListener('resize', resize);

    const launchRocket = () => {
      const x = width * (0.12 + Math.random() * 0.76);
      const targetY = height * (0.1 + Math.random() * 0.34);
      rockets.push({
        x,
        y: height * 0.72 + Math.random() * (height * 0.14),
        vy: -(5.5 + Math.random() * 3.2),
        targetY,
        color: PALETTE[Math.floor(Math.random() * PALETTE.length)],
        exploded: false,
      });
    };

    const explode = (x: number, y: number, primaryColor: string) => {
      const secondaryColor = PALETTE[Math.floor(Math.random() * PALETTE.length)];
      const count = 28 + Math.floor(Math.random() * 18);
      for (let i = 0; i < count; i++) {
        const angle = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.18;
        const speed = 1.4 + Math.random() * 3.8;
        sparks.push({
          x,
          y,
          vx: Math.cos(angle) * speed,
          vy: Math.sin(angle) * speed,
          alpha: 1,
          decay: 0.011 + Math.random() * 0.012,
          size: 1.6 + Math.random() * 2.2,
          color: i % 3 === 0 ? secondaryColor : primaryColor,
          trail: [],
        });
      }
      // Bright warm core flash sparks
      for (let i = 0; i < 8; i++) {
        const angle = Math.random() * Math.PI * 2;
        const speed = 0.5 + Math.random() * 1.4;
        sparks.push({
          x,
          y,
          vx: Math.cos(angle) * speed,
          vy: Math.sin(angle) * speed,
          alpha: 1,
          decay: 0.025 + Math.random() * 0.015,
          size: 2.2,
          color: '#FFF7E6',
          trail: [],
        });
      }
    };

    // Launch two immediately so the sky sparkles right at 00:00:00
    launchRocket();
    launchRocket();

    let lastTime = performance.now();
    const tick = (now: number) => {
      const dt = Math.min((now - lastTime) / 16.667, 2.5);
      lastTime = now;

      ctx.clearRect(0, 0, width, height);

      spawnTimer += dt;
      if (spawnTimer > 38 + Math.random() * 26) {
        spawnTimer = 0;
        if (rockets.length < 4) launchRocket();
      }

      // Rockets rising
      rockets = rockets.filter((r) => {
        r.y += r.vy * dt;
        r.vy += 0.045 * dt;

        ctx.beginPath();
        ctx.arc(r.x, r.y, 2.4, 0, Math.PI * 2);
        ctx.fillStyle = r.color;
        ctx.fill();

        // Subtle tail
        ctx.beginPath();
        ctx.moveTo(r.x, r.y);
        ctx.lineTo(r.x, r.y + 18);
        ctx.strokeStyle = 'rgba(255, 224, 160, 0.35)';
        ctx.lineWidth = 1.6;
        ctx.stroke();

        if (r.y <= r.targetY || r.vy >= -0.6) {
          explode(r.x, r.y, r.color);
          return false;
        }
        return true;
      });

      // Sparks exploding and falling
      sparks = sparks.filter((s) => {
        s.trail.push({ x: s.x, y: s.y });
        if (s.trail.length > 5) s.trail.shift();

        s.x += s.vx * dt;
        s.y += s.vy * dt;
        s.vx *= Math.pow(0.975, dt);
        s.vy *= Math.pow(0.975, dt);
        s.vy += 0.045 * dt;
        s.alpha -= s.decay * dt;

        if (s.alpha <= 0.02) return false;

        if (s.trail.length > 1) {
          ctx.beginPath();
          ctx.moveTo(s.trail[0].x, s.trail[0].y);
          for (let i = 1; i < s.trail.length; i++) {
            ctx.lineTo(s.trail[i].x, s.trail[i].y);
          }
          ctx.strokeStyle = s.color;
          ctx.globalAlpha = Math.max(0, s.alpha * 0.45);
          ctx.lineWidth = s.size * 0.75;
          ctx.stroke();
        }

        ctx.beginPath();
        ctx.arc(s.x, s.y, s.size, 0, Math.PI * 2);
        ctx.fillStyle = s.color;
        ctx.globalAlpha = Math.max(0, s.alpha);
        ctx.fill();
        ctx.globalAlpha = 1;
        return true;
      });

      rafId = window.requestAnimationFrame(tick);
    };

    rafId = window.requestAnimationFrame(tick);

    return () => {
      window.cancelAnimationFrame(rafId);
      window.removeEventListener('resize', resize);
    };
  }, []);

  return (
    <canvas
      ref={canvasRef}
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-20 h-full w-full"
    />
  );
}
