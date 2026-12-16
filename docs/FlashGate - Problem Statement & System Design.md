# **FlashGate — Problem Statement & High-Level System Design**

Current Progress: 100% \| Steps 1–5 Completed

# **1\. Problem Statement**

FlashGate is an ultra-high-traffic, flash-sale event ticket booking platform engineered to withstand massive bursts of concurrent users competing for finite showtime inventory. The design eliminates double-bookings, eliminates database lock contention, and avoids stateful bottlenecks.

## **Core Challenges Addressed**

* **Flash-Sale Traffic Spikes:** Mitigating sudden thousands-to-tens-of-thousands request spikes to shield the primary relational database from connection exhaustion and CPU saturation.  
* **Stateless Horizontal Scalability:** Enforcing complete backend statelessness so application instances scale dynamically behind edge load balancers without shared memory or sticky sessions.  
* **Fair Admission & Session Recovery:** Orchestrating per-event virtual waiting rooms that guarantee FIFO ordering while transparently handling browser refreshes, transient disconnections, and window abandonment.  
* **Zero Double-Bookings Under Race Conditions:** Enforcing strict linearizability when competing users request identical seats at the identical sub-millisecond tick.  
* **Separation of Ephemeral Holds vs. Durable Bookings:** Isolating high-turnover shopping cart reservations in volatile memory while guaranteeing acid transactions for completed financial settlements.

# **2\. High-Level Architecture & Tech Stack**

| Architectural Layer | Core Technology | Primary Responsibility |
| :---- | :---- | :---- |
| **Edge & Reverse Proxy** | Nginx Load Balancer | TLS termination, IP-based leaky-bucket rate limiting, and early `Authorization` header validation. |
| **Application Layer** | Stateless Spring Boot | In-memory JWT verification, virtual queue orchestration, seat-map synchronization, and scheduled admission workers. |
| **Fast In-Memory State** | Single-Node Redis | Sorted Sets for waiting rooms and shopper TTLs, Hashes for seat availability, and Lua scripts for atomic locks. |
| **Durable Source of Truth** | PostgreSQL | Relational storage for users, venues, events, orders, and a final `UNIQUE (event_id, seat_id)` integrity backstop. |
| **Async Messaging** | RabbitMQ | Delayed hold-expiration queueing and asynchronous ticket delivery pipelines. |

# **3\. Completed Design Stages (Steps 1–5)**

## **Step 1: Edge Ingress & Stateless Authentication**

The edge ingress acts as the first line of defense to shield application workers from volumetric abuse and invalid requests.

* **Public Authentication Endpoints (`/auth/login`, `/auth/signup`):** Enforces strict IP-level rate limiting using Nginx's Leaky Bucket algorithm. Credential-stuffing bursts and brute-force traffic are immediately rejected at the network edge with HTTP `429 Too Many Requests`.  
* **Protected Business APIs (`/api/v1/*`):** Configured with higher-ceiling IP rate limits to support large offices and shared NAT/Wi-Fi environments. Nginx verifies the physical presence of the `Authorization` header, returning HTTP `401 Unauthorized` before unauthenticated traffic hits the application cluster.  
* **Stateless Token Verification:** Spring Boot services validate Account JWT digital signatures strictly in-memory using public keys. Token authenticity and claims are evaluated without session replication or per-request database reads.

## **Step 2: Virtual Waiting Room & Admission Control**

To protect internal state from unbounded concurrency, traffic is metered into a two-tier queue before granting access to live seat maps.

* **Per-Showtime Isolation:** Each screening operates as an isolated execution domain mapped via unique event keys: `queue:event:{eventId}` and `active:event:{eventId}`.  
* **Two-Room Redis Sorted Set (`ZSET`) Mechanics:**  
  * **Waiting Queue (`queue:event:{eventId}`):** Stores queued `userId` records scored by entry timestamp. Entries use `ZADD ... NX` to prevent users from resetting their position via page reloads or multiple browser tabs.  
  * **Active Shopper Room (`active:event:{eventId}`):** Tracks admitted buyers scored by their hard browsing expiration timestamp (`currentTime + 5 minutes`).  
* **Scheduled Admission & Eviction Worker (Distributed Locking):**  
  * Runs periodically within Spring Boot wrapped in a Redisson Distributed Lock (`RLock` via `tryLock(0, 5, TimeUnit.SECONDS)`) or ShedLock so exactly one stateless instance executes `ZPOPMIN` and promotes an admission batch per tick, preventing race conditions across horizontal replicas.  
  * Evaluates current active capacity (`ZCARD`) against the configured threshold.  
  * Pops the next available batch via `ZPOPMIN` and atomically promotes them into the active room with a refreshed 5-minute deadline.  
