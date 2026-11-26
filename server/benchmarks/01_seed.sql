-- 모다바 인덱스 벤치마크용 시드 데이터
-- 규모: users 5만, regions 2천, rooms 2만, room_participants ~8만,
--       chat_logs 50만, mmr_history 20만, action_logs 10만, friendships ~10만

INSERT INTO regions (region_id, adm_code, city, district, neighborhood, center_lat, center_lng)
SELECT g, 'ADM'||g, 'City'||(g % 17), 'District'||(g % 200), 'Neigh'||g, 37.5, 127.0
FROM generate_series(1, 2000) g;

INSERT INTO users (user_id, nickname, email, password, mmr, created_at)
SELECT g, 'user'||g, 'user'||g||'@ex.com', 'pw', 800 + (g % 800),
       NOW() - ((g % 100000)||' minutes')::interval
FROM generate_series(1, 50000) g;

INSERT INTO rooms (room_id, host_id, type, status, title, max_user, appointment_time,
                   place_name, target_lat, target_lng, region_id, created_at)
SELECT g,
       1 + (g % 50000),
       (ARRAY['APPOINTMENT','KYUNGDO','FOCUS']::room_type[])[1 + (g % 3)],
       (ARRAY['WAITING','PLAYING','SCHEDULED','FINISHED']::room_status[])[1 + (g % 4)],
       'room'||g, 8,
       NOW() + ((g % 3000)||' minutes')::interval,
       'place'||g, 37.5, 127.0,
       1 + (g % 2000),
       NOW() - ((g % 100000)||' minutes')::interval
FROM generate_series(1, 20000) g;

INSERT INTO room_participants (room_id, user_id, status, role)
SELECT r, 1 + ((r * 7 + p) % 50000), 'READY', NULL
FROM generate_series(1, 20000) r, generate_series(0, 3) p
ON CONFLICT DO NOTHING;

INSERT INTO game_sessions (session_id, room_id, avg_mmr, start_time)
SELECT g, 1 + (g % 20000), 1000, NOW()
FROM generate_series(1, 5000) g;

INSERT INTO action_logs (session_id, actor_id, target_id, type, created_at)
SELECT 1 + (g % 5000), 1 + (g % 50000), 1 + ((g * 3) % 50000),
       (ARRAY['ARREST','ESCAPE']::action_type[])[1 + (g % 2)],
       NOW() - ((g % 100000)||' seconds')::interval
FROM generate_series(1, 100000) g;

INSERT INTO chat_logs (room_id, sender_id, message, type, created_at)
SELECT 1 + (g % 20000), 1 + (g % 50000), 'message body '||g, 'TALK',
       NOW() - ((g % 200000)||' seconds')::interval
FROM generate_series(1, 500000) g;

INSERT INTO mmr_history (user_id, change_value, final_mmr, reason, created_at)
SELECT 1 + (g % 50000), 25, 1000, 'WIN',
       NOW() - ((g % 200000)||' seconds')::interval
FROM generate_series(1, 200000) g;

INSERT INTO friendships (requester_id, receiver_id, status)
SELECT 1 + (g % 50000), 1 + ((g * 13 + 1) % 50000), 'ACCEPTED'
FROM generate_series(1, 100000) g
WHERE 1 + (g % 50000) <> 1 + ((g * 13 + 1) % 50000)
ON CONFLICT DO NOTHING;

ANALYZE;
