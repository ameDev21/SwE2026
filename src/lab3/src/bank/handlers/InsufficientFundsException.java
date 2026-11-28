package src.bank.handlers;

/**
 * InsufficientFundsException
 */
public class InsufficientFundsException extends RuntimeException {
  public InsufficientFundsException(String msg) {
    super(msg);
  }
}
