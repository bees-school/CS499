package com.grazioso.dashboard.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
public class AnimalService {
    private static final String ANIMALS = "animals";
    private static final Set<String> PUBLIC_COLLECTIONS = Set.of(
        "shelter_statistics", "monthly_impact_reports", "public_snapshots",
        "adoption_listings", "lost_found_listings"
    );
    private final MongoTemplate mongoTemplate;

    public AnimalService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Document> findAnimals(String species, String breed, String adoptionStatus, String search) {
        List<Document> results = new ArrayList<>();
        for (Document animal : mongoTemplate.findAll(Document.class, ANIMALS)) {
            if (matches(animal, species, "species", "animal_type")
                    && matches(animal, breed, "breed")
                    && matches(animal, adoptionStatus, "adoption_status", "adoptionStatus")
                    && containsSearch(animal, search)) {
                results.add(safeDocument(animal));
            }
        }
        return results;
    }

    public Map<String, List<String>> getFilterOptions() {
        Set<String> species = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> breeds = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> statuses = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Document animal : mongoTemplate.findAll(Document.class, ANIMALS)) {
            addIfPresent(species, first(animal, "species", "animal_type"));
            addIfPresent(breeds, animal.get("breed"));
            addIfPresent(statuses, first(animal, "adoption_status", "adoptionStatus"));
        }
        Map<String, List<String>> options = new LinkedHashMap<>();
        options.put("species", new ArrayList<>(species));
        options.put("breeds", new ArrayList<>(breeds));
        options.put("adoptionStatuses", new ArrayList<>(statuses));
        return options;
    }

    public Map<String, Object> getSummary() {
        List<Document> animals = mongoTemplate.findAll(Document.class, ANIMALS);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("animalCount", animals.size());
        summary.put("medicalRecordCount", mongoTemplate.getCollection("medical_records").countDocuments());
        summary.put("historyEventCount", mongoTemplate.getCollection("adoption_history").countDocuments());
        summary.put("availableCount", animals.stream().filter(a ->
            "Available".equalsIgnoreCase(String.valueOf(first(a, "adoption_status", "adoptionStatus")))).count());
        summary.put("speciesCounts", countBy(animals, "species", "animal_type"));
        return summary;
    }

    public List<Document> findRelated(String collection, String animalId) {
        if (!Set.of("medical_records", "adoption_history").contains(collection)) {
            throw new IllegalArgumentException("Unsupported related-record collection.");
        }
        List<Document> records = animalId == null || animalId.isBlank()
            ? mongoTemplate.findAll(Document.class, collection)
            : mongoTemplate.find(new org.springframework.data.mongodb.core.query.Query(
                org.springframework.data.mongodb.core.query.Criteria.where("animal_id").is(animalId)),
                Document.class, collection);
        return records.stream().map(this::safeDocument).toList();
    }

    public List<Document> findPublicRecords(String collection) {
        if (!PUBLIC_COLLECTIONS.contains(collection)) {
            throw new IllegalArgumentException("Unsupported public-record collection.");
        }
        return mongoTemplate.findAll(Document.class, collection).stream().map(this::safeDocument).toList();
    }

    private Map<String, Long> countBy(List<Document> docs, String... fields) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Document d : docs) {
            Object value = first(d, fields);
            String key = value == null ? "Unknown" : value.toString();
            counts.merge(key, 1L, Long::sum);
        }
        return counts;
    }

    private boolean matches(Document d, String filter, String... fields) {
        if (filter == null || filter.isBlank() || filter.equalsIgnoreCase("All")) return true;
        Object value = first(d, fields);
        return value != null && value.toString().equalsIgnoreCase(filter);
    }

    private boolean containsSearch(Document d, String search) {
        if (search == null || search.isBlank()) return true;
        return d.toJson().toLowerCase().contains(search.toLowerCase());
    }

    private Object first(Document d, String... fields) {
        for (String field : fields) if (d.get(field) != null) return d.get(field);
        return null;
    }

    private void addIfPresent(Set<String> values, Object value) {
        if (value != null && !value.toString().isBlank()) values.add(value.toString());
    }

    private Document safeDocument(Document source) {
        Document copy = new Document();
        source.forEach((key, value) -> copy.put(key, safeValue(value)));
        return copy;
    }

    private Object safeValue(Object value) {
        if (value instanceof org.bson.types.ObjectId id) return id.toHexString();
        if (value instanceof Document d) return safeDocument(d);
        if (value instanceof List<?> list) return list.stream().map(this::safeValue).toList();
        return value;
    }
}
