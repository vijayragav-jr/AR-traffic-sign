const CATEGORIES = {
  MANDATORY: { label: 'Mandatory', color: '#2563EB', glyph: '●' },
  CAUTIONARY: { label: 'Cautionary', color: '#EF4444', glyph: '▲' },
  INFORMATORY: { label: 'Informatory', color: '#10B981', glyph: '■' }
};

const SIGNS = [
  { id: 'stop', code: 'M-1', name: 'Stop', cat: 'MANDATORY', rule: 'Come to a complete halt before the stop line or intersection and proceed only when safe.', fine: 'Rs. 500 (1st), Rs. 1,500 repeat — Sec 119 / 177 MV Act' },
  { id: 'no_entry', code: 'M-2', name: 'No Entry', cat: 'MANDATORY', rule: 'Entry of all motor vehicles beyond this point is strictly prohibited.', fine: 'Rs. 500 to Rs. 5,000 — Sec 177 / 184 MV Act' },
  { id: 'speed_limit_50', code: 'M-3', name: 'Speed Limit 50', cat: 'MANDATORY', rule: 'Maximum permissible speed on this stretch is 50 km/h.', fine: 'Rs. 1,000 to Rs. 2,000 — Sec 112 / 183 MV Act' },
  { id: 'school_ahead', code: 'C-1', name: 'School Ahead', cat: 'CAUTIONARY', rule: 'School zone ahead where children may suddenly cross the road.', fine: 'Rs. 1,000 to Rs. 5,000 for reckless driving — Sec 184 MV Act' },
  { id: 'sharp_right_turn', code: 'C-2', name: 'Sharp Right Turn', cat: 'CAUTIONARY', rule: 'Alerts motorists of a sharp bend to the right with limited visibility.', fine: 'Rs. 1,000 to Rs. 5,000 for unsafe curve overtaking — Sec 184 MV Act' },
  { id: 'pedestrian_crossing', code: 'C-3', name: 'Pedestrian Crossing', cat: 'CAUTIONARY', rule: 'Zebra crossing ahead where pedestrians have legal right-of-way.', fine: 'Rs. 500 to Rs. 2,000 for failing to yield — Sec 177 / 184 MV Act' },
  { id: 'no_parking', code: 'M-4', name: 'No Parking', cat: 'MANDATORY', rule: 'Parking vehicles along this kerb is prohibited.', fine: 'Rs. 500 to Rs. 1,500 + towing — Sec 122 / 177A MV Act' },
  { id: 'one_way', code: 'M-5', name: 'One Way', cat: 'MANDATORY', rule: 'Traffic may travel only in the single direction shown by the arrow.', fine: 'Rs. 500 to Rs. 5,000 — Sec 177 / 184 MV Act' },
  { id: 'u_turn_prohibited', code: 'M-6', name: 'U-Turn Prohibited', cat: 'MANDATORY', rule: 'Making a U-turn at this junction or median cut is forbidden.', fine: 'Rs. 500 to Rs. 1,500 — Sec 119 / 177 MV Act' },
  { id: 'hospital', code: 'I-1', name: 'Hospital', cat: 'INFORMATORY', rule: 'Hospital ahead — silence zone; give way to ambulances.', fine: 'Rs. 1,000 to Rs. 2,000 for honking — Sec 194F MV Act' },
  { id: 'men_at_work', code: 'C-4', name: 'Men at Work', cat: 'CAUTIONARY', rule: 'Road construction or maintenance workers are active ahead.', fine: 'Rs. 1,000 to Rs. 5,000 for endangering workers — Sec 184 MV Act' },
  { id: 'horn_prohibited', code: 'M-7', name: 'Horn Prohibited', cat: 'MANDATORY', rule: 'Using vehicle horns is banned in this silence zone.', fine: 'Rs. 1,000 (1st), Rs. 2,000 repeat — Sec 194F MV Act' }
];

let bestQuiz = Number(localStorage.getItem('ar_best_quiz') || 0);
let bestStreak = Number(localStorage.getItem('ar_best_streak') || 0);
let simXp = Number(localStorage.getItem('ar_sim_xp') || 0);

function updateHeaderStats() {
  const hp = document.getElementById('homeScorePill');
  if (hp) hp.textContent = `Quiz: ${bestQuiz}/10 • ${simXp} XP ⚡`;
  const sp = document.getElementById('simXpPill');
  if (sp) sp.textContent = `${simXp} XP ⚡`;
  const sb = document.getElementById('homeStreakBadge');
  if (sb) sb.textContent = `10 QUESTIONS • BEST STREAK: ${bestStreak} 🔥`;
}

function updateClock() {
  const el = document.getElementById('statusTime');
  if (el) {
    const d = new Date();
    el.textContent = d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }
}
updateClock();
setInterval(updateClock, 30000);

