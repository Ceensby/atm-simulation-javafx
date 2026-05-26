package tr.edu.topkapi.decorator;

public class Espresso extends Beverage {

	public Espresso() {
		this.description = "Espresso";
	}
	
	@Override
	public int cost() {
		return 150;
	}

}
