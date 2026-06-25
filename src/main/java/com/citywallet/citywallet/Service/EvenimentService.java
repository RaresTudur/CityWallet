package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.Eveniment;
import com.citywallet.citywallet.domain.TagEveniment;
import com.citywallet.citywallet.dto.EvenimentCreateDto;
import com.citywallet.citywallet.dto.EvenimentResponseDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.EvenimentRepository;
import com.citywallet.citywallet.repository.TagEvenimentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class EvenimentService {

    private final EvenimentRepository evenimentRepository;
    private final TagEvenimentRepository tagEvenimentRepository;

    public EvenimentResponseDto toDto(Eveniment e) {
        EvenimentResponseDto dto = new EvenimentResponseDto();
        dto.setId(e.getId());
        dto.setName(e.getName());
        dto.setLocation(e.getLocation());
        dto.setEventDate(e.getEventDate());
        dto.setPrice(e.getPrice());
        dto.setTotalSeats(e.getTotalSeats());
        dto.setAvailableSeats(e.getAvailableSeats());
        dto.setTagNames(e.getTagEvenimente().stream().map(TagEveniment::getName).toList());
        dto.setTagIds(e.getTagEvenimente().stream().map(TagEveniment::getId).toList());
        return dto;
    }

    public Page<EvenimentResponseDto> findAllPaged(Pageable pageable) {
        return evenimentRepository.findAll(pageable).map(this::toDto);
    }

    public Page<EvenimentResponseDto> findAllPagedByTag(UUID tagId, Pageable pageable) {
        return evenimentRepository.findByTagEvenimenteId(tagId, pageable).map(this::toDto);
    }

    public List<EvenimentResponseDto> findAll() {
        return evenimentRepository.findAll().stream().map(this::toDto).toList();
    }

    public EvenimentResponseDto findById(UUID id) {
        return evenimentRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Evenimentul nu a fost găsit"));
    }

    public Eveniment findEntityById(UUID id) {
        return evenimentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evenimentul nu a fost găsit"));
    }

    public EvenimentResponseDto create(EvenimentCreateDto dto) {
        Eveniment eveniment = new Eveniment();
        eveniment.setName(dto.getName());
        eveniment.setLocation(dto.getLocation());
        eveniment.setEventDate(dto.getEventDate());
        eveniment.setPrice(dto.getPrice());
        eveniment.setTotalSeats(dto.getTotalSeats());
        eveniment.setAvailableSeats(dto.getTotalSeats());
        applyTags(eveniment, dto.getTagIds());
        evenimentRepository.save(eveniment);
        log.info("Event created: {}", eveniment.getName());
        return toDto(eveniment);
    }

    public EvenimentResponseDto update(UUID id, EvenimentCreateDto dto) {
        Eveniment eveniment = findEntityById(id);
        eveniment.setName(dto.getName());
        eveniment.setLocation(dto.getLocation());
        eveniment.setEventDate(dto.getEventDate());
        eveniment.setPrice(dto.getPrice());
        eveniment.setTotalSeats(dto.getTotalSeats());
        applyTags(eveniment, dto.getTagIds());
        evenimentRepository.save(eveniment);
        log.info("Event updated: id={}", id);
        return toDto(eveniment);
    }

    private void applyTags(Eveniment eveniment, List<UUID> tagIds) {
        eveniment.getTagEvenimente().clear();
        if (tagIds != null && !tagIds.isEmpty()) {
            eveniment.getTagEvenimente().addAll(tagEvenimentRepository.findAllById(tagIds));
        }
    }

    public void delete(UUID id) {
        Eveniment eveniment = findEntityById(id);
        evenimentRepository.delete(eveniment);
        log.info("Event deleted: id={}", id);
    }
}
