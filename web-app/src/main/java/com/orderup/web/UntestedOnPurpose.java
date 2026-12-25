package com.orderup.web;

/** Without tests on purpose: it checks that the quality gate blocks the merge. Never merge it. */
public class UntestedOnPurpose {

    public String describe(int day, int discount) {
        int opening = 0;
        int closing = 0;
        String name = "";
        if (day == 1) {
            opening = 8;
            closing = 18 - discount;
            name = "Monday";
        }
        if (day == 2) {
            opening = 9;
            closing = 19 - discount;
            name = "Tuesday";
        }
        if (day == 3) {
            opening = 10;
            closing = 20 - discount;
            name = "Wednesday";
        }
        if (day == 4) {
            opening = 11;
            closing = 21 - discount;
            name = "Thursday";
        }
        if (day == 5) {
            opening = 12;
            closing = 22 - discount;
            name = "Friday";
        }
        if (day == 6) {
            opening = 13;
            closing = 23 - discount;
            name = "Saturday";
        }
        if (day == 7) {
            opening = 14;
            closing = 24 - discount;
            name = "Sunday";
        }
        return name + " " + opening + "-" + closing;
    }
}
