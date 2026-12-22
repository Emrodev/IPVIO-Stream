"use strict";
{
const $ = s => document.querySelector(s), calm = matchMedia("(prefers-reduced-motion:reduce)").matches;
// 3D remote: one of 32 rendered pictures, chosen by the scroll position
const cv = $("[data-turn]");
if (cv) {
  const n = +cv.dataset.n, g = cv.getContext("2d"), pics = []; let last = -1, sec = cv.closest("section");
  const draw = () => {
    const r = sec.getBoundingClientRect(), t = calm ? 1 : Math.max(0, Math.min(1, (innerHeight * .75 - r.top) / (r.height * .72)));
    let i = Math.round(t * (n - 1)); while (i > 0 && !(pics[i]?.complete && pics[i].naturalWidth)) i--;
    if (i === last || !pics[i]?.naturalWidth) return; last = i; g.clearRect(0, 0, 640, 720); g.drawImage(pics[i], 0, 0);
  };
  const io = new IntersectionObserver(([x]) => {
    if (!x.isIntersecting) return; io.disconnect();
    for (let i = calm ? n - 1 : 0; i < n; i++) { const p = pics[i] = new Image(); p.onload = () => { last = -1; draw(); }; p.src = cv.dataset.turn + String(i).padStart(2, "0") + ".webp"; }
    let wait = 0; addEventListener("scroll", () => { wait ||= requestAnimationFrame(() => { wait = 0; draw(); }); }, { passive: true });
  }, { rootMargin: "900px" }); io.observe(sec);
}
// Depth: the remote and the phone picture lean towards the pointer
if (!calm && matchMedia("(hover:hover)").matches) for (const [a, b, k] of [["#hero", ".rem", 14], [".phone", ".pic img", 16]]) {
  const area = $(a), el = $(b);
  area.addEventListener("pointermove", ev => { const r = area.getBoundingClientRect(); el.style.setProperty("--rx", ((ev.clientX - r.left) / r.width - .5) * k); el.style.setProperty("--ry", (.5 - (ev.clientY - r.top) / r.height) * k * .6); });
}
for (const v of [$(".wall")]) if (v) new IntersectionObserver(([x]) => { for (const d of v.children) d.style.animationPlayState = x.isIntersecting ? "running" : "paused"; }).observe(v);
}
