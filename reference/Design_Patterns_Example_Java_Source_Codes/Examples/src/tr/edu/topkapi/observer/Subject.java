package tr.edu.topkapi.observer;

import java.util.ArrayList;
import java.util.List;

public class Subject {
	
	List<Observer> observers = new ArrayList<Observer>();
	
	public void addObserver(Observer observer) {
		this.observers.add(observer);
	}
	
	public void removeObserver(Observer observer) {
		this.observers.remove(observer);
	}
	
	public void notifiyObservers(int humidity, int pressure, int temperature) {
		for (Observer observer : this.observers) {
			observer.display(humidity, pressure, temperature);
		}
	}
 
}
