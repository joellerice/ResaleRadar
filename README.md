# Resale Radar

Joelle Rice and Zexuan Gao built Resale Radar at a University of Maryland hackathon in 2025, where it won **Best Financial Hack**.

## Overview

Resale Radar is a Java desktop application that helps sellers estimate a listing price using sold listings for similar items on Poshmark.

## Implementation

The application uses Playwright to automate a search for sold items, apply condition filters, and collect titles, original listing prices, and sold prices from up to 48 listings.

To calculate a recommended listing price, the program:

- Filters unusually high original and sold prices using the interquartile range (IQR).
- Uses merge sort to identify the highest-priced third of sold items.
- Averages the original listing prices of those items, excluding sales of $400 or more.

The JavaFX interface displays the recommended price and includes an optional scatter plot comparing original listing prices with sold prices.

The recommendation is an estimate based on the collected listings, not a guarantee of a sale or an optimal price.

## Running the Project

1. Open the repository as a Maven project in IntelliJ IDEA.
2. Use JDK 25, as specified in `pom.xml`, and load the Maven dependencies.
3. Run `Main.java` in `src/main/java/org/example/psh/`.
4. Enter an item name, select a condition, and click **Search**.

An internet connection and a working Playwright Chromium installation are required. The current version uses all conditions when **Used** is selected and **New With Tags** when **New** is selected. Restart the application between searches to avoid mixing results from previous searches.

## Built With

Java, JavaFX, Playwright, Maven, Scene Builder, and IntelliJ IDEA.

## Development

We built this project to learn about web automation, data analysis, and desktop application development. We used ChatGPT to troubleshoot errors and understand unfamiliar concepts during development.
