# FORGOT APP — DATABASE MIGRATION REPORT

**Date:** 2026-12-26  
**Database:** `forgot_database` (`com.example.data.database.AppDatabase`)  
**Schema Upgrade:** `v2` → `v3`  
**Destructive Fallback:** **REMOVED** (`fallbackToDestructiveMigration()` removed)  
**Schema Export:** **ENABLED** (`exportSchema = true`, KSP `room.schemaLocation = "$projectDir/schemas"`)

## 1. Entities Unchanged (Preserved)
- `memories` (additive column only)
- `parking_details`
- `money_details`
- `document_details`
- `medicine_details` (additive columns only)
- `shopping_details`
- `place_details`
- `gift_details`
- `wishlist_details`

## 2. Migrations Implemented

### `MIGRATION_1_2` (existing)
```sql
ALTER TABLE memories ADD COLUMN attachmentPaths TEXT NOT NULL DEFAULT ''
```

### `MIGRATION_2_3` (ported from reference)
```sql
ALTER TABLE memories ADD COLUMN isDailyReminder INTEGER NOT NULL DEFAULT 0
ALTER TABLE medicine_details ADD COLUMN morningTime TEXT NOT NULL DEFAULT '08:00 AM'
ALTER TABLE medicine_details ADD COLUMN afternoonTime TEXT NOT NULL DEFAULT '01:00 PM'
ALTER TABLE medicine_details ADD COLUMN nightTime TEXT NOT NULL DEFAULT '09:00 PM'
```

## 3. Compatibility & Preservation
- All existing memories, categories (including renamed Vault aliases), attachments, and reminder timestamps remain untouched.
- Existing Medicine rows automatically receive default dose times (`08:00 AM`, `01:00 PM`, `09:00 PM`) matching the previous UI defaults.
- `MemoryDao.getActiveReminders()` now matches `status = 'Active' AND (reminderDate IS NOT NULL OR category = 'Medicine')` so Medicine reminders remain active even if `reminderDate` is null.
- `MemoryDao.getAllMemoriesWithDetails()` added to support complete export and orphan attachment cleanup.

## 4. Known Schema Debt (Future Work)
- `Credentials` and `People` categories currently still reuse `place_details` columns (`address`, `gpsLocation`, `contactPerson`) via computed delegates in `MemoryDetails.kt`. Dedicated `credential_details` and `people_details` tables should be introduced in a future `MIGRATION_3_4`.
