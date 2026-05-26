package tr.edu.topkapi.factory;

public class PizzaStore {
	private PizzaFactory factory;

	public PizzaStore(PizzaFactory factory) {
		this.factory = factory;
	}

	public Pizza orderPizza(String type) {
		Pizza pizza = factory.createPizza(type);
		pizza.prepare();
		pizza.bake();
		pizza.cut();
		pizza.box();
		return pizza;
	}
}
