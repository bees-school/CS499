# Young-Williams Animal Center Dashboard (Java Spring Boot)

This enhancement keeps the existing Spring Boot + HTML dashboard structure and connects it to the Young-Williams MongoDB database rather than the original Austin Animal Center (`aac`) database.

## Requirements
- Java 17 or newer
- Maven 3.8+
- MongoDB running locally or a MongoDB Atlas connection
- Database: `young_williams_shelter`

## MongoDB collections used

**Core animal management collections**
- `animals` — current animal profiles (`animal_id`, `name`, `species`, `breed`, `adoption_status`, etc.)
- `medical_records` — medical events linked by `animal_id`
- `adoption_history` — intake, status, adoption, return, transfer, and outcome events linked by `animal_id`

**Additional public-data collections**
- `shelter_statistics`
- `monthly_impact_reports`
- `public_snapshots`
- `adoption_listings`
- `lost_found_listings`

The dashboard does not merge public adoption-listing names or aggregate statistics into the `animals` collection. Those are separate data sources with different meanings. The public listing records can be incomplete and should not be treated as proof of current availability. Sample records from the database starter project are fictional test data.

## Configure MongoDB

The default local connection is:

```text
mongodb://localhost:27017/young_williams_shelter
```

The database URI and database name can be overridden with environment variables.

**Windows PowerShell**

```powershell
$env:MONGODB_URI="mongodb://localhost:27017/young_williams_shelter"
$env:MONGODB_DATABASE="young_williams_shelter"
```

For an authenticated local database or Atlas, set `MONGODB_URI` to the connection string supplied by your MongoDB administrator/provider. Do not place credentials in source code or commit them to source control.

## Run from Eclipse or a terminal

1. Extract the ZIP file.
2. In Eclipse, choose **File → Import → Existing Maven Projects** and select the `grazioso-java` folder.
3. Confirm the project uses JDK 17 or newer.
4. Start MongoDB and confirm that `young_williams_shelter` contains the collections listed above.
5. Run `GraziosoDashboardApplication.java` as a Java Application, or run from the project folder:

```bash
mvn spring-boot:run
```

6. Open `http://localhost:8080`.

If the database is empty, the dashboard will load with zero records; it does not automatically insert or overwrite data.

## Dashboard enhancements
- Reads animal profiles from `young_williams_shelter.animals`.
- Filters animal records by species, breed, and adoption status; supports a text search.
- Displays counts for animal profiles, available animals, medical records, and lifecycle events.
- Loads medical records and adoption/intake history for the selected animal using `animal_id`.
- Displays the five additional public-data collections in separate tables.
- Preserves a responsive browser-based dashboard and uses the existing Spring Boot REST API pattern.
- Converts MongoDB ObjectId values to strings before returning documents as JSON.

## REST API
- `GET /api/dashboard/summary` — dashboard counts and species totals
- `GET /api/animals` — all animal profiles
- `GET /api/animals?species=Dog&breed=Labrador%20Retriever&adoptionStatus=Available`
- `GET /api/animals?search=Bella` — text search across animal fields
- `GET /api/animals/options` — distinct species, breeds, and adoption statuses
- `GET /api/medical-records?animalId=YW-TEST-0001`
- `GET /api/adoption-history?animalId=YW-TEST-0001`
- `GET /api/public-records/{collection}` — only the five whitelisted public-data collections listed above

## Data and privacy notes
- `animals.adoption_status` is the current status; `adoption_history` is the event log.
- `medical_records` and `adoption_history` are exposed by the application API. Restrict access to the dashboard and API before using real sensitive clinical or adopter information. This starter project does not implement user authentication or role-based authorization.
- Public records may be incomplete, stale, or aggregate-only. The dashboard presents stored values and does not independently verify them.
- `animal_id` is the shared application-level key. MongoDB does not enforce foreign keys; ensure related records reference a valid animal.

## Original project preservation
The original `ProjectTwoDashboard.ipynb` notebook is retained in the submitted archive. The Java application remains under `grazioso-java`; the dashboard was updated to use the Young-Williams collection and field names while retaining the existing Spring Boot/MongoTemplate architecture.
