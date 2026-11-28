
package src.bank.handlers;

/**
 * InsufficientFundsException
 */
public class IncorrectDepositAmount extends RuntimeException {
  public IncorrectDepositAmount(String msg) {
    super(msg);
  }
}