* **Polling & Reconnect Recovery (`GET /api/v1/events/{eventId}/queue/status`):**  
  * Checks `active:event:{eventId}` first: users who disconnect or refresh within their 5-minute allocation bypass the queue and recover access immediately.  
  * Checks `queue:event:{eventId}` second: returns current queue rank calculated via `ZRANK`. If missing from both structures, the user is enqueued at the tail.  
  * When a user initiates checkout, their record is evicted from `active:event:{eventId}` via `ZREM`, immediately granting entry to the next waiting customer.

## **Step 3: Live Seat Map Caching & Atomic Seat Locking**

Seat assignment combines memory-speed updates with linearizable race resolution.

* **Two-Endpoint Seat Map Read Strategy:**  
  * **Static Venue Layout (`GET /api/v1/events/{eventId}/layout`):** Fetched once per session. Returns non-volatile metadata including row structures, coordinates, and pricing tiers. Cached indefinitely in Redis (`layout:event:{eventId}`) and client browser memory.  
  * **Live Seat Statuses (`GET /api/v1/events/{eventId}/seats/status`):** Admitted shoppers poll this endpoint every \~2 seconds. The service confirms active status in `active:event:{eventId}` and invokes `HGETALL seats:event:{eventId}` directly against Redis RAM (\< 1 ms latency). Returns sanitized availability masks (`AVAILABLE`, `HELD`, `SELECTED`, `BOOKED`) without exposing user identifiers.  
* **Atomic Multi-Seat Locking (`POST /api/v1/events/{eventId}/seats/lock`):**  
  * Invokes an atomic Redis Lua script (`EVALSHA`). Because Redis executes scripts sequentially on a single thread, simultaneous seat locks are resolved without distributed deadlocks or lock-acquisition races.  
  * Enforces all-or-nothing execution: verifies that *all* requested seat keys evaluate to `AVAILABLE`. If valid, their values atomically shift to `HELD:{userId}:{holdId}` and the script writes a companion key `hold:{holdId}` with a 10-minute (600,000 ms) TTL storing `{ userId, eventId, seatIds, expiresAt }`; if contested, the script aborts with HTTP `409 Conflict`.  
  * Provides a grace buffer against payment latency: the UI displays an 8- or 9-minute countdown while Redis `hold:{holdId}` and RabbitMQ `x-message-ttl` maintain a full 10-minute (600,000 ms) TTL, creating a 60–120 second safety buffer against delayed card or UPI gateway webhook callbacks.  
* **Storage Split & Failure Safeguards:**  
  * Uncommitted holds persist exclusively in Redis RAM, insulating PostgreSQL from shopping-cart churn and expired allocations.  
  * Committed tickets write to PostgreSQL `booked_seats` upon payment confirmation, subsequently updating Redis state from `HELD:{userId}:{holdId}` to `BOOKED`.  
  * PostgreSQL applies a strict `UNIQUE (event_id, seat_id)` constraint as the absolute line of defense against duplicate allocations (`SQLState 23505`), guaranteeing automatic transaction rollback if an out-of-order webhook occurs.  
  * In the event of a Redis node crash, Spring Boot avoids a cache stampede via a per-event hydration lock (`SETNX hydrate:lock:{eventId} 1 EX 15`) and completion marker (`seats:ready:event:{eventId}`): only the winning thread queries PostgreSQL (`venue_seats LEFT JOIN booked_seats`) and pipelined-repopulates Redis, while concurrent requests immediately fail fast with HTTP `503 Service Unavailable` and `Retry-After: 2`.

## **Step 4: Checkout, Backend-Idempotent Payment & Permanent PostgreSQL Commit**

The checkout workflow translates volatile in-memory holds into durable financial and inventory settlements under strict idempotency guarantees.

* **Checkout Initiation (`POST /api/v1/bookings/checkout`):**  
  * Frontend submits the backend-generated `holdId` from Step 3 without generating client-side UUIDs.  
  * Spring Boot inspects `hold:{holdId}` and verifies that seats in `seats:event:{eventId}` match `HELD:{userId}:{holdId}`, returning HTTP `410 Gone` if expired or missing.  
  * Computes authoritative server-side pricing and inserts a `PENDING` record into `bookings` including `seat_ids JSONB` and a `UNIQUE (hold_id)` constraint, ensuring duplicate requests return the existing session and guaranteeing the webhook knows the exact seats even if Redis restarts mid-payment.  
  * Creates the remote payment order with the gateway using `"booking_" + bookingId` as the gateway-level idempotency key.  
