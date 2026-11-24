### README Teodor Tița - 2026

# Homework 1 - OOP

## General Presentation
This assignment covers an ingestion platform, also with rectifying and validating data in the energy market on 15 minute intervals where 24 * 4 = 96 represent the total intervals in a day.

## Structure and description of the project

### 1. Main Package
   We have the `Main` package here which marks the entry point for the simulation. It loads the JSON with InputLoader, then initializes SimulationClock and MarketDataRepository, and loops through all commands. Depending on the name of the command, the command object is created accordingly.

### 2. Simulation Package
  Here we have `SimulationClock`, which keeps track of the current time (currentTime), the total minutes passed (totalTicks), and a flag (toImport) that tells us if automatic ingestion is active or not.
  The advancing method parses the new timestamp, calculates how many minutes passed since the last command, and updates currentTime and totalTicks. Then we have startImport and stopImport, which advance the clock and set toImport to true or false. Stopping the import only ignores future import commands, while patch and get keep working normally.

### 3. Repository Package
  In this package we have `MarketDataRepository`, which works as our database. It uses a nested map, where the first key is the dataType and the second key is the date. It provides select to find and return a DailyDocument for a given type and date, along with insert and update.

### 4. Model Package
  Here we have `DailyDocument`, which holds all the data points for one dataType on a specific day. It stores 96 slots for the 15-minute intervals which are indexed from 1 to 96, and uses setPoint and getPoint to save or retrieve a point at a given index. Next, we have the abstract class MarketDataPoint, which is the base class for all 6 market data types. It keeps the fields intervalIndex and interval and defines the abstract validate() method. Each subclass overrides validate() to check for null values and market limits, returning null or the exact message specified in the assignment:

- DamPricePoint: checks that priceAmount is not null and is between -500 and 4000 EUR/MWh.

- DamPricePredictionPoint: checks predictedPriceEurMwh in [-500, 4000] and spikeProbability in [0.0, 1.0].

- GridLoadPoint: checks that quantity >= 0 and reservesRequiredMW > 0. It also has validateChange, which makes sure the load does not jump or drop more than 10000 MW.

- GridLoadPredictionPoint: checks that quantity >= 0 and reservesRequiredMW > 0.

- ImbalancePricePoint: checks that both positiveImbalancePrice and negativeImbalancePrice are in [-15000, 15000].

- ImbalanceVolumePoint: checks that both positiveImbalanceVol and negativeImbalanceVol are >= 0.

### 5. Command Package
  This package is used like a command interface, because it has the execute clock, repository, output method implemented by every command:

- StartImportCommand and StopImportCommand: they just call clock.startImport or clock.stopImport.

- ImportCommand: advances the clock. It formats the interval string, calculates the intervalIndex, creates the right MarketDataPoint subclass with createPoint, and validates it. 

- PatchCommand: does retroactive fixes and works even when stopImport is active. It uses the same formatting and validation as ImportCommand, except that when a point is invalid, it outputs a warning, without overwriting the existing valid data.

- GetCommand: handles queries no matter the import state. It supports range queries, exact timestamp queries, and latest queries. If a FREE client asks for DAM_PRICE_PREDICTION, it returns ERROR without the data field. If no valid points are found, it returns WARNING with "data": null. In the other case, it groups the points by date, extracts only the allowed fields for each dataType, and returns SUCCESS. 

### Testing Results
```
CASE - [1] test01 - 5/5 = PASSED
CASE - [2] test02 - 4/4 = PASSED
CASE - [3] test03 - 3/3 = PASSED
CASE - [4] test04 - 3/3 = PASSED
CASE - [5] test05 - 3/3 = PASSED
CASE - [6] test06 - 3/3 = PASSED
CASE - [7] test07 - 3/3 = PASSED
CASE - [8] test08 - 3/3 = PASSED
CASE - [9] test09 - 5/5 = PASSED
CASE - [10] test10 - 5/5 = PASSED
CASE - [11] test11 - 5/5 = PASSED
CASE - [12] test12 - 6/6 = PASSED
CASE - [13] test13 - 6/6 = PASSED
CASE - [14] test14 - 6/6 = PASSED
CASE - [15] test15 - 5/5 = PASSED
CASE - [16] test16 - 5/5 = PASSED
CASE - [17] test17 - 5/5 = PASSED
CASE - [18] test18 - 5/5 = PASSED

-----------------------------------------------------
Tests score: 80/80
-----------------------------------------------------
Checkstyle: OK
Checkstyle errors: 0
Checkstyle score: 10/10
-----------------------------------------------------
README score: 5/5
-----------------------------------------------------
GIT commit score: 5/5
-----------------------------------------------------
Total: 100/100
Toate testele Energex-Lite au trecut cu succes!

Process finished with exit code 0
```
### AI Usage
AI assistance was requested because I wanted to understand the assignment better, I also wanted to create a good class structure from which to build onwards and because I had to resolve some edge cases where I got stuck for some time.
