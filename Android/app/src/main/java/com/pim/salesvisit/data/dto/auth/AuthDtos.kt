package com.pim.salesvisit.data.dto.auth

data class LoginRequest(val email: String, val password: String)
data class UserDto(val id: Long, val name: String, val email: String)
data class LoginResponse(val message: String, val token: String, val user: UserDto)
