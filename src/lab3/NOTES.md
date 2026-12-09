# Lab 3 — ConcurrentBank: Notes

> Author: _your name_
> Last update: _date_

## Environment

Concurrency results depend on the machine, so record it once here.

| | |
|---|---|
| OS | Arch Linux |
| Java version (`java -version`) | |
| CPU cores (`nproc`) | |

---

## How to read these notes

Each step uses the same structure:

1. **Expected** — what I *thought* would happen, written **before** running the code
2. **Observed** — what actually happened (output, numbers, screenshots)
3. **Why** — the explanation, using the terms from the notes (monitor, data race, happens-before, …)
4. **Fix** — what I changed and why it works (if there was a bug)
5. **Questions** — answers to the questions in the README

---

## Step 0 — The single-threaded bank

### Design decisions
- Money as `long` cents instead of `double` because: for exact decimal precision for binary rappresentation of decimal numbers like 0.10. 
- `InsufficientFundsException` is **checked / unchecked** because: unchecked, we think the 
caller made a wrong call since it could check if the amount in the account is not enough.
- Composition vs aggregation between `Bank` and `Account`: …

### Questions
**Q1. Would aggregation make sense instead of composition?**
Not really, does not have much sense to have the 
possiblity of creating an account without it being associated with 
a (or THE) bank.
…

---
## Step 1 — First threads

### Expected
…

### Observed
Output with `start()`:
```
deposit of 739616656 from : customer-lucifer
deposit of 495767153 from : customer-bob
deposit of 691413167 from : customer-alice
deposit of 1564219668 from : customer-lucifer
deposit of 1676060127 from : customer-bob
deposit of 2004228187 from : customer-alice
deposit of 703118731 from : customer-lucifer
deposit of 64457366 from : customer-bob
deposit of 1171393783 from : customer-alice
deposit of 493637867 from : customer-lucifer
deposit of 622755179 from : customer-alice
deposit of 2024242680 from : customer-bob
deposit of 1992516708 from : customer-lucifer
deposit of 1648771043 from : customer-alice
deposit of 1579840254 from : customer-bob
```

Output with `run()`:
```
deposit of 1691329746 from : main
deposit of 1033215171 from : main
deposit of 74777459 from : main
deposit of 1887757534 from : main
deposit of 324691867 from : main
deposit of 259915054 from : main
deposit of 1349782006 from : main
deposit of 1237043318 from : main
deposit of 1388695057 from : main
deposit of 833215342 from : main
deposit of 1793502455 from : main
deposit of 1606951672 from : main
deposit of 2077582455 from : main
deposit of 262525572 from : main
deposit of 957784677 from : main
```

| Version | Total time (ms) | Executing thread(s) |
|---------|-----------------|---------------------|
| `start()` | 1 (fake)      | 3                   |
| `run()` | 164             | 1                   |

### Why
the start() method starts 3 separate threads, that do the 
operations (in this case they are atomic since every thread handles one 
account), but of course the total time (as mesured) is fake 
since is printed from the main thread that continues the execution 
not caring that the 3 threads are doing the operations on the accounts.  
Instead the run() method simply uses the main thread for executing the run() block 
of each customer, therefore not altering the total execution time.

### Questions
**Q1. Why prefer `Runnable` over extending `Thread`?**
Extenting thread implies that the classes inherites all the 
methods (most of them useless) of the Thread class, also it means  
that the class wont be able to inherite from any other classes since 
in java only one inheritence is possible

**Q2. Is the order of the lines always the same over 5 runs? Why?**
with the start() method no, with the run() method yes.

---

## Step 2 — `join()`

### Expected
…

### Observed
| Run | Total WITHOUT `join()` | Total WITH `join()` |
|-----|------------------------|---------------------|
| 1 | | 0                      | 0 
| 2 | | 2263643213             | 1656892998
| 3 | | 0                      | 0 

States seen with `getState()`:

| Moment | State |
|--------|-------|
| before `start()` | NEW |
| while sleeping | TIMED_WAITING|
| after `join()` | TERMINATED|

### Why
…

### Questions
**Q1. Why is the total wrong without `join()`?**
Actually it is random with both the join() and without the join() since 
I print the total money **immediately** after i started the thread could happen 
that the main thread prints the total after some of the customer 
threads have already added something to the account or viceversa.

