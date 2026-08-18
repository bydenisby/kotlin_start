package com.example.demo.repository

import org.springframework.stereotype.Repository

@Repository
class HelloRepository {
    fun message(): String = "Hello, World!"
}
