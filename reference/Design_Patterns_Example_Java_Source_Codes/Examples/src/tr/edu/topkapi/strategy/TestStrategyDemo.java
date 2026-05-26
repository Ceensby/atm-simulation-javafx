package tr.edu.topkapi.strategy;

public class TestStrategyDemo {
	public static void main(String[] args) {
		ShoppingCart cart = new ShoppingCart();

		// Pay with credit card
		cart.setPaymentStrategy(new CreditCardPayment("4532015112830366"));
		cart.checkout(150.0);

		// Switch to PayPal at runtime
		cart.setPaymentStrategy(new PayPalPayment("user@example.com"));
		cart.checkout(89.50);
	}
}