function speak(text) {
  try {
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(text);
      u.lang = 'en-IN';
      u.rate = 0.96;
      window.speechSynthesis.speak(u);
    }
  } catch (_) {}
}

// ==================== SHARED SIGN CANVAS RENDERER ====================
function drawTrafficSign(ctx, sign, cx, cy, size, withPole = false) {
  ctx.save();
  if (withPole) {
    const poleH = size * 1.05;
    const poleW = Math.max(8, size * 0.1);
    const baseY = cy + poleH;
    // Shadow
    ctx.fillStyle = 'rgba(0,0,0,0.4)';
    ctx.beginPath();
    ctx.ellipse(cx, baseY, size * 0.38, poleW * 0.8, 0, 0, Math.PI * 2);
    ctx.fill();
    // Metallic pole
    const g = ctx.createLinearGradient(cx - poleW / 2, 0, cx + poleW / 2, 0);
    g.addColorStop(0, '#64748b');
    g.addColorStop(0.5, '#e2e8f0');
    g.addColorStop(1, '#334155');
    ctx.fillStyle = g;
    ctx.fillRect(cx - poleW / 2, cy + size * 0.3, poleW, poleH - size * 0.3);
  }

  const r = size * 0.45;
  const sw = Math.max(4, size * 0.085);
  const id = sign.id;

  if (id === 'stop') {
    ctx.beginPath();
    for (let i = 0; i < 8; i++) {
      const a = Math.PI / 8 + i * Math.PI / 4;
      const x = cx + r * Math.cos(a), y = cy + r * Math.sin(a);
      i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y);
    }
    ctx.closePath();
    ctx.fillStyle = '#dc2626';
    ctx.fill();
    ctx.lineWidth = sw * 0.45;
    ctx.strokeStyle = '#fff';
    ctx.stroke();
  } else if (sign.cat === 'CAUTIONARY') {
    ctx.beginPath();
    ctx.moveTo(cx, cy - r);
    ctx.lineTo(cx + r, cy + r * 0.85);
    ctx.lineTo(cx - r, cy + r * 0.85);
    ctx.closePath();
    ctx.fillStyle = '#fff';
    ctx.fill();
    ctx.lineWidth = sw;
    ctx.strokeStyle = '#ef4444';
    ctx.lineJoin = 'round';
    ctx.stroke();
  } else if (sign.cat === 'INFORMATORY') {
    ctx.fillStyle = '#10b981';
    ctx.fillRect(cx - r, cy - r, r * 2, r * 2);
    ctx.fillStyle = '#fff';
    ctx.fillRect(cx - r * 0.72, cy - r * 0.72, r * 1.44, r * 1.44);
  } else {
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.fillStyle = id === 'one_way' || id === 'no_parking' ? '#2563eb' : (id === 'no_entry' ? '#dc2626' : '#fff');
    ctx.fill();
    ctx.lineWidth = id === 'one_way' || id === 'no_entry' ? sw * 0.35 : sw;
    ctx.strokeStyle = id === 'one_way' || id === 'no_entry' ? '#fff' : '#ef4444';
    ctx.stroke();
  }

  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.font = `900 ${Math.round(size * 0.22)}px system-ui`;
  if (id === 'stop') { ctx.fillStyle = '#fff'; ctx.fillText('STOP', cx, cy); }
  else if (id === 'no_entry') { ctx.fillStyle = '#fff'; ctx.fillRect(cx - r * 0.6, cy - r * 0.16, r * 1.2, r * 0.32); }
  else if (id === 'speed_limit_50') { ctx.fillStyle = '#0f172a'; ctx.font = `900 ${Math.round(size * 0.34)}px system-ui`; ctx.fillText('50', cx, cy); }
  else if (id === 'no_parking') {
    ctx.fillStyle = '#fff'; ctx.font = `900 ${Math.round(size * 0.34)}px system-ui`; ctx.fillText('P', cx, cy);
    ctx.strokeStyle = '#ef4444'; ctx.lineWidth = sw; ctx.beginPath(); ctx.moveTo(cx - r * 0.55, cy - r * 0.55); ctx.lineTo(cx + r * 0.55, cy + r * 0.55); ctx.stroke();
  } else if (id === 'one_way') {
    ctx.strokeStyle = '#fff'; ctx.lineWidth = sw * 0.85; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.moveTo(cx, cy + r * 0.45); ctx.lineTo(cx, cy - r * 0.4); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(cx - r * 0.28, cy - r * 0.12); ctx.lineTo(cx, cy - r * 0.45); ctx.lineTo(cx + r * 0.28, cy - r * 0.12); ctx.stroke();
  } else if (id === 'hospital') {
    ctx.fillStyle = '#ef4444';
    ctx.fillRect(cx - r * 0.32, cy - r * 0.22, r * 0.64, r * 0.18);
    ctx.fillRect(cx - r * 0.09, cy - r * 0.45, r * 0.18, r * 0.64);
    ctx.fillStyle = '#0f172a';
    ctx.fillRect(cx - r * 0.38, cy + r * 0.26, r * 0.76, r * 0.16);
  } else {
    ctx.fillStyle = '#0f172a';
    ctx.font = `900 ${Math.round(size * 0.15)}px system-ui`;
    ctx.fillText(sign.name.split(' ')[0].toUpperCase(), cx, cy + (sign.cat === 'CAUTIONARY' ? r * 0.25 : 0));
  }
  ctx.restore();
}

