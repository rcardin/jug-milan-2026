package in.rcard.jug.flights.domain;

public record Money(int euros) implements Comparable<Money> {

  @Override
  public int compareTo(Money other) {
    return Integer.compare(euros, other.euros);
  }
}
