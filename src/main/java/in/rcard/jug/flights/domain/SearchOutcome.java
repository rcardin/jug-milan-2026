package in.rcard.jug.flights.domain;

import in.rcard.jug.flights.domain.ProviderResponse.NoAnswer;
import in.rcard.jug.flights.domain.ProviderResponse.Offer;
import in.rcard.jug.flights.domain.ProviderResponse.SoldOut;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public sealed interface SearchOutcome {

  record BestOffer(Offer best, List<ProviderResponse> all) implements SearchOutcome {}

  record NoOffer(List<ProviderResponse> all) implements SearchOutcome {}

  static SearchOutcome of(List<ProviderResponse> responses) {
    return responses.stream()
        .flatMap(response -> switch (response) {
          case Offer offer -> Stream.of(offer);
          case SoldOut _, NoAnswer _ -> Stream.empty();
        })
        .min(Comparator.comparing(Offer::price))
        .<SearchOutcome>map(best -> new BestOffer(best, responses))
        .orElseGet(() -> new NoOffer(responses));
  }
}