// ==================== DAILY TIP & TABS ====================
const TIPS = [
  'Red Octagon means STOP — always halt completely before the white stop line.',
  'Never honk near Hospitals or Schools — silence zone fines start at Rs. 1,000.',
  'Slow down before entering a Sharp Turn, never in the middle of the bend.',
  'Pedestrians always have legal right-of-way at a Zebra Crossing.'
];
document.getElementById('dailyTip').textContent = TIPS[new Date().getDate() % TIPS.length];

function openScreen(name) {
  document.querySelectorAll('.app-screen').forEach(s => s.classList.remove('active'));
  const target = document.getElementById('screen-' + name);
  if (target) target.classList.add('active');
  setTimeout(resizeAllCanvases, 30);
}

document.querySelectorAll('[data-open]').forEach(btn => {
  btn.addEventListener('click', () => openScreen(btn.dataset.open));
});
document.querySelectorAll('[data-back]').forEach(btn => {
  btn.addEventListener('click', () => openScreen('home'));
});

// ==================== MODULE 1: LIVE CAMERA AR SIGN PLACER ====================
const arCanvas = document.getElementById('arCanvas');
const arCtx = arCanvas.getContext('2d');
const arVideo = document.getElementById('arVideo');
let arCameraActive = false;
let selectedArSign = SIGNS[0];
let placedSigns = [];
let activePlaced = null;
let draggingPlaced = null;

function buildArCarousel() {
  const wrap = document.getElementById('arCarousel');
  wrap.innerHTML = '';
  SIGNS.forEach(sign => {
    const item = document.createElement('button');
    item.className = 'carousel-item' + (sign.id === selectedArSign.id ? ' active' : '');
    const c = document.createElement('canvas');
    c.width = 48; c.height = 48;
    drawTrafficSign(c.getContext('2d'), sign, 24, 24, 44, false);
    const label = document.createElement('span');
    label.textContent = sign.name;
    item.append(c, label);
    item.onclick = () => {
      selectedArSign = sign;
      buildArCarousel();
    };
    wrap.appendChild(item);
  });
}

document.getElementById('btnStartCamAr').onclick = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
    arVideo.srcObject = stream;
    arVideo.style.display = 'block';
    arCameraActive = true;
    document.getElementById('btnStartCamAr').textContent = 'Camera Active ✓';
  } catch (_) {
    alert('Camera unavailable or denied — Simulated Road Mode remains active!');
  }
};

document.getElementById('btnClearAr').onclick = () => {
  placedSigns = [];
  activePlaced = null;
  document.getElementById('arControls').hidden = true;
  document.getElementById('arInfoCard').hidden = true;
};

document.getElementById('arZoomIn').onclick = () => { if (activePlaced) activePlaced.scale = Math.min(2.2, activePlaced.scale * 1.15); };
document.getElementById('arZoomOut').onclick = () => { if (activePlaced) activePlaced.scale = Math.max(0.5, activePlaced.scale * 0.85); };
document.getElementById('arTiltSlider').oninput = e => { if (activePlaced) activePlaced.tilt = Number(e.target.value); };
document.getElementById('arSpeakBtn').onclick = () => { if (activePlaced) speak(`${activePlaced.sign.name}. ${activePlaced.sign.rule}. Fine: ${activePlaced.sign.fine}`); };

function selectArObject(obj) {
  activePlaced = obj;
  document.getElementById('arControls').hidden = false;
  document.getElementById('arTiltSlider').value = obj.tilt;
  const cat = CATEGORIES[obj.sign.cat];
  const badge = document.getElementById('arInfoBadge');
  badge.textContent = `${cat.glyph} ${cat.label.toUpperCase()} • ${obj.sign.code}`;
  badge.style.background = cat.color;
  document.getElementById('arInfoTitle').textContent = obj.sign.name;
  document.getElementById('arInfoRule').textContent = 'Rule: ' + obj.sign.rule;
  document.getElementById('arInfoFine').textContent = 'Fine: ' + obj.sign.fine;
  document.getElementById('arInfoCard').hidden = false;
}

