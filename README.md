# Smart Vehicle Rental System

A Java desktop application for rental staff: log in, see which vehicles are free, quote a price, book a vehicle and process a return.

**My part:** individual project for the Object-Oriented Programming course, University of Dubai, Fall 2026.

![Dashboard](screenshots/dashboard.png)

## What it does

- Shows the fleet and the rental history in tables, with a category filter and an "available only" filter
- Quotes prices by vehicle type: economy vehicles get a discount, luxury vehicles add a daily service fee
- Validates every booking: customer age 21 to 75, 10-digit contact number, 1 to 30 rental days
- Blocks double bookings and tracks each rental as Active or Returned

## How it is built

| Layer | Classes | Job |
|---|---|---|
| Interface | `RentalGUI`, `StaffLoginPanel`, `RentalDashboardPanel` | Screens only. They never change data directly. |
| Business rules | `RentalManager` | Booking, pricing and return rules |
| Entities | `Customer`, `Vehicle`, `EconomyVehicle`, `LuxuryVehicle`, `Rental` | Data and behaviour, with inheritance for pricing |
| Storage | `RecordManager<T>` | Generic in-memory storage |
| Helpers | `RentalUtils` | Validation and constants |

The rules live in one class, so the interface can change without touching the business logic.

## Run it

1. Install Java 8 and NetBeans.
2. In NetBeans, choose **File > Open Project**, select this folder and press **F6**.
3. Sign in with the demo account: `staff` / `SVRS2026`. This is sample data for the demo, not a real credential.

Run the 63 checks on the business rules from the project folder:

```bash
mkdir -p out
javac -d out src/svrs/*.java test/svrs/*.java
java -cp out svrs.RentalSystemTest
```

A second runner, `svrs.RentalGuiTest`, makes 24 checks on the screens themselves (sign in, quote, book, return). It needs a desktop.

## Next improvement

Data is kept in memory and is lost when the app closes. The next step is to save it in a MySQL database.
