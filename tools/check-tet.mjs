// Kiểm thử trình duyệt thật: chụp ảnh mobile 360px + desktop 1280px, kiểm tràn ngang, ảnh lỗi, lỗi console, link nội bộ.
// Bản kiểm cho 3 mẫu mùa Tết + hub. usage: node tools/check-tet.mjs <baseUrl> <outDir-root> ; ví dụ: node tools/check.mjs http://127.0.0.1:8099 .
import puppeteer from "puppeteer-core";
import fs from "node:fs";
const base = process.argv[2].replace(/\/$/, ""), out = process.argv[3] || ".";
const pages = [["/ao-dai-tet/", "ao-dai-tet", "ao-dai-tet/screenshots"], ["/cafe-tet/", "cafe-tet", "cafe-tet/screenshots"], ["/pet-spa/", "pet-spa", "pet-spa/screenshots"], ["/", "hub", "screenshots-tet-hub"]];
const browser = await puppeteer.launch({ executablePath: "/usr/bin/google-chrome", headless: true, args: ["--no-sandbox", "--disable-gpu"] });
const results = [];
for (const [path, name, dir] of pages) {
  fs.mkdirSync(`${out}/${dir}`, { recursive: true });
  for (const [vw, vh, tag, mobile] of [[360, 780, "mobile-360", true], [1280, 800, "desktop-1280", false]]) {
    const page = await browser.newPage();
    await page.setViewport({ width: vw, height: vh, deviceScaleFactor: mobile ? 2 : 1, isMobile: mobile, hasTouch: mobile });
    const errors = [], failed = [];
    page.on("console", (m) => { if (m.type() === "error") errors.push(m.text()); });
    page.on("pageerror", (e) => errors.push(String(e)));
    page.on("response", (r) => { if (r.status() >= 400) failed.push(r.status() + " " + r.url()); });
    await page.goto(base + path, { waitUntil: "networkidle0" });
    // cuộn để kích hoạt ảnh lazy
    await page.evaluate(async () => { for (let y = 0; y < document.body.scrollHeight; y += 400) { window.scrollTo({ top: y, behavior: "instant" }); await new Promise((r) => setTimeout(r, 60)); } window.scrollTo({ top: 0, behavior: "instant" }); });
    await page.evaluate(async () => { for (let i = 0; i < 50 && [...document.images].some((m) => !m.complete); i++) await new Promise((r) => setTimeout(r, 100)); });
    await new Promise((r) => setTimeout(r, 300));
    const info = await page.evaluate(() => ({
      overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth,
      imgs: [...document.images].length,
      broken: [...document.images].filter((i) => !i.complete || i.naturalWidth === 0).map((i) => i.src),
      links: [...document.querySelectorAll("a[href]")].map((a) => a.getAttribute("href")),
      h1: document.querySelectorAll("h1").length,
    }));
    await page.screenshot({ path: `${out}/${dir}/${tag}.png`, fullPage: true });
    results.push({ page: name, viewport: tag, ...info, links: undefined, linkCount: info.links.length, errors, failed, _links: info.links });
    await page.close();
  }
}
// kiểm link nội bộ (bỏ link ngoài, tel, anchor)
const bad = [];
for (const r of results.filter((x) => x.viewport === "mobile-360")) {
  const pbase = pages.find((p) => p[1] === r.page)[0];
  for (const l of new Set(r._links)) {
    if (/^(https?:|tel:|mailto:)/.test(l)) continue;
    if (l.startsWith("#")) { continue; }
    const u = new URL(l, base + (pbase === "" ? "/" : pbase));
    const res = await fetch(u); if (res.status !== 200) bad.push(r.page + " -> " + l + " " + res.status);
  }
}
for (const r of results) delete r._links;
console.log(JSON.stringify({ results, badInternalLinks: bad }, null, 1));
await browser.close();