arCanvas.addEventListener('pointerdown', e => {
  const rect = arCanvas.getBoundingClientRect();
  const x = e.clientX - rect.left, y = e.clientY - rect.top;
  const hit = placedSigns.find(p => Math.hypot(p.x - x, p.y - y) < 55 * p.scale);
  if (hit) {
    draggingPlaced = hit;
    selectArObject(hit);
  } else {
    const obj = { sign: selectedArSign, x, y, scale: 1, tilt: 0 };
    placedSigns.push(obj);
    selectArObject(obj);
  }
});
arCanvas.addEventListener('pointermove', e => {
  if (!draggingPlaced) return;
  const rect = arCanvas.getBoundingClientRect();
  draggingPlaced.x = e.clientX - rect.left;
  draggingPlaced.y = e.clientY - rect.top;
});
window.addEventListener('pointerup', () => { draggingPlaced = null; });

function renderArPlacer() {
  const w = arCanvas.width, h = arCanvas.height;
  arCtx.clearRect(0, 0, w, h);
  const horizon = h * 0.45;
  if (!arCameraActive) {
    const sky = arCtx.createLinearGradient(0, 0, 0, horizon);
    sky.addColorStop(0, '#1e3a8a'); sky.addColorStop(1, '#38bdf8');
    arCtx.fillStyle = sky; arCtx.fillRect(0, 0, w, horizon);
    arCtx.fillStyle = '#065f46'; arCtx.fillRect(0, horizon, w, h - horizon);
    arCtx.fillStyle = '#334155';
    arCtx.beginPath(); arCtx.moveTo(w * 0.36, horizon); arCtx.lineTo(w * 0.64, horizon); arCtx.lineTo(w * 0.94, h); arCtx.lineTo(w * 0.06, h); arCtx.closePath(); arCtx.fill();
  }
  // AR Grid + Crosshair
  arCtx.strokeStyle = 'rgba(56,189,248,0.3)'; arCtx.lineWidth = 1.5;
  for (let i = 1; i <= 5; i++) {
    const y = horizon + (h - horizon) * (i / 5) * (i / 5);
    arCtx.beginPath(); arCtx.moveTo(0, y); arCtx.lineTo(w, y); arCtx.stroke();
  }
  arCtx.strokeStyle = 'rgba(56,189,248,0.8)'; arCtx.lineWidth = 2.5;
  arCtx.beginPath(); arCtx.arc(w / 2, h * 0.42, 22, 0, Math.PI * 2); arCtx.stroke();

  placedSigns.forEach(p => {
    arCtx.save();
    arCtx.translate(p.x, p.y);
    const skewX = Math.cos((p.tilt * Math.PI) / 180);
    arCtx.scale(p.scale * Math.max(0.35, Math.abs(skewX)), p.scale);
    drawTrafficSign(arCtx, p.sign, 0, 0, 88, true);
    arCtx.restore();
  });
}

// ==================== MODULE 2: AR DRIVING SIMULATOR ====================
const simCanvas = document.getElementById('simCanvas');
const simCtx = simCanvas.getContext('2d');
const SIM_SCENARIOS = [
  { title: 'Uncontrolled Intersection: STOP Sign', sign: SIGNS[0], expected: 'BRAKE', ok: 'Excellent! Full Brake brings your vehicle to a complete halt before the stop line.', bad: 'Danger! A red octagonal STOP sign requires Full Brake.' },
  { title: 'School Zone Ahead — Children Crossing', sign: SIGNS[3], expected: 'SLOW', ok: 'Safe driving! Slowing down below 25 km/h protects students.', bad: 'Unsafe! In a School Ahead zone, you must Slow Down.' },
  { title: 'Sharp Right Turn Ahead', sign: SIGNS[4], expected: 'RIGHT', ok: 'Great control! Steering smoothly right keeps your car safely in lane.', bad: 'Watch out! Steer Right smoothly and avoid overtaking on bends.' },
  { title: 'Zebra Pedestrian Crossing Ahead', sign: SIGNS[5], expected: 'BRAKE', ok: 'Well done! Pedestrians have right-of-way; Full Brake keeps them safe.', bad: 'Hazard! Apply Full Brake to yield at pedestrian crossings.' },
  { title: 'Urban Speed Limit 50 km/h', sign: SIGNS[2], expected: 'SLOW', ok: 'Spot on! Slowing down keeps you compliant with Section 112 MV Act.', bad: 'Overspeeding risk! Slow Down to stay within the speed limit.' },
  { title: 'One-Way Traffic Corridor', sign: SIGNS[7], expected: 'MAINTAIN', ok: 'Smart! Maintaining steady speed in the permitted direction keeps traffic flowing.', bad: 'Follow the arrow! Maintain Speed in the permitted one-way lane.' }
];
let simIdx = 0, simAnswered = false, simState = 'NEUTRAL', simCarProg = 0.1, simSteer = 0, simDash = 0;

