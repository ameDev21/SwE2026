package src.bank.handlers;

/**
 * Withdraw amount < 0
 */
public class IncorrectWithdrawAmount extends RuntimeException {
  public IncorrectWithdrawAmount(String msg) {
    super(msg);
  }
}
