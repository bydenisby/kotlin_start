package com.example.demo.repository.tests

import com.example.demo.repository.HelloRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class HelloRepositoryTest(
    @Autowired private val repository: HelloRepository,
) {
    @Test
    fun `should find hello`() {
        val result = repository.findById(1L)

        assertEquals("Hello Spring", result.get().message)
    }
}