function loadSimScenario() {
  simAnswered = false; simState = 'NEUTRAL'; simCarProg = 0.1; simSteer = 0;
  const s = SIM_SCENARIOS[simIdx];
  document.getElementById('simTitle').textContent = `Scenario ${simIdx + 1}/${SIM_SCENARIOS.length}: ${s.title}`;
  document.getElementById('simFeedbackCard').hidden = true;
}

document.querySelectorAll('.p-btn').forEach(btn => {
  btn.onclick = () => {
    if (simAnswered) return;
    simAnswered = true;
    const act = btn.dataset.action;
    const s = SIM_SCENARIOS[simIdx];
    const ok = act === s.expected;
    simSteer = act === 'LEFT' ? -0.18 : (act === 'RIGHT' ? 0.18 : 0);
    simState = ok ? 'SAFE' : 'HAZARD';
    simCarProg = ok ? 0.45 : 0.68;
    if (ok) {
      simXp += 100;
      localStorage.setItem('ar_sim_xp', simXp);
      updateHeaderStats();
    }
    const st = document.getElementById('simFeedbackStatus');
    st.textContent = ok ? '✓ SAFE MANEUVER (+100 XP)' : '⚠ HAZARD DETECTED';
    st.style.color = ok ? '#34d399' : '#f87171';
    document.getElementById('simFeedbackText').textContent = ok ? s.ok : s.bad;
    document.getElementById('simFeedbackCard').hidden = false;
    speak(ok ? s.ok : s.bad);
  };
});
document.getElementById('btnNextSim').onclick = () => { simIdx = (simIdx + 1) % SIM_SCENARIOS.length; loadSimScenario(); };

function renderSimulator() {
  const w = simCanvas.width, h = simCanvas.height;
  simCtx.clearRect(0, 0, w, h);
  const horizon = h * 0.24;
  const sky = simCtx.createLinearGradient(0, 0, 0, horizon);
  sky.addColorStop(0, '#0f172a'); sky.addColorStop(1, '#1e3a8a');
  simCtx.fillStyle = sky; simCtx.fillRect(0, 0, w, horizon);
  simCtx.fillStyle = '#064e3b'; simCtx.fillRect(0, horizon, w, h - horizon);

  simCtx.beginPath();
  simCtx.moveTo(w * 0.36, horizon); simCtx.lineTo(w * 0.64, horizon);
  simCtx.lineTo(w * 0.92, h); simCtx.lineTo(w * 0.08, h); simCtx.closePath();
  simCtx.fillStyle = '#1e293b'; simCtx.fill();
  if (simState === 'SAFE') { simCtx.fillStyle = 'rgba(16,185,129,0.25)'; simCtx.fill(); }
  if (simState === 'HAZARD') { simCtx.fillStyle = 'rgba(239,68,68,0.32)'; simCtx.fill(); }

  simCtx.strokeStyle = simState === 'SAFE' ? '#34d399' : (simState === 'HAZARD' ? '#f87171' : '#38bdf8');
  simCtx.lineWidth = 4; simCtx.stroke();

  simDash = (simDash + 2.5) % 60;
  simCtx.save();
  simCtx.setLineDash([28, 22]); simCtx.lineDashOffset = -simDash;
  simCtx.strokeStyle = '#fbbf24'; simCtx.lineWidth = 4;
  simCtx.beginPath(); simCtx.moveTo(w / 2, horizon + 8); simCtx.lineTo(w / 2, h); simCtx.stroke();
  simCtx.restore();

  if (simState === 'NEUTRAL') {
    simCarProg += 0.003;
    if (simCarProg > 0.7) simCarProg = 0.08;
  }

  // Roadside sign
  drawTrafficSign(simCtx, SIM_SCENARIOS[simIdx].sign, w * 0.76, horizon + (h - horizon) * 0.22, 76, true);

  // Mini car
  const cy = h - (h - horizon) * (0.14 + simCarProg * 0.62);
  const sc = 1 - simCarProg * 0.4;
  const cw = 64 * sc, ch = 92 * sc, cx = w / 2 + simSteer * w * 0.4;
  simCtx.fillStyle = '#0ea5e9';
  simCtx.fillRect(cx - cw / 2, cy - ch / 2, cw, ch);
  simCtx.fillStyle = '#0f172a';
  simCtx.fillRect(cx - cw * 0.36, cy - ch * 0.22, cw * 0.72, ch * 0.44);
  simCtx.fillStyle = simState === 'SAFE' ? '#ff1744' : '#991b1b';
  simCtx.fillRect(cx - cw * 0.42, cy + ch * 0.38, cw * 0.26, 8 * sc);
  simCtx.fillRect(cx + cw * 0.16, cy + ch * 0.38, cw * 0.26, 8 * sc);
}

