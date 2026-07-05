package org.example.psh;
import com.microsoft.playwright.*;
import java.util.ArrayList;

public class PoshmarkScraper
{
    private Browser browser;
    private Page page;
    private ArrayList<Card> cards = new ArrayList<>();
    private int recommendedPrice = 0;

    public ArrayList<Card> navigateToPage(String category, boolean isUsed, boolean showBrowser) {
        cards.clear();
        recommendedPrice = 0;
        try (Playwright playwright = Playwright.create()) {
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(!showBrowser)
            );
            page = browser.newPage();

            // goes to poshmark url of item category
            String url = "https://poshmark.com/search?query=" + category.replace(" ", "%20");

            page.navigate(url);
            System.out.println("Opened: " + url);
            System.out.println("Page title: " + page.title());

            // waits for page to load
            page.waitForTimeout(5000);

            // selects sold to give us the page with the info we actually need
            page.locator("text=Sold Items").click();
            page.waitForTimeout(7000);

            // applies isUsed boolean
            if (isUsed)
            {
                page.locator("text=All Conditions").click();
                page.waitForTimeout(7000);
            }
            else
            {
                page.locator("text=New With Tags").click();
                page.waitForTimeout(7000);
                System.out.println("URL after condition click: " + page.url());
            }

            scrapeCategory(isUsed);
        }
        return cards;
    }

    public int getRecommendedPrice()
    {
        return recommendedPrice;
    }

    public int scrapeCategory(boolean isUsed)
    {
        page.waitForTimeout(5000);
        // scroll a few times so more sold listings load
        for (int i = 0; i < 5; i++)
        {
            page.mouse().wheel(0, 4000);
            page.waitForTimeout(800);
        }

        // grabs all listing links
        Locator items = page.locator("div.tile-grid-redesign");
        page.waitForTimeout(7000);

        //  UP TO 48 listings (1 page, #safeguard)
        int count = Math.min(items.count(), 80);

        System.out.println("items.count(): " + items.count());
        System.out.println("loop count: " + count);
        System.out.println("cards added: " + cards.size());

        for (int i = 0; i < count; i++)
        {
            Locator card = items.nth(i);

            System.out.println("CARD:");
            System.out.println(card.innerText());
            System.out.println("----------------");

            String cardText = card.innerText();

            // collects the title of 48 items
            String title = card.locator("a.tile__covershot img").getAttribute("alt");

            // to collect their og and sold price...
            Locator prices = card.locator("text=$");
            int priceCount = prices.count();

            String originalPrice;
            String soldPrice;

            if (priceCount >= 2) // if initial vs sold are the same
            {
                originalPrice = prices.nth(0).innerText().replaceAll("\\D", "");
                soldPrice    = prices.nth(1).innerText().replaceAll("\\D", "");
            }
            else if (priceCount == 1) // if they're different
            {
                // if only one price exists, use it for both
                originalPrice = prices.nth(0).innerText().replaceAll("\\D", "");
                soldPrice = originalPrice;
            }
            else // else for safeguard
            {
                continue;
            }
            cards.add(new Card(title, Integer.parseInt(originalPrice), Integer.parseInt(soldPrice)));
            //System.out.println(title + " " + originalPrice + " " + soldPrice);
        }
        browser.close();
        recommendedPrice = Card.calculatePrice(cards);
        return recommendedPrice;    }
}
