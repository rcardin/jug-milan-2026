package in.rcard.jug.flights;

import static in.rcard.jug.flights.SearchForTripsPort.SearchResult.*;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.stream.Stream;

@SuppressWarnings("preview")
public class SearchForTripsRepository implements SearchForTripsPort {

  private record Airline(String value, Duration delay) {}

  private static final Airline RYANAIR = new Airline("Ryanair", Duration.ofSeconds(1));
  private static final Airline LUFTHANSA = new Airline("Lufthansa", Duration.ofSeconds(2));
  private static final Airline AIR_FRANCE = new Airline("Air France", Duration.ofSeconds(3));

  @Override
  public SearchResult searchForTrips(Route route) throws InterruptedException {

    try (var scope = StructuredTaskScope.open()) {
      var ryanairTask = scope.fork(() -> searchForTrips(RYANAIR));
      var lufthansaTask = scope.fork(() -> searchForTrips(LUFTHANSA));
      var airFranceTask = scope.fork(() -> searchForTrips(AIR_FRANCE));

      scope.join();

      return new Found(
          Stream.of(ryanairTask.get(), lufthansaTask.get(), airFranceTask.get())
              .flatMap(List::stream)
              .toList()); // Wait for all tasks to complete
    } catch (ExecutionException e) {
      return new UnexpectedError(
          "Something went wrong while searching for trips: " + e.getCause().getMessage());
    }

    //    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    //      List<Future<Trip>> futures =
    //          AVAILABLE_AIRLINES.values().stream()
    //              .map(duration ->
    //                  executor.submit(() -> {
    //                    delay(duration);
    //                    return new Trip();
    //                  }))
    //              .toList();
    //
    //      try {
    //        for (Future<Trip> futureTrip : futures) {
    //          futureTrip.get();
    //        }
    //      } catch (InterruptedException e) {
    //        // ???
    //        throw new RuntimeException(e);
    //      } catch (ExecutionException e) {
    //        new SearchResult.UnexpectedError(
    //            "Something went wrong while searching for trips: " + e.getMessage());
    //      }
    //    }
    //
    //    try {
    //      List<Trip> list = new ArrayList<>();
    //      for (Map.Entry<Airline, Duration> entry : AVAILABLE_AIRLINES.entrySet()) {
    //        delay(entry.getValue());
    //        Trip trip = new Trip();
    //        list.add(trip);
    //      }
    //      return new SearchResult.Found(list);
    //    } catch (InterruptedException e) {
    //      return new SearchResult.UnexpectedError(
    //          "Search for trips was interrupted: " + e.getMessage());
    //    }
  }

  private List<Trip> searchForTrips(Airline airline) {
    IO.println("Searching for trips with " + airline.value);
    delay(airline.delay);
    IO.println("Found trips with " + airline.value);
    return List.of(new Trip());
  }

  private void delay(Duration duration) {
    try {
      Thread.sleep(duration.toMillis());
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }
}
