(() => {
  /* ==========================================================================
     SVGV Interactive Engine & Bilingual System
     ========================================================================== */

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

  const I18N = {
    en: {
      langBtn: 'العربية',
      navCapabilities: 'Capabilities',
      navScreens: 'Screens',
      navEngine: 'SVG Engine',
      navPrivacy: 'Privacy',
      navGetStarted: 'Get Started',
      eyebrow: 'Android • Permanent Dark Mode',
      heroTitle: 'Inspect every <em>path</em>, curve, and frame.',
      heroCopy: 'A calm, matte-dark Android viewer built solely for local SVG files. Open vectors from device storage, play animated graphics, zoom up to 16×, and check transparency without leaving offline privacy behind.',
      btnDownload: 'Download APK',
      btnStart: 'Start Using SVGV',
      btnExplore: 'Explore Engine',
      specPermsLabel: 'Permissions',
      specPermsVal: 'Zero storage access',
      specPlaybackLabel: 'Playback',
      specPlaybackVal: 'Static & Animated',
      specNetLabel: 'Network',
      specNetVal: '100% Offline',
      uploadBtn: '+ Try local .svg',
      capTitle: 'Designed for one job, refined down to the pixel.',
      capLead: 'No bloated file-manager clutter, no editing toolbars, and no distracting light flashes.',
      c1Title: 'Fluid Zoom & Transparency',
      c1Text: 'Pinch smoothly up to 16×, double-tap to inspect sharp curves, and switch between calibrated dark and checkerboard backdrops.',
      c2Title: 'Animated Vector Playback',
      c2Text: 'Plays SMIL and CSS-animated SVG files directly in the viewer with an instant Play/Pause toggle whenever motion is present.',
      c3Title: 'Folder & File Indexing',
      c3Text: 'Open single files or link local folders with real vector previews, recent history, favorites pinning, and quick sorting.',
      c4Title: 'Instant Name Filtering',
      c4Text: 'Jump straight to any indexed SVG by name with keyboard-first search and immediate visual thumbnails.',
      c5Title: 'Built-in File Inspector',
      c5Text: 'Check exact file size, declared dimensions, viewBox, aspect ratio, vector node count, and playback status in one sheet.',
      c6Title: 'Open From Anywhere',
      c6Text: 'Tap any .svg file in your Android file manager or share sheet to launch it directly into the viewer.',
      screensTitle: 'Authentic Android Screenshots',
      screensLead: 'Real captures from the actual Android application running in permanent dark mode.',
      sc1Title: 'Library & Folders',
      sc1Desc: 'Manage indexed files and linked directories.',
      sc2Title: 'Precision 16× Viewer',
      sc2Desc: 'Pinch-to-zoom with floating control pill.',
      sc3Title: 'Metadata Inspector',
      sc3Desc: 'Slide-up sheet with technical XML metrics.',
      sc4Title: 'Real-time Search',
      sc4Desc: 'Fast query matching with highlighted names.',
      artTitle: 'Precision in Motion',
      artCopy: 'SVGV represents vector graphics as they were meant to be explored: clean coordinate geometry, articulated Bézier curves, and smooth responsive playback.',
      engineTitle: 'Multi-Layered Vector Engine',
      engineLead: 'Designed for accuracy, memory safety, and complete offline protection.',
      thCapability: 'Capability',
      thStatus: 'Status',
      thNotes: 'Engine Details',
      statusSupported: 'Supported',
      statusBlocked: 'Blocked & Stripped',
      row1Notes: 'Rendered with hardware anti-aliasing via AndroidSVG',
      row2Notes: 'Full linear & radial support across fills and strokes',
      row3Notes: 'Handled cleanly on native Android Canvas',
      row4Notes: 'Executed inside hardened, JS-disabled container',
      row5Notes: 'Sanitized and preserved for 60 FPS motion',
      row6Notes: 'Neutralized before parsing to prevent XSS attacks',
      row7Notes: 'External resource calls return 403 Forbidden',
      privTitle: 'Your files never leave your phone.',
      privLead: 'SVG files can contain embedded scripts or remote links. SVGV neutralizes active markup and blocks external requests before rendering a single pixel.',
      rowStorageLabel: 'Storage Model',
      rowStorageVal: 'Android System Picker Only',
      rowPermsLabel: 'Broad Media Permissions',
      rowPermsVal: 'None Requested',
      rowExtLabel: 'External URLs & Scripts',
      rowExtVal: 'Stripped & Blocked',
      rowCompLabel: 'Compatibility',
      rowCompVal: 'Android 7.0+ (API 24+)',
      stepTitle: 'Ready in three steps.',
      step1Title: 'Download or Build',
      step1Text: 'Download the signed APK from GitHub Releases, or build locally with the Gradle wrapper.',
      step2Title: 'Open an SVG or Link a Folder',
      step2Text: 'Use the floating action button to open any .svg file or keep a folder synced in your local library.',
      step3Title: 'Inspect & Zoom',
      step3Text: 'Pinch to zoom up to 16×, toggle checkerboard transparency, and pause or play animated vectors.',
      footerTagline: 'SVGV — Permanent Dark Mode Vector Browser for Android',
      footerOffline: 'Built for offline local inspection • Apache 2.0 License',
      infoTitle: 'File Information',
      infoName: 'File name',
      infoSize: 'File size',
      infoDims: 'Dimensions',
      infoViewBox: 'ViewBox',
      infoNodes: 'Vector nodes',
      infoPlayback: 'Playback',
      infoPrivacy: 'Privacy',
      infoPrivacyVal: 'Local only'
    },
    ar: {
      langBtn: 'English',
      navCapabilities: 'المميزات',
      navScreens: 'الشاشات',
      navEngine: 'محرك SVG',
      navPrivacy: 'الخصوصية',
      navGetStarted: 'ابدأ الآن',
      eyebrow: 'أندرويد • نمط داكن دائم',
      heroTitle: 'افحص كل <em>مسار</em>، ومنحنى، وإطار بدقة.',
      heroCopy: 'عارض أندرويد هادئ بنمط داكن فاحم، مخصص لملفات SVG المحلية. افتح الرسوميات الشعاعية من جهازك، وشغّل الحركات، وكبّر حتى 16 ضعفاً، وافحص الشفافية دون التنازل عن الخصوصية دون إنترنت.',
      btnDownload: 'حمّل التطبيق',
      btnStart: 'ابدأ استخدام SVGV',
      btnExplore: 'استكشف المحرك',
      specPermsLabel: 'الأذونات',
      specPermsVal: 'صفر أذونات تخزين',
      specPlaybackLabel: 'التشغيل',
      specPlaybackVal: 'ثابت ومتحرك',
      specNetLabel: 'الشبكة',
      specNetVal: '100% دون إنترنت',
      uploadBtn: '+ جرّب ملف .svg محلي',
      capTitle: 'مُصمم لمهمة واحدة، ومُتقن حتى أدق بكسل.',
      capLead: 'بلا فوضى مديري الملفات العامة، وبلا أشرطة تعديل مزعجة، وبلا ومضات بيضاء ساطعة.',
      c1Title: 'تكبير ناعم وفحص الشفافية',
      c1Text: 'تكبير تدريجي حتى 16×، نقر مزدوج لتركيز المنحنيات، وتبديل فوري بين الخلفية الداكنة وخلفية المربعات.',
      c2Title: 'تشغيل الرسوميات المتحركة',
      c2Text: 'تشغيل مباشر لحركات SMIL و CSS مع زر إيقاف وتشغيل فوري عند وجود حركة داخل الملف.',
      c3Title: 'فهرسة المجلدات والملفات',
      c3Text: 'فتح ملفات مفردة أو ربط مجلدات كاملة مع معاينات مصغرة حقيقية وسجل للملفات الأخيرة والمفضلة.',
      c4Title: 'بحث فوري بالاسم',
      c4Text: 'انتقل مباشرة لأي ملف مفهرس بالاسم مع بحث فوري من لوحة المفاتيح ومعاينات بصرية سريعة.',
      c5Title: 'فاحص بيانات مدمج',
      c5Text: 'تحقق من الحجم، الأبعاد المحددة، الـ viewBox، نسبة الأبعاد، عدد العقد، وحالة الحركة بلمسة واحدة.',
      c6Title: 'فتح من أي تطبيق',
      c6Text: 'انقر على أي ملف .svg في مدير ملفات أندرويد أو عبر قائمة المشاركة ليفتح مباشرة داخل العارض.',
      screensTitle: 'شاشات حقيقية من تطبيق أندرويد',
      screensLead: 'لقطات حقيقية من التطبيق الفعلي وهو يعمل بالنمط الداكن الدائم على نظام أندرويد.',
      sc1Title: 'المكتبة والمجلدات',
      sc1Desc: 'إدارة الملفات المفهرسة والمجلدات المرتبطة.',
      sc2Title: 'عارض بدقة تكبير 16×',
      sc2Desc: 'تكبير ناعم مع شريط تحكم عائم مريح.',
      sc3Title: 'فاحص البيانات التقنية',
      sc3Desc: 'بطاقة منبثقة تفحص مواصفات ملف الـ XML.',
      sc4Title: 'البحث الفوري بالاسم',
      sc4Desc: 'تصفية سريعة مع إبراز الاسم المطابق.',
      artTitle: 'الدقة في الحركة',
      artCopy: 'يُقدم تطبيق SVGV الرسوميات الشعاعية كما ينبغي استكشافها: إحداثيات هندسية نقية، ومنحنيات بيزييه متقنة، وتشغيل حركي سلس وسريع.',
      engineTitle: 'معمارية معالجة شعاعية متعددة الطبقات',
      engineLead: 'مُصممة للدقة الفائقة، وأمان الذاكرة، والحماية التامة دون اتصال بالإنترنت.',
      thCapability: 'القدرة البرمجية',
      thStatus: 'الحالة',
      thNotes: 'تفاصيل المحرك',
      statusSupported: 'مدعوم بالكامل',
      statusBlocked: 'محظور ومحذوف',
      row1Notes: 'رسم مباشر مع تنعيم الحواف العتادي عبر AndroidSVG',
      row2Notes: 'دعم كامل للتدرجات الخطية والدائرية على التعبئة والحدود',
      row3Notes: 'معالجة دقيقة على كانفاس أندرويد الأصلي',
      row4Notes: 'تشغيل آمن في بيئة معزولة دون جافاسكريبت',
      row5Notes: 'تنقية القواعد وتشغيلها بسرعة 60 إطاراً في الثانية',
      row6Notes: 'حذف الأكواد قبل المعالجة لحماية الجهاز من هجمات XSS',
      row7Notes: 'أي استدعاء لشبكة خارجية يُحظر برمز 403 Forbidden',
      privTitle: 'ملفاتك لا تغادر هاتفك إطلاقاً.',
      privLead: 'يمكن لملفات SVG أن تحتوي على أكواد خبيثة أو روابط خارجية. يقوم SVGV بتجريد الأكواد وحظر الطلبات قبل رسم أي بكسل.',
      rowStorageLabel: 'نموذج الوصول للتخزين',
      rowStorageVal: 'منتقي نظام أندرويد الرسمي فقط',
      rowPermsLabel: 'أذونات الوسائط الشاملة',
      rowPermsVal: 'لا يطلب أي أذونات تخزين',
      rowExtLabel: 'الروابط الخارجية والأكواد',
      rowExtVal: 'تُحذف وتُحظر تماماً',
      rowCompLabel: 'التوافقية',
      rowCompVal: 'أندرويد 7.0 وأحدث (API 24+)',
      stepTitle: 'جاهز للاستخدام في 3 خطوات.',
      step1Title: 'التحميل أو البناء',
      step1Text: 'حمّل ملف الـ APK الموقّع من صفحة الإصدارات، أو ابنه محلياً عبر أداة Gradle.',
      step2Title: 'افتح ملفاً أو اربط مجلداً',
      step2Text: 'استخدم الزر العائم لفتح أي ملف .svg أو مزامنة مجلد محلي بالكامل داخل مكتبتك.',
      step3Title: 'افحص وكبّر بحرية',
      step3Text: 'كبّر حتى 16×، بدّل خلفية المربعات لفحص الشفافية، وشغّل الحركات أو أوقفها مؤقتاً.',
      footerTagline: 'SVGV — عارض ومستكشف ملفات SVG بالنمط الداكن لأندرويد',
      footerOffline: 'صُمم للفحص والاستعراض المحلي دون إنترنت • رخصة Apache 2.0',
      infoTitle: 'معلومات الملف',
      infoName: 'اسم الملف',
      infoSize: 'حجم الملف',
      infoDims: 'الأبعاد',
      infoViewBox: 'ViewBox',
      infoNodes: 'العقد الشعاعية',
      infoPlayback: 'التشغيل',
      infoPrivacy: 'الخصوصية',
      infoPrivacyVal: 'محلي فقط'
    }
  };

  const state = {
    lang: localStorage.getItem('svgv_lang') || 'en',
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

  // DOM Elements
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
  const langToggleBtn = document.getElementById('lang-toggle-btn');

  const infoFields = {
    name: document.getElementById('info-name'),
    size: document.getElementById('info-size'),
    dimensions: document.getElementById('info-dimensions'),
    viewbox: document.getElementById('info-viewbox'),
    nodes: document.getElementById('info-nodes'),
    playback: document.getElementById('info-playback')
  };

  // Screenshot Lightbox Elements
  const lightboxModal = document.getElementById('lightbox-modal');
  const lightboxImg = document.getElementById('lightbox-img');
  const lightboxTitle = document.getElementById('lightbox-title');
  const lightboxClose = document.getElementById('lightbox-close');
  const screenCards = Array.from(document.querySelectorAll('.screen-card'));

  function setLanguage(targetLang) {
    state.lang = targetLang === 'ar' ? 'ar' : 'en';
    localStorage.setItem('svgv_lang', state.lang);

    const isAr = state.lang === 'ar';
    document.documentElement.lang = state.lang;
    document.documentElement.dir = isAr ? 'rtl' : 'ltr';

    const t = I18N[state.lang];

    // Update all elements with data-i18n
    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.getAttribute('data-i18n');
      if (t[key]) {
        el.innerHTML = t[key];
      }
    });

    if (langToggleBtn) {
      langToggleBtn.textContent = t.langBtn;
      langToggleBtn.setAttribute('aria-label', isAr ? 'Switch to English' : 'التحويل إلى العربية');
    }

    // Refresh active stage labels
    updateControls();
  }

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

    const t = I18N[state.lang];
    const animatedLabel = state.playing
      ? (state.lang === 'ar' ? '• متحرك' : '• Animated')
      : (state.lang === 'ar' ? '• متوقف' : '• Paused');

    animBadgeEl.textContent = animatedLabel;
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
    infoFields.playback.textContent = meta.animated
      ? (state.lang === 'ar' ? 'متحرك' : 'Animated')
      : (state.lang === 'ar' ? 'ثابت' : 'Static');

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

  // Sample tab clicks
  sampleButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const key = btn.getAttribute('data-sample');
      if (!SAMPLES[key]) return;
      sampleButtons.forEach((b) => b.setAttribute('aria-pressed', String(b === btn)));
      loadVector(SAMPLES[key]);
    });
  });

  // Local file upload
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

  // Zoom / Pan controls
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

  // Language switcher button
  if (langToggleBtn) {
    langToggleBtn.addEventListener('click', () => {
      setLanguage(state.lang === 'en' ? 'ar' : 'en');
    });
  }

  // Screenshot Lightbox Modal
  screenCards.forEach((card) => {
    card.addEventListener('click', () => {
      const img = card.querySelector('img');
      const title = card.querySelector('h3');
      if (!img || !lightboxModal) return;
      lightboxImg.src = img.src;
      lightboxImg.alt = img.alt;
      lightboxTitle.textContent = title ? title.textContent : '';
      lightboxModal.hidden = false;
      document.body.style.overflow = 'hidden';
    });
  });

  function closeLightbox() {
    if (!lightboxModal) return;
    lightboxModal.hidden = true;
    document.body.style.overflow = '';
  }

  if (lightboxClose) lightboxClose.addEventListener('click', closeLightbox);
  if (lightboxModal) {
    lightboxModal.addEventListener('click', (e) => {
      if (e.target === lightboxModal) closeLightbox();
    });
  }
  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && lightboxModal && !lightboxModal.hidden) {
      closeLightbox();
    }
  });

  // Initialize Language & Vector
  setLanguage(state.lang);
  loadVector(SAMPLES.orbital);
})();
