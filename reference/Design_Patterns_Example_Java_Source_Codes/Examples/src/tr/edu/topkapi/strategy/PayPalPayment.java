package tr.edu.topkapi.strategy;

public class PayPalPayment implements PaymentStrategy {
	private String email;

	public PayPalPayment(String email) {
		this.email = email;
	}

	@Override
	public void pay(double amount) {
		System.out.println("Paid " + amount + " TL via PayPal account " + email);
	}
}
