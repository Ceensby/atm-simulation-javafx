package tr.edu.topkapi.proxy;

public interface BankAccount {
	void deposit(double amount);
	void withdraw(double amount);
	double getBalance();
}
