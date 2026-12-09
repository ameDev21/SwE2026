package bank;

import java.util.Random;

import bank.handlers.IncorrectDepositAmount;
import bank.handlers.IncorrectWithdrawAmount;
import bank.handlers.InsufficientFundsException;

public class Customer implements Runnable {
  private Account account;
  private int number_operations;

  Customer(Account account, int number_operations) {
    this.account = account;
    this.number_operations = number_operations;
  }

  public Account getAccount() {
    return account;
  }

  public int getNumber_operations() {
    return number_operations;
  }

  @Override
  public void run() {
    Random amount;
    long value;
    while (this.getAccount().getBank().isOpen()) {
      amount = new Random();
      value = amount.nextLong() % 1000;
      value = (value < 0) ? -1 * value : value;
      if (Thread.currentThread().getName().equals("Employer")) {
        try {
          // **old time-deposit structure**
          // Thread.sleep(200);
          this.account.deposit(value);
        } catch (InsufficientFundsException | IncorrectWithdrawAmount | InterruptedException e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
      } else {
        try {
          this.account.withdraw(value);
        } catch (IncorrectDepositAmount | InterruptedException e) {
          // TODO Auto-generated catch block
          System.out.println("the waiting thread: " + Thread.currentThread().getName() + " has been terminated");
        }
      }
      // System.out.println("deposit/withdraw of " + value + " from : " +
      // Thread.currentThread().getName());
    }
    if (Thread.currentThread().getName().equals("Employer")) {
      System.out.println("employer has ended the deposits; bank: " + this.getAccount().getBank().isOpen());
    }
  }
}
