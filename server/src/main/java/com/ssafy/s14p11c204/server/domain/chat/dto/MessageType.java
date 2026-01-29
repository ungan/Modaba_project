package com.ssafy.s14p11c204.server.domain.chat.dto;

public enum MessageType {
    TALK,       // 일반 대화
    ENTER,      // 입장
    QUIT,       // 퇴장
    CAPTURE,    // 체포 (게임)
    UNLEASH,    // 탈옥 (게임)
    GAME_END,   // 게임 종료
    EVENT,      // 기타 이벤트
    OFFER,      // WebRTC Offer
    ANSWER,     // WebRTC Answer
    CANDIDATE   // WebRTC ICE Candidate
}