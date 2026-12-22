"use strict";
{
const $ = s => document.querySelector(s), calm = matchMedia("(prefers-reduced-motion:reduce)").matches;
// Depth: the phone picture leans towards the pointer
if (!calm && matchMedia("(hover:hover)").matches) for (const [a, b, k] of [[".phone", ".pic img", 16]]) {
  const area = $(a), el = $(b);
  area.addEventListener("pointermove", ev => { const r = area.getBoundingClientRect(); el.style.setProperty("--rx", ((ev.clientX - r.left) / r.width - .5) * k); el.style.setProperty("--ry", (.5 - (ev.clientY - r.top) / r.height) * k * .6); });
}
for (const v of [$(".wall")]) if (v) new IntersectionObserver(([x]) => { for (const d of v.children) d.style.animationPlayState = x.isIntersecting ? "running" : "paused"; }).observe(v);
}
