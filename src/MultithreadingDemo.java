// ============================================
// 1. СПОСОБЫ СОЗДАНИЯ ПОТОКОВ
// ============================================

// 1.1 Наследование от класса Thread
class MyThread extends Thread {
    private String threadName;

    public MyThread(String name) {
        this.threadName = name;
    }

    @Override
    public void run() {
        System.out.println("Запущен поток: " + threadName);
        for (int i = 1; i <= 5; i++) {
            System.out.println(threadName + " - итерация " + i);
            try {
                Thread.sleep(500); // Приостановка на 500 мс
            } catch (InterruptedException e) {
                System.out.println(threadName + " прерван");
            }
        }
        System.out.println("Поток " + threadName + " завершен");
    }
}

// 1.2 Реализация интерфейса Runnable
class MyRunnable implements Runnable {
    private String taskName;

    public MyRunnable(String name) {
        this.taskName = name;
    }

    @Override
    public void run() {
        System.out.println("Задача " + taskName + " выполняется в потоке: "
                + Thread.currentThread().getName());
        for (int i = 1; i <= 5; i++) {
            System.out.println(taskName + " - шаг " + i);
            try {
                Thread.sleep(700);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("Задача " + taskName + " завершена");
    }
}

// ============================================
// 2. СИНХРОНИЗАЦИЯ ПОТОКОВ
// ============================================

// 2.1 Класс-счетчик БЕЗ синхронизации (небезопасный)
class UnsafeCounter {
    private int count = 0;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}

// 2.2 Класс-счетчик С синхронизацией (безопасный)
class SafeCounter {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}

// 2.3 Пример использования synchronized блока
class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        synchronized (this) {
            System.out.println(Thread.currentThread().getName()
                    + " вносит: " + amount);
            balance += amount;
            System.out.println("Новый баланс: " + balance);
        }
    }

    public void withdraw(double amount) {
        synchronized (this) {
            if (balance >= amount) {
                System.out.println(Thread.currentThread().getName()
                        + " снимает: " + amount);
                balance -= amount;
                System.out.println("Новый баланс: " + balance);
            } else {
                System.out.println("Недостаточно средств для "
                        + Thread.currentThread().getName());
            }
        }
    }

    public synchronized double getBalance() {
        return balance;
    }
}

// ============================================
// 3. ВЗАИМОДЕЙСТВИЕ ПОТОКОВ (wait/notify)
// ============================================

class ProducerConsumer {
    private int data;
    private boolean available = false;

    public synchronized void produce(int value) {
        while (available) {
            try {
                wait(); // Ожидание, пока данные не будут потреблены
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        data = value;
        available = true;
        System.out.println("Произведено: " + value);
        notify(); // Уведомление потребителя
    }

    public synchronized int consume() {
        while (!available) {
            try {
                wait(); // Ожидание, пока данные не будут произведены
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        available = false;
        System.out.println("Потреблено: " + data);
        notify(); // Уведомление производителя
        return data;
    }
}

// ============================================
// 4. ГЛАВНЫЙ КЛАСС С ДЕМОНСТРАЦИЕЙ
// ============================================

public class MultithreadingDemo {

    // Демонстрация создания потоков
    public static void demo1_ThreadCreation() {
        System.out.println("\n=== ДЕМО 1: Создание потоков ===\n");

        // Способ 1: Наследование Thread
        MyThread thread1 = new MyThread("Поток-1");
        MyThread thread2 = new MyThread("Поток-2");

        // Способ 2: Runnable
        Thread thread3 = new Thread(new MyRunnable("Задача-1"));
        thread3.setName("РабочийПоток-1");

        // Способ 3: Лямбда-выражение
        Thread thread4 = new Thread(() -> {
            System.out.println("Лямбда-поток: " + Thread.currentThread().getName());
            for (int i = 1; i <= 3; i++) {
                System.out.println("Лямбда - шаг " + i);
                try {
                    Thread.sleep(600);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        thread4.setName("ЛамбдаПоток");

        // Запуск всех потоков
        thread1.start();
        thread2.start();
        thread3.start();
        thread4.start();

        // Ожидание завершения
        try {
            thread1.join();
            thread2.join();
            thread3.join();
            thread4.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Демонстрация проблемы race condition
    public static void demo2_RaceCondition() {
        System.out.println("\n=== ДЕМО 2: Race Condition ===\n");

        UnsafeCounter unsafeCounter = new UnsafeCounter();
        SafeCounter safeCounter = new SafeCounter();

        // Создание потоков для небезопасного счетчика
        Thread[] unsafeThreads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            unsafeThreads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    unsafeCounter.increment();
                }
            });
            unsafeThreads[i].start();
        }

        // Создание потоков для безопасного счетчика
        Thread[] safeThreads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            safeThreads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    safeCounter.increment();
                }
            });
            safeThreads[i].start();
        }

        // Ожидание завершения
        try {
            for (Thread t : unsafeThreads) t.join();
            for (Thread t : safeThreads) t.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Небезопасный счетчик: " + unsafeCounter.getCount()
                + " (ожидалось: 5000)");
        System.out.println("Безопасный счетчик: " + safeCounter.getCount()
                + " (ожидалось: 5000)");
    }

    // Демонстрация синхронизации банковского счета
    public static void demo3_BankAccount() {
        System.out.println("\n=== ДЕМО 3: Синхронизация банковского счета ===\n");

        BankAccount account = new BankAccount(1000);

        // Создание потоков для операций со счетом
        Thread depositor1 = new Thread(() -> {
            account.deposit(200);
            account.deposit(150);
        }, "Вкладчик-1");

        Thread depositor2 = new Thread(() -> {
            account.deposit(300);
            account.deposit(100);
        }, "Вкладчик-2");

        Thread withdrawer1 = new Thread(() -> {
            account.withdraw(250);
            account.withdraw(400);
        }, "Снимающий-1");

        Thread withdrawer2 = new Thread(() -> {
            account.withdraw(150);
            account.withdraw(200);
        }, "Снимающий-2");

        depositor1.start();
        depositor2.start();
        withdrawer1.start();
        withdrawer2.start();

        try {
            depositor1.join();
            depositor2.join();
            withdrawer1.join();
            withdrawer2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nФинальный баланс: " + account.getBalance());
    }

    // Демонстрация Producer-Consumer
    public static void demo4_ProducerConsumer() {
        System.out.println("\n=== ДЕМО 4: Producer-Consumer ===\n");

        ProducerConsumer pc = new ProducerConsumer();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                pc.produce(i * 10);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }, "Производитель");

        Thread consumer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                pc.consume();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }, "Потребитель");

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Главный метод
    public static void main(String[] args) {
        System.out.println("ЛАБОРАТОРНАЯ РАБОТА: МНОГОПОТОЧНОСТЬ В JAVA");
        System.out.println("=".repeat(50));

        // Запуск всех демонстраций
        demo1_ThreadCreation();
        demo2_RaceCondition();
        demo3_BankAccount();
        demo4_ProducerConsumer();

        System.out.println("\n" + "=".repeat(50));
        System.out.println("ВСЕ ДЕМОНСТРАЦИИ ЗАВЕРШЕНЫ");
    }
}