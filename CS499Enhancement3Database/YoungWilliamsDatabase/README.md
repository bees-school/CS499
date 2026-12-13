# Young-Williams Animal Center Public Records Database

MongoDB starter project populated with verified public shelter-level statistics from Young-Williams Animal Center in Knoxville, Tennessee.

## Important data limitation

The public adoption pages dynamically load individual animal cards. Search-indexed public excerpts expose some animal names and a small number of lost/found IDs, but not complete profiles for every listed animal. This package imports only the names/IDs actually visible in those excerpts into separate listing collections. It does **not** fabricate animal profiles, medical records, or adoption events. The `animals`, `medical_records`, and `adoption_history` collections are retained and ready for individual-level data when it can be obtained from an accessible public feed or directly from the shelter. `data/animals.json` is intentionally an empty array, not a claim that the shelter has no animals. The partial public listing names are stored separately in `adoption_listings` because no reliable animal IDs/profile fields were available for those entries.

## Collections

- `animals`: one current profile per animal (currently empty; awaiting individual public records).
- `medical_records`: one documented medical event per animal (currently empty; no individual clinical records were found in the public sources used).
- `adoption_history`: intake/status/adoption/outcome events tied to an individual animal (currently empty; no individual event-level records were found).
- `shelter_statistics`: 25 annual aggregate records, 2001-2025.
- `monthly_impact_reports`: six cumulative year-to-date report snapshots from 2025 (February, March, April, May, June, August). These are YTD totals, not month-only totals.
- `public_snapshots`: approximate dated public page snapshots for dog, cat, other-animal and lost/found listing counts.
- `adoption_listings`: the names visible in indexed public adoption-page excerpts (12 dogs, 12 cats, 9 other animals); these are partial name lists, not the complete page inventory.
- `lost_found_listings`: the 12 animal IDs visible in the official lost/found cats page excerpt; the page reported 27 cats total.

## Setup

1. Extract the ZIP file.
2. Open `mongosh`.
3. Change to the extracted `YoungWilliamsDatabase` directory or use absolute paths.
4. Run:

```javascript
load("database/create_database.js")
load("database/create_indexes.js")
load("database/import_public_records.js")
```

The import script is idempotent and uses stable record IDs. It can be rerun to refresh the same records. The former fictional sample-data insertion script has been removed so made-up animal and medical records are not accidentally inserted.

**Data note:** The official About page displays the 2006 intake figure with unusual punctuation (`1,6914`). The package stores 16,914 as a likely formatting correction and flags it in the record for verification.

## Example queries

```javascript
use young_williams_shelter

// Annual trend
db.shelter_statistics.find({}, { _id: 0, year: 1, intake_total: 1, adoptions: 1, save_rate_percent: 1 }).sort({ year: 1 })

// Highest annual adoption count
db.shelter_statistics.find().sort({ adoptions: -1 }).limit(5)

// Latest public page snapshots
db.public_snapshots.find().sort({ snapshot_date: -1 })

// Individual animal profiles (empty until individual records can be verified/imported)
db.animals.find({ adoption_status: "Available" })
```

## Public sources

- Annual statistics: https://www.young-williams.org/about/
- Adoptable animals: https://www.young-williams.org/adopt/
- Dogs: https://www.young-williams.org/adopt/dogs/
- Cats: https://www.young-williams.org/adopt/cats/
- Other animals: https://www.young-williams.org/adopt/other/
- Lost/found cats: https://www.young-williams.org/lost-found/current-strays/cats/
- Monthly impact reports: source URLs are recorded in each document in `data/monthly_impact_reports.json`.

## Data provenance and safety

Every imported public document includes its source URL, source name, crawl/verification note, and a note describing its scope. Listing page counts and visible name excerpts are not a complete roster and may change quickly. Do not treat names in the partial `adoption_listings` collection as a current availability guarantee. Shelter-level annual statistics are not linked to individual animals. Do not create a medical or adoption event for a specific animal from an aggregate statistic. Keep adopter personal information and non-public clinical information out of public exports.
