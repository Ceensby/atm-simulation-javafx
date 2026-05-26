package tr.edu.topkapi.observer;

public class TestObserverDemo {
	
	public static void main(String[] args) {
		
		Subject weatherPublisher = new Subject();
		
		SimpleObserver   simpleObserver   = new SimpleObserver();
		ForecastObserver forecastObserver = new ForecastObserver(); 
		
		weatherPublisher.addObserver(simpleObserver);
		weatherPublisher.addObserver(forecastObserver);
		
		weatherPublisher.notifiyObservers(15, 77, 17);
		
		weatherPublisher.removeObserver(forecastObserver);
		weatherPublisher.notifiyObservers(21, 81, 15);
		
		weatherPublisher.addObserver(new StatisticObserver());
		weatherPublisher.notifiyObservers(8, 70, 10);
		
		weatherPublisher.notifiyObservers(10, 80, 12);
		
	}

}
