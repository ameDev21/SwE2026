package src.bank;

import java.util.Random;

public class Customer implements Runnable {
  private Account account;
  private int number_operations;

  Customer(Account account, int number_operations) {
    this.account = account;
    this.number_operations = number_operations;
  }

  @Override
  public void run() {
    int ab = (account.getId() == 0) ? 0 : 1;
    for (int i = 0; i < Integer.MAX_VALUE; i++) {
      try {
        Bank.transfer(ab, (ab == 1) ? 0 : 1, 1);
      } catch (Exception e) {
        continue;
      }
    }

    // Random amount;
    // int value;
    // for (int i = 0; i < this.number_operations; i++) {
    /*
     * amount = new Random();
     * value = amount.nextInt();
     * if (value < 0) {
     * value *= -1;
     * }
     */
    // if ((Thread.currentThread().getName().hashCode() - 24) % 2 == 0) {
    // this.account.deposit(1);
    // } else {
    // this.account.withdraw(1);
    // }
    // System.out.println("deposit of " + value + " from : " +
    // Thread.currentThread().getName());
  }
}
