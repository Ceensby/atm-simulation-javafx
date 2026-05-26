package tr.edu.topkapi.proxy;

public class TestProxyDemo {
	public static void main(String[] args) {
		SecureBankAccountProxy account = new SecureBankAccountProxy("ali", "1234", "Ali Yilmaz", 1000.0);

		// Try without login
		System.out.println("--- Without login ---");
		try {
			account.getBalance();
		} catch (SecurityException e) {
			System.out.println("Caught: " + e.getMessage());
		}

		// Login with wrong credentials
		System.out.println("\n--- Wrong credentials ---");
		account.login("ali", "wrong");
		try {
			account.deposit(500);
		} catch (SecurityException e) {
			System.out.println("Caught: " + e.getMessage());
		}

		// Login with correct credentials
		System.out.println("\n--- Correct credentials ---");
		account.login("ali", "1234");
		account.deposit(500);
		account.withdraw(200);
		System.out.println("Balance: " + account.getBalance() + " TL");
	}
}
