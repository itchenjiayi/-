import { execSync } from 'node:child_process';

const base = process.env.VHR_BASE_URL || 'http://127.0.0.1:8081';
const forwardedIp = process.env.VHR_XFF || '9.9.9.9';
const expectedIp = process.env.VHR_TRUST_PROXY === '1' ? forwardedIp : '127.0.0.1';
const requestTimeoutMs = Number(process.env.VHR_TIMEOUT_MS || 5000);
const execTimeoutMs = Number(process.env.VHR_EXEC_TIMEOUT_MS || 5000);
const redisDb = process.env.VHR_REDIS_DB || '0';
const username = process.env.VHR_TEST_USERNAME || 'admin';
const password = process.env.VHR_TEST_PASSWORD || '';

const redis = (args) => execSync(`redis-cli -n ${redisDb} ${args}`, {
  encoding: 'utf8',
  timeout: execTimeoutMs
}).trim();

const check = (name, ok, extra = '') => {
  console.log(`${ok ? 'PASS' : 'FAIL'} ${name}${extra ? ' :: ' + extra : ''}`);
  if (!ok) process.exitCode = 1;
};

async function fetchJson(path, options = {}) {
  const response = await fetch(base + path, {
    ...options,
    signal: AbortSignal.timeout(requestTimeoutMs)
  });
  return await response.json();
}

async function getCaptcha() {
  const json = await fetchJson('/captcha');
  if (json.status !== 200) throw new Error('captcha: ' + json.message);
  return {
    id: json.data.captchaId,
    answer: redis(`GET vhr:captcha:${json.data.captchaId}`)
  };
}

async function login(user, captchaId, captcha, rawPassword = password) {
  return await fetchJson('/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-Forwarded-For': forwardedIp
    },
    body: JSON.stringify({ username: user, password: rawPassword, captchaId, captcha })
  });
}

function clearLoginKeys() {
  const keys = redis('--scan --pattern "vhr:login:fail:*"').split('\n').map((k) => k.trim()).filter(Boolean);
  if (keys.length) {
    redis(`DEL ${keys.join(' ')}`);
  }
}

function clearDictKeys() {
  redis('DEL vhr:dict:nations vhr:dict:politicsstatus vhr:dict:departments vhr:dict:joblevels vhr:dict:positions vhr:dict:roles');
}

const failKey = (username) => `vhr:login:fail:${expectedIp}:${username}`;

clearLoginKeys();
clearDictKeys();

const c1 = await getCaptcha();
const ok = await login(username, c1.id, c1.answer);
check('correct login', ok.status === 200, ok.message);
const token = ok.data?.token || '';

if (token) {
  const headers = { Authorization: 'Bearer ' + token };
  const r1 = await fetchJson('/employee/basic/nations', { headers });
  check('dictionary response shape', Array.isArray(r1.data), `count=${Array.isArray(r1.data) ? r1.data.length : 'n/a'}`);
  const r2 = await fetchJson('/employee/basic/nations', { headers });
  check('dictionary cache hit', Array.isArray(r2.data) && redis('EXISTS vhr:dict:nations') === '1');
}

const c2 = await getCaptcha();
const badCaptcha = await login(username, c2.id, 'ZZZZ');
check('captcha error has no attempt hint', badCaptcha.message === '验证码输入错误', badCaptcha.message);

const failures = [];
for (let i = 0; i < 5; i++) {
  const c = await getCaptcha();
  failures.push((await login(username, c.id, c.answer, 'wrong-password')).message);
}
check('failure countdown', failures[0].includes('还可尝试 4 次') && failures[4].includes('请 300 秒后再试'), failures.join(' | '));

const c3 = await getCaptcha();
const lockedWithBadCaptcha = await login(username, c3.id, 'ZZZZ');
check('lock check before captcha', lockedWithBadCaptcha.message.includes('请 300 秒后再试'), lockedWithBadCaptcha.message);
check('captcha kept when locked', redis(`EXISTS vhr:captcha:${c3.id}`) === '1');

const c4 = await getCaptcha();
const otherUser = await login('other-user', c4.id, c4.answer, 'wrong-password');
check('username isolation', otherUser.message.includes('还可尝试 4 次'), otherUser.message);
check('separate redis key', redis(`GET ${failKey('other-user')}`) === '1' && redis(`GET ${failKey(username)}`) === '5');

check('forwarded-ip policy', redis(`GET ${failKey(username)}`) === '5', `expectedIp=${expectedIp}`);

clearLoginKeys();
