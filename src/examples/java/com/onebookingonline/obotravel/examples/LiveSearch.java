// Run this by hand only: it is a live price search and counts against the live limits
package com.onebookingonline.obotravel.examples;

import com.onebookingonline.obotravel.OboTravelClient;
import com.onebookingonline.obotravel.OboTravelException;
import com.onebookingonline.obotravel.args.SearchHotelsArgs;
import com.onebookingonline.obotravel.model.HotelResult;
import com.onebookingonline.obotravel.model.HotelSearch;

/**
 * One live hotel search, one page of results.
 *
 * <p>Usage: {@code LiveSearch DESTINATION CHECK_IN CHECK_OUT}, dates as
 * YYYY-MM-DD, for example {@code LiveSearch Lisbon 2027-05-12 2027-05-15}.
 * It sends exactly one request. It is compiled by the build and never run by
 * the tests.
 */
public final class LiveSearch {
    private LiveSearch() {
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("usage: LiveSearch DESTINATION CHECK_IN CHECK_OUT");
            System.exit(2);
        }
        OboTravelClient client = OboTravelClient.create();
        try {
            HotelSearch found = client.searchHotels(SearchHotelsArgs.builder()
                    .destination(args[0]).checkIn(args[1]).checkOut(args[2]).adults(2).limit(5).build());
            if (found.results() != null) {
                for (HotelResult hotel : found.results()) {
                    String price = hotel.price() == null ? "" : hotel.price().text();
                    System.out.println(hotel.name() + "  " + price + "  " + hotel.bookingUrl());
                }
            }
        } catch (OboTravelException e) {
            System.err.println(e.code() + ": " + e.getMessage()
                    + (e.isRetryable() ? " (a later call may succeed)" : ""));
            System.exit(1);
        }
    }
}
