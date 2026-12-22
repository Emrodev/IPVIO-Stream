// The share picture (1200 x 630) from the finished page. node views.js <site address> <out folder>. Needs Playwright.
const { chromium } = require("playwright"), [, , url, out] = process.argv;
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 1200, height: 675 }, reducedMotion: "reduce" });
  await p.goto(url); await p.waitForTimeout(800); await p.screenshot({ path: out + "/share.png", clip: { x: 0, y: 0, width: 1200, height: 630 } }); await b.close();
})();
