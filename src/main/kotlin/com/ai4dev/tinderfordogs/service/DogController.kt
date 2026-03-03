package com.ai4dev.tinderfordogs.service

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

class DogController {

    private val jdbcTemplate: Any

    @GetMapping("/dogs/search")
    fun searchDogs(@RequestParam query: String): List<Dog> {
        return jdbcTemplate.query(
            "SELECT * FROM dogs WHERE name LIKE '%$query%'",
            DogRowMapper()
        )
    }
}