# 프로젝트 이후 개선: MMR 방 검색 쿼리와 조회 인덱스 (김회인)

> 이 브랜치(`fix/query-perf-kimhoein`)의 변경은 **프로젝트가 끝난 뒤 개인적으로 한 작업**입니다.
> 팀 최종본은 `develop`이고, 이 브랜치는 그 위에 본인이 작성한 쿼리의 개선만 올렸습니다.

## 1. MMR 방 검색: 상관 서브쿼리 → 방별 집계 한 번

**문제**
`RoomMapper.findRoomsByMmr`(MMR 범위로 대기 방을 찾는 쿼리)가 대기 방마다 평균 MMR과 인원 수를 상관 서브쿼리로 다시 계산했습니다.
PostgreSQL은 `(서브쿼리) BETWEEN a AND b`를 `>=`와 `<=` 두 조건으로 펼쳐 **같은 서브쿼리를 두 번** 실행합니다.

| 서브쿼리 | 실행 횟수 |
|---|---|
| 평균 MMR `>=` 비교 (대기 방 전부) | 5,000회 |
| 평균 MMR `<=` 비교 (`>=` 통과한 방) | 4,372회 |
| 인원 수 COUNT (결과 행마다) | 1,258회 |
| **합계** | **10,630회 → 0회** (HashAggregate 한 번) |

**해결**
방별 평균 MMR과 인원 수를 `GROUP BY` 한 번으로 계산해 조인합니다. 참가자가 없는 방은 전후 모두 결과에서 빠지므로 결과가 같습니다.

| | 개선 전 | 개선 후 |
|---|---|---|
| 실행 시간 (5회 중앙값) | 243.8ms | **50.9ms** (약 4.8배, 79% 감소) |
| 결과 행 | 1,258 | 1,258 |

## 2. 조회 인덱스 2개

팀 최종 스키마에 이미 있는 인덱스(`room_participants(user_id)`, `rooms(status)` 등, 팀원 작성)는 그대로 두고, **그 스키마에도 없던 본인 쿼리의 조회 경로**만 추가했습니다.

| 쿼리 (본인 작성) | 추가 인덱스 | 개선 전 | 개선 후 |
|---|---|---|---|
| 채팅 이력 `findMessagesByRoomId` | `chat_logs (room_id, log_id DESC)` | 13.55ms (Seq Scan) | 0.044ms (Index Scan) |
| MMR 이력 `findMmrHistoryByUserId` | `mmr_history (user_id, created_at DESC)` | 7.96ms (Seq Scan) | 0.016ms (Index Scan) |

인덱스 적용 후 값은 0.01ms대라 배수는 타이머 오차에 흔들립니다. 절댓값과 실행 계획 변화로 보는 것이 정확합니다.

## 3. 측정 방법

- 일회용 `postgres:16` 컨테이너, 시드 users 5만 · rooms 2만 · room_participants 8만 · chat_logs 50만 · mmr_history 20만
- **기준선은 팀 최종 스키마의 인덱스 7개를 깐 상태**입니다(GIST 공간 인덱스 제외). 여기에 본인 인덱스 2개를 더한 상태와 비교했습니다
- 쿼리마다 `EXPLAIN (ANALYZE, BUFFERS)` 워밍업 1회 후 5회, Execution Time 중앙값
- 측정용 스키마(`server/benchmarks/bench_schema.sql`)는 시드에 맞춘 이전 스키마 파일입니다. 측정한 쿼리가 쓰는 테이블·컬럼은 최종 스키마와 같습니다
- 원자료: `server/benchmarks/results/` (실행 계획 원본 `rebench_raw.txt`)

**재현** (Docker 필요)
```
python server/benchmarks/rebench.py server/benchmarks/bench_schema.sql server/benchmarks/01_seed.sql \
  server/benchmarks/mapper_before.xml server/benchmarks/mapper_after.xml <출력 폴더>
```
