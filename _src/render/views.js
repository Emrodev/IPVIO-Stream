// Pictures of the demo TV (guide, channel list) and the share picture. Serve the folder above the site, then:
// node views.js <site address> <out folder>. Needs Playwright. PNG files, turned into webp and jpg by pictures.py.
const { chromium } = require("playwright"), [, , url, out] = process.argv;
(async () => {
  const b = await chromium.launch();
  for (const l of ["en", "de"]) {
    const p = await b.newPage({ viewport: { width: 1440, height: 810 }, reducedMotion: "reduce" }); await p.goto(url + (l === "de" ? "de/" : "")); await p.waitForTimeout(500);
    const press = async a => { for (const k of a) await p.locator(`[data-key=${k}]`).dispatchEvent("click"); await p.waitForTimeout(900); };
    if (l === "en") { await p.setViewportSize({ width: 1200, height: 675 }); await p.waitForTimeout(400); await p.screenshot({ path: out + "/share.png", clip: { x: 0, y: 0, width: 1200, height: 630 } }); await p.setViewportSize({ width: 1440, height: 810 }); }
    await p.addStyleTag({ content: ".tvbox{position:fixed!important;left:0!important;top:0!important;width:1200px!important;height:675px!important;z-index:99!important}.scene{position:static!important}.scene::after,.hand,.tip,.intro,header{display:none!important}" });
    await press(["right", "right", "right", "ok", "right", "up"]); await p.screenshot({ path: `${out}/view-guide-${l}.png`, clip: { x: 0, y: 0, width: 1200, height: 675 } });
    await press(["back", "home", "left", "left", "ok", "left"]); await p.screenshot({ path: `${out}/view-list-${l}.png`, clip: { x: 0, y: 0, width: 1200, height: 675 } });
  }
  await b.close();
})();
