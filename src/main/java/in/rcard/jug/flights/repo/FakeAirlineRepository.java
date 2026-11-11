package in.rcard.jug.flights.repo;

import static in.rcard.jug.flights.stage.Log.log;

import in.rcard.jug.flights.domain.Airline;
import in.rcard.jug.flights.domain.Money;
import in.rcard.jug.flights.domain.ProviderResponse;
import in.rcard.jug.flights.domain.ProviderResponse.Offer;
import in.rcard.jug.flights.domain.ProviderResponse.SoldOut;
import in.rcard.jug.flights.domain.Route;
import in.rcard.jug.flights.port.FindOfferPort;
import java.time.Duration;

public class FakeAirlineRepository implements FindOfferPort {

  public enum Behavior { OFFER, SOLD_OUT, DOWN }

  private final Airline airline;
  private final Duration delay;
  private final Behavior behavior;
  private final Money price;

  public FakeAirlineRepository(String name, Duration delay, Behavior behavior, int euros) {
    this.airline = new Airline(name);
    this.delay = delay;
    this.behavior = behavior;
    this.price = new Money(euros);
  }

  @Override
  public Airline airline() {
    return airline;
  }

  @Override
  public ProviderResponse findOffer(Route route) throws InterruptedException {
    log("-> asking " + airline.name());
    try {
      Thread.sleep(delay);
    } catch (InterruptedException e) {
      log("XX " + airline.name() + " interrupted");
      throw e;
    }
    log("<- " + airline.name() + " answers: " + behavior);
    return switch (behavior) {
      case OFFER -> new Offer(airline, price);
      case SOLD_OUT -> new SoldOut(airline);
      case DOWN -> throw new IllegalStateException(airline.name() + " returned HTTP 503");
    };
  }
}
