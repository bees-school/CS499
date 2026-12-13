package com.grazioso.dashboard.controller;

import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.grazioso.dashboard.service.AnimalService;

@RestController
@RequestMapping("/api")
public class AnimalController {
    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/animals")
    public List<Document> getAnimals(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) String adoptionStatus,
            @RequestParam(required = false) String search) {
        return animalService.findAnimals(species, breed, adoptionStatus, search);
    }

    @GetMapping("/animals/options")
    public Map<String, List<String>> getOptions() {
        return animalService.getFilterOptions();
    }

    @GetMapping("/dashboard/summary")
    public Map<String, Object> getSummary() {
        return animalService.getSummary();
    }

    @GetMapping("/medical-records")
    public List<Document> getMedicalRecords(@RequestParam(required = false) String animalId) {
        return animalService.findRelated("medical_records", animalId);
    }

    @GetMapping("/adoption-history")
    public List<Document> getAdoptionHistory(@RequestParam(required = false) String animalId) {
        return animalService.findRelated("adoption_history", animalId);
    }

    @GetMapping("/public-records/{collection}")
    public List<Document> getPublicRecords(@PathVariable String collection) {
        try {
            return animalService.findPublicRecords(collection);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
