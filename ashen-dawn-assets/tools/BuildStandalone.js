// Builds preview/level01_scroll_standalone.html: the same preview with every PNG embedded,
// so it works however it is opened. Rerun after changing any asset. Usage: node tools/BuildStandalone.js
const fs = require('fs'), path = require('path');
const dir = path.join(__dirname, '../levels/level-01-abandoned-city/preview');
const html = fs.readFileSync(path.join(dir, 'level01_scroll.html'), 'utf8');
const declarations = html.split('<script>')[1].split("const c = document")[0];
const assets = new Function('Image', declarations + '; return assets')(function () {});
const data = {};
for (const a of assets) data[a.path] = 'data:image/png;base64,' + fs.readFileSync(path.join(dir, a.path)).toString('base64');
const out = html.replace('<script>', () => '<script>window.EMBEDDED = ' + JSON.stringify(data) + ';</script>\n<script>');
fs.writeFileSync(path.join(dir, 'level01_scroll_standalone.html'), out);
console.log(Object.keys(data).length, 'images embedded,', (out.length / 1048576).toFixed(1), 'MB');
