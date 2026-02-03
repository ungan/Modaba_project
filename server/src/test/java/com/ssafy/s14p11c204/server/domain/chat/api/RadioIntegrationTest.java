package com.ssafy.s14p11c204.server.domain.chat.api;

import com.ssafy.s14p11c204.server.domain.chat.dto.VoiceMessageDto;
import com.ssafy.s14p11c204.server.global.util.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static com.ssafy.s14p11c204.server.domain.user.DefaultUsers.FRANK;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import static org.mockito.BDDMockito.given;


// @Transactional을 사용하지 않습니다.
// 이유: 통합 테스트(RANDOM_PORT) 환경에서 별도의 스레드(WebSocket/STOMP 서버)가 DB에 접근합니다.
// @Transactional을 사용하면 테스트 메서드의 트랜잭션이 커밋되지 않아, 서버 스레드에서 데이터를 볼 수 없습니다 (Isolation 문제).
// 따라서 데이터를 수동으로 생성하고 @AfterEach에서 수동으로 정리(tearDown)해야 합니다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(com.ssafy.s14p11c204.server.global.config.TestcontainersConfiguration.class)
class RadioIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private WebSocketStompClient stompClient;
    private String URL;
    private final Long roomId = 1L;

    @BeforeEach
    void setUp() {
        this.stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        this.stompClient.setMessageConverter(new JacksonJsonMessageConverter());
        this.URL = String.format("ws://localhost:%d/ws-stomp", port);

        given(userDetailsService.loadUserByUsername(FRANK.getUsername())).willReturn(FRANK);

        // 중앙 초기화(TestcontainersConfiguration)가 되었으므로 데이터만 삽입
        jdbcTemplate.execute("DELETE FROM room_participants");
        jdbcTemplate.execute("DELETE FROM rooms");
        
        // Ensure user exists (Frank, ID 6)
        jdbcTemplate.execute("INSERT INTO users (user_id, email, nickname, password, role) " +
                "VALUES (6, 'frank@ssafy.com', 'Frank', 'pass1234', 'USER') " +
                "ON CONFLICT (user_id) DO NOTHING");

        jdbcTemplate.execute("INSERT INTO rooms (room_id, host_id, type, title, status) " +
                "VALUES (1, 6, 'KYUNGDO'::room_type, 'Radio Test', 'PLAYING'::room_status)");
        jdbcTemplate.execute("INSERT INTO room_participants (room_id, user_id, role) " +
                "VALUES (1, 6, 'POLICE'::player_role)");
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM room_participants WHERE room_id = 1");
        jdbcTemplate.execute("DELETE FROM rooms WHERE room_id = 1");
        jdbcTemplate.execute("DELETE FROM users WHERE user_id = 6");
    }

    @Test
    @DisplayName("P2S 무전기: 음성 데이터를 보내면 팀 채널로 중계되어야 한다")
    void voiceMessage_IsRelayedToTeamChannel() throws Exception {
        // Given
        byte[] mockAudioData = new byte[]{1, 2, 3, 4, 5};
        VoiceMessageDto sendDto = VoiceMessageDto.builder()
                .roomId(roomId)
                .audioData(mockAudioData)
                .build();

        String token = jwtTokenProvider.createAccessToken(FRANK);
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + token);

        // When
        TestVoiceHandler handler = new TestVoiceHandler();
        System.out.println("Connecting to WebSocket: " + URL);
        StompSession session = stompClient.connectAsync(URL, (WebSocketHttpHeaders) null, connectHeaders, new StompSessionHandlerAdapter() {
            @Override
            public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
                System.err.println("STOMP Exception: " + exception.getMessage());
            }
        }).get(5, TimeUnit.SECONDS);
        
        System.out.println("Subscribing to /sub/voice/team/1/POLICE");
        session.subscribe("/sub/voice/team/1/POLICE", handler);
        
        System.out.println("Sending voice message to /pub/radio/voice");
        session.send("/pub/radio/voice", sendDto);

        // Then
        VoiceMessageDto received = handler.pollMessage(10, TimeUnit.SECONDS);
        if (received != null) {
            System.out.println("Received voice message back! Sender: " + received.getSenderId());
        } else {
            System.err.println("Timed out waiting for voice message loopback");
        }
        
        assertNotNull(received, "무전 데이터를 수신해야 합니다.");
        assertArrayEquals(mockAudioData, received.getAudioData());
        assertEquals("POLICE", received.getTeam());
        assertEquals(FRANK.id(), received.getSenderId());
    }

    @Test
    @DisplayName("P2S 무전기: 루프백 플래그를 설정하면 전용 루프백 채널로 수신되어야 한다")
    void voiceMessage_LoopbackWorks() throws Exception {
        // Given
        byte[] mockAudioData = new byte[]{9, 8, 7, 6};
        VoiceMessageDto sendDto = VoiceMessageDto.builder()
                .roomId(roomId)
                .audioData(mockAudioData)
                .loopback(true)
                .build();

        String token = jwtTokenProvider.createAccessToken(FRANK);
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + token);

        // When
        TestVoiceHandler handler = new TestVoiceHandler();
        StompSession session = stompClient.connectAsync(URL, (WebSocketHttpHeaders) null, connectHeaders, new StompSessionHandlerAdapter() {}).get(5, TimeUnit.SECONDS);

        String loopbackDest = "/sub/voice/loopback/" + FRANK.id();
        session.subscribe(loopbackDest, handler);
        session.send("/pub/radio/voice", sendDto);

        // Then
        VoiceMessageDto received = handler.pollMessage(5, TimeUnit.SECONDS);

        assertNotNull(received, "루프백 데이터를 수신해야 합니다.");
        assertArrayEquals(mockAudioData, received.getAudioData());
        assertEquals("LOOPBACK", received.getTeam());
        assertTrue(received.isLoopback());
    }

    private static class TestVoiceHandler extends StompSessionHandlerAdapter {
        private final BlockingQueue<VoiceMessageDto> queue = new LinkedBlockingQueue<>();

        @Override
        public java.lang.reflect.Type getPayloadType(StompHeaders headers) {
            return VoiceMessageDto.class;
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            queue.add((VoiceMessageDto) payload);
        }

        public VoiceMessageDto pollMessage(long timeout, TimeUnit unit) throws InterruptedException {
            return queue.poll(timeout, unit);
        }
    }
}