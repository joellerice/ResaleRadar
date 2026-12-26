package org.example.psh;

import com.microsoft.playwright.*;
import java.util.ArrayList;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PoshmarkScraper
{
    private Browser browser;
    private Page page;
    private ArrayList<Card> cards = new ArrayList<>();

    public ArrayList<Card> navigateToPage(String category, boolean isUsed, boolean showBrowser) {
        cards.clear();

        try (Playwright playwright = Playwright.create()) {
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(!showBrowser)
            );
            page = browser.newPage();

            // goes to poshmark url of item category
            String url = "https://poshmark.com/search?query=" +
                    URLEncoder.encode(category, StandardCharsets.UTF_8)
                            .replace("+", "%20");

            // select only sold listings
            url += "&availability=sold_out";

            // apply the selected item condition
            if(isUsed)
            {
                url += "&condition=ug&condition=uf&condition=uln";
            }
            else
            {
                url += "&condition=nwt";
            }

            page.navigate(url);
            System.out.println("Opened: " + url);

            // waits for page to load
            page.waitForTimeout(5000);

            scrapeCategory();
            browser.close();
        }

        return cards;
    }

    private void scrapeCategory()
    {
        page.waitForTimeout(5000);

        // scroll a few times so more sold listings load
        for(int i = 0; i < 5; i++)
        {
            page.mouse().wheel(0, 4000);
            page.waitForTimeout(800);
        }

        // grabs all listing cards
        Locator items = page.locator("div.tile-grid-redesign");
        page.waitForTimeout(7000);

        // limit the number of listings examined to 80
        int count = Math.min(items.count(), 80);

        for(int i = 0; i < count; i++)
        {
            Locator card = items.nth(i);
            String cardText = card.innerText();

            if(cardText.isBlank())
            {
                continue;
            }

            String[] lines = cardText.split("\\R");

            // only collect sold listings
            if(lines.length < 2 || !lines[0].trim().equalsIgnoreCase("SOLD"))
            {
                continue;
            }

            // collects the title of each item
            String title = lines[1].trim();

            // collects the displayed sold price
            for(String line : lines)
            {
                line = line.trim();

                if(line.matches("\\$[\\d,]+(\\.\\d{2})?"))
                {
                    String soldPrice = line.replace("$", "")
                            .replace(",", "");

                    int price = (int) Math.round(Double.parseDouble(soldPrice));

                    if(price > 0)
                    {
                        cards.add(new Card(title, price));
                        System.out.println(title + " " + price);
                    }

                    break;
                }
            }
        }

        System.out.println("Sold listings collected: " + cards.size());
    }
}