// Import verified public Young-Williams aggregate records. Run from mongosh with this file's path.
// Idempotent: rerunning updates the same record_id rather than duplicating it.
const shelterDb = db.getSiblingDB("young_williams_shelter");
const base = "data/";

function upsertJsonArray(collectionName, fileName, keyField) {
  const docs = JSON.parse(cat(base + fileName));
  const collection = shelterDb.getCollection(collectionName);
  for (const doc of docs) {
    collection.updateOne({ [keyField]: doc[keyField] }, { $set: doc }, { upsert: true });
  }
  print(collectionName + ": imported/updated " + docs.length + " public records");
}

upsertJsonArray("shelter_statistics", "shelter_statistics.json", "record_id");
upsertJsonArray("monthly_impact_reports", "monthly_impact_reports.json", "record_id");
upsertJsonArray("public_snapshots", "public_snapshots.json", "snapshot_id");
upsertJsonArray("adoption_listings", "adoption_listings.json", "listing_id");
upsertJsonArray("lost_found_listings", "lost_found_listings.json", "listing_id");
print("Animals:", shelterDb.animals.countDocuments());
print("Medical records:", shelterDb.medical_records.countDocuments());
print("Adoption history:", shelterDb.adoption_history.countDocuments());
print("Annual statistics:", shelterDb.shelter_statistics.countDocuments());
print("Monthly impact reports:", shelterDb.monthly_impact_reports.countDocuments());
print("Public snapshots:", shelterDb.public_snapshots.countDocuments());
print("Adoption listing names:", shelterDb.adoption_listings.countDocuments());
print("Lost/found listing IDs:", shelterDb.lost_found_listings.countDocuments());
