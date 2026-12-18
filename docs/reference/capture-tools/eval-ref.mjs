import fs from 'node:fs';
import { connect } from './cdp.mjs';

const exprFile = process.argv[2];
const shotName = process.argv[3];
const expr = fs.readFileSync(exprFile, 'utf8');
const c = await connect(9333);
await c.send('Page.enable');
await c.send('Runtime.enable');
await c.setMobile(390, 844, 3);
const result = await c.evaluate(expr);
console.log(typeof result === 'string' ? result : JSON.stringify(result, null, 2));
if (shotName) {
  await c.wait(800);
  await c.screenshot('.tmp/dsh-web-ref/refs/' + shotName);
  console.log('saved shot', shotName);
}
c.close();
