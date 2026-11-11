package in.rcard.jug.flights.service;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.domain.SearchOutcome;
import java.util.concurrent.ExecutionException;

public interface SearchFlightsUseCase {

  SearchOutcome search(Route route) throws InterruptedException, ExecutionException;
}
