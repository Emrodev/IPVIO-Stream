"use strict";
// Click-through preview: real screenshots with click areas. Mouse, touch, arrow keys, OK (Enter) and Back (Esc, Backspace).
{
const box = document.querySelector("#app");
if (box) {
  const D = JSON.parse(document.querySelector("#appd").textContent), $ = s => box.querySelector(s), stage = $(".shots"), say = $(".cap"), calm = matchMedia("(prefers-reduced-motion:reduce)").matches;
  let now = "home", trail = [], busy = 0, near = false; const kept = {};
  const src = n => D.root + "img/app/" + n + ".webp";
  const load = n => kept[n] ||= new Promise(ok => { const i = new Image(); i.onload = i.onerror = () => ok(i); i.alt = ""; i.src = src(n); });
  const spots = keep => {
    const l = $(".spots"); l.classList.toggle("one", D.screens[now].s.some(x => x[2] - x[0] === 1920)); l.replaceChildren(...D.screens[now].s.map(([a, b, c, d, to, name]) => {
      const k = document.createElement("button"); k.type = "button"; k.setAttribute("aria-label", name); k.dataset.to = to; k.tabIndex = -1;
      k.style.cssText = `left:${a / 19.2}%;top:${b / 10.8}%;width:${(c - a) / 19.2}%;height:${(d - b) / 10.8}%`; return k;
    }));
    if (l.firstChild) l.firstChild.tabIndex = 0; if (keep) (l.firstChild || $(".bk")).focus({ preventScroll: true });
    if (near) for (const s of D.screens[now].s) load(s[4]);
  };
  const show = async (n, from, back) => {
    if (n === now || !D.screens[n]) return; const id = ++busy, hadFocus = document.activeElement.closest(".spots, .bk") && document.activeElement.matches(":focus-visible");
    const old = now, img = await load(n); if (id !== busy) return;
    if (!back) trail.push(old); now = n; const pic = img.cloneNode(); pic.className = "in"; if (from) pic.style.transformOrigin = from; if (back) pic.classList.add("back");
    stage.append(pic); const done = () => { while (stage.children.length > 1) stage.firstChild.remove(); pic.className = ""; }; calm ? done() : setTimeout(done, 420);
    for (const t of box.querySelectorAll("[data-go]")) t.setAttribute("aria-current", t.dataset.go === (D.screens[n].t || n)); say.textContent = D.text[n] || D.text[D.screens[n].t] || ""; $(".bk").disabled = !trail.length; spots(hadFocus);
  };
  const back = () => { const p = trail.pop(); if (p) show(p, "", true); };
  box.addEventListener("click", ev => {
    const k = ev.target.closest("button"); if (!k) { if (ev.target.closest(".spots")) { box.classList.remove("blink"); void box.offsetWidth; box.classList.add("blink"); } return; }
    if (k.dataset.go) { trail = trail.filter(x => x !== k.dataset.go); show(k.dataset.go); }
    else if (k.classList.contains("bk")) back();
    else if (k.classList.contains("fs")) full(!box.classList.contains("max"));
    else if (k.dataset.to) { const s = k.style; show(k.dataset.to, `${parseFloat(s.left) + parseFloat(s.width) / 2}% ${parseFloat(s.top) + parseFloat(s.height) / 2}%`); }
  });
  const full = on => { box.classList.toggle("max", on); document.documentElement.classList.toggle("noscroll", on); $(".fs").textContent = on ? D.close : D.full; };
  box.addEventListener("keydown", ev => {
    const a = document.activeElement, on = a.closest(".spots");
    if (ev.key === "Escape" && box.classList.contains("max")) { full(false); return; }
    if (!on && !a.classList.contains("bk")) return;
    if (ev.key === "Backspace" || ev.key === "Escape") { ev.preventDefault(); back(); return; }
    const d = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] }[ev.key]; if (!d || !on) return; ev.preventDefault();
    const c = r => [r.left + r.width / 2, r.top + r.height / 2], [x, y] = c(a.getBoundingClientRect()); let best, min = 1e9;
    for (const k of on.children) { const [p, q] = c(k.getBoundingClientRect()), along = (p - x) * d[0] + (q - y) * d[1], side = Math.abs((p - x) * d[1]) + Math.abs((q - y) * d[0]); const cost = along + side * 2.2 + (side > along * 1.5 ? 1e5 : 0); if (k !== a && along > 4 && cost < min) { min = cost; best = k; } }
    if (best) { a.tabIndex = -1; best.tabIndex = 0; best.focus({ preventScroll: true }); }
  });
  spots(); new IntersectionObserver(([x], o) => { if (x.isIntersecting) { near = true; o.disconnect(); for (const s of D.screens[now].s) load(s[4]); } }, { rootMargin: "300px" }).observe(stage);
  if (!calm) new IntersectionObserver(([x], o) => { if (x.isIntersecting) { box.classList.add("blink"); o.disconnect(); } }, { threshold: .6 }).observe(stage);
}
}
