# Entity Relationship Overview
- `User` (1) --- (0..1) `Instructor`
- `Instructor` (1) --- (*) `FitnessClass`
- `FitnessClass` (1) --- (*) `Booking` (with `User` member)
- `FitnessClass` (1) --- (*) `WaitlistEntry` (with `User` member, ordered by `position ASC, id ASC`)