package tr.edu.topkapi.strategy;

public class CreditCardPayment implements PaymentStrategy {
	private String cardNumber;

	public CreditCardPayment(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	@Override
	public void pay(double amount) {
		System.out.println("Paid " + amount + " TL via Credit Card ending " + cardNumber.substring(cardNumber.length() - 4));
	}
}
