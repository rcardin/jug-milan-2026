package in.rcard.jug.flights.service;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.domain.SearchOutcome;

public interface SearchFlightsUseCase {

  SearchOutcome search(Route route) throws InterruptedException;
}
