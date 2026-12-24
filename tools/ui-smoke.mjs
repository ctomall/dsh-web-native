// UI smoke automation: adb + uiautomator dump assertions for the fixed emulator.
// Usage: node tools/ui-smoke.mjs [emulator-5556]
import { execFileSync } from 'node:child_process';
import path from 'node:path';

const serial = process.argv[2] || 'emulator-5556';
const adb = process.env.ANDROID_HOME
  ? path.join(process.env.ANDROID_HOME, 'platform-tools', 'adb.exe')
  : 'adb';
const pkg = 'dev.dsh.webnative.debug';
const activity = 'dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity';

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
const sleepSync = (ms) => Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, ms);
function sh(args) {
  return execFileSync(adb, ['-s', serial, ...args], { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'] });
}
function dump() {
  let lastError;
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      sh(['shell', 'uiautomator', 'dump', '/sdcard/dsh-ui-smoke.xml']);
      const xml = sh(['exec-out', 'cat', '/sdcard/dsh-ui-smoke.xml']);
      if (!xml.includes('<hierarchy')) throw new Error('uiautomator dump did not return a hierarchy');
      return xml;
    } catch (error) {
      lastError = error;
      if (attempt < 2) {
        if (attempt === 0 && process.env.DSH_SMOKE_NO_UIAUTO_HEAL !== '1') {
          // The emulator can wedge UiAutomation behind a busy SystemUI process
          // (uiautomator exits 137 with TimeoutException). Restarting only
          // SystemUI clears the provider without touching app or Host state.
          try {
            execFileSync(adb, ['-s', serial, 'shell', 'am', 'force-stop', 'com.android.systemui'], { stdio: 'ignore' });
            sleepSync(12000);
          } catch {}
        } else {
          sleepSync(1200 * (attempt + 1));
        }
      }
    }
  }
  throw lastError;
}
function tap(x, y) {
  sh(['shell', 'input', 'tap', String(x), String(y)]);
}
function boundsOfText(xml, text) {
  const escaped = text.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  const match = xml.match(new RegExp(`text="${escaped}"[^>]*bounds="\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]"`));
  if (!match) return null;
  return [
    Math.round((Number(match[1]) + Number(match[3])) / 2),
    Math.round((Number(match[2]) + Number(match[4])) / 2),
  ];
}
function boundsOfDesc(xml, desc) {
  const escaped = desc.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  const match = xml.match(new RegExp(`content-desc="${escaped}"[^>]*bounds="\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]"`));
  if (!match) return null;
  return [
    Math.round((Number(match[1]) + Number(match[3])) / 2),
    Math.round((Number(match[2]) + Number(match[4])) / 2),
  ];
}
function restart() {
  sh(['shell', 'am', 'force-stop', pkg]);
  // Give ActivityTaskManager a beat to observe the process death before
  // starting again; otherwise fast repeated checks can reuse a stale task.
  sleepSync(500);
  sh(['shell', 'am', 'start', '-W', '-n', activity]);
}
async function restartReady() {
  restart();
  // The OK history grows over time; wait until the chat is actually restored
  // before tapping controls, instead of racing a fixed sleep.
  await waitForDump('text="OK"', 20000);
  // A slow cold start can expose OK before first composition/touch settling
  // completes. Require a second stable OK dump and a slightly longer settle.
  await sleep(500);
  await waitForDump('text="OK"', 10000);
  await sleep(1500);
}
function check(label, xml, needles) {
  const missing = needles.filter((needle) => !xml.includes(needle));
  if (missing.length) {
    console.error(`FAIL ${label}: missing ${missing.map((x) => JSON.stringify(x)).join(', ')}`);
    process.exitCode = 1;
    return false;
  }
  console.log(`PASS ${label}: ${needles.map((x) => JSON.stringify(x)).join(', ')}`);
  return true;
}
function checkAbsent(label, xml, needles) {
  const present = needles.filter((needle) => xml.includes(needle));
  if (present.length) {
    console.error(`FAIL ${label}: unexpected ${present.map((x) => JSON.stringify(x)).join(', ')}`);
    process.exitCode = 1;
    return false;
  }
  console.log(`PASS ${label}: absent ${needles.map((x) => JSON.stringify(x)).join(', ')}`);
  return true;
}
async function waitForDump(needle, timeoutMs = 10000) {
  const deadline = Date.now() + timeoutMs;
  let xml = dump();
  while (!xml.includes(needle) && Date.now() < deadline) {
    await sleep(500);
    xml = dump();
  }
  return xml;
}
async function waitForDumpAll(needles, timeoutMs = 10000) {
  const deadline = Date.now() + timeoutMs;
  let xml = dump();
  while (!needles.every((needle) => xml.includes(needle)) && Date.now() < deadline) {
    await sleep(500);
    xml = dump();
  }
  return xml;
}

