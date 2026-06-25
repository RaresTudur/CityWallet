package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.domain.Eveniment;
import com.citywallet.citywallet.dto.EvenimentCreateDto;
import com.citywallet.citywallet.dto.EvenimentResponseDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.EvenimentRepository;
import com.citywallet.citywallet.repository.TagEvenimentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EvenimentServiceTest {

    @Mock
    EvenimentRepository evenimentRepository;

    @Mock
    TagEvenimentRepository tagEvenimentRepository;

    @InjectMocks
    EvenimentService evenimentService;

    @Test
    void shouldCreateEveniment() {
        EvenimentCreateDto dto = new EvenimentCreateDto(
                "Concert", "Arena", LocalDateTime.now().plusDays(10),
                BigDecimal.valueOf(120), 500, null);
        evenimentService.create(dto);
        verify(evenimentRepository).save(any(Eveniment.class));
    }

    @Test
    void shouldThrowWhenEvenimentNotFound() {
        UUID id = UUID.randomUUID();
        when(evenimentRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> evenimentService.findById(id));
    }

    @Test
    void shouldUpdateEveniment() {
        UUID id = UUID.randomUUID();
        Eveniment existing = new Eveniment();
        existing.setId(id);
        existing.setName("Old Name");
        existing.setTagEvenimente(new ArrayList<>());
        when(evenimentRepository.findById(id)).thenReturn(Optional.of(existing));
        EvenimentCreateDto dto = new EvenimentCreateDto(
                "New Name", "New Location", LocalDateTime.now().plusDays(5),
                BigDecimal.valueOf(80), 200, null);
        EvenimentResponseDto result = evenimentService.update(id, dto);
        assertEquals("New Name", result.getName());
    }

    @Test
    void shouldDeleteEveniment() {
        UUID id = UUID.randomUUID();
        Eveniment eveniment = new Eveniment();
        eveniment.setId(id);
        when(evenimentRepository.findById(id)).thenReturn(Optional.of(eveniment));
        evenimentService.delete(id);
        verify(evenimentRepository).delete(eveniment);
    }
}
