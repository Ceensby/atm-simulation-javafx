package tr.edu.topkapi.decorator;

public class StarbuzzCoffeShop {

	public static void main(String[] args) {
		
		Espresso espresso1 = new Espresso();
		
		System.out.println("Customer 1 asks for : " + espresso1.getDescription());
		System.out.println("Customer 1 pays     : " + espresso1.cost());
		
		Espresso espresso2 = new Espresso();
		Milk     latte	   = new Milk(espresso2);
		
		System.out.println("Customer 2 asks for : " + latte.getDescription());
		System.out.println("Customer 2 pays     : " + latte.cost());
		
		Espresso espresso3 = new Espresso();
		Soy      soy	   = new Soy(espresso3);
		
		System.out.println("Customer 3 asks for : " + soy.getDescription());
		System.out.println("Customer 3 pays     : " + soy.cost());
		
		Espresso   espresso4  = new Espresso();
		IrishCream irishCream = new IrishCream(espresso4);
		
		System.out.println("Customer 4 asks for : " + irishCream.getDescription());
		System.out.println("Customer 4 pays     : " + irishCream.cost());
		
		Espresso   espresso5   = new Espresso();
		IrishCream irishCream2 = new IrishCream(new Milk(espresso5));
		
		System.out.println("Customer 4 asks for : " + irishCream2.getDescription());
		System.out.println("Customer 4 pays     : " + irishCream2.cost());
	}
	
}
