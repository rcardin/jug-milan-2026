package in.rcard.jug.flights;

import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.repo.Scenarios;
import in.rcard.jug.flights.service.LegacySearchFlightsService;
import in.rcard.jug.flights.stage.Stage;
import java.time.Duration;

public class Main {

  static final Route MILAN_TOKYO = new Route("MXP", "NRT");

  public static void main(String[] args) throws Exception {
    var service = new LegacySearchFlightsService(Scenarios.oneDown());

    Stage.run(() -> service.search(MILAN_TOKYO));
    // Stage.userGivesUpAfter(Duration.ofMillis(250), () -> service.search(MILAN_TOKYO));
  }
}
