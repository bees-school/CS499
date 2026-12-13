// Run in mongosh. Creates missing collections without failing on existing ones.
const shelterDb = db.getSiblingDB("young_williams_shelter");
const required = ["animals", "medical_records", "adoption_history", "shelter_statistics", "monthly_impact_reports", "public_snapshots", "adoption_listings", "lost_found_listings"];
const existing = shelterDb.getCollectionNames();
for (const name of required) { if (!existing.includes(name)) shelterDb.createCollection(name); }
print("Database ready: young_williams_shelter");
print(shelterDb.getCollectionNames());
