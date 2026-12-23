// The share picture (1200 x 630): logo, headline and, once it is imported, screenshot 01. Needs Playwright.
// Run from the repository: node _src/render/views.js
const fs = require("fs"), path = require("path"), { chromium } = require("playwright");
const src = path.join(__dirname, ".."), data = (f, type) => `data:${type};base64,` + fs.readFileSync(f).toString("base64");
const shot = path.join(src, "static/img/shots/01-home.webp"), have = fs.existsSync(shot);
const html = `<!DOCTYPE html><meta charset="utf-8"><style>
@font-face{font-family:Outfit;src:url(${data(path.join(src, "static/fonts/outfit-bold.woff2"), "font/woff2")});font-weight:700}
body{margin:0;width:1200px;height:630px;overflow:hidden;background:#070b14;color:#fff;font:700 32px/1.3 Outfit;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:${have ? 22 : 40}px;text-align:center}
.logo{display:flex;gap:16px;align-items:center}h1{margin:0;text-wrap:balance;font-size:${have ? 40 : 68}px;line-height:1.15;max-width:${have ? 1000 : 960}px}
p{margin:0;background:#4ade80;color:#06210f;border-radius:12px;padding:12px 26px}.shot{width:640px;height:360px;border-radius:8px;box-shadow:0 0 0 1px #263042}</style>
<div class="logo"><img src="${data(path.join(src, "static/img/mark.webp"), "image/webp")}" width="${have ? 48 : 92}"><img src="${data(path.join(src, "static/img/wordmark.webp"), "image/webp")}" width="${have ? 150 : 290}"></div>
<h1>The free IPTV player for your TV</h1>${have ? `<img class="shot" src="${data(shot, "image/webp")}">` : `<p>Fire TV · Google TV · Android TV</p>`}`;
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 1200, height: 630 } });
  await p.setContent(html); await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: path.join(src, "static/img/share.jpg"), type: "jpeg", quality: 86 }); await b.close();
})();
