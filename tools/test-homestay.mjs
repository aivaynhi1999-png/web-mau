// Kiểm thử hành vi công cụ tính tiền của homestay. usage: node tools/test-homestay.mjs <baseUrl>
import puppeteer from "puppeteer-core";
const base = (process.argv[2] || "http://127.0.0.1:8099").replace(/\/$/, "");
const b = await puppeteer.launch({ executablePath: "/usr/bin/google-chrome", headless: true, args: ["--no-sandbox"] });
const p = await b.newPage(); await p.goto(base + "/homestay/", { waitUntil: "networkidle0" });
const out = async () => p.$eval("#total", (e) => e.textContent);
const cases = []; let fail = 0;
const check = (name, got, want) => { const ok = got.includes(want); if (!ok) fail++; cases.push((ok ? "PASS " : "FAIL ") + name + " => " + got); };
check("mặc định 2 đêm A-frame", await out(), "1.300.000₫");
await p.select("#room", "1200000"); check("đổi sang phòng gia đình", await out(), "2.400.000₫");
await p.$eval("#nights", (e) => { e.value = "3"; e.dispatchEvent(new Event("input", { bubbles: true })); }); check("3 đêm gia đình", await out(), "3.600.000₫");
await p.$eval("#nights", (e) => { e.value = "999"; e.dispatchEvent(new Event("input", { bubbles: true })); }); check("giới hạn tối đa 30 đêm", await out(), "36.000.000₫");
await p.$eval("#nights", (e) => { e.value = ""; e.dispatchEvent(new Event("input", { bubbles: true })); }); check("ô trống -> tối thiểu 1 đêm", await out(), "1.200.000₫");
await p.click("#calc button[type=submit]"); check("bấm nút Tính tiền không tải lại trang", p.url(), "/homestay/");
console.log(cases.join("\n")); console.log(fail ? "FAILED " + fail : "ALL PASS"); await b.close(); process.exit(fail ? 1 : 0);
