package tr.edu.topkapi.singleton;

public class DatabaseConnection {
	private static DatabaseConnection instance;
	private String connectionUrl;

	private DatabaseConnection() {
		connectionUrl = "jdbc:mysql://localhost:3306/mydb";
		System.out.println("Database connection created: " + connectionUrl);
	}

	public static synchronized DatabaseConnection getInstance() {
		if (instance == null) {
			instance = new DatabaseConnection();
		}
		return instance;
	}

	public void query(String sql) {
		System.out.println("Executing: " + sql);
	}
}
