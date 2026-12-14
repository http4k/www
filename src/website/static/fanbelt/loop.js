// Fanbelt's change loop, shared by the presentation and the product page.
// FanbeltLoop.mount(element, { active, onStop, caption, captionIn, seat }) draws the loop into element; it plays while active() is true.
// onStop(name) runs as the marble reaches each stop; caption: false hides the caption; captionIn shows it in that element, outside the drawing; seat fixes Ann's seat (3 is F12) instead of stepping each lap.
window.FanbeltLoop = {
  mount(root, { active = () => true, onStop = () => {}, caption: showCaption = true, captionIn, seat: fixedSeat } = {}) {
    root.innerHTML = `<svg class="loopy" viewBox="0 0 1664 620" role="img" aria-label="A belt round two pulleys, turning one way. A click leaves Ann's browser, goes to a route, then your operation, which changes the state. After commit the bus pulley sends an empty topic, your regions re-read the state, and the stream sends new HTML back to Ann and Bob.">
    <defs>
      <path id="belt" d="M196,126 L1460,126 A160,160 0 0 1 1460,446 L196,446 A160,160 0 0 1 196,126 Z"/>
    </defs>

    <text class="cap" x="196" y="70">Browsers</text>

    <!-- inside the loop: the key, the reply note, the state -->
    <line class="leader" x1="560" y1="200" x2="560" y2="216"/>
    <text class="note" x="560" y="238">the POST gets back</text>
    <text class="note" x="560" y="262">errors cleared, no HTML</text>

    <rect class="key-you" x="420" y="306" width="24" height="24" rx="5"/>
    <text class="key" x="458" y="326">your code</text>
    <rect class="key-lib" x="420" y="344" width="24" height="24" rx="5"/>
    <text class="key" x="458" y="364">the library</text>

    <g class="wire" id="write">
      <line x1="960" y1="142" x2="960" y2="200"/>
      <path d="M950,198 l10,14 l10,-14 z"/>
      <text x="944" y="186">writes</text>
      <circle class="drop" id="write-drop" cx="960" cy="142" r="7"/>
    </g>
    <g class="db" id="db">
      <path d="M880,230 v100 a80,16 0 0 0 160,0 v-100"/>
      <ellipse cx="960" cy="230" rx="80" ry="16"/>
      <text x="960" y="296">State</text>
    </g>
    <g class="wire" id="pull">
      <line x1="960" y1="352" x2="960" y2="414"/>
      <path d="M950,412 l10,14 l10,-14 z"/>
      <text x="944" y="396">re-reads</text>
      <circle class="drop" id="pull-drop" cx="960" cy="352" r="7"/>
    </g>

    <!-- left pulley: the browsers -->
    <circle class="rim" cx="196" cy="286" r="146"/>
    <g class="teeth" id="teethL"></g>
    <g class="st" data-stop="browser arrive">
      <circle class="hub" cx="196" cy="286" r="126"/>
    </g>
    <g class="frame" id="frameAnn" transform="translate(110 200)">
      <rect class="win" width="172" height="76" rx="10"/>
      <rect class="bar" x="1" y="1" width="170" height="20" rx="9"/>
      <circle class="dot" cx="14" cy="11" r="3.5"/><circle class="dot" cx="26" cy="11" r="3.5"/><circle class="dot" cx="38" cy="11" r="3.5"/>
      <text x="160" y="16">Ann</text>
      <g transform="translate(15 40)">
        <rect class="seat" x="0" width="18" height="14" rx="3"/><rect class="seat" x="25" width="18" height="14" rx="3"/><rect class="seat" x="50" width="18" height="14" rx="3"/>
        <rect class="seat" id="seatAnn" x="75" width="18" height="14" rx="3"/><rect class="seat" x="100" width="18" height="14" rx="3"/><rect class="seat" x="125" width="18" height="14" rx="3"/>
      </g>
      <circle class="ring-up" id="ringAnn" cx="99" cy="47" r="10" opacity="0"/>
      <circle class="ping" id="ping" cx="99" cy="47" r="10" opacity="0"/>
      <path class="cursor" id="cursor" transform="translate(0 0)" d="M99,49 l0,22 l6,-5 l4,9 l4,-2 l-4,-9 l8,0 z" opacity="0"/>
    </g>
    <g class="frame" id="frameBob" transform="translate(110 296)">
      <rect class="win" width="172" height="76" rx="10"/>
      <rect class="bar" x="1" y="1" width="170" height="20" rx="9"/>
      <circle class="dot" cx="14" cy="11" r="3.5"/><circle class="dot" cx="26" cy="11" r="3.5"/><circle class="dot" cx="38" cy="11" r="3.5"/>
      <text x="160" y="16">Bob</text>
      <g transform="translate(15 40)">
        <rect class="seat" x="0" width="18" height="14" rx="3"/><rect class="seat" x="25" width="18" height="14" rx="3"/><rect class="seat" x="50" width="18" height="14" rx="3"/>
        <rect class="seat" id="seatBob" x="75" width="18" height="14" rx="3"/><rect class="seat" x="100" width="18" height="14" rx="3"/><rect class="seat" x="125" width="18" height="14" rx="3"/>
      </g>
      <circle class="ring-up" id="ringBob" cx="99" cy="47" r="10" opacity="0"/>
    </g>

    <!-- right pulley: the bus -->
    <circle class="rim" cx="1460" cy="286" r="146"/>
    <g class="teeth" id="teethR"></g>
    <g class="st" data-stop="bus">
      <circle class="hub" cx="1460" cy="286" r="126"/>
      <text class="t" x="1460" y="222">Bus</text>
      <text class="s" x="1460" y="346">a topic: the name</text>
      <text class="s" x="1460" y="370">of what changed</text>
    </g>

    <!-- the belt -->
    <use href="#belt" class="band"/>
    <use href="#belt" class="band-in"/>
    <g id="chevrons"></g>
    <use href="#belt" class="trail" id="trail"/>

    <g class="commit" id="commit">
      <line x1="1250" y1="108" x2="1250" y2="144"/>
      <text x="1250" y="94">commit</text>
    </g>

    <!-- stations: outside the belt, joined by short ticks -->
    <line class="stem" data-stop="route" x1="560" y1="90" x2="560" y2="112"/>
    <g class="st" data-stop="route">
      <rect class="box" x="400" y="0" width="320" height="90" rx="18"/>
      <text class="t" x="560" y="36">Route</text>
      <text class="s" x="560" y="62">a POST, bound to</text>
      <text class="s" x="560" y="82">one operation</text>
    </g>
    <line class="stem hot" data-stop="operation" x1="960" y1="90" x2="960" y2="112"/>
    <g class="st hot" data-stop="operation">
      <rect class="box" x="800" y="0" width="320" height="90" rx="18"/>
      <text class="t" x="960" y="36">Operation</text>
      <text class="s" x="960" y="62">changes the state,</text>
      <text class="s" x="960" y="82">says which states changed</text>
    </g>
    <line class="stem hot" data-stop="regions" x1="960" y1="460" x2="960" y2="480"/>
    <g class="st hot" data-stop="regions">
      <rect class="ghost" x="810" y="490" width="320" height="90" rx="18"/>
      <rect class="box" x="800" y="480" width="320" height="90" rx="18"/>
      <text class="t" x="960" y="516">Regions</text>
      <text class="s" x="960" y="542">each subscribed region</text>
      <text class="s" x="960" y="562">re-reads, re-renders</text>
    </g>
    <line class="stem" data-stop="stream" x1="560" y1="460" x2="560" y2="480"/>
    <g class="st" data-stop="stream">
      <rect class="box" x="400" y="480" width="320" height="90" rx="18"/>
      <text class="t" x="560" y="516">Stream</text>
      <text class="s" x="560" y="542">the page’s open</text>
      <text class="s" x="560" y="562">connection</text>
    </g>

    <!-- the new HTML, landing in each browser -->
    <g class="chip" id="chipAnn" opacity="0"><rect x="-30" y="-14" width="60" height="28" rx="14"/><text>HTML</text></g>
    <g class="chip" id="chipBob" opacity="0"><rect x="-30" y="-14" width="60" height="28" rx="14"/><text>HTML</text></g>

    <!-- the marble, and the label it always carries -->
    <g id="rider">
      <g id="pill-word" class="pill">
        <rect class="skin" x="0" y="-18" width="80" height="36" rx="18"/>
        <text x="16" y="0">POST</text>
      </g>
      <g id="pill-topic" class="pill">
        <rect class="skin" x="0" y="-18" width="232" height="36" rx="18"/>
        <text class="topic" x="16" y="0">bookings · show 1</text>
      </g>
      <circle id="marble" class="marble" r="15"/>
    </g>

    <text class="caption" id="caption" x="832" y="640" opacity="0"></text>
  </svg>`;
    const NS = 'http://www.w3.org/2000/svg';
    const $ = id => root.querySelector(`#${id}`);
    const belt = $('belt');
    const total = belt.getTotalLength();
    const RADIUS = 160;
    const TOP = 1264;
    const QUARTER = Math.PI * RADIUS / 2;
    const HOLD = 1500;
    const SPEED = 0.7;
    const RESET = 400;

    const stops = [
      { name: 'browser', at: 0, in: 'click', out: 'click', turn: 0, caption: 'Ann clicks F12' },
      { name: 'route', at: 364, in: 'click', out: 'POST', turn: .4, caption: 'The route picks the operation' },
      { name: 'operation', at: 764, in: 'POST', out: 'commit', turn: .7, caption: 'The operation changes the state and names what changed' },
      { name: 'bus', at: TOP + QUARTER, in: 'commit', out: 'topic', turn: .3, caption: 'After commit, the bus carries a name and no data' },
      { name: 'regions', at: TOP + 2 * QUARTER + 500, in: 'topic', out: 'HTML', turn: .6, caption: 'Each subscribed region re-reads the state and re-renders' },
      { name: 'stream', at: TOP + 2 * QUARTER + 900, in: 'HTML', out: 'HTML', turn: 0, caption: 'The stream sends the new HTML to every open page' },
      { name: 'arrive', at: TOP + 2 * QUARTER + TOP, in: 'HTML', out: 'HTML', turn: 0, hold: 2800, caption: 'Ann sees F12 as hers, Bob sees it taken' }
    ];
    const legs = stops.flatMap((stop, i) => {
      const next = stops[i + 1];
      const hold = { stop: i, from: stop.at, to: stop.at, ms: stop.hold || HOLD };
      return next
        ? [hold, { move: i, from: stop.at, to: next.at, ms: (next.at - stop.at) / SPEED }]
        : [hold, { reset: true, from: stop.at, to: stop.at, ms: RESET }];
    });
    const lapMs = legs.reduce((sum, leg) => sum + leg.ms, 0);
    const travel = stops[stops.length - 1].at;

    const at = ms => {
      const lap = Math.floor(ms / lapMs);
      const t = ms % lapMs;
      const found = legs.reduce((acc, leg) => acc.leg || acc.left >= leg.ms ? (acc.leg ? acc : { left: acc.left - leg.ms }) : { leg, left: acc.left }, { left: t });
      const leg = found.leg || legs[legs.length - 1];
      const frac = Math.min(1, found.left / leg.ms);
      const eased = frac < .5 ? 2 * frac * frac : 1 - 2 * (1 - frac) * (1 - frac);
      return { lap, leg, frac, length: leg.from + (leg.to - leg.from) * eased };
    };

    const labelFor = ({ leg, frac }) => {
      if (leg.move !== undefined) return stops[leg.move].out;
      if (leg.reset) return frac < .5 ? 'HTML' : 'click';
      const stop = stops[leg.stop];
      return frac < stop.turn ? stop.in : stop.out;
    };

    const pointAt = length => belt.getPointAtLength(((length % total) + total) % total);
    const tangentAt = length => {
      const a = pointAt(length - 1), b = pointAt(length + 1);
      const d = Math.hypot(b.x - a.x, b.y - a.y) || 1;
      return { x: (b.x - a.x) / d, y: (b.y - a.y) / d };
    };

    const teeth = (id, cx, cy) => {
      const g = $(id);
      Array.from({ length: 24 }, (_, i) => i * 15 * Math.PI / 180).forEach(a => {
        const line = document.createElementNS(NS, 'line');
        [['x1', cx + 128 * Math.cos(a)], ['y1', cy + 128 * Math.sin(a)], ['x2', cx + 142 * Math.cos(a)], ['y2', cy + 142 * Math.sin(a)]]
          .forEach(([k, v]) => line.setAttribute(k, v.toFixed(1)));
        g.appendChild(line);
      });
      return { g, cx, cy };
    };
    const pulleys = [teeth('teethL', 196, 286), teeth('teethR', 1460, 286)];

    const CHEVRONS = Math.floor(total / 64);
    const GAP = total / CHEVRONS;
    const chevronEls = Array.from({ length: CHEVRONS }, () => {
      const el = document.createElementNS(NS, 'path');
      el.setAttribute('class', 'chev');
      el.setAttribute('d', 'M-5,-7 L3,0 L-5,7');
      $('chevrons').appendChild(el);
      return el;
    });
    const turnBelt = drift => {
      chevronEls.forEach((el, i) => {
        const length = (i * GAP + drift) % total;
        const p = pointAt(length), t = tangentAt(length);
        el.setAttribute('transform', `translate(${p.x.toFixed(1)} ${p.y.toFixed(1)}) rotate(${Math.atan2(t.y, t.x) * 180 / Math.PI})`);
      });
      const degrees = (drift / RADIUS * 180 / Math.PI) % 360;
      pulleys.forEach(({ g, cx, cy }) => g.setAttribute('transform', `rotate(${degrees.toFixed(2)} ${cx} ${cy})`));
    };

    const pillWord = $('pill-word'), pillTopic = $('pill-topic');
    const marble = $('marble'), trail = $('trail');
    const placeRider = (length, label) => {
      const topic = label === 'topic';
      pillWord.style.display = topic ? 'none' : '';
      pillTopic.style.display = topic ? '' : 'none';
      const pill = topic ? pillTopic : pillWord;
      const width = topic ? 232 : label.length * 12 + 32;
      if (!topic) {
        pillWord.querySelector('rect').setAttribute('width', width);
        pillWord.querySelector('text').textContent = label;
      }
      const p = pointAt(length), t = tangentAt(length);
      const inward = { x: -t.y, y: t.x };
      const reach = 30 + Math.abs(inward.x) * (width / 2 + 14) + Math.abs(inward.y) * 18;
      const cx = Math.min(1650 - width / 2, Math.max(width / 2 + 14, p.x + inward.x * reach));
      pill.setAttribute('transform', `translate(${(cx - width / 2).toFixed(1)} ${(p.y + inward.y * reach).toFixed(1)})`);
      marble.setAttribute('cx', p.x.toFixed(1));
      marble.setAttribute('cy', p.y.toFixed(1));
      marble.classList.toggle('hollow', topic);
    };

    const light = name => document.querySelectorAll('[data-stop]').forEach(el =>
      el.classList.toggle('on', el.dataset.stop.split(' ').includes(name)));
    const drop = (id, from, frac) => {
      const el = $(id);
      el.setAttribute('cy', from + 58 * Math.min(1, frac / .6));
      el.style.opacity = frac < .7 ? 1 : 0;
    };
    const SEATS = 6;
    const seatOf = lap => fixedSeat ?? (lap + 3) % SEATS;
    let lastStop = null;
    const annSeats = [...$('frameAnn').querySelectorAll('.seat')];
    const bobSeats = [...$('frameBob').querySelectorAll('.seat')];
    const showChange = (x, k) => ['ringAnn', 'ringBob'].forEach(id => {
      const el = $(id);
      el.setAttribute('cx', x);
      el.setAttribute('r', (10 + 26 * Math.max(0, k)).toFixed(1));
      el.setAttribute('opacity', k < 0 || k >= 1 ? 0 : (1 - k).toFixed(2));
    });
    if (captionIn) root.querySelector('svg').setAttribute('viewBox', '0 0 1664 584');
    else if (showCaption) root.querySelector('svg').setAttribute('viewBox', '0 0 1664 652');
    const caption = $('caption');
    const tell = captionIn
      ? text => { if (text && captionIn.textContent !== text) captionIn.textContent = text; }
      : text => {
        if (text && caption.textContent !== text) caption.textContent = text;
        caption.setAttribute('opacity', text && showCaption ? 1 : 0);
      };
    const flyChip = (el, from, to, k) => {
      const visible = k > 0 && k < 1;
      el.setAttribute('opacity', visible ? 1 - k * k : 0);
      el.setAttribute('transform', `translate(${(from.x + (to.x - from.x) * k).toFixed(1)} ${(from.y + (to.y - from.y) * k).toFixed(1)})`);
    };

    const render = state => {
      const { leg, frac, lap, length } = state;
      const stop = leg.stop !== undefined ? stops[leg.stop].name : null;
      const label = labelFor(state);
      const fade = leg.reset ? Math.abs(1 - 2 * frac) : 1;
      const where = leg.reset && frac >= .5 ? 0 : length;
      placeRider(where, label);
      $('rider').setAttribute('opacity', fade.toFixed(2));

      light(stop);
      if (stop && stop !== lastStop) { lastStop = stop; onStop(stop); }
      tell(stop ? stops[leg.stop].caption.replace('F12', `F${9 + seatOf(lap)}`) : null);
      $('db').classList.toggle('on', stop === 'operation' || stop === 'regions');
      $('write').classList.toggle('on', stop === 'operation');
      $('pull').classList.toggle('on', stop === 'regions');
      if (stop === 'operation') drop('write-drop', 142, frac); else $('write-drop').style.opacity = 0;
      if (stop === 'regions') drop('pull-drop', 352, frac); else $('pull-drop').style.opacity = 0;
      $('commit').classList.toggle('on', (leg.move === 2 && length >= 1240) || (stop === 'bus' && frac < .3));

      const seat = seatOf(lap);
      const seatX = 24 + 25 * seat;
      const landed = stop === 'arrive' && frac >= .35;
      const held = landed || !!leg.reset;
      annSeats.forEach((el, i) => el.classList.toggle('mine', i < seat || (i === seat && held)));
      bobSeats.forEach((el, i) => el.classList.toggle('taken', i < seat || (i === seat && held)));
      $('frameAnn').classList.toggle('on', landed);
      $('frameBob').classList.toggle('on', landed);
      showChange(seatX, stop === 'arrive' ? Math.max(0, (frac - .35) / .65) : leg.reset ? 1 : -1);
      $('cursor').setAttribute('transform', `translate(${seatX - 99} 0)`);
      $('cursor').setAttribute('opacity', stop === 'browser' ? 1 : 0);
      $('ping').setAttribute('cx', seatX);
      $('ping').setAttribute('opacity', stop === 'browser' && frac < .5 ? (1 - 2 * frac).toFixed(2) : 0);
      $('ping').setAttribute('r', stop === 'browser' ? (10 + 40 * frac).toFixed(1) : 10);
      const k = stop === 'arrive' ? frac / .35 : 0;
      flyChip($('chipAnn'), { x: 196, y: 398 }, { x: 196, y: 238 }, k);
      flyChip($('chipBob'), { x: 196, y: 398 }, { x: 196, y: 334 }, k);

      const start = leg.move !== undefined ? leg.from : leg.to;
      const tail = leg.move !== undefined ? Math.min(150, length - start) : leg.reset ? 0 : 150 * Math.max(0, 1 - frac * 3);
      trail.style.strokeDasharray = `${Math.max(0, tail)} ${total}`;
      trail.style.strokeDashoffset = tail - length;
      turnBelt(lap * travel + length);
    };

    const still = matchMedia('(prefers-reduced-motion: reduce)');
    const parkAtBus = () => {
      const bus = stops.findIndex(s => s.name === 'bus');
      render({ length: stops[bus].at, leg: legs.find(l => l.stop === bus), frac: 1, lap: 0 });
      trail.style.strokeDasharray = `0 ${total}`;
    };
    let begin = null;
    const tick = now => {
      requestAnimationFrame(tick);
      if (!active()) { begin = null; return; }
      if (still.matches) { parkAtBus(); return; }
      if (begin === null) begin = now;
      render(at(now - begin));
    };
    requestAnimationFrame(tick);
  }
};

