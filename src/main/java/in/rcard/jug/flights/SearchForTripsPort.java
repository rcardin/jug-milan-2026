package in.rcard.jug.flights;

import static in.rcard.jug.flights.SearchForTripsPort.SearchResult.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface SearchForTripsPort {
  SearchResult searchForTrips(Route route) throws ExecutionException, InterruptedException;

  sealed interface SearchResult permits SearchResult.Error, Found, NoMatches, TooBroad {

    // Records are implicitly final, so we don't need to declare them as final
    record Found(List<Trip> trips) implements SearchResult {}

    record NoMatches() implements SearchResult {}

    record TooBroad(int estimatedTotalResults) implements SearchResult {}

    // A sealed extends the hierarchy
    sealed interface Error extends SearchResult {}

    record TimedOut() implements Error {}

    record UnexpectedError(String errorMessage) implements Error {}
  }

  //  class SearchResult {}
  //  class Found extends SearchResult {
  //    List<Trip> trips;
  //  }
  //  class NoMatches extends SearchResult {}
  //  class TooBroad extends SearchResult {
  //    int estimatedTotalResults;
  //  }
  //  class Error extends SearchResult {
  //    String errorMessage;
  //  }
  //  class TimedOut extends SearchResult {
  //    String errorMessage;
  //  }
  //
  ////  class SearchResult {
  ////    // FOUND, NO_MATCHES, TOO_BROAD, ERROR
  ////    private final String status;
  ////    private final List<Trip> trips; // If the status is ERROR or NO_MATCHES, this list will be
  // null
  ////    private final int estimatedTotalResults;
  ////
  ////    public SearchResult(String status, List<Trip> trips, int estimatedTotalResults) {
  ////      this.status = status;
  ////      this.trips = trips;
  ////      this.estimatedTotalResults = estimatedTotalResults;
  ////    }
  ////
  ////    public String getStatus() {
  ////      return status;
  ////    }
  ////
  ////    public List<Trip> getTrips() {
  ////      return trips;
  ////    }
  ////
  ////    public int getEstimatedTotalResults() {
  ////      return estimatedTotalResults;
  ////    }
  ////  }
}