* **Payment Webhook & Permanent Commit (`POST /api/v1/payments/webhook`):**  
  * Validates payment gateway HMAC signatures, aborting with HTTP `401 Unauthorized` on mismatch.  
  * Deduplicates retries via atomic row-level matching directly on `bookings`: Spring Boot executes `UPDATE bookings SET status = 'CONFIRMED', gateway_payment_id = ? WHERE id = ? AND status = 'PENDING'` inside the `@Transactional` boundary; duplicate webhook retries match `0` rows and immediately return HTTP `200 OK` without reprocessing.  
  * Inspects current Redis seat status: `HELD:{userId}:{holdId}` proceeds straight to commit; holds belonging to other sessions or marked `BOOKED` divert immediately to refund; `AVAILABLE` triggers an atomic Lua script attempting to re-claim.  
  * Inserts permanent records into `booked_seats` backed by `UNIQUE (event_id, seat_id)`, updates `bookings.status` to `CONFIRMED`, and atomically marks Redis seats as `BOOKED` while removing hold timers.  
* **Failure & Late-Webhook Collision Recovery:**  
  * Upon receiving `payment.failed`, transitions `bookings.status = 'FAILED'` and resets Redis seats immediately back to `AVAILABLE`.  
  * If a late `payment.succeeded` webhook arrives after hold expiry and another customer has already committed the seat, PostgreSQL rejects the insert with `SQLState 23505` (`unique_violation`). Spring Boot rolls back the seat insert, updates `bookings.status = 'REFUND_REQUIRED'` in an isolated transaction, executes an idempotent gateway refund, and marks the order `REFUNDED`.  
* **PostgreSQL Schemas for Step 4:**

```sql
CREATE TABLE bookings (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    event_id            BIGINT NOT NULL,
    hold_id             VARCHAR(64) NOT NULL UNIQUE,
    seat_ids            JSONB NOT NULL,
    total_amount_paise  BIGINT NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'INR',
    status              VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    gateway_order_id    VARCHAR(128),
    gateway_payment_id  VARCHAR(128),
    failure_reason      TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE booked_seats (
    id           BIGSERIAL PRIMARY KEY,
    booking_id   BIGINT NOT NULL REFERENCES bookings(id),
    event_id     BIGINT NOT NULL,
    seat_id      VARCHAR(32) NOT NULL,
    price_paise  BIGINT NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_event_seat UNIQUE (event_id, seat_id)
);

CREATE TABLE outbox_events (
    id              BIGSERIAL PRIMARY KEY,
    aggregate_type  VARCHAR(64) NOT NULL,
    aggregate_id    VARCHAR(64) NOT NULL,
    event_type      VARCHAR(64) NOT NULL,
    payload         JSONB NOT NULL,
    status          VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at    TIMESTAMPTZ
);
```

## **Step 5: Asynchronous Hold-Expiry Cleanup & Ticket Dispatch (RabbitMQ)**

Asynchronous message broker architecture decouples time-delayed resource recovery and post-checkout processing from the synchronous critical path.

* **Delayed Hold-Expiry Cleanup (Dead-Letter Exchange):**  
  * Upon seat lock in Step 3, Spring Boot publishes a payload containing `{ "holdId", "eventId", "userId", "seatIds" }` to a Hold-Delay Queue configured with a 10-minute TTL (`x-message-ttl: 600000`) and dead-letter routing (`dlx.hold.expired`).  
  * At the 10-minute expiration mark, messages automatically route into `hold.expiry.queue`, where a Spring Boot `@RabbitListener` consumes the event.  
  * The worker executes an atomic Redis Lua script resetting seats from `HELD:{userId}:{holdId}` back to `AVAILABLE` only if still matching that specific hold identifier (safeguarding newly acquired holds and committed `BOOKED` seats), and transitions any matching `PENDING` PostgreSQL booking record to `EXPIRED`.  
* **Asynchronous Ticket Generation & Notification Dispatch:**  
  * Enforces the Transactional Outbox pattern: upon committing a `CONFIRMED` booking transaction in Step 4, `BookingConfirmedEvent` is persisted into `outbox_events` inside the exact same `@Transactional` boundary as `bookings` and `booked_seats`. An asynchronous outbox relay worker polls pending events and dispatches them to `booking.confirmed.exchange` using RabbitMQ publisher confirms (`spring.rabbitmq.publisher-confirm-type=correlated`), ensuring a JVM crash between database commit and message publishing never loses a ticket.  
  * **Ticket & QR Worker (`ticket.generation.queue`):** Asynchronously generates an HMAC-signed QR pass containing `{bookingId, eventId, seatIds}` for tamper-proof offline venue validation and builds the downloadable PDF ticket asset.  
  * **Notification Worker (`notification.dispatch.queue`) & DLQ (`dlq.notifications`):** Dispatches email and SMS/WhatsApp confirmations with exponential-backoff retry policies, routing permanently failing notifications to a Dead-Letter Queue so third-party provider latency never compromises checkout throughput.

