import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8888';

const payload = 'user_id=1&listing_type=rent&price=5000';
const params = {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
};

export const options = {
  stages: [
    { duration: '10s', target: 100 },
    { duration: '60s', target: 100 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<1000'],
    http_req_failed: ['rate<0.01'],
  },
};

export default function () {
  const res = http.post(`${BASE_URL}/api/listings`, payload, params);
  check(res, {
    'status is 201': (r) => r.status === 201,
  });
  sleep(1);
}
