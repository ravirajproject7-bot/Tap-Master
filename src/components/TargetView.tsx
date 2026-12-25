import type {CSSProperties, PointerEvent} from 'react';
import {Star} from 'lucide-react';
import type {TargetEntity} from '../game/types';

interface TargetViewProps {
  target: TargetEntity;
  onHit: (target: TargetEntity, clientX: number, clientY: number) => void;
}

export function TargetView({target, onHit}: TargetViewProps) {
  const isBonus = target.kind === 'bonus';
  const hitBoxSize = Math.max(target.size + 14, 68);
  const ringRadius = target.size / 2 + 4;
  const svgSize = target.size + 14;
  const circumference = 2 * Math.PI * ringRadius;

  const handlePointerDown = (e: PointerEvent<HTMLButtonElement>) => {
    e.stopPropagation();
    e.preventDefault();
    onHit(target, e.clientX, e.clientY);
  };

  const containerStyle: CSSProperties = {
    left: `${target.x}px`,
    top: `${target.y}px`,
    width: `${hitBoxSize}px`,
    height: `${hitBoxSize}px`,
  };

  const ringStyle: CSSProperties = {
    strokeDasharray: `${circumference}`,
    ['--ring-circumference' as string]: `${circumference}`,
    animation: `target-ring-drain ${target.lifetimeMs}ms linear forwards`,
  };

  return (
    <button
      type="button"
      onPointerDown={handlePointerDown}
      aria-label={isBonus ? 'Bonus gold target worth 3 points' : `Target worth ${target.points} points`}
      style={containerStyle}
      className="absolute z-10 flex -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full cursor-pointer touch-game-surface focus:outline-none focus-visible:ring-2 focus-visible:ring-white/80 active:scale-90 transition-transform duration-75"
    >
      {/* Radial countdown ring showing remaining target time */}
      <svg
        width={svgSize}
        height={svgSize}
        viewBox={`0 0 ${svgSize} ${svgSize}`}
        className="pointer-events-none absolute inset-0 m-auto -rotate-90"
        aria-hidden="true"
      >
        <circle
          cx={svgSize / 2}
          cy={svgSize / 2}
          r={ringRadius}
          fill="none"
          stroke="rgba(255,255,255,0.16)"
          strokeWidth={3}
        />
        <circle
          cx={svgSize / 2}
          cy={svgSize / 2}
          r={ringRadius}
          fill="none"
          stroke={target.palette.ring}
          strokeWidth={3.25}
          strokeLinecap="round"
          style={ringStyle}
        />
      </svg>

      {/* Crisp concentric arcade target disc */}
      <span
        className="pointer-events-none relative flex items-center justify-center rounded-full shadow-[0_10px_28px_rgba(0,0,0,0.45)] animate-target-pop"
        style={{
          width: `${target.size}px`,
          height: `${target.size}px`,
          backgroundColor: target.palette.outer,
        }}
      >
        <span
          className="flex items-center justify-center rounded-full"
          style={{
            width: `${Math.round(target.size * 0.68)}px`,
            height: `${Math.round(target.size * 0.68)}px`,
            backgroundColor: target.palette.middle,
          }}
        >
          <span
            className="flex items-center justify-center rounded-full"
            style={{
              width: `${Math.round(target.size * 0.4)}px`,
              height: `${Math.round(target.size * 0.4)}px`,
              backgroundColor: target.palette.core,
            }}
          >
            {isBonus ? (
              <Star
                className="text-white fill-white"
                style={{
                  width: `${Math.max(12, Math.round(target.size * 0.24))}px`,
                  height: `${Math.max(12, Math.round(target.size * 0.24))}px`,
                }}
                aria-hidden="true"
              />
            ) : (
              <span
                className="rounded-full bg-white"
                style={{
                  width: `${Math.max(6, Math.round(target.size * 0.14))}px`,
                  height: `${Math.max(6, Math.round(target.size * 0.14))}px`,
                }}
              />
            )}
          </span>
        </span>
      </span>
    </button>
  );
}
