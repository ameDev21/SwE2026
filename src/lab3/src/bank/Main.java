package bank;

import java.util.ArrayList;
import java.util.List;

public class Main {
  public static void main(String[] args) throws InterruptedException {
    Bank bank = new Bank();
    /*
     * Customer customer1 = new Customer(bank.openAccount("alice", 10000000),
     * 10000);
     * System.out
     * .println("the first customer stars with: " +
     * customer1.getAccount().getBalance() + " and has account id = "
     * + customer1.getAccount().getId());
     * Customer customer2 = new Customer(bank.openAccount("bob", 10000000), 10000);
     * System.out.println("the second customer stars with: " +
     * customer2.getAccount().getBalance());
     * Auditor auditor = new Auditor(bank, bank.totalMoney());
     * List<Thread> FamilyMembers = new ArrayList<>();
     * Thread audit = new Thread(auditor);
     * audit.start();
     * for (int i = 0; i < 4; i++) {
     * FamilyMembers.add(new Thread(customer1, "" + (i))); // same Runnable, 4
     * System.out.println(
     * "adding thread " + FamilyMembers.get(i).getName() + " on customer: " +
     * customer1.getAccount().getOwner());
     * }
     * for (int i = 0; i < 4; i++) {
     * FamilyMembers.add(new Thread(customer2, "" + (i + 4))); // same Runnable, 4
     * System.out.println(
     * "adding thread " + FamilyMembers.get(i + 4).getName() + " on customer: " +
     * customer2.getAccount().getOwner());
     * }
     * for (Thread t : FamilyMembers) {
     * t.start();
     * }
     * for (Thread t : FamilyMembers) {
     * t.join();
     * }
     * System.out.println("the first customer ends with: " +
     * customer1.getAccount().getBalance());
     * System.out.println("the second customer ends with: " +
     * customer2.getAccount().getBalance());
     * audit.interrupt();
     * audit.join();
     */
    Customer customer = new Customer(bank.openAccount("bob", 10000000), 100);
    Thread employer = new Thread(customer, "Employer");
    Thread spender1 = new Thread(customer, "Spender1");
    Thread spender2 = new Thread(customer, "Spender2");
    Thread spender3 = new Thread(customer, "Spender3");
    Thread spender4 = new Thread(customer, "Spender4");
    employer.start();
    spender1.start();
    spender2.start();
    spender3.start();
    spender4.start();
    // the bank closes after 2 second
    Thread.sleep(2000);
    // bank closes
    bank.close();
    System.out.println("bank closed: " + !bank.isOpen());
    employer.join();
    Thread[] threads = new Thread[5];
    Thread.enumerate(threads);

    // interrupting the pending threads
    for (Thread t : threads) {
      if (t == null) {
        break;
      }
      if (t.getState() == Thread.State.WAITING) {
        System.out.println("the waiting threads are: " + t.getName());
        t.interrupt();
      }
    }
  }
}
