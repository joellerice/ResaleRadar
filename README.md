# Resale Radar

Joelle Rice and Zexuan Gao built Resale Radar at a University of Maryland hackathon in 2025, where it won **Best Financial Hack**.

## Inspiration

- We both love online shopping, especially secondhand shopping on platforms like Poshmark.
- Since buyers and sellers often negotiate prices, we wanted to help sellers choose an initial listing price that wouldn't discourage buyers or get negotiated down too much.
- Our goal was to find a balance between maximizing earnings and actually getting an item sold.

## Original Implementation

- Designed the interface together using Scene Builder, which generated the FXML for our JavaFX application.
- Used Playwright to collect pricing data from Poshmark.
- Removed outliers using the interquartile range (IQR).
- Implemented merge sort to organize prices.
- Compared original and sold price fields to recommend a listing price and visualize their relationship through a scatter plot.

## December 2026 Update

- Poshmark redesigned its website, breaking parts of the original scraper.
- Joelle adapted the scraper to the new website structure and URL-based condition filters.
- The pricing algorithm was revised to rely solely on displayed sold prices, since historical listing prices and negotiation outcomes cannot be reliably determined.

## Current Algorithm

- Examines up to 80 listings, collecting only those marked as sold.
- Removes unusually high and low prices using IQR.
- Sorts prices using merge sort.
- Scores each price by multiplying it by the proportion of comparable items that sold at or above that price.
- Recommends the price with the highest score, balancing higher earnings with support from previous sales.

The scatter plot displays each price and its corresponding score.

## Sample Results

| Item | Condition | Recommended Price |
|---|---|---:|
| UGG Boots | New | $60 |
| UGG Boots | Used | $50 |

Results from December 25, 2026. Results may vary as listings change.

## Limitations & Future Goals

- The original version explored the relationship between two price fields, while the current version relies solely on sold prices.
- Without reliable historical listing prices, negotiation outcomes, and unsold listing data, the program cannot determine the actual probability of a sale.
- Joelle hopes to eventually restore the original goal of recommending an initial listing price that accounts for negotiations and maximizes potential earnings.

## Running the Project

Install JDK 25 and set JAVA_HOME to its installation directory.

From the project folder:

**Windows:**

    .\mvnw.cmd javafx:run

**macOS/Linux:**

    sh ./mvnw javafx:run

Internet access and Playwright Chromium are required. Maven dependencies and browser binaries may need to be downloaded on the first run.

1. Click Start.
2. Enter an item name and select New or Used.
3. Enable Watch Scraping if you want to watch the browser collect listings.
4. Click Search.
5. Select Toggle Graph to visualize the results.

## Built With

- Java
- JavaFX
- Scene Builder
- Playwright
- Maven
- IntelliJ IDEA

## Development

- During the hackathon, we used ChatGPT to troubleshoot errors and learn unfamiliar JavaFX and Playwright concepts.
- During the December 2026 update, Joelle used ChatGPT to identify and resolve issues caused by Poshmark's website update, particularly with scraper navigation, condition filters, and adapting the pricing algorithm because original listing prices were no longer reliably accessible.
- Codex assisted with code cleanup and verifying that the application builds and launches.
