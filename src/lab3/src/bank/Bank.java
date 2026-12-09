package bank;

import java.util.ArrayList;

import bank.handlers.IncorrectWithdrawAmount;
import bank.handlers.InsufficientFundsException;
import bank.handlers.InvalidTransferIdException;

/**
 * Bank (should be singleton??)
 */
public class Bank {
  private boolean open = true;
  public static ArrayList<Account> accounts = new ArrayList<>();

  // this has to be checked with debugger for array size and indeces correctness
  public Account openAccount(String owner, long initial_balance) {
    Bank.accounts.add(Bank.accounts.size(), new Account(owner, initial_balance, this));
    return Bank.accounts.get(Bank.accounts.size() - 1);
  }

  public Account getAccount(int id) {
    for (Account account : Bank.accounts) {
      if (account.getId() == id) {
        return account;
      }
    }
    return null;
  }

  public long totalMoney() {
    long sum = 0;
    for (Account account : accounts) {
      sum += account.getBalance();
    }
    return sum;
  }

  public void transfer(int fromId, int toId, long amount)
      throws InsufficientFundsException, IncorrectWithdrawAmount, InterruptedException {
    Account from = null;
    Account to = null;

    for (Account account : Bank.accounts) {
      if (account.getId() == fromId) {
        from = account;
      }
      if (account.getId() == toId) {
        to = account;
      }
    }
    if (from == null || to == null) {
      throw new InvalidTransferIdException("the account ids provided cannot be found");
    }

    if (from.getId() < to.getId()) {
      synchronized (from) {
        synchronized (to) {
          from.withdraw(amount);
          to.deposit(amount);
        }
      }
    } else {
      synchronized (to) {
        synchronized (from) {
          from.withdraw(amount);
          to.deposit(amount);
        }
      }
    }
  }

  public synchronized boolean isOpen() {
    return open;
  }

  public synchronized void close() {
    this.open = false;
  }

  public static ArrayList<Account> getAccounts() {
    return accounts;
  }

  public static void setAccounts(ArrayList<Account> accounts) {
    Bank.accounts = accounts;
  }
}
