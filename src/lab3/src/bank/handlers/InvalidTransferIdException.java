package src.bank.handlers;

/**
 * InsufficientFundsException
 */
public class InvalidTransferIdException extends RuntimeException {
  public InvalidTransferIdException(String msg) {
    super(msg);
  }
}
