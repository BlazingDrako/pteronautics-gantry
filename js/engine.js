// Starts OpenRocket's Java engine inside the browser and passes it one request at a time.
const LOADER = 'https://cjrtnc.leaningtech.com/5.1/loader.js';
let E = null, line = Promise.resolve();
export async function start(say) {
  say('Starting the engine', .12);
  await new Promise((ok, no) => { const s = document.createElement('script'); s.src = LOADER; s.onload = ok; s.onerror = () => no(new Error('offline')); document.head.append(s); });
  await window.cheerpjInit({ version: 17, status: 'none' });
  say('Loading the flight model', .34);
  const lib = await window.cheerpjRunLibrary('/app' + new URL('../engine/engine.jar', import.meta.url).pathname);
  E = await lib.pteronautics.gantry.Engine;
  say('Reading 1,942 thrust curves', .55);
  const r = String(await E.start()); if (r !== 'ready') throw new Error(r);
}
/** Sends one request and returns { ok, data }. The engine handles a single request at a time, so callers wait their turn. */
export function ask(what, body = '') {
  const job = line.then(async () => { const s = String(await E.call(what, body)); return { ok: s[0] === '1', data: what === 'save' && s[0] === '1' ? s.slice(1) : JSON.parse(s.slice(1)) }; });
  line = job.catch(() => {}); return job;
}
export const query = o => new URLSearchParams(o).toString();