**Q2. How does "all actions of a thread happen-before the return of `join()`" guarantee visibility?**
When the thread joins all of his action are terminated, since the run() method has returned, so all the 
deposit are in a happen-before relationship with the (hypotetical) printing of the total amount that 
I do after every join has returned to the main thread. Futhermore we could 
say that all the actions performed by the threads are visibile from the moment i print the total amount.

## Step 3 — Race condition 💥

### Expected
…

### Observed
Expected final balance: `40000`

| Run | Actual balance | Lost updates |
|-----|----------------|--------------|
| 1 | | 1223           | 40000 - 1223
| 2 | | 917            | 40000 - 917 
| 3 | | 6578           | 40000 - 6578

Mixed deposits and withdrawals, anything "impossible"?
The final amount is wrong for sure, and the final balance 
can be over the value it started, this may happen for two 
reasons: 
    1) race condition onto the customer.account.balance variable, so 
    it may happen that as a thread deposit one before updating the variable 
    another thread withdraws one, so the first one that updates the 
    variable wins, making the other update not seeable (no happen-before relationship)

    2) the main thread reaches the print point before each thread finished its job, i could 
    check this just by adding a for that joins every thread before printing the 
    totalmoney in the bank = total money into the only one account (for this example), but we know 
    that the data race is the main cause
### Why
data race / race condition onto the same account balance variable as explained from 1) 

### Questions
**Q1. Which separate actions make up `balance += amount`?**
1) point 1) above
**Q2. An interleaving that loses a deposit** (fill in the table):

| Time | Thread A (withdraw 1) | Thread B (deposit 1) | balance in memory |
|------|-----------------------|----------------------|-------------------|
| t1 | reads `balance` | | `balance` |
| t2 | | reads `balance` | `balance` |
| t3 | | computes `balance* = balance + 1` | `balance` |
| t4 | | writes `balance*` | `balance*` |
| t5 | computes `balance** = balance - 1` | | `balance*` |
| t6 | writes `balance**` | | `balance**` |

**Correct final value:** `balance` (+1 − 1 = no change) ·
**Actual final value:** `balance** = balance − 1` ·
**Lost update:** B's deposit

At t5, A computes from the value it read at t1, which is old by then, because memory
already holds `balance*`. At t6, A's write overwrites `balance*`, so B's deposit
disappears: the last write wins.

If the roles are swapped (B reads, computes and writes last), the withdrawal is lost
instead and the balance ends up *higher* than it should be.
**Q3. Which two accesses form a data race (§3.4.3)?**
The access onto the same balance variable which is not protected from any 
happen before relationship enforsed on it

---

## Step 4 — `synchronized`

### Fix
- Version 1 (synchronized methods): …
- Version 2 (synchronized block on a private lock): …

### Observed
| Version | Correct? | Time (ms) |
|---------|----------|-----------|
| Unsafe | | |
| synchronized methods | | |
| synchronized block | | |

Does `getBalance()` need `synchronized`? What I tried and concluded: …
From the experiments that i run, i saw that if I synchronized the methods (deposit, withdraw) 
I do not need to synchronized also the getBalance() method, but in case i 
just lock from the moment I do the update i could get 2 threads one that 
withdraws making the balance zero and another one that makes the same 
withdraw not seeing the previous update (that made the withdraw that has 
been done impossible).


### Questions
**Q1. Which monitor does a `synchronized` method lock? And a `static synchronized` method?**
A synchronized method locks the monitor of this, the object it is called on. 
Each Account has its own monitor, so alice.deposit() and bob.deposit() can run at the same time, 
while alice.deposit() and alice.withdraw() block each other.
A static synchronized method has no this, so it locks the monitor of the class object Account.class. 
There is only one, so all static synchronized methods of Account block each other, whatever object or thread calls them.

**Q2. Why lock a private object instead of `this`?**
It controls who can lock the object, if the lock is public any one can call synchronized(this) locking 
the object forever, instead with a private object only who is inside the class can call the 
lock on the private field, or more generally the class controls internally who locks the instance.


**Q3. Explain the fix with "unlock happens-before subsequent lock".**
The unlock happen-before any subsequent lock, so since when i unlock something 
the update on the balance variable (or generally onto the account object) is 
visibile every other actions onto the same variable sees the update and 
does the subsequent update according to the previous one, so the 
deposit(s) and withdraw(s) operations are synchronized. So any thread 
that later locks the same monitor is guaranteed to see all the 
previous updates.

---

## Step 5 — Deadlock 🔒🔒

### Expected
…

### Observed
After how long did it freeze? …

