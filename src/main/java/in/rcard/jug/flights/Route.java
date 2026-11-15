package in.rcard.jug.flights;

import java.time.OffsetDateTime;
import java.util.Objects;

// PRODUCT TYPE
// |Route| = |Origin| x |Destination| x |DepartureDate| x |ReturnDate| x |Adults| x |Children|
// It's an AND: A Route is an Origin AND a Destination AND a DepartureDate AND a ReturnDate AND Adults AND Children
public record Route(
    Origin origin,
    Destination destination,
    DepartureDate departureDate,
    ReturnDate returnDate,
    Adults adults,
    Children children) {

  record Origin(String value) {
    public Origin {
      Objects.requireNonNull(value, "Origin cannot be null"); // Exceptions, really?
    }
  }

  record Destination(String value) {}

  record DepartureDate(OffsetDateTime value) {}

  record ReturnDate(OffsetDateTime value) {}

  record Adults(int value) {}

  record Children(int value) {}
}
