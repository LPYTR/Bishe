# Home Component Optimization

## Overview
This directory contains the refactored Home page for the PC Travel module. The monolithic `index.vue` has been split into multiple sub-components for better maintainability and performance.

## Structure
- `index.vue`: Main controller component. Handles data fetching and state management.
- `components/`:
  - `MapContainer.vue`: OpenLayers map integration.
  - `WeatherCondition.vue`: Displays current weather.
  - `NegativeOxygenIon.vue`: Displays negative oxygen ion data.
  - `TourismForecast.vue`: Tourism index forecast.
  - `WarningScroll.vue`: Scrolling warning messages.
  - `SearchBox.vue`: Search functionality for spots.
  - `SpotIntroduction.vue`: Detail view for spots.
  - `RefinedForecast.vue`: 24h/7d forecast charts.
  - `LandscapeForecast.vue`: Landscape forecast charts.
- `utils/`:
  - `index.js`: General utility functions (date formatting, wind direction).
  - `mapUtils.js`: Map-specific utilities (colors, image validation).
- `config/`:
  - `constants.js`: Configuration constants (mappings).

## Optimizations
1. **Code Splitting**: Moved heavy logic from `index.vue` to `components/` and `utils/`.
2. **Performance**: 
   - Parallelized initial data fetching using `Promise.all` in `mounted`.
   - Reduced code duplication in `MapContainer.vue` (unified spot layer creation).
3. **Maintainability**:
   - Extracted hardcoded mappings to `config/constants.js`.
   - Extracted helper functions to `utils/`.
4. **Robustness**:
   - Added error handling for data fetching.
   - Standardized variable naming.

## Usage
The `Home` component is the entry point. It fetches data on mount and passes it to child components via props. Events from child components (e.g., map clicks, search) are handled in `Home`.
