package org.example.psh;

import java.util.Collections;
import java.util.ArrayList;

public class Card {
    private String title;
    private int soldPrice;

    public Card(String t, int soldP) {
        this.title = t;
        this.soldPrice = soldP;
    }

    public int getSoldPrice() {
        return soldPrice;
    }

    public static ArrayList<Card> removeOutliers(ArrayList<Card> cards)
    {
        if (cards == null || cards.size() < 4) {
            return cards;
        }

        // build list of sold prices
        ArrayList<Integer> soldList = new ArrayList<>();

        for (Card c : cards) {
            soldList.add(c.getSoldPrice());
        }

        Collections.sort(soldList);

        int n = cards.size();

        // sold price quartiles
        int soldQ1 = soldList.get(n / 4);
        int soldQ3 = soldList.get((3 * n) / 4);
        int soldIQR = soldQ3 - soldQ1;
        double soldUpperCut = soldQ3 + 1.5 * soldIQR;
        double soldLowerCut = soldQ1 - 1.5 * soldIQR;

        // filter outliers
        ArrayList<Card> filtered = new ArrayList<>();
        for (Card c : cards) {
            int sold = c.getSoldPrice();

            boolean soldOK = sold > 0 &&
                    sold <= soldUpperCut &&
                    sold >= soldLowerCut;

            if (soldOK) {
                filtered.add(c);
            }
        }

        return filtered;
    }

    public static int calculatePrice(ArrayList<Card> arg) {
        if (arg == null || arg.isEmpty()) {
            return 0;
        }

        ArrayList<Card> cleaned = removeOutliers(arg);
        if (cleaned.isEmpty()) {
            return 0;
        }

        ArrayList<Integer> soldList = new ArrayList<>();
        for (Card x : cleaned) {
            soldList.add(x.getSoldPrice());
        }

        ArrayList<Integer> sortedSold = mergeSort(soldList);
        int n = sortedSold.size();

        double bestScore = -1;
        int bestPrice = 0;

        for(int i = 0; i < n; i++)
        {
            // skip duplicate prices
            if(i > 0 && sortedSold.get(i).equals(sortedSold.get(i - 1)))
            {
                continue;
            }

            int price = sortedSold.get(i);

            // balance price with the proportion of sales at or above it
            double score = price * ((double)(n - i) / n);

            if(score >= bestScore)
            {
                bestScore = score;
                bestPrice = price;
            }
        }

        return bestPrice;
    }

    public static ArrayList<Integer> mergeSort(ArrayList<Integer> arr) {
        if (arr.size() <= 1)
            return arr;

        int middle = arr.size() / 2;

        ArrayList<Integer> left = new ArrayList<>(arr.subList(0, middle));
        ArrayList<Integer> right = new ArrayList<>(arr.subList(middle, arr.size()));

        left = mergeSort(left);
        right = mergeSort(right);

        return merge(left, right);
    }

    public static ArrayList<Integer> merge(ArrayList<Integer> left, ArrayList<Integer> right) {
        ArrayList<Integer> result = new ArrayList<>();
        int l = 0;
        int r = 0;

        while (l < left.size() && r < right.size()) {
            if (left.get(l) <= right.get(r)) {
                result.add(left.get(l));
                l++;
            } else {
                result.add(right.get(r));
                r++;
            }
        }

        while (l < left.size()) {
            result.add(left.get(l));
            l++;
        }

        while (r < right.size()) {
            result.add(right.get(r));
            r++;
        }

        return result;
    }
}