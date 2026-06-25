package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.TagEvenimentService;
import com.citywallet.citywallet.domain.TagEveniment;
import com.citywallet.citywallet.dto.TagEvenimentDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.TagEvenimentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TagEvenimentServiceTest {

    @Mock
    TagEvenimentRepository tagEvenimentRepository;

    @InjectMocks
    TagEvenimentService tagEvenimentService;

    private TagEveniment makeTag(String name) {
        TagEveniment t = new TagEveniment();
        t.setId(UUID.randomUUID());
        t.setName(name);
        return t;
    }

    @Test
    void shouldReturnAllTags() {
        when(tagEvenimentRepository.findAll()).thenReturn(List.of(makeTag("Concert"), makeTag("Film")));

        List<TagEvenimentDto> result = tagEvenimentService.findAll();

        assertEquals(2, result.size());
        assertEquals("Concert", result.get(0).getName());
        assertEquals("Film", result.get(1).getName());
    }

    @Test
    void shouldReturnEmptyListWhenNoTags() {
        when(tagEvenimentRepository.findAll()).thenReturn(List.of());

        assertTrue(tagEvenimentService.findAll().isEmpty());
    }

    @Test
    void shouldFindTagById() {
        TagEveniment tag = makeTag("Festival");
        when(tagEvenimentRepository.findById(tag.getId())).thenReturn(Optional.of(tag));

        TagEvenimentDto result = tagEvenimentService.findById(tag.getId());

        assertEquals("Festival", result.getName());
        assertEquals(tag.getId(), result.getId());
    }

    @Test
    void shouldThrowWhenTagNotFoundById() {
        UUID id = UUID.randomUUID();
        when(tagEvenimentRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> tagEvenimentService.findById(id));
    }

    @Test
    void shouldCreateTag() {
        TagEvenimentDto dto = new TagEvenimentDto();
        dto.setName("Muzică");

        TagEvenimentDto result = tagEvenimentService.create(dto);

        verify(tagEvenimentRepository).save(any(TagEveniment.class));
        assertEquals("Muzică", result.getName());
    }

    @Test
    void shouldUpdateTag() {
        TagEveniment existing = makeTag("Vechi");
        when(tagEvenimentRepository.findById(existing.getId())).thenReturn(Optional.of(existing));

        TagEvenimentDto dto = new TagEvenimentDto();
        dto.setName("Nou");

        TagEvenimentDto result = tagEvenimentService.update(existing.getId(), dto);

        assertEquals("Nou", result.getName());
        verify(tagEvenimentRepository).save(existing);
    }

    @Test
    void shouldThrowWhenUpdatingNonexistentTag() {
        UUID id = UUID.randomUUID();
        when(tagEvenimentRepository.findById(id)).thenReturn(Optional.empty());

        TagEvenimentDto dto = new TagEvenimentDto();
        dto.setName("Ceva");

        assertThrows(ResourceNotFoundException.class, () -> tagEvenimentService.update(id, dto));
        verify(tagEvenimentRepository, never()).save(any());
    }

    @Test
    void shouldDeleteTag() {
        TagEveniment tag = makeTag("Sport");
        when(tagEvenimentRepository.findById(tag.getId())).thenReturn(Optional.of(tag));

        tagEvenimentService.delete(tag.getId());

        verify(tagEvenimentRepository).delete(tag);
    }

    @Test
    void shouldThrowWhenDeletingNonexistentTag() {
        UUID id = UUID.randomUUID();
        when(tagEvenimentRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> tagEvenimentService.delete(id));
        verify(tagEvenimentRepository, never()).delete(any());
    }
}