// ==================== MODULE 3: AR INTERSECTION ARCHITECT ====================
const jCanvas = document.getElementById('junctionCanvas');
const jCtx = jCanvas.getContext('2d');
const J_ITEMS = [
  { id: 'STOP', label: 'Stop', color: '#dc2626', isSign: true },
  { id: 'NO_ENTRY', label: 'No Entry', color: '#dc2626', isSign: true },
  { id: 'ONE_WAY', label: 'One Way', color: '#2563eb', isSign: true },
  { id: 'SPEED_30', label: 'Limit 30', color: '#dc2626', isSign: true },
  { id: 'PEDESTRIAN', label: 'Pedestrian', color: '#ef4444', isSign: true },
  { id: 'NO_UTURN', label: 'No U-Turn', color: '#dc2626', isSign: true },
  { id: 'ZEBRA', label: 'Zebra', color: '#ffffff', isSign: false },
  { id: 'HUMP', label: 'Speed Hump', color: '#f59e0b', isSign: false }
];
let activeJBrush = J_ITEMS[0];
let jPlaced = [], jDrag = null, jHotspots = [], jCompliant = false, jSimOn = false, jSimT = 0;

function buildJunctionPalette() {
  const wrap = document.getElementById('junctionPalette');
  wrap.innerHTML = '';
  J_ITEMS.forEach(it => {
    const b = document.createElement('button');
    b.className = 'palette-btn' + (it.id === activeJBrush.id ? ' active' : '');
    b.textContent = it.label;
    b.onclick = () => { activeJBrush = it; buildJunctionPalette(); };
    wrap.appendChild(b);
  });
}

jCanvas.addEventListener('pointerdown', e => {
  const r = jCanvas.getBoundingClientRect();
  const nx = (e.clientX - r.left) / r.width, ny = (e.clientY - r.top) / r.height;
  const hit = jPlaced.find(p => Math.hypot(p.x - nx, p.y - ny) < 0.08);
  if (hit) { jDrag = hit; }
  else { jPlaced.push({ item: activeJBrush, x: nx, y: ny }); jHotspots = []; jCompliant = false; }
});
jCanvas.addEventListener('pointermove', e => {
  if (!jDrag) return;
  const r = jCanvas.getBoundingClientRect();
  jDrag.x = Math.max(0.06, Math.min(0.94, (e.clientX - r.left) / r.width));
  jDrag.y = Math.max(0.1, Math.min(0.9, (e.clientY - r.top) / r.height));
});
window.addEventListener('pointerup', () => { jDrag = null; });

document.getElementById('btnClearJunction').onclick = () => {
  jPlaced = []; jHotspots = []; jCompliant = false; jSimOn = false;
  document.getElementById('junctionReportCard').hidden = true;
};

document.getElementById('btnRunInspect').onclick = () => {
  jSimOn = true; jHotspots = []; jCompliant = false;
  const hasStop = jPlaced.some(p => p.item.id === 'STOP' || p.item.id === 'SPEED_30');
  const hasZebra = jPlaced.some(p => p.item.id === 'ZEBRA');
  const hasCalm = jPlaced.some(p => p.item.id === 'HUMP' || p.item.id === 'PEDESTRIAN');
  const oneWays = jPlaced.filter(p => p.item.id === 'ONE_WAY');
  let title, text;
  if (oneWays.length >= 2) {
    jHotspots.push({ x: oneWays[0].x, y: oneWays[0].y });
    title = '⚠ Contradictory One-Way Signs Detected';
    text = 'Multiple One-Way signs conflict at the junction. Replace one with a Stop sign on the minor road.';
  } else if (!hasStop) {
    jHotspots.push({ x: 0.28, y: 0.56 });
    title = '⚠ Uncontrolled Minor Road Approach';
    text = 'Place a Stop or Limit 30 sign on the minor road approach highlighted in amber/red.';
  } else if (!hasZebra) {
    jHotspots.push({ x: 0.5, y: 0.68 });
    title = '⚠ Missing Pedestrian Zebra Crossing';
    text = 'Place a Zebra Crossing across the main road approach for safe pedestrian crossing.';
  } else if (!hasCalm) {
    jHotspots.push({ x: 0.64, y: 0.68 });
    title = '⚠ Add Speed Calming Before Crossing';
    text = 'Add a Speed Hump or Pedestrian warning sign ahead of the zebra crossing for 100% RTO compliance.';
  } else {
    jCompliant = true;
    simXp += 150;
    localStorage.setItem('ar_sim_xp', simXp);
    updateHeaderStats();
    title = '✓ 100% Safe RTO Compliant Junction (+150 XP)';
    text = 'Great job! Your junction has Stop control, Zebra Crossing markings, and speed calming.';
  }
  const tEl = document.getElementById('junctionReportTitle');
  tEl.textContent = title;
  tEl.style.color = jCompliant ? '#34d399' : '#fbbf24';
  document.getElementById('junctionReportText').textContent = text;
  document.getElementById('junctionReportCard').hidden = false;
  speak(text);
};

