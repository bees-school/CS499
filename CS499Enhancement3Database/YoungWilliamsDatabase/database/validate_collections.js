const shelterDb = db.getSiblingDB("young_williams_shelter");

// Apply validation to the animals collection. Existing documents are not rewritten.
shelterDb.runCommand({
  collMod: "animals",
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["animal_id", "species", "adoption_status"],
      properties: {
        animal_id: { bsonType: "string", minLength: 1 },
        name: { bsonType: ["string", "null"] },
        species: { enum: ["Dog", "Cat", "Rabbit", "Other"] },
        age_years: { bsonType: ["double", "int", "long", "decimal", "null"], minimum: 0 },
        sex: { enum: ["Female", "Male", "Unknown", null] },
        adoption_status: {
          enum: ["Available", "On Hold", "Adopted", "Returned", "Transferred", "Reunited", "Deceased", "Not Available"]
        },
        medical_status: { bsonType: ["string", "null"] },
        intake_date: { bsonType: ["date", "null"] },
        last_updated: { bsonType: ["date", "null"] }
      }
    }
  },
  validationLevel: "strict",
  validationAction: "error"
});

print("Animal collection validation configured.");
