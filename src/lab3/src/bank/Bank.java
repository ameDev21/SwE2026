package src.bank;

import java.util.ArrayList;

import src.bank.handlers.InvalidTransferIdException;

/**
 * Bank (should be singleton??)
 */
public class Bank {
  public static ArrayList<Account> accounts = new ArrayList<>();

  // this has to be checked with debugger for array size and indeces correctness
  public Account openAccount(String owner, long initial_balance) {
    Bank.accounts.add(Bank.accounts.size(), new Account(owner, initial_balance));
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

  public static synchronized void transfer(int fromId, int toId, long amount) {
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
    // synchronized (from) {
    // from.withdraw(amount);
    // }
    // synchronized (to) {
    // to.deposit(amount);
    // }
    from.withdraw(amount);
    to.deposit(amount);
  }
}
