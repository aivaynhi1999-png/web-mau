import puppeteer from "puppeteer-core";
import fs from "node:fs";
const base = "http://127.0.0.1:8199";
const out = "/workspace/digital-products/web-mau-smb/_work/hoa";
const browser = await puppeteer.launch({ executablePath: "/usr/bin/google-chrome", headless: true, args: ["--no-sandbox", "--disable-gpu"] });
const res = [];
for (const [path, name] of [["/hoa/", "hoa"], ["/", "hub"]]) {
  for (const [vw, vh, tag, mobile] of [[360, 780, "mobile-360", true], [390, 844, "mobile-390", true], [1280, 800, "desktop-1280", false]]) {
    const page = await browser.newPage();
    await page.setViewport({ width: vw, height: vh, deviceScaleFactor: 1, isMobile: mobile, hasTouch: mobile });
    const errors = [], failed = [];
    page.on("console", (m) => { if (m.type() === "error") errors.push(m.text()); });
    page.on("pageerror", (e) => errors.push(String(e)));
    page.on("response", (r) => { if (r.status() >= 400) failed.push(r.status() + " " + r.url()); });
    await page.goto(base + path, { waitUntil: "networkidle0" });
    await page.evaluate(async () => { for (let y = 0; y < document.body.scrollHeight; y += 400) { window.scrollTo({ top: y, behavior: "instant" }); await new Promise((r) => setTimeout(r, 60)); } window.scrollTo({ top: 0, behavior: "instant" }); });
    await new Promise((r) => setTimeout(r, 400));
    const info = await page.evaluate(() => ({
      overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth,
      imgs: document.images.length,
      broken: [...document.images].filter((i) => !i.complete || i.naturalWidth === 0).map((i) => i.src),
      h1: document.querySelectorAll("h1").length,
      hoaLink: !!document.querySelector('a[href="hoa/"]'),
    }));
    let filters = null;
    if (name === "hoa") {
      filters = {};
      const pick = async (n, v) => { await page.evaluate((n, v) => { document.querySelector('input[name="' + n + '"][value="' + v + '"]').click(); }, n, v); return page.evaluate(() => [...document.querySelectorAll("#ds-hoa .flower")].filter((li) => !li.hidden).length + " | " + document.getElementById("dem").textContent); };
      filters.all = await pick("dip", "tat-ca");
      filters.sinhnhat = await pick("dip", "sinh-nhat");
      filters.totnghiep = await pick("dip", "tot-nghiep");
      filters.khaitruong_duoi300 = await pick("gia", "duoi-300");
      filters.tet = await pick("dip", "tet");
      filters.tet_duoi300_empty_msg_hidden = await page.evaluate(() => document.getElementById("trong").hidden);
      await pick("dip", "tat-ca"); filters.reset = await pick("gia", "tat-ca");
      filters.tel = await page.evaluate(() => document.querySelectorAll('a[href^="tel:"]').length);
      filters.zalo = await page.evaluate(() => document.querySelectorAll('a[href="../lien-he-mau.html"]').length);
    }
    await page.screenshot({ path: out + "/" + name + "-" + tag + ".png", fullPage: true });
    res.push({ name, tag, errors, failed, ...info, filters });
    await page.close();
  }
}
await browser.close();
fs.writeFileSync(out + "/check-hoa.json", JSON.stringify(res, null, 1));
console.log(JSON.stringify(res, null, 1));
