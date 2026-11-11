package in.rcard.jug.flights.service;

import in.rcard.jug.flights.domain.Airline;
import in.rcard.jug.flights.domain.ProviderResponse;
import in.rcard.jug.flights.domain.ProviderResponse.NoAnswer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;

/** Changes the state of each subtask into a value of the model. It never fails. */
class CollectResponses
    implements Joiner<ProviderResponse, List<ProviderResponse>, RuntimeException> {

  private final List<Airline> airlines;
  private final List<Subtask<ProviderResponse>> subtasks = new ArrayList<>();

  /** The airlines must be in the same order as the calls to fork. */
  CollectResponses(List<Airline> airlines) {
    this.airlines = airlines;
  }

  @Override
  public boolean onFork(Subtask<ProviderResponse> subtask) {
    subtasks.add(subtask);
    return false;
  }

  @Override
  public List<ProviderResponse> result() {
    return responses();
  }

  @Override
  public List<ProviderResponse> timeout() {
    return responses();
  }

  private List<ProviderResponse> responses() {
    var responses = new ArrayList<ProviderResponse>();
    for (int i = 0; i < subtasks.size(); i++) {
      var subtask = subtasks.get(i);
      var airline = airlines.get(i);
      responses.add(switch (subtask.state()) {
        case SUCCESS -> subtask.get();
        case FAILED, UNAVAILABLE -> new NoAnswer(airline);
      });
    }
    return responses;
  }
}
