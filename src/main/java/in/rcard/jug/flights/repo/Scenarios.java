package in.rcard.jug.flights.repo;

import static in.rcard.jug.flights.repo.FakeAirlineRepository.Behavior.DOWN;
import static in.rcard.jug.flights.repo.FakeAirlineRepository.Behavior.OFFER;
import static in.rcard.jug.flights.repo.FakeAirlineRepository.Behavior.SOLD_OUT;

import in.rcard.jug.flights.port.FindOfferPort;
import java.time.Duration;
import java.util.List;

/** The five airlines, and what goes wrong with them. */
public final class Scenarios {

  private Scenarios() {}

  /** All the airlines answer in less than one second. */
  public static List<FindOfferPort> allGood() {
    return List.of(
        airline("ITA", 200, OFFER, 540),
        airline("Lufthansa", 400, OFFER, 610),
        airline("Ryanair", 300, SOLD_OUT, 0),
        airline("KLM", 600, OFFER, 495),
        airline("Emirates", 800, OFFER, 720));
  }

  /** Lufthansa fails after 300 ms. */
  public static List<FindOfferPort> oneDown() {
    return List.of(
        airline("ITA", 200, OFFER, 540),
        airline("Lufthansa", 300, DOWN, 0),
        airline("Ryanair", 300, SOLD_OUT, 0),
        airline("KLM", 600, OFFER, 495),
        airline("Emirates", 800, OFFER, 720));
  }

  /** KLM needs 30 seconds. */
  public static List<FindOfferPort> oneHangs() {
    return List.of(
        airline("ITA", 200, OFFER, 540),
        airline("Lufthansa", 400, OFFER, 610),
        airline("Ryanair", 300, SOLD_OUT, 0),
        airline("KLM", 30_000, OFFER, 495),
        airline("Emirates", 800, OFFER, 720));
  }

  /** Lufthansa fails and KLM needs 30 seconds. */
  public static List<FindOfferPort> oneDownAndOneHangs() {
    return List.of(
        airline("ITA", 200, OFFER, 540),
        airline("Lufthansa", 300, DOWN, 0),
        airline("Ryanair", 300, SOLD_OUT, 0),
        airline("KLM", 30_000, OFFER, 495),
        airline("Emirates", 800, OFFER, 720));
  }

  private static FindOfferPort airline(
      String name, long millis, FakeAirlineRepository.Behavior behavior, int euros) {
    return new FakeAirlineRepository(name, Duration.ofMillis(millis), behavior, euros);
  }
}
