"use strict";
{
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const get = k => { try { return sessionStorage.getItem("ipvio-" + k) || ""; } catch (e) { return ""; } };

// Interactive remote
for (const box of $$("[data-remote]")) {
  const { keys, names } = JSON.parse($("script", box).textContent), out = $(".out", box);
  let key = "right", mode = 0;
  const show = () => {
    $("b", out).textContent = names[key];
    $("span", out).textContent = keys[key][mode] || names.nothing;
    for (const b of $$("[data-k]", box)) b.setAttribute("aria-pressed", b.dataset.k === key);
    for (const b of $$("[data-m]", box)) b.setAttribute("aria-pressed", +b.dataset.m === mode);
  };
  box.addEventListener("click", ev => {
    const b = ev.target.closest("button"); if (!b) return;
    if (b.dataset.k) key = b.dataset.k; else mode = +b.dataset.m;
    show();
  });
  show();
}

// A QR code of the app names the error (?e=403): open the matching answer
const code = new URLSearchParams(location.search).get("e") || "";
if (/^[a-z0-9]{1,12}$/.test(code)) {
  const all = $$("details[data-e]"), has = c => all.find(x => x.dataset.e.split(" ").includes(c));
  const d = has(code) || (/^5\d\d$/.test(code) ? has("5xx") : null);
  if (d) { d.open = true; d.classList.add("hit"); d.scrollIntoView({ block: "center" }); $("summary", d).focus({ preventScroll: true }); }
}

// Search
const q = $("#q");
if (q) {
  const res = $("#res"); let idx;
  const norm = s => s.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/ß/g, "ss").replace(/ł/g, "l").replace(/ı/g, "i").replace(/ø/g, "o").replace(/đ/g, "d").replace(/[\u064b-\u0652]/g, "").replace(/[أإآ]/g, "ا").replace(/ى/g, "ي").replace(/ة/g, "ه");
  const stop = new Set("how do does can the my is it to an of in on for and not what where why wie kann ich mein meine der die das den ist es ein eine im in auf fur und nicht was wo warum geht man como que el la los las de un una por para con cual pour le les des est une quel quelle comment ou je mon ma il et che il lo gli di da per come dove cosa ve ile bir mi nasil neden ne ile jak czy nie co jest sie mijn het een van hoe waarom wat ik niet der kan ما هي هو في على من إلى عن و لا كيف".split(" "));
  const load = () => idx ||= fetch(q.dataset.index).then(r => { if (!r.ok) throw r; return r.json(); })
    .then(a => a.map(x => ({ ...x, nt: norm(x.t), nk: norm(x.k), nb: norm(x.d + " " + x.b) }))).catch(() => { idx = null; return []; });
  const find = (a, text) => {
    const all = norm(text).split(/[\s,.;:!?"'«»¿¡،؟()]+/).filter(w => w.length > 1), key = all.filter(w => !stop.has(w)), words = key.length ? key : all;
    if (!words.length) return [];
    const hit = a.map(x => {
      let n = 0, s = 0;
      for (const w of words) { const p = (x.nt.includes(w) ? 8 : 0) + (x.nk.split(",").some(k => k === w) ? 9 : x.nk.includes(w) ? 5 : 0) + (x.nb.includes(w) ? 1 : 0); if (p) n++; s += p; }
      return { x, n, s };
    }).filter(h => h.s);
    const best = Math.max(0, ...hit.map(h => h.n));
    return hit.filter(h => h.n === best).sort((a, b) => b.s - a.s).slice(0, 6).map(h => h.x);
  };
  const run = async () => {
    const text = q.value.trim();
    if (text.length < 2) { res.replaceChildren(); return; }
    const a = await load(); if (q.value.trim() !== text) return;
    const hits = find(a, text);
    if (!hits.length) {
      const p = document.createElement("p"), l = document.createElement("a");
      l.href = q.dataset.help + "report-problem/"; l.textContent = res.dataset.link; p.append(res.dataset.none + " ", l, "."); res.replaceChildren(p); return;
    }
    res.replaceChildren(...hits.map(x => {
      const l = document.createElement("a"), b = document.createElement("b"), s = document.createElement("span");
      l.href = q.dataset.help + x.s + "/"; b.textContent = x.t; s.textContent = x.d; l.append(b, s); return l;
    }));
  };
  q.addEventListener("focus", load, { once: true });
  q.addEventListener("input", run);
  q.form.addEventListener("submit", ev => { ev.preventDefault(); const l = $("a", res); if (l) location.href = l.href; else run(); });
  const start = new URLSearchParams(location.search).get("q");
  if (start) { q.value = start; run(); }
}

// "Did this solve it?" (nothing is sent anywhere)
const solved = $("[data-solved]");
if (solved) solved.addEventListener("click", ev => {
  const a = ev.target.dataset.a; if (!a) return;
  for (const p of $$("[data-r]", solved)) p.hidden = p.dataset.r !== a;
});

// Prepared text for Reddit and GitHub
const tpl = $("#tpl");
if (tpl) {
  // Text that looks like a playlist address or a login is never put into a link
  const secret = [
    /\b(?:https?|rtmps?|rtsps?|udp|rtp):\/\/(?!(?:www\.)?(?:github\.com|reddit\.com|emrodev\.github\.io)(?![\w.:@-]))\S/i,
    /:\/\/[^\s\/]*@/, /[^\s\/@:]+:[^\s\/@]+@[^\s\/@]+\.[^\s\/@]/,
    /\b(?:get|player_api|xmltv|portal)\.php\b|stalker_portal/i,
    /[?&](?:user|username|pass|password|pwd|token|mac)=/i,
    /\b(?:username|password|passwd|pwd)\s*=\s*\S/i,
    /\b(?:user|user ?name|pass|password|passwd|pwd|passwort|kennwort|benutzer|benutzername|usuario|contraseña|contrasena|utilisateur|mot de passe|identifiant|utente|usuário|senha|kullanıcı|şifre|sifre|parola|użytkownik|hasło|gebruiker|wachtwoord|lozinka)\s*:[ \t]*\S/i,
    /(?:اسم المستخدم|كلمة المرور|كلمة السر)[ \t]*:[ \t]*\S/,
    /\b(?:[0-9a-f]{2}[:-]){5}[0-9a-f]{2}\b/i,
    /\b(?:[a-z0-9-]+\.)+[a-z]{2,}:\d{2,5}\b/i, /\b(?:\d{1,3}\.){3}\d{1,3}[:\/]\d/,
    /\/\S*\.m3u8?\b|\.m3u8?\?/i, /\/(?:live|movie|series)\/[^\s\/]+\/[^\s\/]+\//i
  ];
  const template = JSON.parse(tpl.textContent), form = $("[data-form]"), links = $$("[data-report]"), base = links.map(a => a.getAttribute("href"));
  const fields = $$("[data-f]", form), warn = $("[role=alert]", form);
  const about = (new URLSearchParams(location.search).get("t") || "").replace(/[^a-z-]/g, "").replace(/-/g, " ") + (/^[a-z0-9]{1,12}$/.test(get("e")) ? " (" + get("e") + ")" : "");
  let blocked = false;
  const update = () => {
    const val = {};
    blocked = false;
    for (const f of fields) {
      val[f.dataset.f] = f.value.trim();
      const bad = secret.some(r => r.test(f.value));
      f.setAttribute("aria-invalid", bad); blocked ||= bad;
    }
    warn.hidden = !blocked;
    const text = template.replace(/\{([dvp])\}/g, (m, k) => k === "p" && val.p ? val.p + "\n" : val[k]);
    links.forEach((a, i) => {
      a.setAttribute("aria-disabled", blocked);
      a.href = blocked ? base[i] : base[i] + "?" + new URLSearchParams(a.dataset.report === "reddit" ? { title: about, text } : { title: about, body: text });
    });
  };
  for (const f of fields) f.value = get(f.dataset.f);
  form.hidden = false;
  form.addEventListener("input", update);
  for (const a of links) for (const type of ["click", "auxclick"]) a.addEventListener(type, ev => {
    update(); // a restored or autofilled field fires no input event
    if (blocked) { ev.preventDefault(); $("[aria-invalid=true]", form).focus(); }
  });
  addEventListener("pageshow", update);
  update();
}

// Language: remember a choice from the menu; a browser in another language gets a hint on the English start page, never a forced redirect
for (const a of $$(".lang [data-lang]")) a.addEventListener("click", () => { try { localStorage.setItem("ipvio-lang", a.dataset.lang); } catch (e) {} });
const menu = $("details.lang");
if (menu) {
  addEventListener("click", ev => { if (menu.open && !menu.contains(ev.target)) menu.open = false; });
  menu.addEventListener("keydown", ev => { if (ev.key === "Escape" && menu.open) { menu.open = false; $("summary", menu).focus(); } });
}
try {
  if (document.body.classList.contains("home") && document.documentElement.lang === "en") {
    const l = localStorage.getItem("ipvio-lang") || "", base = (l || navigator.language || "en").toLowerCase().split(/[-_]/)[0];
    const a = base !== "en" && $(`.lang [data-lang="${base}"]`);
    if (a) {
      const p = document.createElement("p"), k = document.createElement("a");
      p.className = "hint"; p.lang = a.lang; p.dir = a.lang === "ar" ? "rtl" : "ltr";
      k.href = a.href; k.textContent = a.dataset.hint;
      k.addEventListener("click", () => { try { localStorage.setItem("ipvio-lang", base); } catch (e) {} });
      p.append(k); document.body.prepend(p);
    }
  }
} catch (e) {}
}
