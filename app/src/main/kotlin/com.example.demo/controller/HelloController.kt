package com.example.demo.controller

import com.example.demo.entity.HelloEntity
import com.example.demo.service.HelloService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/hello")
class HelloController(
    private val service: HelloService,
) {
    @GetMapping fun hello(): HelloEntity = service.hello()
}
