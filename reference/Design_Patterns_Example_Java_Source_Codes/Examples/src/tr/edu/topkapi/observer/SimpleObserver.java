package tr.edu.topkapi.observer;

public class SimpleObserver implements Observer {

	@Override
	public void display(int humidity, int pressure, int temperature) {
		System.out.println("Humidity : " + humidity + " pressure : " + pressure + " temperature : " + temperature);
	}
	
	

}