function renderJunction() {
  const w = jCanvas.width, h = jCanvas.height;
  jCtx.clearRect(0, 0, w, h);
  jCtx.fillStyle = '#0f172a'; jCtx.fillRect(0, 0, w, h);
  const cx = w * 0.5, cy = h * 0.52, rh = Math.min(w, h) * 0.16;
  jCtx.fillStyle = '#1e293b';
  jCtx.fillRect(cx - rh, 0, rh * 2, h);
  jCtx.fillRect(0, cy - rh, w, rh * 2);
  jCtx.strokeStyle = jCompliant ? '#34d399' : '#38bdf8';
  jCtx.lineWidth = 3;
  jCtx.strokeRect(cx - rh, cy - rh, rh * 2, rh * 2);

  jPlaced.forEach(p => {
    const x = p.x * w, y = p.y * h;
    if (p.item.id === 'ZEBRA') {
      jCtx.fillStyle = '#fff';
      for (let i = -2; i <= 2; i++) jCtx.fillRect(x + i * 16 - 5, y - 16, 10, 32);
    } else if (p.item.id === 'HUMP') {
      jCtx.fillStyle = '#f59e0b'; jCtx.fillRect(x - 36, y - 8, 72, 16);
    } else {
      jCtx.fillStyle = '#cbd5e1'; jCtx.fillRect(x - 3, y - 28, 6, 30);
      jCtx.beginPath(); jCtx.arc(x, y - 36, 22, 0, Math.PI * 2);
      jCtx.fillStyle = p.item.color; jCtx.fill();
      jCtx.lineWidth = 2.5; jCtx.strokeStyle = '#fff'; jCtx.stroke();
      jCtx.fillStyle = '#fff'; jCtx.font = 'bold 10px system-ui'; jCtx.textAlign = 'center'; jCtx.textBaseline = 'middle';
      jCtx.fillText(p.item.label, x, y - 36);
    }
  });

  if (jSimOn) {
    jSimT = (jSimT + 0.008) % 1;
    const hasCtrl = jPlaced.some(p => p.item.id === 'STOP' || p.item.id === 'SPEED_30' || p.item.id === 'HUMP');
    jCtx.fillStyle = '#38bdf8';
    jCtx.fillRect(cx + rh * 0.25, h * (0.95 - jSimT * 0.9) - 18, 24, 36);
    const eastP = hasCtrl ? Math.min(jSimT * 1.2, 0.34) : jSimT;
    jCtx.fillStyle = hasCtrl ? '#34d399' : '#f87171';
    jCtx.fillRect(w * (0.05 + eastP * 0.9) - 18, cy + rh * 0.25, 36, 24);
  }

  jHotspots.forEach(pt => {
    const r = 30 + Math.sin(Date.now() / 160) * 8;
    jCtx.beginPath(); jCtx.arc(pt.x * w, pt.y * h, r, 0, Math.PI * 2);
    jCtx.fillStyle = 'rgba(239,68,68,0.32)'; jCtx.fill();
    jCtx.strokeStyle = '#f59e0b'; jCtx.lineWidth = 4; jCtx.stroke();
  });
}

// ==================== MODULE 4: ENCYCLOPEDIA ====================
let activeCat = 'ALL';
function renderCatalog() {
  const q = document.getElementById('catalogSearch').value.trim().toLowerCase();
  const grid = document.getElementById('catalogGrid');
  grid.innerHTML = '';
  SIGNS.filter(s => (activeCat === 'ALL' || s.cat === activeCat) &&
    (!q || s.name.toLowerCase().includes(q) || s.rule.toLowerCase().includes(q) || s.code.toLowerCase().includes(q)))
    .forEach(s => {
      const cat = CATEGORIES[s.cat];
      const card = document.createElement('div');
      card.className = 'sign-card';
      const c = document.createElement('canvas'); c.width = 64; c.height = 64;
      drawTrafficSign(c.getContext('2d'), s, 32, 32, 58, false);
      const body = document.createElement('div');
      body.innerHTML = `<span class="cat-badge" style="background:${cat.color}">${cat.glyph} ${cat.label.toUpperCase()} • ${s.code}</span>
        <h4>${s.name}</h4><p>${s.rule}</p><p class="fine" style="color:#b45309">${s.fine}</p>`;
      const spk = document.createElement('button');
      spk.className = 'speak-sm'; spk.textContent = '🔊 Listen';
      spk.onclick = () => speak(`${s.name}. ${s.rule}. Fine: ${s.fine}`);
      body.appendChild(spk);
      card.append(c, body);
      grid.appendChild(card);
    });
}
document.getElementById('catalogSearch').oninput = renderCatalog;
document.querySelectorAll('#catalogFilters .m-chip').forEach(ch => {
  ch.onclick = () => {
    document.querySelectorAll('#catalogFilters .m-chip').forEach(x => x.classList.remove('active'));
    ch.classList.add('active');
    activeCat = ch.dataset.cat;
    renderCatalog();
  };
});

