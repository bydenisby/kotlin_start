package com.example.demo.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "hello")
data class HelloEntity(
    @Id val id: Long,
    val message: String,
)
