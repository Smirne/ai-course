# Test Generation Task

Generate comprehensive unit tests for this Java Spring Boot based code using.

## Code to Test
```java
[[CODE]]
```

## Test Requirements
- Use JUnit 5 (`@Test`, `@BeforeEach`, `@AfterEach`)
- Test all public methods
- Include edge cases and error scenarios
- Use descriptive test names with backticks

## Test Structure

Generate tests following this pattern:
```java
package energy.sparkle.registry.service;

import energy.sparkle.registry.dao.CerRepository;
import energy.sparkle.registry.dao.jooq.tables.records.CerRecord;
import energy.sparkle.registry.domain.Cer;
import energy.sparkle.registry.dto.CerDTO;
import energy.sparkle.registry.dto.CreateCerDTO;
import energy.sparkle.registry.dto.UpdateCerDTO;
import energy.sparkle.registry.mapper.CerMapper;
import energy.sparkle.registry.pagination.Pagination;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CerServiceTest {

    @Mock
    private CerRepository cerRepository;
    @Mock
    private CerMapper mapper;
    @InjectMocks
    private CerService cerService;

    @Test
    void getAllCers_shouldReturnAllCers() {
        // Given
        CerRecord cerRecord = new CerRecord();
        cerRecord.setId(UUID.randomUUID());
        cerRecord.setName("Test Cer");

        when(cerRepository.findAll(any(Pagination.class))).thenReturn(List.of(cerRecord));
        when(mapper.mapRecordToDto(any(CerRecord.class))).thenReturn(
            new CerDTO(cerRecord.getId(), cerRecord.getName(), null, null, 1)
        );

        // When
        List<CerDTO> result = cerService.getAllCers(Pagination.unpaged());

        // Then
        assertNotNull(result);
        assertThat(result).hasSize(1);
        assertEquals(cerRecord.getId(), result.get(0).id());
        assertEquals(cerRecord.getName(), result.get(0).name());
        verify(cerRepository).findAll(any(Pagination.class));
        verify(mapper).mapRecordToDto(cerRecord);
    }

    @Test
    void getCerById_shouldReturnCerById() {
        // Given
        UUID cerId = UUID.randomUUID();
        CerRecord cerRecord = new CerRecord();
        cerRecord.setId(cerId);
        String name = "Single Cer";
        cerRecord.setName(name);

        when(cerRepository.findById(cerId)).thenReturn(Optional.of(cerRecord));
        doReturn(CerDTO.builder()
            .id(cerId)
            .name(name)
            .build()).when(mapper).mapDomainToDto(any());

        // When
        Optional<CerDTO> result = cerService.getCerById(cerId);

        // Then
        assertThat(result).isPresent();
        assertEquals(cerId, result.get().id());
        assertEquals(cerRecord.getName(), result.get().name());
        verify(cerRepository).findById(cerId);
        verify(mapper).mapDomainToDto(any());
    }
}
```


## Coverage Requirements
- Happy path (normal operation)
- Edge cases (boundaries, empty inputs)
- Error cases (exceptions, invalid inputs)
- Null handling (if applicable)
- Concurrent access (if applicable)

Generate complete, compilable test code with proper imports, return just the Java code without backticks or other formatting.
You have to strip "```java" and "```" from the generated code. 