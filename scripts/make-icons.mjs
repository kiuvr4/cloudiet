// Membuat semua ikon Android + splash dari logo Cloudiet. Jalankan: npm run icons
import sharp from 'sharp';
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
const RES = 'android/app/src/main/res';
const logo = readFileSync('assets/logo.svg', 'utf8');
const inner = logo.replace(/^<svg[^>]*>/, '').replace(/<\/svg>\s*$/, '');
const defs = inner.match(/<defs>.*?<\/defs>/)[0];
const cloud = inner.match(/<g transform=.*<\/g>$/)[0];
const svg = (body, size = 512) => Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="0 0 512 512">${defs}${body}</svg>`);
const star = (x, y, r) => `<path d="M${x} ${y - r}C${x + r * .18} ${y - r * .18} ${x + r * .18} ${y - r * .18} ${x + r} ${y}C${x + r * .18} ${y + r * .18} ${x + r * .18} ${y + r * .18} ${x} ${y + r}C${x - r * .18} ${y + r * .18} ${x - r * .18} ${y + r * .18} ${x - r} ${y}C${x - r * .18} ${y - r * .18} ${x - r * .18} ${y - r * .18} ${x} ${y - r}z" fill="#f6c453"/>`;
// Siluet awan (tanpa wajah) untuk ikon monokrom & notifikasi
const shape = (fill) => `<g fill="${fill}"><circle cx="256" cy="246" r="86"/><circle cx="180" cy="286" r="60"/><circle cx="332" cy="286" r="60"/><circle cx="200" cy="226" r="54"/><circle cx="312" cy="226" r="54"/><rect x="120" y="270" width="272" height="92" rx="46"/></g>`;
const fit = (body, s, dy = 0) => `<g transform="translate(256 ${256 + dy}) scale(${s}) translate(-256 -256)">${body}</g>`;

const D = { mdpi: 1, hdpi: 1.5, xhdpi: 2, xxhdpi: 3, xxxhdpi: 4 };
const png = (buf, size, out) => sharp(buf, { density: 72 * size / 512 * 4 }).resize(size, size).png().toFile(out);

const full = svg(inner);
const round = svg(`<clipPath id="c"><circle cx="256" cy="256" r="256"/></clipPath><g clip-path="url(#c)"><rect width="512" height="512" fill="url(#lcb)"/>${star(150, 150, 22)}${star(372, 372, 16)}${cloud}</g>`);
const bg = svg(`<rect width="512" height="512" fill="url(#lcb)"/>${star(165, 150, 20)}${star(360, 380, 15)}`);
const fg = svg(fit(cloud.replace(/<ellipse cx="256" cy="402"[^>]*>/, ''), 0.78, 6));
const mono = svg(fit(shape('#000'), 0.87, 6));
const stat = svg(fit(shape('#fff'), 1.6, 26));

for (const [d, m] of Object.entries(D)) {
  const dir = `${RES}/mipmap-${d}`; mkdirSync(dir, { recursive: true });
  await png(full, 48 * m, `${dir}/ic_launcher.png`);
  await png(round, 48 * m, `${dir}/ic_launcher_round.png`);
  await png(fg, 108 * m, `${dir}/ic_launcher_foreground.png`);
  await png(bg, 108 * m, `${dir}/ic_launcher_background.png`);
  await png(mono, 108 * m, `${dir}/ic_launcher_monochrome.png`);
  const sd = `${RES}/drawable-${d}`; mkdirSync(sd, { recursive: true });
  await png(stat, 24 * m, `${sd}/ic_stat_cloud.png`);
}
const adaptive = `<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background"/>
    <foreground android:drawable="@mipmap/ic_launcher_foreground"/>
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>
</adaptive-icon>
`;
writeFileSync(`${RES}/mipmap-anydpi-v26/ic_launcher.xml`, adaptive);
writeFileSync(`${RES}/mipmap-anydpi-v26/ic_launcher_round.xml`, adaptive);

// Splash (Android 11 ke bawah): langit pastel + logo di tengah
const splashSizes = { 'drawable': [480, 320], 'drawable-port-mdpi': [320, 480], 'drawable-port-hdpi': [480, 800], 'drawable-port-xhdpi': [720, 1280], 'drawable-port-xxhdpi': [960, 1600], 'drawable-port-xxxhdpi': [1280, 1920], 'drawable-land-mdpi': [480, 320], 'drawable-land-hdpi': [800, 480], 'drawable-land-xhdpi': [1280, 720], 'drawable-land-xxhdpi': [1600, 960], 'drawable-land-xxxhdpi': [1920, 1280] };
for (const [dir, [w, h]] of Object.entries(splashSizes)) {
  const s = Math.round(Math.min(w, h) * 0.34);
  const sky = Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}"><defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#d9edff"/><stop offset=".5" stop-color="#f4f9ff"/><stop offset="1" stop-color="#fff6dc"/></linearGradient></defs><rect width="100%" height="100%" fill="url(#g)"/></svg>`);
  const icon = await sharp(full, { density: 72 * s / 512 * 2 }).resize(s, s).png().toBuffer();
  await sharp(sky).composite([{ input: icon, gravity: 'center' }]).png().toFile(`${RES}/${dir}/splash.png`);
}
await png(full, 512, 'www/icon.png');
await png(full, 512, 'assets/icon-512.png');
console.log('Ikon & splash selesai dibuat.');
