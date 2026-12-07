/**
 * Contract for anything that can produce a text summary of itself.
 * Implemented by BaccaratRound and RoundHistory.
 */
public interface Reportable {
    String generateReport();
}
