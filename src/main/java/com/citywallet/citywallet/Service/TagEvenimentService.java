package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.TagEveniment;
import com.citywallet.citywallet.dto.TagEvenimentDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.TagEvenimentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TagEvenimentService {

    private final TagEvenimentRepository tagEvenimentRepository;

    public TagEvenimentDto toDto(TagEveniment tag) {
        TagEvenimentDto dto = new TagEvenimentDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        return dto;
    }

    public List<TagEvenimentDto> findAll() {
        return tagEvenimentRepository.findAll().stream().map(this::toDto).toList();
    }

    public TagEvenimentDto findById(UUID id) {
        return tagEvenimentRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Tag-ul nu a fost găsit"));
    }

    public TagEvenimentDto create(TagEvenimentDto dto) {
        TagEveniment tag = new TagEveniment();
        tag.setName(dto.getName());
        tagEvenimentRepository.save(tag);
        log.info("Tag created: {}", tag.getName());
        return toDto(tag);
    }

    public TagEvenimentDto update(UUID id, TagEvenimentDto dto) {
        TagEveniment tag = tagEvenimentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag-ul nu a fost găsit"));
        tag.setName(dto.getName());
        tagEvenimentRepository.save(tag);
        log.info("Tag updated: id={}", id);
        return toDto(tag);
    }

    public void delete(UUID id) {
        TagEveniment tag = tagEvenimentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag-ul nu a fost găsit"));
        tagEvenimentRepository.delete(tag);
        log.info("Tag deleted: id={}", id);
    }
}
