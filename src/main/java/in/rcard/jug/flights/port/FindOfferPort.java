package in.rcard.jug.flights.port;

import in.rcard.jug.flights.domain.Airline;
import in.rcard.jug.flights.domain.ProviderResponse;
import in.rcard.jug.flights.domain.Route;

public interface FindOfferPort {

  Airline airline();

  ProviderResponse findOffer(Route route) throws InterruptedException;
}
