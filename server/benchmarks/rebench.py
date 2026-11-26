"""모다바 쿼리 재측정: 일회용 postgres:16 + 측정용 스키마(bench_schema.sql) + 시드(01_seed.sql).
두 상태를 잰다: 팀 최종 스키마의 인덱스 7개(develop_final), 여기에 본인 인덱스 2개를 더한 상태(develop_plus_mine).
쿼리마다 워밍업 1회 후 EXPLAIN ANALYZE 5회, Execution Time 중앙값.

usage: python server/benchmarks/rebench.py <schema_head.sql> <01_seed.sql> <mapper_before.xml> <mapper_after.xml> <out_dir>
"""
import os, re, statistics, subprocess, sys, time, json

sys.stdout.reconfigure(encoding="utf-8")
schema, seed, m_before, m_after, out_dir = sys.argv[1:6]
NAME = "modaba-rebench-dev"
WARMUP, RUNS = 1, 5
MIN_MMR, MAX_MMR = 900, 1100


def sh(args, inp=None, check=True):
    r = subprocess.run(args, input=inp, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if check and r.returncode != 0:
        raise SystemExit(f"FAILED {args}: {r.stderr[:800]}")
    return r.stdout


def psql(sql):
    return sh(["docker", "exec", "-i", NAME, "psql", "-U", "postgres", "-v", "ON_ERROR_STOP=1", "-q", "-X"], inp=sql)


def mapper_sql(path):
    xml = open(path, encoding="utf-8").read()
    body = re.search(r"<select[^>]*>(.*?)</select>", xml, re.S).group(1)
    return body.replace("#{minMmr}", str(MIN_MMR)).replace("#{maxMmr}", str(MAX_MMR)).strip()


sh(["docker", "rm", "-f", NAME], check=False)
sh(["docker", "run", "-d", "--name", NAME, "-e", "POSTGRES_PASSWORD=pw", "postgres:16"])
for _ in range(60):
    if subprocess.run(["docker", "exec", NAME, "pg_isready", "-U", "postgres"], capture_output=True).returncode == 0:
        break
    time.sleep(1)
time.sleep(2)
pg_version = psql("SELECT version();").strip()

psql(open(schema, encoding="utf-8").read())
t0 = time.time()
psql(open(seed, encoding="utf-8").read())
seed_sec = time.time() - t0
counts = psql("""SELECT 'users',count(*) FROM users UNION ALL SELECT 'rooms',count(*) FROM rooms
 UNION ALL SELECT 'room_participants',count(*) FROM room_participants UNION ALL SELECT 'chat_logs',count(*) FROM chat_logs
 UNION ALL SELECT 'mmr_history',count(*) FROM mmr_history UNION ALL SELECT 'action_logs',count(*) FROM action_logs
 UNION ALL SELECT 'friendships',count(*) FROM friendships;""")

# Q2: 기존 측정의 user 777은 참여 방이 0개였다. 참여 방이 있는 사용자로 바꾼다.
q2_user = int(psql("SELECT user_id FROM room_participants GROUP BY user_id ORDER BY count(*) DESC, user_id LIMIT 1;").split("\n")[2].strip())
q2_rows = int(psql(f"SELECT count(*) FROM room_participants WHERE user_id={q2_user};").split("\n")[2].strip())

QUERIES = {
    "Q1 채팅 이력 (room 12345)": """SELECT c.log_id, c.room_id, c.sender_id, u.nickname, c.message, c.type, c.created_at
        FROM chat_logs c LEFT JOIN users u ON c.sender_id = u.user_id
        WHERE c.room_id = 12345 ORDER BY c.log_id DESC LIMIT 20""",
    f"Q2 유저 참여 방 (user {q2_user})": f"SELECT room_id FROM room_participants WHERE user_id = {q2_user}",
    "Q2' 유저 참여 방 (user 777, 기존 측정과 동일)": "SELECT room_id FROM room_participants WHERE user_id = 777",
    "Q3 MMR 이력 (user 777)": "SELECT * FROM mmr_history WHERE user_id = 777 ORDER BY created_at DESC LIMIT 20",
    "Q4 곧 시작할 방": """SELECT room_id, title FROM rooms
        WHERE appointment_time BETWEEN NOW() AND NOW() + interval '60 minutes' AND status = 'WAITING'""",
    "Q5 액션 로그 (session 321)": "SELECT * FROM action_logs WHERE session_id = 321 ORDER BY created_at DESC LIMIT 50",
    "Q6 친구 요청 (receiver 777, PENDING)": "SELECT * FROM friendships WHERE receiver_id = 777 AND status = 'PENDING'",
    "M  방 검색 BEFORE (HEAD 매퍼, 상관 서브쿼리)": mapper_sql(m_before),
    "M  방 검색 AFTER (로컬 매퍼, GROUP BY 집계)": mapper_sql(m_after),
}


def measure(label, sql):
    script = []
    for i in range(WARMUP + RUNS):
        script.append(f"\\echo @@RUN {i}\nEXPLAIN (ANALYZE, BUFFERS) {sql};")
    out = psql("\n".join(script))
    chunks = out.split("@@RUN ")[1:]
    times, plan_first = [], None
    for i, ch in enumerate(chunks):
        t = float(re.search(r"Execution Time: ([\d.]+) ms", ch).group(1))
        if i >= WARMUP:
            times.append(t)
        if i == WARMUP:
            plan_first = ch
    rows = re.search(r"actual time=[\d.]+\.\.[\d.]+ rows=(\d+)", plan_first).group(1)
    nodes = sorted(set(re.findall(r"(Seq Scan|Index Only Scan|Index Scan|Bitmap Heap Scan|HashAggregate|SubPlan \d+)", plan_first)))
    loops = re.findall(r"SubPlan \d+.*?\n.*?loops=(\d+)", plan_first, re.S)
    return {"label": label, "median": statistics.median(times), "min": min(times), "max": max(times),
            "runs": times, "rows": int(rows), "nodes": nodes, "subplan_loops": loops, "plan": plan_first}


results = {}
DEVELOP_IDX = """CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_nickname ON users(nickname);
CREATE INDEX idx_friendships_receiver ON friendships(receiver_id);
CREATE INDEX idx_rooms_status ON rooms(status);
CREATE INDEX idx_rooms_type ON rooms(type);
CREATE INDEX idx_room_participants_user ON room_participants(user_id);
CREATE INDEX idx_regions_city_district ON regions(city, district);
ANALYZE;"""
MINE_IDX = """CREATE INDEX idx_chat_logs_room_log ON chat_logs (room_id, log_id DESC);
CREATE INDEX idx_mmr_history_user_created ON mmr_history (user_id, created_at DESC);
ANALYZE;"""
for state in ("develop_final", "develop_plus_mine"):
    psql(DEVELOP_IDX if state == "develop_final" else MINE_IDX)
    results[state] = [measure(k, v) for k, v in QUERIES.items()]

os.makedirs(out_dir, exist_ok=True)
with open(os.path.join(out_dir, "rebench_raw.txt"), "w", encoding="utf-8") as f:
    f.write(f"{pg_version}\nseed {seed_sec:.1f}s\n{counts}\nQ2 user {q2_user} rows {q2_rows}\n")
    for state, rs in results.items():
        for r in rs:
            f.write(f"\n########## [{state}] {r['label']}  runs={r['runs']}\n{r['plan']}\n")
with open(os.path.join(out_dir, "rebench_summary.json"), "w", encoding="utf-8") as f:
    json.dump({s: [{k: v for k, v in r.items() if k != "plan"} for r in rs] for s, rs in results.items()},
              f, ensure_ascii=False, indent=1)

print(pg_version.split(",")[0])
print(counts)
print(f"Q2 user = {q2_user} (참여 방 {q2_rows}개)")
for state, rs in results.items():
    print(f"\n=== {state} (워밍업 {WARMUP}회 후 {RUNS}회, ms) ===")
    for r in rs:
        print(f"{r['label']:<46} median {r['median']:>8.3f}  min {r['min']:>8.3f}  max {r['max']:>8.3f}  rows {r['rows']:>5}  {','.join(r['nodes'])} {('loops ' + '/'.join(r['subplan_loops'])) if r['subplan_loops'] else ''}")
sh(["docker", "rm", "-f", NAME], check=False)
