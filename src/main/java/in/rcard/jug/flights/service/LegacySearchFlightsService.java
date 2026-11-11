package in.rcard.jug.flights.service;

import static in.rcard.jug.flights.stage.Log.log;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.port.FindOfferPort;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** The code that we all wrote: one shared executor, one Future for each airline. */
public class LegacySearchFlightsService {

  private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
  private final List<FindOfferPort> providers;

  public LegacySearchFlightsService(List<FindOfferPort> providers) {
    this.providers = providers;
  }

  public void search(Route route) throws InterruptedException, ExecutionException {
    var futures = new ArrayList<Future<?>>();
    for (var provider : providers) {
      futures.add(executor.submit(() -> provider.findOffer(route)));
    }
    for (var future : futures) {
      log("got " + future.get());
    }
  }
}