// ==================== MODULE 5: 10-QUESTION QUIZ ====================
let qDeck = [], qIdx = 0, qScore = 0, qStreak = 0, qMaxStreak = 0, qAnswered = false;
function startQuiz() {
  qDeck = [...SIGNS].sort(() => Math.random() - 0.5).slice(0, 10);
  qIdx = 0; qScore = 0; qStreak = 0; qMaxStreak = 0;
  document.getElementById('quizDoneArea').hidden = true;
  document.getElementById('quizPlayArea').hidden = false;
  showQuizQuestion();
}
function showQuizQuestion() {
  qAnswered = false;
  const target = qDeck[qIdx];
  document.getElementById('quizCounter').textContent = `Question ${qIdx + 1} / 10`;
  document.getElementById('quizStreakPill').textContent = `Streak: ${qStreak} 🔥`;
  document.getElementById('quizProgressFill').style.width = `${((qIdx + 1) * 10)}%`;
  const qc = document.getElementById('quizSignCanvas');
  const ctx = qc.getContext('2d');
  ctx.clearRect(0, 0, qc.width, qc.height);
  drawTrafficSign(ctx, target, qc.width / 2, qc.height / 2, qc.width * 0.85, false);

  const opts = [target, ...SIGNS.filter(s => s.id !== target.id).sort(() => Math.random() - 0.5).slice(0, 3)]
    .sort(() => Math.random() - 0.5);
  const wrap = document.getElementById('quizOptions');
  wrap.innerHTML = '';
  document.getElementById('quizFeedback').textContent = '';
  document.getElementById('btnQuizNext').hidden = true;

  opts.forEach(opt => {
    const b = document.createElement('button');
    b.className = 'quiz-opt';
    b.textContent = opt.name;
    b.onclick = () => {
      if (qAnswered) return;
      qAnswered = true;
      const ok = opt.id === target.id;
      if (ok) { qScore++; qStreak++; qMaxStreak = Math.max(qMaxStreak, qStreak); }
      else { qStreak = 0; }
      Array.from(wrap.children).forEach((btn, i) => {
        if (opts[i].id === target.id) btn.classList.add('correct');
        else if (btn === b) btn.classList.add('wrong');
      });
      document.getElementById('quizStreakPill').textContent = `Streak: ${qStreak} 🔥`;
      const fb = document.getElementById('quizFeedback');
      fb.textContent = ok ? `✓ Correct! ${target.rule}` : `✗ Incorrect! That sign is ${target.name}.`;
      fb.style.color = ok ? '#059669' : '#dc2626';
      const nxt = document.getElementById('btnQuizNext');
      nxt.textContent = qIdx === 9 ? 'See Final Score 🏆' : 'Next Question →';
      nxt.hidden = false;
    };
    wrap.appendChild(b);
  });
}
document.getElementById('btnQuizNext').onclick = () => {
  qIdx++;
  if (qIdx >= 10) {
    bestQuiz = Math.max(bestQuiz, qScore);
    bestStreak = Math.max(bestStreak, qMaxStreak);
    localStorage.setItem('ar_best_quiz', bestQuiz);
    localStorage.setItem('ar_best_streak', bestStreak);
    updateHeaderStats();
    const pct = qScore * 10;
    document.getElementById('quizFinalTitle').textContent = pct >= 80 ? 'Road Safety Champion!' : 'Great Effort!';
    document.getElementById('quizFinalScore').textContent = `${qScore} / 10 (${pct}%)`;
    document.getElementById('quizFinalStreak').textContent = `Best Streak: ${qMaxStreak} 🔥`;
    document.getElementById('quizPlayArea').hidden = true;
    document.getElementById('quizDoneArea').hidden = false;
  } else {
    showQuizQuestion();
  }
};
document.getElementById('btnQuizRestart').onclick = startQuiz;

// ==================== ANIMATION LOOP & RESIZE ====================
function resizeAllCanvases() {
  [arCanvas, simCanvas, jCanvas].forEach(c => {
    const r = c.parentElement.getBoundingClientRect();
    if (r.width > 0 && r.height > 0) {
      c.width = r.width;
      c.height = r.height;
    }
  });
}
window.addEventListener('resize', resizeAllCanvases);

function loop() {
  renderArPlacer();
  renderSimulator();
  renderJunction();
  requestAnimationFrame(loop);
}

updateHeaderStats();
buildArCarousel();
loadSimScenario();
buildJunctionPalette();
renderCatalog();
startQuiz();
resizeAllCanvases();
requestAnimationFrame(loop);