`jstack` output (relevant part only):
```
Found one Java-level deadlock: 
=============================
"0":
  waiting to lock monitor 0x00007f4af0002420 (object 0x000000008ef1a398, a src.bank.Account),
  which is held by "1"

"1":
  waiting to lock monitor 0x00007f4afc000e40 (object 0x000000008ef1a308, a src.bank.Account),
  which is held by "0"
```

### Why
Draw the cycle: who holds what, who waits for what.
```
thread-X  holds A, waits for B
thread-Y  holds B, waits for A
```

### Fix

```

  public void transfer(int fromId, int toId, long amount) {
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
```

### Auditor results
| Version | Transfers | Invariant ever broken? | Unsafe-total mismatches |
|---------|-----------|------------------------|-------------------------|
| lock ordering + locked audit | | | |
| lock ordering + unlocked audit | | | |

### Questions

**Q1. Why does an unlocked audit see a wrong total even though no money is lost?**
Because it computes the total in bank meanwhile there could be a transfer going on which has 
been completed only in part 

**Q2. How can the auditor lock all accounts without causing a deadlock?**
One approch could be to lock the accounts from the smaller id to the greater 
creating the same *global order* of locking, in this way we create 
some kind of mechanism for handling lock ordering (like the one that we 
implemented in the modification of the transfer method) 

---

## Step 6 — `wait()` / `notifyAll()`
We've run into an important conceptual error, when we were 
calling the wait() and the notifyAll() methods sometimes 
an illegalMonitorOperation (*not owner*) exception would be thrown, 
this was the case because we're trying to make an operation 
onto the monitor of the account's instance in cases 
where we did not hold the monitor of the above said object, 
in order to avoid this we synchronized all the methods that 
had to make some kind of operation on an object monitor, so that 
in order to get to that line they will have (by construction)
the object lock.

### Experiments
| Change | What happened | Why |
|--------|---------------|-----|
| `while` → `if`| some withdraws were making the total balance negative| because the check that blocks the withdraw is made just one time, then the thread is woken up (and exits the blocking) whenever a deposit is made|
| `notifyAll()` → `notify()` | noting immediately notable, but this could cause a complete unparellization of the program| cause it could be woken up always the same thread, leaving the others always in the waiting lists, until he finishes all his operation|

### Questions
**Q1. Why must `wait()` be called while holding the monitor? What happens if not?**
Reasons explained above 

**Q2. What happens to the monitor while a thread is waiting?**
It is released, and the thread goes into WAITING state

**Q3. What is a spurious wake-up, and how does `while` protect against it?**
The thread wakes (contines execution) meanwhile the original condition that 
caused the blocking is still false, while protects against it because once 
the thread is woken up it recheks the condition, and if is still false the 
tread is putted into the WAITING state once again.

---

## Step 7 — Closing the bank

### Expected
…

### Observed
| Version | Did every customer stop? | Notes |
|---------|--------------------------|-------|
| unsynchronized flag | no | it could happen that the employer finishes, but the spender(s) threads remain into the waiting list for the account monitor, but there is nobody who can wake'em | 
| synchronized `isOpen()` / `close()` | no | the problem is not solved, actually it simply makes the bank update safer|
| + `interrupt()` for blocked customers | yes | once the employer joins I handle the remaining threads that are waiting (the lonely spenders) and i interrupt them, of course once i do that i have to handle the 
InterruptedException in the customer run() method|

### Why
…

### Questions
**Q1. Why can a thread read a stale value when nobody writes concurrently?**
yes, for example if the method closed is called at the same time that the 
thread does the reading of the bank state, it happens that he gets that 
the bank is still open, even after have passed 2 seconds, or something more 
 
**Q2. Why is catching `InterruptedException` and doing nothing a bad idea?**
Because i caused the interrupt exception in the Main when I interrupt the 
waiting threads.

---

## Extensions (Part 2)

Copy this block for each extension you do.

### Extension: _name_ (e.g. A. Singleton)
- **Goal:** …
- **Design / UML:** …
- **Thread-safety issues found:** …
- **Results:** …
- **What I would improve:** …

---

## Glossary

Write each definition in your own words; it's good exam practice.

| Term | My definition |
|------|---------------|
| Monitor | |
| Race condition / data race | |
| Happens-before | |
| Synchronization edge | |
| Sequential consistency | |
| Deadlock | |
| Lost wake-up | |
| Spurious wake-up | |
