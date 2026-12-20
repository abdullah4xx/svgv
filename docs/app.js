(() => {
  const SAMPLES = {
    orbital: {
      name: 'orbital-beacon.svg',
      size: '1.4 KB',
      dimensions: '240 × 240',
      viewBox: '0 0 240 240',
      nodes: 11,
      animated: true,
      svg: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240">
        <defs>
          <radialGradient id="beaconGlow" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stop-color="#D0F36A" stop-opacity="0.28"/>
            <stop offset="100%" stop-color="#D0F36A" stop-opacity="0"/>
          </radialGradient>
        </defs>
        <circle cx="120" cy="120" r="96" fill="url(#beaconGlow)"/>
        <circle cx="120" cy="120" r="78" fill="none" stroke="#393C34" stroke-width="1.5" stroke-dasharray="6 6">
          <animateTransform attributeName="transform" type="rotate" from="0 120 120" to="360 120 120" dur="18s" repeatCount="indefinite"/>
        </circle>
        <circle cx="120" cy="120" r="52" fill="none" stroke="#53574B" stroke-width="1.5"/>
        <path d="M120 42 L198 120 L120 198 L42 120 Z" fill="none" stroke="#D0F36A" stroke-width="2.5" stroke-linejoin="round"/>
        <path d="M84 140 C102 90, 138 150, 156 100" fill="none" stroke="#F2F3EE" stroke-width="3" stroke-linecap="round"/>
        <circle cx="84" cy="140" r="4.5" fill="#F2F3EE"/>
        <circle cx="156" cy="100" r="4.5" fill="#D0F36A"/>
        <g>
          <circle cx="120" cy="42" r="5.5" fill="#D0F36A">
            <animate attributeName="r" values="4.5;7;4.5" dur="2.2s" repeatCount="indefinite"/>
          </circle>
          <animateTransform attributeName="transform" type="rotate" from="0 120 120" to="360 120 120" dur="7s" repeatCount="indefinite"/>
        </g>
      </svg>`
    },
    crest: {
      name: 'bezier-crest.svg',
      size: '1.1 KB',
      dimensions: '240 × 240',
      viewBox: '0 0 240 240',
      nodes: 9,
      animated: false,
      svg: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240">
        <rect x="34" y="34" width="172" height="172" rx="38" fill="#1F211C" stroke="#393C34" stroke-width="2"/>
        <path d="M120 58 L178 92 L178 148 L120 182 L62 148 L62 92 Z" fill="none" stroke="#D0F36A" stroke-width="3" stroke-linejoin="round"/>
        <path d="M86 138 C100 84, 140 156, 154 102" fill="none" stroke="#F2F3EE" stroke-width="4" stroke-linecap="round"/>
        <line x1="86" y1="138" x2="104" y2="92" stroke="#7A7E73" stroke-width="1.5" stroke-dasharray="4 4"/>
        <line x1="154" y1="102" x2="136" y2="148" stroke="#7A7E73" stroke-width="1.5" stroke-dasharray="4 4"/>
        <circle cx="104" cy="92" r="3.5" fill="#7A7E73"/>
        <circle cx="136" cy="148" r="3.5" fill="#7A7E73"/>
        <circle cx="86" cy="138" r="5" fill="#F2F3EE"/>
        <circle cx="154" cy="102" r="5" fill="#D0F36A"/>
      </svg>`
    },
    compass: {
      name: 'vector-dial.svg',
      size: '1.6 KB',
      dimensions: '240 × 240',
      viewBox: '0 0 240 240',
      nodes: 14,
      animated: true,
      svg: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240">
        <circle cx="120" cy="120" r="88" fill="none" stroke="#393C34" stroke-width="2"/>
        <circle cx="120" cy="120" r="68" fill="none" stroke="#4A4E43" stroke-width="1.5" stroke-dasharray="2 8"/>
        <line x1="120" y1="22" x2="120" y2="42" stroke="#D0F36A" stroke-width="2.5" stroke-linecap="round"/>
        <line x1="120" y1="198" x2="120" y2="218" stroke="#7A7E73" stroke-width="2" stroke-linecap="round"/>
        <line x1="22" y1="120" x2="42" y2="120" stroke="#7A7E73" stroke-width="2" stroke-linecap="round"/>
        <line x1="198" y1="120" x2="218" y2="120" stroke="#7A7E73" stroke-width="2" stroke-linecap="round"/>
        <g>
          <polygon points="120,54 132,120 120,108 108,120" fill="#D0F36A"/>
          <polygon points="120,186 132,120 120,132 108,120" fill="#53574B"/>
          <animateTransform attributeName="transform" type="rotate" values="-18 120 120;24 120 120;-18 120 120" dur="5.5s" repeatCount="indefinite" calcMode="spline" keySplines="0.4 0 0.2 1;0.4 0 0.2 1"/>
        </g>
        <circle cx="120" cy="120" r="7" fill="#171815" stroke="#F2F3EE" stroke-width="2.5"/>
      </svg>`
    }
  };

  const state = {
    zoom: 1,
    panX: 0,
    panY: 0,
    checkerboard: false,
    playing: true,
    animated: true,
    infoOpen: false,
    dragging: false,
    dragStartX: 0,
    dragStartY: 0
  };

  const viewport = document.getElementById('stage-viewport');
  const canvasFrame = document.getElementById('stage-canvas-frame');
  const filenameEl = document.getElementById('stage-filename');
  const dimsEl = document.getElementById('stage-dimensions');
  const animBadgeEl = document.getElementById('stage-animated-badge');
  const zoomResetBtn = document.getElementById('btn-zoom-reset');
  const zoomOutBtn = document.getElementById('btn-zoom-out');
  const zoomInBtn = document.getElementById('btn-zoom-in');
  const fitBtn = document.getElementById('btn-fit');
  const playBtn = document.getElementById('btn-play-toggle');
  const bgBtn = document.getElementById('btn-bg-toggle');
  const infoBtn = document.getElementById('btn-info-toggle');
  const infoDrawer = document.getElementById('stage-info-drawer');
  const fileInput = document.getElementById('local-svg-input');
  const sampleButtons = Array.from(document.querySelectorAll('[data-sample]'));

  const infoFields = {
    name: document.getElementById('info-name'),
    size: document.getElementById('info-size'),
    dimensions: document.getElementById('info-dimensions'),
    viewbox: document.getElementById('info-viewbox'),
    nodes: document.getElementById('info-nodes'),
    playback: document.getElementById('info-playback')
  };

  function applyTransform() {
    canvasFrame.style.transform = `translate(${state.panX}px, ${state.panY}px) scale(${state.zoom})`;
    const pct = Math.round(state.zoom * 100);
    zoomResetBtn.textContent = `${pct}%`;
    zoomResetBtn.classList.toggle('is-zoomed', pct !== 100);
  }

  function updateControls() {
    viewport.classList.toggle('is-checkerboard', state.checkerboard);
    bgBtn.classList.toggle('is-active', state.checkerboard);
    bgBtn.setAttribute('aria-pressed', String(state.checkerboard));

    playBtn.hidden = !state.animated;
    animBadgeEl.hidden = !state.animated;
    animBadgeEl.textContent = state.playing ? '• Animated' : '• Paused';
    animBadgeEl.classList.toggle('is-paused', !state.playing);
    playBtn.setAttribute('aria-pressed', String(state.playing));
    playBtn.setAttribute('aria-label', state.playing ? 'Pause animation' : 'Play animation');
    playBtn.innerHTML = state.playing
      ? '<svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><rect x="6" y="5" width="4" height="14" rx="1"/><rect x="14" y="5" width="4" height="14" rx="1"/></svg>'
      : '<svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M8 5.5v13l11-6.5-11-6.5z"/></svg>';

    viewport.classList.toggle('is-paused', state.animated && !state.playing);
    const svgEl = canvasFrame.querySelector('svg');
    if (svgEl && typeof svgEl.pauseAnimations === 'function') {
      if (state.playing) svgEl.unpauseAnimations();
      else svgEl.pauseAnimations();
    }

    infoDrawer.hidden = !state.infoOpen;
    infoBtn.classList.toggle('is-active', state.infoOpen);
    infoBtn.setAttribute('aria-pressed', String(state.infoOpen));
  }

  function loadVector(meta) {
    canvasFrame.innerHTML = meta.svg;
    filenameEl.textContent = meta.name;
    dimsEl.textContent = meta.dimensions;
    state.animated = meta.animated;
    state.playing = true;
    state.zoom = 1;
    state.panX = 0;
    state.panY = 0;

    infoFields.name.textContent = meta.name;
    infoFields.size.textContent = meta.size;
    infoFields.dimensions.textContent = meta.dimensions;
    infoFields.viewbox.textContent = meta.viewBox;
    infoFields.nodes.textContent = String(meta.nodes);
    infoFields.playback.textContent = meta.animated ? 'Animated' : 'Static';

    applyTransform();
    updateControls();
  }

  function sanitizeExternalSvg(rawText, file) {
    const parser = new DOMParser();
    const doc = parser.parseFromString(rawText, 'image/svg+xml');
    const root = doc.documentElement;
    if (!root || root.nodeName.toLowerCase() !== 'svg' || doc.querySelector('parsererror')) {
      return null;
    }

    doc.querySelectorAll('script, foreignObject').forEach((el) => el.remove());
    doc.querySelectorAll('*').forEach((el) => {
      for (const attr of Array.from(el.attributes)) {
        const name = attr.name.toLowerCase();
        const val = attr.value.trim().toLowerCase();
        if (name.startsWith('on')) {
          el.removeAttribute(attr.name);
        } else if (
          (name === 'href' || name === 'xlink:href') &&
          (val.startsWith('javascript:') || val.startsWith('vbscript:') || val.startsWith('http:') || val.startsWith('https:') || val.startsWith('data:text/'))
        ) {
          el.removeAttribute(attr.name);
        }
      }
    });

    const viewBox = root.getAttribute('viewBox') || 'Not specified';
    const w = root.getAttribute('width');
    const h = root.getAttribute('height');
    let dims = 'Scalable';
    if (w && h) {
      dims = `${w.replace(/px/gi, '')} × ${h.replace(/px/gi, '')}`;
    } else if (viewBox !== 'Not specified') {
      const parts = viewBox.trim().split(/[\s,]+/);
      if (parts.length === 4) dims = `${parts[2]} × ${parts[3]}`;
    }

    const isSmil = Boolean(doc.querySelector('animate, animateTransform, animateMotion, animateColor, set'));
    const serialized = new XMLSerializer().serializeToString(root);
    const isCssAnim = /@(-webkit-)?keyframes\b|\banimation(-name|-duration)?\s*:/i.test(serialized);
    const nodes = doc.querySelectorAll('path, circle, rect, ellipse, polygon, polyline, line, text').length;

    return {
      name: file.name,
      size: file.size < 1024 ? `${file.size} B` : `${(file.size / 1024).toFixed(1)} KB`,
      dimensions: dims,
      viewBox,
      nodes,
      animated: isSmil || isCssAnim,
      svg: serialized
    };
  }

  sampleButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const key = btn.getAttribute('data-sample');
      if (!SAMPLES[key]) return;
      sampleButtons.forEach((b) => b.setAttribute('aria-pressed', String(b === btn)));
      loadVector(SAMPLES[key]);
    });
  });

  if (fileInput) {
    const uploadLabel = fileInput.closest('label');
    if (uploadLabel) {
      uploadLabel.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          fileInput.click();
        }
      });
    }
    fileInput.addEventListener('change', (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        const parsed = sanitizeExternalSvg(String(reader.result || ''), file);
        if (parsed) {
          sampleButtons.forEach((b) => b.setAttribute('aria-pressed', 'false'));
          loadVector(parsed);
        }
      };
      reader.readAsText(file);
      fileInput.value = '';
    });
  }

  zoomInBtn.addEventListener('click', () => {
    state.zoom = Math.min(4, +(state.zoom * 1.25).toFixed(2));
    applyTransform();
  });

  zoomOutBtn.addEventListener('click', () => {
    state.zoom = Math.max(0.5, +(state.zoom / 1.25).toFixed(2));
    if (state.zoom <= 1) {
      state.panX = 0;
      state.panY = 0;
    }
    applyTransform();
  });

  const resetView = () => {
    state.zoom = 1;
    state.panX = 0;
    state.panY = 0;
    applyTransform();
  };

  zoomResetBtn.addEventListener('click', resetView);
  fitBtn.addEventListener('click', resetView);

  bgBtn.addEventListener('click', () => {
    state.checkerboard = !state.checkerboard;
    updateControls();
  });

  playBtn.addEventListener('click', () => {
    state.playing = !state.playing;
    updateControls();
  });

  infoBtn.addEventListener('click', () => {
    state.infoOpen = !state.infoOpen;
    updateControls();
  });

  viewport.addEventListener('dblclick', (e) => {
    if (e.target.closest('button')) return;
    if (state.zoom > 1.15) {
      resetView();
    } else {
      state.zoom = 2.25;
      applyTransform();
    }
  });

  viewport.addEventListener('pointerdown', (e) => {
    if (e.target.closest('button') || e.target.closest('.stage-info-drawer')) return;
    state.dragging = true;
    state.dragStartX = e.clientX - state.panX;
    state.dragStartY = e.clientY - state.panY;
    viewport.setPointerCapture(e.pointerId);
  });

  viewport.addEventListener('pointermove', (e) => {
    if (!state.dragging) return;
    state.panX = Math.max(-160, Math.min(160, e.clientX - state.dragStartX));
    state.panY = Math.max(-140, Math.min(140, e.clientY - state.dragStartY));
    applyTransform();
  });

  viewport.addEventListener('pointerup', () => {
    state.dragging = false;
  });

  loadVector(SAMPLES.orbital);
})();
