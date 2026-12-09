package bank;

import java.util.Random;

public class Auditor implements Runnable {
  private Bank bank;
  private long totalMoney;
  private int accountCount = 2;

  Auditor(Bank bank, long total_money) {
    this.bank = bank;
    this.totalMoney = total_money;
  }

  public Bank getBank() {
    return bank;
  }

  public long getTotalMoney() {
    return this.bank.totalMoney();
  }

  private void lockAllFrom(int id) {
    if (id > this.accountCount - 1) {
      long totalMoneyCheck = this.getTotalMoney();
      if (totalMoneyCheck != totalMoney) {
        System.out.println("the total money in the bank has changed: " + totalMoneyCheck);
      }
      return;
    }
    synchronized (this.bank.getAccount(id)) {
      lockAllFrom(id + 1);
    }
  }

  @Override
  public void run() {
    totalMoney = this.getTotalMoney();
    while (!Thread.currentThread().isInterrupted()) {
      this.lockAllFrom(0);
      try {
        // i check the total money every 8 milliseconds
        Thread.sleep(8);
      } catch (InterruptedException e) {
        return;
      }
    }
  }
}
