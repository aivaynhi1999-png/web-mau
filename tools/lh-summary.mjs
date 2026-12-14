import fs from "node:fs";
// usage: node tools/lh-summary.mjs <report.json> ...   (in ra điểm 4 hạng mục + audit chưa đạt)
for (const f of process.argv.slice(2)) {
  const j = JSON.parse(fs.readFileSync(f, "utf8"));
  const c = j.categories, s = (k) => Math.round(c[k].score * 100);
  console.log(f.replace(/^.*web-mau-smb\//, ""), "|", j.finalDisplayedUrl, "| form:", j.configSettings.formFactor,
    "| P", s("performance"), "A", s("accessibility"), "BP", s("best-practices"), "SEO", s("seo"),
    "| LCP", j.audits["largest-contentful-paint"].displayValue, "TBT", j.audits["total-blocking-time"].displayValue, "CLS", j.audits["cumulative-layout-shift"].displayValue);
  for (const [k, cat] of Object.entries(c)) for (const r of cat.auditRefs) { const a = j.audits[r.id]; if (a.score !== null && a.score < 1 && r.weight > 0) console.log("   -", k, r.id, a.score, a.displayValue || ""); }
}
