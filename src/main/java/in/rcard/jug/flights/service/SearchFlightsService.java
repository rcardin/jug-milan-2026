package in.rcard.jug.flights.service;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.domain.SearchOutcome;
import in.rcard.jug.flights.port.FindOfferPort;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

public class SearchFlightsService implements SearchFlightsUseCase {

  private final List<FindOfferPort> providers;

  public SearchFlightsService(List<FindOfferPort> providers) {
    this.providers = providers;
  }

  @Override
  public SearchOutcome search(Route route) throws InterruptedException, ExecutionException {
    try (var scope = StructuredTaskScope.open()) {
      var subtasks = providers.stream()
          .map(provider -> scope.fork(() -> provider.findOffer(route)))
          .toList();

      scope.join();

      var responses = subtasks.stream().map(Subtask::get).toList();
      return SearchOutcome.of(responses);
    }
  }
}
