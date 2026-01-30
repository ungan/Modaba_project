package com.ssafy.s14p11c204.server.domain.game.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.s14p11c204.server.domain.game.dao.RoomDao;
import com.ssafy.s14p11c204.server.domain.game.dto.LocationMessageDto;
import com.ssafy.s14p11c204.server.domain.game.dto.RoomRequestDto;
import com.ssafy.s14p11c204.server.domain.game.service.RoomService;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LocationControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomDao roomDao;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    private WebSocketStompClient stompClient;
    private String policeToken;
    private String thiefToken;
    private Long roomId;
    private String policeNickname = "경찰맨";
    private String thiefNickname = "도둑맨";

    @BeforeEach
    void setUp() {
        // 1. WebSocket 클라이언트 설정
        stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        
        // ObjectMapper 명시적 주입 (경고 해결 시도)
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setObjectMapper(new ObjectMapper());
        stompClient.setMessageConverter(converter);

        // 2. 테스트 데이터 생성 (지역, 유저, 방)
        roomDao.insertTestRegion(960, "광주광역시", "북구", "용봉동");
        roomService.createTestUser("police@test.com", policeNickname);
        roomService.createTestUser("thief@test.com", thiefNickname);

        // 3. 토큰 발급
        UserDetails policeDetails = userDetailsService.loadUserByUsername("police@test.com");
        UserDetails thiefDetails = userDetailsService.loadUserByUsername("thief@test.com");
        policeToken = jwtTokenProvider.createAccessToken(policeDetails);
        thiefToken = jwtTokenProvider.createAccessToken(thiefDetails);

        // 4. 방 생성 및 참가
        RoomRequestDto request = RoomRequestDto.builder()
                .title("추격전 테스트")
                .roomType("KYUNGDO")
                .maxUser(4)
                .appointmentTime(LocalDateTime.now().plusHours(1))
                .placeName("운동장")
                .targetLat(37.0)
                .targetLng(127.0)
                .regionId(960)
                .build();
        roomService.createRoom(request, policeNickname);
        roomId = request.getRoomId();
        roomService.joinRoom(roomId, thiefNickname);
    }

    @Test
    @DisplayName("위치 공유 및 검거 테스트")
    void locationAndArrestTest() throws Exception {
        // 1. 연결 및 구독 (경찰)
        StompSession policeSession = connect(policeToken);
        BlockingQueue<LocationMessageDto> policeQueue = new LinkedBlockingQueue<>();
        policeSession.subscribe("/sub/room/" + roomId + "/location", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return LocationMessageDto.class;
            }
            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                policeQueue.offer((LocationMessageDto) payload);
            }
        });

        // 2. 연결 (도둑)
        StompSession thiefSession = connect(thiefToken);

        // 3. [도둑] 위치 전송
        LocationMessageDto thiefLoc = LocationMessageDto.builder()
                .type(LocationMessageDto.MessageType.LOCATION)
                .lat(35.123456)
                .lng(126.123456)
                .build();
        thiefSession.send("/pub/room/" + roomId + "/location", thiefLoc);

        // 4. [경찰] 도둑 위치 수신 확인
        LocationMessageDto receivedLoc = policeQueue.poll(5, TimeUnit.SECONDS);
        assertThat(receivedLoc).isNotNull();
        assertThat(receivedLoc.getType()).isEqualTo(LocationMessageDto.MessageType.LOCATION_UPDATE);
        assertThat(receivedLoc.getSenderNickname()).isEqualTo(thiefNickname);
        assertThat(receivedLoc.getLat()).isEqualTo(35.123456);

        // 5. [경찰] 도둑 근처로 이동 및 위치 전송 (Redis에 저장되어야 거리 계산 가능)
        LocationMessageDto policeLoc = LocationMessageDto.builder()
                .type(LocationMessageDto.MessageType.LOCATION)
                .lat(35.123456) // 도둑과 같은 위치 (거리 0m)
                .lng(126.123456)
                .build();
        policeSession.send("/pub/room/" + roomId + "/location", policeLoc);
        policeQueue.poll(5, TimeUnit.SECONDS); // 본인 위치 업데이트 메시지는 무시

        // 6. [경찰] 검거 요청 전송
        LocationMessageDto arrestReq = LocationMessageDto.builder()
                .type(LocationMessageDto.MessageType.ARREST_REQUEST)
                .targetNickname(thiefNickname)
                .build();
        policeSession.send("/pub/room/" + roomId + "/location", arrestReq);

        // 7. [경찰] 검거 결과 수신 확인
        LocationMessageDto arrestResult = policeQueue.poll(5, TimeUnit.SECONDS);
        assertThat(arrestResult).isNotNull();
        assertThat(arrestResult.getType()).isEqualTo(LocationMessageDto.MessageType.ARREST_RESULT);
        assertThat(arrestResult.isSuccess()).isTrue();
        assertThat(arrestResult.getMessage()).contains("검거했습니다");
    }

    private StompSession connect(String token) throws Exception {
        WebSocketHttpHeaders headers = new WebSocketHttpHeaders();
        StompHeaders stompHeaders = new StompHeaders();
        stompHeaders.add("Authorization", "Bearer " + token);

        return stompClient.connectAsync(
                "ws://localhost:" + port + "/ws-stomp",
                headers,
                stompHeaders,
                new StompSessionHandlerAdapter() {}
        ).get(5, TimeUnit.SECONDS);
    }
}