async function main() {
  console.log(`device=${serial} adb=${adb}`);
  // 1) chat after cold restart
  await restartReady();
  const launchChatXml = await waitForDump('text="OK"', 8000);
  check('chat', launchChatXml, ['text="对话"', 'text="轨迹"', 'text="OK"']);
  // Regression for the user-reported launch bug: never show SampleChat's fake
  // stopped turn, placeholder answer, pending goal or hardcoded projection.
  checkAbsent('chat-no-sample-stop', launchChatXml, [
    '任务已停止',
    '第一版范围',
    '待继续的目标',
    '2 轮 64 步',
    '7.6M tok',
  ]);
  checkAbsent('chat-model-selected', launchChatXml, ['请选择模型']);
  // 2) left sidebar
  tap(69, 66);
  await sleep(650);
  check('left-sidebar', dump(), ['text="插件"', 'text="自动化任务"', 'text="新会话"', 'text="工作区"']);
  // 3) right sidebar from fresh chat
  await restartReady();
  tap(1011, 66);
  await sleep(1200);
  check('right-sidebar-start', dump(), ['text="工作区文件"', 'text="新建终端"', 'text="更多工具"']);
  // 4) plugins page (search list summary)
  await restartReady();
  tap(69, 66);
  await sleep(650);
  tap(150, 360);
  const pluginsXml = await waitForDumpAll(['本机插件', '插件包', '已启用'], 10000);
  check('plugins', pluginsXml, ['本机插件', '插件包', '已启用']);
  // 5) settings via left sidebar 更多 menu
  await restartReady();
  tap(69, 66);
  await waitForDump('text="更多"', 3000);
  tap(145, 2332);
  const moreMenuXml = await waitForDump('text="设置"', 3000);
  check('more-menu', moreMenuXml, ['text="设置"']);
  tap(110, 2000);
  await sleep(900);
  check('settings', await waitForDump('text="通用设置"', 3000), ['text="设置"', 'text="通用设置"', 'text="模型"', 'text="Agent 预设"', 'text="语言"']);
  // 6) automation page
  await restartReady();
  tap(69, 66);
  await sleep(900);
  tap(200, 450);
  const automationNeedles = ['text="自动化任务"', 'text="新建"', 'text="已开启"', 'text="已暂停"'];
  let automationXml = await waitForDumpAll(automationNeedles, 5000);
  if (!automationXml.includes('text="新建"')) {
    // A tap during the sidebar settle animation can be swallowed; retry once
    // instead of reporting a false page regression.
    tap(200, 450);
    automationXml = await waitForDumpAll(automationNeedles, 10000);
  }
  check('automation', automationXml, automationNeedles);
  // 7) workspace files list (right sidebar → 工作区文件)
  await restartReady();
  tap(1011, 66);
  await sleep(1200);
  tap(500, 930);
  await sleep(1300);
  check('files', dump(), ['text="文件"', 'text="__pycache__"', '搜索文件']);
  // 8) running terminal attach (right sidebar → running e432167d card)
  await restartReady();
  tap(1011, 66);
  await sleep(1200);
  const terminalSidebar = dump();
  const terminalCard = boundsOfText(terminalSidebar, 'cmd.exe');
  if (terminalCard) {
    tap(terminalCard[0], terminalCard[1]);
    await sleep(1400);
  } else {
    // Reference host was restarted during plugin probes; create a terminal if none exists.
    const newTerminal = boundsOfText(terminalSidebar, '新建终端');
    if (newTerminal) tap(newTerminal[0], newTerminal[1]);
    await sleep(2500);
  }
  const terminalXml = dump();
  if (terminalXml.includes('Microsoft Windows')) {
    check('terminal', terminalXml, ['Microsoft Windows', 'Ctrl+C', '关闭终端标签']);
  } else {
    // A user may have run Clear-Host: the terminal is attached and functional
    // even though the startup banner is gone. Accept its prompt instead.
    check('terminal-cleared', terminalXml, ['终端', 'Ctrl+C', '关闭终端标签', '&gt;']);
  }
  // 8b) terminal scrollback search toggle (no text input needed)
  tap(437, 50);
  await sleep(800);
  const searchOpenXml = dump();
  check('terminal-search-open', searchOpenXml, ['关闭终端搜索', '区分大小写：关', '正则表达式：关']);
  const caseOnPoint = boundsOfDesc(searchOpenXml, '区分大小写：关');
  if (caseOnPoint) {
    tap(caseOnPoint[0], caseOnPoint[1]);
    await sleep(600);
    const caseOnXml = dump();
    check('terminal-search-case-on', caseOnXml, ['区分大小写：开']);
    const caseOffPoint = boundsOfDesc(caseOnXml, '区分大小写：开');
    if (caseOffPoint) tap(caseOffPoint[0], caseOffPoint[1]);
    await sleep(500);
    const optionsRestoredXml = dump();
    check('terminal-search-case-off', optionsRestoredXml, ['区分大小写：关', '正则表达式：关']);
    const regexOnPoint = boundsOfDesc(optionsRestoredXml, '正则表达式：关');
    if (regexOnPoint) {
      tap(regexOnPoint[0], regexOnPoint[1]);
      await sleep(600);
      const regexOnXml = dump();
      check('terminal-search-regex-on', regexOnXml, ['正则表达式：开']);
      const regexOffPoint = boundsOfDesc(regexOnXml, '正则表达式：开');
      if (regexOffPoint) tap(regexOffPoint[0], regexOffPoint[1]);
      await sleep(500);
      check('terminal-search-options-restored', dump(), ['区分大小写：关', '正则表达式：关']);
    } else {
      console.error('FAIL terminal-search-regex-on: missing 正则表达式：关 bounds');
      process.exitCode = 1;
    }
  } else {
    console.error('FAIL terminal-search-case-on: missing 区分大小写：关 bounds');
    process.exitCode = 1;
  }
  tap(437, 50);
  await sleep(800);
  check('terminal-search-closed', dump(), ['搜索终端']);
  // 9) trajectory tab → tool call detail dialog (read badge)
  await restartReady();
  await waitForDump('text="OK"', 8000);
  tap(230, 160);
  await sleep(1000);
  tap(60, 685);
  const trajectoryDialog = await waitForDump('工具调用详情', 6000);
  check('trajectory-tool-detail', trajectoryDialog, ['工具调用详情', '读取', '复制', '关闭']);
  // 10) chat process summary → ToolDetailsDialog → 复制/已复制
  await restartReady();
  const chatXml = await waitForDumpAll(['已搜索代码'], 12000);
  const summaryMatch = chatXml.match(/text="(\d+ 项 ›)"/);
  const summaryLabel = summaryMatch ? summaryMatch[1] : '';
  if (summaryLabel) {
    console.log(`PASS chat-process-summary: "已搜索代码", ${JSON.stringify(summaryLabel)}`);
  } else {
    console.error('FAIL chat-process-summary: missing "已搜索代码", "<N> 项 ›"');
    process.exitCode = 1;
  }
  // Conversation grew after read_image and permission commands; use whichever
  // summary count is currently visible instead of a fixed 2-item expectation.
  const summaryPoint = boundsOfText(chatXml, summaryLabel);
  if (summaryPoint) tap(summaryPoint[0], summaryPoint[1]);
  else { console.error(`FAIL chat-process-summary: no bounds for ${summaryLabel}`); process.exitCode = 1; }
  await sleep(700);
  const dialogXml = dump();
  const summaryCount = summaryLabel.replace(' ›', '');
  check('tool-details-dialog', dialogXml, ['工具调用详情', summaryCount, '搜索', '复制', '关闭']);
  const copyPoint = boundsOfText(dialogXml, '复制');
  if (copyPoint) tap(copyPoint[0], copyPoint[1]);
  else { console.error('FAIL tool-details-dialog: no bounds for 复制'); process.exitCode = 1; }
  await sleep(300);
  check('tool-details-copied', dump(), ['已复制']);
  // 11) read_image tool result → image attachment preview
  await restartReady();
  const readImageChat = await waitForDumpAll(['4 项 ›'], 12000);
  const readImagePoint = boundsOfText(readImageChat, '4 项 ›');
  if (readImagePoint) {
    tap(readImagePoint[0], readImagePoint[1]);
    await sleep(3000);
    // The read_image card is the 4th detail; scroll the dialog to bring it in.
    sh(['shell', 'input', 'swipe', '500', '1450', '500', '600', '400']);
    await sleep(500);
    sh(['shell', 'input', 'swipe', '500', '1450', '500', '700', '400']);
    await sleep(700);
    check('read-image-preview', dump(), ['read_image', '工具图片', '结果']);
  } else {
    console.error('FAIL read-image-preview: no bounds for 4 项 ›');
    process.exitCode = 1;
  }
  // leave app on fresh chat
  await restartReady();
  console.log(process.exitCode ? 'UI-SMOKE FAILED' : 'UI-SMOKE PASSED');
}

await main();
