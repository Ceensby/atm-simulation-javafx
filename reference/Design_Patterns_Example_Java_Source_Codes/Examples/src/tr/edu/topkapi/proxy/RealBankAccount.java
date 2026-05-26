package tr.edu.topkapi.proxy;

public class RealBankAccount implements BankAccount {
	private String owner;
	private double balance;

	public RealBankAccount(String owner, double initialBalance) {
		this.owner = owner;
		this.balance = initialBalance;
	}

	@Override
	public void deposit(double amount) {
		balance += amount;
		System.out.println(owner + ": Deposited " + amount + " TL. Balance: " + balance + " TL");
	}

	@Override
	public void withdraw(double amount) {
		if (amount > balance) {
			System.out.println(owner + ": Insufficient funds!");
			return;
		}
		balance -= amount;
		System.out.println(owner + ": Withdrew " + amount + " TL. Balance: " + balance + " TL");
	}

	@Override
	public double getBalance() {
		return balance;
	}
}
