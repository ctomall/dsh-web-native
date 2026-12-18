#!/usr/bin/env node
// 一步一版本：把 VERSION_CODE 加一，并按 patch/minor/major 提升 VERSION_NAME。
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const file = path.join(ROOT, 'version.properties');
const kind = (process.argv[2] || 'patch').toLowerCase();
if (!['patch', 'minor', 'major'].includes(kind)) {
  console.error('usage: node tools/bump-version.mjs [patch|minor|major]');
  process.exit(1);
}

const props = Object.fromEntries(fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, '')
  .split(/\r?\n/).filter((l) => l.includes('=') && !l.trim().startsWith('#'))
  .map((l) => { const i = l.indexOf('='); return [l.slice(0, i).trim(), l.slice(i + 1).trim()]; }));

const parts = (props.VERSION_NAME || '0.1.0').split('.').map(Number);
if (parts.length !== 3 || parts.some((n) => !Number.isFinite(n))) {
  console.error('VERSION_NAME is not x.y.z');
  process.exit(1);
}
if (kind === 'major') { parts[0] += 1; parts[1] = 0; parts[2] = 0; }
else if (kind === 'minor') { parts[1] += 1; parts[2] = 0; }
else { parts[2] += 1; }
const nextName = parts.join('.');
const nextCode = Number(props.VERSION_CODE || '1') + 1;

fs.writeFileSync(file, `VERSION_NAME=${nextName}\nVERSION_CODE=${nextCode}\n`, 'utf8');
console.log(`version ${props.VERSION_NAME} -> ${nextName} (versionCode ${nextCode})`);
console.log('下一步：在 CHANGELOG.md 顶部添加 `## v' + nextName + ' — YYYY-MM-DD` 段落，然后 commit + tag `v' + nextName + '` + push。');
