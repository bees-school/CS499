# Database Design

## Individual animal collections

`animals`, `medical_records`, and `adoption_history` are designed for individual animal records keyed by `animal_id`. They remain empty in this public-data build because the accessible public pages did not expose reliable individual records.

## Public aggregate collections

- `shelter_statistics`: one annual document per year with intake, adoptions, returned-to-owner, rescue, live outcomes, euthanized/died, and save-rate metrics.
- `monthly_impact_reports`: cumulative year-to-date values transcribed from official monthly impact reports.
- `public_snapshots`: dated page-level count snapshots from public shelter pages.
- `adoption_listings`: names visible in public adoption listing excerpts when a full individual record could not be retrieved. These are intentionally separate from `animals`.
- `lost_found_listings`: IDs visible in the public lost/found cats listing excerpt; details require opening each individual page.

## Relationships and indexes

Individual medical/history documents should reference `animals.animal_id`. Aggregate records are not assigned animal IDs and must not be joined to an individual animal. Unique indexes on stable public record IDs prevent duplicate imports.

## Data quality

Each public document records source URL, source name, verification date, and a scope note. Year-to-date reports must not be interpreted as monthly-only totals. Unknown animal-level details must remain unknown rather than inferred.
