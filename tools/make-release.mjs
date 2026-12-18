#!/usr/bin/env node
/**
 * Turns the signed Gradle release APK into GitHub Release assets:
 *   dist/dsh-web-native-v<version>.apk
 *   dist/update.json              (consumed by the in-app one-tap updater)
 *   dist/release-body.md          (GitHub Release body)
 */
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const DIST = path.join(ROOT, 'dist');
const OWNER = process.env.DSH_WEB_OWNER || 'ctomall';
const REPO = process.env.DSH_WEB_REPO || 'dsh-web-native';

function fail(message) {
  console.error('[release] ERROR: ' + message);
  process.exit(1);
}

const props = Object.fromEntries(fs.readFileSync(path.join(ROOT, 'version.properties'), 'utf8')
  .replace(/^\uFEFF/, '').split(/\r?\n/).filter((l) => l.includes('=') && !l.trim().startsWith('#'))
  .map((l) => { const i = l.indexOf('='); return [l.slice(0, i).trim(), l.slice(i + 1).trim()]; }));
const versionName = props.VERSION_NAME;
const versionCode = Number(props.VERSION_CODE);
if (!versionName || !Number.isFinite(versionCode)) fail('version.properties is missing VERSION_NAME/VERSION_CODE.');

if (process.env.GITHUB_REF_NAME && process.env.GITHUB_REF_NAME !== `v${versionName}`) {
  fail(`Tag ${process.env.GITHUB_REF_NAME} does not match VERSION_NAME=${versionName}`);
}

const apkSource = path.join(ROOT, 'app', 'build', 'outputs', 'apk', 'release', 'app-release.apk');
if (!fs.existsSync(apkSource)) {
  fail('Signed release APK missing: app/build/outputs/apk/release/app-release.apk. Run `gradlew :app:assembleRelease` with the release keystore first.');
}

const changelog = fs.readFileSync(path.join(ROOT, 'CHANGELOG.md'), 'utf8');
const heading = `## v${versionName}`;
const headingAt = changelog.indexOf(heading);
if (headingAt < 0) fail(`CHANGELOG.md has no section starting with "${heading}"`);
const afterHeading = changelog.indexOf('\n', headingAt);
const rest = changelog.slice(afterHeading + 1);
const nextHeading = rest.search(/\n## /);
const notes = (nextHeading < 0 ? rest : rest.slice(0, nextHeading)).trim();
if (!notes) fail('The CHANGELOG section for this version is empty.');

fs.mkdirSync(DIST, { recursive: true });
const assetName = `dsh-web-native-v${versionName}.apk`;
const apkPath = path.join(DIST, assetName);
fs.copyFileSync(apkSource, apkPath);
const bytes = fs.readFileSync(apkPath);
const sha256 = crypto.createHash('sha256').update(bytes).digest('hex');
const publishedAt = process.env.RELEASE_PUBLISHED_AT || new Date().toISOString();
const tag = `v${versionName}`;
const releaseUrl = `https://github.com/${OWNER}/${REPO}/releases/tag/${tag}`;
const apkUrl = `https://github.com/${OWNER}/${REPO}/releases/download/${tag}/${assetName}`;

const manifest = {
  schema: 1,
  versionName,
  versionCode,
  packageName: 'dev.dsh.webnative',
  apkAsset: assetName,
  apkUrl,
  sha256,
  sizeBytes: bytes.length,
  publishedAt,
  notes,
  htmlUrl: releaseUrl,
};
fs.writeFileSync(path.join(DIST, 'update.json'), JSON.stringify(manifest, null, 2) + '\n', 'utf8');

const body = [
  notes,
  '',
  '---',
  '',
  '### 下载',
  '',
  `- 安装包：\`${assetName}\`（${(bytes.length / 1024).toFixed(1)} KB）`,
  `- SHA-256：\`${sha256}\``,
  `- versionCode：\`${versionCode}\` · 包名：\`dev.dsh.webnative\` · tag：\`${tag}\``,
  '',
  '### 在线一键升级',
  '',
  '- 已安装旧版的用户打开应用时，会静默读取本仓库最新 Release 的 `update.json`；有新版时弹出“发现新版本”对话框。',
  '- 点 **一键升级** → 下载 APK → 本机校验大小 / SHA-256 / 包名 / versionCode / 签名 → 打开 Android 系统安装器；按系统提示确认即可覆盖安装。',
  '- 首次需要在系统里允许 DSH Web Native 安装未知应用；之后返回应用点“继续安装”。',
  '- 升级不会丢失本地数据；同一签名才能覆盖安装。',
  '',
  '### 更新机制',
  '',
  '应用只读取本仓库最新非草稿、非预发布的 GitHub Release 里的 `update.json` 与 APK；任何校验失败都会拒绝安装。',
].join('\n');
fs.writeFileSync(path.join(DIST, 'release-body.md'), body + '\n', 'utf8');

console.log('[release] ' + assetName + ' (' + bytes.length + ' bytes)');
console.log('[release] sha256 ' + sha256);
console.log('[release] dist/update.json, dist/release-body.md written');
