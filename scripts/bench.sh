#!/usr/bin/env bash
set -euo pipefail

# Simple k6 benchmark hitting the GraphQL submitTask endpoint
# Requires gateway running on localhost:8080

if ! command -v k6 >/dev/null 2>&1; then
  echo "k6 is required. Install from https://k6.io/docs/get-started/installation/" >&2
  exit 1
fi

TMP_SCRIPT=$(mktemp)
cat > "$TMP_SCRIPT" <<'K6'
import http from 'k6/http';
import { check, sleep } from 'k6';

export let options = {
  vus: __ENV.VUS ? parseInt(__ENV.VUS) : 50,
  duration: __ENV.DURATION || '30s',
  thresholds: {
    http_req_duration: ['p(95)<2000'], // end-to-end baseline
  },
};

const token = __ENV.TOKEN || 'dev-token';

export default function () {
  const url = 'http://localhost:8080/graphql';
  const payload = JSON.stringify({
    query: 'mutation($input: SubmitTaskInput!){ submitTask(input:$input){ id correlationId status } }',
    variables: { input: { idempotencyKey: `${__ITER}${Math.random()}`, taskType: 'classifier', payload: '{}' } }
  });
  const params = {
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` }
  };
  const res = http.post(url, payload, params);
  check(res, {
    'status is 200': (r) => r.status === 200,
  });
  sleep(0.1);
}
K6

VUS=${VUS:-50} DURATION=${DURATION:-30s} TOKEN=${TOKEN:-dev} k6 run "$TMP_SCRIPT"


