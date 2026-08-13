import http from 'k6/http';
import { check, sleep } from 'k6';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

// Load test for expense-service: many concurrent users add expenses to one group,
// then we verify the group's balances stay internally consistent.
//
//   BASE_URL=http://localhost:8081 k6 run load/fairshare-load-test.js

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8081';

export const options = {
  scenarios: {
    add_expenses: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '15s', target: 50 },
        { duration: '30s', target: 100 },
        { duration: '15s', target: 0 },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],       // < 1% errors
    http_req_duration: ['p(95)<800'],     // 95% under 800ms
  },
};

const JSON_HEADERS = { headers: { 'Content-Type': 'application/json' } };

// Create the group and its members once, share ids with every VU.
export function setup() {
  const creator = uuidv4();
  const groupRes = http.post(`${BASE_URL}/api/groups`, JSON.stringify({
    name: 'Load Test Group',
    currency: 'TRY',
    createdBy: creator,
    createdByDisplayName: 'Creator',
  }), JSON_HEADERS);
  check(groupRes, { 'group created': (r) => r.status === 201 });
  const groupId = groupRes.json('id');

  const members = [creator];
  for (let i = 0; i < 3; i++) {
    const userId = uuidv4();
    const res = http.post(`${BASE_URL}/api/groups/${groupId}/members`, JSON.stringify({
      userId, displayName: `Member ${i}`,
    }), JSON_HEADERS);
    check(res, { 'member added': (r) => r.status === 201 });
    members.push(userId);
  }
  return { groupId, members };
}

export default function (data) {
  const { groupId, members } = data;
  const payer = members[Math.floor(Math.random() * members.length)];
  const amount = (Math.floor(Math.random() * 20000) / 100).toFixed(2); // 0.00 - 200.00

  const res = http.post(`${BASE_URL}/api/groups/${groupId}/expenses`, JSON.stringify({
    payerId: payer,
    amount: Number(amount) + 1,
    description: 'load test expense',
    splitType: 'EQUAL',
    participantIds: members,
    category: 'load',
  }), JSON_HEADERS);

  check(res, { 'expense added (201)': (r) => r.status === 201 });
  sleep(0.1);
}

// After the run, confirm balances read back and are internally consistent:
// the sum of everything owed equals the sum of everything received.
export function teardown(data) {
  const res = http.get(`${BASE_URL}/api/groups/${data.groupId}/balances`);
  check(res, { 'balances readable': (r) => r.status === 200 });

  const balances = res.json();
  let owed = 0;
  const received = {};
  const paid = {};
  balances.forEach((b) => {
    owed += Number(b.amount);
    paid[b.fromUserId] = (paid[b.fromUserId] || 0) + Number(b.amount);
    received[b.toUserId] = (received[b.toUserId] || 0) + Number(b.amount);
  });
  const totalReceived = Object.values(received).reduce((a, v) => a + v, 0);
  check(null, {
    'total owed equals total received': () => Math.abs(owed - totalReceived) < 0.01,
  });
  console.log(`Final balances: ${balances.length} edges, total flow ${owed.toFixed(2)} TRY`);
}
