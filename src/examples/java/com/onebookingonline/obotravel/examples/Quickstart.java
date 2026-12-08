package com.onebookingonline.obotravel.examples;

import com.onebookingonline.obotravel.OboTravelClient;
import com.onebookingonline.obotravel.args.FindCheapestWeekendsArgs;
import com.onebookingonline.obotravel.args.SearchDestinationsArgs;
import com.onebookingonline.obotravel.model.DestinationCandidate;
import com.onebookingonline.obotravel.model.DestinationSearch;
import com.onebookingonline.obotravel.model.Weekend;
import com.onebookingonline.obotravel.model.Weekends;
import java.io.PrintStream;
import java.util.List;

/**
 * Finds Lisbon and its lowest priced upcoming weekends. Both calls are
 * catalogue tools: they answer from data the site already holds and do not
 * run a live price search.
 *
 * <p>Usage: {@code Quickstart [--base-url URL]}. The tests run it against the
 * in-repo mock server.
 */
public final class Quickstart {
    private Quickstart() {
    }

    public static void main(String[] args) {
        run(args, System.out);
    }

    public static void run(String[] args, PrintStream out) {
        String baseUrl = OboTravelClient.DEFAULT_BASE_URL;
        if (args.length == 2 && args[0].equals("--base-url")) {
            baseUrl = args[1];
        }
        OboTravelClient client = OboTravelClient.builder().baseUrl(baseUrl).build();

        DestinationSearch places = client.searchDestinations(
                SearchDestinationsArgs.builder().query("Lisbon").build());
        List<DestinationCandidate> candidates = places.candidates() == null ? List.of() : places.candidates();
        if (candidates.isEmpty()) {
            out.println("No place found.");
            return;
        }
        DestinationCandidate place = candidates.get(0);
        out.println(place.name() + " " + place.destinationId());

        Weekends found = client.findCheapestWeekends(FindCheapestWeekendsArgs.builder()
                .destinationId(place.destinationId()).weeks(8).build());
        for (Weekend w : found.weekends() == null ? List.<Weekend>of() : found.weekends()) {
            // Indicative totals from tracked prices: confirm with searchHotels.
            out.println(w.checkIn() + " to " + w.checkOut() + " " + (w.price() == null ? "" : w.price().text()));
        }
    }
}
