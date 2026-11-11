package in.rcard.jug.flights;

import static in.rcard.jug.flights.stage.Stage.show;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.repo.Scenarios;
import in.rcard.jug.flights.service.SearchFlightsService;
import in.rcard.jug.flights.stage.Stage;
import java.time.Duration;

public class Main {

  static final Route MILAN_TOKYO = new Route("MXP", "NRT");

  public static void main(String[] args) throws Exception {
    var service = new SearchFlightsService(Scenarios.oneDownAndOneHangs(), Duration.ofSeconds(1));

    Stage.run(() -> show(service.search(MILAN_TOKYO)));
    // Stage.userGivesUpAfter(Duration.ofMillis(250), () -> show(service.search(MILAN_TOKYO)));
  }
}
