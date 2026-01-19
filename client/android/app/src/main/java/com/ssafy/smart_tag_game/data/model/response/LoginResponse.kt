package com.ssafy.smart_tag_game.data.model.response

data class LoginResponse(
    val refreshToken: String,
    val accessToken: String,
    val nickname: String
)
