import puppeteer from "puppeteer-core";
import fs from "node:fs";
const base = "http://127.0.0.1:8198";
const out = new URL("../qua-tet/evidence", import.meta.url).pathname;
fs.mkdirSync(out, { recursive: true });
const browser = await puppeteer.launch({ executablePath: "/usr/bin/google-chrome", headless: true, args: ["--no-sandbox", "--disable-gpu"] });
const report = [];
for (const [path, name] of [["/qua-tet/", "qua-tet"], ["/", "hub"]]) {
  for (const [vw, vh, tag, mobile] of [[360, 780, "mobile-360", true], [390, 844, "mobile-390", true], [1280, 800, "desktop-1280", false]]) {
    const page = await browser.newPage();
    await page.setViewport({ width: vw, height: vh, deviceScaleFactor: 1, isMobile: mobile, hasTouch: mobile });
    const errors = [], failed = [];
    page.on("console", (m) => { if (m.type() === "error") errors.push(m.text()); });
    page.on("pageerror", (e) => errors.push(String(e)));
    page.on("response", (r) => { if (r.status() >= 400) failed.push(r.status() + " " + r.url()); });
    const t0 = Date.now();
    const resp = await page.goto(base + path, { waitUntil: "networkidle0" });
    await page.evaluate(async () => { for (let y = 0; y < document.body.scrollHeight; y += 400) { window.scrollTo({ top: y, behavior: "instant" }); await new Promise((r) => setTimeout(r, 60)); } window.scrollTo({ top: 0, behavior: "instant" }); });
    await page.evaluate(async () => { for (let i = 0; i < 50 && [...document.images].some((m) => !m.complete); i++) await new Promise((r) => setTimeout(r, 100)); });
    const info = await page.evaluate(() => ({
      overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth,
      imgs: [...document.images].length,
      broken: [...document.images].filter((i) => !i.complete || i.naturalWidth === 0).map((i) => i.src),
      links: [...document.querySelectorAll("a[href]")].map((a) => a.getAttribute("href")),
      h1: document.querySelectorAll("h1").length,
      lang: document.documentElement.lang,
    }));
    await page.screenshot({ path: out + "/" + name + "-" + tag + ".png", fullPage: true });
    if (mobile) await page.screenshot({ path: out + "/" + name + "-" + tag + "-man-hinh-dau.png", fullPage: false });
    // internal link check
    const bad = [];
    for (const h of info.links) {
      if (/^(https?:|mailto:|tel:|data:)/.test(h)) continue;
      const u = new URL(h, base + path).href.split("#")[0];
      const rr = await fetch(u); if (!rr.ok) bad.push(h + " " + rr.status);
      if (h.startsWith("#")) { const ok = await page.$(h); if (!ok) bad.push("anchor " + h); }
    }
    report.push({ page: name, viewport: tag, status: resp.status(), overflowPx: info.overflow, images: info.imgs, brokenImages: info.broken, h1: info.h1, lang: info.lang, consoleErrors: errors, failedRequests: failed, badLinks: bad, loadMs: Date.now() - t0 });
    await page.close();
  }
}
// click-through CTA
const p = await browser.newPage();
await p.setViewport({ width: 390, height: 844, isMobile: true });
await p.goto(base + "/qua-tet/", { waitUntil: "networkidle0" });
await Promise.all([p.waitForNavigation({ waitUntil: "networkidle0" }), p.click(".hero .btn-zalo")]);
report.push({ ctaClick: "hero Zalo", landedOn: p.url(), h1: await p.$eval("h1", (e) => e.textContent) });
await browser.close();
fs.writeFileSync(out + "/browser-check.json", JSON.stringify(report, null, 2));
console.log(JSON.stringify(report, null, 1));
