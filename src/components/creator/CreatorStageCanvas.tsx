import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  measureLayerLocalBox,
  renderProjectToCanvas,
  type LocalBox,
} from '../../canvas/designRenderer';
import { preloadProjectAssets } from '../../data/designProjectsStore';
import { getCanvasRatioMeta, type DesignLayer, type DesignProject } from '../../types/design';

const SNAP_CENTER_THRESHOLD = 0.014;

function toLocalCoordinates(
  px: number,
  py: number,
  cx: number,
  cy: number,
  rotationDeg: number,
  scale: number,
): [number, number] {
  const dx = px - cx;
  const dy = py - cy;
  const rad = (-rotationDeg * Math.PI) / 180;
  const cos = Math.cos(rad);
  const sin = Math.sin(rad);
  const safeScale = Math.max(0.25, scale);
  return [(dx * cos - dy * sin) / safeScale, (dx * sin + dy * cos) / safeScale];
}

function toCanvasCoordinates(
  lx: number,
  ly: number,
  cx: number,
  cy: number,
  rotationDeg: number,
  scale: number,
): [number, number] {
  const rad = (rotationDeg * Math.PI) / 180;
  const cos = Math.cos(rad);
  const sin = Math.sin(rad);
  const sx = lx * scale;
  const sy = ly * scale;
  return [cx + sx * cos - sy * sin, cy + sx * sin + sy * cos];
}

type DragMode =
  | { kind: 'NONE' }
  | { kind: 'PAN'; startClientX: number; startClientY: number; startPanX: number; startPanY: number }
  | { kind: 'MOVE'; layerId: string; offsetX: number; offsetY: number }
  | { kind: 'RESIZE'; layerId: string; startDist: number; initialScale: number }
  | { kind: 'ROTATE'; layerId: string };

