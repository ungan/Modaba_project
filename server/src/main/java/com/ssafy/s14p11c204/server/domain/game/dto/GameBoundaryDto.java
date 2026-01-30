package com.ssafy.s14p11c204.server.domain.game.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameBoundaryDto {
    private Long roomId;
    
    // GeoJSON Polygon coordinates: [[[lng, lat], [lng, lat], ...]]
    // 여기서는 단순화를 위해 List<List<Double>>로 받음 (점들의 리스트)
    // 예: [[126.9, 35.1], [127.0, 35.1], ...]
    private List<List<Double>> coordinates;
}