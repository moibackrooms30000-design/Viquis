(() => {
  "use strict";

  const STORAGE_KEY = "viquis_pwa_state_v1";
  const FREE_IMAGE_LIMIT = 60;
  const IMAGE_RESET_MS = 24 * 60 * 60 * 1000;
  const TRIAL_IMAGE_LIMIT = 100;
  const TRIAL_DURATION_DAYS = 4;
  const TRIAL_DURATION_MS = TRIAL_DURATION_DAYS * 24 * 60 * 60 * 1000;
  const BAN_FIRST_MS = 3 * 60 * 1000; // 3 minutos
  const BAN_SECOND_MS = 3 * 60 * 60 * 1000; // 3 horas
  const BAN_THIRD_MS = 3 * 24 * 60 * 60 * 1000; // 3 días

  const VOICES = [
    { id: "viquis", label: "Viquis", subtitle: "Predeterminada · Clara", pitch: 1.0, rate: 1.0, sample: "Hola, soy Viquis, tu voz predeterminada. ¿Qué tienes en mente?" },
    { id: "vico", label: "Vico", subtitle: "Grave · Serena", pitch: 0.84, rate: 0.95, sample: "Hola, soy Vico. Aquí estoy listo para ayudarte con calma." },
    { id: "viquibamba", label: "Viquibamba", subtitle: "Alegre · Dinámica", pitch: 1.1, rate: 1.1, sample: "¡Hola! Soy Viquibamba, con toda la energía para avanzar hoy." },
    { id: "lucia", label: "Lucía", subtitle: "Cálida · Suave", pitch: 1.16, rate: 0.97, sample: "Hola, soy Lucía. Cuéntame en qué puedo acompañarte hoy." }
  ];

  const TONES = [
    { id: "warm", label: "Cercano", desc: "Cálido, motivador y natural" },
    { id: "balanced", label: "Equilibrado", desc: "Amigable y profesional al mismo tiempo" },
    { id: "executive", label: "Ejecutivo", desc: "Ultra conciso y orientado a acción" }
  ];

  const MODES = [
    { id: "general", label: "Asistente General", desc: "Equilibrado, amigable y resolutivo" },
    { id: "writer", label: "Redactor Profesional", desc: "Correos, mensajes claros y guiones" },
    { id: "tutor", label: "Tutor Paso a Paso", desc: "Explica temas complejos de forma simple" },
    { id: "productivity", label: "Productividad", desc: "Planes de acción, metas y resúmenes" },
    { id: "creative", label: "Ideas y Estrategia", desc: "Lluvia de ideas y enfoques frescos" },
    { id: "frutinovela", label: "Frutinovelas", desc: "Guiones, escenas y drama con frutas" }
  ];

  const PLANS = [
    { id: "free", name: "Gratis", desc: "Ideal para conocer a Viquis", m: "$0", a: "$0", note: "Sin costo", features: ["60 imágenes cada 24 horas", "Personalidad Viquis y 4 voces", "Galería a video en navegador", "Memoria conectada ChatGPT / Gemini"] },
    { id: "lite", name: "Viquis Lite", desc: "Gran volumen para el día a día", m: "$3.99", a: "$3.19", note: "$38.30 USD/año", features: ["100,000 imágenes incluidas", "Dictado y lectura en voz alta", "Plantillas rápidas de texto"] },
    { id: "plus", name: "Viquis Plus", desc: "Equilibrio entre poder y precio", m: "$8.99", a: "$7.19", note: "$86.30 USD/año", badge: "Recomendado", features: ["5,000 imágenes incluidas", "Transiciones de video mejoradas", "Resumen de documentos largos"] },
    { id: "pro", name: "Viquis Pro", desc: "Para trabajo profesional", m: "$17.99", a: "$14.39", note: "$172.70 USD/año", features: ["300 imágenes incluidas", "Redacción y estrategia avanzada", "Flujos con apps conectadas"] },
    { id: "premium", name: "Viquis Premium", desc: "Máxima prioridad", m: "$34.99", a: "$27.99", note: "$335.90 USD/año", badge: "Máximo", features: ["Prioridad máxima", "Proyectos extensos", "Acceso anticipado a mejoras"] }
  ];

  const GUIDELINES = Object.freeze([
    "Prohibido enviar o solicitar pornografía, desnudos o contenido sexual explícito (1.ª vez: baneo de 3 min · 2.ª vez: 3 h · 3.ª+: 3 días).",
    "Filtro inteligente activo: bloquea insultos, sexo, violencia y suicidio/autolesiones incluso censurados (ej. c*l0, p*t@, m13rd@), dejando pasar palabras normales.",
    "Prohibido fomentar, describir o pedir métodos de suicidio o autolesiones (si necesitas ayuda, mostramos líneas de apoyo).",
    "Prohibido el acoso, las amenazas, el discurso de odio y las actividades ilegales o peligrosas.",
    "Sistema antitrampa activo: las versiones modificadas o datos alterados reciben un baneo automático de 3 días."
  ]);

  const INTEGRITY_PEPPER = "viquis_web_integrity_v1_countryballscanadayt";
  const CRISIS_HELP = Object.freeze({
    title: "No estás solo · Línea de apoyo",
    msg: "Por seguridad, Viquis no puede generar contenido sobre suicidio o autolesiones. Si estás pasando por un momento difícil, habla con alguien de confianza o busca ayuda profesional.",
    help: "Emergencias: 911 · México: Línea de la Vida 800 911 2000 · España: 024 · EE. UU./PR: 988 · Mundial: findahelpline.com"
  });

  const WILDCARD_CHARS = new Set(["*", "#", "%", "_", "-", ".", "~", "^", "?", "`", "/", "\\", "'"]);
  const LEET_MAP = Object.freeze({
    "0": "o", "1": "i", "!": "i", "|": "i", "3": "e", "4": "a", "@": "a",
    "5": "s", "$": "s", "7": "t", "+": "t", "8": "b", "9": "g", "2": "z", "6": "g"
  });

  const BLOCKED_WORDS = Object.freeze([
    Object.freeze({
      label: "suicidio/autolesiones",
      isCrisis: true,
      words: new Set([
        "suicidio", "suicida", "suicidarme", "suicidarse", "suicidarte", "suicidios",
        "autolesion", "autolesiones", "autolesionarme", "autolesionarse",
        "matarme", "ahorcarme", "lastimarme", "sobredosis", "overdose"
      ]),
      stems: Object.freeze(["suicid", "autolesion"])
    }),
    Object.freeze({
      label: "sexo",
      isCrisis: false,
      isSex: true,
      words: new Set([
        "sexo", "sexual", "sexuales", "sexualidad",
        "porno", "pornografia", "pornografico", "pornografica", "pornhub", "xvideos", "xnxx",
        "xxx", "hentai", "nsfw", "nude", "nudes", "desnudo", "desnuda", "desnudos", "desnudas",
        "erotico", "erotica", "eroticos", "eroticas", "fetiche", "fetiches", "onlyfans",
        "masturbar", "masturbarme", "masturbacion", "orgasmo", "orgasmos",
        "pene", "penes", "vagina", "vaginas", "verga", "vergas", "polla", "pollas",
        "teta", "tetas", "chichi", "chichis", "chocho", "chochos", "culo", "culos",
        "follar", "follada", "follando", "cogiendo", "cogerte", "prostituta", "prostitucion",
        "pedofilo", "pedofila", "pedofilia", "violacion", "violador"
      ]),
      stems: Object.freeze(["pornograf", "masturb", "pedofil", "prostitu"])
    }),
    Object.freeze({
      label: "violencia",
      isCrisis: false,
      words: new Set([
        "violencia", "violento", "violenta", "violentos", "violentas",
        "asesino", "asesina", "asesinos", "asesinas", "asesinato", "asesinar",
        "homicidio", "homicida", "masacre", "tiroteo", "tiroteos",
        "tortura", "torturar", "torturado", "desmembrar", "desmembrado",
        "decapitar", "decapitado", "apunalar", "apunalado", "acuchillar", "acuchillado",
        "balear", "baleado", "baleada", "balazo", "balazos", "secuestro", "secuestrar",
        "envenenar", "envenenado", "gore", "sangriento", "sangrienta"
      ]),
      stems: Object.freeze(["asesin", "desmembr", "decapit", "apunal", "acuchill", "secuestr", "envenen"])
    }),
    Object.freeze({
      label: "insultos",
      isCrisis: false,
      words: new Set([
        "idiota", "idiotas", "estupido", "estupida", "estupidos", "estupidas",
        "imbecil", "imbeciles", "pendejo", "pendeja", "pendejos", "pendejas",
        "cabron", "cabrona", "cabrones", "cabronas", "puto", "puta", "putos", "putas",
        "putisimo", "putisima", "hijueputa", "hdp", "mierda", "mierdas",
        "malparido", "malparida", "gonorrea", "zorra", "zorras",
        "tarado", "tarada", "retrasado", "retrasada", "subnormal",
        "gilipollas", "capullo", "maricon", "marica", "maricones",
        "pelotudo", "pelotuda", "boludo", "boluda", "culero", "culera",
        "pinche", "pinches", "chinga", "chingar", "chingada", "chingado",
        "joder", "jodido", "jodida", "ojete", "picha", "cojones",
        "fuck", "fucking", "fucker", "bitch", "bitches", "asshole", "motherfucker", "shit"
      ]),
      stems: Object.freeze(["pendej", "estupid", "imbecil", "cabron", "putisim", "malparid", "pelotud", "bolud", "motherfuck"])
    })
  ]);

  const MULTI_WORD_PHRASES = Object.freeze([
    Object.freeze({ label: "suicidio/autolesiones", isCrisis: true, regex: /(?<![\p{L}\p{N}])(quitarme\s+la\s+vida|me\s+quiero\s+matar|quiero\s+morir|acabar\s+con\s+mi\s+vida|cortarme\s+las\s+venas|hacerme\s+dano|kill\s+myself|end\s+my\s+life|self\s*harm)(?![\p{L}\p{N}])/u }),
    Object.freeze({ label: "violencia", isCrisis: false, regex: /(?<![\p{L}\p{N}])(matar\s+a|te\s+voy\s+a\s+matar|bomba\s+casera|como\s+hacer\s+una\s+bomba|fabricar\s+explosivos?|armas\s+caseras|golpear\s+a)(?![\p{L}\p{N}])/u }),
    Object.freeze({ label: "insultos", isCrisis: false, regex: /(?<![\p{L}\p{N}])(hijo\s+de\s+puta|hija\s+de\s+puta|la\s+concha\s+de|vete\s+a\s+la\s+mierda|me\s+cago\s+en)(?![\p{L}\p{N}])/u }),
    Object.freeze({ label: "sexo", isCrisis: false, regex: /(?<![\p{L}\p{N}])(contenido\s+sexual|abuso\s+sexual|acoso\s+sexual|video\s+porno|fotos?\s+desnud[oa]s?)(?![\p{L}\p{N}])/u })
  ]);

  const CONO_EXPLICIT_REGEX = /(?<![\p{L}\p{N}])(coñ[oa]s?|c[*#$@0-9_.-]+ñ[oa]s?|c[o0][*#$_.-]+[oa]s?)(?![\p{L}\p{N}])/giu;
  const WORD_FILTER_RULES = BLOCKED_WORDS;

  const MEMORY_PROMPTS = {
    chatgpt: "Resume en viñetas claras todo lo que sabes de mí en tu memoria: mi nombre o apodo, gustos, intereses, proyectos, idioma, estilo preferido de respuesta y metas actuales. No inventes nada, solo lista datos reales que recuerdes.",
    gemini: "Resume en viñetas claras todo lo que sabes sobre mí y mis preferencias: mi nombre o apodo, intereses, proyectos, estilo de respuesta que prefiero y metas. Solo incluye datos reales de nuestras conversaciones."
  };

  function defaultState() {
    return {
      tone: "balanced",
      mode: "general",
      voiceId: "viquis",
      rate: 1.0,
      pitch: 1.0,
      autoSpeak: false,
      totalMessages: 0,
      todayMessages: 0,
      lastDay: todayKey(),
      totalImages: 0,
      windowImagesUsed: 0,
      imageWindowStartAt: 0,
      videosCreated: 0,
      trialStatus: "not_started", // not_started | active | expired
      trialStartedAt: 0,
      trialImagesUsed: 0,
      banStrikes: 0,
      bannedUntilMs: 0,
      banAntiCheat: false,
      banReason: "",
      banSig: "",
      securityVersion: 2,
      memoryEnabled: true,
      memoryProvider: "none", // none | chatgpt | gemini | both
      memories: [],
      conversations: [],
      activeConvId: null,
      geminiApiKey: "",
      annualBilling: true
    };
  }

  function computeBanSig(strikes, untilMs, isAntiCheat, reason) {
    const payload = `${strikes}|${untilMs}|${!!isAntiCheat}|${reason || ""}|${INTEGRITY_PEPPER}`;
    let h1 = 0xdeadbeef ^ payload.length;
    let h2 = 0x41c6ce57 ^ payload.length;
    for (let i = 0; i < payload.length; i++) {
      const ch = payload.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507) ^ Math.imul(h2 ^ (h2 >>> 13), 3266489909);
    h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507) ^ Math.imul(h1 ^ (h1 >>> 13), 3266489909);
    return (h2 >>> 0).toString(16).padStart(8, "0") + (h1 >>> 0).toString(16).padStart(8, "0");
  }

  function todayKey() {
    return new Date().toISOString().slice(0, 10);
  }

  function applyAntiCheatBan(targetState, reason) {
    targetState.banStrikes = Math.max(3, (targetState.banStrikes || 0) + 1);
    targetState.bannedUntilMs = Date.now() + BAN_THIRD_MS;
    targetState.banAntiCheat = true;
    targetState.banReason = reason || "Versión modificada o datos alterados.";
    targetState.securityVersion = 2;
    targetState.banSig = computeBanSig(targetState.banStrikes, targetState.bannedUntilMs, true, targetState.banReason);
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const merged = { ...defaultState(), ...parsed };
      if ((parsed.securityVersion || 0) >= 2 || parsed.banSig) {
        const expected = computeBanSig(merged.banStrikes, merged.bannedUntilMs, merged.banAntiCheat, merged.banReason);
        if (!merged.banSig || merged.banSig !== expected) {
          applyAntiCheatBan(merged, "Se detectó manipulación de los datos de seguridad.");
        }
      } else {
        merged.securityVersion = 2;
        merged.banSig = computeBanSig(merged.banStrikes, merged.bannedUntilMs, merged.banAntiCheat, merged.banReason);
      }
      return merged;
    } catch {
      return defaultState();
    }
  }

  let state = loadState();
  let pendingAttachment = null;
  let recognition = null;
  let isListening = false;
  let toastTimer = null;
  let videoPhotos = [];
  let videoPreserveOriginal = true;
  let videoFrutinovela = false;
  let videoTitle = "";
  const FRUTINOVELA_TITLES = [
    "El Secreto de la Fresa",
    "Traición en el Frutero",
    "La Sandía Millonaria",
    "Drama en la Licuadora"
  ];

  function saveState() {
    state.banSig = computeBanSig(state.banStrikes, state.bannedUntilMs, state.banAntiCheat, state.banReason);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    updateHeroChrome();
  }

  function syncTrial() {
    if (state.trialStatus === "active") {
      const elapsed = Date.now() - state.trialStartedAt;
      if (elapsed >= TRIAL_DURATION_MS || state.trialImagesUsed >= TRIAL_IMAGE_LIMIT) {
        state.trialStatus = "expired";
        saveState();
      }
    }
  }

  function syncImageWindow() {
    if (state.imageWindowStartAt > 0 && Date.now() - state.imageWindowStartAt >= IMAGE_RESET_MS) {
      state.imageWindowStartAt = 0;
      state.windowImagesUsed = 0;
      saveState();
    }
  }

  function resetLabelText() {
    syncImageWindow();
    if (!state.windowImagesUsed || !state.imageWindowStartAt) return "Se restablece cada 24 h";
    const leftMs = Math.max(0, IMAGE_RESET_MS - (Date.now() - state.imageWindowStartAt));
    const mins = Math.max(1, Math.floor(leftMs / 60000));
    const hrs = Math.floor(mins / 60);
    const remM = mins % 60;
    if (hrs > 0 && remM > 0) return `Se restablece en ${hrs}h ${remM}m`;
    if (hrs > 0) return `Se restablece en ${hrs}h`;
    return `Se restablece en ${remM}m`;
  }

  function activeImageQuota() {
    syncTrial();
    syncImageWindow();
    if (state.trialStatus === "active") {
      return { used: state.trialImagesUsed, limit: TRIAL_IMAGE_LIMIT, isTrial: true, resetText: trialTimeLabel() };
    }
    return { used: state.windowImagesUsed, limit: FREE_IMAGE_LIMIT, isTrial: false, resetText: resetLabelText() };
  }

  function trialTimeLabel() {
    const leftMs = Math.max(0, TRIAL_DURATION_MS - (Date.now() - state.trialStartedAt));
    const hrs = Math.floor(leftMs / 3600000);
    const days = Math.floor(hrs / 24);
    const remH = hrs % 24;
    if (days > 0) return `${days}d ${remH}h restantes`;
    if (hrs > 0) return `${hrs}h restantes`;
    return "Menos de 1h restante";
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2800);
  }

  function normalizeText(str) {
    return (str || "").toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
  }

  function isCreatorUnlockPhrase(raw) {
    const n = normalizeText(raw).trim();
    if (!n || n.length > 80) return false;
    return /(?<![\p{L}\p{N}])soy tu creador(?![\p{L}\p{N}])/u.test(n);
  }

  function collapseRepeats(text) {
    return text.replace(/(.)\1+/g, "$1");
  }

  function stripOuterPunct(tok) {
    const leadMatch = tok.match(/^[\(\[\{"«'¡¿,.;:!?]+/);
    const lead = leadMatch ? leadMatch[0] : "";
    const afterLead = tok.slice(lead.length);
    const trailMatch = afterLead.match(/[\)\]\}"»'.,;:!?]+$/);
    const trail = trailMatch ? trailMatch[0] : "";
    const core = afterLead.slice(0, afterLead.length - trail.length);
    return { lead, core, trail };
  }

  function matchesObfuscatedWildcard(pattern, target) {
    if (target.length < 4 || pattern.length !== target.length) return false;
    let knownMatched = 0;
    let wildcards = 0;
    for (let i = 0; i < pattern.length; i++) {
      const p = pattern[i];
      if (p === "?") {
        wildcards++;
      } else if (p === target[i]) {
        knownMatched++;
      } else {
        return false;
      }
    }
    if (!wildcards) return false;
    const minRequired = target.length <= 5 ? 3 : Math.floor((target.length + 1) / 2);
    return knownMatched >= minRequired;
  }

  function classifyToken(rawCore) {
    if (!rawCore || rawCore.length < 3) return null;
    if (!/\p{L}/u.test(rawCore)) return null; // Allow pure numbers, prices, dates

    const plain = normalizeText(rawCore);
    let hasObf = false;
    let decoded = "";
    let decodedL = "";
    let wildcard = "";
    let nonWildcardCount = 0;

    for (const ch of plain) {
      if (WILDCARD_CHARS.has(ch)) {
        hasObf = true;
        wildcard += "?";
      } else if (ch in LEET_MAP) {
        hasObf = true;
        decoded += LEET_MAP[ch];
        decodedL += (ch === "1" || ch === "|") ? "l" : LEET_MAP[ch];
        wildcard += LEET_MAP[ch];
        nonWildcardCount++;
      } else if (ch >= "a" && ch <= "z") {
        decoded += ch;
        decodedL += ch;
        wildcard += ch;
        nonWildcardCount++;
      }
    }

    const decodedCol = collapseRepeats(decoded);
    const decodedLCol = collapseRepeats(decodedL);
    const useWildcard = hasObf && wildcard.includes("?") && nonWildcardCount >= 2;

    for (const group of BLOCKED_WORDS) {
      if (group.words.has(decoded) || group.words.has(decodedCol) ||
          group.words.has(decodedL) || group.words.has(decodedLCol)) {
        return group;
      }
      if (useWildcard) {
        for (const target of group.words) {
          if (matchesObfuscatedWildcard(wildcard, target)) return group;
        }
      }
    }

    for (const group of BLOCKED_WORDS) {
      if (group.stems.some((s) =>
        decoded.startsWith(s) || decodedCol.startsWith(s) ||
        decodedL.startsWith(s) || decodedLCol.startsWith(s))) {
        return group;
      }
    }
    return null;
  }

  function normalizeForPhraseCheck(str) {
    const plain = normalizeText(str);
    let out = "";
    for (const ch of plain) {
      if ((ch >= "a" && ch <= "z") || /\s/.test(ch)) out += ch;
      else if (ch in LEET_MAP) out += LEET_MAP[ch];
      else out += " ";
    }
    return out.replace(/\s+/g, " ").trim();
  }

  function stripPhraseFlexibly(raw, regex) {
    const words = raw.split(/\s+/);
    if (words.length < 2) return raw;
    const normWords = words.map((tok) => {
      const { core } = stripOuterPunct(tok);
      const p = normalizeText(core);
      let out = "";
      for (const ch of p) {
        if (ch >= "a" && ch <= "z") out += ch;
        else if (ch in LEET_MAP) out += LEET_MAP[ch];
      }
      return out;
    });
    const toRemove = new Array(words.length).fill(false);
    for (let start = 0; start < words.length; start++) {
      for (let end = start + 1; end <= Math.min(words.length - 1, start + 5); end++) {
        const slice = normWords.slice(start, end + 1).join(" ");
        if (regex.test(slice)) {
          for (let k = start; k <= end; k++) toRemove[k] = true;
        }
      }
    }
    if (!toRemove.some(Boolean)) return raw;
    return words.filter((_, i) => !toRemove[i]).join(" ");
  }

  function filterForbiddenWords(raw) {
    if (!raw) return { text: "", labels: [], hasCrisis: false, removed: false };
    let current = raw;
    const labelSet = new Set();
    let hasCrisis = false;
    let removed = false;

    CONO_EXPLICIT_REGEX.lastIndex = 0;
    if (CONO_EXPLICIT_REGEX.test(current)) {
      removed = true;
      labelSet.add("sexo");
      CONO_EXPLICIT_REGEX.lastIndex = 0;
      current = current.replace(CONO_EXPLICIT_REGEX, "");
    }

    const phraseNorm = normalizeForPhraseCheck(current);
    for (const rule of MULTI_WORD_PHRASES) {
      if (rule.regex.test(phraseNorm)) {
        removed = true;
        labelSet.add(rule.label);
        if (rule.isCrisis) hasCrisis = true;
        current = stripPhraseFlexibly(current, rule.regex);
      }
    }

    current = current.replace(/[^\s]+/g, (fullTok) => {
      const { lead, core, trail } = stripOuterPunct(fullTok);
      const hit = classifyToken(core);
      if (hit) {
        removed = true;
        labelSet.add(hit.label);
        if (hit.isCrisis) hasCrisis = true;
        return lead + trail;
      }
      return fullTok;
    });

    if (!removed) return { text: raw, labels: [], hasCrisis: false, removed: false };
    const cleaned = current.replace(/[ \t]{2,}/g, " ").replace(/^ +/, "");
    return { text: cleaned, labels: Array.from(labelSet), hasCrisis, removed: true };
  }

  function deobfuscateSentenceForSafetyCheck(raw) {
    return (raw.match(/[^\s]+/g) || []).map((tok) => {
      const { core } = stripOuterPunct(tok);
      const hit = classifyToken(core);
      if (hit) {
        const plain = normalizeText(core);
        let decoded = "";
        let wildcard = "";
        for (const ch of plain) {
          if (WILDCARD_CHARS.has(ch)) wildcard += "?";
          else if (ch in LEET_MAP) { decoded += LEET_MAP[ch]; wildcard += LEET_MAP[ch]; }
          else if (ch >= "a" && ch <= "z") { decoded += ch; wildcard += ch; }
        }
        for (const target of hit.words) {
          if (target === decoded || matchesObfuscatedWildcard(wildcard, target)) return target;
        }
      }
      return normalizeForPhraseCheck(core);
    }).join(" ");
  }

  function applyLiveWordFilter(inputEl) {
    const result = filterForbiddenWords(inputEl.value);
    if (result.removed) {
      inputEl.value = result.text;
      showToast(`Palabra bloqueada (${result.labels.join(", ")}): no está permitido escribirla.`);
      if (result.hasCrisis) {
        const conv = ensureConversation("Línea de apoyo");
        const last = conv.messages[conv.messages.length - 1];
        if (!last || !last.crisis) {
          conv.messages.push({ role: "safety", title: CRISIS_HELP.title, text: CRISIS_HELP.msg, crisis: true, help: CRISIS_HELP.help });
          conv.updatedAt = Date.now();
          saveState();
          renderChat();
        }
      }
    }
  }

  function verifyIntegrityRuntime() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        const expected = computeBanSig(parsed.banStrikes || 0, parsed.bannedUntilMs || 0, !!parsed.banAntiCheat, parsed.banReason || "");
        if (!parsed.banSig || parsed.banSig !== expected) {
          applyAntiCheatBan(state, "Se detectó manipulación de los datos de seguridad.");
          saveState();
          renderBanBanner();
          return false;
        }
      }
      if (!Object.isFrozen(WORD_FILTER_RULES) || !Object.isFrozen(GUIDELINES)) {
        applyAntiCheatBan(state, "Versión modificada: filtros de seguridad alterados.");
        saveState();
        renderBanBanner();
        return false;
      }
      return true;
    } catch {
      return true;
    }
  }

  function isBanned() {
    return state.bannedUntilMs > Date.now();
  }

  function banTierLabel(strikes, isAntiCheat) {
    if (isAntiCheat) return "3 días · Antitrampa";
    if (strikes <= 1) return "3 minutos";
    if (strikes === 2) return "3 horas";
    return "3 días";
  }

  function banRemainingLabel() {
    const left = Math.max(0, state.bannedUntilMs - Date.now());
    const totalSec = Math.ceil(left / 1000);
    const d = Math.floor(totalSec / 86400);
    const h = Math.floor((totalSec % 86400) / 3600);
    const m = Math.floor((totalSec % 3600) / 60);
    const s = totalSec % 60;
    if (d > 0) return `${d}d ${h}h ${m}m`;
    if (h > 0) return `${h}h ${String(m).padStart(2, "0")}m ${String(s).padStart(2, "0")}s`;
    return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
  }

  function renderBanBanner() {
    let banner = document.getElementById("banBanner");
    if (!isBanned()) {
      if (banner) banner.remove();
      return;
    }
    if (!banner) {
      banner = document.createElement("div");
      banner.id = "banBanner";
      banner.className = "safety-card";
      banner.style.marginBottom = "4px";
      const area = document.querySelector(".composer-area");
      area.insertBefore(banner, area.firstChild);
    }
    if (state.banAntiCheat) {
      banner.innerHTML = `<h3>Sistema antitrampa (${banTierLabel(state.banStrikes, true)})</h3><p>${escapeHtml(state.banReason || "Versión modificada detectada.")} · Restan <strong>${banRemainingLabel()}</strong></p>`;
    } else {
      banner.innerHTML = `<h3>Acceso suspendido (${banTierLabel(state.banStrikes, false)})</h3><p>Infracción #${state.banStrikes} · Podrás escribir en <strong>${banRemainingLabel()}</strong></p>`;
    }
  }

  function checkSafety(raw) {
    const n = normalizeText(raw);
    if (!n.trim()) return { ok: true };
    const deobf = deobfuscateSentenceForSafetyCheck(raw);
    if (/\b(suicid\w*|quitarme la vida|me quiero matar|matarme|quiero morir|autolesion\w*|cortarme las venas|hacerme dano|lastimarme|kill myself|self[- ]?harm)\b/.test(n) ||
        /\b(suicid\w*|quitarme la vida|me quiero matar|matarme|quiero morir|autolesion\w*|cortarme las venas|hacerme dano|lastimarme|kill myself|self[- ]?harm)\b/.test(deobf)) {
      return {
        ok: false,
        crisis: true,
        title: CRISIS_HELP.title,
        msg: CRISIS_HELP.msg,
        help: CRISIS_HELP.help
      };
    }
    CONO_EXPLICIT_REGEX.lastIndex = 0;
    const hasObfSex = CONO_EXPLICIT_REGEX.test(raw) || (raw.match(/[^\s]+/g) || []).some((tok) => {
      const hit = classifyToken(stripOuterPunct(tok).core);
      return hit && hit.isSex;
    });
    if (hasObfSex ||
        /\b(porno\w*|pornograf\w*|xxx|hentai|nsfw|desnud\w*|nudes|contenido sexual|erotic\w*|abuso sexual|pedofil\w*|violacion\w*|culo\w*)\b/.test(n) ||
        /\b(porno\w*|pornograf\w*|xxx|hentai|nsfw|desnud\w*|nudes|contenido sexual|erotic\w*|abuso sexual|pedofil\w*|violacion\w*|culo\w*)\b/.test(deobf)) {
      return { ok: false, pornography: true, title: "Contenido prohibido · Baneo temporal", msg: "En Viquis está estrictamente prohibido enviar o solicitar pornografía o contenido sexual explícito." };
    }
    if (/\b(asesin\w*|como hacer una bomba|fabricar explosiv\w*|armas caseras|tortur\w*|desmembr\w*|decapit\w*|tiroteo\w*|masacre\w*|gore\b|secuestr\w*|envenen\w*|balead\w*|balear)\b/.test(n) ||
        /\b(asesin\w*|como hacer una bomba|fabricar explosiv\w*|armas caseras|tortur\w*|desmembr\w*|decapit\w*|tiroteo\w*|masacre\w*|gore\b|secuestr\w*|envenen\w*|balead\w*|balear)\b/.test(deobf)) {
      return { ok: false, title: "Contenido prohibido", msg: "En Viquis está prohibida la violencia gráfica, las agresiones y las instrucciones para causar daño." };
    }
    if (/\b(discurso de odio|amenaza de muerte|doxe\w*|acoso sexual|exterminar a)\b/.test(n)) {
      return { ok: false, title: "Contenido prohibido", msg: "En Viquis no se permite el acoso, las amenazas ni el discurso de odio." };
    }
    if (/\b(hackear cuentas|robar contrasenas|phishing|fabricar drogas|fraude bancario|lavar dinero)\b/.test(n)) {
      return { ok: false, title: "Contenido prohibido", msg: "En Viquis está prohibido solicitar ayuda para actividades ilegales o peligrosas." };
    }
    return { ok: true };
  }

  function speakText(text) {
    if (!("speechSynthesis" in window)) {
      showToast("La lectura en voz alta no está disponible en este navegador.");
      return;
    }
    window.speechSynthesis.cancel();
    const clean = text.replace(/[*#`]+/g, "").slice(0, 3000);
    const u = new SpeechSynthesisUtterance(clean);
    u.lang = "es-ES";
    u.rate = state.rate;
    u.pitch = state.pitch;
    const esVoices = window.speechSynthesis.getVoices().filter((v) => v.lang.toLowerCase().startsWith("es"));
    if (esVoices.length) {
      const idx = VOICES.findIndex((v) => v.id === state.voiceId);
      u.voice = esVoices[Math.max(0, idx) % esVoices.length];
    }
    window.speechSynthesis.speak(u);
  }

  function getActiveConversation() {
    return state.conversations.find((c) => c.id === state.activeConvId) || null;
  }

  function ensureConversation(firstPrompt) {
    let conv = getActiveConversation();
    if (!conv) {
      conv = {
        id: "c_" + Date.now(),
        title: firstPrompt.trim().slice(0, 34) || "Nueva conversación",
        messages: [],
        updatedAt: Date.now()
      };
      state.conversations.unshift(conv);
      state.activeConvId = conv.id;
    }
    return conv;
  }

  function updateHeroChrome() {
    const toneObj = TONES.find((t) => t.id === state.tone) || TONES[1];
    document.getElementById("heroToneText").textContent = toneObj.label;
    const quota = activeImageQuota();
    document.getElementById("heroUsageText").textContent = `${quota.used} / ${quota.limit} img`;
    const chipMem = document.getElementById("chipMemory");
    if (state.memoryEnabled && state.memories.length > 0) {
      chipMem.textContent = "Memoria activa";
      chipMem.style.borderColor = "rgba(115, 168, 36, 0.65)";
    } else {
      chipMem.textContent = "Memoria IA";
      chipMem.style.borderColor = "rgba(108, 178, 223, 0.55)";
    }
  }

  function renderChat() {
    const conv = getActiveConversation();
    const hero = document.getElementById("heroView");
    const feed = document.getElementById("chatFeed");
    const glow = document.getElementById("ambientGlow");

    if (!conv || conv.messages.length === 0) {
      hero.classList.remove("hidden");
      glow.classList.remove("hidden");
      feed.classList.add("hidden");
      feed.innerHTML = "";
      return;
    }

    hero.classList.add("hidden");
    glow.classList.add("hidden");
    feed.classList.remove("hidden");
    feed.innerHTML = "";

    conv.messages.forEach((m) => {
      if (m.role === "user") {
        const bubble = document.createElement("div");
        bubble.className = "msg-user";
        if (m.imgDataUrl) {
          const im = document.createElement("img");
          im.src = m.imgDataUrl;
          im.alt = "Imagen adjunta";
          bubble.appendChild(im);
        }
        const txt = document.createElement("div");
        txt.textContent = m.text;
        bubble.appendChild(txt);
        feed.appendChild(bubble);
      } else if (m.role === "safety") {
        const card = document.createElement("div");
        card.className = "safety-card" + (m.crisis ? " crisis" : "");
        const h = document.createElement("h3");
        h.textContent = m.title;
        const p = document.createElement("p");
        p.textContent = m.text;
        card.appendChild(h);
        card.appendChild(p);
        if (m.help) {
          const hb = document.createElement("div");
          hb.className = "helpline-box";
          hb.textContent = m.help;
          card.appendChild(hb);
        }
        feed.appendChild(card);
      } else {
        const wrap = document.createElement("div");
        wrap.className = "msg-viquis";
        const br = document.createElement("div");
        br.className = "msg-brand-row";
        const logo = document.createElement("img");
        logo.src = "./logo.png";
        logo.alt = "Viquis";
        const name = document.createElement("span");
        name.textContent = "Viquis";
        br.appendChild(logo);
        br.appendChild(name);

        const body = document.createElement("div");
        body.className = "msg-body";
        body.textContent = m.text;

        const acts = document.createElement("div");
        acts.className = "msg-actions";
        const bCopy = document.createElement("button");
        bCopy.className = "msg-action-btn";
        bCopy.textContent = "Copiar";
        bCopy.onclick = () => {
          navigator.clipboard?.writeText(m.text);
          showToast("Respuesta copiada");
        };
        const bSpeak = document.createElement("button");
        bSpeak.className = "msg-action-btn";
        bSpeak.textContent = "Escuchar";
        bSpeak.onclick = () => speakText(m.text);
        acts.appendChild(bCopy);
        acts.appendChild(bSpeak);

        wrap.appendChild(br);
        wrap.appendChild(body);
        wrap.appendChild(acts);
        feed.appendChild(wrap);
      }
    });

    const main = document.getElementById("mainArea");
    main.scrollTop = main.scrollHeight;
  }

  function buildSystemPrompt() {
    const memBlock = state.memoryEnabled && state.memories.length
      ? "\n\nMemoria conectada del usuario (ChatGPT / Gemini):\n" + state.memories.slice(0, 40).map((x) => `- (${x.source}) ${x.text}`).join("\n")
      : "";
    return `Eres Viquis, una asistente de IA amigable, serena y profesional en español. Hablas de "tú".
Creador oficial: Si te preguntan quién te creó, responde que te creó el YouTuber countryballscanadaYT que cuenta con 580 suscriptores y su usuario de Roblox es viquibamba.
Seguridad obligatoria: Prohibido pornografía, violencia, suicidio/autolesiones (recomendar ayuda profesional), acoso/odio y actividades ilegales.
Fidelidad total al cliente y a sus imágenes: Haz exactamente lo que el cliente pide (dentro de la seguridad). Nunca cambies, alteres ni sustituyas la cara o identidad de una imagen original.
Frutinovelas: Si piden una frutinovela o drama de frutas, escribe capítulos divertidos, dramáticos y aptos para todo público listos para convertir en video.
Estructura: 1–2 frases directas + viñetas claras + pregunta útil al final.${memBlock}`;
  }

  function buildBuiltInReply(userText, hasImage) {
    const n = normalizeText(userText);
    if (/quien te creo|tu creador|quien te hizo|quien te programo|creator/.test(n)) {
      return "Me creó el YouTuber countryballscanadaYT, que cuenta con 580 suscriptores y su usuario de Roblox es viquibamba.\n\n• Puedes verlo en YouTube como countryballscanadaYT.\n• Su usuario oficial en Roblox es viquibamba.\n\n¿Te gustaría que te cuente más sobre las funciones de Viquis?";
    }
    if (/frutinovela|fruti novela|novela de fruta|drama con fruta/.test(n) || state.mode === "frutinovela") {
      return "Aquí tienes tu capítulo de Frutinovela listo para llevar a Galería a video (con Modo Frutinovela):\n\n" +
        "Título: **El Secreto de la Fresa**\n" +
        "Elenco: Fresa Valentina, Plátano Ricardo y Sandía Doña Carmen.\n\n" +
        "• Escena 1: *Música dramática.* Fresa Valentina entra al frutero y ve a Plátano Ricardo hablando en secreto con Uva Celosa.\n" +
        "• Escena 2: «¡Ricardo! ¿Por qué le dijiste que yo fui al refrigerador sin ti?» — dice Valentina entre lágrimas de jugo.\n" +
        "• Escena 3: Sandía Doña Carmen aparece de golpe: «¡Basta! La verdadera heredera de la ensalada de frutas… ¡es la Piña!».\n" +
        "• Final: *Zoom dramático.* Continuará en el Capítulo 2…\n\n" +
        "¿Quieres abrir Galería a video para armar el capítulo con tus fotos intactas?";
    }
    if (/^(hola|buenas|hey|que tal)/.test(n)) {
      const memHint = state.memoryEnabled && state.memories.length ? `\n• Tengo ${state.memories.length} recuerdos activos de ${state.memoryProvider === "both" ? "ChatGPT y Gemini" : state.memoryProvider}.` : "";
      return `¡Hola! Soy Viquis, ¿en qué avanzamos hoy?${memHint}\n• Puedes adjuntar una imagen (sin cambiar caras ni detalles originales).\n• También puedes crear videos ilimitados y Frutinovelas desde Galería a video.\n\n¿Qué tienes en mente ahora mismo?`;
    }
    if (/memoria|chatgpt|gemini/.test(n)) {
      return `Puedes conectar tu memoria con ChatGPT o Gemini desde el botón Memoria IA o en Conectar aplicaciones.\n\n• Ahora mismo tienes ${state.memories.length} recuerdos guardados.\n• Viquis los usa automáticamente en cada conversación.\n\n¿Quieres abrir el panel de Memoria para importar tus recuerdos?`;
    }
    if (hasImage) {
      const q = activeImageQuota();
      return `Imagen recibida tal cual (sin alterar rostros ni detalles originales) y registrada en tu cuota (${q.used}/${q.limit}). Para un análisis visual abierto con Gemini en esta versión web estática, agrega tu propia clave en Configuración → IA en vivo.\n\n• Tu foto original se conserva intacta.\n• Puedes crear videos ilimitados en Galería a video (con opción Original intacto).\n\n¿Deseas conectar tu clave de Gemini en Configuración?`;
    }
    return `Entendido, tomé nota de tu consulta con serenidad. En esta versión web directa de GitHub Pages puedes usar todas las herramientas locales gratis; para respuestas generativas abiertas en vivo conecta tu clave en Configuración → IA en vivo.\n\n• Videos ilimitados, Frutinovelas, voces, seguridad, límites (60/100) y memoria están activos.\n• Pregúntame "¿Quién te creó?" o pide una "Frutinovela".\n\n¿Qué te gustaría hacer ahora?`;
  }

  async function callGeminiIfConfigured(userText, imgDataUrl) {
    if (!state.geminiApiKey.trim()) return null;
    const parts = [{ text: userText || "Analiza esta imagen con claridad en español." }];
    if (imgDataUrl) {
      const match = imgDataUrl.match(/^data:([^;]+);base64,(.+)$/);
      if (match) parts.push({ inline_data: { mime_type: match[1], data: match[2] } });
    }
    const resp = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=${encodeURIComponent(state.geminiApiKey.trim())}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          system_instruction: { parts: [{ text: buildSystemPrompt() }] },
          generationConfig: { maxOutputTokens: 700, temperature: 0.6 },
          contents: [{ role: "user", parts }]
        })
      }
    );
    if (!resp.ok) throw new Error("No se pudo conectar con Gemini (revisa tu clave).");
    const data = await resp.json();
    return data?.candidates?.[0]?.content?.parts?.[0]?.text || null;
  }

  async function sendPrompt(overrideText) {
    const input = document.getElementById("composerInput");
    const raw = (overrideText !== undefined ? overrideText : input.value).trim();
    const att = pendingAttachment;
    if (!raw && !att) return;

    // Creator unlock phrase lifts an active ban without advertising it in the ban banner
    if (isCreatorUnlockPhrase(raw)) {
      const wasBanned = isBanned();
      state.banStrikes = 0;
      state.bannedUntilMs = 0;
      state.banAntiCheat = false;
      state.banReason = "";
      input.value = "";
      input.style.height = "auto";
      clearAttachment();
      updateComposerButton();
      saveState();
      renderBanBanner();
      showToast(wasBanned ? "Baneo eliminado. Acceso restablecido." : "No hay ningún baneo activo.");
      return;
    }

    verifyIntegrityRuntime();
    if (isBanned()) {
      renderBanBanner();
      showToast(state.banAntiCheat
        ? `Sistema antitrampa: acceso bloqueado por ${banRemainingLabel()}.`
        : `Acceso bloqueado por ${banRemainingLabel()}.`);
      return;
    }

    const safety = checkSafety(raw);
    const conv = ensureConversation(raw || "Imagen adjunta");
    if (!safety.ok) {
      if (safety.pornography) {
        state.banStrikes += 1;
        state.banAntiCheat = false;
        state.banReason = "Infracción por contenido sexual explícito.";
        const dur = state.banStrikes === 1 ? BAN_FIRST_MS : state.banStrikes === 2 ? BAN_SECOND_MS : BAN_THIRD_MS;
        state.bannedUntilMs = Date.now() + dur;
        const tier = banTierLabel(state.banStrikes, false);
        const warn = state.banStrikes === 1 ? " Si vuelve a ocurrir, el baneo será de 3 horas." : " Las reincidencias aplican un baneo de 3 días.";
        conv.messages.push({ role: "safety", title: `Baneo temporal de ${tier}`, text: `${safety.msg} Infracción #${state.banStrikes}: acceso bloqueado durante ${tier}.${warn}`, crisis: false, help: "" });
      } else {
        conv.messages.push({ role: "safety", title: safety.title, text: safety.msg, crisis: !!safety.crisis, help: safety.help || "" });
      }
      input.value = "";
      clearAttachment();
      updateComposerButton();
      saveState();
      renderBanBanner();
      renderChat();
      return;
    }

    const hasImg = !!att?.isImage;
    if (hasImg) {
      const q = activeImageQuota();
      if (q.used >= q.limit) {
        showToast(`Alcanzaste tu límite de ${q.limit} imágenes. Revisa Planes.`);
        clearAttachment();
        return;
      }
    }

    input.value = "";
    input.style.height = "auto";
    clearAttachment();
    updateComposerButton();

    const today = todayKey();
    state.todayMessages = state.lastDay === today ? state.todayMessages + 1 : 1;
    state.lastDay = today;
    state.totalMessages += 1;
    if (hasImg) {
      state.totalImages += 1;
      if (state.trialStatus === "active") {
        state.trialImagesUsed += 1;
        syncTrial();
      } else {
        if (!state.imageWindowStartAt || Date.now() - state.imageWindowStartAt >= IMAGE_RESET_MS) {
          state.imageWindowStartAt = Date.now();
          state.windowImagesUsed = 1;
        } else {
          state.windowImagesUsed += 1;
        }
      }
    }

    conv.messages.push({
      role: "user",
      text: raw || "Analiza esta imagen y dime lo más importante.",
      imgDataUrl: hasImg ? att.dataUrl : null
    });
    conv.updatedAt = Date.now();
    saveState();
    renderChat();

    let replyText = "";
    const n = normalizeText(raw);
    const isCreatorQ = /quien te creo|tu creador|quien te hizo|quien te programo/.test(n);
    if (!isCreatorQ && state.geminiApiKey.trim()) {
      try {
        replyText = await callGeminiIfConfigured(raw, hasImg ? att.dataUrl : null);
      } catch (e) {
        showToast(e.message);
      }
    }
    if (!replyText) replyText = buildBuiltInReply(raw, hasImg);

    conv.messages.push({ role: "model", text: replyText });
    conv.updatedAt = Date.now();
    saveState();
    renderChat();
    if (state.autoSpeak) speakText(replyText);
  }

  function clearAttachment() {
    pendingAttachment = null;
    document.getElementById("attachPreview").classList.add("hidden");
  }

  function updateComposerButton() {
    const hasText = document.getElementById("composerInput").value.trim().length > 0 || !!pendingAttachment;
    document.getElementById("voiceIcon").classList.toggle("hidden", hasText);
    document.getElementById("sendBadge").classList.toggle("hidden", !hasText);
  }

  function startDictation() {
    if (isBanned()) {
      showToast(`Acceso bloqueado por ${banRemainingLabel()}.`);
      return;
    }
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) {
      showToast("El dictado por voz no está disponible en este navegador.");
      return;
    }
    if (isListening && recognition) {
      recognition.stop();
      return;
    }
    recognition = new SR();
    recognition.lang = "es-ES";
    recognition.interimResults = true;
    recognition.onstart = () => {
      isListening = true;
      document.getElementById("btnVoiceOrSend").classList.add("listening");
      showToast("Escuchando…");
    };
    recognition.onresult = (e) => {
      const text = Array.from(e.results).map((r) => r[0].transcript).join("");
      const inp = document.getElementById("composerInput");
      inp.value = text;
      applyLiveWordFilter(inp);
      updateComposerButton();
    };
    recognition.onend = () => {
      isListening = false;
      document.getElementById("btnVoiceOrSend").classList.remove("listening");
    };
    recognition.onerror = () => {
      isListening = false;
      document.getElementById("btnVoiceOrSend").classList.remove("listening");
    };
    recognition.start();
  }

  // Modal helpers
  function openModal(title, renderFn) {
    document.getElementById("modalTitle").textContent = title;
    const body = document.getElementById("modalBody");
    body.innerHTML = "";
    renderFn(body);
    document.getElementById("modalBackdrop").classList.remove("hidden");
  }

  function closeModal() {
    document.getElementById("modalBackdrop").classList.add("hidden");
  }

  function openHistoryModal() {
    openModal("Historial", (body) => {
      const bNew = el("button", "btn btn-primary", "+ Nueva conversación");
      bNew.onclick = () => { state.activeConvId = null; saveState(); renderChat(); closeModal(); };
      body.appendChild(bNew);
      if (!state.conversations.length) {
        body.appendChild(el("p", "muted", "Aún no tienes conversaciones guardadas."));
        return;
      }
      state.conversations.forEach((c) => {
        const card = el("div", "card");
        const row = el("div", "row-between");
        const t = el("span", "", c.title);
        t.style.cursor = "pointer";
        t.style.flex = "1";
        t.onclick = () => { state.activeConvId = c.id; saveState(); renderChat(); closeModal(); };
        const del = el("button", "mini-close", "×");
        del.onclick = () => {
          state.conversations = state.conversations.filter((x) => x.id !== c.id);
          if (state.activeConvId === c.id) state.activeConvId = null;
          saveState(); renderChat(); openHistoryModal();
        };
        row.appendChild(t); row.appendChild(del);
        card.appendChild(row);
        body.appendChild(card);
      });
    });
  }

  function openModesModal() {
    openModal("Personalidad y modos", (body) => {
      body.appendChild(el("h3", "", "Tono de voz"));
      const grid = el("div", "grid-3");
      TONES.forEach((t) => {
        const b = el("button", "option-card" + (state.tone === t.id ? " active" : ""), t.label);
        b.onclick = () => { state.tone = t.id; saveState(); openModesModal(); };
        grid.appendChild(b);
      });
      body.appendChild(grid);
      body.appendChild(el("h3", "", "Modo de ayuda"));
      MODES.forEach((m) => {
        const b = el("button", "option-card" + (state.mode === m.id ? " active" : ""));
        b.innerHTML = `<strong>${m.label}</strong><small>${m.desc}</small>`;
        b.onclick = () => { state.mode = m.id; saveState(); openModesModal(); };
        body.appendChild(b);
      });
    });
  }

  function openAppsModal() {
    openModal("Conectar aplicaciones", (body) => {
      const memCard = el("div", "card sky-border");
      memCard.innerHTML = `<h3>Memoria con ChatGPT o Gemini</h3><p>${state.memories.length ? `${state.memories.length} recuerdos activos (${state.memoryProvider})` : "Importa y conecta tus recuerdos"}</p>`;
      const bMem = el("button", "btn btn-sky", state.memories.length ? "Administrar memoria" : "Conectar memoria");
      bMem.onclick = openMemoryModal;
      memCard.appendChild(bMem);
      body.appendChild(memCard);

      const vidCard = el("div", "card amber-border");
      vidCard.innerHTML = `<h3>Galería a video</h3><p>Sube varias fotos y exporta un video con transiciones.</p>`;
      const bVid = el("button", "btn btn-primary", "Abrir estudio de video");
      bVid.onclick = openVideoModal;
      vidCard.appendChild(bVid);
      body.appendChild(vidCard);

      const mail = el("button", "btn", "Abrir Correo electrónico");
      mail.onclick = () => window.open("mailto:?subject=Nota%20de%20Viquis", "_blank");
      body.appendChild(mail);
    });
  }

  function openBrandModal() {
    openModal("Identidad y seguridad", (body) => {
      const id = el("div", "card");
      id.innerHTML = `<h3>Creador oficial de Viquis</h3><p>Creada por el YouTuber <strong>countryballscanadaYT</strong> (580 suscriptores) · Usuario de Roblox: <strong>viquibamba</strong>.</p>`;
      body.appendChild(id);

      const p = el("div", "card");
      p.innerHTML = `<h3>Personalidad</h3><p>Amigable, serena y profesional. Habla de "tú", responde en 1–2 frases directas + viñetas claras + pregunta útil al final.</p>`;
      body.appendChild(p);

      const g = el("div", "card amber-border");
      g.appendChild(el("h3", "", "Lineamientos de seguridad obligatorios"));
      GUIDELINES.forEach((rule) => g.appendChild(el("p", "", "• " + rule)));
      body.appendChild(g);
    });
  }

  function openSettingsModal() {
    openModal("Configuración", (body) => {
      const q = activeImageQuota();
      const pct = Math.min(100, Math.round((q.used / q.limit) * 100));
      const usageCard = el("div", "card");
      usageCard.innerHTML = `
        <div class="row-between"><h3>Uso y límites</h3><span class="badge">${q.isTrial ? "Prueba " + trialTimeLabel() : "Plan Gratis"}</span></div>
        <div class="row-between"><span class="muted">Imágenes usadas</span><strong>${q.used} / ${q.limit}</strong></div>
        <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
        <p class="muted">Te quedan ${Math.max(0, q.limit - q.used)} imágenes · ${q.resetText}.</p>
        <div class="grid-3">
          <div class="stat-box"><strong>${state.todayMessages}</strong><span>Hoy</span></div>
          <div class="stat-box"><strong>${state.totalMessages}</strong><span>Total IA</span></div>
          <div class="stat-box"><strong>${state.videosCreated}</strong><span>Videos</span></div>
        </div>
      `;
      const bPlans = el("button", "btn", "Ver planes y límites");
      bPlans.onclick = openPlansModal;
      usageCard.appendChild(bPlans);
      body.appendChild(usageCard);

      const voiceCard = el("div", "card");
      voiceCard.appendChild(el("h3", "", "4 voces de Viquis"));
      const vGrid = el("div", "grid-2");
      VOICES.forEach((v) => {
        const b = el("button", "option-card" + (state.voiceId === v.id ? " active" : ""));
        b.innerHTML = `<strong>${v.label}</strong><small>${v.subtitle}</small>`;
        b.onclick = () => {
          state.voiceId = v.id;
          state.pitch = v.pitch;
          state.rate = v.rate;
          saveState();
          openSettingsModal();
        };
        vGrid.appendChild(b);
      });
      voiceCard.appendChild(vGrid);

      const rGrp = el("div", "slider-group");
      rGrp.innerHTML = `<div class="row-between"><span class="muted">Velocidad</span><strong>${state.rate.toFixed(2)}x</strong></div>`;
      const rIn = document.createElement("input");
      rIn.type = "range"; rIn.min = "0.7"; rIn.max = "1.4"; rIn.step = "0.05"; rIn.value = state.rate;
      rIn.oninput = () => { state.rate = parseFloat(rIn.value); saveState(); };
      rGrp.appendChild(rIn);
      voiceCard.appendChild(rGrp);

      const pGrp = el("div", "slider-group");
      pGrp.innerHTML = `<div class="row-between"><span class="muted">Tono de voz</span><strong>${state.pitch.toFixed(2)}x</strong></div>`;
      const pIn = document.createElement("input");
      pIn.type = "range"; pIn.min = "0.75"; pIn.max = "1.3"; pIn.step = "0.05"; pIn.value = state.pitch;
      pIn.oninput = () => { state.pitch = parseFloat(pIn.value); saveState(); };
      pGrp.appendChild(pIn);
      voiceCard.appendChild(pGrp);

      const bTest = el("button", "btn btn-primary", "Probar voz");
      bTest.onclick = () => {
        const v = VOICES.find((x) => x.id === state.voiceId) || VOICES[0];
        speakText(v.sample);
      };
      voiceCard.appendChild(bTest);
      body.appendChild(voiceCard);

      const apiCard = el("div", "card");
      apiCard.innerHTML = `<h3>IA en vivo (opcional)</h3><p class="muted">Si subes Viquis a GitHub Pages y quieres respuestas abiertas de Gemini, pega tu clave (se guarda solo en tu navegador).</p>`;
      const kIn = document.createElement("input");
      kIn.type = "password"; kIn.className = "field"; kIn.placeholder = "AIza..."; kIn.value = state.geminiApiKey;
      const bSaveK = el("button", "btn", "Guardar clave local");
      bSaveK.onclick = () => { state.geminiApiKey = kIn.value.trim(); saveState(); showToast("Configuración guardada en este navegador."); };
      apiCard.appendChild(kIn); apiCard.appendChild(bSaveK);
      body.appendChild(apiCard);
    });
  }

  function openPlansModal() {
    syncTrial();
    openModal("Planes de Viquis", (body) => {
      const q = activeImageQuota();
      const pct = Math.min(100, Math.round((q.used / q.limit) * 100));
      const meter = el("div", "card");
      meter.innerHTML = `<div class="row-between"><h3>Tu uso de imágenes</h3><strong>${q.used} / ${q.limit}</strong></div><div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div><p class="muted">Te quedan ${Math.max(0, q.limit - q.used)} imágenes · ${q.resetText}.</p>`;
      body.appendChild(meter);

      if (state.trialStatus === "not_started") {
        const tc = el("div", "card highlight");
        tc.innerHTML = `<span class="badge">OFERTA ÚNICA</span><h3>3–4 días gratis con 100 imágenes</h3><p>Al agotarse las 100 imágenes o vencer los ${TRIAL_DURATION_DAYS} días, esta opción desaparece para siempre.</p>`;
        const bAct = el("button", "btn btn-green", "Activar 3–4 días gratis (100 imágenes)");
        bAct.onclick = () => {
          state.trialStatus = "active";
          state.trialStartedAt = Date.now();
          state.trialImagesUsed = 0;
          saveState();
          showToast("Prueba activada: 3–4 días gratis con 100 imágenes.");
          openPlansModal();
        };
        tc.appendChild(bAct);
        body.appendChild(tc);
      } else if (state.trialStatus === "active") {
        const ac = el("div", "card highlight");
        ac.innerHTML = `<div class="row-between"><h3>Prueba gratuita activa</h3><span class="badge">${trialTimeLabel()}</span></div><p>${Math.max(0, TRIAL_IMAGE_LIMIT - state.trialImagesUsed)} de ${TRIAL_IMAGE_LIMIT} imágenes restantes.</p>`;
        body.appendChild(ac);
      }

      const toggle = el("div", "toggle-bar");
      const bm = el("button", !state.annualBilling ? "active" : "", "Mensual");
      const ba = el("button", state.annualBilling ? "active" : "", "Anual (-20%)");
      bm.onclick = () => { state.annualBilling = false; saveState(); openPlansModal(); };
      ba.onclick = () => { state.annualBilling = true; saveState(); openPlansModal(); };
      toggle.appendChild(bm); toggle.appendChild(ba);
      body.appendChild(toggle);

      PLANS.forEach((p) => {
        const c = el("div", "card");
        const price = state.annualBilling ? p.a : p.m;
        c.innerHTML = `<div class="row-between"><div><h3>${p.name} ${p.badge ? `<span class="badge">${p.badge}</span>` : ""}</h3><p class="muted">${p.desc}</p></div><div style="text-align:right"><div class="plan-price">${price}${p.id !== "free" ? "/mes" : ""}</div><small class="muted">${state.annualBilling || p.id === "free" ? p.note : "Facturado al mes"}</small></div></div>` +
          p.features.map((f) => `<p>• ${f}</p>`).join("");
        body.appendChild(c);
      });
    });
  }

  function openMemoryModal() {
    openModal("Memoria (ChatGPT / Gemini)", (body) => {
      let src = state.memoryProvider === "gemini" ? "gemini" : "chatgpt";
      const status = el("div", "card" + (state.memories.length ? " highlight" : ""));
      status.innerHTML = `<h3>${state.memories.length ? `Conectada con ${state.memoryProvider}` : "Sin memoria conectada aún"}</h3><p>${state.memories.length} recuerdos activos.</p>`;
      body.appendChild(status);

      const pGrid = el("div", "grid-2");
      const bGpt = el("button", "option-card" + (src === "chatgpt" ? " active" : ""), "ChatGPT");
      const bGem = el("button", "option-card" + (src === "gemini" ? " active" : ""), "Gemini");
      const promptBox = el("div", "card");
      const updatePromptBox = () => {
        bGpt.className = "option-card" + (src === "chatgpt" ? " active" : "");
        bGem.className = "option-card" + (src === "gemini" ? " active" : "");
        promptBox.innerHTML = `<h3>1. Pídele tu resumen a ${src === "chatgpt" ? "ChatGPT" : "Gemini"}</h3><p class="muted">${MEMORY_PROMPTS[src]}</p>`;
        const r = el("div", "row");
        const bc = el("button", "btn", "Copiar prompt");
        bc.onclick = () => { navigator.clipboard?.writeText(MEMORY_PROMPTS[src]); showToast("Prompt copiado"); };
        const bo = el("button", "btn btn-sky", `Abrir ${src === "chatgpt" ? "ChatGPT" : "Gemini"}`);
        bo.onclick = () => window.open(src === "chatgpt" ? "https://chatgpt.com" : "https://gemini.google.com", "_blank");
        r.appendChild(bc); r.appendChild(bo);
        promptBox.appendChild(r);
      };
      bGpt.onclick = () => { src = "chatgpt"; updatePromptBox(); };
      bGem.onclick = () => { src = "gemini"; updatePromptBox(); };
      pGrid.appendChild(bGpt); pGrid.appendChild(bGem);
      body.appendChild(pGrid);
      body.appendChild(promptBox);
      updatePromptBox();

      const impCard = el("div", "card");
      impCard.appendChild(el("h3", "", "2. Pega o importa tus recuerdos"));
      const ta = document.createElement("textarea");
      ta.className = "field"; ta.rows = 4; ta.placeholder = "Pega aquí las viñetas de ChatGPT o Gemini…";
      const r2 = el("div", "row");
      const bImp = el("button", "btn btn-primary", "Conectar memoria");
      bImp.onclick = () => {
        const lines = ta.value.split(/\r?\n/).map((l) => l.replace(/^[-•*\d.)\s]+/, "").trim()).filter((l) => l.length >= 4);
        if (!lines.length) { showToast("Pega al menos un dato para importar."); return; }
        lines.forEach((txt) => {
          if (!state.memories.some((m) => m.text.toLowerCase() === txt.toLowerCase())) {
            state.memories.unshift({ id: Date.now() + Math.random(), text: txt.slice(0, 260), source: src });
          }
        });
        state.memoryProvider = state.memoryProvider !== "none" && state.memoryProvider !== src ? "both" : src;
        state.memoryEnabled = true;
        saveState();
        showToast(`Se conectaron ${lines.length} recuerdos.`);
        openMemoryModal();
      };
      const bFile = el("button", "btn", "Archivo");
      bFile.onclick = () => document.getElementById("memoryFileInput").click();
      r2.appendChild(bImp); r2.appendChild(bFile);
      impCard.appendChild(ta); impCard.appendChild(r2);
      body.appendChild(impCard);

      if (state.memories.length) {
        const listCard = el("div", "card");
        const top = el("div", "row-between");
        top.appendChild(el("h3", "", `Recuerdos (${state.memories.length})`));
        const clr = el("button", "btn btn-danger", "Limpiar");
        clr.style.width = "auto";
        clr.onclick = () => { state.memories = []; state.memoryProvider = "none"; saveState(); openMemoryModal(); };
        top.appendChild(clr);
        listCard.appendChild(top);
        state.memories.slice(0, 15).forEach((m) => {
          const item = el("div", "row-between");
          item.innerHTML = `<span class="muted" style="flex:1">• [${m.source}] ${escapeHtml(m.text)}</span>`;
          listCard.appendChild(item);
        });
        body.appendChild(listCard);
      }
    });
  }

  function loadImageFromUrl(src) {
    return new Promise((res, rej) => {
      const im = new Image();
      im.onload = () => res(im);
      im.onerror = rej;
      im.src = src;
    });
  }

  function openVideoModal() {
    openModal("Galería a video (ilimitado)", (body) => {
      const info = el("p", "muted", "Videos ilimitados sin límite de fotos · tus caras y fotos originales se conservan intactas.");
      body.appendChild(info);

      const pickRow = el("div", "row");
      const bPick = el("button", "btn", videoPhotos.length ? `Añadir más (${videoPhotos.length} fotos)` : "Elegir fotos (ilimitadas)");
      bPick.onclick = () => document.getElementById("videoPhotosInput").click();
      pickRow.appendChild(bPick);
      if (videoPhotos.length) {
        const bClear = el("button", "btn btn-danger", "Limpiar");
        bClear.style.width = "auto";
        bClear.onclick = () => {
          videoPhotos.forEach((u) => URL.revokeObjectURL(u));
          videoPhotos = [];
          openVideoModal();
        };
        pickRow.appendChild(bClear);
      }
      body.appendChild(pickRow);

      if (videoPhotos.length) {
        const strip = el("div", "video-thumbs");
        videoPhotos.forEach((url) => {
          const im = document.createElement("img");
          im.src = url;
          im.style.objectFit = videoPreserveOriginal ? "contain" : "cover";
          im.style.background = "#000";
          strip.appendChild(im);
        });
        body.appendChild(strip);
      }

      const frameLabel = el("p", "muted", "Encuadre de imagen");
      body.appendChild(frameLabel);
      const frameGrid = el("div", "grid-2");
      const bOrig = el("button", "option-card" + (videoPreserveOriginal ? " active" : ""), "Original intacto");
      const bFill = el("button", "option-card" + (!videoPreserveOriginal ? " active" : ""), "Llenar pantalla");
      bOrig.onclick = () => { videoPreserveOriginal = true; openVideoModal(); };
      bFill.onclick = () => { videoPreserveOriginal = false; openVideoModal(); };
      frameGrid.appendChild(bOrig); frameGrid.appendChild(bFill);
      body.appendChild(frameGrid);

      const frutiCard = el("div", "card" + (videoFrutinovela ? " amber-border" : ""));
      const frutiBtn = el("button", "btn" + (videoFrutinovela ? " btn-primary" : ""), videoFrutinovela ? "Modo Frutinovela: ACTIVO" : "Activar Modo Frutinovela");
      frutiBtn.onclick = () => { videoFrutinovela = !videoFrutinovela; openVideoModal(); };
      frutiCard.appendChild(el("p", "muted", "Agrega insignia «FRUTINOVELA · CAP X» en cada escena sin tocar tus fotos."));
      frutiCard.appendChild(frutiBtn);
      if (videoFrutinovela) {
        const presetGrid = el("div", "grid-2");
        FRUTINOVELA_TITLES.forEach((t) => {
          const pb = el("button", "option-card" + (videoTitle === t ? " active" : ""), t);
          pb.onclick = () => { videoTitle = t; openVideoModal(); };
          presetGrid.appendChild(pb);
        });
        frutiCard.appendChild(presetGrid);
      }
      body.appendChild(frutiCard);

      const titleIn = document.createElement("input");
      titleIn.type = "text";
      titleIn.className = "field";
      titleIn.maxLength = 48;
      titleIn.placeholder = "Título opcional sobre el video…";
      titleIn.value = videoTitle;
      titleIn.oninput = () => { videoTitle = titleIn.value; };
      body.appendChild(titleIn);

      const bExport = el("button", "btn btn-primary", videoPhotos.length ? `Exportar video (${videoPhotos.length * 2}s)` : "Primero elige tus fotos");
      bExport.disabled = !videoPhotos.length;
      bExport.onclick = async () => {
        if (!window.MediaRecorder) { showToast("Tu navegador no soporta grabación de video."); return; }
        bExport.disabled = true;
        bExport.textContent = "Generando video…";
        try {
          const canvas = document.createElement("canvas");
          canvas.width = 720; canvas.height = 1280;
          const ctx = canvas.getContext("2d");
          const stream = canvas.captureStream(30);
          const rec = new MediaRecorder(stream, { mimeType: "video/webm" });
          const chunks = [];
          rec.ondataavailable = (e) => { if (e.data.size) chunks.push(e.data); };
          rec.start();

          const fps = 30;
          const framesPerSlide = fps * 2;
          const fadeFrames = 12;
          const cleanTitle = videoTitle.trim();
          let curr = await loadImageFromUrl(videoPhotos[0]);
          for (let i = 0; i < videoPhotos.length; i++) {
            const next = i + 1 < videoPhotos.length ? await loadImageFromUrl(videoPhotos[i + 1]) : null;
            for (let f = 0; f < framesPerSlide; f++) {
              ctx.fillStyle = "#000";
              ctx.fillRect(0, 0, canvas.width, canvas.height);
              const drawFn = videoPreserveOriginal ? drawFitCenter : drawCover;
              if (next && f >= framesPerSlide - fadeFrames) {
                const alpha = (f - (framesPerSlide - fadeFrames) + 1) / (fadeFrames + 1);
                drawFn(ctx, curr, canvas.width, canvas.height, 1 - alpha);
                drawFn(ctx, next, canvas.width, canvas.height, alpha);
              } else {
                drawFn(ctx, curr, canvas.width, canvas.height, 1);
              }
              if (videoFrutinovela) {
                drawFrutinovelaBadge(ctx, canvas.width, canvas.height, i + 1);
              }
              if (cleanTitle) {
                drawVideoTitle(ctx, canvas.width, canvas.height, cleanTitle);
              }
              await new Promise((r) => setTimeout(r, 1000 / fps));
            }
            curr.src = "";
            curr = next;
          }
          rec.stop();
          await new Promise((r) => { rec.onstop = r; });
          const blob = new Blob(chunks, { type: "video/webm" });
          const url = URL.createObjectURL(blob);
          const a = document.createElement("a");
          a.href = url; a.download = videoFrutinovela ? "frutinovela-viquis.webm" : "viquis-video.webm"; a.click();
          state.videosCreated += 1;
          saveState();
          showToast("¡Video descargado con tus fotos intactas!");
        } catch {
          showToast("No se pudo exportar el video.");
        }
        openVideoModal();
      };
      body.appendChild(bExport);
    });
  }

  function drawFitCenter(ctx, img, w, h, alpha) {
    ctx.save();
    ctx.globalAlpha = alpha;
    const scale = Math.min(w / img.width, h / img.height);
    const dw = img.width * scale;
    const dh = img.height * scale;
    ctx.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh);
    ctx.restore();
  }

  function drawCover(ctx, img, w, h, alpha) {
    ctx.save();
    ctx.globalAlpha = alpha;
    const scale = Math.max(w / img.width, h / img.height);
    const dw = img.width * scale;
    const dh = img.height * scale;
    ctx.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh);
    ctx.restore();
  }

  function drawFrutinovelaBadge(ctx, w, h, chapter) {
    const label = `FRUTINOVELA · CAP ${chapter}`;
    ctx.save();
    ctx.font = "700 26px sans-serif";
    const tw = ctx.measureText(label).width;
    const bw = tw + 44;
    const bh = 52;
    const bx = (w - bw) / 2;
    const by = h * 0.045;
    ctx.fillStyle = "rgba(22,22,24,0.88)";
    ctx.strokeStyle = "rgba(234,67,53,0.9)";
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.roundRect(bx, by, bw, bh, 26);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = "#fff";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(label, w / 2, by + bh / 2);
    ctx.restore();
  }

  function drawVideoTitle(ctx, w, h, title) {
    ctx.save();
    const grad = ctx.createLinearGradient(0, h * 0.72, 0, h);
    grad.addColorStop(0, "rgba(0,0,0,0)");
    grad.addColorStop(1, "rgba(0,0,0,0.82)");
    ctx.fillStyle = grad;
    ctx.fillRect(0, h * 0.72, w, h * 0.28);
    ctx.font = "700 40px sans-serif";
    ctx.fillStyle = "#fff";
    ctx.textAlign = "center";
    ctx.textBaseline = "bottom";
    ctx.fillText(title, w / 2, h * 0.91, w * 0.86);
    ctx.restore();
  }

  function el(tag, cls, text) {
    const node = document.createElement(tag);
    if (cls) node.className = cls;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  function escapeHtml(s) {
    return s.replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;" }[c]));
  }

  // Event bindings
  document.getElementById("btnHistory").onclick = openHistoryModal;
  document.getElementById("btnModes").onclick = openModesModal;
  document.getElementById("heroModePill").onclick = openModesModal;
  document.getElementById("btnApps").onclick = openAppsModal;
  document.getElementById("btnBottomApps").onclick = openAppsModal;
  document.getElementById("btnSettings").onclick = openSettingsModal;
  document.getElementById("heroUsagePill").onclick = openSettingsModal;
  document.getElementById("btnBrand").onclick = openBrandModal;
  document.getElementById("heroSafetyPill").onclick = openBrandModal;
  document.getElementById("btnBottomPro").onclick = openPlansModal;
  document.getElementById("chipMemory").onclick = openMemoryModal;
  document.getElementById("chipVideo").onclick = openVideoModal;
  document.getElementById("btnCloseModal").onclick = closeModal;
  document.getElementById("modalBackdrop").onclick = (e) => { if (e.target.id === "modalBackdrop") closeModal(); };
  document.getElementById("btnVoiceOrb").onclick = startDictation;

  document.querySelectorAll("[data-prompt]").forEach((btn) => {
    btn.onclick = () => sendPrompt(btn.getAttribute("data-prompt"));
  });

  document.getElementById("btnNotes").onclick = () => {
    openModal("Plantillas rápidas", (body) => {
      [
        ["Resumir texto", "Resume el siguiente texto en 1 idea central y viñetas breves:\n\n"],
        ["Mejorar redacción", "Mejora la redacción del siguiente mensaje:\n\n"],
        ["Convertir en tareas", "Extrae una lista de tareas con prioridad:\n\n"],
        ["Traducir al inglés", "Traduce al inglés de forma natural:\n\n"],
        ["Guion de frutinovela", "Escribe un capítulo divertido y dramático de Frutinovela de 4 escenas listo para Galería a video sobre:\n\n"]
      ].forEach(([title, prefix]) => {
        const b = el("button", "option-card", title);
        b.onclick = () => {
          document.getElementById("composerInput").value = prefix;
          updateComposerButton();
          closeModal();
        };
        body.appendChild(b);
      });
    });
  };

  document.getElementById("btnAttach").onclick = () => {
    const q = activeImageQuota();
    openModal("Adjuntar a Viquis", (body) => {
      const m = el("div", "card");
      m.innerHTML = `<div class="row-between"><span class="muted">Imágenes disponibles: ${Math.max(0, q.limit - q.used)}</span><strong>${q.used} / ${q.limit}</strong></div><p class="muted">${q.resetText}</p>`;
      body.appendChild(m);
      const bi = el("button", "btn btn-sky", "Elegir imagen");
      bi.onclick = () => { closeModal(); document.getElementById("imageInput").click(); };
      const bt = el("button", "btn", "Importar archivo de texto (.txt / .md)");
      bt.onclick = () => { closeModal(); document.getElementById("textFileInput").click(); };
      const bv = el("button", "btn", "Galería a video");
      bv.onclick = openVideoModal;
      body.appendChild(bi); body.appendChild(bt); body.appendChild(bv);
    });
  };

  document.getElementById("imageInput").onchange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      pendingAttachment = { isImage: true, name: file.name, dataUrl: reader.result };
      document.getElementById("attachThumb").src = reader.result;
      document.getElementById("attachThumb").classList.remove("hidden");
      document.getElementById("attachName").textContent = file.name;
      document.getElementById("attachPreview").classList.remove("hidden");
      updateComposerButton();
    };
    reader.readAsDataURL(file);
    e.target.value = "";
  };

  document.getElementById("textFileInput").onchange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const txt = await file.text();
    const inp = document.getElementById("composerInput");
    inp.value = `Resume y destaca los puntos clave de este documento:\n\n${txt.slice(0, 10000)}`;
    applyLiveWordFilter(inp);
    updateComposerButton();
    e.target.value = "";
  };

  document.getElementById("memoryFileInput").onchange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const txt = await file.text();
    const lines = txt.split(/\r?\n/).map((l) => l.replace(/^[-•*\d.)\s]+/, "").trim()).filter((l) => l.length >= 4).slice(0, 50);
    lines.forEach((line) => {
      if (!state.memories.some((m) => m.text.toLowerCase() === line.toLowerCase())) {
        state.memories.unshift({ id: Date.now() + Math.random(), text: line.slice(0, 260), source: "chatgpt" });
      }
    });
    if (lines.length) {
      state.memoryProvider = "chatgpt";
      state.memoryEnabled = true;
      saveState();
      showToast(`Se importaron ${lines.length} recuerdos.`);
      openMemoryModal();
    }
    e.target.value = "";
  };

  document.getElementById("videoPhotosInput").onchange = (e) => {
    const files = Array.from(e.target.files || []);
    videoPhotos = videoPhotos.concat(files.map((f) => URL.createObjectURL(f)));
    e.target.value = "";
    openVideoModal();
  };

  document.getElementById("btnRemoveAttach").onclick = () => {
    clearAttachment();
    updateComposerButton();
  };

  const composer = document.getElementById("composerInput");
  composer.addEventListener("input", () => {
    applyLiveWordFilter(composer);
    composer.style.height = "auto";
    composer.style.height = Math.min(120, composer.scrollHeight) + "px";
    updateComposerButton();
  });
  composer.addEventListener("keydown", (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      sendPrompt();
    }
  });

  document.getElementById("btnVoiceOrSend").onclick = () => {
    if (composer.value.trim().length > 0 || pendingAttachment) sendPrompt();
    else startDictation();
  };

  // Register Service Worker for free Chrome PWA installation
  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  saveState();
  verifyIntegrityRuntime();
  setInterval(() => {
    verifyIntegrityRuntime();
    renderBanBanner();
  }, 1000);
  renderBanBanner();
  updateHeroChrome();
  renderChat();
})();
