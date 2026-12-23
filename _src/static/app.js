"use strict";
// Click-through preview: screenshots with click areas. Mouse, touch, arrow keys, OK (Enter) and Back (Esc, Backspace).
// Screens and areas come from _src/screens.py; "#areas" at the end of the address helps to measure new areas.
{
const box = document.querySelector("#app");
if (box) {
  const D = JSON.parse(document.querySelector("#appd").textContent), $ = s => box.querySelector(s), stage = $(".shots"), frame = $(".frame"), layer = $(".spots"), say = $(".cap");
  const calm = matchMedia("(prefers-reduced-motion:reduce)").matches, measure = location.hash === "#areas";
  let now = "01", trail = [], busy = 0, near = false; const kept = {};
  const load = n => { const s = D.screens[n]; return !s.src ? Promise.resolve(null) : kept[n] ||= new Promise(ok => { const i = new Image(); i.onload = i.onerror = () => ok(i); i.alt = s.name; i.width = 1920; i.height = 1080; i.src = s.src; }); };
  const next = (by = 1) => D.order[(D.order.indexOf(now) + by + D.order.length) % D.order.length];
  const around = () => { if (near) for (const n of [next(), ...D.screens[now].s.map(x => x[4])]) if (D.screens[n]) load(n); };
  const view = (s, img) => {
    const f = document.createElement("figure"); f.className = "shot flat" + (s.kind === "wait" ? " wait" : ""); f.style.setProperty("--r", "1920/1080");
    if (img) { f.append(img.cloneNode()); if (s.note) { const c = document.createElement("figcaption"); c.textContent = s.note + " · " + now; f.append(c); } }
    else { const d = document.createElement("div"), b = document.createElement("b"), t = document.createElement("span"); b.textContent = s.note; t.textContent = s.name; d.append(b, t); f.append(d); }
    return f;
  };
  const spots = keep => {
    const s = D.screens[now];
    layer.replaceChildren(...s.s.filter(x => D.screens[x[4]]).map(([a, b, c, d, to, name]) => {
      const k = document.createElement("button"); k.type = "button"; k.setAttribute("aria-label", name); k.dataset.to = to; k.tabIndex = -1;
      k.style.cssText = `left:${a / 19.2}%;top:${b / 10.8}%;width:${(c - a) / 19.2}%;height:${(d - b) / 10.8}%`; return k;
    }));
    const some = !!layer.firstChild; if (some) layer.firstChild.tabIndex = 0;
    // without areas the picture itself is the button for "next"
    if (some) { frame.removeAttribute("tabindex"); frame.removeAttribute("role"); frame.removeAttribute("aria-label"); }
    else { frame.tabIndex = 0; frame.setAttribute("role", "button"); frame.setAttribute("aria-label", $(".nx").textContent + ": " + D.screens[next()].name); }
    if (keep) (layer.firstChild || frame).focus({ preventScroll: true });
    around();
  };
  const show = async (n, back) => {
    if (n === now || !D.screens[n]) return; const id = ++busy, held = document.activeElement.closest(".frame") && document.activeElement.matches(":focus-visible");
    const img = await load(n); if (id !== busy) return;
    if (!back) trail.push(now); now = n; const s = D.screens[n], pic = view(s, img); if (!calm) pic.classList.add("in");
    stage.append(pic); const done = () => { while (stage.children.length > 1) stage.firstChild.remove(); pic.classList.remove("in"); }; calm ? done() : setTimeout(done, 260);
    for (const t of box.querySelectorAll("[data-tab]")) t.setAttribute("aria-current", t.dataset.tab === s.tab);
    const tab = box.querySelector("[data-tab][aria-current=true]"), row = tab.parentElement; row.scrollTo({ left: tab.offsetLeft - row.offsetLeft - 20, behavior: calm ? "auto" : "smooth" });
    say.textContent = s.name; $(".bk").disabled = !trail.length; spots(held);
  };
  const back = () => { const p = trail.pop(); if (p) show(p, true); };
  const full = on => { box.classList.toggle("max", on); document.documentElement.classList.toggle("noscroll", on); $(".fs").textContent = on ? D.close : D.full; };
  let from = null, swiped = false;
  box.addEventListener("click", ev => {
    if (swiped) { swiped = false; return; }
    const k = ev.target.closest("button");
    if (!k) {
      if (!ev.target.closest(".frame") || measure) return;
      if (!layer.firstChild) show(next());
      else { box.classList.remove("blink"); void box.offsetWidth; box.classList.add("blink"); }
    }
    else if (k.dataset.go) { trail = trail.filter(x => x !== k.dataset.go); show(k.dataset.go); }
    else if (k.classList.contains("bk")) back();
    else if (k.classList.contains("nx")) show(next());
    else if (k.classList.contains("fs")) full(!box.classList.contains("max"));
    else if (k.dataset.to && !measure) show(k.dataset.to);
  });
  frame.addEventListener("touchstart", ev => { const p = ev.touches[0]; from = [p.clientX, p.clientY]; swiped = false; }, { passive: true });
  frame.addEventListener("touchend", ev => {
    if (!from || measure) return; const p = ev.changedTouches[0], x = p.clientX - from[0], y = p.clientY - from[1]; from = null;
    // the full screen view of an upright phone is turned by 90 degrees
    const turned = box.classList.contains("max") && matchMedia("(orientation:portrait)").matches, [a, c] = turned ? [y, -x] : [x, y];
    if (Math.abs(a) > 45 && Math.abs(a) > Math.abs(c) * 1.5) { swiped = true; if (ev.cancelable) ev.preventDefault(); show(next(a < 0 ? 1 : -1)); }
  });
  box.addEventListener("keydown", ev => {
    const a = document.activeElement, on = a.closest(".spots");
    if (ev.key === "Escape" && box.classList.contains("max")) { full(false); return; }
    if (!on && a !== frame && !a.closest(".under")) return;
    if (ev.key === "Backspace" || ev.key === "Escape") { ev.preventDefault(); back(); return; }
    if (a === frame && (ev.key === "Enter" || ev.key === " ")) { ev.preventDefault(); show(next()); return; }
    const d = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] }[ev.key]; if (!d) return;
    if (!on) { if (d[0]) { ev.preventDefault(); show(next(d[0])); } return; }
    ev.preventDefault();
    const c = r => [r.left + r.width / 2, r.top + r.height / 2], [x, y] = c(a.getBoundingClientRect()); let best, min = 1e9;
    for (const k of on.children) { const [p, q] = c(k.getBoundingClientRect()), along = (p - x) * d[0] + (q - y) * d[1], side = Math.abs((p - x) * d[1]) + Math.abs((q - y) * d[0]); const cost = along + side * 2.2 + (side > along * 1.5 ? 1e5 : 0); if (k !== a && along > 4 && cost < min) { min = cost; best = k; } }
    if (best) { a.tabIndex = -1; best.tabIndex = 0; best.focus({ preventScroll: true }); }
  });
  if (measure) {
    const out = $(".area"); out.hidden = false; box.classList.add("measure"); let start;
    const at = ev => { const r = frame.getBoundingClientRect(); return [Math.round((ev.clientX - r.left) / r.width * 1920), Math.round((ev.clientY - r.top) / r.height * 1080)]; };
    out.textContent = "Drag a rectangle over the picture.";
    frame.addEventListener("pointerdown", ev => { ev.preventDefault(); start = at(ev); frame.setPointerCapture(ev.pointerId); });
    frame.addEventListener("pointerup", ev => { if (!start) return; const [a, b] = start, [c, d] = at(ev); start = null; out.textContent = `"${now}": (${Math.min(a, c)}, ${Math.min(b, d)}, ${Math.max(a, c)}, ${Math.max(b, d)}, "target", "label"),`; });
  }
  box.classList.add("on"); spots();
  new IntersectionObserver(([x], o) => { if (x.isIntersecting) { near = true; o.disconnect(); around(); } }, { rootMargin: "300px" }).observe(frame);
}
}
