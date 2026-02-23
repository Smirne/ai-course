package com.ai4dev.tinderfordogs.service

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DogMatcherServiceTest {

    private lateinit var dogMatcherService: DogMatcherService

    @BeforeEach
    fun setup() {
        dogMatcherService = DogMatcherService()
    }

    @Test
    fun `should return 1 when dogs are identical`() {
        // Given
        val dog1 = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male", preferences = setOf("Balls", "Swimming"))
        val dog2 = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male", preferences = setOf("Balls", "Swimming"))

        // When
        val result = dogMatcherService.calculateCompatibility(dog1, dog2)

        // Then
        assertEquals(1.0, result)
    }

    @Test
    fun `should return correct compatibility score based on differences`() {
        // Given
        val dog1 = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male", preferences = setOf("Balls"))
        val dog2 = Dog(id = 2, name = "Buddy", breed = "Labrador", age = 3, gender = "Male", preferences = setOf("Swimming"))

        // When
        val result = dogMatcherService.calculateCompatibility(dog1, dog2)

        // Then
        assertEquals(0.65, result)
    }

    @Test
    fun `should return lower compatibility score for different breeds and no common preferences`() {
        // Given
        val dog1 = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male", preferences = setOf("Balls"))
        val dog2 = Dog(id = 2, name = "Buddy", breed = "Beagle", age = 5, gender = "Male", preferences = setOf("Swimming"))

        // When
        val result = dogMatcherService.calculateCompatibility(dog1, dog2)

        // Then
        assertEquals(0.45, result)
    }

    @Test
    fun `should return null when no candidates are available`() {
        // Given
        val dog = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male")
        val candidates = emptyList<Dog>()

        // When
        val result = dogMatcherService.findBestMatch(dog, candidates)

        // Then
        assertNull(result)
    }

    @Test
    fun `should find best match among multiple candidates`() {
        // Given
        val dog = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male")
        val candidates = listOf(
            Dog(id = 2, name = "Buddy", breed = "Labrador", age = 3, gender = "Male"),
            Dog(id = 3, name = "Lucy", breed = "Beagle", age = 5, gender = "Female")
        )

        // When
        val result = dogMatcherService.findBestMatch(dog, candidates)

        // Then
        assertEquals(candidates[0], result)
    }

    @Test
    fun `should ignore the same dog in candidates when finding best match`() {
        // Given
        val dog = Dog(id = 1, name = "Rex", breed = "Labrador", age = 5, gender = "Male")
        val candidates = listOf(
            dog,
            Dog(id = 2, name = "Buddy", breed = "Labrador", age = 3, gender = "Male")
        )

        // When
        val result = dogMatcherService.findBestMatch(dog, candidates)

        // Then
        assertEquals(candidates[1], result)
    }
}
