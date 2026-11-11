package in.rcard.jug.flights.stage;

/** Prints the elapsed time and the thread on each line. */
public final class Log {

  private static final long START = System.currentTimeMillis();

  private Log() {}

  public static void log(String message) {
    var thread = Thread.currentThread();
    var name = thread.isVirtual() && thread.getName().isEmpty()
        ? "virtual-" + thread.threadId()
        : thread.getName();
    System.out.printf("%6d ms [%-12s] %s%n", System.currentTimeMillis() - START, name, message);
  }
}
