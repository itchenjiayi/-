import { execSync } from 'node:child_process';
import { writeFileSync } from 'node:fs';

const base = process.env.VHR_BASE_URL || 'http://127.0.0.1:8081';
const iterations = Number(process.env.VHR_BENCH_ROUNDS || 20);
const requestTimeoutMs = Number(process.env.VHR_TIMEOUT_MS || 5000);
const execTimeoutMs = Number(process.env.VHR_EXEC_TIMEOUT_MS || 5000);
const redisDb = process.env.VHR_REDIS_DB || '0';
const username = process.env.VHR_TEST_USERNAME || 'admin';
const password = process.env.VHR_TEST_PASSWORD || '';
const dictKey = 'vhr:dict:nations';

const hardTimeout = setTimeout(() => {
  console.error('benchmark timeout after 5 minutes');
  process.exit(2);
}, 300000);

const redis = (args) => execSync(`redis-cli -n ${redisDb} ${args}`, {
  encoding: 'utf8',
  timeout: execTimeoutMs
}).trim();

async function fetchJson(path, options = {}) {
  const response = await fetch(base + path, {
    ...options,
    signal: AbortSignal.timeout(requestTimeoutMs)
  });
  return await response.json();
}

async function getToken() {
  const captchaResp = await fetchJson('/captcha');
  if (captchaResp.status !== 200) throw new Error('captcha: ' + captchaResp.message);
  const captchaId = captchaResp.data.captchaId;
  const answer = redis(`GET vhr:captcha:${captchaId}`);
  const loginResp = await fetchJson('/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username,
      password,
      captchaId,
      captcha: answer
    })
  });
  if (loginResp.status !== 200) throw new Error('login: ' + loginResp.message);
  return loginResp.data.token;
}

function stats(values) {
  const sorted = [...values].sort((a, b) => a - b);
  const sum = sorted.reduce((acc, value) => acc + value, 0);
  return {
    min: sorted[0].toFixed(1),
    avg: (sum / sorted.length).toFixed(1),
    p50: sorted[Math.floor(sorted.length * 0.5)].toFixed(1),
    p95: sorted[Math.min(sorted.length - 1, Math.floor(sorted.length * 0.95))].toFixed(1),
    max: sorted[sorted.length - 1].toFixed(1)
  };
}

async function measure(headers, clearBeforeEach) {
  const values = [];
  for (let i = 0; i < iterations; i++) {
    if (clearBeforeEach) {
      redis(`DEL ${dictKey}`);
    }
    const start = performance.now();
    const resp = await fetchJson('/employee/basic/nations', { headers });
    values.push(performance.now() - start);
    if (resp.status !== 200) throw new Error('nations: ' + resp.message);
  }
  return stats(values);
}

const token = await getToken();
const headers = { Authorization: 'Bearer ' + token };

redis(`DEL ${dictKey}`);
const cold = await measure(headers, true);

redis(`DEL ${dictKey}`);
await fetchJson('/employee/basic/nations', { headers });
const hot = await measure(headers, false);

const hitRatio = redis(`EXISTS ${dictKey}`) === '1' ? '100%' : '0%';
const report = [
  '# 字典缓存基准结果',
  '',
  `- 样本数：${iterations}`,
  `- 缓存命中率（热路径结束）：${hitRatio}`,
  '',
  '| 路径 | min(ms) | avg(ms) | p50(ms) | p95(ms) | max(ms) |',
  '|---|---:|---:|---:|---:|---:|',
  `| 冷路径（每次删 key，查库并回填） | ${cold.min} | ${cold.avg} | ${cold.p50} | ${cold.p95} | ${cold.max} |`,
  `| 热路径（直接命中 Redis） | ${hot.min} | ${hot.avg} | ${hot.p50} | ${hot.p95} | ${hot.max} |`,
  ''
].join('\n');

console.log(report);
if (process.env.VHR_BENCH_OUT) {
  writeFileSync(process.env.VHR_BENCH_OUT, report, 'utf8');
}

redis(`DEL ${dictKey}`);
clearTimeout(hardTimeout);
