package tr.edu.topkapi.observer;

public class StatisticObserver implements Observer {

	int humidity    = 0;
	int pressure    = 0;
	int temperature = 0;
	
	@Override
	public void display(int humidity, int pressure, int temperature) {
		
		int AvHumidity    = (this.humidity + humidity) / 2;
		int AvPressure    = (this.pressure + pressure) / 2;
		int AvTemperature = (this.temperature + temperature) / 2;
		
		System.out.println("Average Humidity : " + AvHumidity + " Average  pressure : " + AvPressure + " Average temperature : " + AvTemperature);
		
		this.humidity    = humidity;
		this.pressure    = pressure;
		this.temperature = temperature;
	}

}
