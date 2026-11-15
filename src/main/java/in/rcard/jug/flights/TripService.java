package in.rcard.jug.flights;

import in.rcard.jug.flights.SearchForTripsPort.SearchResult;
import java.util.List;

public class TripService {

  private final SearchForTripsPort searchForTripsPort;

  public TripService(SearchForTripsPort searchForTripsPort) {
    this.searchForTripsPort = searchForTripsPort;
  }

  public List<Trip> searchForTrips(Route route) {
    SearchResult result = searchForTripsPort.searchForTrips(route);

    switch (result) {
      case SearchResult.Error error -> {}
      case SearchResult.Found(List<Trip> trips) -> {}
      case SearchResult.NoMatches noMatches -> {}
      case SearchResult.TooBroad(int estimatedTotalResults) -> {}
    }

    return List.of();
  }
}
