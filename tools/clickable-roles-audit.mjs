// Source-level regression guard for Compose interactive role semantics.
// Every clickable/selectable/toggleable/combinedClickable in the main UI tree
// must either carry a Role or be one of the intentional, explicitly listed
// dismiss/no-op surfaces below.
import fs from 'node:fs';
import path from 'node:path';
import process from 'node:process';

const root = path.resolve(process.cwd(), 'app/src/main/java/dev/dsh/webnative/ui');
const files = [];
(function walk(dir) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full);
    else if (entry.name.endsWith('.kt')) files.push(full);
  }
})(root);

function intentional(file, window) {
  const base = path.basename(file);
  if (base === 'ChatScreen.kt') {
    return window.includes('interactionSource = scrimInteraction');
  }
  if (base === 'SidebarDrawer.kt') {
    return window.includes('swallowInteraction');
  }
  if (base === 'SettingsContent.kt') {
    return /\.clickable \{ (shortcutsDialogOpen = false|languageDialog = false|infoOpen = false|helpDialog = null) \}/.test(window)
      || /\.clickable \{\}/.test(window)
      || /\.clickable\(\) \{\}/.test(window);
  }
  return false;
}

let total = 0;
let withRole = 0;
const intentionalHits = [];
const violations = [];
for (const file of files) {
  const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    if (!/\.(clickable|selectable|toggleable|combinedClickable)\b/.test(line) || /^\s*import\b/.test(line)) continue;
    total++;
    const window = lines.slice(i, i + 6).join('\n');
    if (window.includes('Role.')) {
      withRole++;
    } else if (intentional(file, window)) {
      intentionalHits.push(`${path.relative(root, file)}:${i + 1}: ${line.trim()}`);
    } else {
      violations.push(`${path.relative(root, file)}:${i + 1}: ${line.trim()}`);
    }
  }
}

console.log(`ROLE-AUDIT total=${total} withRole=${withRole} intentional=${intentionalHits.length}`);
for (const hit of intentionalHits) console.log(`ALLOWED no-role ${hit}`);
if (violations.length) {
  for (const hit of violations) console.error(`FAIL unroled clickable ${hit}`);
  process.exitCode = 1;
} else {
  console.log('ROLE-AUDIT PASSED');
}