export const CreatorStageCanvas: React.FC<{
  project: DesignProject;
  selectedLayerId: string | null;
  showGrid: boolean;
  zoom: number;
  panMode: boolean;
  onSelectLayer: (layerId: string | null) => void;
  onBeginDragGesture: () => void;
  onUpdateLayerLive: (layerId: string, updater: (layer: DesignLayer) => DesignLayer) => void;
  onCommitDragGesture: () => void;
  onDoubleClickTextLayer: (layerId: string) => void;
}> = ({
  project,
  selectedLayerId,
  showGrid,
  zoom,
  panMode,
  onSelectLayer,
  onBeginDragGesture,
  onUpdateLayerLive,
  onCommitDragGesture,
  onDoubleClickTextLayer,
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const dragRef = useRef<DragMode>({ kind: 'NONE' });
  const [pan, setPan] = useState({ x: 0, y: 0 });
  const [snapState, setSnapState] = useState({ x: false, y: false });
  const [assetsNonce, setAssetsNonce] = useState(0);
  const [selectedBox, setSelectedBox] = useState<{
    cx: number;
    cy: number;
    box: LocalBox;
    layer: DesignLayer;
  } | null>(null);

  const previewScale = 0.65;
  const ratioMeta = getCanvasRatioMeta(project.canvasRatio);
  const canvasW = Math.max(240, Math.round(ratioMeta.widthPx * previewScale));
  const canvasH = Math.max(240, Math.round(ratioMeta.heightPx * previewScale));
  const s = canvasW / ratioMeta.widthPx;

  useEffect(() => {
    if (zoom <= 1.02 && (pan.x !== 0 || pan.y !== 0)) {
      setPan({ x: 0, y: 0 });
    }
  }, [zoom, pan.x, pan.y]);

  const assetDepKey = useMemo(() => {
    const imgs = project.layers
      .filter((l) => l.type === 'IMAGE')
      .map((l) => (l.type === 'IMAGE' ? l.localPath : ''))
      .join('|');
    return `${project.background.imageLocalPath ?? ''}|${imgs}`;
  }, [project.background.imageLocalPath, project.layers]);

  useEffect(() => {
    let active = true;
    preloadProjectAssets(project).then(() => {
      if (active) setAssetsNonce((n) => n + 1);
    });
    return () => {
      active = false;
    };
  }, [assetDepKey, project]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    renderProjectToCanvas(canvas, project, previewScale);

    const ctx = canvas.getContext('2d');
    const selected = project.layers.find((l) => l.id === selectedLayerId && l.isVisible);
    if (ctx && selected) {
      const box = measureLayerLocalBox(ctx, selected, canvasW, canvasH, s);
      setSelectedBox({
        cx: selected.xFraction * canvasW,
        cy: selected.yFraction * canvasH,
        box,
        layer: selected,
      });
    } else {
      setSelectedBox(null);
    }
  }, [project, selectedLayerId, assetsNonce, canvasW, canvasH, s]);

  const clientToCanvas = (clientX: number, clientY: number): [number, number] | null => {
    const canvas = canvasRef.current;
    if (!canvas) return null;
    const rect = canvas.getBoundingClientRect();
    if (rect.width <= 0 || rect.height <= 0) return null;
    return [
      ((clientX - rect.left) / rect.width) * canvasW,
      ((clientY - rect.top) / rect.height) * canvasH,
    ];
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId);

    if (panMode) {
      dragRef.current = {
        kind: 'PAN',
        startClientX: e.clientX,
        startClientY: e.clientY,
        startPanX: pan.x,
        startPanY: pan.y,
      };
      return;
    }

    const pt = clientToCanvas(e.clientX, e.clientY);
    if (!pt) return;
    const [px, py] = pt;
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;

    // 1. Check handles on currently selected unlocked layer
    if (selectedBox && !selectedBox.layer.isLocked) {
      const { cx, cy, box, layer } = selectedBox;
      const [rotX, rotY] = toCanvasCoordinates(0, box.top - 36 * s, cx, cy, layer.rotationDeg, layer.scale);
      if (Math.hypot(px - rotX, py - rotY) <= 24 * s) {
        onBeginDragGesture();
        dragRef.current = { kind: 'ROTATE', layerId: layer.id };
        return;
      }
      const [resX, resY] = toCanvasCoordinates(box.right, box.bottom, cx, cy, layer.rotationDeg, layer.scale);
      if (Math.hypot(px - resX, py - resY) <= 24 * s) {
        const dist = Math.max(12, Math.hypot(px - cx, py - cy));
        onBeginDragGesture();
        dragRef.current = {
          kind: 'RESIZE',
          layerId: layer.id,
          startDist: dist,
          initialScale: layer.scale,
        };
        return;
      }
    }

    // 2. Hit test visible layers top-to-bottom
    const reversed = [...project.layers].reverse();
    let hitLayer: DesignLayer | null = null;
    for (const layer of reversed) {
      if (!layer.isVisible) continue;
      const cx = layer.xFraction * canvasW;
      const cy = layer.yFraction * canvasH;
      const [lx, ly] = toLocalCoordinates(px, py, cx, cy, layer.rotationDeg, layer.scale);
      const box = measureLayerLocalBox(ctx, layer, canvasW, canvasH, s);
      const pad = 16 * s;
      if (lx >= box.left - pad && lx <= box.right + pad && ly >= box.top - pad && ly <= box.bottom + pad) {
        hitLayer = layer;
        break;
      }
    }

    if (hitLayer) {
      onSelectLayer(hitLayer.id);
      if (!hitLayer.isLocked) {
        onBeginDragGesture();
        dragRef.current = {
          kind: 'MOVE',
          layerId: hitLayer.id,
          offsetX: hitLayer.xFraction * canvasW - px,
          offsetY: hitLayer.yFraction * canvasH - py,
        };
      }
    } else {
      onSelectLayer(null);
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const mode = dragRef.current;
    if (mode.kind === 'NONE') return;

    if (mode.kind === 'PAN') {
      setPan({
        x: mode.startPanX + (e.clientX - mode.startClientX),
        y: mode.startPanY + (e.clientY - mode.startClientY),
      });
      return;
    }

    const pt = clientToCanvas(e.clientX, e.clientY);
    if (!pt) return;
    const [px, py] = pt;

    if (mode.kind === 'MOVE') {
      let nextX = Math.max(0.03, Math.min(0.97, (px + mode.offsetX) / canvasW));
      let nextY = Math.max(0.03, Math.min(0.97, (py + mode.offsetY) / canvasH));
      const snapX = Math.abs(nextX - 0.5) <= SNAP_CENTER_THRESHOLD;
      const snapY = Math.abs(nextY - 0.5) <= SNAP_CENTER_THRESHOLD;
      if (snapX) nextX = 0.5;
      if (snapY) nextY = 0.5;
      setSnapState({ x: snapX, y: snapY });
      onUpdateLayerLive(mode.layerId, (l) => ({ ...l, xFraction: nextX, yFraction: nextY }));
      return;
    }

    const layer = project.layers.find((l) => l.id === mode.layerId);
    if (!layer) return;
    const cx = layer.xFraction * canvasW;
    const cy = layer.yFraction * canvasH;

    if (mode.kind === 'RESIZE') {
      const dist = Math.max(10, Math.hypot(px - cx, py - cy));
      const nextScale = Math.max(0.28, Math.min(3.5, mode.initialScale * (dist / mode.startDist)));
      onUpdateLayerLive(mode.layerId, (l) => ({ ...l, scale: nextScale }));
    } else if (mode.kind === 'ROTATE') {
      let deg = (Math.atan2(py - cy, px - cx) * 180) / Math.PI + 90;
      if (Math.abs(deg) < 4) deg = 0;
      onUpdateLayerLive(mode.layerId, (l) => ({ ...l, rotationDeg: deg }));
    }
  };

  const handlePointerUp = () => {
    const mode = dragRef.current;
    dragRef.current = { kind: 'NONE' };
    setSnapState({ x: false, y: false });
    if (mode.kind === 'MOVE' || mode.kind === 'RESIZE' || mode.kind === 'ROTATE') {
      onCommitDragGesture();
    }
  };

  const handleDoubleClick = (e: React.MouseEvent<HTMLDivElement>) => {
    if (panMode) return;
    const pt = clientToCanvas(e.clientX, e.clientY);
    const ctx = canvasRef.current?.getContext('2d');
    if (!pt || !ctx) return;
    const [px, py] = pt;
    const reversed = [...project.layers].reverse();
    for (const layer of reversed) {
      if (!layer.isVisible || layer.type !== 'TEXT') continue;
      const [lx, ly] = toLocalCoordinates(
        px,
        py,
        layer.xFraction * canvasW,
        layer.yFraction * canvasH,
        layer.rotationDeg,
        layer.scale,
      );
      const box = measureLayerLocalBox(ctx, layer, canvasW, canvasH, s);
      if (lx >= box.left && lx <= box.right && ly >= box.top && ly <= box.bottom) {
        onDoubleClickTextLayer(layer.id);
        break;
      }
    }
  };

  // Overlay handle positions in canvas coords
  let hudElements: React.ReactNode = null;
  if (selectedBox) {
    const { cx, cy, box, layer } = selectedBox;
    const corners = [
      toCanvasCoordinates(box.left, box.top, cx, cy, layer.rotationDeg, layer.scale),
      toCanvasCoordinates(box.right, box.top, cx, cy, layer.rotationDeg, layer.scale),
      toCanvasCoordinates(box.right, box.bottom, cx, cy, layer.rotationDeg, layer.scale),
      toCanvasCoordinates(box.left, box.bottom, cx, cy, layer.rotationDeg, layer.scale),
    ];
    const [topMidX, topMidY] = toCanvasCoordinates(0, box.top, cx, cy, layer.rotationDeg, layer.scale);
    const [rotX, rotY] = toCanvasCoordinates(0, box.top - 36 * s, cx, cy, layer.rotationDeg, layer.scale);
    const [resX, resY] = corners[2];
    const strokeCol = layer.isLocked ? '#BA1A1A' : '#E3BE4B';

    hudElements = (
      <g>
        <polygon
          points={corners.map(([x, y]) => `${x},${y}`).join(' ')}
          fill="none"
          stroke={strokeCol}
          strokeWidth={Math.max(1.5, 2.2 * s)}
          strokeDasharray={layer.isLocked ? '6 4' : undefined}
        />
        {!layer.isLocked && (
          <>
            <line
              x1={topMidX}
              y1={topMidY}
              x2={rotX}
              y2={rotY}
              stroke={strokeCol}
              strokeWidth={Math.max(1.5, 2 * s)}
            />
            <circle
              cx={rotX}
              cy={rotY}
              r={10 * s}
              fill="#14110F"
              stroke="#E3BE4B"
              strokeWidth={2 * s}
            />
            <circle
              cx={resX}
              cy={resY}
              r={10 * s}
              fill="#9E1B1E"
              stroke="#FFFFFF"
              strokeWidth={2 * s}
            />
          </>
        )}
      </g>
    );
  }

  return (
    <div className="relative w-full h-[360px] sm:h-[430px] rounded-3xl bg-[#14110F] border border-[#3F352E] overflow-hidden flex items-center justify-center p-4 select-none">
      <div
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
        onDoubleClick={handleDoubleClick}
        className={`relative max-h-full max-w-full touch-none shadow-2xl ${
          panMode ? 'cursor-grab active:cursor-grabbing' : 'cursor-default'
        }`}
        style={{
          aspectRatio: `${canvasW} / ${canvasH}`,
          transform: `translate(${pan.x}px, ${pan.y}px) scale(${zoom})`,
          transformOrigin: 'center center',
        }}
      >
        <canvas
          ref={canvasRef}
          className="block w-full h-full rounded-lg bg-white"
        />

        {/* Crisp Vector HUD Overlay */}
        <svg
          viewBox={`0 0 ${canvasW} ${canvasH}`}
          className="pointer-events-none absolute inset-0 w-full h-full"
        >
          {showGrid && (
            <g stroke="rgba(255,255,255,0.28)" strokeWidth={1}>
              <line x1={canvasW / 3} y1={0} x2={canvasW / 3} y2={canvasH} />
              <line x1={(canvasW * 2) / 3} y1={0} x2={(canvasW * 2) / 3} y2={canvasH} />
              <line x1={0} y1={canvasH / 3} x2={canvasW} y2={canvasH / 3} />
              <line x1={0} y1={(canvasH * 2) / 3} x2={canvasW} y2={(canvasH * 2) / 3} />
            </g>
          )}
          {snapState.x && (
            <line x1={canvasW / 2} y1={0} x2={canvasW / 2} y2={canvasH} stroke="#E3BE4B" strokeWidth={1.6} />
          )}
          {snapState.y && (
            <line x1={0} y1={canvasH / 2} x2={canvasW} y2={canvasH / 2} stroke="#E3BE4B" strokeWidth={1.6} />
          )}
          {hudElements}
        </svg>
      </div>
    </div>
  );
};
