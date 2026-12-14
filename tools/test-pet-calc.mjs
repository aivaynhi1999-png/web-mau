// Kiểm tra công cụ tính tiền lưu trú của pet-spa. usage: node tools/test-pet-calc.mjs <baseUrl>
import puppeteer from "puppeteer-core";
const base = process.argv[2].replace(/\/$/, "");
const b = await puppeteer.launch({ executablePath: "/usr/bin/google-chrome", headless: true, args: ["--no-sandbox", "--disable-gpu"] });
const p = await b.newPage(); await p.goto(base + "/pet-spa/", { waitUntil: "networkidle0" });
const read = () => p.evaluate(() => [document.getElementById("total").textContent, document.getElementById("dep").textContent]);
const out = [];
out.push(["mặc định (mèo, 2 đêm thường, 3 đêm Tết)", await read(), "kỳ vọng 130.000×2 + 160.000×3 = 740.000₫, cọc 222.000₫"]);
await p.select("#room", "200000"); await p.$eval("#n1", (e) => { e.value = "1"; e.dispatchEvent(new Event("input", { bubbles: true })); }); await p.$eval("#n2", (e) => { e.value = "0"; e.dispatchEvent(new Event("input", { bubbles: true })); });
out.push(["chó 10–20kg, 1 đêm thường", await read(), "kỳ vọng 200.000₫, cọc 60.000₫"]);
console.log(JSON.stringify(out, null, 1)); await b.close();
