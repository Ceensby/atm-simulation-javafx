package tr.edu.topkapi.decorator;

public abstract class Beverage {
	
	String description = "Generic";
	
	public String getDescription() {
		return this.description;
	}

	public abstract int cost();
	
}
