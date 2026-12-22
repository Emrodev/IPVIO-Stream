"use strict";
// The working TV: arrow keys, the drawn remote and a long OK, with the same key rules as the app.
{
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const tv = $(".tv");
if (tv) {
  const D = JSON.parse($("#tvd").textContent), hint = $("#say"), img = $(".bg img", tv);
  let i = 0, ch = 0, sel = 0, tick = 0, barT = 0, toastT = 0;
  const has = c => tv.classList.contains(c), set = (c, on) => tv.classList.toggle(c, on);
  const say = k => { if (hint) hint.textContent = D.say[k]; };
  const pic = n => { const s = D.root + "img/art/" + D.films[n].a + ".webp"; if (!img.src.endsWith(s.replace(/^[./]+/, ""))) img.src = s; };
  const bar = () => { set("bar", true); clearTimeout(barT); barT = setTimeout(() => { if (!has("paused")) set("bar", false); }, 4200); };
  const home = () => {
    const f = D.films[i]; tv.dataset.view = "home"; set("list", false); set("bar", false); set("paused", false); pic(i);
    $(".ti", tv).textContent = f.t; $(".me", tv).textContent = f.y + " · " + f.g + " · " + f.m + " " + D.min; $(".de", tv).textContent = f.d;
    $$(".row li", tv).forEach((l, n) => l.classList.toggle("on", n === i)); $(".row", tv).style.transform = `translateX(${-Math.max(0, i - 3) * 17.7}em)`;
  };
  const play = n => { ch = n; tv.dataset.view = "play"; set("list", false); set("paused", false); pic(n); $(".bt", tv).textContent = D.shows[n][1]; $(".bs", tv).textContent = D.chan + " " + (n + 1); bar(); };
  const mark = () => { $$(".v-list li", tv).forEach((l, n) => l.classList.toggle("on", n === sel)); $$(".grid li", tv).forEach((l, n) => l.classList.toggle("on", n === sel)); $(".gt", tv).textContent = D.shows[sel][1]; };
  const step = d => (sel = (sel + d + 6) % 6, mark());
  const press = k => {
    tick++; const v = tv.dataset.view;
    if (k === "home") { home(); say("home"); return; }
    if (v === "home") {
      if (k === "right" || k === "left") { i = Math.max(0, Math.min(5, i + (k === "right" ? 1 : -1))); home(); say("home"); }
      else if (k === "ok" || k === "play") { play(i); say("play"); } else say("home");
    } else if (v === "guide") {
      if (k === "up" || k === "down") { step(k === "up" ? -1 : 1); say("gsel"); }
      else if (k === "ok" || k === "play") { play(sel); say("play"); } else if (k === "back" || k === "left") { play(ch); say("back"); } else say("gsel");
    } else if (has("list")) {
      if (k === "up" || k === "down") step(k === "up" ? -1 : 1); else if (k === "ok" || k === "play") { play(sel); say("play"); } else { set("list", false); say("back"); }
    } else {
      if (k === "up" || k === "down") { play((ch + (k === "up" ? 5 : 1)) % 6); say("zap"); }
      else if (k === "left") { sel = ch; mark(); set("bar", false); set("list", true); say("list"); }
      else if (k === "right") { sel = ch; mark(); set("bar", false); tv.dataset.view = "guide"; say("guide"); }
      else if (k === "ok") { bar(); say("ctl"); }
      else if (k === "play") { set("paused", !has("paused")); bar(); say("ctl"); }
      else if (k === "back") { i = ch; home(); say("back"); }
    }
  };
  const hold = () => {
    const n = tv.dataset.view === "home" ? i : ch, l = $$(".row li", tv)[n], on = l.classList.toggle("fav"), t = $(".toast", tv);
    say(on ? "fav" : "unfav"); t.textContent = D.films[n].t + (on ? " ♥" : ""); t.classList.add("show"); clearTimeout(toastT); toastT = setTimeout(() => t.classList.remove("show"), 1600);
  };
  let down = 0, held = false;
  const start = () => { held = false; clearTimeout(down); down = setTimeout(() => { held = true; hold(); }, 550); };
  const end = () => { clearTimeout(down); if (!held) press("ok"); held = false; };
  const lit = (k, on) => $$(`[data-key="${k}"]`).forEach(b => b.classList.toggle("lit", on));
  for (const b of $$("[data-key]")) {
    const k = b.dataset.key;
    if (k === "ok") {
      let ptr = false;
      b.addEventListener("pointerdown", () => { ptr = true; start(); }); b.addEventListener("pointerup", () => { if (ptr) end(); ptr = false; });
      b.addEventListener("pointerleave", () => { clearTimeout(down); ptr = false; }); b.addEventListener("contextmenu", ev => ev.preventDefault());
      b.addEventListener("click", ev => { if (ev.detail === 0) press("ok"); });
    } else b.addEventListener("click", () => press(k));
  }
  // Keyboard: only while the TV is on screen and no field has the focus; Up and Down only take over once the TV is in use
  const map = { ArrowUp: "up", ArrowDown: "down", ArrowLeft: "left", ArrowRight: "right", Enter: "ok", Escape: "back", Backspace: "back" };
  let seen = true; new IntersectionObserver(([x]) => { seen = x.intersectionRatio > .5; }, { threshold: [0, .5, 1] }).observe(tv);
  addEventListener("keydown", ev => {
    const k = map[ev.key], el = document.activeElement;
    if (!k || !seen || ev.ctrlKey || ev.metaKey || ev.altKey || el.matches("input,textarea,summary")) return;
    if (k === "ok" && el.matches("a,button")) return;
    if ((k === "up" || k === "down") && tv.dataset.view === "home") return;
    if (k === "back" && tv.dataset.view === "home") return;
    ev.preventDefault(); lit(k, true);
    if (k === "ok") { if (!ev.repeat) start(); } else press(k);
  });
  addEventListener("keyup", ev => { const k = map[ev.key]; if (!k) return; const was = $(`[data-key="${k}"]`)?.classList.contains("lit"); lit(k, false); if (k === "ok" && was) end(); });
  $$(".row li", tv).forEach((l, n) => l.addEventListener("click", () => { if (n === i) { play(n); say("play"); } else { i = n; home(); say("home"); } }));
  $$(".v-list li,.grid li", tv).forEach((l, n) => l.addEventListener("click", () => { play(n % 6); say("play"); }));
  mark(); say("start");
}
}
