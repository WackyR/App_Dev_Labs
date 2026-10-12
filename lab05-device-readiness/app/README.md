## Task 2: Validation and Readiness Rules

- **Device name:** Required after trimming. Blank input is invalid.
- **Battery percentage:** Must be a whole number from 0 through 100. Missing, non-numeric, or out-of-range input is invalid.
- **Network available:** A Boolean value selected through a Material Switch.
- **Ready:** The form is valid, the battery is at least 30%, and the network is available.
- **Needs attention:** The form is valid, but the battery is below 30% or the network is unavailable.
- **After input changes:** Hide the previous result so it cannot describe outdated values.