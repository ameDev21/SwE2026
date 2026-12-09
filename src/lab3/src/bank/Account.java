package bank;

import bank.handlers.IncorrectDepositAmount;
import bank.handlers.IncorrectWithdrawAmount;
import bank.handlers.InsufficientFundsException;

public class Account {
  private static int id_counter = 0;
  private int id;
  private String owner;
  private long balance;
  private Bank bank;

  public Account(String owner, long balance, Bank bank) {
    this.id = Account.id_counter;
    Account.id_counter++;
    this.owner = owner;
    this.balance = balance;
    this.bank = bank;
  }

  public synchronized void deposit(long amount) throws IncorrectDepositAmount, InterruptedException {
    if (amount >= 0) {
      this.balance += amount;
      this.notifyAll();
    } else {
      throw new IncorrectDepositAmount("the deposit amount cannot be negative");
    }
  }

  public synchronized void withdrawBlocking(long amount) throws InterruptedException {
    while (amount > this.getBalance()) {
      // insert thread into the waiting
      // set of the account's instance that
      // is working on
      wait();
    }
  }

  public synchronized void withdraw(long amount)
      throws InsufficientFundsException, IncorrectWithdrawAmount, InterruptedException {
    if (amount < 0)
      throw new IncorrectWithdrawAmount("withdraw amount cannot be less than zero\n");
    if (amount < this.getBalance()) {
      this.balance -= amount;
    } else {
      withdrawBlocking(amount);
      this.balance -= amount;
      if (this.balance < 0)
        throw new IncorrectWithdrawAmount("the balance is negative, after an incorrect withdraw of " + amount);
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

  public Bank getBank() {
    return bank;
  }

}
