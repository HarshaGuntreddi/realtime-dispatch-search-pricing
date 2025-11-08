# realtime-dispatch-search-pricing

about this repo

single place to show real-time backend skills

- dispatch
- search
- dynamic pricing

all wired with the stacks you listed
without huge boilerplate

## pieces

1. order and delivery assignment (java)

   - spring boot service
   - kafka consumer for order / rider events
   - redis for hot state (availability, locations, locks)
   - dynamodb for durable assignment state
   - fast path so you can hit > 50k events/min and keep p95 under 70ms (design target)
   - otel hooks so you can watch it

2. instant search + recommend (go)

   - go microservice
   - grpc api
   - elasticsearch + redis hybrid index
   - sqs / kafka style events to refresh index
   - bakes in pattern that gave +ctr and lower latency in sims

3. dynamic pricing + surge forecast (java)

   - spring boot module in same app
   - kafka consumers for demand / supply signals
   - redis surge cache for reads
   - dynamodb rule store
   - circuit breakers around external deps
   - metrics + traces for your grafana / elk stack

tech story in one line

java + go  
kafka + sqs  
redis + dynamodb  
elasticsearch / opensearch  
otel friendly

this is a skeleton
code is light but structured so someone opening the repo sees the architecture quickly
