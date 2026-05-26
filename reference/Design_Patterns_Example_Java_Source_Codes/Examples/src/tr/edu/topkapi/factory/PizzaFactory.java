package tr.edu.topkapi.factory;

public class PizzaFactory {

	public Pizza createPizza(String type) {
		switch (type.toLowerCase()) {
			case "margherita": return new MargheritaPizza();
			case "pepperoni":  return new PepperoniPizza();
			case "veggie":     return new VeggiePizza();
			default:
				throw new IllegalArgumentException("Unknown pizza type: " + type);
		}
	}
}
