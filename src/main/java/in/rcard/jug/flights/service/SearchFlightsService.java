package in.rcard.jug.flights.service;

import in.rcard.jug.flights.domain.Money;
import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.domain.SearchOutcome;
import in.rcard.jug.flights.port.FindOfferPort;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;

public class SearchFlightsService implements SearchFlightsUseCase {

  private static final Money GOOD_ENOUGH = new Money(500);

  private final List<FindOfferPort> providers;
  private final Duration timeout;

  public SearchFlightsService(List<FindOfferPort> providers, Duration timeout) {
    this.providers = providers;
    this.timeout = timeout;
  }

  @Override
  public SearchOutcome search(Route route) throws InterruptedException {
    var airlines = providers.stream().map(FindOfferPort::airline).toList();

    try (var scope = StructuredTaskScope.open(
        new CollectResponses(airlines, GOOD_ENOUGH),
        config -> config.withName("flight-search").withTimeout(timeout))) {

      providers.forEach(provider -> scope.fork(() -> provider.findOffer(route)));

      return SearchOutcome.of(scope.join());
    }
  }
}
