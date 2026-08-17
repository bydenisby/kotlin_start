package com.example.demo.repository

import com.example.demo.dto.HelloDto
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class HelloRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    fun findFirst(): HelloDto =
        jdbcTemplate.queryForObject(
            "SELECT id, message FROM hello LIMIT 1",
            { rs, _ -> HelloDto(rs.getLong("id"), rs.getString("message")) },
        )
            ?: throw RuntimeException("No hello found")
}
