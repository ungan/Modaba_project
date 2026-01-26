import json
import psycopg2
import psycopg2.extras

# 1. DB 연결 설정 (본인 환경에 맞게 수정)
DB_CONFIG = {
    'host': 'localhost',
    'dbname': 'postgres',
    'user': 'postgres',
    'password': 'ssafy#204', 
    'port': 5432
}

def get_db_connection():
    return psycopg2.connect(**DB_CONFIG)

def parse_and_insert():
    print("1. GeoJSON 파일 로딩 중... (시간이 조금 걸릴 수 있습니다)")
    
    try:
        # encoding='utf-8'은 필수입니다.
        with open('regions.geojson', 'r', encoding='utf-8') as f:
            data = json.load(f)
    except FileNotFoundError:
        print("오류: 'regions.geojson' 파일을 찾을 수 없습니다. 파일명과 위치를 확인해주세요.")
        return

    regions_to_insert = []
    
    print("2. 데이터 파싱 중...")
    
    # GeoJSON 구조: { "features": [ { "properties": { "adm_nm": "..." }, ... }, ... ] }
    # vuski/admdongkor 데이터 기준 'adm_nm'에 전체 주소가 들어있습니다.
    
    features = data.get('features', [])
    
    for feature in features:
        props = feature.get('properties', {})
        full_name = props.get('adm_nm') # 예: "서울특별시 종로구 청운동"
        
        if not full_name:
            continue

        parts = full_name.split()
        
        city = ""
        district = ""
        neighborhood = ""

        # 주소 분해 로직 (이전과 동일)
        if len(parts) == 3:
            city = parts[0]
            district = parts[1]
            neighborhood = parts[2]
        elif len(parts) == 2:
            # 세종특별자치시 반곡동
            city = parts[0]
            district = "" 
            neighborhood = parts[1]
        elif len(parts) >= 4:
            # 경기도 성남시 분당구 정자동 -> district에 '성남시 분당구'
            city = parts[0]
            district = f"{parts[1]} {parts[2]}"
            neighborhood = parts[3]
        else:
            continue

        regions_to_insert.append((city, district, neighborhood))

    print(f"3. DB 삽입 시작 (총 {len(regions_to_insert)} 건)...")
    
    conn = get_db_connection()
    cur = conn.cursor()

    try:
        # 기존 데이터가 있다면 삭제하고 다시 넣기 (선택사항, 필요 없으면 주석 처리)
        # cur.execute("TRUNCATE TABLE Regions RESTART IDENTITY CASCADE;") 
        
        insert_query = """
            INSERT INTO Regions (city, district, neighborhood)
            VALUES (%s, %s, %s)
        """
        
        psycopg2.extras.execute_batch(cur, insert_query, regions_to_insert)
        conn.commit()
        print("성공! 모든 지역 데이터가 DB에 저장되었습니다.")
        
    except Exception as e:
        conn.rollback()
        print(f"DB 에러 발생: {e}")
        
    finally:
        cur.close()
        conn.close()

if __name__ == "__main__":
    parse_and_insert()