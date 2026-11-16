package in.rcard.jug.flights;

import in.rcard.jug.flights.Trip.Airline;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SearchForTripsRepository implements SearchForTripsPort {

  private static final Map<Airline, Duration> AVAILABLE_AIRLINES =
      Map.of(
          new Airline("Ryanair"), Duration.ofSeconds(1),
          new Airline("Lufthansa"), Duration.ofSeconds(2),
          new Airline("Air France"), Duration.ofSeconds(3),
          new Airline("KLM"), Duration.ofSeconds(4));

  @Override
  public SearchResult searchForTrips(Route route) {

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      List<Future<Trip>> futures =
          AVAILABLE_AIRLINES.values().stream()
              .map(duration ->
                  executor.submit(() -> {
                    delay(duration);
                    return new Trip();
                  }))
              .toList();

      try {
        for (Future<Trip> futureTrip : futures) {
          futureTrip.get();
        }
      } catch (InterruptedException e) {
        // ???
        throw new RuntimeException(e);
      } catch (ExecutionException e) {
        new SearchResult.UnexpectedError(
            "Something went wrong while searching for trips: " + e.getMessage());
      }
    }

    try {
      List<Trip> list = new ArrayList<>();
      for (Map.Entry<Airline, Duration> entry : AVAILABLE_AIRLINES.entrySet()) {
        delay(entry.getValue());
        Trip trip = new Trip();
        list.add(trip);
      }
      return new SearchResult.Found(list);
    } catch (InterruptedException e) {
      return new SearchResult.UnexpectedError(
          "Search for trips was interrupted: " + e.getMessage());
    }
  }

  private void delay(Duration duration) throws InterruptedException {
    Thread.sleep(duration.toMillis());
  }
}
