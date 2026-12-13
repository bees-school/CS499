const shelterDb = db.getSiblingDB("young_williams_shelter");

// EDIT THESE VALUES before running this script.
const animalId = "YW-TEST-0001";
const newStatus = "Adopted"; // Available, On Hold, Adopted, Returned, Transferred, Reunited, Deceased, Not Available
const eventType = "Adoption";
const eventNotes = "Update this note with the authorized event details.";

const allowedStatuses = ["Available", "On Hold", "Adopted", "Returned", "Transferred", "Reunited", "Deceased", "Not Available"];
if (!allowedStatuses.includes(newStatus)) {
  throw new Error("Invalid adoption status: " + newStatus);
}

const animal = shelterDb.animals.findOne({ animal_id: animalId });
if (!animal) {
  throw new Error("No animal found with animal_id " + animalId);
}

const previousStatus = animal.adoption_status;
const now = new Date();
const eventId = "EVT-" + new ObjectId().toString();

const session = db.getMongo().startSession();
try {
  const sessionDb = session.getDatabase("young_williams_shelter");
  session.startTransaction();

  sessionDb.animals.updateOne(
    { animal_id: animalId },
    { $set: { adoption_status: newStatus, last_updated: now } }
  );

  sessionDb.adoption_history.insertOne({
    event_id: eventId,
    animal_id: animalId,
    event_type: eventType,
    event_date: now,
    previous_status: previousStatus,
    new_status: newStatus,
    notes: eventNotes
  });

  session.commitTransaction();
  print("Animal status and history event updated successfully.");
} catch (error) {
  try { session.abortTransaction(); } catch (abortError) {}
  print("Transaction failed. If this is a standalone MongoDB server, transactions are not supported.");
  print("No fallback writes were made. Use a replica set for atomic status/history updates.");
  throw error;
} finally {
  session.endSession();
}
