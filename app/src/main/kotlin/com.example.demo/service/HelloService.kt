package com.example.demo.service

import com.example.demo.entity.HelloEntity
import com.example.demo.repository.HelloRepository
import org.springframework.stereotype.Service

@Service
class HelloService(
    private val repository: HelloRepository,
) {
    fun hello(): HelloEntity = repository.findFirstByOrderByIdAsc()
}
