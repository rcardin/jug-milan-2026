package in.rcard.jug.flights;

import java.util.List;

public class TripService {

  private final SearchForTripsPort searchForTripsPort;

  public TripService(SearchForTripsPort searchForTripsPort) {
    this.searchForTripsPort = searchForTripsPort;
  }

  public List<Trip> searchForTrips(Route route) {
    SearchForTripsPort.SearchResult result = searchForTripsPort.searchForTrips(route);
    if (result instanceof SearchForTripsPort.Found) {
      return ((SearchForTripsPort.Found) result).trips;
    } else if (result instanceof SearchForTripsPort.NoMatches) {
      return List.of();
    } else if (result instanceof SearchForTripsPort.TooBroad) {
      return List.of();
    } else {
      return List.of();
    }

  }
}
