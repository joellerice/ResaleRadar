package org.example.psh;

import java.util.Collections;
import java.util.ArrayList;

public class Card {
    private String title;
    private int originalPrice;
    private int soldPrice;

    public Card(String t, int ogP, int soldP) {
        this.title = t;
        this.originalPrice = ogP;
        this.soldPrice = soldP;
    }

    public String getTitle() {
        return title;
    }

    public int getOriginalPrice() {
        return originalPrice;
    }

    public int getSoldPrice() {
        return soldPrice;
    }

    private static ArrayList<Card> removeOutliers(ArrayList<Card> cards)
    {
        if (cards == null || cards.size() < 4) {
            return cards;
        }

        // Build lists
        ArrayList<Integer> soldList = new ArrayList<>();
        ArrayList<Integer> ogList   = new ArrayList<>();

        for (Card c : cards) {
            soldList.add(c.getSoldPrice());
            ogList.add(c.getOriginalPrice());
        }

        Collections.sort(soldList);
        Collections.sort(ogList);

        int n = cards.size();

        // sold price quartiles
        int soldQ1 = soldList.get(n / 4);
        int soldQ3 = soldList.get((3 * n) / 4);
        int soldIQR = soldQ3 - soldQ1;
        int soldUpperCut = soldQ3 + (int)(1.5 * soldIQR);

        // original price quartiles
        int ogQ1 = ogList.get(n / 4);
        int ogQ3 = ogList.get((3 * n) / 4);
        int ogIQR = ogQ3 - ogQ1;
        int ogUpperCut = ogQ3 + (int)(1.5 * ogIQR);

        // filter both
        ArrayList<Card> filtered = new ArrayList<>();
        for (Card c : cards) {
            int sold = c.getSoldPrice();
            int og   = c.getOriginalPrice();

            boolean soldOK = sold >= 0 && sold <= soldUpperCut;
            boolean ogOK   = og >= 0 && og <= ogUpperCut;

            if (soldOK && ogOK) {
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
        int startIndex = (n * 2) / 3;
        int threshold = sortedSold.get(startIndex);

        int sumOriginal = 0;
        int count = 0;
        for (Card x : cleaned) {
            if (x.getSoldPrice() >= threshold && x.getSoldPrice() < 400) {
                sumOriginal += x.getOriginalPrice();
                count++;
            }
        }

        if (count == 0) return 0;
        return sumOriginal / count;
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
