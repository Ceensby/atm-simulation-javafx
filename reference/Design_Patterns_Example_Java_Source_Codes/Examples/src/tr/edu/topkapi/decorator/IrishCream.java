package tr.edu.topkapi.decorator;

public class IrishCream extends CodimentDecorator {

	Beverage beverage;
	
	public IrishCream(Beverage beverage) {
		this.beverage = beverage;
	}
	
	@Override
	public String getDescription() {
		return "Irish Cream " + this.beverage.getDescription();
	}

	@Override
	public int cost() {
		return 10 + this.beverage.cost();
	}
	
	

}
