package in.rcard.jug.flights.stage;

import static in.rcard.jug.flights.stage.Log.log;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Helpers for the demos. They are not part of the application. */
public final class Stage {

  private Stage() {}

  @FunctionalInterface
  public interface Request {
    void run() throws Exception;
  }

  /** Runs a request and prints its failure. Then it waits, to show the threads that are still alive. */
  public static void run(Request request) throws InterruptedException {
    try {
      request.run();
    } catch (Exception e) {
      log("!! the request failed");
      e.printStackTrace(System.out);
    }
    whoIsStillWorking();
  }

  /** Runs a request in its own thread and interrupts it when the user has no more patience. */
  public static void userGivesUpAfter(Duration patience, Request request)
      throws InterruptedException {
    var user = Thread.ofVirtual().name("user").start(() -> {
      try {
        request.run();
      } catch (InterruptedException e) {
        log("!! the request was cancelled");
      } catch (Exception e) {
        log("!! the request failed: " + e);
      }
    });
    Thread.sleep(patience);
    log("!! the user gives up");
    user.interrupt();
    user.join();
    whoIsStillWorking();
  }

  /** Prints a record in a form that the last row of the room can read. */
  public static void show(Object value) {
    if (!(value instanceof Record record)) {
      log(String.valueOf(value));
      return;
    }
    log(record.getClass().getSimpleName());
    for (var component : record.getClass().getRecordComponents()) {
      var items = read(record, component) instanceof List<?> list ? list : List.of(read(record, component));
      var label = String.format("  %-5s", component.getName());
      for (var item : items) {
        log(label + " " + compact(item));
        label = "       ";
      }
    }
  }

  private static String compact(Object value) {
    if (!(value instanceof Record record)) {
      return String.valueOf(value);
    }
    var components = record.getClass().getRecordComponents();
    var values = Stream.of(components).map(c -> compact(read(record, c))).collect(Collectors.joining(", "));
    return components.length == 1 && !(read(record, components[0]) instanceof Record)
        ? values
        : record.getClass().getSimpleName() + "(" + values + ")";
  }

  private static Object read(Record record, java.lang.reflect.RecordComponent component) {
    try {
      return component.getAccessor().invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static void whoIsStillWorking() throws InterruptedException {
    log("== the request is over. Is anybody still working?");
    Thread.sleep(Duration.ofSeconds(2));
    log("== end");
  }
}
