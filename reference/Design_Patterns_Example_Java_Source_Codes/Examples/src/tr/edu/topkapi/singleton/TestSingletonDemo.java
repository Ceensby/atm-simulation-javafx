package tr.edu.topkapi.singleton;

public class TestSingletonDemo {
	public static void main(String[] args) {
		DatabaseConnection db1 = DatabaseConnection.getInstance();
		DatabaseConnection db2 = DatabaseConnection.getInstance();

		db1.query("SELECT * FROM users");
		db2.query("SELECT * FROM orders");

		// Prove both references point to the same object
		System.out.println("Same instance? " + (db1 == db2));
	}
}