// FanbeltLoop.mini(station) is a small, still copy of the loop with one station lit and named.
window.FanbeltLoop.mini = (() => {
  const STATIONS = [
    ['browser', 'Browser', 22, 60, 118], ['route', 'Route', 150, 22, 8], ['operation', 'Operation', 250, 22, 8],
    ['bus', 'Bus', 378, 60, 118], ['regions', 'Regions', 250, 98, 118], ['stream', 'Stream', 150, 98, 118]
  ];
  const chevrons = [[100, 22, 0], [200, 22, 0], [300, 22, 0], [300, 98, 180], [200, 98, 180], [100, 98, 180]]
    .map(([x, y, r]) => `<path class="mini-chev" d="M-4,-5 L2,0 L-4,5" transform="translate(${x} ${y}) rotate(${r})"/>`).join('');
  const state = on => `<g class="mini-state${on ? ' on' : ''}"><path d="M180,48 v24 a20,6 0 0 0 40,0 v-24"/><ellipse cx="200" cy="48" rx="20" ry="6"/></g>`
    + (on ? '<text class="mini-label" x="230" y="66" text-anchor="start">State</text>' : '');
  return lit => {
    const name = lit === 'state' ? 'State' : STATIONS.find(([id]) => id === lit)[1];
    const stations = STATIONS.map(([id, label, x, y, ly]) => id === lit
      ? `<circle class="mini-dot on" cx="${x}" cy="${y}" r="9"/><text class="mini-label" x="${x}" y="${ly}" text-anchor="middle">${label}</text>`
      : `<circle class="mini-dot" cx="${x}" cy="${y}" r="5"/>`).join('');
    return `<svg class="mini-loop" viewBox="-20 -12 440 144" role="img" aria-label="The change loop, at ${name}"><path class="mini-belt" d="M60,22 H340 A38,38 0 0 1 340,98 H60 A38,38 0 0 1 60,22 Z"/>${chevrons}${state(lit === 'state')}${stations}</svg>`;
  };
})();
