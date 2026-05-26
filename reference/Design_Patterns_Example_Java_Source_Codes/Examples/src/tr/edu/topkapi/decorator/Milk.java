package tr.edu.topkapi.decorator;

public class Milk extends CodimentDecorator {

	Beverage beverage;
	
	public Milk(Beverage beverage) {
		this.beverage = beverage;
	}
	
	@Override
	public String getDescription() {
		return this.beverage.getDescription() + " Latte";
	}

	@Override
	public int cost() {
		return this.beverage.cost() + 50;
	}

}
