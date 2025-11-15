package org.example.psh;

public class Driver
{
    public static void main(String[] args)
    {
        PoshmarkScraper scraper = new PoshmarkScraper();
        scraper.navigateToPage("prom dress");
    }
}
