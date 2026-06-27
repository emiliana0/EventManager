package bg.sofia.uni.event_management.service;

import bg.sofia.uni.event_management.dto.PresentationMaterialRequest;
import bg.sofia.uni.event_management.dto.PresentationMaterialResponse;
import bg.sofia.uni.event_management.exceptions.AccessDeniedException;
import bg.sofia.uni.event_management.exceptions.NotFoundException;
import bg.sofia.uni.event_management.model.PresentationMaterial;
import bg.sofia.uni.event_management.model.Speaker;
import bg.sofia.uni.event_management.repository.PresentationMaterialRepository;
import bg.sofia.uni.event_management.repository.SpeakerRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.List;

@Service
public class PresentationMaterialService {

    private final PresentationMaterialRepository materialRepository;
    private final SpeakerRepository speakerRepository;

    public PresentationMaterialService(PresentationMaterialRepository materialRepository,
                                       SpeakerRepository speakerRepository) {
        this.materialRepository = materialRepository;
        this.speakerRepository = speakerRepository;
    }

    // ===================== GET BY SPEAKER =====================

    public List<PresentationMaterialResponse> getBySpeaker(Long speakerId) {

        return materialRepository.findBySpeakerId(speakerId)
            .stream()
            .map(PresentationMaterialResponse::from)
            .toList();
    }

    // ===================== GET BY ID =====================

    public PresentationMaterialResponse getById(Long id) {

        PresentationMaterial material = materialRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Material not found with id: " + id));

        return PresentationMaterialResponse.from(material);
    }

    // ===================== UPLOAD =====================

    @Transactional
    public PresentationMaterialResponse upload(Long currentUserId,
                                               Long speakerId,
                                               PresentationMaterialRequest request) {

        Speaker speaker = speakerRepository.findById(speakerId)
            .orElseThrow(() ->
                new NotFoundException("Speaker not found with id: " + speakerId));

        // само creator може да качва
        if (!speaker.getCreator().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not allowed");
        }

        PresentationMaterial material = new PresentationMaterial();
        material.setSpeaker(speaker);
        material.setFileUrl(request.fileUrl());
        material.setFileType(request.fileType());

        return PresentationMaterialResponse.from(materialRepository.save(material));
    }

    // ===================== DELETE =====================

    public void delete(Long currentUserId, Long id) {

        PresentationMaterial material = materialRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Material not found with id: " + id));

        if (!material.getSpeaker().getCreator().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not allowed");
        }

        materialRepository.delete(material);
    }
}