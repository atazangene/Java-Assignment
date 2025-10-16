-- tasks and related tables baseline
create table if not exists tasks (
  id uuid primary key,
  idempotency_key text not null unique,
  tenant_id text not null,
  type text not null,
  status text not null,
  correlation_id text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists task_results (
  task_id uuid not null references tasks(id) on delete cascade,
  part text not null,
  payload jsonb,
  done boolean not null default false,
  error text,
  created_at timestamptz not null default now()
);

create table if not exists task_outbox (
  id bigserial primary key,
  aggregate_id uuid not null,
  type text not null,
  payload jsonb not null,
  status text not null default 'PENDING',
  created_at timestamptz not null default now()
);

create table if not exists saga_state (
  task_id uuid primary key,
  state text not null,
  retries int not null default 0,
  next_wakeup_at timestamptz,
  updated_at timestamptz not null default now()
);

create table if not exists audit_log (
  id bigserial primary key,
  subject text not null,
  action text not null,
  resource text not null,
  decision text not null,
  reason text,
  correlation_id text not null,
  prev_hash text,
  hash text not null,
  created_at timestamptz not null default now()
);

create table if not exists dedupe (
  event_id text not null,
  handler text not null,
  processed_at timestamptz not null default now(),
  primary key(event_id, handler)
);


