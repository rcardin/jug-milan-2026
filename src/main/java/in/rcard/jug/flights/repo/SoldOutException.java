package in.rcard.jug.flights.repo;

import in.rcard.jug.flights.domain.Airline;

public class SoldOutException extends RuntimeException {

  public SoldOutException(Airline airline) {
    super(airline.name() + " has no seats");
  }
}
