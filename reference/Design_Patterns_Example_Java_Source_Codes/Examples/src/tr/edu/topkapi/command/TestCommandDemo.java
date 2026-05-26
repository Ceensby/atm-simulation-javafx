package tr.edu.topkapi.command;

public class TestCommandDemo {
	public static void main(String[] args) {
		Light livingRoom = new Light("Living Room");
		RemoteControl remote = new RemoteControl();

		// Turn light on
		remote.setCommand(new LightOnCommand(livingRoom));
		remote.pressButton();

		// Turn light off
		remote.setCommand(new LightOffCommand(livingRoom));
		remote.pressButton();

		// Undo last command (turns light back on)
		remote.pressUndo();
	}
}
