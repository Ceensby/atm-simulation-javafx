package tr.edu.topkapi.decorator;

public class Soy extends CodimentDecorator {

	Beverage beverage;
	
	public Soy(Beverage beverage) {
		this.beverage = beverage;
	}
	
	@Override
	public String getDescription() {
		return "Soy " + this.beverage.getDescription();
	}

	@Override
	public int cost() {
		return 30 + this.beverage.cost();
	}
	
	

}
