package tr.edu.topkapi.observer;

public class ForecastObserver implements Observer {

	@Override
	public void display(int humidity, int pressure, int temperature) {
		System.out.println("Based on Today's Humidity : " + humidity + " pressure : " 
	                       + pressure + " temperature : " + temperature
	                       + " Tommorow's temperature : " + (temperature + 1));
	}

}
