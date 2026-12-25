import type {CSSProperties} from 'react';
import type {BurstParticle, FloatingScore, RippleEffect} from '../game/types';

interface EffectsLayerProps {
  ripples: RippleEffect[];
  particles: BurstParticle[];
  floatingScores: FloatingScore[];
}

export function EffectsLayer({ripples, particles, floatingScores}: EffectsLayerProps) {
  return (
    <div className="pointer-events-none absolute inset-0 z-20 overflow-hidden" aria-hidden="true">
      {ripples.map((ripple) => (
        <span
          key={ripple.id}
          className="absolute rounded-full border-2 animate-ripple-ring"
          style={{
            left: `${ripple.x}px`,
            top: `${ripple.y}px`,
            width: `${ripple.size}px`,
            height: `${ripple.size}px`,
            borderColor: ripple.color,
          }}
        />
      ))}

      {particles.map((particle) => {
        const style: CSSProperties = {
          left: `${particle.x}px`,
          top: `${particle.y}px`,
          width: `${particle.size}px`,
          height: `${particle.size}px`,
          backgroundColor: particle.color,
          ['--dx' as string]: `${particle.dx}px`,
          ['--dy' as string]: `${particle.dy}px`,
        };
        return (
          <span
            key={particle.id}
            className="absolute rounded-full animate-particle-fly"
            style={style}
          />
        );
      })}

      {floatingScores.map((popup) => (
        <span
          key={popup.id}
          className="absolute font-mono text-xl font-bold tracking-tight drop-shadow-[0_2px_6px_rgba(0,0,0,0.65)] animate-float-score"
          style={{
            left: `${popup.x}px`,
            top: `${popup.y}px`,
            color: popup.color,
          }}
        >
          {popup.label}
        </span>
      ))}
    </div>
  );
}
