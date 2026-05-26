package tr.edu.topkapi.factory;

public class TestFactoryDemo {
	public static void main(String[] args) {
		PizzaStore store = new PizzaStore(new PizzaFactory());

		System.out.println("--- Order 1 ---");
		store.orderPizza("margherita");

		System.out.println("\n--- Order 2 ---");
		store.orderPizza("pepperoni");

		System.out.println("\n--- Order 3 ---");
		store.orderPizza("veggie");
	}
}
