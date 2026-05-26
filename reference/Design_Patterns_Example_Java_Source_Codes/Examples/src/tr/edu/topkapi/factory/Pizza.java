package tr.edu.topkapi.factory;

public abstract class Pizza {
	protected String name;

	public void prepare() {
		System.out.println("Preparing " + name);
	}

	public void bake() {
		System.out.println("Baking " + name + " at 180C for 25 min");
	}

	public void cut() {
		System.out.println("Cutting " + name + " into 8 slices");
	}

	public void box() {
		System.out.println("Boxing " + name);
	}

	public String getName() {
		return name;
	}
}
