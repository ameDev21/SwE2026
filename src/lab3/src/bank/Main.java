package src.bank;

// import java.lang.Thread.State;
import java.util.ArrayList;
import java.util.List;

public class Main {
  public static void main(String[] args) throws InterruptedException {
    Bank bank = new Bank();
    Customer customer1 = new Customer(bank.openAccount("alice", 1000000), 10000);
    Customer customer2 = new Customer(bank.openAccount("bob", 10000000), 10000);
    // List<Thread> FamilyMembers = new ArrayList<>();
    // for (int i = 0; i < 4; i++) {
    // FamilyMembers.add(new Thread(customer, "" + (i))); // same Runnable, 4
    // threads
    // System.out.println(FamilyMembers.get(i).getName());
    // }
    // for (Thread t : FamilyMembers) {
    // t.start();
    // }
    // for (Thread t : FamilyMembers) {
    // t.join();
    // }
    Thread tab = new Thread(customer1, "" + (0));
    Thread tba = new Thread(customer2, "" + (1));
    tab.start();
    tba.start();
    // System.out.println("final balance = " + bank.totalMoney() + " (expected =
    // 40000)");
  }
}
