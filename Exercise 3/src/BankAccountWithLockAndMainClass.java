import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BankAccountWithLockAndMainClass {

    //Shared resource
    private static double balance = 1000.0;
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    //Create for main class for this program
    public static void main (String[] args) throws InterruptedException{

        //Task for reading the balance
        Runnable readTask = () -> {
            for (int i = 0; i < 3; i++){

                //Read operation using read lock
                lock.readLock().lock();
                try{
                    System.out.println(Thread.currentThread().getName() + " reads balance: ");
                }finally {
                    lock.readLock().unlock();
                }

                //sleep to allow other threads a chance to run
                try {
                    Thread.sleep(100);
                }catch (InterruptedException e){}
            }
        };

        //Task for depositing money
        Runnable depositTask = () -> {
            for (int i = 0; i < 2; i++){

                //Acquire write lock before modifying balance
                lock.writeLock().lock();

                try{
                    System.out.println(Thread.currentThread().getName() + " deposits: 200.00");
                    balance += 200.00;
                }finally {
                    //Release write lock
                    lock.writeLock().unlock();
                }
                try{
                    Thread.sleep(150);
                }catch (InterruptedException e) {}
            }
        };

        //Task for withdrawing money
        Runnable withdrawTask = () -> {
            for (int i = 0; i < 2; i++){

                //Acquire write lock before modifying balance
                lock.writeLock().lock();

                try{
                    if (balance >= 150.00){
                        System.out.println(Thread.currentThread().getName() + " withdraws: 150.00");
                        balance -= 150.00;
                    }else{
                        System.out.println(Thread.currentThread().getName() + " insufficient funds!");
                    }
                }finally {
                    //Release write lock
                    lock.writeLock().unlock();
                }
                try{
                    Thread.sleep(200);
                }catch (InterruptedException e) {}
            }
        };

        //create threads
        Thread t1 = new Thread(readTask, "Reader-1");
        Thread t2 = new Thread(readTask, "Reader-2");
        Thread t3 = new Thread(depositTask, "Depositor-1");
        Thread t4 = new Thread(withdrawTask, "Withdrawer-2");

        //start threads
        t1.start();
        t2.start();
        t3.start();
        t4.start();

        //wait for all thread to finish
        t1.join();
        t2.join();
        t3.join();
        t4.join();

        // Read operation using read lock
        lock.readLock().lock();
        try{
            System.out.println("Final Balance (ReadWriteLock): " + balance);
        }finally {
            lock.readLock().unlock();
        }
    }

}
