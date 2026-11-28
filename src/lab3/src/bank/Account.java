package src.bank;

import src.bank.handlers.IncorrectDepositAmount;
import src.bank.handlers.IncorrectWithdrawAmount;
import src.bank.handlers.InsufficientFundsException;

public class Account {
  private static int id_counter = 0;
  private int id;
  private String owner;
  private long balance;

  public Account(String owner, long balance) {
    this.id = Account.id_counter;
    Account.id_counter++;
    this.owner = owner;
    this.balance = balance;
  }

  public synchronized void deposit(long amount) throws IncorrectDepositAmount {
    if (amount > 0) {
      this.balance += amount;
    } else {
      throw new IncorrectDepositAmount("the deposit amount cannot be negative");
    }
  }

  public synchronized void withdraw(long amount) throws InsufficientFundsException, IncorrectWithdrawAmount {
    if (amount < 0)
      throw new IncorrectWithdrawAmount("withdraw amount cannot be less than zero\n");
    if (amount < this.getBalance()) {
      this.balance -= amount;
    } else {
      throw new InsufficientFundsException("Withdrawal amount exteeds avaliable funds \n");
    }
  }

  public synchronized long getBalance() {
    return this.balance;
  }

  public int getId() {
    return id;
  }

  public String getOwner() {
    return owner;
  }

}
