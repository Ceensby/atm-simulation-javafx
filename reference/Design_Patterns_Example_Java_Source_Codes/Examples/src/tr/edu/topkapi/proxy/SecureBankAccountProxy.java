package tr.edu.topkapi.proxy;

public class SecureBankAccountProxy implements BankAccount {
	private RealBankAccount realAccount;
	private String username;
	private String password;
	private boolean authenticated;

	public SecureBankAccountProxy(String username, String password, String owner, double initialBalance) {
		this.username = username;
		this.password = password;
		this.realAccount = new RealBankAccount(owner, initialBalance);
		this.authenticated = false;
	}

	public boolean login(String username, String password) {
		if (this.username.equals(username) && this.password.equals(password)) {
			authenticated = true;
			System.out.println("Login successful for: " + username);
			return true;
		}
		System.out.println("Login FAILED for: " + username);
		return false;
	}

	private void checkAccess() {
		if (!authenticated) {
			throw new SecurityException("Access denied! Please login first.");
		}
	}

	@Override
	public void deposit(double amount) {
		checkAccess();
		System.out.println("[Proxy] Credential check passed — forwarding deposit");
		realAccount.deposit(amount);
	}

	@Override
	public void withdraw(double amount) {
		checkAccess();
		System.out.println("[Proxy] Credential check passed — forwarding withdrawal");
		realAccount.withdraw(amount);
	}

	@Override
	public double getBalance() {
		checkAccess();
		System.out.println("[Proxy] Credential check passed — forwarding balance inquiry");
		return realAccount.getBalance();
	}
}
