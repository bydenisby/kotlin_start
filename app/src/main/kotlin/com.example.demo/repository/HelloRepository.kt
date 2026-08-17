package com.example.demo.repository

import com.example.demo.entity.HelloEntity
import org.springframework.data.jpa.repository.JpaRepository

interface HelloRepository : JpaRepository<HelloEntity, Long> {
    fun findFirstByOrderByIdAsc(): HelloEntity
}
