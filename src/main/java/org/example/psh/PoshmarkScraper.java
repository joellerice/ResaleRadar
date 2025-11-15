package org.example.psh;
import com.microsoft.playwright.*;

public class PoshmarkScraper
{
    private static Browser browser;
    private static Page page;

    public void navigateToPage(String category) {
        try (Playwright playwright = Playwright.create()) {
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
            page = browser.newPage();

            // goes to poshmark url of item category
            String url = "https://poshmark.com/search?query=" + category.replace(" ", "%20");

            page.navigate(url);
            System.out.println("Opened: " + url);
            System.out.println("Page title: " + page.title());

            // waits four seconds (page to load, look human)
            page.waitForTimeout(4000);

            // selects sold to give us the page with the info we actually need
            page.locator("text=Sold Items").click();
            page.waitForTimeout(4000);

            scrapeCategory();

        }
    }

    public int scrapeCategory()
    {
        // Wait until at least ONE listing loads
        page.waitForSelector("div.card");

        // Grab all listing links
        Locator items = page.locator("div.card");
        // Use up to 48 listings safely
        int count = Math.min(items.count(), 48);

        for (int i = 0; i < count; i++) {

            Locator card = items.nth(i);

            // TITLE
            String title = card.locator("a.tile__covershot img").getAttribute("alt");
            // PRICES
            Locator prices = card.locator("text=$");
            int priceCount = prices.count();

            String originalPrice;
            String soldPrice;

            if (priceCount >= 2) {
                originalPrice = prices.nth(0).innerText();
                soldPrice = prices.nth(1).innerText();
            } else if (priceCount == 1) {
                // If only one price exists, use it for both
                originalPrice = prices.nth(0).innerText();
                soldPrice = originalPrice;
            } else {
                originalPrice = "N/A";
                soldPrice = "N/A";
            }

            System.out.println(title + " | orig: " + originalPrice + " | sold: " + soldPrice);
        }

        page.waitForTimeout(100000); // so you can view the page before close
        browser.close();

        return 1;
    }
}
