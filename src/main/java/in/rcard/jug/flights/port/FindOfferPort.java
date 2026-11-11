package in.rcard.jug.flights.port;

import in.rcard.jug.flights.domain.Airline;
import in.rcard.jug.flights.domain.Money;
import in.rcard.jug.flights.domain.Route;

public interface FindOfferPort {

  Airline airline();

  Money findOffer(Route route) throws InterruptedException;
}
