package com.example.demo.service

import com.example.demo.dto.HelloDto
import com.example.demo.repository.HelloRepository
import org.springframework.stereotype.Service

@Service
class HelloService(
        private val repository: HelloRepository,
) {
    fun hello(): HelloDto = repository.findFirst()
}
