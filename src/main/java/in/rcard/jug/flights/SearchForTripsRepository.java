package in.rcard.jug.flights;

import in.rcard.jug.flights.Trip.Airline;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SearchForTripsRepository implements SearchForTripsPort {

  private static final Map<Airline, Duration> AVAILABLE_AIRLINES =
      Map.of(
          new Airline("Ryanair"), Duration.ofSeconds(1),
          new Airline("Lufthansa"), Duration.ofSeconds(2),
          new Airline("Air France"), Duration.ofSeconds(3),
          new Airline("KLM"), Duration.ofSeconds(4));

  @Override
  public SearchResult searchForTrips(Route route) {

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
