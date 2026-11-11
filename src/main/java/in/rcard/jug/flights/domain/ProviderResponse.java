package in.rcard.jug.flights.domain;

public sealed interface ProviderResponse {

  record Offer(Airline airline, Money price) implements ProviderResponse {}

  record SoldOut(Airline airline) implements ProviderResponse {}

  record NoAnswer(Airline airline) implements ProviderResponse {}
}
