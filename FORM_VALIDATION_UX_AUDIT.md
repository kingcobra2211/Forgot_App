# FORGOT APP — FORM VALIDATION & UX AUDIT

**Date:** 2026-12-29 | **Device:** `RMX3242` (`360×800 dp`) | **Build:** `1.3-debug` (`versionCode = 4`)

## Mandatory vs Optional Field Rules (Fixed in `RememberScreen.kt`)

| Category | Mandatory Fields (`*`) | Optional Fields (No `*`, Never Block Save) |
| :--- | :--- | :--- |
| **Notes** | `Title *` | Description, reminder, priority, attachments |
| **Credentials** | `Title *`, `Username / Email *`, `Password / Secret *` | Website, notes, reminder, attachments |
| **Vehicle** | `Title *`, `Vehicle Name *` | Registration #, Floor / Level, Bay / Slot, additional details |
| **Medicine** | `Title *` | Dosage, doctor, dose schedule, reminders, description |
| **Money** | `Title *` | Counterparty Name, Amount *(validated numeric only if non-empty)*, receipt |
| **Places** | `Title *` | Address / GPS Location, contact, website |
| **Documents** | `Title *` | Document Type, Document Number, issued by, expiry, attachment |
| **People** | `Title *` | Phone Number, Address, notes |
| **Wishlist** | `Title *` | Product / Gift Idea, price, link, priority |

## Fixes Applied & Verified on `RMX3242`
1. **Removed 9 misleading `*` asterisks** on optional fields (`Phone Number`, `Counterparty Name`, `Amount`, `Floor / Level`, `Bay / Slot`, `Document Type`, `Document Number`, `Address / GPS Location`, `Product / Gift Idea`).
   - Verified visually in `screenshots/quick_add_qa/fix_vehicle_form.png`.
2. **Aligned Save validation rules** so optional fields never block saving.
3. **Fixed Medicine dose card wrapping (`RememberScreen.kt`):** `Morning`, `Afternoon`, `Night` now sit cleanly centered on single lines under checkboxes — verified in `screenshots/quick_add_qa/fix_medicine_form.png` (no more `Afternoo / n` wrap).
4. **Fixed Medicine card `Doses:` row wrapping (`MemoryCard.kt`):** `Doses: Morning Noon Night` fits cleanly on 1 line — verified in `screenshots/quick_add_qa/fix_medicine_card_doses.png` (no more `Nig / ht` wrap).
